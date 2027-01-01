import com.perafone.calls.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
public class CameraAudioShareTest {
    public static void main(String[] args)throws Exception{
        Path path=Path.of(args[0]);byte[] pcm=new byte[96000];
        for(int i=0;i<48000;i++){short s=(short)(Math.sin(i*2*Math.PI*440/48000)*10000);pcm[2*i]=(byte)s;pcm[2*i+1]=(byte)(s>>8);}
        try(var avi=new CameraAvi(path,320,180,30,true)){
            for(int i=0;i<30;i++)if(!avi.append(new BufferedImage(320,180,BufferedImage.TYPE_INT_RGB)))throw new AssertionError();
            avi.audio(pcm);
        }
        try(var r=new CameraAvi.Reader(path)){if(r.count()!=30||!r.hasAudio()||r.audioChunks()!=1||!Arrays.equals(r.audioChunk(0),pcm))throw new AssertionError("AV roundtrip");}
        UUID a=UUID.randomUUID(),b=UUID.randomUUID(),c=UUID.randomUUID();
        var t=new CameraShareRules.Transfer(a,b,50000,0);
        if(t.chunk(a,0,1000,1)||t.accept(c,1)||!t.accept(b,2)||t.chunk(c,0,1000,3)||t.chunk(a,1,1000,3)||!t.chunk(a,0,24576,3)||!t.chunk(a,24576,24576,4)||!t.chunk(a,49152,848,5)||!t.complete())throw new AssertionError("transfer rules");
        var expired=new CameraShareRules.Transfer(a,b,1024,0);if(expired.accept(b,1201))throw new AssertionError("expired offer");
        var rate=new CameraShareRules.Transfer(a,b,1024,0);rate.accept(b,1);
        if(!rate.chunk(a,0,1,2)||!rate.chunk(a,1,1,2)||rate.chunk(a,2,1,2))throw new AssertionError("Rate limit");
        try{new CameraShareRules.Transfer(a,b,CameraShareRules.MAX+1,0);throw new AssertionError("Size limit");}catch(IllegalArgumentException expected){}
        try(var mixer=new CameraAudio()){
            short[] tone=new short[960];Arrays.fill(tone,(short)16000);mixer.mix(a,tone);mixer.mix(b,tone);
            byte[] wave=mixer.pcm(30_000_000L);
            if(wave.length!=2880)throw new AssertionError("PCM length");
            boolean nonzero=false;for(byte v:wave)if(v!=0)nonzero=true;if(!nonzero)throw new AssertionError("PCM capture");
        }
        System.out.println("AVI PCM roundtrip, audio mixing, recipient consent, chunk ordering, size/rate limits and expiration passed");
    }
}
