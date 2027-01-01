# Live Video source alpha 3

Read [LIVE-VIDEO-UPDATE.md](LIVE-VIDEO-UPDATE.md) for the two new live video source implementations, exact limits, instructions and validation status. Source only; full Minecraft build and game testing are still required.

# Connected Devices source alpha 2

**Read [CONNECTED-UPDATE.md](CONNECTED-UPDATE.md) for new features, exact limits and build instructions.** The earlier alpha 1 and base docs below are retained for reference; this source package is not a compiled release.

# PeraLife source alpha — 1.12.0-neo.1

**Read [CHANGELOG-PERALIFE.md](CHANGELOG-PERALIFE.md) for new features, limitations, build steps and testing status.** The original documentation below describes the retained neo.29 base. This alpha is not a game-tested JAR.

# Perafone Connect 1.11.0-neo.19-multimedia — Minecraft Java 1.21.1 NeoForge

Target: Minecraft Java 1.21.1, NeoForge 21.1.209, JDK 21.

This is a separate add-on based on the supplied Perafone Connect 1.11.0 source. It is NOT a port of the proprietary CineBloco base. Install the official CineBloco 1.0.2-beta for NeoForge 1.21.1 separately:
https://www.curseforge.com/minecraft/mc-mods/cinebloco/files/9204636

The Forge combined JAR must not be put in a NeoForge 1.21.1 mods folder.

## Build
1. Install JDK 21, set JAVA_HOME, and extract this ZIP.
2. Run BUILD.bat on Windows, or run bash gradlew clean build on Linux.
3. The build downloads NeoForge, ModDevGradle and dependencies, including CineBloco from CurseMaven. If CurseMaven is unavailable, download the linked official release and run:
   gradlew.bat "-PcineblocoJar=C:/path/to/cinebloco-neoforge-1.21.1-1.0.2-beta.jar" clean build
4. Only if compilation succeeds, copy the add-on from build/libs and official CineBloco into the client/server mods folders.
5. Use a new disposable test world. Simple Voice Chat for NeoForge 1.21.1 is needed for actual voice calls.

## Changes
- NeoForge mod metadata, ModDevGradle build, Java 21.
- DeferredHolder registries and NeoForge event bus/tick events.
- CustomPacketPayload network codecs and packet distribution.
- 1.21.1 namespaced resource IDs, block interaction hooks and block entity serialization.
- Registry-aware inventory saving, component-based item matching and current recipe/loot folder names.
- PeraOS API signatures inspected against the official 1.21.1 CineBloco binary.
- Existing apps, generator, charger, computer, light, network and placed phone source retained. The original hardware/repair system described below is independent of MyPhone.
- Inherited video-call mode is only a call state/voice bridge; it is not real video streaming.

## Verification
The neo.3 Java code compiled successfully against NeoForge 21.1.209 and CineBloco 1.0.2-beta with Java 21. The neo.4 release repackages those unchanged classes with newly generated resource assets and updated metadata. No Minecraft runtime test has been performed. The original code's features and known limitations are described in ORIGINAL-FEATURES.md (its old Forge build steps are obsolete).

## Hardware update neo.2
An independent implementation inspired by real smartphone maintenance, not a MyPhone code or asset port.
- Craft a Perafone repair bench and tools (Tools and Utilities creative tab).
- Hold exactly one original CineBloco Perafone in the main hand; right-click the bench.
- Warm adhesive with the heat pad, lift with the opening kit, remove S1-S4 using the precision screwdriver, then disconnect the battery with a spudger.
- Carry tweezers and replacement components to install parts. Memory, storage and mainboard replacements also upgrade simulated specs up to 16 GB RAM, 512 GB storage, and tier 3 CPU/GPU.
- Reconnect battery, reinstall all four screws and reseal. You can leave the bench and resume on the same item. Clean the exterior using the cloth or the disconnected interior using the brush.
- Falls damage the held phone. Its GUI and the held PeraOS display have a crack overlay; the overlay is not a 3D model texture for other players. Component health is item data, preserved by placing and picking up the phone. Components have original icons and crafting recipes.
- Original charge level remains per player (not per physical phone); battery condition shortens charge life, full-equivalent charging cycles age the battery, and replacement restores health and sets charge to 50%. A failed charging port blocks charging. An open or critically damaged phone prevents add-on actions. Other native CineBloco apps may still respond underneath the blackout. Camera/speaker health is simulated, no camera or audio failure hook yet.
- The original placement break interaction now requests owner pickup so ordinary breaking does not reset item metadata; explosions may still destroy it.
- Hardware UI, server integration and multiplayer require testing inside Minecraft. Do not install a second copy of the older Perafone Connect add-on. Run BUILD.bat (now auto-selects Java 21).

