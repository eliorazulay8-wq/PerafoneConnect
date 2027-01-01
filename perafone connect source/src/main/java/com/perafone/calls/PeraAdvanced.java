package com.perafone.calls;
import java.util.*;
import java.util.regex.*;
/** Event-based, interpreted PeraScript. No host calls, no unbounded loops or allocation. */
final class PeraAdvanced {
    static final int MAX_STEPS=1500,MAX_DRAW=120,MAX_LOOP=128,MAX_DEPTH=8,WIDTH=140,HEIGHT=200;
    static final Set<String> EVENTS=Set.of("start","tick","draw","tap","key");
    static final Set<String> READ_ONLY=Set.of("touch_x","touch_y","key","ticks","width","height");
    static final String EXAMPLE="""
app Crystal Quest
color #264F70
script
var score = 0
var target_x = 60
var target_y = 90
on start
  call move()
end
function move()
  set target_x = random(5,115)
  set target_y = random(25,175)
end
on draw
  text 5, 5, "Crystals: " + score, "#CFF6E8"
  rect target_x, target_y, 18, 18, "#F5C96C"
end
on tap
  if touch_x >= target_x and touch_x < target_x + 18 and touch_y >= target_y and touch_y < target_y + 18
    set score = score + 1
    call move()
  end
end
""";
    interface Expr { Object eval(VM vm); }
    interface Stmt { void run(VM vm); }
    record Var(String name,Expr init){}
    record Fn(List<String> args,List<Stmt> body){}
    record Compiled(String title,int theme,List<Var> vars,Map<String,List<Stmt>> events,Map<String,Fn> functions){}
    record Draw(boolean text,int x,int y,int w,int h,String value,int rgb){}
    static String ident(String s){if(!s.matches("[a-zA-Z_][a-zA-Z0-9_]{0,23}")||READ_ONLY.contains(s))throw fail("Invalid or reserved variable: "+s);return s;}
    static IllegalArgumentException fail(String s){return new IllegalArgumentException(s);}
    static int number(Object v){if(v instanceof Number n){double d=n.doubleValue();if(!Double.isFinite(d))throw fail("Non-finite number");return (int)Math.max(-1000000,Math.min(1000000,d));}try{return Integer.parseInt(v.toString());}catch(Exception e){throw fail("Expected number");}}
    static String string(Object v){String s=String.valueOf(v);if(s.length()>256)throw fail("Text exceeds 256 characters");return s;}
    static boolean truth(Object v){return v instanceof Number n?n.doubleValue()!=0:!string(v).isEmpty();}
    static Object math(String op,Object a,Object b){if(op.equals("+")&&(a instanceof String||b instanceof String))return string(string(a)+string(b));if(op.equals("==")||op.equals("!=")){boolean eq=a instanceof Number&&b instanceof Number?number(a)==number(b):Objects.equals(a,b);return eq==op.equals("==")?1:0;}
        int x=number(a),y=number(b);return switch(op){case "+"->number((long)x+y);case "-"->number((long)x-y);case "*"->number((long)x*y);case "/"->{if(y==0)throw fail("Division by zero");yield x/y;}case "%"->{if(y==0)throw fail("Division by zero");yield x%y;}case "<"->x<y?1:0;case ">"->x>y?1:0;case "<="->x<=y?1:0;case ">="->x>=y?1:0;default->throw fail("Unknown operator");};}
    static final class VM {
        final Compiled program;final Map<String,Object> globals=new LinkedHashMap<>(),inputs=new HashMap<>();final Deque<Map<String,Object>> locals=new ArrayDeque<>();final Random random;
        final List<Draw> draws=new ArrayList<>();int steps,ticks,depth;String error="";
        VM(Compiled c,Random r){program=c;random=r;inputs.put("width",WIDTH);inputs.put("height",HEIGHT);inputs.put("touch_x",0);inputs.put("touch_y",0);inputs.put("key",0);inputs.put("ticks",0);try{steps=0;for(Var v:c.vars()){step();globals.put(v.name(),v.init().eval(this));}event("start");}catch(RuntimeException e){error=message(e);}}
        void step(){if(++steps>MAX_STEPS)throw fail("Script instruction limit reached");}
        static String message(RuntimeException e){return e.getMessage()==null?"Script error":e.getMessage();}
        Object get(String n){if(inputs.containsKey(n))return inputs.get(n);if(!locals.isEmpty()&&locals.peek().containsKey(n))return locals.peek().get(n);if(globals.containsKey(n))return globals.get(n);throw fail("Unknown variable: "+n);}
        void set(String n,Object v){if(!locals.isEmpty()&&locals.peek().containsKey(n)){locals.peek().put(n,v);return;}if(!globals.containsKey(n))throw fail("Unknown variable: "+n);globals.put(n,v);}
        void run(List<Stmt> list){for(Stmt s:list){step();s.run(this);}}
        void event(String event){if(!error.isEmpty())return;steps=0;if(event.equals("draw"))draws.clear();if(event.equals("tick"))inputs.put("ticks",++ticks);try{run(program.events().getOrDefault(event,List.of()));}catch(RuntimeException e){error=message(e);draws.clear();}}
        void tap(int x,int y){inputs.put("touch_x",x);inputs.put("touch_y",y);event("tap");}
        void key(int k){inputs.put("key",k);event("key");}
        void call(String name,List<Expr> args){Fn f=program.functions().get(name);if(f==null||f.args().size()!=args.size())throw fail("Unknown function or wrong argument count: "+name);if(++depth>MAX_DEPTH)throw fail("Function depth limit");Map<String,Object> scope=new HashMap<>();for(int i=0;i<args.size();i++)scope.put(f.args().get(i),args.get(i).eval(this));locals.push(scope);try{run(f.body());}finally{locals.pop();depth--;}}
        void draw(boolean text,List<Expr> a){if(draws.size()>=MAX_DRAW)throw fail("Draw command limit");int x=number(a.get(0).eval(this)),y=number(a.get(1).eval(this));int rgb=color(string(a.get(a.size()-1).eval(this)));if(text)draws.add(new Draw(true,x,y,0,0,string(a.get(2).eval(this)),rgb));else draws.add(new Draw(false,x,y,Math.max(0,number(a.get(2).eval(this))),Math.max(0,number(a.get(3).eval(this))),"",rgb));}
        Object builtin(String n,List<Expr> a){step();int count=switch(n){case "abs","str"->1;case "min","max","random"->2;case "clamp"->3;default->throw fail("Unknown expression function: "+n);};if(a.size()!=count)throw fail("Wrong argument count: "+n);Object v=a.get(0).eval(this);if(n.equals("str"))return string(v);int x=number(v);if(n.equals("abs"))return Math.abs(x);int y=number(a.get(1).eval(this));return switch(n){case "min"->Math.min(x,y);case "max"->Math.max(x,y);case "random"->{if(y<x)throw fail("random min must be <= max");yield x+random.nextInt(y-x+1);}case "clamp"->Math.max(y,Math.min(number(a.get(2).eval(this)),x));default->throw fail("Unknown function");};}
    }
    static int color(String s){if(!s.matches("#[a-fA-F0-9]{6}"))throw fail("Expected color #RRGGBB");return Integer.parseInt(s.substring(1),16);}
    static final class Expressions {
        static final Pattern TOKEN=Pattern.compile("\\s*(?:(\\d+)|([A-Za-z_][A-Za-z0-9_]*)|(\"(?:[^\\\"\\\\]|\\\\[\\\\\"])*\")|(==|!=|<=|>=|[+*/%<>()!, -]))");
        final List<String> t=new ArrayList<>();int i,depth;
        Expressions(String s){if(s.length()>400)throw fail("Expression too long");Matcher m=TOKEN.matcher(s);int p=0;while(p<s.length()){m.region(p,s.length());if(!m.lookingAt()){if(s.substring(p).isBlank())break;throw fail("Invalid expression near "+s.substring(p,Math.min(p+16,s.length())));}String token=null;for(int g=1;g<=4;g++)if(m.group(g)!=null)token=m.group(g);t.add(token);p=m.end();if(t.size()>150)throw fail("Too many expression tokens");}}
        boolean take(String v){if(i<t.size()&&t.get(i).equals(v)){i++;return true;}return false;}
        String next(){if(i>=t.size())throw fail("Missing expression");return t.get(i++);}
        Expr parse(){Expr e=or();if(i!=t.size())throw fail("Unexpected token "+t.get(i));return e;}
        List<Expr> args(){List<Expr> a=new ArrayList<>();if(take(")"))return a;do{a.add(or());if(a.size()>8)throw fail("Too many arguments");}while(take(","));if(!take(")"))throw fail("Expected )");return a;}
        List<Expr> list(){List<Expr> a=new ArrayList<>();do{a.add(or());if(a.size()>8)throw fail("Too many arguments");}while(take(","));if(i!=t.size())throw fail("Unexpected token");return a;}
        Expr or(){Expr e=and();while(take("or")){Expr a=e,b=and();e=v->truth(a.eval(v))||truth(b.eval(v))?1:0;}return e;}
        Expr and(){Expr e=compare();while(take("and")){Expr a=e,b=compare();e=v->truth(a.eval(v))&&truth(b.eval(v))?1:0;}return e;}
        Expr compare(){Expr e=sum();while(i<t.size()&&Set.of("==","!=","<",">","<=",">=").contains(t.get(i))){String op=next();Expr a=e,b=sum();e=v->math(op,a.eval(v),b.eval(v));}return e;}
        Expr sum(){Expr e=product();while(i<t.size()&&Set.of("+","-").contains(t.get(i))){String op=next();Expr a=e,b=product();e=v->math(op,a.eval(v),b.eval(v));}return e;}
        Expr product(){Expr e=unary();while(i<t.size()&&Set.of("*","/","%").contains(t.get(i))){String op=next();Expr a=e,b=unary();e=v->math(op,a.eval(v),b.eval(v));}return e;}
        Expr unary(){if(++depth>24)throw fail("Expression nesting limit");try{if(take("-")){Expr e=unary();return v->-number(e.eval(v));}if(take("not")||take("!")){Expr e=unary();return v->truth(e.eval(v))?0:1;}return atom();}finally{depth--;}}
        Expr atom(){if(take("(")){Expr e=or();if(!take(")"))throw fail("Expected )");return e;}String a=next();if(a.startsWith("\"")){String s=a.substring(1,a.length()-1).replace("\\\"","\"").replace("\\\\","\\");return v->s;}if(a.matches("\\d+")){int n;try{n=Integer.parseInt(a);}catch(Exception ex){throw fail("Invalid number");}if(n>1000000)throw fail("Number too large");return v->n;}if(!a.matches("[A-Za-z_][A-Za-z0-9_]*"))throw fail("Expected value");if(take("(")){List<Expr> args=args();if(!Set.of("abs","str","min","max","random","clamp").contains(a))throw fail("Unknown expression function "+a);return v->v.builtin(a,args);}if(a.equals("true"))return v->1;if(a.equals("false"))return v->0;return v->v.get(a);}
    }
    static Expr expr(String s){return new Expressions(s).parse();}
    static final class Parser {
        final List<String> lines=new ArrayList<>();int i,nesting;String lastTerm="";String title;int theme=0x25495e;boolean script;
        final List<Var> vars=new ArrayList<>();final Set<String> names=new HashSet<>();final Map<String,List<Stmt>> events=new HashMap<>();final Map<String,Fn> functions=new HashMap<>();
        Parser(String code){for(String raw:code.replace("\r","").split("\n",-1)){String l=raw.strip();if(!l.isBlank()&&!l.startsWith("//"))lines.add(l);}if(lines.size()>260)throw fail("Maximum 260 script lines");}
        Compiled compile(){if(lines.isEmpty()||!lines.getFirst().startsWith("app "))throw fail("Start with app Name");title=PeraScript.label(lines.getFirst().substring(4),26);i=1;if(i<lines.size()&&lines.get(i).startsWith("color "))theme=color(lines.get(i++).substring(6).strip());if(i>=lines.size()||!lines.get(i++).equals("script"))throw fail("Expected script header");
            while(i<lines.size()){String line=lines.get(i++);try{
                if(line.startsWith("var ")){String[] a=line.substring(4).split("=",2);if(a.length!=2||vars.size()>=64)throw fail("Use var name = expression (max 64)");String name=ident(a[0].strip());if(!names.add(name))throw fail("Duplicate variable");vars.add(new Var(name,expr(a[1])));}
                else if(line.startsWith("on ")){String event=line.substring(3).strip();if(!EVENTS.contains(event)||events.containsKey(event))throw fail("Invalid or repeated event");events.put(event,block(false));}
                else if(line.startsWith("function ")){String sig=line.substring(9).strip();int p=sig.indexOf('(');if(p<1||!sig.endsWith(")")||functions.size()>=16)throw fail("Use function name(args)");String name=ident(sig.substring(0,p).strip());List<String> args=new ArrayList<>();String raw=sig.substring(p+1,sig.length()-1).strip();if(!raw.isEmpty())for(String a:raw.split(",")){String arg=ident(a.strip());if(args.contains(arg)||args.size()>=8)throw fail("Invalid arguments");args.add(arg);}if(functions.containsKey(name))throw fail("Duplicate function");functions.put(name,new Fn(List.copyOf(args),block(false)));}
                else throw fail("Expected var, on or function");
            }catch(IllegalArgumentException e){throw fail("Near line "+i+": "+e.getMessage());}}
            if(events.isEmpty())throw fail("Add at least one event");return new Compiled(title,theme,List.copyOf(vars),Map.copyOf(events),Map.copyOf(functions));}
        List<Stmt> block(boolean allowElse){if(++nesting>12)throw fail("Block nesting limit");List<Stmt> out=new ArrayList<>();while(i<lines.size()){String line=lines.get(i++);if(line.equals("end")){lastTerm="end";nesting--;return List.copyOf(out);}if(line.equals("else")&&allowElse){lastTerm="else";nesting--;return List.copyOf(out);}
                if(line.startsWith("set ")){String[] a=line.substring(4).split("=",2);if(a.length!=2)throw fail("Use set name = expression");String n=ident(a[0].strip());Expr e=expr(a[1]);out.add(v->v.set(n,e.eval(v)));}
                else if(line.startsWith("if ")){Expr e=expr(line.substring(3));List<Stmt> yes=block(true);List<Stmt> no=List.of();if(lastTerm.equals("else"))no=block(false);List<Stmt> fallback=no;out.add(v->v.run(truth(e.eval(v))?yes:fallback));}
                else if(line.startsWith("repeat ")||line.startsWith("while ")){boolean repeat=line.startsWith("repeat ");Expr e=expr(line.substring(repeat?7:6));List<Stmt> b=block(false);out.add(v->{if(repeat){int n=number(e.eval(v));if(n<0||n>MAX_LOOP)throw fail("Repeat limit 0-128");for(int k=0;k<n;k++){v.step();v.run(b);}}else{int n=0;while(truth(e.eval(v))){if(++n>MAX_LOOP)throw fail("While loop limit");v.step();v.run(b);}}});}
                else if(line.startsWith("rect ")||line.startsWith("text ")){boolean text=line.startsWith("text ");List<Expr> a=new Expressions(line.substring(5)).list();if(a.size()!=(text?4:5))throw fail("Wrong draw argument count");out.add(v->v.draw(text,a));}
                else if(line.startsWith("call ")){String sig=line.substring(5).strip();int p=sig.indexOf('(');if(p<1||!sig.endsWith(")"))throw fail("Use call name(args)");String name=ident(sig.substring(0,p).strip());String rest=sig.substring(p+1,sig.length()-1).strip();List<Expr> a=rest.isEmpty()?List.of():new Expressions(rest).list();out.add(v->v.call(name,a));}
                else throw fail("Unknown script statement: "+line);
            }throw fail("Missing end");}
    }
    static Compiled compile(String code){return new Parser(code).compile();}
}
