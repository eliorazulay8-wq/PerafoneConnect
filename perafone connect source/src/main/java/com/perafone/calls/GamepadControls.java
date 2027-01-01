package com.perafone.calls;

import java.util.*;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWGamepadState;

/** Converts the first GLFW-standard gamepad to ordinary keyboard/mouse events. */
final class GamepadControls {
    record State(Set<Integer> keys,int buttons,int dx,int dy){}
    static State map(float lx,float ly,float rx,float ry,float lt,float rt,boolean[] b){
        Set<Integer> keys=new HashSet<>();
        if(lx<-.34f||b[GLFW.GLFW_GAMEPAD_BUTTON_DPAD_LEFT])keys.add((int)'a');
        if(lx>.34f||b[GLFW.GLFW_GAMEPAD_BUTTON_DPAD_RIGHT])keys.add((int)'d');
        if(ly<-.34f||b[GLFW.GLFW_GAMEPAD_BUTTON_DPAD_UP])keys.add((int)'w');
        if(ly>.34f||b[GLFW.GLFW_GAMEPAD_BUTTON_DPAD_DOWN])keys.add((int)'s');
        if(b[GLFW.GLFW_GAMEPAD_BUTTON_A])keys.add(32);
        if(b[GLFW.GLFW_GAMEPAD_BUTTON_B])keys.add((int)'q');
        if(b[GLFW.GLFW_GAMEPAD_BUTTON_X])keys.add((int)'e');
        if(b[GLFW.GLFW_GAMEPAD_BUTTON_Y])keys.add((int)'r');
        if(b[GLFW.GLFW_GAMEPAD_BUTTON_LEFT_BUMPER])keys.add(0xffe1);
        if(b[GLFW.GLFW_GAMEPAD_BUTTON_RIGHT_BUMPER])keys.add(0xffe3);
        if(b[GLFW.GLFW_GAMEPAD_BUTTON_START])keys.add(0xff1b);
        if(b[GLFW.GLFW_GAMEPAD_BUTTON_BACK])keys.add(0xff09);
        int mask=(rt>.2f?1:0)|(lt>.2f?4:0);
        int dx=Math.abs(rx)>.2f?Math.round(rx*25):0,dy=Math.abs(ry)>.2f?Math.round(ry*25):0;
        return new State(Set.copyOf(keys),mask,dx,dy);
    }
    static State read(){
        for(int i=GLFW.GLFW_JOYSTICK_1;i<=GLFW.GLFW_JOYSTICK_LAST;i++){
            if(!GLFW.glfwJoystickIsGamepad(i))continue;
            try(GLFWGamepadState s=GLFWGamepadState.calloc()){
                if(!GLFW.glfwGetGamepadState(i,s))continue;
                boolean[] buttons=new boolean[GLFW.GLFW_GAMEPAD_BUTTON_LAST+1];for(int j=0;j<buttons.length;j++)buttons[j]=s.buttons(j)==GLFW.GLFW_PRESS;
                return map(s.axes(GLFW.GLFW_GAMEPAD_AXIS_LEFT_X),s.axes(GLFW.GLFW_GAMEPAD_AXIS_LEFT_Y),s.axes(GLFW.GLFW_GAMEPAD_AXIS_RIGHT_X),s.axes(GLFW.GLFW_GAMEPAD_AXIS_RIGHT_Y),s.axes(GLFW.GLFW_GAMEPAD_AXIS_LEFT_TRIGGER),s.axes(GLFW.GLFW_GAMEPAD_AXIS_RIGHT_TRIGGER),buttons);
            }
        }return new State(Set.of(),0,0,0);
    }
}