## Phone Cases — neo.3
- Craft a protective case from dried kelp and a slime ball, or find it in Tools and Utilities.
- Hold a single Perafone, right-click the service bench, click **Case studio**.
- Choose a color using RGB sliders (0–255) or a six-digit HEX code, e.g. #FF0055. All 16,777,216 RGB values are valid. Apply fits one case from your inventory or recolors your current case without consuming another. Creative mode may fit without consuming an item.
- Remove the case to get it back with its exact color and condition. A damaged case does not become new when recolored or refitted. A case must be removed before heating the phone for repair.
- Cases reduce up to 60% of the simulated phone impact damage, limited by remaining case condition; absorbed damage wears the case. Broken cases no longer protect. This does not reduce damage to the player.
- The case color is saved on the item, transferred with placing/picking up the phone, and shown in its tooltip, repair UI, case preview and local held PeraOS bezel. An optional vanilla ItemColors mixin also attempts to tint the original phone's existing back-color channel and the standalone case icon; first/third-person appearance depends on CineBloco's renderer and has not been verified. The standalone case has an original hollow 3D item model. No fitted 3D shell mesh is injected into CineBloco's custom renderer.
- Previous Java compile succeeded; runtime remains unverified; original hardware and apps retained. This version uses network protocol 3, so install the same add-on version on client and server.

## Realism — neo.4
- 33 new original 256x256 UV texture maps: titanium, glass, silicone, printed circuit boards, lithium cell label, lens optics, USB port, speaker mesh, and other equipment materials.
- Custom 3D phone with slim frame, stepped corners, three camera lenses, buttons, charging port and existing screen predicate; new 3D RGB case with a raised rim and camera opening.
- 3D models for all nine replacement parts and seven repair tools; updated repair bench, charging pad, monitor, gaming PC and remaining device materials.
- The actual phone belongs to the required CineBloco base. NeoForge resource priority can depend on installed packs. If the base phone still looks old, install the optional companion Realism resource pack in the client resourcepacks folder and enable it above other packs. It contains only newly created assets; it is not a second mod and does not embed CineBloco.
- The phone retains the existing tint channel and screen-on texture reference; no extra equipped case geometry, dynamic world cracks, shader pack, or new gameplay mechanics were added. Model poses and the native live screen must be checked in Minecraft.
- To regenerate original assets, run generate-realism-assets.py with Python and Pillow (optional; textures/models already included).

## neo.5 — missing-texture hotfix
The neo.4 textures were under textures/realism, outside the directories discovered by Minecraft 1.21.1's default blocks texture atlas. All 33 materials have been moved to textures/item/realism; all model IDs are updated. Both items and blocks use this atlas. This uses the vanilla directory discovery rule instead of replacing the global atlas configuration.
Remove both the neo.4 mod JAR and the old optional resource pack before installing neo.5. If using the companion pack, replace it with the neo.5 version. The new pack includes every updated 3D model as well as its materials.
The JAR retains the previously compiled 62 classes. Atlas discovery and all material references were checked against the actual Minecraft 1.21.1 resources; no live client render test was performed.

## neo.6 — native power and touchscreen wake
- The original Forge and official NeoForge base both call the native wake routine on drawing/holding and opening the phone. The previous realism geometry protruded in front of the native live framebuffer quad. All four phone models now have glass at Z=7.73 and body geometry behind the live screen at Z=7.72, with the native screen bounds retained (5.75 x 12.25).
- The on-screen/held power and volume components use the native animated button geometry and hit positions; the added standalone visual button models use original steel texture art.
- A new client-only mixin allows tapping the actual dark screen while the phone GUI is open to wake it without a physical keyboard. It checks that the phone is sealed, its critical hardware is functional, and the synchronized battery is nonempty. Original side button, L key, lock screen, and native auto-wake are retained.
- The touch mixin was compiled for Java 21 against actual NeoForge 21.1.209 Minecraft classes, CineBloco 1.0.2-beta and Mixin 0.8.7; the previous 62 classes are unchanged. Screen plane validation and asset/atlas checks passed. Android launcher / Minecraft live rendering and input still need testing. Remove the old optional resource pack before installing the new version.

## neo.7 — PeraBrowser and PeraBank
- Minecraft 1.21.1 NeoForge, Java 21; install CineBloco 1.0.2-beta separately as before. Network protocol 4: update both client and server.
- On PC, also install Rinku 3.0.4 for NeoForge 1.21.1: https://modrinth.com/mod/rinku/version/JOrwMXrE. Rinku is optional, not bundled. It downloads its own Chromium runtime when installed. Browser is not supported on Android.
- Open PeraBrowser in the phone/tablet app grid. Type a URL or Google search, then Go/Enter. Buttons: back, forward, reload, Google home, bookmark, history, bookmarks. + creates a tab (maximum four), x closes the active tab. Ctrl-L focuses the address; click webpage to interact, scroll with mouse wheel. Tabs close when app/phone closes; history and bookmarks are session-local. Actual Chromium web rendering and website compatibility depend on Rinku; no in-game rendering test yet. No Google Chrome branding or account integration.
- PeraBank is an in-game economy, not a real bank. Each account starts with zero credits. One vanilla emerald = one credit. Deposit and withdraw through the phone or ATM, transfer to online players, view balance, inventory cash and recent transactions. Server controls all balance updates (1–4096 credits per transaction, max account balance 1 billion, no negative amounts). The world saves balances/history across deaths and restarts. Creative players can obtain physical emeralds through vanilla creative inventory.
- Craft ATM: top row iron/glass pane/iron, middle emerald/redstone/emerald, bottom three iron ingots. Alternatively find PeraBank ATM in Tools and Utilities. Right-click with empty hand; the ATM can operate without a phone. ATM access expires or ends when you walk away.
- Previous hardware, repair, cases, touchscreen and realism features retained. Building a custom phone entirely from individual parts is still a separate planned feature, not included in this update.
- Java code was compiled against real NeoForge 21.1.209, CineBloco, and Rinku 3.0.4 class files using ECJ Java 21; old unchanged classes are from successful Gradle build. Rule tests and resource validation passed; full game/client-server/Chromium run not tested.

