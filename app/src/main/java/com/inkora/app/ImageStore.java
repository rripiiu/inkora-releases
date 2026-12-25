package com.inkora.app;

import android.graphics.*;
import android.os.*;
import android.util.LruCache;
import java.io.*;
import java.security.*;
import java.util.*;
import java.util.concurrent.*;

/** One bounded cache per activity; file import/decoding run away from UI. */
final class ImageStore {
    static final long LIMIT=64L*1024*1024;
    static final class Asset {final String hash;final int width,height;Asset(String h,int w,int t){hash=h;width=w;height=t;}}
    private static final class Decoded {
        final Bitmap bitmap;
        final int cap;
        Decoded(Bitmap bitmap, int cap) { this.bitmap = bitmap; this.cap = cap; }
    }

    final File dir;
    final ExecutorService worker = Executors.newSingleThreadExecutor(job ->
        new Thread(() -> {
            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
            job.run();
        }, "INKORA images"));
    final Handler ui = new Handler(Looper.getMainLooper());
    private final LruCache<String,Decoded> cache = new LruCache<String,Decoded>(24*1024*1024) {
        @Override protected int sizeOf(String hash, Decoded image) { return image.bitmap.getAllocationByteCount(); }
    };
    final Set<String> loading = new HashSet<>(), failed = new HashSet<>();
    volatile boolean closed;
    private int generation;
    ImageStore(File dir){this.dir=dir;}
    static boolean valid(String hash){return hash!=null&&hash.matches("[a-f0-9]{64}");}
    static File file(File dir,String hash){if(!valid(hash))throw new IllegalArgumentException("Invalid image hash");return new File(dir,"image-"+hash+".bin");}
    static Asset ingest(File dir,InputStream input)throws Exception{
        File temp=File.createTempFile("image-import-",".tmp",dir);
        try{MessageDigest digest=MessageDigest.getInstance("SHA-256");try(InputStream in=new DigestInputStream(input,digest);FileOutputStream out=new FileOutputStream(temp)){WorkspaceBackup.copy(in,out,LIMIT);out.getFD().sync();}
            BitmapFactory.Options options=new BitmapFactory.Options();options.inJustDecodeBounds=true;BitmapFactory.decodeFile(temp.getPath(),options);
            if(options.outWidth<1||options.outHeight<1)throw new IOException("Unsupported image");
            StringBuilder key=new StringBuilder();for(byte v:digest.digest())key.append(String.format(Locale.ROOT,"%02x",v&255));File dst=file(dir,key.toString());if(!dst.exists()&&!temp.renameTo(dst))throw new IOException("Cannot store image");int orientation=orientation(dst);boolean swap=orientation>=5&&orientation<=8;return new Asset(key.toString(),swap?options.outHeight:options.outWidth,swap?options.outWidth:options.outHeight);
        }finally{temp.delete();}
    }
    static int orientation(File f){try{return new android.media.ExifInterface(f.getPath()).getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION,1);}catch(Exception ex){return 1;}}
    static Bitmap decode(File dir,String hash,int max){File f=file(dir,hash);BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;BitmapFactory.decodeFile(f.getPath(),o);if(o.outWidth<1||o.outHeight<1)return null;o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>max)o.inSampleSize*=2;o.inJustDecodeBounds=false;o.inPreferredConfig=Bitmap.Config.ARGB_8888;Bitmap b=BitmapFactory.decodeFile(f.getPath(),o);if(b==null)return null;int orientation=orientation(f);Matrix m=new Matrix();switch(orientation){case 2:m.setScale(-1,1);break;case 3:m.setRotate(180);break;case 4:m.setScale(1,-1);break;case 5:m.setRotate(90);m.postScale(-1,1);break;case 6:m.setRotate(90);break;case 7:m.setRotate(-90);m.postScale(-1,1);break;case 8:m.setRotate(-90);break;default:return b;}Bitmap transformed=Bitmap.createBitmap(b,0,0,b.getWidth(),b.getHeight(),m,true);if(transformed!=b)b.recycle();return transformed;}
    static int displayCap(ImageObject image, float scale) {
        float full = Math.max(image.w / (image.r - image.l), image.h / (image.b - image.t)) * scale;
        int required = (int) Math.ceil(Math.min(Math.max(image.sw, image.sh), full) * 1.4);
        return required <= 384 ? 384 : required <= 704 ? 704 : 1280;
    }

    Bitmap get(String hash, Runnable redraw) { return get(hash, 1280, redraw); }

    Bitmap get(String hash, int cap, Runnable redraw) {
        Decoded current = cache.get(hash);
        if (closed || (current != null && current.cap >= cap) || failed.contains(hash))
            return current == null ? null : current.bitmap;

        if (loading.size() < 8 && loading.add(hash)) {
            int requestGeneration = generation;
            worker.execute(() -> {
                Bitmap result = null;
                try { if (!closed) result = decode(dir, hash, cap); }
                catch (RuntimeException | OutOfMemoryError ignored) {}
                Bitmap ready = result;
                ui.post(() -> {
                    loading.remove(hash);
                    if (closed || generation != requestGeneration) {
                        if (ready != null) ready.recycle();
                        if (!closed) redraw.run();
                        return;
                    }
                    if (ready == null) {
                        if (failed.size() > 128) failed.clear();
                        failed.add(hash);
                    } else {
                        cache.put(hash, new Decoded(ready, cap));
                    }
                    redraw.run();
                });
            });
        }
        return current == null ? null : current.bitmap;
    }

    boolean readyForCapture(String hash) {
        Decoded current = cache.get(hash);
        return current != null && current.cap >= 1280;
    }

    Bitmap getForComposite(String hash, int cap, Runnable redraw) {
        Bitmap bitmap = get(hash, cap, redraw);
        Decoded current = cache.get(hash);
        return current != null && current.cap >= cap ? bitmap : null;
    }

    void budget(int mib) {
        if (cache.maxSize() != mib * 1024 * 1024) cache.resize(mib * 1024 * 1024);
    }

    void trim() { generation++; cache.evictAll(); failed.clear(); }

    void close() {
        closed = true;
        worker.shutdownNow();
        cache.evictAll();
        loading.clear();
        failed.clear();
    }

    static void writeAssets(java.util.zip.ZipOutputStream z,File dir,Set<String> assets)throws Exception{for(String hash:assets){File f=file(dir,hash);z.putNextEntry(new java.util.zip.ZipEntry(f.getName()));try(InputStream in=new FileInputStream(f)){WorkspaceBackup.copy(in,z,LIMIT);}z.closeEntry();}}
    static boolean assetEntry(String n){return n.matches("image-[a-f0-9]{64}\\.bin");}
    static String hashOf(String n){return n.substring(6,70);}
    static void validateAssets(Notebook n,File dir)throws IOException{for(String h:assets(n))if(!file(dir,h).isFile())throw new IOException("Missing image asset");}
    static Set<String> assets(Notebook n){Set<String> hashes=new HashSet<>();for(ArrayList<ImageObject> list:n.images.values())for(ImageObject o:list)hashes.add(o.asset);return hashes;}
}
