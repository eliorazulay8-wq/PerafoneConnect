import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.nio.file.*;
import java.util.zip.*;
/**
 * Narrow integration patch for the previously compiled mod. The source tree
 * contains the matching DeveloperContent and StoreData modifications.
 */
public class PatchCourseIntegration implements Opcodes {
    static final String PKG="com/perafone/calls/";
    public static void main(String[] args) throws Exception {
        try(ZipFile z=new ZipFile(args[0])){
            Path out=Path.of(args[1],PKG);Files.createDirectories(out);
            for(String name:new String[]{"DeveloperContent","StoreData"}){
                ClassNode c=new ClassNode();
                new ClassReader(z.getInputStream(z.getEntry(PKG+name+".class"))).accept(c,0);
                int changes=0;
                if(name.equals("DeveloperContent")){
                    MethodNode m=c.methods.stream().filter(it->it.name.equals("<clinit>")).findFirst().orElseThrow();
                    AbstractInsnNode put=null;
                    for(AbstractInsnNode n:m.instructions){
                        if(n instanceof FieldInsnNode f&&f.getOpcode()==PUTSTATIC&&f.owner.equals(PKG+name)&&f.name.equals("PAGES")){put=n;break;}
                    }
                    if(put==null)throw new IllegalStateException("PAGES assignment not found");
                    for(AbstractInsnNode n=m.instructions.getFirst();n!=put;){
                        AbstractInsnNode next=n.getNext();
                        int op=n.getOpcode();
                        if(op==PUTSTATIC||op==INVOKESTATIC||op==INVOKEVIRTUAL||op==INVOKEDYNAMIC||op==GOTO||op==RETURN)throw new IllegalStateException("Unexpected old initializer");
                        if(op>=0)m.instructions.remove(n);
                        n=next;
                    }
                    m.instructions.insertBefore(put,new FieldInsnNode(GETSTATIC,PKG+"PeraCourse","PAGES","[Ljava/lang/String;"));
                    changes++;
                }else{
                    for(MethodNode m:c.methods)for(AbstractInsnNode n:m.instructions){
                        if(n instanceof LdcInsnNode ld&&"GuidePlayers".equals(ld.cst)){ld.cst="CourseGuidePlayers";changes++;}
                    }
                }
                if(changes!=(name.equals("DeveloperContent")?1:2))throw new IllegalStateException("Unexpected patch count "+changes);
                ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);
                byte[] bytes=writer.toByteArray();new ClassReader(bytes);
                Files.write(out.resolve(name+".class"),bytes);
                System.out.println("Patched matching source integration: "+name+" ("+changes+")");
            }
        }
    }
}
