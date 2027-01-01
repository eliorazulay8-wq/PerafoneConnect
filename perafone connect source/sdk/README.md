# Pera Java Runtime SDK (Minecraft 1.21.1 NeoForge / Java 21)

## Create a game within Minecraft

1. Open the Developer Laptop and click Java Runtime, or open PeraStore and click Java.
2. Choose Java Studio. Enter a project name and edit the Java source, or open 3D project for a complete playable 3D obstacle game.
3. Build local JAR. Minecraft must be running on a full JDK 21 or newer (in the launcher, set the instance's Java executable to the JDK bin/javaw.exe on Windows).
4. Check the app's name and SHA-256 fingerprint; explicitly approve only your own or trusted local code. The app runs in the in-game viewport. Stop app returns to the runtime.
5. Rebuild with the same project name to create a new version. Reload a source by entering its versioned project name and pressing Load source.

The compiler accepts one Java source file with main class pera.user.Game; other classes may be nested or package-private top-level classes. It compiles against PeraGame and the JDK standard library, with annotation processors disabled. Source limit 200,000 characters. Build output is stored in perafone_java_apps and source in its projects subfolder. Existing files are not overwritten.

## SDKs
- PeraGame: dependency-light API for the built-in compiler. Canvas rectangles, text, triangles, indexed perspective 3D meshes; input, tick, and lifecycle callbacks. The mesh API uses GPU triangles and painter sorting; it is not a full modern game engine, has no built-in texture or physics engine, and skips triangles intersecting the near plane.
- PeraJavaApp: advanced local JAR API using Minecraft's GuiGraphics. Compile externally with the matching Minecraft 1.21.1 / NeoForge and this SDK. It runs on the existing client render thread and may use compatible LWJGL 3 / OpenGL APIs. You must restore graphics state, schedule networking/IO off the render thread, and release resources on close.
- Both can use ordinary Java I/O and networking; open(Path) provides a per-build directory. No OS sandbox applies to trusted Java code.

Example manifest (for manually compiled JARs):
```
Manifest-Version: 1.0
Pera-App-Class: pera.user.Game
Pera-App-Name: My Game

```
Example Windows standalone build (PeraGame API):
```
javac -cp pera-java-sdk.jar -d classes Game.java
jar cfm MyGame.jar MANIFEST.MF -C classes .
```
Copy the self-contained JAR into the local Minecraft instance's perafone_java_apps directory. Refresh Local Apps. No remote app may load Java JARs; PeraStore continues to distribute sandboxed .pera code only. No manifest Class-Path is allowed; package your dependencies inside the application JAR if permitted, or use the environment's compatible APIs.

## What this is NOT
This is an in-mod Java development and application hosting runtime, not an external launcher. It does not execute arbitrary standalone Java Main-Class JARs, Windows executables, Vulkan/DirectX games or a second official Minecraft client. Official Minecraft 1.12.2 uses a separate JVM/native LWJGL 2 context; Fortnite is a separate native game. Running either embedded would require a separate game process or graphics session and a dedicated display/input bridge, which is not included. Do not treat this runtime as a universal game emulator or anti-cheat bypass.
