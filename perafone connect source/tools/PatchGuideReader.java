import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.nio.file.*;
import java.util.zip.*;
/** Apply the exact constructor replacement represented in DeveloperContent.java. */
public class PatchGuideReader implements Opcodes {
    public static void main(String[] args) throws Exception {
        String pkg="com/perafone/calls/",old="net/minecraft/world/item/WrittenBookItem",next=pkg+"GuideBookItem";
        try(ZipFile z=new ZipFile(args[0])){
            ClassNode c=new ClassNode();
            new ClassReader(z.getInputStream(z.getEntry(pkg+"DeveloperContent.class"))).accept(c,0);
            int allocations=0,constructors=0;
            for(MethodNode m:c.methods)for(AbstractInsnNode n:m.instructions){
                if(n instanceof TypeInsnNode t&&t.getOpcode()==NEW&&t.desc.equals(old)){t.desc=next;allocations++;}
                if(n instanceof MethodInsnNode call&&call.getOpcode()==INVOKESPECIAL&&call.owner.equals(old)&&call.name.equals("<init>")){
                    if(!call.desc.equals("(Lnet/minecraft/world/item/Item$Properties;)V"))throw new IllegalStateException("Unexpected constructor");
                    call.owner=next;constructors++;
                }
            }
            if(allocations!=1||constructors!=1)throw new IllegalStateException("Unexpected guide registration: "+allocations+"/"+constructors);
            ClassWriter w=new ClassWriter(0);c.accept(w);
            Path out=Path.of(args[1],pkg,"DeveloperContent.class");Files.createDirectories(out.getParent());Files.write(out,w.toByteArray());
            System.out.println("Guide registration now instantiates GuideBookItem, preserving its original registry ID.");
        }
    }
}
