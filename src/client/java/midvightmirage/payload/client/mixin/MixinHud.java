package midvightmirage.payload.client.mixin;

import midvightmirage.payload.client.util.camera.render.FadeEffect;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class MixinHud {
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void cameraCommand$cameraFade(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        FadeEffect.extract(graphics);
    }
}