## neo.8 — build a phone from scratch
1. Craft a Perafone assembly station (recipe uses a repair bench, iron, redstone and a comparator), or find it under Tools & Utilities.
2. Right-click the assembly station without needing a phone. Choose CPU tier 1–3, mainboard tier 1–3 (must support the CPU), 4/8/12/16/24 GB RAM, 64/128/256/512/1024/2048 GB storage, 3000–10000 mAh battery, LCD/OLED/AMOLED, camera tier 1–3, and any six-digit RGB body/case color. A case is optional.
3. Assemble chassis, CPU, memory/storage, camera/speaker/port, battery/screen, then seal and install PeraOS. Carry the parts shown in the UI. Survival also requires the precision screwdriver, tweezers, insulated spudger and opening kit; creative mode needs no materials.
4. The station checks each stage and consumes all parts only upon successful final assembly. The final new item is the real CineBloco Perafone with saved specs and unique hardware ID. A fitted case retains its original condition. No phone is produced or items consumed by merely opening or closing the station.
5. Open Specs on your Perafone or inspect its tooltip. Use the repair bench to upgrade RAM/storage up to 24 GB/2048 GB and maintain the phone.
6. CPU/RAM/storage/display/camera are simulated stats; capacity, CPU tier and display affect battery drain. The charge percentage remains the original per-player system. PeraOS installation is a simulated step, not a real OS installer. Body tint uses the existing model tint channel; in-game visuals still require verification.

Bank, browser (optional Rinku on PC), repairs, cases, native apps, and prior assets remain. Client and server must both update to neo.8 (network protocol 5). Runtime has not been tested inside Minecraft. Older hardware repair max values and protocol numbers in historical sections above describe older releases.

## neo.9 — Lifestyle update
- First time opening a single working Perafone shows a new original PeraOS welcome/setup screen. Choose a 4–8 digit PIN using an on-screen number pad, confirm it, or skip PIN protection. Open the existing native PeraOS after setup. A saved PIN is requested again each time the phone is reopened; Security allows changing/removing the PIN or locking the phone. Five incorrect unlock attempts cause a 30-second cooldown. PIN hashes and salts are stored server-side in the world data keyed by the phone hardware UUID; the item only carries setup/protected flags. This is a roleplay lock, not a real-world encryption or authentication product. Trusted server admins or other mods may bypass it; vanilla/CineBloco features outside the phone GUI are not guaranteed protected. No PIN reset feature exists; remember your PIN.
- New Arcade app: Trail Miner (collect ore while avoiding the trail and boundaries), Meteor Dodge (move left and right to avoid falling meteors), Memory Tiles (match six pairs). Use touch buttons or arrow keys where supported. These are original lightweight local mini-games; scores are not persisted.
- New PeraMail app: choose an online Minecraft player, type subject and body, send, refresh inbox, and read saved messages. Server saves up to 60 incoming messages per player across restarts. No real Gmail credentials, external email delivery, or Google service integration; use the existing browser with optional Rinku for browsing websites. Text entry uses Minecraft keyboard input; the lock and games have touch buttons.
- Phone home grid updated for an additional row of apps. Previous phone assembly, hardware, repair, case, ATM/bank, browser and other apps preserved. Install this same add-on version on client and server (protocol 6); requires CineBloco 1.0.2-beta and NeoForge 1.21.1.
- Runtime testing inside Minecraft still required, especially screen-open transition, PeraOS rendering, multiplayer lock/logout and mailbox persistence. No full Gradle build or live game launch performed in this environment.

## neo.10 — Email-first PeraOS setup
New phones: welcome/boot screen → create or continue with a unique PeraMail address → choose and confirm device PIN (or skip) → native PeraOS. The email step must be completed first on the server, even if PIN protection is skipped.
Each Minecraft player can register one case-insensitive, world-local username (3–24 letters, digits, dot, underscore or hyphen), yielding an address like jay.nova@peramail.mc. The account is saved in the world data, independent of a particular phone. PeraMail now displays the registered address, sends to registered aliases (including offline recipients) or retains the online-player picker. Existing neo.9 phones preserve their PINs; after unlocking, players without an email are prompted to register one before entering PeraOS. Existing inboxes are preserved.
This is an original in-game mail service, not Gmail/Google. Do not enter a real Gmail address or Google password. Existing games, browser, bank, assembly and repair features remain. Client and server must use neo.10 (protocol 7).
Java 21 compilation and isolated rules tests passed. Live Minecraft UI, world persistence and server networking still require in-game testing.

## neo.11 — AI Chat (GPT-6.2 Sol High)
Open the AI Chat app on the Perafone home screen. The app makes real text requests through the OpenAI Responses API, model gpt-6.2-sol, reasoning.effort=high, store=false and max_output_tokens=4096. It displays the final answer, not internal reasoning, and retains up to four successful exchanges for follow-up questions during the current login session. New clears the current chat; Older and Latest move through the conversation. The app sends only the typed question and recent chat context to OpenAI; it has no world-control tools, browsing, image input, voice or file access.

