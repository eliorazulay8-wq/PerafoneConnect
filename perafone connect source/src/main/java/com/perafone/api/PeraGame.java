package com.perafone.api;

import java.nio.file.Path;

/** Java 21 game SDK. All callbacks run on the Minecraft client thread. */
public interface PeraGame {
    interface Canvas {
        int width(); int height();
        void rect(int x,int y,int width,int height,int argb);
        void text(String text,int x,int y,int argb);
        void triangle(float x1,float y1,float x2,float y2,float x3,float y3,int argb);
        /**
         * Render indexed 3D triangles. Vertices are consecutive x,y,z triples,
         * indices consecutive vertex index triples. Camera is at origin,
         * looks along positive z. Supply a positive focal length in pixels.
         * Faces are sorted back-to-front; geometry crossing near plane is skipped.
         */
        void mesh(float[] vertices,int[] indices,int[] colors,float focalLength);
    }
    default void open(Path dataDirectory) throws Exception {}
    default void tick(){}
    void draw(Canvas canvas);
    default boolean mouseDown(double x,double y,int button){return false;}
    default boolean mouseUp(double x,double y,int button){return false;}
    default boolean mouseDrag(double x,double y,int button,double dx,double dy){return false;}
    default boolean keyDown(int key,int modifiers){return false;}
    default boolean keyUp(int key,int modifiers){return false;}
    default boolean character(char c){return false;}
    default boolean scroll(double amount){return false;}
    default void close() throws Exception {}
}
