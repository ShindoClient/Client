package com.shindoclient.gui.gamemenus.views;

import com.shindoclient.Shindo;
import com.shindoclient.ShindoMeta;
import com.shindoclient.gui.gamemenus.GlideScreen;
import com.shindoclient.gui.gamemenus.MenuManager;
import com.shindoclient.gui.gamemenus.ViewMenuButton;
import com.shindoclient.gui.gamemenus.elements.ElementButton;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.nanovg.NanoVGManager;
import com.shindoclient.management.nanovg.font.Fonts;
import com.shindoclient.management.nanovg.font.Icons;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.gui.ScaledResolution;

import java.awt.Color;

public class MainMenuClassic extends GlideScreen {

    private ElementButton buttonSingleplayer, buttonMultiplayer, buttonSettings;

    public MainMenuClassic(MenuManager manager) {
        super(manager, "");

        addMenuAction(new ViewMenuButton(Icons.POWER_24, Color.RED, () -> System.exit(0)));
        addMenuAction(new ViewMenuButton(Icons.IMAGE_EDIT_20, Color.YELLOW, () -> setCurrentView(getViewByClass(BackgroundSelector.class))));

        // Main screen buttons
        buttonSingleplayer = new ElementButton(TranslateText.SINGLEPLAYER, 0, 0, 180, 20, () -> mc.displayGuiScreen(new GuiSelectWorld(getMenuManager())));
        buttonMultiplayer = new ElementButton(TranslateText.MULTIPLAYER, 0, 0, 180, 20, () -> mc.displayGuiScreen(new GuiMultiplayer(getMenuManager())));
        buttonSettings = new ElementButton(TranslateText.SETTINGS, 0, 0, 180, 20, () -> mc.displayGuiScreen(new GuiOptions(getMenuManager(), mc.gameSettings)));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        Shindo instance = Shindo.getInstance();
        NanoVGManager nvg = instance.getNanoVGManager();
        nvg.setupAndDraw(() -> drawNanoVG(nvg, mouseX, mouseY));
    }

    private void drawNanoVG(NanoVGManager nvg, int mouseX, int mouseY) {
        ScaledResolution sr = new ScaledResolution(mc);

        float yPos = sr.getScaledHeight() / 2F - 22;
        final float iconY = sr.getScaledHeight() / 2f - (nvg.getTextHeight(Icons.GLIDE, 54, Fonts.GLICONIC) / 2) - 40;

        nvg.drawCenteredText(Icons.GLIDE, sr.getScaledWidth() / 2f, iconY, Color.WHITE, 54, Fonts.GLICONIC);

        buttonSingleplayer.setPosition(sr.getScaledWidth() / 2f - (180 / 2f), yPos);
        buttonMultiplayer.setPosition(sr.getScaledWidth() / 2f - (180 / 2f), yPos + 26);
        buttonSettings.setPosition(sr.getScaledWidth() / 2f - (180 / 2f), yPos + (26 * 2));

        buttonSingleplayer.render(nvg, mouseX, mouseY);
        buttonMultiplayer.render(nvg, mouseX, mouseY);
        buttonSettings.render(nvg, mouseX, mouseY);

        String copyright = "Copyright Mojang AB. Do not distribute!";
        nvg.drawText(copyright, sr.getScaledWidth() - (nvg.getTextWidth(copyright, 9, Fonts.REGULAR)) - 4, sr.getScaledHeight() - 12, Color.WHITE, 9, Fonts.REGULAR);
        nvg.drawText("GlideClient v" + ShindoMeta.VERSION_NUMBER, 4, sr.getScaledHeight() - 12, Color.WHITE, 9, Fonts.REGULAR);
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        buttonSingleplayer.mouseClicked(mouseX, mouseY, mouseButton);
        buttonMultiplayer.mouseClicked(mouseX, mouseY, mouseButton);
        buttonSettings.mouseClicked(mouseX, mouseY, mouseButton);
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int mouseButton) {
        buttonSingleplayer.mouseReleased(mouseX, mouseY, mouseButton);
        buttonMultiplayer.mouseReleased(mouseX, mouseY, mouseButton);
        buttonSettings.mouseReleased(mouseX, mouseY, mouseButton);
    }
}