# Original Camera — audio and multiplayer video source update
Minecraft Java 1.21.1 / NeoForge 21.1 / Java 21

The existing CineBloco Camera (id `camera`) is extended. No second app or
launcher icon is registered. Its original photo shutter, selfie mode, zoom,
timer and photo gallery remain. The original 1.20.1 Forge Camera signatures
were inspected; the NeoForge 1.21.1 dependency must still be compiled and
checked in-game.

## Record
Open your unlocked Perafone > Camera. Set Quality (720p, 1080p, 1440p)
and FPS (30, 60, 120 targets). Tap Audio to choose:
- Off: silent video (default);
- Mic: system default microphone via Java Sound;
- Voice chat: outgoing transmitted microphone and incoming Simple Voice Chat
  PCM frames; requires compatible Simple Voice Chat installation;
- Mic + chat: default microphone plus incoming voice chat, without adding the
  transmitted mic a second time.

Ask other participants before recording their voices. Audio options reset to
Off after each start; recording has an explicit REC indicator. Tap Record,
then Stop, or press R in the Camera. Audio is embedded as 48 kHz 16-bit mono
PCM in the MJPEG AVI. Capture is stopped by leaving the app, losing access to
the phone, battery depletion, the 10-minute or 512 MiB clip limits. No desktop
or webcam capture. Video recording crops the rendered Minecraft world to
16:9; low-resolution framebuffers can be upscaled. Delivered FPS depends on
render performance and encoder throughput. Playback preview is downsampled
and limited to roughly 12 updates/sec, with audio played separately using
Java Sound. General Minecraft game audio and system audio are not captured.

## Share
Both players and the server need this same version (network protocol 15).
Open Camera > Videos, choose your clip using Prev/Next, then Share / Inbox.
Select an online player and tap Send invitation. The receiver opens the same
panel and taps Accept video or Decline. No media is sent until acceptance.
One active transfer per player; 64 MiB maximum per clip; rate-limited 24 KiB
chunks, validated order/size, cancel and expiry support. The server relays
bytes without writing media files. A client writes a temporary file and
validates its AVI structure before promoting it into the local library.
Bigger clips can be manually exported from <Minecraft instance>/perafone_media/videos.
The receiver must refresh Videos to see a newly received clip. This gallery
is per Minecraft client instance, not isolated storage for each phone item.

## Validation and remaining compatibility test
- Standalone Java compilation for CameraAvi, CameraAudio, CameraAudioPlayback,
  CameraShareRules and their tests: passed.
- Silent AVI encode/read roundtrip: passed.
- Audio/AVI PCM roundtrip, mixer, consent, ordering, size/rate limits, expiry:
  passed.
- ffprobe: valid MJPEG video (30 frames at 30 fps), mono pcm_s16le (48 kHz).
- ffmpeg full decode: passed.
- Java parser: all 152 source files parsed; 189 JSON resources and connected
  assets checks passed.
- Full Gradle build: blocked while fetching Gradle 8.12.1 (network unreachable).
- Real microphone input, Simple Voice Chat connection, actual multiplayer
  transfer and native UI interaction have not been tested inside Minecraft.
  This is source, not a compiled/release-ready JAR.

On a Windows PC with JDK 21 and internet, run TEST-CAMERA.bat for the
standalone checks, then BUILD-JAVA21.bat. Install the resulting jar alongside
CineBloco and the existing required dependencies; Simple Voice Chat is optional
unless its audio mode is used. Verify both players' versions match.
