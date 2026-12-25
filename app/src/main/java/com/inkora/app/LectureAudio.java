package com.inkora.app;

import android.media.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;

/** Recoverable mono PCM recording. A WAV header is rebuilt from durable audio bytes. */
final class LectureAudio {
    static final int RATE=16000; static final long LIMIT=256L*1024*1024;
    volatile boolean running,paused; volatile long bytes; volatile int amplitude; Thread worker; AudioRecord recorder; volatile Exception error;
    static boolean validId(String id){return id!=null&&id.matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");}
    static boolean entry(String name){return name.startsWith("lecture-")&&name.endsWith(".wav")&&validId(name.substring(8,name.length()-4));}
    static File file(File dir,String id){if(!validId(id))throw new IllegalArgumentException("Invalid session");return new File(dir,"lecture-"+id+".wav");}
    long millis(){return bytes*1000/(RATE*2);}
    void start(File out)throws IOException{
        int size=Math.max(4096,AudioRecord.getMinBufferSize(RATE,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT));
        recorder=new AudioRecord(MediaRecorder.AudioSource.MIC,RATE,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,size*2);
        if(recorder.getState()!=AudioRecord.STATE_INITIALIZED){recorder.release();throw new IOException("Microphone unavailable");}
        RandomAccessFile f=new RandomAccessFile(out,"rw");f.setLength(0);header(f,0);
        try{recorder.startRecording();}catch(RuntimeException ex){f.close();recorder.release();throw ex;}
        running=true;worker=new Thread(()->{byte[] buffer=new byte[2048];long last=0;try{while(running){int n=recorder.read(buffer,0,buffer.length);if(n<0){if(running)throw new IOException("Audio read failed: "+n);break;}if(paused||n==0)continue;n&=~1;if(bytes+n>LIMIT){running=false;break;}f.seek(44+bytes);f.write(buffer,0,n);bytes+=n;int max=0;for(int k=0;k<n;k+=2)max=Math.max(max,Math.abs((short)((buffer[k]&255)|(buffer[k+1]<<8))));amplitude=max;if(bytes-last>=RATE*2*3){header(f,bytes);f.getFD().sync();last=bytes;}}}catch(Exception ex){error=ex;}finally{running=false;try{header(f,bytes);f.close();}catch(Exception ignored){}try{recorder.stop();}catch(Exception ignored){}recorder.release();}},"inkora-lecture-pcm");worker.start();
    }
    void stop(){running=false;try{if(recorder!=null)recorder.stop();}catch(Exception ignored){}}
    static void header(RandomAccessFile f,long bytes)throws IOException{f.seek(0);f.writeBytes("RIFF");le(f,36+bytes,4);f.writeBytes("WAVEfmt ");le(f,16,4);le(f,1,2);le(f,1,2);le(f,RATE,4);le(f,RATE*2,4);le(f,2,2);le(f,16,2);f.writeBytes("data");le(f,bytes,4);}
    static void le(RandomAccessFile f,long v,int n)throws IOException{for(int i=0;i<n;i++)f.write((int)(v>>(8*i))&255);}
    static void recover(File file)throws IOException{try(RandomAccessFile f=new RandomAccessFile(file,"rw")){if(f.length()<44||f.length()>LIMIT+44)throw new IOException("Invalid audio file");byte[] magic=new byte[12];f.readFully(magic);if(!new String(magic,0,4,"US-ASCII").equals("RIFF")||!new String(magic,8,4,"US-ASCII").equals("WAVE"))throw new IOException("Invalid WAV file");long n=(f.length()-44)&~1L;f.setLength(44+n);header(f,n);}}
    static float[] waveform(File file,int bars)throws IOException{float[] result=new float[bars];try(RandomAccessFile f=new RandomAccessFile(file,"r")){long frames=Math.max(0,(f.length()-44)/2);for(int i=0;i<bars;i++){long l=frames*i/bars,r=frames*(i+1)/bars,step=Math.max(1,(r-l)/128);int peak=0;for(long frame=l;frame<r;frame+=step){f.seek(44+2*frame);peak=Math.max(peak,Math.abs((short)(f.readUnsignedByte()|(f.readUnsignedByte()<<8))));}result[i]=peak/32768f;}}return result;} static void export(ZipOutputStream z,File dir,Notebook n,Set<String> seen)throws IOException{for(String id:n.lectures){File f=file(dir,id);if(!f.isFile()||!seen.add(id))continue;z.putNextEntry(new ZipEntry(f.getName()));try(InputStream in=new FileInputStream(f)){WorkspaceBackup.copy(in,z,LIMIT+44);}z.closeEntry();}}
}
