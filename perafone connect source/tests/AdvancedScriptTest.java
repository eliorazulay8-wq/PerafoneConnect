package com.perafone.calls;
import java.util.*;
import java.nio.file.*;
public class AdvancedScriptTest {
 static void check(boolean x){if(!x)throw new AssertionError();}
 static PeraAdvanced.VM vm(String code){return new PeraAdvanced.VM(PeraScript.parse(code).script(),new Random(5));}
 public static void main(String[] args)throws Exception{
  var v=vm(PeraAdvanced.EXAMPLE);check(v.error.isEmpty());v.event("draw");check(v.draws.size()==2);
  v.tap(PeraAdvanced.number(v.get("target_x"))+1,PeraAdvanced.number(v.get("target_y"))+1);check(PeraAdvanced.number(v.get("score"))==1);v.event("draw");check(v.draws.getFirst().value().contains("1"));
  var script=vm("""
app Test
script
var a = 0
var b = 2
function increment(n)
  set a = a + n
end
on start
  repeat 3
    call increment(b)
  end
  if a == 6
    if b == 2
      set a = a + 1
    end
  else
    set a = 999
  end
  while a < 10
    set a = a + 1
  end
end
on key
  if key == 262
    set a = a + 5
  end
end
on draw
  text 0,0,"Value " + a,"#FFFFFF"
end
""");
  check(script.error.isEmpty()&&PeraAdvanced.number(script.get("a"))==10);script.key(262);check(PeraAdvanced.number(script.get("a"))==15);script.event("draw");check(script.draws.getFirst().value().equals("Value 15"));
  var endless=vm("app Limit\nscript\non start\nwhile true\nend\nend");check(endless.error.contains("loop limit"));
  var recurse=vm("app Limit\nscript\nfunction f()\ncall f()\nend\non start\ncall f()\nend");check(recurse.error.contains("depth limit"));
  try{PeraScript.parse("app X\nscript\non start\nexec outside\nend");throw new AssertionError();}catch(IllegalArgumentException expected){}
  Path tmp=Files.createTempDirectory("pera-test");Path root=PeraFiles.root(tmp);PeraFiles.save(root,"Crystal Quest",PeraAdvanced.EXAMPLE);check(PeraFiles.list(root).equals(List.of("Crystal Quest.pera")));check(PeraFiles.read(root,"Crystal Quest.pera").equals(PeraAdvanced.EXAMPLE));
  try{PeraFiles.read(root,"../secret");throw new AssertionError();}catch(IllegalArgumentException expected){}
  try{PeraFiles.save(root,"Crystal Quest",PeraAdvanced.EXAMPLE);throw new AssertionError();}catch(FileAlreadyExistsException expected){}
  Files.delete(root.resolve("Crystal Quest.pera"));Files.delete(root);Files.delete(tmp);
  System.out.println("Advanced game draw/tap, expressions, nested conditions, functions, loops, keyboard, runtime limits and .pera file round-trip passed.");
 }
}
