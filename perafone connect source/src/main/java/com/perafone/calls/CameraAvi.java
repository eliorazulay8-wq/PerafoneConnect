package com.perafone.calls;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

/** Local, silent MJPEG AVI files. No external encoder or network needed. */
public final class CameraAvi implements Closeable {
    public static final long MAX_BYTES=512L*1024*1024;
    private final RandomAccessFile out;
    private final List<long[]> index=new ArrayList<>();
    private final long riffSize, hdrlSize, streamSize, microseconds, totalFrames, rate, length, moviSize, moviStart;
    private final int width,height;
    private final long audioLength;
    private byte[] audio;
    private boolean closed;
    private int fps;
    public CameraAvi(Path path,int width,int height,int fps)throws IOException{this(path,width,height,fps,false);}
    public CameraAvi(Path path,int width,int height,int fps,boolean sound)throws IOException{
        if(width<1||height<1||width>2560||height>1440||fps<1||fps>120)throw new IllegalArgumentException("Invalid video settings");
        this.width=width;this.height=height;this.fps=fps;
        out=new RandomAccessFile(path.toFile(),"rw");out.setLength(0);
        tag("RIFF");riffSize=reserve();tag("AVI ");
        tag("LIST");hdrlSize=reserve();tag("hdrl");
        tag("avih");n(56);microseconds=reserve();n(0);n(0);n(0x10);totalFrames=reserve();n(0);n(sound?2:1);n(width*height*3);n(width);n(height);n(0);n(0);n(0);n(0);
        tag("LIST");streamSize=reserve();tag("strl");
        tag("strh");n(56);tag("vids");tag("MJPG");n(0);s(0);s(0);n(0);n(1000);rate=reserve();n(0);length=reserve();n(width*height*3);n(-1);n(0);s(0);s(0);s(width);s(height);
        tag("strf");n(40);n(40);n(width);n(height);s(1);s(24);tag("MJPG");n(width*height*3);n(0);n(0);n(0);n(0);
        patch(streamSize,out.getFilePointer()-streamSize-4);
        if(sound){
            tag("LIST");long as=reserve();tag("strl");
            tag("strh");n(56);tag("auds");n(0);n(0);s(0);s(0);n(0);n(2);n(96000);n(0);audioLength=reserve();n(96000);n(-1);n(2);s(0);s(0);s(0);s(0);
            tag("strf");n(16);s(1);s(1);n(48000);n(96000);s(2);s(16);
            patch(as,out.getFilePointer()-as-4);
        }else audioLength=-1;
        patch(hdrlSize,out.getFilePointer()-hdrlSize-4);
        tag("LIST");moviSize=reserve();moviStart=out.getFilePointer();tag("movi");
    }
    private void tag(String s)throws IOException{out.writeBytes(s);}
    private void s(int v)throws IOException{out.writeShort(Short.reverseBytes((short)v));}
    private void n(long v)throws IOException{out.writeInt(Integer.reverseBytes((int)v));}
    private long reserve()throws IOException{long pos=out.getFilePointer();n(0);return pos;}
    private void patch(long pos,long v)throws IOException{long old=out.getFilePointer();out.seek(pos);n(v);out.seek(old);}
    public int frames(){return index.size();}
    public boolean append(BufferedImage image)throws IOException{
        if(closed||image.getWidth()!=width||image.getHeight()!=height)throw new IOException("Invalid frame");
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        if(!ImageIO.write(image,"jpg",bytes))throw new IOException("JPEG encoder unavailable");
        byte[] jpeg=bytes.toByteArray();
        if(out.getFilePointer()+jpeg.length+32L+16L*index.size()>MAX_BYTES-(audioLength>=0?57600000L:0)||index.size()>=72000)return false;
        long offset=out.getFilePointer()-moviStart;tag("00dc");n(jpeg.length);out.write(jpeg);if((jpeg.length&1)!=0)out.write(0);
        index.add(new long[]{offset,jpeg.length,0});return true;
    }
    /** Set the true delivered average frame rate rather than speeding up dropped frames. */
    public void measuredDuration(long nanos){if(index.size()>1&&nanos>0)fps=(int)Math.max(1,Math.min(120,Math.round(index.size()*1e9/nanos)));}
    public void audio(byte[] pcm){if(audioLength<0||pcm==null||pcm.length>57600000||(pcm.length&1)!=0)throw new IllegalArgumentException("Invalid PCM");audio=pcm;}
    @Override public void close()throws IOException{
        if(closed)return;closed=true;
        try{
            if(audioLength>=0&&audio!=null){
                for(int pos=0;pos<audio.length;){int size=Math.min(96000,audio.length-pos);long offset=out.getFilePointer()-moviStart;tag("01wb");n(size);out.write(audio,pos,size);index.add(new long[]{offset,size,1});pos+=size;}
                patch(audioLength,audio.length/2);
            }
            patch(moviSize,out.getFilePointer()-moviSize-4);tag("idx1");n(index.size()*16L);
            for(long[] entry:index){tag(entry[2]==0?"00dc":"01wb");n(entry[2]==0?0x10:0);n(entry[0]);n(entry[1]);}
            patch(riffSize,out.getFilePointer()-8);patch(microseconds,1000000/fps);patch(rate,fps*1000L);long videoCount=index.stream().filter(e->e[2]==0).count();patch(totalFrames,videoCount);patch(length,videoCount);
        }finally{out.close();}
    }
    public static final class Reader implements Closeable{
        private final RandomAccessFile in;
        private final List<long[]> frames=new ArrayList<>(),audioFrames=new ArrayList<>();
        public final int fps,width,height;
        public Reader(Path path)throws IOException{
            in=new RandomAccessFile(path.toFile(),"r");
            try{
                if(in.length()>MAX_BYTES||in.length()<224||!tag(in).equals("RIFF"))throw new IOException("Invalid clip");
                in.seek(8);if(!tag(in).equals("AVI "))throw new IOException("Not AVI");
                in.seek(32);int micros=le(in);fps=Math.max(1,Math.min(120,(int)Math.round(1000000.0/Math.max(1,micros))));
                in.seek(64);width=le(in);height=le(in);
                if(width<1||width>2560||height<1||height>1440)throw new IOException("Unsupported dimensions");
                in.seek(12);if(!tag(in).equals("LIST"))throw new IOException("Unsupported AVI");long headerEnd=20L+Integer.toUnsignedLong(le(in));if(headerEnd<212||headerEnd>4096)throw new IOException("Unsupported header");in.seek(headerEnd);if(!tag(in).equals("LIST"))throw new IOException("Unsupported AVI");
                long end=in.getFilePointer()+4L+Integer.toUnsignedLong(le(in));
                if(!tag(in).equals("movi")||end>in.length())throw new IOException("Invalid movie");
                while(in.getFilePointer()+8<=end){
                    String t=tag(in);int size=le(in);long pos=in.getFilePointer();
                    if(size<0||size>16*1024*1024||pos+size+(size&1)>end)throw new IOException("Invalid chunk");
                    if(t.equals("00dc")){if(frames.size()>=72000)throw new IOException("Too many frames");frames.add(new long[]{pos,size});}
                    if(t.equals("01wb")){if(size>96000||(size&1)!=0||audioFrames.size()>=600)throw new IOException("Invalid audio");audioFrames.add(new long[]{pos,size});}
                    in.seek(pos+size+(size&1));
                }
                if(frames.isEmpty())throw new IOException("Empty video");
            }catch(IOException|RuntimeException e){in.close();throw e;}
        }
        public int count(){return frames.size();}
        public boolean hasAudio(){return !audioFrames.isEmpty();}
        public byte[] audioChunk(int i)throws IOException{long[] f=audioFrames.get(i);byte[] b=new byte[(int)f[1]];in.seek(f[0]);in.readFully(b);return b;}
        public int audioChunks(){return audioFrames.size();}
        public BufferedImage frame(int i)throws IOException{return frame(i,1);}
        public BufferedImage frame(int i,int subsample)throws IOException{
            long[] f=frames.get(i);byte[] data=new byte[(int)f[1]];in.seek(f[0]);in.readFully(data);
            try(var stream=ImageIO.createImageInputStream(new ByteArrayInputStream(data))){
                var readers=ImageIO.getImageReaders(stream);if(!readers.hasNext())throw new IOException("Invalid JPEG");
                var reader=readers.next();try{reader.setInput(stream);if(reader.getWidth(0)!=width||reader.getHeight(0)!=height)throw new IOException("Invalid JPEG size");var param=reader.getDefaultReadParam();param.setSourceSubsampling(Math.max(1,subsample),Math.max(1,subsample),0,0);return reader.read(0,param);}finally{reader.dispose();}
            }
        }
        @Override public void close()throws IOException{in.close();}
    }
    private static int le(RandomAccessFile in)throws IOException{return Integer.reverseBytes(in.readInt());}
    private static String tag(RandomAccessFile in)throws IOException{byte[] b=new byte[4];in.readFully(b);return new String(b,java.nio.charset.StandardCharsets.US_ASCII);}
}
