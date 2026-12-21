# Donut Giveaways (Fabric client mod, Minecraft 1.21.11)

A client-side giveaway tool for streamers. Viewers type `!join <username>` in chat, you press start,
a minigame plays out on your screen, and a winner banner appears. It only reads chat and draws on
your screen. It never moves other players and sends nothing to the server (except an optional chat
announcement that is **off by default**).

## What you get
- **HUD panel** (top left): live entrant count, big timer, `!join <username>`, prize, progress bar and the
  latest entrants with "now / 6s / 1m" times and "+N more".
- **Control panel** (`/gw`): game mode selector, entry time, game length, max entries (no limit by default),
  prize box, START/STOP, show last winner, winners count, HUD on/off, announce in chat on/off.
- **19 on-screen games**, each with its own background, a kill feed, and knocked-out players that fall, get flung or vanish. Original six: with pixel characters and name tags: Spin the Wheel, Boat Race, Battle Royale,
  Hide and Seek, Pass the Bomb, King of the Hill. Hundreds of entrants are fine.
- **Winner banner** with confetti. `/gw winner` shows the last winner again.

## Commands (client-side, never sent to the server)
| Command | What it does |
|---|---|
| `/gw` | open the control panel |
| `/gw start` / `/gw stop` | start or stop without the panel |
| `/gw hud` | toggle the overlay |
| `/gw winner` | show the last winner banner |

`/dgw` works the same as `/gw`.

## Build
Needs Java 21.

Easiest way (avoids needing a Gradle wrapper):
1. Generate a project for **Minecraft 1.21.11** with **Mojang mappings** at https://fabricmc.net/develop/template/
2. Copy this project's `src/main/java/dev` folder into the new project's `src/main/java`.
3. Replace the new project's `fabric.mod.json` with `src/main/resources/fabric.mod.json` from here
   (or make sure its entrypoint is `dev.donutgiveaway.client.GiveawayClient`, environment `client`).
4. Run `./gradlew build`. The jar is in `build/libs/` (use the one without `-sources`).

Or build this project directly: install Gradle 9.x, run `gradle wrapper`, then `./gradlew build`.
Versions used: Fabric Loader 0.18.1, Loom 1.14, Fabric API 0.141.3+1.21.11.

Install: put the jar and Fabric API in your `mods` folder.

## Notes
- The games are simulations. They pick the winner on your screen; they don't affect anyone in the world.
  You hand out the prize yourself.
- Chat parsing: any chat or system message containing `!join <name>` counts (3-17 letters/digits/underscores,
  `.` allowed for Bedrock names). Duplicates are ignored, and example text like `!join <username>` is ignored.
- The mod only reads chat and draws a UI, but check DonutSMP's rules on client mods to be safe.
- Settings are saved in `config/donut-giveaways.json`.

## Twitch chat (optional)

Open `/gw`, go to the **Chats** tab, type your channel name and switch **Twitch: ON** (or click the
Twitch pill on the Giveaway tab). Viewers then type `!join <their minecraft name>` in *your Twitch chat*
(a plain `!join` uses their Twitch name). It connects read-only as an anonymous Twitch user, so no login or
token is needed and the mod can never post in your channel. Minecraft chat and Twitch chat can be on at the
same time; use the pills to turn either one off.

## Easiest way to get the .jar (no installs): GitHub Actions

1. Make a free GitHub account and create a new repository.
2. Upload everything from this folder (including the hidden `.github` folder) to it.
3. Open the **Actions** tab, wait for the **build** run to turn green (about 3 minutes).
4. Open the run, download **donut-giveaways-mod** under Artifacts, unzip it and put the `.jar`
   (not the `-sources` one) into your `mods` folder next to Fabric API.

## Games

Spin the Wheel, Boat Race, Battle Royale, Hide and Seek, Pass the Bomb, King of the Hill, Backrooms,
Zombie Apocalypse, Red Light Green Light, Glass Bridge, Musical Chairs, Sumo, Spleef, Horse Race, Elytra Course, Cart Race, Last to Poop, Dodgeball, Rising Lava. Races end as soon as the first finisher crosses the line. Click the game name in the
panel to open the picker grid (or use the `<` `>` arrows).

## Move the HUD

On the Giveaway tab press **Move HUD**, drag the entry panel and the game arena where you want them,
then press Done. Reset puts them back.

## One entry per person

Twitch: each Twitch account can enter once per giveaway, whatever name it types.

## Sounds and transparency
Sound effects (join, countdown, game start, eliminations, finishes, winner) are normal Minecraft sounds played only on your
client. Turn them off, and change how see-through the HUD is, in `/gw` > HUD tab.
