package GlassWalls;

import java.awt.Color;
import necesse.engine.registries.ObjectRegistry;
import necesse.gfx.drawOptions.texture.SharedTextureDrawOptions;
import necesse.gfx.gameTexture.GameTextureSection;
import necesse.inventory.item.toolItem.ToolType;
import necesse.level.gameObject.WallDoorObject;
import necesse.level.gameObject.WallObject;
import necesse.level.gameObject.WallWindowObject;
import necesse.level.maps.Level;
import necesse.level.maps.light.GameLight;

public class GlassWallObject extends WallObject {

    public GlassWallObject(String textureName, String outlineTextureName, Color mapColor, float toolTier, ToolType toolType) {
        super(textureName, outlineTextureName, mapColor, toolTier, toolType);
        this.isLightTransparent = true;
    }

    @Override
    public boolean allowsAmbientLightPassThrough(Level level, int tileX, int tileY) {
        return true;
    }

    @Override
    public boolean drawsFullTile() {
        return false;
    }

    @Override
    protected void addWallDrawOptions(SharedTextureDrawOptions options, GameTextureSection texture, float alpha, int drawX, int drawY, GameLight[] lights, boolean[] adj, boolean[] sameWall, boolean[] isWall, boolean forceDrawTop, boolean forceRemoveBot) {
        boolean top = adj[1];
        boolean left = adj[3];
        boolean right = adj[4];
        boolean bot = adj[6];
        GameLight[] correctedLights = lights;
        if (top && bot && !left && !right) {
            correctedLights = lights.clone();
            GameLight west = lights[3];
            GameLight east = lights[5];
            correctedLights[7] = west.average(east);
        }
        super.addWallDrawOptions(options, texture, alpha, drawX, drawY, correctedLights, adj, sameWall, isWall, forceDrawTop, forceRemoveBot);
    }

    public static int[] registerGlassWallObjects(String stringIDPrefix, String textureName, String outlineTextureName, float toolTier, Color mapColor, ToolType toolType, float wallBrokerValue, float doorBrokerValue, boolean itemObtainable, boolean itemCountInStats) {
        GlassWallObject wallObject = new GlassWallObject(textureName, outlineTextureName, mapColor, toolTier, toolType);
        int wall = ObjectRegistry.registerObject(stringIDPrefix + "wall", wallObject, wallBrokerValue, itemObtainable, itemCountInStats, new String[0]);
        int[] doors = WallDoorObject.registerDoorPair(stringIDPrefix + "door", wallObject, doorBrokerValue, itemObtainable, itemCountInStats);
        int window = ObjectRegistry.registerObject(stringIDPrefix + "window", new WallWindowObject(wallObject), wallBrokerValue, false, false, new String[0]);
        return new int[]{wall, doors[0], doors[1], window};
    }

    public static int[] registerGlassWallObjects(String stringIDPrefix, String textureName, float toolTier, Color mapColor, float wallBrokerValue, float doorBrokerValue) {
        return GlassWallObject.registerGlassWallObjects(stringIDPrefix, textureName, "walloutlines", toolTier, mapColor, ToolType.PICKAXE, wallBrokerValue, doorBrokerValue, true, true);
    }
}