### Enable it
1. Obtain an OpenAI API key privately at https://platform.openai.com/api-keys and enable API billing/access. The API is separate from ChatGPT Plus/ChatGPT subscription usage. Never put a key in a JAR, chat, PeraMail, server configuration distributed to players or screenshots.
2. On your Windows PC, open PowerShell and run setx OPENAI_API_KEY "YOUR_API_KEY" with your real API key in place of the example. Quit and reopen your Minecraft launcher so the new JVM inherits the environment variable. On Linux/macOS export OPENAI_API_KEY before launching the host process. No key is shipped in the mod.
3. Install the neo.11 mod with official CineBloco 1.0.2-beta and open a charged, unlocked single Perafone.
4. Open AI Chat, type a question and press Send or Enter. The app may take time to respond at high reasoning effort. If no key is present, it displays a configuration message; no fake model is used.

Single-player/LAN: only the integrated-server owner may send paid requests. Dedicated servers: set the host OPENAI_API_KEY and PERAFONE_AI_ALLOWED_PLAYERS to a comma-separated list of authorized player UUIDs, or leave AI disabled. Treat access as permission to spend the host's API credits. Only use trusted authenticated players; offline-mode identities can be impersonated. A process-local global limit of 50 requests per UTC day, 12 seconds per player per question and two simultaneous requests is applied; the limit resets if the host process restarts, and is not a hard billing cap. Each accepted request can incur charges even on timeout. Configure project billing controls separately. Keys are not sent to clients. No real API request was made during build. Model availability depends on the host's API account.

All prior PeraMail, email-first setup, PIN, games, bank, PC browser, assembly, hardware and repair features remain. Client/server must both use neo.11 (protocol 8). Live Minecraft GUI, authenticated API requests and actual multiplayer need testing.

## neo.12 — PeraStore and Developer Studio
Open PeraStore from the phone home grid. Store lists published mini-apps, including five starter apps. My apps lists installed and personally created apps. Install a public app and open it through My apps, or tap Studio to create an app. Studio provides templates, a text editor (type, Enter, Backspace, Left/Right to move cursor, Up/Down to scroll, Ctrl+V paste, Ctrl+C copy), a syntax help page, Preview (runs locally), and Save app. Save creates a private installed app. From the app detail screen choose Publish to make it available in the current world's store, Uninstall, or Delete creation (two taps). Edit code / copy makes a new independent draft. Published apps and installed IDs are persisted in a world SavedData file. They are not shared across unrelated Minecraft servers and do not appear as individual native PeraOS home icons: launch them through PeraStore / My apps.

### PeraScript
This bounded, declarative programming language is specific to the phone sandbox; it does not run Java, JavaScript, native binaries, shell commands, game commands, file I/O, reflection, or arbitrary internet requests. Example:
```
app Ore Counter
color #285B64
text Count your ores
counter 0
button Add ore|add 1
button Reset|reset
button Hello|say Welcome!
```
Use up to 4 text lines and 5 utility buttons. Numbers are bounded -9999..9999. Game types: game tap 20 (5-60 seconds), game memory, game dodge, game quiz. For quiz, add 1-5 question lines formatted question Question?|Option A|Option B|Option C|1, where the final number is the correct choice 1–3. Templates show valid examples. Code is capped at 1800 characters and 30 lines. Games have local runtime scores/state that reset when reopened; no real-world currency or Minecraft inventory effects. The public store is capped at 200 listings, 16 creations/player, and 24 installed apps/player. The current build doesn't support editing an existing listing in place, arbitrary software, or dynamically generated new game engines.

### AI builder
In Studio choose AI build, type an idea (up to 240 characters), and press Generate code. The existing GPT-6.2 Sol High API writes PeraScript from your prompt. The server validates the output before returning it to the editor. Preview it, then explicitly Save app and Publish if desired. No code is executed or published automatically. Uses the previous OpenAI API key, access controls and shared rate/usage limits; API fees may apply. Model output is not guaranteed to be valid; on invalid code the app shows a validation error. No live API call was made during build.

Install the same neo.12 on both client and server (protocol 9). All previous features are retained. Java compilation and isolated logic tests passed; native GUI, in-game gameplay, AI connectivity, multiplayer sharing and world save/reload need live Minecraft verification.

## neo.13 — Advanced PeraScript and .pera files
Legacy scripts still work. Advanced programs use app Name, optional color #RRGGBB, then script. The interpreter supports global integer/string variables (var and set); integer arithmetic + - * / %, comparisons == != < > <= >=, boolean and/or/not; if/else/end; repeat and while blocks; functions with up to eight parameters called with call name(...); builtins random(min,max), min, max, abs, clamp(x,min,max), str(x). Function arguments are local and other variables are global. Variables are initialized in declaration order. Functions do not return values; use globals for results. Event handlers on start, tick, draw, tap, key run independently. Tick/draw are sampled at roughly 10 Hz while the app is visible, not tied to server ticks. Input variables touch_x, touch_y, key (GLFW key code), ticks, width, height are read-only. The 140x200 virtual drawing canvas exposes rect x,y,w,h,"#RRGGBB" and text x,y,value,"#RRGGBB"; draw calls should be placed in on draw. State resets on reopening. Integer values clamp to ±1,000,000 for arithmetic, and strings are bounded. No file I/O, OS commands, Java, network, game commands, arrays, arbitrary graphics, or native Android app support within scripts.

