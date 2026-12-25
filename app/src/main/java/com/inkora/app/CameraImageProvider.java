package com.inkora.app;
import android.content.*;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.*;
/** Grant-only, single temporary camera output; no access to notebook files. */
public final class CameraImageProvider extends ContentProvider {
    public boolean onCreate(){return true;}
    File file(Uri uri){if(!"/photo".equals(uri.getPath()))throw new IllegalArgumentException("Invalid path");return new File(getContext().getCacheDir(),"camera-image.jpg");}
    public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{return ParcelFileDescriptor.open(file(uri),ParcelFileDescriptor.parseMode(mode));}
    public String getType(Uri uri){file(uri);return "image/jpeg";}
    public Cursor query(Uri uri,String[] columns,String selection,String[] args,String order){File f=file(uri);String[] names=columns!=null?columns:new String[]{"_display_name","_size"};MatrixCursor c=new MatrixCursor(names);Object[] row=new Object[names.length];for(int i=0;i<names.length;i++)row[i]=names[i].equals("_display_name")?f.getName():names[i].equals("_size")?f.length():null;c.addRow(row);return c;}
    public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
    public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
    public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
}
