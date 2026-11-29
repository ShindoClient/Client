package com.shindoclient.gui.modmenu.category.impl.setting.impl;

import com.shindoclient.Shindo;
import com.shindoclient.ShindoMeta;
import com.shindoclient.gui.modmenu.category.impl.SettingCategory;
import com.shindoclient.gui.modmenu.category.impl.setting.SettingScene;
import com.shindoclient.management.color.ColorManager;
import com.shindoclient.management.color.palette.ColorPalette;
import com.shindoclient.management.color.palette.ColorType;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.nanovg.NanoVGManager;
import com.shindoclient.management.nanovg.font.Fonts;
import com.shindoclient.management.nanovg.font.Icons;

public class AboutScene extends SettingScene {


	public AboutScene(SettingCategory parent) {
		super(parent, TranslateText.ABOUT, TranslateText.ABOUT_DESCRIPTION, Icons.INFO_20, true);
	}

	@Override
	public void initGui() {
	}
	
	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		
		Shindo instance = Shindo.getInstance();
		NanoVGManager nvg = instance.getNanoVGManager();
		ColorManager colorManager = instance.getColorManager();
		ColorPalette palette = colorManager.getPalette();
        float yOff = 0;
        nvg.drawCenteredTextWithShadow(Icons.GLIDE, getX() + getWidth()/2, getY() + 30, palette.getFontColor(ColorType.DARK).getRGB(), 5, 30, Fonts.ICON_OUTLINE);
        yOff += nvg.getTextHeight(Icons.GLIDE, 30, Fonts.ICON_OUTLINE);
        nvg.drawCenteredTextWithShadow(ShindoMeta.CLIENT_NAME + "Client", getX() + getWidth()/2, getY() + 30 + yOff, palette.getFontColor(ColorType.DARK).getRGB(), 5, 14, Fonts.MEDIUM);
        yOff += nvg.getTextHeight(ShindoMeta.CLIENT_NAME  + "Client", 14, Fonts.MEDIUM);
        nvg.drawCenteredTextWithShadow(String.format("%s (%s)", ShindoMeta.VERSION_NUMBER, ShindoMeta.VERSION_IDENTIFIER), getX() + getWidth()/2, getY() + 30 + yOff, palette.getFontColor(ColorType.NORMAL).getRGB(), 5, 8, Fonts.REGULAR);

    }


	
	@Override
	public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		Shindo instance = Shindo.getInstance();
	}
}
