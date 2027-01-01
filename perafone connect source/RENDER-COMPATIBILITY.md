# 1.12.0-neo.6 — render compatibility update
Minecraft Java 1.21.1 / NeoForge / Java 21

## Changes
- Removed the add-on's direct GameRenderer.renderLevel capture injection.
- World frame capture now runs at NeoForge's client-only RenderGuiEvent.Pre
  (LOWEST priority) before HUD drawing. The existing main framebuffer capture
  is retained. No direct Iris or Sodium classes are referenced.
- Framebuffer reads only occur during a recording or an explicitly joined
  doorbell video session. Startup, menu and idle render events are skipped.
- Invalid frame dimensions and captures that finish after recording stops are
  discarded. Capture exceptions stop the session instead of continuing.
- Native Camera app, photo controls, video resolution/FPS settings, microphone
  and Simple Voice Chat capture, AVI playback and video sharing remain.
- Network protocol stays 15; no packet changes. Use matching mod versions on
  both clients and server to minimize compatibility problems.

## Why this is not a confirmed startup-crash fix
The supplied crash report shows Iris calling Sodium's config registration and
throwing "Mod with id iris not found in ModList" during Minecraft post-init. It
does not show a Perafone capture stack frame. This change removes one potential
render-hook conflict but does not patch Iris or Sodium, their registration
systems, or Sable. It cannot guarantee all shader packs and combinations.
NoRestart and FastBoot were present in the reported mod list; their involvement
has not been proven.

## Test on your PC
1. Back up the instance (especially worlds and configuration).
2. Build with BUILD-JAVA21.bat. Replace only the existing Perafone Connect JAR
   with the new one under build/libs; don't keep both JAR versions.
3. Start a separate test instance with NeoForge 21.1.268, CineBloco and Perafone.
4. Test the Camera, recording, playback and sharing without shaders.
5. Enable the current Iris and Sodium pair, then Bliss. Confirm a recorded
   AVI shows the shader-rendered scene and that the frame rate is acceptable.
6. Test F1/hidden HUD, selfie mode and world changes. If the pre-HUD event is
   suppressed by a renderer or hidden HUD, capture may yield no frames.
7. Add other mods back in groups and then isolate any failing group. If the
   Iris registration crash remains, try the same instance without Perafone
   temporarily to confirm whether it contributes to the crash. Keep backups;
   do not load a valued modded world without its required mods.
8. Send the new latest.log and crash report if it fails.

## Validation in this workspace
- 152 Java files parsed successfully.
- JSON/asset checks and capture-hook static regression test passed.
- Silent AVI, PCM audio, voice mix buffer, sharing consent and transfer limits
  standalone tests passed.
- Gradle 8.12.1 wrapper download failed (network unreachable). Full compile,
  Iris/Sodium startup, native camera rendering and Bliss shader playback are
  not verified. This is a source update, not a compiled or certified JAR.
