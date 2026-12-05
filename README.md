<h1>
  <img src="preview.png" width="72" align="middle" alt="Glass Walls icon">
  Glass Walls
</h1>

A Necesse mod that adds see-through glass walls, doors, floors and ceilings, built on two new object layers so you can place things on glass floors and under glass skylights.<br>
**[Steam Workshop](https://steamcommunity.com/sharedfiles/filedetails/?id=3795225074)** · Java · Gradle

## Overview

It started with a request for glass walls to build a greenhouse and grew from there. Vanilla Necesse has no transparent building pieces, and its tile system assumes that whatever sits under a floor tile is irrelevant: nothing is drawn beneath a floor, so a transparent floor would show a black void. Glass Walls adds walls, doors, floors and a ceiling that are all semi-transparent, lets light pass through them like windows, and puts floors and ceilings on layers of their own so furniture, crops and settlers stay visible and usable above and below them.

![A greenhouse built from glass walls and glass floors with crops inside](preview1.png)

*A greenhouse: glass walls and floors around fields of crops, with a door at the bottom.*

![A cross-shaped glass garden with two doors](preview2.png)

*Glass walls and doors shaped into a cross-shaped garden.*

![Glass floor pieces combined into different shapes](preview3.png)

*The modular floor pieces combined into different shapes, including separate squares and a cross.*

![Glass ceiling pieces over furniture and a settler inside a house](preview4.png)

*Glass ceiling pieces used as skylights: the furniture and the settler below stay visible.*

## Features

- **Glass walls and doors.** Semi-transparent walls and doors that show the ground or floor behind them. A glass window variant exists for accents on glass walls
- **Glass floors.** Transparent floor pieces that show the terrain below and sit on their own layer, so objects can be placed on top of them
- **Glass ceilings and skylights.** Every floor piece also exists as a ceiling piece on a separate layer above everything else, so you can add skylights and a sense of depth to a build
- **Modular pieces instead of auto-tiling.** Nine pieces per family (single tile, interior, corner, inner corner, side, double side, double corner, double inner corner, quad inner corner) so you decide where borders go, including closed-off areas next to each other and irregular shapes
- **Light passes through.** Walls and ceilings let light through the way vanilla windows do, so a greenhouse is actually bright inside
- **Ceilings over water.** Ceiling pieces can be placed on water and shorelines, which allows indoor pools and fishing shacks with a glass roof. Floor pieces cannot
- **Simple crafting.** Everything is crafted at a workstation from vanilla glass: two for a wall or door, one for every floor and ceiling piece
- **Breakable.** Floor and ceiling pieces have their own health, show the usual damage overlay and are removed with a pickaxe

## How it works

The mod registers two object layers, builds three families of objects on top of them and replaces one vanilla draw pass. The codebase is mostly the nine floor variants and their nine ceiling clones, which differ only in the sprite they pick.

### Two new object layers

Vanilla keeps one object per tile on its main object layer, which is why a transparent floor object would collide with furniture. `GlassFloorLayers` registers two additional `ArrayObjectLayer`s through the `ObjectLayerRegistry`, and every floor and ceiling object swaps its valid layers: the vanilla layer is removed and the matching glass layer is added.

```java
public static void register() {
    FLOOR_LAYER = ObjectLayerRegistry.registerLayer("glassfloorlayer", ArrayObjectLayer.class);
    ROOF_LAYER = ObjectLayerRegistry.registerLayer("glassrooflayer", ArrayObjectLayer.class);
}
```

An early version of the floor used the carpet layer, which conflicted with placeable objects. A dedicated layer fixed that: a glass floor now shares a tile with furniture, crops or a rug, and the terrain below stays visible.

### Floors and ceilings

Floors draw into the tile draw list, so they render in the floor pass, underneath everything else on the tile. Ceilings draw into the level's sorted drawable list with a fixed, very large sort value (`ROOF_SORT_Y`), which puts them on top of every object and mob. They also let ambient light pass through, and are allowed on liquid and shore tiles. Both families share one sprite sheet of 32 pixel tiles, with one row per piece type and one column per rotation, and the ceiling classes are clones of the floor classes that only change the layer, the draw list and the placement flags.

### Glass walls

`GlassWallObject` extends the vanilla `WallObject`. It marks itself as light transparent, lets ambient light pass and reports that it does not draw a full tile, which makes the game render the floor or ground behind it. Doors come from the vanilla `WallDoorObject` door pair and the window from `WallWindowObject`, so they behave like their vanilla counterparts. The window is not craftable on its own.

Straight vertical walls had uneven lighting, so the wall draw override replaces the light value for the tile below with the average of the west and east neighbors before delegating to the vanilla drawing code.

### Wall shadows

Vanilla draws a shadow pass over every tile that is not outside: a full-tile base shadow, gradient strips along the edges that face the sun, and a final erase pass that removes the base shadow from tiles inside larger areas. Opaque walls cover that area, so the pass never shows its seams, but behind transparent walls they are visible. In the vanilla erase pass the two axes are not treated alike: the north-south check always applies and looks at the region type of the north neighbor, while the east-west check depends on the sun direction and needs both neighbors, which makes vertical and horizontal walls come out differently. The mod patches `LevelDrawUtils.addWallShadowDrawables` with an `@Advice.OnMethodEnter(skipOn = Advice.OnNonDefaultValue.class)` that returns `true` after calling its own implementation, which makes the original method body get skipped.

```java
@ModMethodPatch(target = LevelDrawUtils.class, name = "addWallShadowDrawables", arguments = {TickManager.class, GameCamera.class, LevelDrawUtils.DrawArea.class, List.class})
public class WallShadowAsymmetryPatch {

    @Advice.OnMethodEnter(skipOn = Advice.OnNonDefaultValue.class)
    public static boolean skipOriginal(@Advice.This LevelDrawUtils utils, @Advice.Argument(0) TickManager tickManager, @Advice.Argument(1) GameCamera camera, @Advice.Argument(2) LevelDrawUtils.DrawArea tileArea, @Advice.Argument(3) List<Drawable> wallShadowDrawables) {
        WallShadowPatchLogic.run(utils, tickManager, camera, tileArea, wallShadowDrawables);
        return true;
    }
}
```

`WallShadowPatchLogic` is a copy of the vanilla method that reads the private `level` and `setupLogic` fields and calls the private `addExecuteList` method through reflection. Compared with the vanilla code it differs in two places. The full-tile base shadow is skipped behind a constant, `ENABLE_BASE_TILE_SHADOW`, which is set to `false`. And the erase pass no longer has the extra exclusion for a tile whose south neighbor is outside and whose north neighbor is a wall or door region. The cave check, the area expansion and the edge shadow strips are unchanged.

Because the original method is skipped, another mod that patches the same method would conflict with this one.

### Crafting

All 20 craftable pieces are registered as workstation recipes in `postInit`, using the vanilla glass item.

## Installation

Subscribe on the [Steam Workshop page](https://steamcommunity.com/sharedfiles/filedetails/?id=3795225074) and Steam downloads the mod for you. Enable it in Necesse's mod list if it is not already enabled, then load your world. Craft the pieces at a workstation from glass.

**Multiplayer.** The mod adds objects and object layers, so it has to be installed on the server as well as on the players' clients.

**Configuration.** There is nothing to configure.

**Known limitations.**
- Walls that are more than one tile thick overlap where vanilla tiles them, so the overlap areas look darker because the transparency adds up
- Three tiles on the wall sprite sheet are still missing and show up as pink tiles in certain wall constellations that i have been unable to find with normal gameplay so i don't know how to draw them as i don't know which parts they connect or if they are unused. 

## Building from source

The build compiles against the game's own `Necesse.jar` and `lib` folder, so you need Necesse installed and a JDK. I build with JDK 12, while the code itself is compiled at Java 8 level. The Gradle wrapper is included, so no separate Gradle install is needed.

1. Set `gameDirectory` at the top of `build.gradle` to your Necesse install folder. The build stops with an error if it cannot find `Necesse.jar` there.
2. Point `JAVA_HOME` at your JDK and run the `buildModJar` task from the repository root. In PowerShell:

   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-12.0.2"
   .\gradlew.bat buildModJar
   ```

   The mod jar is written to `build/jar/Glass Walls.jar`.
3. To test the built mod without being subscribed to it on Steam, and to publish or update it, add a launch option to Necesse in Steam that points at the build output:

   ```
   -mod G:\path\to\GlassWalls\build\jar
   ```

   When the game is started with that option, the in-game mod browser lets you upload the mod as a new Workshop item or update the existing one.

## Tech stack

- Java, compiled at source and target level 1.8
- Gradle build (wrapper included) that generates the mod info file and packages the mod jar
- Necesse modding API: the object, object layer and recipe registries, custom `WallObject` and `FurnitureObject` subclasses, lighting and draw lists, and locale and texture resources
- ByteBuddy method advice to replace a vanilla draw method, with reflection into its private fields
- Mod ID `thealmightylootius.glasswalls`