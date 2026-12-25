package com.inkora.app;
import java.io.*;
public final class LectureAudioTest {
    public static void main(String[] args)throws Exception{
        File f=File.createTempFile("inkora-lecture-test",".wav");
        try{
            try(RandomAccessFile out=new RandomAccessFile(f,"rw")){LectureAudio.header(out,0);for(int i=0;i<16000;i++){LectureAudio.le(out,i<8000?8192:16384,2);}}
            LectureAudio.recover(f);
            try(RandomAccessFile in=new RandomAccessFile(f,"r")){in.seek(40);int count=Integer.reverseBytes(in.readInt());if(count!=32000||in.length()!=32044)throw new AssertionError("Recovery length");}
            float[] a=LectureAudio.waveform(f,2);if(Math.abs(a[0]-.25)>0.001||Math.abs(a[1]-.5)>0.001)throw new AssertionError("Waveform");
            if(!LectureAudio.entry("lecture-12345678-1234-1234-1234-123456789abc.wav")||LectureAudio.entry("../lecture-12345678-1234-1234-1234-123456789abc.wav"))throw new AssertionError("Archive filename");
            System.out.println("LectureAudioTest passed: WAV header recovery, real waveform, safe archive names");
        }finally{f.delete();}
    }
}
