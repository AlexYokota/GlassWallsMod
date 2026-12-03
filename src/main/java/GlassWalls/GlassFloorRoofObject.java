package GlassWalls;

import java.awt.Color;
import java.awt.Rectangle;
import java.util.List;
import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.engine.registries.ObjectRegistry;
import necesse.entity.mobs.PlayerMob;
import necesse.gfx.camera.GameCamera;
import necesse.gfx.drawOptions.texture.TextureDrawOptionsEnd;
import necesse.gfx.drawables.LevelSortedDrawable;
import necesse.gfx.drawables.OrderableDrawables;
import necesse.gfx.gameTexture.GameTexture;
import necesse.inventory.item.toolItem.ToolType;
import necesse.level.gameObject.furniture.FurnitureObject;
import necesse.level.maps.Level;
import necesse.level.maps.light.GameLight;

public class GlassFloorRoofObject extends FurnitureObject {

    protected String textureName;
    public GameTexture texture;

    protected GlassFloorRoofObject(String textureName, ToolType toolType, Color mapColor) {
        super(new Rectangle(0, 0));
        this.textureName = textureName;
        this.toolType = toolType;
        this.mapColor = mapColor;
        this.objectHealth = 50;
        this.isLightTransparent = true;
		this.canPlaceOnLiquid = true;
		this.canPlaceOnShore= true;
        this.validObjectLayers.remove(0);
        this.validObjectLayers.add(GlassFloorLayers.ROOF_LAYER);
    }

    @Override
    public boolean allowsAmbientLightPassThrough(Level level, int tileX, int tileY) {
        return true;
    }

    @Override
    public void loadTextures() {
        super.loadTextures();
        this.texture = GameTexture.fromFile("objects/" + this.textureName);
    }

    @Override
    public void addLayerDrawables(List<LevelSortedDrawable> list, OrderableDrawables tileList, Level level, int layerID, int tileX, int tileY, TickManager tickManager, GameCamera camera, PlayerMob perspective) {
        GameLight light = level.getLightLevel(tileX, tileY);
        int drawX = camera.getTileDrawX(tileX);
        int drawY = camera.getTileDrawY(tileY);
        final TextureDrawOptionsEnd options = this.texture.initDraw().sprite(0, 0, 32).addObjectDamageOverlay(this, level, tileX, tileY).light(light).pos(drawX, drawY);
        list.add(new LevelSortedDrawable(this, tileX, tileY) {
            @Override
            public int getSortY() {
                return GlassFloorLayers.ROOF_SORT_Y;
            }

            @Override
            public void draw(TickManager tickManager) {
                options.draw();
            }
        });
    }

    @Override
    public void drawPreview(Level level, int tileX, int tileY, int rotation, float alpha, PlayerMob player, GameCamera camera) {
        int drawX = camera.getTileDrawX(tileX);
        int drawY = camera.getTileDrawY(tileY);
        this.texture.initDraw().sprite(0, 0, 32).alpha(alpha).draw(drawX, drawY);
    }

    public static int registerGlassFloorRoof(String stringID, String textureName, ToolType toolType, Color mapColor, float brokerValue) {
        GlassFloorRoofObject obj = new GlassFloorRoofObject(textureName, toolType, mapColor);
        return ObjectRegistry.registerObject(stringID, obj, brokerValue, true);
    }

    public static int[] registerGlassFloorRoofFamily(String stringIDPrefix, String textureName, ToolType toolType, Color mapColor, float brokerValue) {
        int normal = GlassFloorRoofObject.registerGlassFloorRoof(stringIDPrefix, textureName, toolType, mapColor, brokerValue);
        int interior = GlassFloorRoofInteriorObject.registerGlassFloorRoofInterior(stringIDPrefix + "interior", textureName, toolType, mapColor, brokerValue);
        int corner = GlassFloorRoofCornerObject.registerGlassFloorRoofCorner(stringIDPrefix + "corner", textureName, toolType, mapColor, brokerValue);
        int innerCorner = GlassFloorRoofInnerCornerObject.registerGlassFloorRoofInnerCorner(stringIDPrefix + "innercorner", textureName, toolType, mapColor, brokerValue);
        int side = GlassFloorRoofSideObject.registerGlassFloorRoofSide(stringIDPrefix + "side", textureName, toolType, mapColor, brokerValue);
        int doubleSide = GlassFloorRoofDoubleSideObject.registerGlassFloorRoofDoubleSide(stringIDPrefix + "doubleside", textureName, toolType, mapColor, brokerValue);
        int doubleCorner = GlassFloorRoofDoubleCornerObject.registerGlassFloorRoofDoubleCorner(stringIDPrefix + "doublecorner", textureName, toolType, mapColor, brokerValue);
        int doubleInnerCorner = GlassFloorRoofDoubleInnerCornerObject.registerGlassFloorRoofDoubleInnerCorner(stringIDPrefix + "doubleinnercorner", textureName, toolType, mapColor, brokerValue);
        int quadInnerCorner = GlassFloorRoofQuadInnerCornerObject.registerGlassFloorRoofQuadInnerCorner(stringIDPrefix + "quadinnercorner", textureName, toolType, mapColor, brokerValue);
        return new int[]{normal, interior, corner, innerCorner, side, doubleSide, doubleCorner, doubleInnerCorner, quadInnerCorner};
    }
}