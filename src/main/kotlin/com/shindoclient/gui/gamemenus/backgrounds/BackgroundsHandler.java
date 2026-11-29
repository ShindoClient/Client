package com.shindoclient.gui.gamemenus.backgrounds;

import com.shindoclient.Shindo;
import com.shindoclient.gui.gamemenus.backgrounds.impl.AbstractBackground;
import com.shindoclient.gui.gamemenus.backgrounds.impl.CustomBackgroundRenderer;
import com.shindoclient.gui.gamemenus.backgrounds.impl.DefaultBackgroundRenderer;
import com.shindoclient.gui.gamemenus.backgrounds.impl.PanoramaBackgroundRenderer;
import com.shindoclient.management.nanovg.NanoVGManager;
import com.shindoclient.management.profile.mainmenu.impl.Background;
import com.shindoclient.management.profile.mainmenu.impl.CustomBackground;
import com.shindoclient.management.profile.mainmenu.impl.DefaultBackground;
import com.shindoclient.management.profile.mainmenu.impl.PanoramaBackground;
import net.minecraft.client.gui.ScaledResolution;

public class BackgroundsHandler {

    private AbstractBackground currentBackground;
    private Background lastBackground;

    public BackgroundsHandler() {
        selectBackground(Shindo.getInstance());
    }

    private void selectBackground(Shindo instance) {

        Background background = instance.getProfileManager().getBackgroundManager().getCurrentBackground();

        if (background instanceof DefaultBackground) {
            currentBackground = new DefaultBackgroundRenderer();
        } else if (background instanceof CustomBackground) {
            currentBackground = new CustomBackgroundRenderer();
        } else if (background instanceof PanoramaBackground) {
            currentBackground = new PanoramaBackgroundRenderer();
        }

        currentBackground.init();

        this.lastBackground = background;
    }

    public void update(float width, float height) {
        currentBackground.update(width, height);
    }

    public void draw(ScaledResolution sr, Shindo instance, NanoVGManager nvg, float partialTicks) {
        Background currentBg = instance.getProfileManager().getBackgroundManager().getCurrentBackground();

        if (currentBg != lastBackground) {
            selectBackground(instance);
        }

        currentBackground.draw(sr, instance, nvg, partialTicks);
    }

}