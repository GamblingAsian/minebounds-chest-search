# MineBounds Chest Search (Minecraft 26.4.1, Fabric)

Type a name in an open chest: matching items light up and everything else in the chest dims.

## Get the jar

Download it from the [latest release](../../releases/latest) and put it in your `mods` folder with
Fabric Loader 0.20.1+ and Fabric API for 26.4.1. Minecraft 26.4.1 needs Java 25.

## Use

| Action | How |
| --- | --- |
| Search | Open a chest and click the box above it, or press `Tab` |
| Stop typing | `Enter`, or click an item |
| Clear the search | Right-click the box |
| Check for and download a new version | `/updatechestsearch` |

- Part of a name is enough, and the words can be in any order: `ash mys` finds Mystic Ash.
- Red text means that nothing in the chest matches.
- The search stays when you close the chest, so you can look for one item in chest after chest.
- With no room above the chest, the box is beside its title.

It works in chests, ender chests, barrels and shulker boxes. Your own inventory below the chest is left alone,
and the backpack and the server's menus have no search box.

## How it tells chests from menus

MineBounds sends its menus as chests too. A screen counts as a chest when it has Minecraft's own title, such as
"Large Chest", or when you right-clicked a chest block within the last 3 seconds (`ChestFinder.java`).

It only changes what you see. It moves no items and sends nothing to the Minecraft server.

## Auto update

Every green build on the main branch publishes a release named after `version` in `gradle.properties`. The
mod checks it at launch, downloads a newer jar and swaps it in when the game closes. The repository must be
public.

To send a change to players, raise `version`. To build on your own computer: `./gradlew build` with JDK 25.
