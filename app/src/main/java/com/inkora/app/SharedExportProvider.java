package com.inkora.app;
import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.*;
/** Non-exported, grant-only access to generated cache PDFs. */
public final class SharedExportProvider extends ContentProvider {
    public boolean onCreate(){return true;}
    File file(Uri u){String n=u.getLastPathSegment();if(u.getPathSegments().size()!=1||n==null||!n.matches("[a-f0-9-]{36}\\.(pdf|json|png)"))throw new IllegalArgumentException("Invalid export");return new File(new File(getContext().getCacheDir(),"shared-export"),n);}
    public ParcelFileDescriptor openFile(Uri u,String mode)throws FileNotFoundException{if(!"r".equals(mode))throw new FileNotFoundException("Read only");return ParcelFileDescriptor.open(file(u),ParcelFileDescriptor.MODE_READ_ONLY);}
    public String getType(Uri u){return file(u).getName().endsWith(".json")?"application/json":file(u).getName().endsWith(".png")?"image/png":"application/pdf";}
    public Cursor query(Uri u,String[] projection,String selection,String[] args,String order){File f=file(u);String[] cols=projection==null?new String[]{"_display_name","_size"}:projection;MatrixCursor cursor=new MatrixCursor(cols);Object[] values=new Object[cols.length];for(int i=0;i<cols.length;i++)values[i]=cols[i].equals("_display_name")?f.getName():cols[i].equals("_size")?f.length():null;cursor.addRow(values);return cursor;}
    public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
}
