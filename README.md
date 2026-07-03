# Gender Swap Challenge Start

A Fabric mod for Minecraft **1.21.11** (Fabric Loader 0.19.3+, Fabric API). Works in singleplayer and multiplayer.

When a player joins a world for the first time they get a clickable chat menu:

```
Choose your starting gender:
[Boy] [Girl] [Random]
```

**The twist:** whatever you pick, you are transformed into the *opposite* route (`boy_route` / `girl_route`), with a "Transformation Complete!" title, nausea + regeneration, a magical sound, and sparkle particles. The route is saved permanently and the menu only appears once per player (unless an admin resets it).

## Challenges

Each route has 4 "real-life phase" challenge phases (New Routine, Confidence Day, School/Social Phase, and a final phase) with rewards. Progress is saved permanently.

Task tracking:
- **Kills / pillager kills / villager interactions** are tracked automatically.
- **Inventory tasks** (flowers, books+paper, bow, shield, tools) and **outfit / tamed cat** checks are verified when you run `/genderswap progress`.
- **Build tasks** (bedroom, classroom, etc.) have a clickable **[Mark Done]** button in the progress list.

## Transformation Serum

A custom item (`gender_swap_challenge:transformation_serum`, in the Tools creative tab). Using it switches you to the opposite route, resets your current route's challenge progress, and plays the full transformation effect.

## Commands

Player:
- `/genderswap progress` — show current phase and task progress
- `/genderswap choose <boy|girl|random>` — used by the clickable menu
- `/genderswap done <task>` — mark a build task done (via [Mark Done])

Admin (permission level 2):
- `/genderswap reset <player>` — full reset, menu shows again
- `/genderswap set <player> boy_route|girl_route`
- `/genderswap get <player>`
- `/genderswap menu <player>`

## Building / IntelliJ IDEA

Requires Java 21. Open the project folder in IntelliJ IDEA (it imports the Gradle project automatically), or build from the command line:

```
./gradlew build
```

The mod jar is written to `build/libs/gender-swap-challenge-start-1.0.0.jar`.
To run a dev client/server: `./gradlew runClient` / `./gradlew runServer`.

## Folder structure

```
build.gradle                     Gradle build script (Fabric Loom)
gradle.properties                Minecraft/Fabric/mod versions
settings.gradle                  Plugin repositories + project name
src/main/resources/
  fabric.mod.json                Mod metadata + entrypoint
  assets/gender_swap_challenge/
    lang/en_us.json              Item name translation
    items/transformation_serum.json          Item asset definition (1.21.4+ format)
    models/item/transformation_serum.json    Item model
    textures/item/transformation_serum.png   Item texture
src/main/java/com/example/genderswap/
  GenderSwapMod.java             Main mod initializer (events, wiring)
  data/Route.java                boy_route / girl_route enum
  data/PlayerData.java           Per-player saved data
  data/PlayerDataManager.java    JSON persistence in the world save folder
  challenge/ChallengeTask.java   One task (id, description, tracking type)
  challenge/ChallengePhase.java  A phase: tasks + reward
  challenge/Challenges.java      All phases for both routes
  challenge/ChallengeManager.java Menu, choosing, tracking, rewards
  challenge/TransformationHelper.java Title/effects/sound/particles
  item/ModItems.java             Item registration
  item/TransformationSerumItem.java Serum behavior
  command/GenderSwapCommands.java /genderswap commands
```

Player data is stored at `<world>/data/gender_swap_challenge.json`.
