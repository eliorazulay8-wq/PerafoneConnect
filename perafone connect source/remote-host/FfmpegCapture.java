import java.awt.Rectangle;
import java.io.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

/** Optional local capture backend. Never accepts commands from the viewer. */
final class FfmpegCapture implements AutoCloseable {
    static final int MAX_BYTES=3840*2160*4+65536;
    private final Process process;
    private byte[] latest;
    private long revision,delivered;
    private boolean closed;
    private String error;
    FfmpegCapture(List<String> command)throws IOException{
        process=new ProcessBuilder(command).redirectError(ProcessBuilder.Redirect.DISCARD).start();
        Thread.ofVirtual().name("Pera FFmpeg frame reader").start(this::read);
    }
    static List<String> desktopCommand(String executable,Rectangle bounds,int fps)throws IOException{
        if(executable.isBlank())throw new IOException("Select the FFmpeg executable");
        String os=System.getProperty("os.name").toLowerCase(Locale.ROOT);
        List<String> args=new ArrayList<>(List.of(executable,"-hide_banner","-loglevel","error","-nostdin"));
        String size=bounds.width+"x"+bounds.height;
        if(os.contains("win")){
            args.addAll(List.of("-f","gdigrab","-framerate",Integer.toString(fps),"-offset_x",Integer.toString(bounds.x),"-offset_y",Integer.toString(bounds.y),"-video_size",size,"-i","desktop"));
        }else if(os.contains("linux")){
            String display=System.getenv("DISPLAY");
            if(display==null||display.isBlank()||bounds.x<0||bounds.y<0)throw new IOException("FFmpeg requires an X11 display and nonnegative capture origin; use Java capture otherwise");
            args.addAll(List.of("-f","x11grab","-framerate",Integer.toString(fps),"-video_size",size,"-i",display+"+"+bounds.x+","+bounds.y));
        }else throw new IOException("Optional FFmpeg capture supports Windows or Linux X11; use Java capture on other systems");
        args.addAll(outputArgs());return args;
    }
    static List<String> outputArgs(){return List.of("-an","-c:v","mjpeg","-threads","2","-q:v","5","-pix_fmt","yuvj420p","-f","image2pipe","pipe:1");}
    private void read(){
        try(var in=new BufferedInputStream(process.getInputStream(),65536)){
            while(true){byte[] frame=readJpeg(in);synchronized(this){if(closed)return;latest=frame;revision++;notifyAll();}}
        }catch(IOException ex){synchronized(this){if(!closed)error=Objects.toString(ex.getMessage(),"FFmpeg capture stopped");notifyAll();}}
    }
    /** Parse JPEG segments and entropy data, including stuffed bytes and restart markers. */
    static byte[] readJpeg(InputStream in)throws IOException{
        ByteArrayOutputStream out=new ByteArrayOutputStream(262144);
        int a=in.read(),b=in.read();if(a!=255||b!=216)throw new IOException("FFmpeg stopped or emitted invalid JPEG");out.write(a);out.write(b);
        boolean scan=false;
        while(out.size()<MAX_BYTES){
            int value=one(in,out);
            if(scan&&value!=255)continue;
            if(value!=255)throw new IOException("Invalid JPEG marker");
            int marker;do{marker=one(in,out);}while(marker==255);
            if(scan&&(marker==0||marker>=208&&marker<=215))continue;
            if(marker==217)return out.toByteArray();
            if(marker==216||marker==0)throw new IOException("Invalid JPEG segment");
            if(marker==1)continue;
            int length=(one(in,out)<<8)|one(in,out);if(length<2||out.size()+length-2>MAX_BYTES)throw new IOException("JPEG segment exceeds limit");
            byte[] segment=in.readNBytes(length-2);if(segment.length!=length-2)throw new EOFException("Incomplete JPEG segment");out.write(segment);
            scan=marker==218;
        }
        throw new IOException("JPEG frame exceeds limit");
    }
    private static int one(InputStream in,ByteArrayOutputStream out)throws IOException{if(out.size()>=MAX_BYTES)throw new IOException("JPEG frame exceeds limit");int n=in.read();if(n<0)throw new EOFException("FFmpeg capture ended");out.write(n);return n;}
    synchronized byte[] next()throws IOException{
        long end=System.nanoTime()+TimeUnit.SECONDS.toNanos(5);
        while(!closed&&error==null&&revision==delivered){long left=end-System.nanoTime();if(left<=0)throw new IOException("FFmpeg frame timeout");try{TimeUnit.NANOSECONDS.timedWait(this,left);}catch(InterruptedException ex){Thread.currentThread().interrupt();throw new IOException("Capture interrupted",ex);}}
        if(closed)throw new IOException("Capture stopped");if(revision==delivered||latest==null)throw new IOException(error==null?"No capture frame":error);
        delivered=revision;return latest;
    }
    @Override public synchronized void close(){if(closed)return;closed=true;notifyAll();process.destroyForcibly();}
}
