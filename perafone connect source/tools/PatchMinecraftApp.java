import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.nio.file.*;
import java.util.zip.*;
/** Adds only the app registration and the new icon index to the previously compiled class. */
public class PatchMinecraftApp implements Opcodes {
 public static void main(String[] args)throws Exception{
  String pkg="com/perafone/calls/",path=pkg+"PerafoneNativeApps.class";
  ClassNode c=new ClassNode();
  try(ZipFile z=new ZipFile(args[0])){new ClassReader(z.getInputStream(z.getEntry(path))).accept(c,0);}
  int reg=0,icon=0;
  for(MethodNode m:c.methods){
   if(m.name.equals("register")&&m.desc.equals("(Ldev/cinebloco/client/peraos/Tela$Modelo;)V")){
    for(AbstractInsnNode n:m.instructions.toArray())if(n.getOpcode()==RETURN){
     InsnList code=new InsnList();code.add(new VarInsnNode(ALOAD,1));code.add(new VarInsnNode(ALOAD,0));code.add(new MethodInsnNode(INVOKESTATIC,pkg+"MinecraftStreamApp","register","(Ldev/cinebloco/client/peraos/PeraOS;Ldev/cinebloco/client/peraos/Tela$Modelo;)V",false));m.instructions.insertBefore(n,code);reg++;
    }
   }
   if(m.name.equals("extraIconIndex")&&m.desc.equals("(Ljava/lang/String;)I")){
    // The javac string switch has an internal -1 dispatch sentinel too.
    // Only replace the result-producing default immediately before its join.
    for(AbstractInsnNode n:m.instructions.toArray())if(n.getOpcode()==ICONST_M1){
     AbstractInsnNode q=n.getNext();while(q!=null&&q.getOpcode()<0)q=q.getNext();
     if(q!=null&&(q.getOpcode()==IRETURN||q.getOpcode()==GOTO)){
      InsnList code=new InsnList();code.add(new VarInsnNode(ALOAD,0));code.add(new MethodInsnNode(INVOKESTATIC,pkg+"MinecraftStreamApp","extraIconIndex","(Ljava/lang/String;)I",false));m.instructions.insertBefore(n,code);m.instructions.remove(n);icon++;
     }
    }
   }
  }
  if(reg!=1||icon!=1)throw new IllegalStateException("Unexpected registration/default count "+reg+"/"+icon);
  ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);Path out=Path.of(args[1],path);Files.createDirectories(out.getParent());Files.write(out,w.toByteArray());
 }
}
