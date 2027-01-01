package com.perafone.calls;
import java.util.*;
/** Bounded declarative language: no reflection, loops, files, commands, network or executable Java. */
final class PeraScript {
    static final int MAX_SOURCE=12000;
    enum Kind { APP,TAP,MEMORY,QUIZ,DODGE,SCRIPT }
    enum Op { ADD,RESET,SAY }
    record Button(String label,Op op,int amount,String message){}
    record Question(String prompt,List<String> choices,int correct){}
    record Program(String name,int theme,Kind kind,List<String> text,int initial,List<Button> buttons,int seconds,List<Question> quiz,PeraAdvanced.Compiled script){}
    static final String COUNTER="app Ore Counter\ncolor #285B64\ntext Count the ores you collect.\ncounter 0\nbutton Add ore|add 1\nbutton Remove ore|add -1\nbutton Reset|reset";
    static final String TAP="app Crystal Rush\ncolor #34588D\ntext Tap the glowing tile.\ngame tap 20";
    static final String QUIZ="app Minecraft Quiz\ncolor #385C50\ngame quiz\nquestion What powers a furnace?|Coal|Water|Sand|1\nquestion Which ore is blue?|Iron|Lapis|Gold|2";
    static final String MEMORY="app Prism Pairs\ncolor #684F81\ngame memory";
    static final String DODGE="app Sky Dodge\ncolor #26546D\ngame dodge";
    static final String[] TEMPLATES=PeraCourse.templates(COUNTER,TAP,QUIZ,MEMORY,DODGE,PeraAdvanced.EXAMPLE);
    static final String AI_INSTRUCTIONS="""
        Output one original PeraScript program, no markdown. For custom games use advanced script mode:
        app Name
        color #RRGGBB
        script
        var score = 0
        on start
          set score = 0
        end
        on draw
          text 4, 4, "Score: " + score, "#FFFFFF"
          rect 50, 80, 25, 25, "#FFD060"
        end
        on tap
          if touch_x >= 50 and touch_x < 75 and touch_y >= 80 and touch_y < 105
            set score = score + 1
          end
        end
        Events: start, tick (10Hz), draw, tap, key. Coordinates 140x200; inputs touch_x, touch_y, key, ticks, width, height. Integers, strings, + - * / %, comparisons, and/or/not.
        Top-level var name = expression; set name = expression; if condition / else / end; repeat n / end; while condition / end; function name(a,b) / end; call name(a,b). Builtins random(min,max), min, max, abs, clamp(x,min,max), str(x).
        Draw only using text x,y,string,"#RRGGBB" and rect x,y,w,h,"#RRGGBB". All blocks need end. Loops max 128 iterations, no Java, host APIs or arbitrary network. Keep output under 4500 characters.
        Legacy syntax also supported: app Name, optional color, text labels, counter 0, button Add|add 1, button Reset|reset; or game tap 20, game memory, game dodge, game quiz with question Q|A|B|C|1.
        """;
    static Program parse(String code){
        if(code==null||code.isBlank()||code.length()>MAX_SOURCE)throw new IllegalArgumentException("Code must be 1-12000 characters");
        if(code.chars().anyMatch(c->Character.isISOControl(c)&&c!=10&&c!=13&&c!=9))throw new IllegalArgumentException("Code contains unsupported control characters");
        if(code.lines().anyMatch(l->l.strip().equals("script"))){var c=PeraAdvanced.compile(code);return new Program(c.title(),c.theme(),Kind.SCRIPT,List.of(),0,List.of(),0,List.of(),c);}
        String name=null;int theme=0x25495e,initial=0,seconds=20;Kind kind=Kind.APP;
        boolean game=false,counter=false,color=false;
        List<String> texts=new ArrayList<>();List<Button> buttons=new ArrayList<>();List<Question> quiz=new ArrayList<>();
        String[] lines=code.replace("\r","").split("\n",-1);if(lines.length>30)throw new IllegalArgumentException("Maximum 30 lines");
        for(int i=0;i<lines.length;i++){
            String line=lines[i].strip();if(line.isEmpty()||line.startsWith("//"))continue;
            String[] command=line.split(" ",2);String arg=command.length==2?command[1].strip():"";
            try{
                if(name==null&&!command[0].equals("app"))throw new IllegalArgumentException("Start with app <name>");
                switch(command[0]){
                    case "app"->{if(name!=null)throw new IllegalArgumentException("Only one app");name=label(arg,26);}
                    case "color"->{if(color||!arg.matches("#[0-9a-fA-F]{6}"))throw new IllegalArgumentException("Use color #RRGGBB");theme=Integer.parseInt(arg.substring(1),16);color=true;}
                    case "text"->{if(texts.size()>=4)throw new IllegalArgumentException("Maximum 4 text lines");texts.add(label(arg,60));}
                    case "counter"->{if(counter||game)throw new IllegalArgumentException("Counter only for utility apps");initial=integer(arg,-9999,9999);counter=true;}
                    case "button"->{if(game||buttons.size()>=5)throw new IllegalArgumentException("Maximum 5 utility buttons");String[] b=arg.split("\\|",2);if(b.length!=2)throw new IllegalArgumentException("Use button label|add 1");String title=label(b[0],22);String action=b[1].strip();
                        if(action.equals("reset"))buttons.add(new Button(title,Op.RESET,0,""));
                        else if(action.startsWith("add "))buttons.add(new Button(title,Op.ADD,integer(action.substring(4),-9999,9999),""));
                        else if(action.startsWith("say "))buttons.add(new Button(title,Op.SAY,0,label(action.substring(4),60)));
                        else throw new IllegalArgumentException("Allowed actions: add, reset, say");}
                    case "game"->{if(game||counter||!buttons.isEmpty())throw new IllegalArgumentException("Choose one game or utility app");game=true;
                        if(arg.startsWith("tap ")){kind=Kind.TAP;seconds=integer(arg.substring(4),5,60);}
                        else kind=switch(arg){case "memory"->Kind.MEMORY;case "quiz"->Kind.QUIZ;case "dodge"->Kind.DODGE;default->throw new IllegalArgumentException("Games: tap, memory, quiz, dodge");};}
                    case "question"->{if(kind!=Kind.QUIZ||quiz.size()>=5)throw new IllegalArgumentException("Use 1-5 quiz questions");String[] q=arg.split("\\|",-1);if(q.length!=5)throw new IllegalArgumentException("question prompt|A|B|C|correct");quiz.add(new Question(label(q[0],60),List.of(label(q[1],24),label(q[2],24),label(q[3],24)),integer(q[4],1,3)-1));}
                    default->throw new IllegalArgumentException("Unknown command: "+command[0]);
                }
            }catch(IllegalArgumentException e){throw new IllegalArgumentException("Line "+(i+1)+": "+e.getMessage());}
        }
        if(name==null)throw new IllegalArgumentException("Missing app name");
        if(kind==Kind.QUIZ&&quiz.isEmpty())throw new IllegalArgumentException("Add at least one question");
        return new Program(name,theme,kind,List.copyOf(texts),initial,List.copyOf(buttons),seconds,List.copyOf(quiz),null);
    }
    static int integer(String arg,int min,int max){int n;try{n=Integer.parseInt(arg.strip());}catch(NumberFormatException e){throw new IllegalArgumentException("Expected a number");}if(n<min||n>max)throw new IllegalArgumentException("Number must be "+min+" to "+max);return n;}
    static String label(String s,int max){s=s.strip();if(s.isEmpty()||s.length()>max||s.chars().anyMatch(c->Character.isISOControl(c)||c==167))throw new IllegalArgumentException("Text must be 1-"+max+" characters");return s;}
    static int add(int current,int amount){return Math.max(-9999,Math.min(9999,current+amount));}
    static String generated(String response){String s=response.strip();if(s.startsWith("```")){int first=s.indexOf('\n'),end=s.lastIndexOf("```");if(first>=0&&end>first)s=s.substring(first+1,end).strip();}parse(s);return s;}
}