Limits: 12,000 source characters, 260 nonblank advanced lines, 64 globals, 16 functions, 128 iterations per loop, 1,500 statement steps/event, 8 call levels, 120 draw commands/event; a runtime error pauses the script. The server validates syntax before publishing and clients interpret in a sandbox. Use the Crystal Quest advanced template for an example.

### Local Files
Studio → Files opens the Minecraft instance's perafone_scripts folder. Save .pera writes a new file from your editor; select a file and choose Edit or Play. Existing filenames are not overwritten: use a new name. Copy external .pera files into this folder to import them. The file picker only accepts plain .pera filenames without directory traversal, rejects symlinks, and is separate from script execution. It is local to your Minecraft client/instance. To share with players use Studio Save app, then Publish in PeraStore. The game runtime cannot read or write files itself.

AI Builder now receives the advanced language grammar, including custom events and draw primitives; generated source is still validated before preview and users manually publish. It uses GPT-6.2 Sol High with the existing OpenAI API key; charges may apply. The AI output cap is smaller than the editor limit.

Client/server protocol 10. Java 21 compilation, local interpreter/game rules, file round-trip and earlier regression tests passed. Actual Minecraft UI, multiplayer, API connectivity and full Gradle clean build remain untested.


## neo.14 — Developer laptop, creative gallery and guide
- Perafone Connect creative tab is ordered before the vanilla building blocks tab and the CineBloco principal tab. It includes every add-on item/block item and the base phone/tablet. The placed-phone technical block is represented by the phone item.
- PeraScript Guide is a written book given once per player per world on login; another can be crafted with a book plus redstone or found in the creative tab.
- Developer Laptop: place and right-click. No held phone is needed. Craft using iron ingots, one glass pane and redstone. Its screen offers the shared PeraStore, My apps, multiline coding studio, templates, live app preview, .pera files, and AI Build (host API configuration unchanged).
- Save an app to create a private entry, then click Publish to all PeraStores. Phones and laptops on the same world/server share a catalog. Open public store views refresh when new apps are published; users still choose Install. Separate servers do not share app listings automatically.
- The laptop has a ten-minute idle session that renews on store requests and requires proximity to the placed block. If expired, reopen the laptop.
- Protocol 11: update client and server together. CineBloco 1.0.2-beta is still required. Full in-game rendering, multiplayer, and actual login/creative tab position were not tested in Minecraft.


## neo.15 — PeraScript Academy
- Expanded the PeraScript Guide written book from 13 to 97 pages, with a page-numbered table of contents. It teaches every supported language construct, introductory templates, game design, input, graphics, timers, movement, collision, scoring, health, difficulty, game states, functions, loops, debugging, limits, AI, file handling and publishing.
- This edition is automatically given once per player per world, including existing players upgrading from neo.14. You can also obtain another in the Perafone creative tab or by crafting it.
- Five original lesson programs are now available as built-in Studio templates and shared PeraStore entries: First Counter, Tap Trainer, Timed Rush, Sky Runner and Grid Painter. Source code appears across the guide pages, and all five standalone .pera files plus the readable course text are in examples/.
- Game code uses the existing sandboxed PeraScript interpreter, not arbitrary Java or native APIs. Program progress is local and not persistent across runtime restarts.
- Protocol remains 11: no networking changes. Keep CineBloco 1.0.2-beta and use Java 21 / Minecraft 1.21.1 NeoForge.
- Java 21 compiled course/parser classes; two matching integration changes applied to prior compiled classes using ASM. Full clean Gradle build and live Minecraft rendering were not performed. Course examples and store logic passed isolated tests, and every page was checked against the Minecraft ASCII font atlas for the book's 114-pixel width and 14-line visible height.


## neo.16 — Guide book opening fix
Minecraft 1.21.1 ServerPlayer.openItemGui checks specifically for the vanilla written-book item. A custom WrittenBookItem therefore did not open. The registered Perafone guide now uses GuideBookItem, which directly opens Minecraft's BookViewScreen on the client from the canonical 97 course pages. The original registry ID is unchanged, so old guide stacks also open and display the current edition. Contents pages now contain clickable chapter links. Server-side behavior and protocol 11 remain unchanged. Compiled new classes against actual Minecraft/NeoForge 21.1.209 and applied the matching constructor replacement to the previously compiled DeveloperContent class. Structural regression and resource tests passed; live Minecraft UI testing and full clean Gradle build remain untested.


