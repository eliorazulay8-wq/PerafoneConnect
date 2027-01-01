package com.perafone.calls;
import java.io.*;
import java.net.*;
import java.util.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
public class ExtendedCompatibilityTest {
    static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
    static void pixel(DataOutputStream o,int rgb)throws IOException{o.writeByte(rgb);o.writeByte(rgb>>8);o.writeByte(rgb>>16);o.writeByte(0);}
    static void rect(DataOutputStream o,int x,int y,int w,int h,int enc)throws IOException{o.writeShort(x);o.writeShort(y);o.writeShort(w);o.writeShort(h);o.writeInt(enc);}
    static void testLegacy()throws Exception{
        try(var server=new ServerSocket(0,1,InetAddress.getByName("127.0.0.1"))){
            var error=new java.util.concurrent.atomic.AtomicReference<Throwable>();
            var thread=Thread.ofVirtual().start(()->{try(var socket=server.accept()){
                var in=new DataInputStream(socket.getInputStream());var o=new DataOutputStream(socket.getOutputStream());
                o.writeBytes("RFB 003.003\n");o.flush();check(new String(in.readNBytes(12)).equals("RFB 003.003\n"),"3.3 version");o.writeInt(2);byte[] challenge=new byte[16];o.write(challenge);o.flush();
                check(Arrays.equals(in.readNBytes(16),RemoteFramebuffer.authResponse("Test1234".toCharArray(),challenge)),"3.3 authentication");o.writeInt(0);o.flush();in.readUnsignedByte();
                o.writeShort(20);o.writeShort(16);o.write(new byte[16]);o.writeInt(4);o.writeBytes("Test");o.flush();
                check(in.readUnsignedByte()==0,"pixel format");in.readNBytes(19);check(in.readUnsignedByte()==2,"encoding request");in.readUnsignedByte();int count=in.readUnsignedShort();Set<Integer> types=new HashSet<>();for(int i=0;i<count;i++)types.add(in.readInt());check(types.containsAll(Set.of(0,1,2,5,6,-223)),"advertised encodings");check(in.readUnsignedByte()==3,"request");in.readNBytes(9);
                o.writeByte(0);o.writeByte(0);o.writeShort(3);
                rect(o,0,0,20,16,5);o.writeByte(14);pixel(o,0x0000ff);pixel(o,0xff0000);o.writeByte(1);o.writeByte(0x11);o.writeByte(0x11);o.writeByte(0);
                rect(o,4,4,4,4,2);o.writeInt(1);pixel(o,0x0000ff);pixel(o,0x00ff00);o.writeShort(1);o.writeShort(1);o.writeShort(2);o.writeShort(2);
                rect(o,8,8,4,4,1);o.writeShort(4);o.writeShort(4);o.flush();Thread.sleep(600);
            }catch(Throwable t){error.set(t);}});
            try(var viewer=new RemoteFramebuffer(server.getLocalPort(),"Test1234".toCharArray(),240,true)){
                RemoteGameBridgeTest.waitFor(()->viewer.latest()!=null,"3.3 / Hextile, RRE, CopyRect update: "+viewer.status());
                var f=viewer.latest();int[] p=f.abgr();check(p[0]==0xffff0000&&p[21]==0xff0000ff&&p[19]==0xffff0000,"Hextile colors and inherited background");
                check(p[5*20+5]==0xff00ff00&&p[9*20+9]==0xff00ff00,"RRE and CopyRect");
                check(viewer.targetFps()==240&&!viewer.supportsRelative(),"legacy fallback");
            }thread.join();if(error.get()!=null)throw new AssertionError(error.get());
        }
    }
    static void testBounds()throws Exception{
        int[] p=new int[16];for(int i=0;i<p.length;i++)p[i]=i;
        RfbRectangles.copy(new DataInputStream(new ByteArrayInputStream(new byte[]{0,0,0,0})),p,4,4,0,1,4,3);
        check(p[4]==0&&p[8]==4&&p[12]==8,"overlapping copy");
        try{RfbRectangles.hextile(new DataInputStream(new ByteArrayInputStream(new byte[]{0})),p,4,0,0,4,4);throw new AssertionError("missing bg accepted");}catch(IOException expected){}
        try{RfbRectangles.copy(new DataInputStream(new ByteArrayInputStream(new byte[]{0,4,0,0})),p,4,4,0,0,4,4);throw new AssertionError("invalid copy accepted");}catch(IOException expected){}
    }
    static void testFfmpeg()throws Exception{
        List<String> cmd=new ArrayList<>(List.of("ffmpeg","-hide_banner","-loglevel","error","-nostdin","-re","-f","lavfi","-i","testsrc2=size=320x180:rate=30","-frames:v","30"));
        cmd.addAll(FfmpegCapture.outputArgs());
        try(var capture=new FfmpegCapture(cmd)){
            byte[] a=capture.next(),b=capture.next();BufferedImage img=ImageIO.read(new ByteArrayInputStream(b));check(img.getWidth()==320&&img.getHeight()==180,"ffmpeg JPEG dimensions");check(!Arrays.equals(a,b),"live FFmpeg frames");
        }
    }
    static void testResponsiveInput()throws Exception{
        var gate=new java.util.concurrent.CountDownLatch(1);var captureStarted=new java.util.concurrent.CountDownLatch(1);
        RemoteGameBridgeTest.FakeDisplay d=new RemoteGameBridgeTest.FakeDisplay(){
            public byte[] jpegFrame()throws IOException{captureStarted.countDown();try{gate.await();}catch(InterruptedException e){throw new IOException(e);}return null;}
        };
        try(var host=new PeraLinkHost.Host(0,d,"Test1234".toCharArray(),true,s->{});var viewer=new RemoteFramebuffer(host.port(),"Test1234".toCharArray(),120,true)){
            try{check(captureStarted.await(3,java.util.concurrent.TimeUnit.SECONDS),"capture started");viewer.key('w',true);RemoteGameBridgeTest.waitFor(()->d.key=='w'&&d.down,"input while capture blocked");}
            finally{gate.countDown();}
        }
    }
    public static void main(String[] args)throws Exception{
        testLegacy();testBounds();testFfmpeg();testResponsiveInput();
        check(RemoteFramebuffer.intervalNanos(240)==4166666L,"240 pacing");System.out.println("RFB 3.3 authenticated transport + Hextile/RRE/CopyRect, bounds, 240 target and real FFmpeg image2pipe synthetic frames and independent input during blocked capture passed.");
    }
}
