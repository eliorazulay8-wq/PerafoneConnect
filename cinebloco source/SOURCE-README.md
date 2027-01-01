# CineBloco recovered/decompiled project

This folder contains Java source reconstructed from `cinebloco-1.20.1-1.0.2-beta.jar`
using CFR 0.152, plus the original mod resources and metadata.

## Important limitations
- This is decompiled/reconstructed source, NOT the creator's original source project.
- Decompilation can lose comments, parameter names, generic details, and some source-level structure.
- The JAR was built for Minecraft 1.20.1 Forge. Many Minecraft/Forge method names in the
  decompiled files may be obfuscated or production-mapped. This folder does not yet include
  a verified ForgeGradle build configuration, so it is not a ready-to-build project.
- The mod metadata identifies the project as All Rights Reserved and credits Hiro Studios.
  Check the creator's permission/license before redistributing or publishing modified builds.

## Phone-related code locations
- `src/main/java/dev/cinebloco/item/PhoneItem.java`
- `src/main/java/dev/cinebloco/client/media/PhoneRuntime.java`
- `src/main/java/dev/cinebloco/client/peraos/PeraOS.java`
- `src/main/java/dev/cinebloco/client/peraos/apps/`
- `src/main/java/dev/cinebloco/net/`
- `src/main/java/dev/cinebloco/server/PhoneActions.java`

## Requested phone features
The requested SIM/number assignment, contacts, calling, WhatsApp-style messaging,
video/audio calls, notifications, connectivity settings, lock PIN, and charging system
are not present as a complete feature set in the original decompiled code. They need
to be implemented and integrated with the existing PeraOS UI, server networking,
persistence, and multiplayer rules. Real-time voice/video also needs a separate
audio/video transport design; it cannot be achieved by adding UI screens alone.

---

## CineBloco Ultimate Phone upgrade - development snapshot

This snapshot begins the requested upgrade **inside the existing CineBloco project**. The original Perafone item, model resources, animations, PeraOS code, applications, and existing networking code have been retained.

### Implemented in this snapshot
- Added a `Pera Mobile SIM Card` item to the existing CineBloco item registry and creative tab.
- Right-clicking the SIM card on the server assigns the player a stable, unique `+972-5X-XXX-XXXX` number.
- Phone-number ownership is keyed to the player's UUID and stored in overworld `SavedData`, so it survives logout and server restart.
- Added `/cinephone number` and `/cinephone help` commands.
- Added an item tooltip showing the activated number and network name.

### Not implemented yet
This is **not yet the complete Ultimate Phone described in the project specification**. In particular, this snapshot does not yet include phone-side SIM insertion/removal, PeraOS app screens for contacts/messages/connections, persistent conversations, group chats, call signaling/state, real microphone streaming, webcam streaming, lock PIN, or battery simulation. Voice/video require a separate real-time media transport and signaling service; Forge packets alone are not a microphone/webcam transport.

### Important source/build limitation
The project was reconstructed by decompiling the published CineBloco JAR, not recovered from the original creator's source repository. Decompiled method names and source reconstruction may prevent a clean ForgeGradle compile. The included Windows `BUILD-JAR.bat` downloads Gradle 8.1.1 and attempts `clean build`, but this snapshot has **not been successfully compiled or tested in Minecraft**. Do not treat a successful build or runtime compatibility as verified until built and tested with Java 17 and Forge 1.20.1-47.4.28.

The mod metadata credits Hiro Studios and identifies the project as All Rights Reserved. Obtain permission before redistributing or publishing modified builds.
