package com.perafone.calls;
import com.perafone.bridge.AudioWire;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.lwjgl.glfw.GLFW;
public class MediaBridgeTest {
    static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
    public static void main(String[] args)throws Exception{
        AtomicBoolean authorized=new AtomicBoolean(false);
        AtomicBoolean captured=new AtomicBoolean(false);
        try(var host=new PeraAudioHost(0,"Test1234".toCharArray(),()->{
            captured.set(true);return new PeraAudioHost.Capture(){
                public int read(byte[] b){Arrays.fill(b,(byte)42);try{Thread.sleep(10);}catch(Exception ignored){}return b.length;}
                public void close(){}
            };
        },authorized::get)){
            try(var s=new Socket("127.0.0.1",host.port())){s.setSoTimeout(3000);var in=new DataInputStream(s.getInputStream());var out=new DataOutputStream(s.getOutputStream());AudioWire.client(in,out,"Test1234".toCharArray());check(in.read()==-1&&!captured.get(),"No audio without authorized video");}
            authorized.set(true);
            try(var s=new Socket("127.0.0.1",host.port())){s.setSoTimeout(3000);try{AudioWire.client(new DataInputStream(s.getInputStream()),new DataOutputStream(s.getOutputStream()),"Wrong123".toCharArray());throw new AssertionError("wrong audio password accepted");}catch(IOException expected){}}
            try(var s=new Socket("127.0.0.1",host.port())){s.setSoTimeout(3000);var in=new DataInputStream(s.getInputStream());AudioWire.client(in,new DataOutputStream(s.getOutputStream()),"Test1234".toCharArray());byte[] b=new byte[AudioWire.MAX_PACKET];int n=AudioWire.read(in,b);check(n==3840&&b[0]==42&&b[n-1]==42,"PCM packet delivery");}
        }
        boolean[] buttons=new boolean[GLFW.GLFW_GAMEPAD_BUTTON_LAST+1];buttons[GLFW.GLFW_GAMEPAD_BUTTON_A]=true;
        var mapped=GamepadControls.map(-.7f,-.6f,.6f,-.5f,-1,1,buttons);
        check(mapped.keys().containsAll(Set.of((int)'w',(int)'a',32))&&mapped.buttons()==1&&mapped.dx()>0&&mapped.dy()<0,"controller mapping");
        var neutral=GamepadControls.map(.1f,.1f,0,0,-1,-1,new boolean[buttons.length]);check(neutral.keys().isEmpty()&&neutral.buttons()==0&&neutral.dx()==0&&neutral.dy()==0,"controller dead zone and release");
        check(RemoteFramebuffer.MAX_WIDTH==3840&&RemoteFramebuffer.MAX_HEIGHT==2160,"4K dimension limit");
        System.out.println("Audio authorization, wrong-password rejection, actual authenticated PCM streaming, controller mapping/deadzones and 4K bounds passed.");
    }
}
