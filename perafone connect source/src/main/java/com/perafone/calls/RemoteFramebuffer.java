package com.perafone.calls;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.*;
import java.util.concurrent.*;
import javax.crypto.Cipher;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.util.zip.Inflater;
import java.util.zip.DataFormatException;
import javax.crypto.spec.SecretKeySpec;

/** Minimal RFB 3.8/3.7 client. Only connects to loopback, explicitly from local UI. */
final class RemoteFramebuffer implements AutoCloseable {
    static final int MAX_WIDTH=3840,MAX_HEIGHT=2160;
    static final int JPEG=-31001;
    record Frame(int width,int height,int[] abgr,byte[] jpeg,long revision){
        Frame(int width,int height,int[] abgr,long revision){this(width,height,abgr,null,revision);}
    }
    static long intervalNanos(int fps){return 1_000_000_000L/Math.max(15,Math.min(240,fps));}
    private final boolean preferJpeg;
    private volatile boolean jpegActive;
    String videoMode(){return jpegActive?"JPEG":"RFB";}
    int targetFps(){return fps;}
    private final int port,fps;
    private char[] password;
    private volatile Socket socket;
    private volatile boolean closed,ready,relativeSupported,launcherSupported;
    private volatile String status="Connecting...";
    private volatile Frame latest;
    private volatile int width,height;
    private int[] pixels;
    private final Inflater inflater=new Inflater();
    private long revision;
    private final ArrayBlockingQueue<byte[]> input=new ArrayBlockingQueue<>(256);
    private static final byte[] VERSION_38="RFB 003.008\n".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] VERSION_33="RFB 003.003\n".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] VERSION_37="RFB 003.007\n".getBytes(StandardCharsets.US_ASCII);

    RemoteFramebuffer(int port,char[] password){this(port,password,30);}
    RemoteFramebuffer(int port,char[] password,int fps){this(port,password,fps,false);}
    RemoteFramebuffer(int port,char[] password,int fps,boolean preferJpeg){
        if(port<1||port>65535||password.length<1||password.length>8)throw new IllegalArgumentException("Use a port and 1-8 character VNC password");
        for(char c:password)if(c>255)throw new IllegalArgumentException("VNC password must use Latin-1 characters");
        this.port=port;this.fps=Math.max(15,Math.min(240,fps));this.preferJpeg=preferJpeg;this.password=password.clone();
        Thread.ofVirtual().name("Pera RFB reader").start(this::run);
    }
    Frame latest(){return latest;}
    String status(){return status;}
    boolean ready(){return ready&&!closed;}
    boolean finished(){return closed;}
    boolean supportsLauncher(){return launcherSupported&&ready();}
    void openMinecraftLauncher(){if(supportsLauncher())enqueue(new byte[]{(byte)251});}
    boolean supportsRelative(){return relativeSupported&&ready();}
    private static byte[] readBytes(DataInputStream in,int n)throws IOException{byte[] b=new byte[n];in.readFully(b);return b;}
    private static String boundedText(DataInputStream in,int max)throws IOException{int length=in.readInt();if(length<0||length>max)throw new IOException("Invalid server text length");return new String(readBytes(in,length),StandardCharsets.UTF_8);}
    private static byte reverse(byte a){return (byte)(Integer.reverse(a&255)>>>24);}
    static byte[] authResponse(char[] password,byte[] challenge)throws GeneralSecurityException{
        byte[] key=new byte[8];for(int i=0;i<password.length&&i<8;i++)key[i]=reverse((byte)password[i]);
        try{Cipher cipher=Cipher.getInstance("DES/ECB/NoPadding");cipher.init(Cipher.ENCRYPT_MODE,new SecretKeySpec(key,"DES"));return cipher.doFinal(challenge);}finally{Arrays.fill(key,(byte)0);}
    }
    private void run(){
        try(Socket s=new Socket()){
            socket=s;if(closed)return;
            s.connect(new InetSocketAddress(InetAddress.getByName("127.0.0.1"),port),5000);
            s.setSoTimeout(8000);s.setTcpNoDelay(true);
            DataInputStream in=new DataInputStream(new BufferedInputStream(s.getInputStream(),65536));
            DataOutputStream out=new DataOutputStream(new BufferedOutputStream(s.getOutputStream(),65536));
            byte[] version=readBytes(in,12);boolean v38=Arrays.equals(version,VERSION_38);
            boolean v33=Arrays.equals(version,VERSION_33);
            if(!v38&&!v33&&!Arrays.equals(version,VERSION_37))throw new IOException("RFB 3.3, 3.7 or 3.8 required");
            out.write(version);out.flush();
            if(v33){int security=in.readInt();if(security==0)throw new IOException("Server rejected connection: "+boundedText(in,1024));if(security!=2)throw new IOException("VNC password authentication required");}
            else{int count=in.readUnsignedByte();if(count==0)throw new IOException("Server rejected connection: "+boundedText(in,1024));
                byte[] types=readBytes(in,count);boolean auth=false;for(byte b:types)if(b==2)auth=true;
                if(!auth)throw new IOException("Server must offer password authentication (VNC type 2)");out.writeByte(2);out.flush();}
            byte[] challenge=readBytes(in,16),response=authResponse(password,challenge);out.write(response);out.flush();Arrays.fill(response,(byte)0);Arrays.fill(password,'\0');
            int result=in.readInt();if(result!=0)throw new IOException("VNC authentication failed"+(v38?": "+boundedText(in,1024):""));
            out.writeByte(1);out.flush(); // Shared session; don't disconnect other viewers.
            resize(in.readUnsignedShort(),in.readUnsignedShort());
            readBytes(in,16);String name=boundedText(in,4096);launcherSupported=name.equals("PeraLink Game Desktop; relative-v1; jpeg-v1; minecraft-launcher-v1");
            boolean jpegSupported=launcherSupported||name.equals("PeraLink Game Desktop; relative-v1; jpeg-v1");
            relativeSupported=jpegSupported||name.equals("PeraLink Game Desktop; relative-v1");
            jpegActive=jpegSupported&&preferJpeg;
            // Request little-endian 32bpp true color (B,G,R,padding on wire).
            out.writeByte(0);out.write(new byte[3]);out.writeByte(32);out.writeByte(24);out.writeByte(0);out.writeByte(1);
            out.writeShort(255);out.writeShort(255);out.writeShort(255);out.writeByte(16);out.writeByte(8);out.writeByte(0);out.write(new byte[3]);
            out.writeByte(2);out.writeByte(0);out.writeShort(jpegActive?7:6);if(jpegActive)out.writeInt(JPEG);out.writeInt(6);out.writeInt(5);out.writeInt(1);out.writeInt(2);out.writeInt(0);out.writeInt(-223);out.flush();
            long requested=System.nanoTime();request(out,false);s.setSoTimeout(0);ready=true;status="Connected: "+clean(name);
            Thread.ofVirtual().name("Pera RFB input").start(()->writeInput(out));
            while(!closed){
                int type=in.readUnsignedByte();
                switch(type){
                    case 0 -> {
                        in.readUnsignedByte();int rectangles=in.readUnsignedShort();if(rectangles>4096)throw new IOException("Too many framebuffer rectangles");
                        boolean resized=false;long total=0;byte[] jpeg=null;
                        for(int i=0;i<rectangles;i++){
                            int x=in.readUnsignedShort(),y=in.readUnsignedShort(),w=in.readUnsignedShort(),h=in.readUnsignedShort(),encoding=in.readInt();
                            if(encoding==-223){resize(w,h);resized=true;continue;}
                            if(encoding==JPEG){
                                if(!jpegActive||rectangles!=1||x!=0||y!=0||w!=width||h!=height)throw new IOException("Invalid JPEG frame");
                                int length=in.readInt();if(length<1||length>MAX_WIDTH*MAX_HEIGHT*4+65536)throw new IOException("Invalid JPEG size");
                                jpeg=readBytes(in,length);checkJpeg(jpeg,w,h);continue;
                            }
                            
                            if(w==0||h==0||x+w>width||y+h>height)throw new IOException("Framebuffer rectangle out of bounds");
                            total+=(long)w*h;if(total>(long)MAX_WIDTH*MAX_HEIGHT*4)throw new IOException("Framebuffer update too large");
                            switch(encoding){
                                case 0,6 -> RfbRectangles.raw(encoding==6?inflate(in,w*h*4):readBytes(in,w*h*4),pixels,width,x,y,w,h);
                                case 1 -> RfbRectangles.copy(in,pixels,width,height,x,y,w,h);
                                case 2 -> RfbRectangles.rre(in,pixels,width,x,y,w,h);
                                case 5 -> RfbRectangles.hextile(in,pixels,width,x,y,w,h);
                                default -> throw new IOException("Unsupported framebuffer encoding "+encoding);
                            }
                        }
                        if(jpeg!=null)latest=new Frame(width,height,null,jpeg,++revision);
                        else if(rectangles>0)latest=new Frame(width,height,pixels.clone(),++revision);
                        long wait=intervalNanos(fps)-(System.nanoTime()-requested);
                        if(wait>0)TimeUnit.NANOSECONDS.sleep(wait);
                        requested=System.nanoTime();request(out,!resized&&!jpegActive);
                    }
                    case 2 -> {} // Bell ignored.
                    case 3 -> {readBytes(in,3);int n=in.readInt();if(n<0||n>65536)throw new IOException("Clipboard message too large");readBytes(in,n);} // Never copy remote clipboard.
                    default -> throw new IOException("Unsupported RFB message "+type);
                }
            }
        }catch(Exception e){if(!closed)status="Disconnected: "+clean(Objects.toString(e.getMessage(),e.getClass().getSimpleName()));}
        finally {ready=false;closed=true;Arrays.fill(password,'\0');input.clear();socket=null;inflater.end();}
    }
    private static void checkJpeg(byte[] bytes,int w,int h)throws IOException{
        try(var input=new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))){
            var readers=ImageIO.getImageReadersByFormatName("JPEG");
            if(!readers.hasNext())throw new IOException("JPEG reader unavailable");
            var reader=readers.next();
            try{reader.setInput(input,true,true);if(reader.getWidth(0)!=w||reader.getHeight(0)!=h)throw new IOException("JPEG dimensions mismatch");}finally{reader.dispose();}
        }
    }
    private byte[] inflate(DataInputStream in,int expected)throws IOException,DataFormatException{
        int length=in.readInt();if(length<1||length>MAX_WIDTH*MAX_HEIGHT*4+65536)throw new IOException("Invalid compressed rectangle size");
        byte[] compressed=readBytes(in,length),raw=new byte[expected];inflater.setInput(compressed);int offset=0;
        while(offset<expected){int n=inflater.inflate(raw,offset,expected-offset);if(n==0)throw new IOException("Truncated zlib rectangle");offset+=n;}
        // Consume SYNC_FLUSH trailer without permitting extra decompressed bytes.
        byte[] extra=new byte[1];while(!inflater.needsInput()&&!inflater.finished()){
            int before=inflater.getRemaining();if(inflater.inflate(extra)!=0)throw new IOException("Oversized zlib rectangle");
            if(inflater.getRemaining()==before&&!inflater.needsInput()&&!inflater.finished())throw new IOException("Invalid zlib trailer");
        }
        if(inflater.finished()){if(inflater.getRemaining()!=0)throw new IOException("Unexpected zlib trailing bytes");inflater.reset();}
        return raw;
    }
    private static String clean(String s){String a=s.replaceAll("[\\p{Cntrl}§]"," ");return a.substring(0,Math.min(a.length(),180));}
    private void resize(int w,int h)throws IOException{if(w<1||h<1||w>MAX_WIDTH||h>MAX_HEIGHT)throw new IOException("Set remote desktop to 3840x2160 or smaller");width=w;height=h;pixels=new int[w*h];Arrays.fill(pixels,0xff000000);}
    private void request(DataOutputStream out,boolean incremental)throws IOException{
        synchronized(out){out.writeByte(3);out.writeByte(incremental?1:0);out.writeShort(0);out.writeShort(0);out.writeShort(width);out.writeShort(height);out.flush();}
    }
    private void writeInput(DataOutputStream out){
        try{while(!closed){byte[] packet=input.poll(300,TimeUnit.MILLISECONDS);if(packet!=null)synchronized(out){out.write(packet);out.flush();}}}
        catch(Exception e){if(!closed){status="Input connection lost";close();}}
    }
    private void enqueue(byte[] bytes){if(!ready())return;if(!input.offer(bytes)){status="Input queue overloaded; disconnected";close();}}
    void pointer(int mask,int x,int y){if(x<0||y<0||x>=width||y>=height)return;enqueue(new byte[]{5,(byte)mask,(byte)(x>>8),(byte)x,(byte)(y>>8),(byte)y});}
    void relative(int mask,int dx,int dy){if(!supportsRelative())return;dx=Math.max(-2048,Math.min(2048,dx));dy=Math.max(-2048,Math.min(2048,dy));enqueue(new byte[]{(byte)250,(byte)mask,(byte)(dx>>8),(byte)dx,(byte)(dy>>8),(byte)dy});}
    void key(int keysym,boolean down){if(keysym==0)return;enqueue(new byte[]{4,(byte)(down?1:0),0,0,(byte)(keysym>>24),(byte)(keysym>>16),(byte)(keysym>>8),(byte)keysym});}
    @Override public void close(){closed=true;ready=false;Arrays.fill(password,'\0');input.clear();Socket s=socket;if(s!=null)try{s.close();}catch(IOException ignored){}}
}
