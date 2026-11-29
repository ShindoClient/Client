package com.shindoclient.gui.gamemenus.views;

import com.shindoclient.Shindo;
import com.shindoclient.gui.gamemenus.GlideScreen;
import com.shindoclient.gui.gamemenus.MenuManager;
import com.shindoclient.management.nanovg.NanoVGManager;
import com.shindoclient.management.nanovg.font.Fonts;
import com.shindoclient.management.nanovg.font.Icons;
import com.shindoclient.utils.MathUtils;
import com.shindoclient.utils.Sound;
import com.shindoclient.animation.normal.Animation;
import com.shindoclient.animation.normal.Direction;
import com.shindoclient.animation.normal.easing.BackOutAnimation;
import com.shindoclient.animation.normal.other.DecelerateAnimation;
import net.minecraft.client.gui.ScaledResolution;

import java.awt.*;

public class SplashFade extends GlideScreen {


    private Animation iconAnimation, fadeBackgroundAnimation;
    boolean soundPlayed = false;

    public SplashFade(MenuManager manager) {
        super(manager, null);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        ScaledResolution sr = new ScaledResolution(mc);
        Shindo instance = Shindo.getInstance();
        NanoVGManager nvg = instance.getNanoVGManager();

        if (fadeBackgroundAnimation == null || !fadeBackgroundAnimation.isDone(Direction.FORWARDS)) {
            nvg.setupAndDraw(() -> drawNanoVG(nvg, sr));
            if (!soundPlayed) {
                Sound.play("shindo/audio/start.wav", true);
                soundPlayed = true;
            }
        } else {
            instance.started = true;
            setMenu(instance);
        }
    }

    private void drawNanoVG(NanoVGManager nvg, ScaledResolution sr) {

        if (iconAnimation == null) {
            iconAnimation = new BackOutAnimation(750, 1.0, 0.7f, Direction.FORWARDS);
            iconAnimation.reset();
        }

        if (iconAnimation != null) {

            if (iconAnimation.isDone(Direction.FORWARDS) && fadeBackgroundAnimation == null) {
                fadeBackgroundAnimation = new DecelerateAnimation(400, 1, Direction.FORWARDS);
            }

            double progress = iconAnimation.getValue();
            float iconSize = MathUtils.interpolateFloat(130f, 18f, progress);
            float iconX = MathUtils.interpolateFloat(sr.getScaledWidth() / 2f, 19F, progress);
            float iconY = MathUtils.interpolateFloat(sr.getScaledHeight() / 2f, 17f, progress);

            nvg.drawRect(0, 0, sr.getScaledWidth(), sr.getScaledHeight(), new Color(0, 0, 0, fadeBackgroundAnimation != null ? (int) (255 - (fadeBackgroundAnimation.getValue() * 255)) : 255));
            nvg.drawCenteredTextWithShadow(Icons.GLIDE, iconX, iconY, new Color(255, 255, 255, 255).getRGB(), 5, iconSize, Fonts.ICON_OUTLINE); // size 130
        }
    }

}
