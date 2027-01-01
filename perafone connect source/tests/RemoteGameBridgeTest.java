package com.perafone.calls;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.BooleanSupplier;
/** Uses the real RFB client and companion host protocol with a deterministic fake display. */
public class RemoteGameBridgeTest {
    static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
    static void waitFor(BooleanSupplier test,String msg)throws Exception{long end=System.nanoTime()+TimeUnit.SECONDS.toNanos(5);while(!test.getAsBoolean()&&System.nanoTime()<end)Thread.sleep(20);check(test.getAsBoolean(),msg);}
    static class FakeDisplay implements PeraLinkHost.Desktop {
        volatile int mask,x,y,key,relX,relY;volatile boolean down,released;
        public int width(){return 4;}public int height(){return 3;}
        public int[] capture(){int[] p=new int[12];Arrays.fill(p,0xff123456);p[1]=0xffe01020;return p;}
        public void pointer(int m,int a,int b){mask=m;x=a;y=b;}
        public void relative(int m,int dx,int dy){mask=m;relX=dx;relY=dy;}
        public void key(int k,boolean d){key=k;down=d;}
        public void release(){released=true;mask=0;down=false;}
    }
    public static void main(String[] args)throws Exception{
        FakeDisplay d=new FakeDisplay();String password="Test1234";
        try(var host=new PeraLinkHost.Host(0,d,password.toCharArray(),true,s->{})){
            try(var denied=new RemoteFramebuffer(host.port(),"Wrong123".toCharArray())){
                waitFor(()->denied.status().contains("authentication failed"),"wrong password must be rejected");check(!denied.ready(),"unauthenticated viewer accepted");
            }
            try(var viewer=new RemoteFramebuffer(host.port(),password.toCharArray())){
                waitFor(()->viewer.latest()!=null,"no video frame: "+viewer.status());var frame=viewer.latest();
                check(frame.width()==4&&frame.height()==3,"frame dimensions");
                check(frame.abgr()[0]==0xff563412&&frame.abgr()[1]==0xff2010e0,"correct RGB to ABGR conversion");
                check(viewer.supportsRelative(),"relative extension negotiated");viewer.relative(0,15,-8);waitFor(()->d.relX==15&&d.relY==-8,"relative mouse delivery");
                viewer.pointer(1,2,1);waitFor(()->d.mask==1&&d.x==2&&d.y==1,"mouse press");
                viewer.pointer(0,2,1);waitFor(()->d.mask==0,"mouse release");
                int k=RemoteKeys.keysym(87);viewer.key(k,true);waitFor(()->d.key=='w'&&d.down,"keyboard press");
                viewer.key(k,false);waitFor(()->!d.down,"keyboard release");
                long revision=frame.revision();waitFor(()->viewer.latest().revision()>revision,"live updates");
            }
            waitFor(()->d.released,"host input released on disconnect");
        }
        FakeDisplay viewOnly=new FakeDisplay();try(var host=new PeraLinkHost.Host(0,viewOnly,password.toCharArray(),false,false,s->{});var viewer=new RemoteFramebuffer(host.port(),password.toCharArray())){
            waitFor(()->viewer.latest()!=null,"view-only video");
            viewer.pointer(1,2,2);viewer.key('w',true);Thread.sleep(400);check(viewOnly.mask==0&&viewOnly.key==0,"view-only host must reject controls");
        }
        check(RemoteFramebuffer.intervalNanos(120)==8333333L&&RemoteFramebuffer.intervalNanos(144)==6944444L,"120/144 frame interval");
        for(int[] size:new int[][]{{1920,1080},{2560,1440},{3840,2160}}){
            FakeDisplay large=new FakeDisplay(){
                public int width(){return size[0];}public int height(){return size[1];}
                public int[] capture(){int[] p=new int[width()*height()];Arrays.fill(p,0xff123456);return p;}
            };
            try(var host=new PeraLinkHost.Host(0,large,password.toCharArray(),true,s->{});var viewer=new RemoteFramebuffer(host.port(),password.toCharArray(),144,true)){
                waitFor(()->viewer.latest()!=null,"JPEG frame: "+viewer.status());
                var frame=viewer.latest();check(frame.jpeg()!=null&&frame.abgr()==null&&viewer.targetFps()==144,"JPEG and 144 target negotiated");
                var image=javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(frame.jpeg()));
                check(image.getWidth()==size[0]&&image.getHeight()==size[1],"actual JPEG resolution");
                int c=image.getRGB(100,100);check(Math.abs(((c>>16)&255)-18)<5&&Math.abs(((c>>8)&255)-52)<5&&Math.abs((c&255)-86)<5,"JPEG color");
                waitFor(()->viewer.latest().revision()>frame.revision(),"JPEG live updates");
                System.out.println("JPEG "+size[0]+"x"+size[1]+" frame: "+frame.jpeg().length+" bytes (synthetic solid color; not game benchmark)");
            }
        }
        System.out.println("Actual loopback RFB client and host passed: auth rejection, zlib and raw video frames, pixel conversion, live updates, relative mouse, mouse/keyboard, disconnect and host view-only enforcement.");
    }
}
