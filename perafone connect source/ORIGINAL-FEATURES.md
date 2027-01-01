# Perafone Connect 1.11.0

Forge 1.20.1 add-on code for CineBloco PeraOS. The combined release JAR includes CineBloco 1.0.2-beta and Perafone Connect in one file. Minecraft and Forge are required. Simple Voice Chat is optional; it is required only for voice calls.

## Power network

Craft **Iron Coal** by placing one coal and one iron ingot next to each other in a crafting grid. Put Iron Coal in a **Power Generator** to fuel it for 60 seconds per item. Connect the generator to **Power Cable** and **Wall Outlet** blocks. The electrical path can run through either block and must reach the device:

`Power Generator → Power Cable / Wall Outlet → Perafone Charger or powered computer equipment`

The generator holds up to ten minutes of fuel. It burns fuel only while an active load is using power: a phone is charging, a PC screen is open, or a ceiling light is switched on. When idle, it conserves its fuel. Right-click with Iron Coal to fuel it manually. Put a **Fuel Hopper** next to it and right-click the hopper while holding Iron Coal to stock its 27 slots; when the generator reaches zero, it automatically draws one Iron Coal from the hopper. Sneak-right-click the hopper with an empty hand to remove a stack.

A powered Perafone Charger restores one battery percentage per second. When the phone reaches 0%, its PeraOS display turns completely black until it is charged again. Once started at a powered charger, charging continues while the phone is placed.

Craft a **Ceiling Light**, connect it to the generator network, then use a **Light Switch** to toggle powered ceiling lights within 16 blocks. An on light counts as an active load, so the generator burns fuel while it is lit.

## Placeable phone

In **Options → Controls → Perafone Connect**, rebind **Place / move Perafone** if desired (default **P**). Carry the CineBloco Perafone and aim at the top of a block, then press the key to place the phone. Press the key again while aiming at a block top to move it, or right-click the placed phone to pick it up. Only its owner can move or collect it. Start charging by right-clicking a powered charger; the phone keeps charging if you place or move it elsewhere.

## Home network and computers

Place an **Internet Provider Node** (it can be placed underground) and a **Home Router**. Connect the provider node to the router with **Ethernet Cable**, and power both from the generator network. Powered PCs within 32 blocks automatically connect to the router over Wi-Fi, so they do not need an Ethernet cable. Connect each PC and its adjacent **Computer Monitor** to the generator's power network. Right-click an **Office PC** or **Gaming PC** to open its Windows-inspired desktop simulation. The Office and Gaming PC are separate craftable blocks.

The included browser displays whether the in-game provider route is connected; it does not access real websites. **App Studio** accepts simple HTML text, saves each player's creations in `config/perafone_connect/pc_apps.json`, and shows a basic text preview. JavaScript is stored as code but is not run. This is a Minecraft computer simulation, not Windows or a general-purpose internet browser.

## Build

Use Java 17. The build needs the CineBloco 1.20.1 JAR as a compile-only library. By default, Gradle looks for `C:/Users/User/Downloads/cinebloco-1.20.1-1.0.2-beta.jar`. Override that path with `-PcineblocoJar="C:/path/to/cinebloco.jar"` if needed.

Run `gradlew.bat renameJar` to build the Perafone Connect JAR. Then merge it with the CineBloco binary using the included `scripts/Build-CombinedJar.ps1` script. For example:

```powershell
.\gradlew.bat -PcineblocoJar="C:\path\to\cinebloco-1.20.1-1.0.2-beta.jar" renameJar
.\scripts\Build-CombinedJar.ps1 -CineBlocoJar "C:\path\to\cinebloco-1.20.1-1.0.2-beta.jar" -PerafoneJar ".\build\libs\perafone-calls-1.11.0.jar" -OutputJar ".\CineBloco-PerafoneConnect-1.20.1-1.11.0.jar"
```

The combined file declares CineBloco and Perafone Connect as two Forge mods in one JAR. The source ZIP contains this add-on's source and build scripts; it does not include Mojang, Forge, or CineBloco source.

## Clips app

Open **Clips** from the PeraOS app grid. Tap **+** and enter `creator | caption | https://video-link`, then press Enter. Use swipe or the mouse wheel to change posts. Likes, follows, comments, and posts are saved locally in `config/perafone_connect/clips.json`. The **Watch** button opens the video link in the default browser.

## World Weather app

Open **World Weather** from the PeraOS app grid to see the current weather in the Minecraft dimension you are in and a seven-day in-game outlook. Vanilla Minecraft chooses later weather as the world advances, so days beyond its current weather timer are marked unknown. If the world's weather cycle is turned off, the app shows the current weather for all seven days. This app reports Minecraft weather, not real-world forecasts.

The phone's nine apps use a coordinated set of custom 3D-style icons.
