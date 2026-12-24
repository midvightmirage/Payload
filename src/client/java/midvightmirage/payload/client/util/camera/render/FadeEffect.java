package midvightmirage.payload.client.util.camera.render;

import midvightmirage.payload.network.FadePayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

public class FadeEffect {
    private static long startTime;
    @Nullable private static FadePayload fade;

    public static void start(FadePayload payload) {
        fade = payload;
        startTime = System.nanoTime();
    }

    public static void reset() {
        fade = null;
    }

    public static void extract(GuiGraphicsExtractor graphics) {
        if (fade == null) return;

        float time = (System.nanoTime() - startTime) / 1_000_000_000f;
        float fadeOutStart = fade.fadeIn() + fade.hold();
        int alpha;

        if (time < fade.fadeIn()) {
            alpha = Mth.lerpInt(time / fade.fadeIn(), 0, 255);
        } else if (time < fadeOutStart) {
            alpha = 255;
        } else if (time < fadeOutStart + fade.fadeOut()) {
            alpha = Mth.lerpInt((time - fadeOutStart) / fade.fadeOut(), 255, 0);
        } else {
            fade = null;
            return;
        }

        graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), ARGB.color(alpha, fade.rgb()));
    }
}