## neo.17 — Embedded Java game-development runtime
- Java Runtime opens an actual in-game application viewport from the developer laptop or the Java button in phone PeraStore; it never launches an external executable.
- Java Studio provides a multiline editor, explicit local compiler, build diagnostics, versioned JAR output/source persistence and source reloading. Requires Minecraft to run on a complete JDK 21+ with the compiler module and standard library.
- The public PeraGame SDK (see sdk/README.md and sdk/pera-java-sdk.jar) supports real Java, standard filesystem and network APIs, 2D drawing, perspective indexed 3D mesh triangles via Minecraft's OpenGL renderer, input and lifecycle callbacks. Prism Runner is a complete original editable 3D game project. The advanced PeraJavaApp SDK exposes the actual Minecraft GuiGraphics API and compatible LWJGL3 context; it is for externally compiled trusted applications.
- Local Java JARs are discovered only inside perafone_java_apps. An explicit client-side confirmation shows the app fingerprint; the approved JAR is copied and reverified before loading. Java code is NOT sandboxed and has the permissions of the user's Minecraft process. Do not run untrusted code. No networking packet or shared .pera program can request Java execution. PeraStore remains a sandboxed .pera catalog.
- Java projects run within the active Minecraft JVM; this is not a standalone app emulator, arbitrary Main-Class launcher, complete Fortnite-like engine, or a way to run another official Minecraft instance. Existing native games need their own graphics/process session and an embedding bridge, not included.
- PeraScript Academy now has 100 pages with an additional Java Runtime chapter. Existing books open these canonical pages automatically.
- Existing features and protocol 11 retained. New classes compiled against NeoForge Minecraft 1.21.1 and Java 21. For the original CineBloco API symbols, the supplied CineBloco JAR was used; the recompiled phone class adds only the Minecraft setScreen external reference. Full clean Gradle build/live Minecraft UI/OpenGL/real internet and commercial games were not tested.


## neo.18 — Remote game compatibility bridge
Adds the in-Minecraft Remote game session screen inside Java Runtime (phone or laptop). Display and optional control of a separate authorized desktop/game session via RFB 3.7/3.8 over local loopback or an authenticated encrypted local tunnel. A standalone optional PeraLink Host JAR captures the selected desktop using Java AWT Robot and can forward input with explicit consent. It never launches or injects into games. See remote-host/README.md for complete setup. Supports raw and zlib framebuffer updates, view-only, password auth, keyboard/mouse, remote Escape, disconnect and F10 local release; maximum viewer display 1920x1080. Pacing 30/15 updates per second depending on resolution, actual performance depends on capture/network/graphics. No audio or guaranteed relative mouse, commercial anti-cheat/DRM/capture compatibility, or universal executable support. The game itself runs elsewhere and must be legitimately installed. The viewport is inside Minecraft. The existing Java SDK and PeraScript course remain. Protocol 11 unchanged. Module compiled against actual Minecraft/NeoForge class files. Actual loopback auth, zlib/raw frame and input tests passed with fake desktop backend. No full Minecraft live render, real AWT captures, commercial games or clean Gradle build tested.


## neo.19 — Multimedia remote games
- 2560x1440 maximum framebuffer dimensions, client-selectable 15/30/60 FPS cap (30 cap above 720p); actual FPS is not guaranteed.
- PeraLink Host 1.1 supports explicit capture of a compatible OS audio input with separate authenticated 48kHz stereo PCM stream on video port + 1. Select a system loopback input, not an unintended microphone. The viewer plays audio via Java Sound, disabled by default.
- Optional controller mapping converts standard GLFW gamepads to normal keyboard/mouse commands. Optional Look mode negotiates the companion's relative-v1 extension; local cursor capture and movement delta forwarding use ordinary OS cursor movement at the host, not raw hardware injection. F10 releases controls/cursor. View-only and local authentication retained.
- Existing Java game SDK and sandboxed PeraScript remain. Remote games still run on a separate desktop/session. Nothing is installed, bypassed or patched in a commercial game. No universal game compatibility claim, native virtual gamepad, raw mouse guarantee, audio device availability guarantee or measured performance guarantee.
- Mod classes compiled against actual Minecraft/NeoForge and Java 21. Companion compiled Java 21. Actual RFB auth/raw/zlib/relative input and PCM channel tests passed with mock display/audio devices; gamepad mapping logic tested. Live GUI, GPU, physical audio device/controller and commercial game compatibility remain untested. Protocol 11 remains unchanged. See remote-host/README.md.

## neo.20 — High-refresh remote video
- 1080p and 1440p source resolutions with selectable 15/30/60/90/120/144 FPS target, default 120. Both ends now pace start-to-start without the former resolution-dependent hard 30 FPS cap.
- PeraLink Host 1.2 adds a negotiated full-frame JPEG extension with fixed quality 78, native Minecraft texture decoding, and measured RX/upload counters. Legacy RFB raw/zlib fallback remains. Actual game throughput depends on AWT screen capture, CPU JPEG encoding, network and Minecraft render rate; no hardware encoder or guaranteed 60/120/144 FPS.
- Game execution remains on a distinct authorized desktop/session; the viewer, controls and audio remain inside the phone/laptop. No universal commercial-game compatibility guarantee.
- Java 21 compile and synthetic actual protocol tests passed at 1920x1080 and 2560x1440, with raw/zlib, auth, audio and input regressions. No live game/GUI or clean Gradle test. See remote-host/README.md.

## neo.21 — Extended remote compatibility
- Source size up to 3840x2160, 15/30/60/90/120/144/165/240 FPS pacing targets. Lower resolutions unchanged. No live game FPS claim.
- Adds RFB 3.3 authentication compatibility and bounded standard CopyRect, RRE, Hextile decoders, retaining raw/zlib/JPEG and desktop resize. Optional PeraLink Host 1.3 software FFmpeg MJPEG capture backend (Windows gdigrab, Linux X11 x11grab; separate installed executable) sends latest compressed frames without Java re-encoding. Host now processes input independently from frame capture; gamepad aim is scaled by time with higher polling rate.
- Existing phone/laptop apps, Java SDK, PeraScript, repairs, banking, etc. retained. No native arbitrary commercial executables inside Minecraft, GPU hardware encoding, virtual native gamepad, DRM bypass, or universal compatibility.
- Compiled changes against actual NeoForge 1.21.1 classes, host against Java 21. Tests: synthetic 1080p/1440p/4K JPEG frames, raw/zlib, VNC 3.3 authentication and CopyRect/RRE/Hextile, real FFmpeg synthetic JPEG process, input during blocked capture, audio and controller mapping. Real Windows/X11 desktop capture, live Minecraft UI, complete clean Gradle build and game FPS untested. See remote-host/README.md.

