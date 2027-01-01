import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.nio.file.*;
import java.util.zip.*;
public class PatchAiConfig implements Opcodes {
 public static void main(String[] args)throws Exception{
  String pkg="com/perafone/calls/",path=pkg+"PerafoneNativeApps.class";ClassNode c=new ClassNode();
  try(ZipFile z=new ZipFile(args[0])){new ClassReader(z.getInputStream(z.getEntry(path))).accept(c,0);}
  int count=0;

  for(MethodNode m:c.methods)if(m.desc.equals("()V")&&m.name.startsWith("lambda$")&&java.util.Arrays.stream(m.instructions.toArray()).filter(n->n instanceof MethodInsnNode i&&i.owner.equals(pkg+"PerafoneNativeApps")&&i.name.equals("register")).count()==2){
    for(AbstractInsnNode n:m.instructions.toArray())if(n.getOpcode()==RETURN){
      m.instructions.insertBefore(n,new MethodInsnNode(INVOKESTATIC,pkg+"PeraAiConfigRegistration","register","()V",false));count++;
    }
  }
  if(count!=1)throw new IllegalStateException("Unexpected client setup patch count "+count);
  ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);Path out=Path.of(args[1],path);Files.createDirectories(out.getParent());Files.write(out,w.toByteArray());
 }
}
