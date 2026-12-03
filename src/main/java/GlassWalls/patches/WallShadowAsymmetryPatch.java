package GlassWalls.patches;

import java.util.List;
import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.gfx.camera.GameCamera;
import necesse.gfx.drawables.Drawable;
import necesse.gfx.drawables.LevelDrawUtils;
import net.bytebuddy.asm.Advice;

@ModMethodPatch(target = LevelDrawUtils.class, name = "addWallShadowDrawables", arguments = {TickManager.class, GameCamera.class, LevelDrawUtils.DrawArea.class, List.class})
public class WallShadowAsymmetryPatch {

    @Advice.OnMethodEnter(skipOn = Advice.OnNonDefaultValue.class)
    public static boolean skipOriginal(@Advice.This LevelDrawUtils utils, @Advice.Argument(0) TickManager tickManager, @Advice.Argument(1) GameCamera camera, @Advice.Argument(2) LevelDrawUtils.DrawArea tileArea, @Advice.Argument(3) List<Drawable> wallShadowDrawables) {
        WallShadowPatchLogic.run(utils, tickManager, camera, tileArea, wallShadowDrawables);
        return true;
    }
}