## neo.22 — Minecraft inside Minecraft streaming shortcut
- New original Minecraft Stream phone app and developer laptop shortcut, targeting the user's installed Java Edition 1.12.2 (or other versions) via the existing PeraLink viewer. Local nonsecret preferences persist; no credential storage.
- Host 1.4 optional explicitly authorized one-shot open-selected-Minecraft-Launcher command, no remote path/argument input; only authenticated control-enabled clients can request it. Choose the installed game version in the streamed official launcher. No commercial game or launcher files bundled; separate desktop/process required.
- Existing app and game features preserved. Compiled changed classes with Java 21; registration and icon index narrowly patched against prior class. Actual loopback launcher callback authorization, settings, video/audio/input, legacy VNC and FFmpeg synthetic stream tests passed. Not a live Minecraft or actual official launcher test. Full clean Gradle build untested.

## neo.23 — PeraOS Software Update / Release Studio (Minecraft 1.21.1 NeoForge)
Install this mod JAR once on the Minecraft server (or singleplayer client) and every participating client. Existing Perafone items using the original cinebloco:perafone registry ID start at factory PeraOS 1.0 without losing their existing hardware/account data. Pick up any placed phone and hold one working, unlocked phone. Each phone stores its own installed release snapshot; the world stores one current published release.

**Publish:** Open the new Software Update app on the phone home grid. An operator (permission level 2 or higher; in singleplayer enable cheats if needed) sees Create PeraOS update. Enter a release version and notes, tap the accent color to cycle colors, and optionally paste a .pera app from Studio into the code field (Ctrl+V; Ctrl+A clears the selected field; Ctrl+C copies it; Enter inserts a newline in notes/code). Preview the optional app, then Publish and Confirm Publish. The server validates the data and broadcasts an availability notice. To publish no bundled app, clear the code field before publishing. Preview with blank code fills the sample counter app.

**Install:** Players hold and unlock their own working phone, open Software Update, refresh, and press Install update. At least 20% charge is required. A device/release ID check prevents changing a different device or installing a newer unreviewed release. The installed release version appears in Specs, its accent color applies to Specs/Software Update headers, and its bundled PeraScript app can be opened from Software Update after installation. Subsequent releases do not change already installed snapshots until a player presses update. The update package and server's latest release persist in item custom data and world SavedData respectively. Existing account, damage, battery, hardware, and case tags are untouched.

**Scope:** The published release is a data-only package (version, notes, accent theme, optional sandboxed .pera system app), not a replacement for the NeoForge mod or arbitrary Java/Minecraft OS binaries. It works across existing/new original Perafone items on the upgraded server, not other unrelated phone mods or unupdated clients/other servers. No Internet service or universal cross-server release channel. A single initial mod update is required. PeraLinkHost 1.4 is unchanged.

**Validation:** Java 21 compile of affected classes against actual Minecraft/NeoForge classes and prior supplied CineBloco API passed. New app registration/icon patched narrowly against earlier compiled class to match source. Pure validation and SavedData serialization tests passed (release records, IDs, old snapshot persistence model, malformed data fallback, PeraScript parser). Live phone GUI, real multi-player item installation/publishing and full clean Gradle build remain untested.

## neo.24 — PeraOS Update Laptop and portable .peraos release files
After the one-time client/server mod upgrade, the laptop imports data-only OS packages while Minecraft is running. No Minecraft restart, resource reload, or new mod JAR is required to publish/install another compatible .peraos package.
1. Find **PeraOS Update Laptop** in the Perafone creative tab (registry ID perafone_calls:os_update_laptop) or craft it from a Developer Laptop, two redstone, emerald and iron ingot. Place and right-click it.
2. Download a .peraos package, e.g. examples/PeraOS-2.0-Ocean.peraos. Drop the file over the open laptop GUI, or click Open update folder, copy it into the instance's perafone_os_updates folder, click Refresh files, then select it. File reads are local to the operator's Minecraft client.
3. Check the version/theme/release notes and optionally preview the bundled app. Click Publish update to server, then confirm. The server checks operator permissions, active nearby update laptop, file schema and app code again. Duplicate current package contents are ignored. The release is persisted on the server; online players get a chat and Perafone notification. Offline players see the latest release upon checking Software Update.
4. Anyone with an existing/new cinebloco:perafone holds and unlocks a working phone (20% charge minimum), opens Software Update, and presses Install update. Installed release snapshots remain per-device.
5. New packages require no restart as long as they use the supported format. .peraos is JSON with exact fields format ("peraos-1"), version, notes, accent (decimal RGB), script (one sandboxed optional app). It is not a JAR, arbitrary Java code loader, or OS kernel patch. New native Minecraft items, blocks, Java behaviors, protocol or engine changes still require a new mod JAR and restart, and all participating clients/server need neo.24 installed once for the new laptop to exist. PeraLinkHost 1.4 remains unchanged.
Validation: actual Java 21 incremental compilation of new laptop block, session, client screen, import codec, manager and client hooks passed against Minecraft NeoForge classes and supplied CineBloco symbols. Narrow DeveloperContent.init integration patched to match source. PeraOsPackageTest validates actual example and local folder import, wire encode/decode, size, extension, fields, forbidden Java and duplicate-content handling; existing release storage tests passed. No live Minecraft client/server, recipe crafting, GUI render or full Gradle build tested.

