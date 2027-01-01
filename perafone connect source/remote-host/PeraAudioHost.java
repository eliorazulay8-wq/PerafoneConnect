import com.perafone.bridge.AudioWire;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.function.*;
import javax.sound.sampled.*;

/** Optional, explicitly selected audio input. Never silently falls back to a mic. */
final class PeraAudioHost implements AutoCloseable {
    static final AudioFormat FORMAT=new AudioFormat(AudioWire.RATE,16,AudioWire.CHANNELS,true,false);
    record Device(Mixer.Info info){public String toString(){return info.getName()+" — "+info.getDescription();}}
    interface Capture extends AutoCloseable {int read(byte[] bytes)throws Exception;void close();}
    interface Factory {Capture open()throws Exception;}
    private final ServerSocket server;
    private final char[] password;
    private final Factory factory;
    private final BooleanSupplier videoAuthorized;
    private volatile boolean closed;private volatile Socket client;private volatile Capture capture;
    static Device[] devices(){ArrayList<Device> result=new ArrayList<>();for(Mixer.Info i:AudioSystem.getMixerInfo()){try{if(AudioSystem.getMixer(i).isLineSupported(new DataLine.Info(TargetDataLine.class,FORMAT)))result.add(new Device(i));}catch(Exception ignored){}}return result.toArray(Device[]::new);}
    static Factory factory(Device device){return ()->{TargetDataLine line=(TargetDataLine)AudioSystem.getMixer(device.info()).getLine(new DataLine.Info(TargetDataLine.class,FORMAT));line.open(FORMAT,AudioWire.RATE*4/10);line.start();return new Capture(){public int read(byte[] bytes){return line.read(bytes,0,bytes.length);}public void close(){line.stop();line.close();}};};}
    PeraAudioHost(int port,char[] password,Factory factory,BooleanSupplier videoAuthorized)throws IOException{
        this.password=password.clone();this.factory=factory;this.videoAuthorized=videoAuthorized;server=new ServerSocket();server.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"),port),1);Thread.ofVirtual().name("PeraLink audio host").start(this::run);
    }
    int port(){return server.getLocalPort();}
    private void run(){while(!closed){try(Socket s=server.accept()){
        client=s;s.setSoTimeout(5000);s.setTcpNoDelay(true);DataInputStream in=new DataInputStream(s.getInputStream());DataOutputStream out=new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));
        if(!AudioWire.server(in,out,password)||!videoAuthorized.getAsBoolean())continue;
        Capture active=factory.open();capture=active;try(active){byte[] pcm=new byte[3840];while(!closed&&videoAuthorized.getAsBoolean()){int n=active.read(pcm);if(n<0)break;if(n>=4)AudioWire.write(out,pcm,n-n%4);}}
    }catch(Exception ignored){}finally{capture=null;client=null;}}}
    public void close(){closed=true;Arrays.fill(password,'\0');try{server.close();}catch(IOException ignored){}Socket s=client;if(s!=null)try{s.close();}catch(IOException ignored){}Capture c=capture;if(c!=null)c.close();}
}
