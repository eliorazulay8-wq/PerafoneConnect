import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.nio.file.*;
import java.util.zip.*;
public class PatchUpdateLaptop implements Opcodes {
 public static void main(String[] args)throws Exception{
  String pkg="com/perafone/calls/",path=pkg+"DeveloperContent.class";
  ClassNode c=new ClassNode();
  try(ZipFile z=new ZipFile(args[0])){new ClassReader(z.getInputStream(z.getEntry(path))).accept(c,0);}
  int count=0;
  for(MethodNode m:c.methods)if(m.name.equals("init")&&m.desc.equals("(Lnet/neoforged/bus/api/IEventBus;)V"))for(AbstractInsnNode n:m.instructions.toArray())if(n.getOpcode()==RETURN){
    m.instructions.insertBefore(n,new MethodInsnNode(INVOKESTATIC,pkg+"UpdateLaptopContent","init","()V",false));count++;
  }
  if(count!=1)throw new IllegalStateException("Unexpected patch count "+count);
  ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);Path out=Path.of(args[1],path);Files.createDirectories(out.getParent());Files.write(out,w.toByteArray());
 }
}
