package GlassWalls;

import necesse.engine.registries.ObjectLayerRegistry;
import necesse.level.maps.regionSystem.layers.objectLayer.ArrayObjectLayer;

public class GlassFloorLayers {

    public static final int ROOF_SORT_Y = 1000000;

    public static int FLOOR_LAYER;
    public static int ROOF_LAYER;

    public static void register() {
        FLOOR_LAYER = ObjectLayerRegistry.registerLayer("glassfloorlayer", ArrayObjectLayer.class);
        ROOF_LAYER = ObjectLayerRegistry.registerLayer("glassrooflayer", ArrayObjectLayer.class);
    }
}