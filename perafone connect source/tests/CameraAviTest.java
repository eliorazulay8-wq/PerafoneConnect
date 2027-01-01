import com.perafone.calls.CameraAvi;
import java.awt.image.BufferedImage;
import java.nio.file.*;
public class CameraAviTest{
    public static void main(String[] a)throws Exception{
        Path p=Path.of(a[0]);try(var writer=new CameraAvi(p,320,180,30)){
            for(int i=0;i<30;i++){var image=new BufferedImage(320,180,BufferedImage.TYPE_INT_RGB);image.setRGB(i,10,0xff0000);if(!writer.append(image))throw new AssertionError();}
            writer.measuredDuration(1000000000L);
        }
        try(var r=new CameraAvi.Reader(p)){if(r.count()!=30||r.fps!=30||r.width!=320||r.height!=180||r.frame(29)==null)throw new AssertionError();}
        System.out.println("Camera AVI round-trip passed");
    }
}
