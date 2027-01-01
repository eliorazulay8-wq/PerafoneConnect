# Perafone Connect 1.12.0-neo.3 — Live Video source alpha
Minecraft 1.21.1 / NeoForge 21.1.209 / Java 21

This update adds source implementations for the two items remaining in the previous Connected Devices changelog: live security-camera video and video doorbell calls. It preserves the alpha 2 devices, PeraLife workspace, hardware, apps and assets. Network protocol is now 14; both clients and server must be updated together.

## Live Security Camera
1. Place the Smart Motion Camera while facing its desired viewing direction (the lens faces the placer). Keep the block in front of the lens unobstructed. Existing cameras default to south; replace them to choose a new orientation.
2. Connect it to the original Perafone power generator with power cables. Ensure it is armed and powered.
3. Hold an unlocked, charged phone, open PeraLife > Workspace > PeraHome, then Devices.
4. Enter the listed camera number and select **Live view**.
5. The live viewer uses the 1.21.1 game's actual render camera, not a static image or simulated coordinates. It changes only the client viewpoint; the player's body/position is unchanged. Use Close camera to return.

The local view uses the owner's currently loaded world chunks in the same dimension, within 64 blocks of the camera. It does not force chunks, access other dimensions, or provide an always-on independent remote camera host. Frame rate is the client's actual render rate; not benchmarked. Opaque blocks immediately in front of the lens prevent opening. Camera access ends on power loss, disarming, broken camera, device locking/removal, moving away or lease timeout.

## Doorbell video calls
1. Place the Smart Doorbell and supply power, leaving the outward lens clear.
2. A visitor right-clicks the doorbell empty-handed. The visitor gets an invitation dialog, and the owner receives an in-game invitation notification.
3. The owner opens a charged, unlocked device > PeraLife Workspace > PeraHome > Doorbell calls. Both players must explicitly select **Join call** within 60 seconds.
4. The visitor's client renders the outward doorbell camera lens; the owner receives those game-world frames. The owner's client also shares its own Minecraft world view back to the visitor. If both have compatible Simple Voice Chat installed and are not already in a call/group, the existing private voice group bridge provides audio; otherwise video-only.
5. Leave call closes the session and stops video transfer. Visitor must remain within eight blocks of the powered doorbell; the owner can be elsewhere on the same Minecraft server, including another dimension, because frames are relayed over the connection.
6. No real-world webcam, desktop capture, automatic background sharing, recording, or storage of video frames. Minecraft world frames are captured at the end of GameRenderer.renderLevel before normal screen/chat/HUD drawing. Shader/mod compatibility needs testing.

Actual streaming implementation: fixed 160×90 RGB565 frames, 28,800 bytes each, targeted maximum five updates per second per participant (~144 KB/s raw per direction before packet overhead). The server checks session ownership, two-sided consent, exact frame size, rate and liveness; forwards only to the other participant; does not decode or store images. Maximum 32 concurrent camera/call sessions per server. The current alpha has no 1080p/1440p video streaming, adaptive compression, remote camera chunk service, live playback recording, or guarantee of a particular FPS. The local security viewer is distinct from the low-bandwidth doorbell stream.

## Source changes
- `LiveCameraMixin`: controlled camera pose at Camera.setup tail.
- `LiveFrameCaptureMixin`: consent-gated world framebuffer capture at GameRenderer.renderLevel tail.
- `LiveVideoScreen` and `LiveVideoClient`: view and call consent screens, local render and remote texture display.
- `LiveVideoManager`, `LiveVideoPacket` and `LiveVideoRules`: validated leases, call lifecycle, peer-only fixed-size streaming.
- Smart-home blocks now have horizontal facing and rotated models.
- Voice group teardown checks the actual group ID rather than clearing unrelated voice groups.

## Validation and build
- Parsed all 142 Java source files without syntax errors (syntax only).
- Pure Java ecosystem, document/companies, and live video rule tests passed. Video rules cover fixed-size frames, RGB565 colors, membership, mutual consent, replay/rate limiting and timeout.
- Resource validation: 189 JSON files passed; new 4-direction blockstate combinations and models checked.
- Checked 1.21.1 mapped Camera/GameRenderer/Screenshot/NativeImage/DynamicTexture/GuiGraphics API signatures and NeoForge payload registrar documentation.
- Full Gradle build attempt failed before compilation because services.gradle.org was unreachable. No full mapped type-check, compiled JAR, actual Minecraft renderer/texture/network test, audio test or measured streaming performance performed.

Extract ZIP, enter `port`, and run `BUILD.bat` on Windows using JDK 21 (or `./gradlew build`). Requires internet and the original compatible CineBloco dependency. If successful, the JAR appears in `port/build/libs`. Do not install the source ZIP directly; do not publish as a stable release until runtime tests pass. Test renderer mixins with vanilla and shader setups, two separate clients (including a remote owner), capture output, call consent, latency/packet sizes, power loss, closing screens, disconnects, and voice-group cleanup. Back up worlds before trying this alpha.

Earlier README and Connected Update describe previous versions; this document is authoritative for the new source alpha.
