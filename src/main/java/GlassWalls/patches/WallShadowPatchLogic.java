package GlassWalls.patches;

import java.awt.Point;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import necesse.engine.gameLoop.tickManager.Performance;
import necesse.engine.gameLoop.tickManager.PerformanceTimerManager;
import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.gfx.camera.GameCamera;
import necesse.gfx.drawables.CustomGLDrawOptionsList;
import necesse.gfx.drawables.Drawable;
import necesse.gfx.drawables.LevelDrawUtils;
import necesse.gfx.drawables.WallShadowVariables;
import necesse.level.maps.Level;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

public class WallShadowPatchLogic {

    private static final boolean ENABLE_BASE_TILE_SHADOW = false;

    private static Field levelField;
    private static Field setupLogicField;
    private static Method addExecuteListMethod;

    static {
        try {
            levelField = LevelDrawUtils.class.getDeclaredField("level");
            levelField.setAccessible(true);
            setupLogicField = LevelDrawUtils.class.getDeclaredField("setupLogic");
            setupLogicField.setAccessible(true);
            addExecuteListMethod = LevelDrawUtils.class.getDeclaredMethod("addExecuteList", List.class, TickManager.class, Consumer.class);
            addExecuteListMethod.setAccessible(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void run(LevelDrawUtils utils, TickManager tickManager, GameCamera camera, LevelDrawUtils.DrawArea tileArea, List<Drawable> wallShadowDrawables) {
        try {
            Level level = (Level) levelField.get(utils);
            List<LevelDrawUtils.TrackedThreadPoolExecutor.TrackedFuture> setupLogicList = (List<LevelDrawUtils.TrackedThreadPoolExecutor.TrackedFuture>) setupLogicField.get(utils);

            Consumer<TickManager> logic = tm -> {
                if (level.isCave) {
                    return;
                }
                Performance.record((PerformanceTimerManager) tm, "wallShadowSetup", () -> {
                    LinkedList<WallShadowVariables> wallShadows = level.getWallShadows().filter(s -> s.lightLevel > 0.0f && s.range > 0.0f).collect(Collectors.toCollection(LinkedList::new));
                    if (wallShadows.isEmpty()) {
                        return;
                    }
                    int startTileX = tileArea.startTileX;
                    int endTileX = tileArea.endTileX;
                    int startTileY = tileArea.startTileY;
                    int endTileY = tileArea.endTileY;
                    for (WallShadowVariables wallShadow : wallShadows) {
                        wallShadow.calculate();
                        int dirXOffsetCeil = (int) Math.ceil(Math.abs(wallShadow.dirXOffset / 32.0f));
                        if (wallShadow.dirXOffset > 0.0f) {
                            startTileX = level.limitTileXToBounds(startTileX - dirXOffsetCeil);
                        }
                        if (wallShadow.dirXOffset < 0.0f) {
                            endTileX = level.limitTileXToBounds(endTileX + dirXOffsetCeil);
                        }
                        int dirYOffsetCeil = (int) Math.ceil(Math.abs(wallShadow.dirYOffset / 32.0f));
                        if (wallShadow.dirYOffset > 0.0f) {
                            startTileY = level.limitTileYToBounds(startTileY - dirYOffsetCeil);
                        }
                        if (wallShadow.dirYOffset < 0.0f) {
                            endTileY = level.limitTileYToBounds(endTileY + dirYOffsetCeil);
                        }
                    }
                    final int finalStartTileX = startTileX;
                    final int finalEndTileX = endTileX;
                    final int finalStartTileY = startTileY;
                    final int finalEndTileY = endTileY;
                    HashSet<Point> roofs = new HashSet<>();
                    for (int y = finalStartTileY; y <= finalEndTileY; ++y) {
                        for (int x = finalStartTileX; x <= finalEndTileX; ++x) {
                            if (level.isOutside(x, y)) continue;
                            roofs.add(new Point(x, y));
                        }
                    }
                    CustomGLDrawOptionsList fillDrawOptions = new CustomGLDrawOptionsList();
                    fillDrawOptions.setupRunnable = () -> GL14.glBlendEquation(32776);
                    for (WallShadowVariables wallShadow : wallShadows) {
                        for (Point tile : roofs) {
                            Point eastTile;
                            Point southTile;
                            Point westTile;
                            Point northTile;
                            int drawX = camera.getTileDrawX(tile.x);
                            int drawY = camera.getTileDrawY(tile.y);
                            int width = 32;
                            int height = 32;
                            fillDrawOptions.add(() -> {
                                if (!ENABLE_BASE_TILE_SHADOW) {
                                    return;
                                }
                                GL11.glColor4f(0.0f, 0.0f, 0.0f, wallShadow.startAlpha);
                                GL11.glVertex2f(drawX, drawY);
                                GL11.glVertex2f(drawX + width, drawY);
                                GL11.glVertex2f(drawX + width, drawY + height);
                                GL11.glVertex2f(drawX, drawY + height);
                            });
                            if (wallShadow.east && !roofs.contains(eastTile = new Point(tile.x + 1, tile.y))) {
                                fillDrawOptions.add(() -> {
                                    GL11.glColor4f(0.0f, 0.0f, 0.0f, wallShadow.startAlpha);
                                    GL11.glVertex2f(drawX + width, drawY);
                                    GL11.glVertex2f(drawX + width, drawY + height);
                                    GL11.glColor4f(0.0f, 0.0f, 0.0f, wallShadow.endAlpha);
                                    GL11.glVertex2f((drawX + width) + wallShadow.dirXOffset, (drawY + height) + wallShadow.dirYOffset);
                                    GL11.glVertex2f((drawX + width) + wallShadow.dirXOffset, drawY + wallShadow.dirYOffset);
                                });
                            }
                            if (wallShadow.south && !roofs.contains(southTile = new Point(tile.x, tile.y + 1))) {
                                fillDrawOptions.add(() -> {
                                    GL11.glColor4f(0.0f, 0.0f, 0.0f, wallShadow.startAlpha);
                                    GL11.glVertex2f(drawX, drawY + height);
                                    GL11.glVertex2f(drawX + width, drawY + height);
                                    GL11.glColor4f(0.0f, 0.0f, 0.0f, wallShadow.endAlpha);
                                    GL11.glVertex2f((drawX + width) + wallShadow.dirXOffset, (drawY + height) + wallShadow.dirYOffset);
                                    GL11.glVertex2f(drawX + wallShadow.dirXOffset, (drawY + height) + wallShadow.dirYOffset);
                                });
                            }
                            if (wallShadow.west && !roofs.contains(westTile = new Point(tile.x - 1, tile.y))) {
                                fillDrawOptions.add(() -> {
                                    GL11.glColor4f(0.0f, 0.0f, 0.0f, wallShadow.startAlpha);
                                    GL11.glVertex2f(drawX, drawY);
                                    GL11.glVertex2f(drawX, drawY + height);
                                    GL11.glColor4f(0.0f, 0.0f, 0.0f, wallShadow.endAlpha);
                                    GL11.glVertex2f(drawX + wallShadow.dirXOffset, (drawY + height) + wallShadow.dirYOffset);
                                    GL11.glVertex2f(drawX + wallShadow.dirXOffset, drawY + wallShadow.dirYOffset);
                                });
                            }
                            if (!wallShadow.north || roofs.contains(northTile = new Point(tile.x, tile.y - 1))) continue;
                            fillDrawOptions.add(() -> {
                                GL11.glColor4f(0.0f, 0.0f, 0.0f, wallShadow.startAlpha);
                                GL11.glVertex2f(drawX, drawY);
                                GL11.glVertex2f(drawX + width, drawY);
                                GL11.glColor4f(0.0f, 0.0f, 0.0f, wallShadow.endAlpha);
                                GL11.glVertex2f((drawX + width) + wallShadow.dirXOffset, drawY + wallShadow.dirYOffset);
                                GL11.glVertex2f(drawX + wallShadow.dirXOffset, drawY + wallShadow.dirYOffset);
                            });
                        }
                    }
                    CustomGLDrawOptionsList removeDrawOptions = new CustomGLDrawOptionsList();
                    removeDrawOptions.setupRunnable = () -> {
                        GL14.glBlendEquation(32774);
                        GL11.glBlendFunc(770, 0);
                        GL11.glColor4f(0.0f, 0.0f, 0.0f, 0.0f);
                    };
                    for (WallShadowVariables wallShadow : wallShadows) {
                        for (Point tile : roofs) {
                            int tileDrawX = camera.getTileDrawX(tile.x);
                            int tileDrawY = camera.getTileDrawY(tile.y);
                            boolean northSouthBlocksErase = !roofs.contains(new Point(tile.x, tile.y + 1)) && !roofs.contains(new Point(tile.x, tile.y - 1));
                            boolean eastWestBlocksErase = (wallShadow.west || wallShadow.east) && (!roofs.contains(new Point(tile.x - 1, tile.y)) || !roofs.contains(new Point(tile.x + 1, tile.y)));
                            if (northSouthBlocksErase || eastWestBlocksErase) continue;
                            removeDrawOptions.add(() -> {
                                GL11.glVertex2f(tileDrawX, tileDrawY);
                                GL11.glVertex2f(tileDrawX + 32, tileDrawY);
                                GL11.glVertex2f(tileDrawX + 32, tileDrawY + 32);
                                GL11.glVertex2f(tileDrawX, tileDrawY + 32);
                            });
                        }
                    }
                    wallShadowDrawables.add(tm2 -> {
                        fillDrawOptions.draw(7);
                        removeDrawOptions.draw(7);
                    });
                });
            };

            addExecuteListMethod.invoke(utils, setupLogicList, tickManager, logic);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}