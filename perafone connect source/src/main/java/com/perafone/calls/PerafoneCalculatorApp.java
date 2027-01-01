package com.perafone.calls;

import dev.cinebloco.client.peraos.App;
import dev.cinebloco.client.peraos.Tela;
import net.minecraft.resources.ResourceLocation;

public final class PerafoneCalculatorApp extends App {
    private static final int WHITE=0xFFFFFFFF, MUTED=0xFF9EB0C2, BLUE=0xFF347DB5;
    private String expression="";
    private String result="Enter an expression";
    private int x,y,w,h;

    @Override public String id(){return "perafone_calculator";}
    @Override public String nome(){return "Calculator";}
    @Override public ResourceLocation icone(){return ResourceLocation.fromNamespaceAndPath(PerafoneCalls.MOD_ID,"textures/app/icons/calculator.png");}
    @Override public int fundo(){return 0xFF111A24;}
    @Override public boolean barraEscura(){return true;}

    @Override public void desenhar(Tela t,int x,int y,int w,int h,int mx,int my,float partial){
        this.x=x;this.y=y;this.w=w;this.h=h;
        int pad=Math.max(4,w/22);
        t.texto("Calculator",x+pad,y+8,WHITE,1F);
        t.ret(x+pad,y+31,w-pad*2,1,0xFF344657);
        t.arred(x+pad,y+49,w-pad*2,44,5,0xFF1B2937);
        t.texto(shortText(expression.isEmpty()?"Type with keyboard":expression,Math.max(7,(w-pad*2)/5)),
                x+pad+5,y+57,WHITE,0.78F);
        t.texto(shortText(result,Math.max(7,(w-pad*2)/5)),x+pad+5,y+75,0xFF9FC8FF,0.78F);
        t.arred(x+pad,y+h-33,w-pad*2,23,4,BLUE);
        t.meio("Clear",y+h-25,WHITE,0.72F,false);
        t.texto("Supports + − × ÷ and parentheses",x+pad,y+h-48,MUTED,0.65F);
        t.texto("Press Enter to calculate",x+pad,y+111,MUTED,0.75F);
    }

    @Override public boolean toque(int tx,int ty){
        if(tx>=x+4&&tx<x+w-4&&ty>=y+h-33&&ty<y+h-10){expression="";result="Enter an expression";return true;}
        return false;
    }
    @Override public boolean tecla(int key,int scan,int modifiers){
        if(key==257){calculate();return true;}
        if(key==259&&!expression.isEmpty()){expression=expression.substring(0,expression.length()-1);return true;}
        return key==257;
    }
    @Override public boolean caractere(char c,int modifiers){
        if((Character.isDigit(c)||"+-*/(). ".indexOf(c)>=0)&&expression.length()<100)expression+=c;
        return true;
    }
    @Override public boolean digitando(){return true;}

    private void calculate(){
        try{
            double value=new Parser(expression).parse();
            if(!Double.isFinite(value))throw new IllegalArgumentException();
            result=String.valueOf(value);
            if(result.endsWith(".0"))result=result.substring(0,result.length()-2);
        }catch(RuntimeException ex){result="Invalid expression";}
    }
    private static String shortText(String s,int n){if(s==null||s.isEmpty())return "";return s.length()<=n?s:s.substring(Math.max(0,s.length()-n));}

    private static final class Parser {
        private final String s; private int i;
        Parser(String s){this.s=s;}
        double parse(){double v=expression();space();if(i!=s.length())throw new IllegalArgumentException();return v;}
        double expression(){double v=term();while(true){space();if(take('+'))v+=term();else if(take('-'))v-=term();else return v;}}
        double term(){double v=factor();while(true){space();if(take('*'))v*=factor();else if(take('/'))v/=factor();else return v;}}
        double factor(){
            space();if(take('+'))return factor();if(take('-'))return -factor();
            if(take('(')){double v=expression();space();if(!take(')'))throw new IllegalArgumentException();return v;}
            int start=i;boolean dot=false;
            while(i<s.length()&&(Character.isDigit(s.charAt(i))||(!dot&&s.charAt(i)=='.'))){if(s.charAt(i)=='.')dot=true;i++;}
            if(start==i)throw new IllegalArgumentException();
            return Double.parseDouble(s.substring(start,i));
        }
        void space(){while(i<s.length()&&Character.isWhitespace(s.charAt(i)))i++;}
        boolean take(char c){if(i<s.length()&&s.charAt(i)==c){i++;return true;}return false;}
    }
}
