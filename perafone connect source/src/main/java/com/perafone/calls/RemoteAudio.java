package com.perafone.calls;
import com.perafone.bridge.AudioWire;
import java.io.*;
import java.net.*;
import java.util.Arrays;
import javax.sound.sampled.*;

/** Plays only the explicitly selected remote audio channel. Never captures local audio. */
final class RemoteAudio implements AutoCloseable {
    private final char[] password;
    private final int port;
    private volatile Socket socket;
    private volatile SourceDataLine line;
    private volatile boolean closed;
    private volatile String status="Connecting audio";
    RemoteAudio(int port,char[] password){if(port<1||port>65535)throw new IllegalArgumentException("Invalid audio port");this.port=port;this.password=password.clone();Thread.ofVirtual().name("Pera audio playback").start(this::run);}
    String status(){return status;}
    private void run(){
        try(Socket s=new Socket()){
            socket=s;if(closed)return;s.connect(new InetSocketAddress(InetAddress.getByName("127.0.0.1"),port),5000);s.setSoTimeout(8000);
            DataInputStream in=new DataInputStream(new BufferedInputStream(s.getInputStream()));DataOutputStream out=new DataOutputStream(s.getOutputStream());
            AudioWire.client(in,out,password);Arrays.fill(password,'\0');s.setSoTimeout(0);
            AudioFormat format=new AudioFormat(AudioWire.RATE,16,AudioWire.CHANNELS,true,false);
            SourceDataLine playback=AudioSystem.getSourceDataLine(format);line=playback;playback.open(format,AudioWire.RATE*4/10);if(closed)return;playback.start();status="Audio on";
            byte[] pcm=new byte[AudioWire.MAX_PACKET];
            while(!closed){int n=AudioWire.read(in,pcm);if(!closed)playback.write(pcm,0,n);}
        }catch(Exception e){if(!closed)status="Audio unavailable: "+e.getClass().getSimpleName();}
        finally{closed=true;Arrays.fill(password,'\0');SourceDataLine p=line;if(p!=null){p.stop();p.close();}line=null;socket=null;}
    }
    public void close(){closed=true;Arrays.fill(password,'\0');Socket s=socket;if(s!=null)try{s.close();}catch(IOException ignored){}SourceDataLine p=line;if(p!=null){p.stop();p.close();}}
}
