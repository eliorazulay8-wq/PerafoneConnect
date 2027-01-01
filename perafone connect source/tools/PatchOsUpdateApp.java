import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.nio.file.*;
import java.util.zip.*;
public class PatchOsUpdateApp implements Opcodes {
 public static void main(String[] args)throws Exception{
  String pkg="com/perafone/calls/",path=pkg+"PerafoneNativeApps.class";
  ClassNode c=new ClassNode();
  try(ZipFile z=new ZipFile(args[0])){new ClassReader(z.getInputStream(z.getEntry(path))).accept(c,0);}
  int reg=0,icon=0;
  for(MethodNode m:c.methods)for(AbstractInsnNode n:m.instructions.toArray()){
   if(m.name.equals("register")&&n.getOpcode()==RETURN){
     InsnList code=new InsnList();code.add(new VarInsnNode(ALOAD,1));code.add(new VarInsnNode(ALOAD,0));code.add(new MethodInsnNode(INVOKESTATIC,pkg+"PeraOsUpdateApp","register","(Ldev/cinebloco/client/peraos/PeraOS;Ldev/cinebloco/client/peraos/Tela$Modelo;)V",false));m.instructions.insertBefore(n,code);reg++;
   }
   if(m.name.equals("extraIconIndex")&&n instanceof MethodInsnNode i&&i.owner.equals(pkg+"MinecraftStreamApp")&&i.name.equals("extraIconIndex")){i.owner=pkg+"PeraOsUpdateApp";icon++;}
  }
  if(reg!=1||icon!=1)throw new IllegalStateException("Unexpected patch counts "+reg+"/"+icon);
  ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);Path out=Path.of(args[1],path);Files.createDirectories(out.getParent());Files.write(out,w.toByteArray());
 }
}