## neo.25 — PeraOS AI Studio and local API configuration
- In Minecraft 1.21.1 NeoForge open Mods > Perafone Connect > Config (NeoForge IConfigScreenFactory extension). Type your own OpenAI API key into the masked field and Save key. No restart needed to change the key. Optional Remember on this device saves the key in local config/perafone-ai.local.key as plaintext restricted to owner permissions on POSIX systems; keep that file private. Default is session-only; Remove key removes the saved file and memory reference. Do not share the key or put it in a .peraos file. If the Mods extension is unavailable, open the PeraOS Update Laptop > PeraOS AI > AI Settings for the same screen.
- The same client-side key powers PeraStore AI generation (phone and developer laptop) and the PeraOS Update Laptop AI. PeraStore uses the prior server-based AI route if no local key is configured. The phone's existing general AI Chat server route is unchanged. The local key is never included in Minecraft packets, prompts, exported files, server state or logs. It is sent as an Authorization header directly over HTTPS to OpenAI only for user-requested AI calls. User pays their own API usage; a ChatGPT subscription alone does not supply an API key or credits.
- Open PeraOS Update Laptop > PeraOS AI. Type a message and Send message to discuss an update; follow up in the same chat. Click Build .peraos to generate an actual portable JSON package from your conversation (and optionally the currently imported release). The client validates against the supported data schema and PeraScript parser before writing a new non-overwriting .peraos file in the instance's perafone_os_updates folder. It automatically imports the validated draft for review. Preview bundled app, then explicitly Publish and confirm as an operator. Nothing is published by AI alone; players install it via Software Update without restarting. Model: gpt-6.2-sol, reasoning high, no tool calls, store false. Package generation allows up to 12000 output tokens including reasoning; incomplete and invalid outputs are rejected. Source https://developers.openai.com/api/docs/models/gpt-6.2-sol.
- Only compatible data-driven features can be updated (.peraos version, notes, accent, one sandboxed PeraScript app). Native Java/engine/block changes still require a mod update/restart. PeraLinkHost 1.4 unaffected.
- Tests: local secret lifecycle with fake key, request/body schema, mocked API output, .peraos validation, file save/no overwrite, incomplete/error rejection, previous release import/storage tests. No paid or real API call was made. Full clean Gradle, live Minecraft GUI, actual Mods-menu registration/runtime behavior, real API responses, multiplayer publication and install remain untested. NeoForge config registration is a narrow reflection integration into existing client setup, with laptop fallback.

## Free Web AI (neo.26)
Install Ollama on the Minecraft client computer and download a model (for example
`ollama pull qwen2.5-coder:7b`). With Ollama running, click **Free Web AI**
in the PeraOS Update Laptop, PeraStore Studio → AI build, or the mod's AI Settings.
Your default browser opens a private localhost website; no OpenAI account or API
key is used by this web workflow. The optional older API mode is unchanged.
Select the installed local model. Ask AI, Build .peraos, or Build .pera.
Review generated files, then download or Save to Minecraft. Reopen/refresh the
Update Laptop's package list or PeraStore Studio → Files to find saved files.
Only an authorized publisher can distribute OS updates on the Minecraft server.
The website runs while Minecraft is open, only on loopback; it is not a public
cloud AI service. Local model performance and generated-code quality vary.

## neo.27 Cloud AI
The Cloud AI button now opens a configured public HTTPS website. The former local
Ollama mode is no longer used by the button. Configure the URL when you first
click Free Web AI, or in the separate Cloud AI website setting. Distribute
config/perafone-cloud-ai-url.txt containing your deployed URL with modpacks to
avoid configuring each player. Download and import the separate cloud website
packages into the Update Laptop or PeraStore files. No client API key is needed.

## neo.29 Hosted Perafone AI
The default website is https://perafone-ai-studio.vercel.app/.
Click the Perafone AI phone app or the Update Laptop button to open the website.
The existing optional local URL config overrides the default; reset by removing
config/perafone-cloud-ai-url.txt if you previously entered a different address.
The generated .peraos downloads to the browser's download folder; import it
into the Update Laptop. Players do not need AI API keys or local models.
The hosted AI is shared and limited by project and account allowances.

## Original Camera video recording update
See [CAMERA-UPDATE.md](CAMERA-UPDATE.md) for usage, features and build/test limitations.

## Render compatibility
See [RENDER-COMPATIBILITY.md](RENDER-COMPATIBILITY.md) for the pre-HUD capture change,
shader test procedure and the unresolved Iris/Sodium startup error.

## Camera startup error fix
See [CAMERA-STARTUP-FIX.md](CAMERA-STARTUP-FIX.md) for the native Camera mixin
removal, replacement controls, and installation/test instructions.
