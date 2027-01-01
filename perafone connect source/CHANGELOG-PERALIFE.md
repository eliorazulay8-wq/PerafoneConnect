# Perafone Connect 1.12.0-neo.1 — PeraLife (source alpha)
Minecraft 1.21.1 · NeoForge 21.1.209 · Java 21

Built on the saved 1.11.0-neo.29-hosted-ai source; no existing apps or assets removed. This is a new **source alpha**, not a compiled or game-tested release. Client and server must run the same version (network protocol changed from 11 to 12). Back up worlds before testing.

## Added in source
Open the phone and select **PeraLife**, the new app at the end of the existing launcher grid:
- **PeraSocial**: public, world-local text feed; last 80 posts stored, latest 15 fetched. No images/real social-network connection or moderation features in this alpha.
- **PeraDrive**: one private 180-character note per player stored in world data and available on another device with the same player UUID. Not general file backup.
- **PeraMarket**: actual item escrow for plain iron, gold, diamond, redstone and copper; prices in inventory emeralds. Enter e.g. `iron 8 3` to sell eight ingots for three emeralds. Buy/cancel with the displayed listing number; only the owner may cancel; claim proceeds in stacks up to 64. Free inventory slot required for receiving. Survival/adventure listing and purchasing only. No automatic delivery or remote shops yet. Inventory and world data are saved separately by Minecraft; crash-atomic transactions have not been verified.
- **Companies**: choose a company display name and see a world directory. Not yet corporate ownership, employees or production chains.
- **PeraFind**: explicitly record your current coordinates; retrieve that private last-known waypoint. No live tracking of dropped/stolen phones.
- **Networks**: nearby powered router/cell tower signal diagnostic within 12 blocks and a short UUID-based SIM identifier. This is not a cellular service and does not gate existing phone calls. Existing PC wired network stays intact.
- **PeraHome**: operators can toggle an aimed nearby Perafone ceiling light using the same power network. Not a remote camera/door/lock integration.
- **Device care**: simulated temperature and opt-in environmental wear (water wears charging port, sustained heat wears battery). Disabled by default to protect existing devices.
- **Cell Tower** and **Wireless Charging Pad**: registered blocks, original models using existing textures, crafting recipes, loot tables and creative entries. Connect to fuel-powered generator using power cables. Stand on the wireless pad while holding a phone, or right-click it. Both are local Minecraft simulations. Powered network infrastructure now requests generator power continuously; monitor fuel use.

Other existing apps (GPS, banking, voice calls, mail, clips, camera-related specs, AI studio, developer laptop, PeraOS updates, etc.) were retained at source level, not revalidated in game here.

## Still needed for the full requested ecosystem
Foldables/smartwatches and new tablet hardware; independent GPU upgrades; rechargeable power banks; SIM call routing and subscriptions; Bluetooth or file transfer; actual multitasking and split-screen; wallpaper/theme/widget editor; general cloud backups; biometric simulation and parental controls; in-game photo/video capture and playback; general music player; shopping deliveries and corporate manufacturing; smart doorbells/TVs/locks/camera integration and automation; voice AI assistant and villager integration. Any existing legacy implementation of related capabilities is unchanged, not claimed upgraded in this alpha.

## Build
1. Extract the whole ZIP.
2. Open the `port` folder and run `BUILD.bat` on Windows; it selects Java 21 and uses Gradle. An internet connection is required for the first build.
3. Or use `./gradlew build` with JDK 21 installed.
4. The resulting JAR should appear in `port/build/libs` if compilation succeeds. Install it with the compatible CineBloco dependency on both client and server; see original README for optional integrations.
5. Never install the ZIP as a mod, and do not publish as a stable update until both singleplayer and dedicated server tests pass.

## Tests
- Isolated Java ecosystem rules: PASS (text validation, feed cap, private profiles, escrow prices, owner checks, purchase replay rejection, per-player listing cap, signal range, temperature).
- JSON/model/texture link and PNG checks: PASS (159 JSON resources).
- Full Gradle compile: blocked, wrapper could not reach the Gradle distribution host in this environment.
- Minecraft live test, world save/restore, multiplayer integration, GUI usability and game inventory transactions: NOT TESTED. Back up saves and avoid publishing as a finished mod.

## Manual verification after build
- Create one singleplayer test world and one dedicated server world; verify two clients connect with protocol 12.
- Get a working charged phone and confirm PeraLife appears on home screen and opens; confirm existing apps still open.
- On separate accounts, publish and refresh a social post, verify private notes cannot be read by another account, and restart to confirm world persistence.
- Sell 8 plain iron using a survival account; verify inventory decreases. Buy with another account, verify price is deducted, goods delivered only once, proceeds claimable by seller. Repeat insufficient funds / full inventory / unauthorized cancellation / stale listing cases.
- Power tower and wireless pad; verify diagnostics and charging near pad and stopping when moved away.
- Operator tests light control; normal users must be denied. Toggle wear on a spare phone only; observe temperature and repairable damage.
