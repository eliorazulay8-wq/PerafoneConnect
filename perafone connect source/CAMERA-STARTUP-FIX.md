# 1.12.0-neo.7 — Camera startup crash fix
Minecraft 1.21.1 / NeoForge / Java 21

The supplied crash report from 2026-12-29 16:54:48 reports
`java.lang.NoClassDefFoundError: com.perafone.calls.mixin.NativeCameraMixin is invalid`
when CineBloco constructs PeraOS during Perafone's client initialization.
The report does not contain the original Mixin validation failure, so the
precise reason that Mixin was invalid is not confirmed.

## Fix
- Removed NativeCameraMixin.java and its registration from the mixin JSON.
- Removed all production references to the invalid mixin class.
- CameraControls is an ordinary Java controller; the existing PeraOSMixin
  renders its video panel only while the original native app with id camera
  is open, and PeraScreenTouchMixin forwards only panel input to it.
- Native photo shutter, zoom, timer and selfie remain owned by CineBloco.
  If the selfie view bypasses the native phone display, a small fallback
  recording control appears in the same Camera screen. R starts/stops video.
- Video gallery, microphone/Simple Voice Chat recording, AVI playback,
  multiplayer sharing, and the pre-HUD shader-friendly frame capture remain.
- Closing the native Camera/phone or locking the device stops recording and
  releases preview textures. No extra Camera launcher entry is registered.
- Network protocol 15 unchanged.

## Build and install
Extract the ZIP in a fresh directory and run BUILD-JAVA21.bat in port.
Replace the previous 1.12.0-neo.6 JAR in mods with the new neo.7 JAR from
build/libs. Do not retain both versions. Run the game first in a test
instance without opening a valuable world. Then test the native Camera,
recording, gallery, selfie, and shaders. If a new crash occurs, send
latest.log with the initial Mixin error (not only the final crash report).

## Validation here
- 152 Java source files parsed successfully.
- Asset and Camera capture regression checks passed; no production
  NativeCameraMixin source/registration remains.
- AVI audio/video, mixer, sharing consent, ordering, transfer limits and
  expiry standalone tests passed.
- Full build blocked at Gradle wrapper download (network unreachable).
- Minecraft startup, exact NeoForge native API compatibility and shader
  rendering have not been tested here. This is a targeted source fix;
  it is not a verified compiled JAR or guarantee of all mod compatibility.
