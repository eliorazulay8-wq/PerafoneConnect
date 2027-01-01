package com.perafone.calls;

import javax.sound.sampled.*;
import java.util.*;

/** Bounded 48 kHz mono PCM mixer. No audio is captured until explicit start. */
public final class CameraAudio implements AutoCloseable {
    public static final int RATE=48000, MAX_SAMPLES=RATE*600;
    public static final AudioFormat FORMAT=new AudioFormat(RATE,16,1,true,false);
    private final short[] samples=new short[MAX_SAMPLES];
    private final Map<UUID,Integer> cursors=new HashMap<>();
    private final long start=System.nanoTime();
    private volatile boolean active=true;
    private volatile TargetDataLine microphone;
    private volatile String error="";
    private static final UUID MIC=new UUID(0,1);
    public String error(){return error;}
    public synchronized void mix(UUID channel,short[] pcm){
        if(!active||pcm==null||pcm.length==0||pcm.length>4800)return;
        int now=(int)Math.min(MAX_SAMPLES,Math.max(0,(System.nanoTime()-start)*RATE/1000000000L-pcm.length));
        if(!cursors.containsKey(channel)&&cursors.size()>=128)return;
        int cursor=cursors.getOrDefault(channel,now);
        if(Math.abs(cursor-now)>RATE/5)cursor=now;
        for(int i=0;i<pcm.length&&cursor+i<MAX_SAMPLES;i++){
            int n=samples[cursor+i]+pcm[i];samples[cursor+i]=(short)Math.max(Short.MIN_VALUE,Math.min(Short.MAX_VALUE,n));
        }
        cursors.put(channel,Math.min(MAX_SAMPLES,cursor+pcm.length));
    }
    public void startMic(){
        Thread thread=new Thread(()->{
            try{
                TargetDataLine line=AudioSystem.getTargetDataLine(FORMAT);
                try(line){line.open(FORMAT,3840);microphone=line;if(!active)return;line.start();
                    byte[] bytes=new byte[1920];
                    while(active){
                        int n=line.read(bytes,0,bytes.length);if(n<=0)break;
                        short[] pcm=new short[n/2];for(int i=0;i<pcm.length;i++)pcm[i]=(short)((bytes[i*2]&255)|(bytes[i*2+1]<<8));
                        mix(MIC,pcm);
                    }
                }
            }catch(Exception ex){if(active)error="Microphone unavailable";}
            finally{microphone=null;}
        },"Pera-camera-microphone");thread.setDaemon(true);thread.start();
    }
    public synchronized byte[] pcm(long durationNanos){
        int count=(int)Math.min(MAX_SAMPLES,Math.max(0,durationNanos*RATE/1000000000L));
        byte[] bytes=new byte[count*2];for(int i=0;i<count;i++){bytes[i*2]=(byte)samples[i];bytes[i*2+1]=(byte)(samples[i]>>>8);}return bytes;
    }
    @Override public void close(){active=false;TargetDataLine line=microphone;if(line!=null){try{line.stop();line.close();}catch(RuntimeException ignored){}}}
}
