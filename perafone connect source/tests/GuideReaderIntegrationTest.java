import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
/** Structural regression test of the exact written-book failure. */
public class GuideReaderIntegrationTest implements Opcodes {
    static final String PKG="com/perafone/calls/";
    static ClassNode read(ZipFile z,String n)throws Exception{
        ClassNode c=new ClassNode();new ClassReader(z.getInputStream(z.getEntry(PKG+n+".class"))).accept(c,0);return c;
    }
    static boolean calls(MethodNode m,String owner,String name){for(AbstractInsnNode n:m.instructions)if(n instanceof MethodInsnNode i&&i.owner.equals(owner)&&i.name.equals(name))return true;return false;}
    static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    public static void main(String[] args)throws Exception{
        try(ZipFile z=new ZipFile(args[0])){
            var content=read(z,"DeveloperContent");
            check(content.methods.stream().anyMatch(m->calls(m,PKG+"GuideBookItem","<init>")),"Custom guide must be registered");
            var item=read(z,"GuideBookItem");
            check(item.superName.equals("net/minecraft/world/item/WrittenBookItem"),"WrittenBookItem compatibility");
            var use=item.methods.stream().filter(m->m.name.equals("use")).findFirst().orElseThrow();
            check(calls(use,"net/minecraft/world/level/Level","isClientSide"),"side separation");
            check(calls(use,PKG+"GuideBookClient","open"),"direct client opening");
            check(calls(use,item.superName,"use"),"server vanilla item statistics");
            var reader=read(z,"GuideBookClient");
            var open=reader.methods.stream().filter(m->m.name.equals("open")).findFirst().orElseThrow();
            check(calls(open,"net/minecraft/client/gui/screens/inventory/BookViewScreen","<init>"),"native reader");
            check(calls(open,"net/minecraft/client/Minecraft","setScreen"),"actually shows screen");
            boolean pages=false,link=false;
            for(AbstractInsnNode n:open.instructions)if(n instanceof FieldInsnNode f){if(f.owner.equals(PKG+"PeraCourse")&&f.name.equals("PAGES"))pages=true;if(f.name.equals("CHANGE_PAGE"))link=true;}
            check(pages,"Reads complete canonical course");
            // Link enum is inside synthetic lambda; verify there as well.
            if(!link)for(MethodNode m:reader.methods)for(AbstractInsnNode n:m.instructions)if(n instanceof FieldInsnNode f&&f.name.equals("CHANGE_PAGE"))link=true;
            check(link,"Clickable chapter links");
            System.out.println("Guide reader regression: registered subclass, client side opening, vanilla server handling, native screen, canonical pages and chapter navigation verified.");
        }
    }
}
