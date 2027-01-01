package com.perafone.calls;
import javax.sound.sampled.*;
import java.nio.file.Path;

/** Playback has its own reader and line, never blocks the client renderer. */
final class CameraAudioPlayback implements AutoCloseable {
    private volatile boolean active=true;
    private volatile SourceDataLine line;
    void play(Path clip){
        Thread worker=new Thread(()->{
            try(var reader=new CameraAvi.Reader(clip)){
                if(!reader.hasAudio()||!active)return;
                try(SourceDataLine device=AudioSystem.getSourceDataLine(CameraAudio.FORMAT)){
                    device.open(CameraAudio.FORMAT,9600);line=device;if(!active)return;device.start();
                    for(int i=0;i<reader.audioChunks()&&active;i++){byte[] pcm=reader.audioChunk(i);for(int at=0;at<pcm.length&&active;){int n=device.write(pcm,at,Math.min(1920,pcm.length-at));if(n<=0)break;at+=n;}}
                    if(active)device.drain();
                }
            }catch(Exception ignored){}finally{line=null;}
        },"Pera-camera-playback");worker.setDaemon(true);worker.start();
    }
    @Override public void close(){active=false;var device=line;if(device!=null){try{device.stop();device.flush();device.close();}catch(RuntimeException ignored){}}}
}
