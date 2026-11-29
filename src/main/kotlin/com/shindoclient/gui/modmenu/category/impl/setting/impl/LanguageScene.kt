package com.shindoclient.gui.modmenu.category.impl.setting.impl;

import com.shindoclient.Shindo;
import com.shindoclient.gui.modmenu.category.impl.SettingCategory;
import com.shindoclient.gui.modmenu.category.impl.setting.SettingScene;
import com.shindoclient.management.color.AccentColor;
import com.shindoclient.management.color.palette.ColorPalette;
import com.shindoclient.management.color.palette.ColorType;
import com.shindoclient.management.language.Language;
import com.shindoclient.management.language.LanguageManager;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.nanovg.NanoVGManager;
import com.shindoclient.management.nanovg.font.Fonts;
import com.shindoclient.management.nanovg.font.Icons;
import com.shindoclient.management.nanovg.font.LegacyIcon;
import com.shindoclient.utils.ColorUtils;
import com.shindoclient.utils.mouse.MouseUtils;
import com.shindoclient.utils.mouse.Scroll;

public class LanguageScene extends SettingScene {

	public LanguageScene(SettingCategory parent) {
		super(parent, TranslateText.LANGUAGE, TranslateText.LANGUAGE_DESCRIPTION, Icons.GLOBE_20, true);
	}

	private Scroll languageScroll = new Scroll();

	@Override
	public void initGui() {
		languageScroll.resetAll();
	}


	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		
		Shindo instance = Shindo.getInstance();
		NanoVGManager nvg = instance.getNanoVGManager();
		ColorPalette palette = instance.getColorManager().getPalette();
		AccentColor currentColor = instance.getColorManager().getCurrentColor();
		LanguageManager languageManager = instance.getLanguageManager();
		
		float offsetY = 0;

		nvg.scissor(this.getX(), this.getY() - 15, this.getWidth(), this.getHeight() + 45);
		nvg.translate(0, languageScroll.getValue());
		
		for(Language lang : Language.values()) {
			
			nvg.drawRoundedRect(this.getX(), this.getY() + offsetY, this.getWidth(), 40, 8, palette.getBackgroundColor(ColorType.DARK));
			nvg.drawRoundedImage(lang.getFlag(), this.getX() + 6, this.getY() + offsetY + 6, 3 * 14, 2 * 14, 4);
			nvg.drawText(lang.getName(), this.getX() + 56, this.getY() + offsetY + 15F, palette.getFontColor(ColorType.DARK), 13, Fonts.MEDIUM);
			
			lang.getAnimation().setAnimation(lang.equals(languageManager.getCurrentLanguage()) ? 1.0F : 0.0F, 16);
			
			nvg.drawText(LegacyIcon.CHECK, this.getX() + this.getWidth() - 28, this.getY() + 12 + offsetY, ColorUtils.applyAlpha(palette.getFontColor(ColorType.DARK).getRGB(), (int) (lang.getAnimation().getValue() * 255)), 16, Fonts.LEGACYICON);
			
			offsetY+=50;
		}

		languageScroll.onScroll();
		languageScroll.onAnimation();
		languageScroll.setMaxScroll((Language.values().length - 5.25F) * 50);
	}
	
	@Override
	public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		
		Shindo instance = Shindo.getInstance();
		LanguageManager languageManager = instance.getLanguageManager();

		float offsetY = 0 + languageScroll.getValue();
		if (!MouseUtils.isInside(mouseX, mouseY, this.getX(), this.getY() - 15,  this.getWidth(), this.getHeight() + 45)) {return;}
		for(Language lang : Language.values()) {
			
			if(MouseUtils.isInside(mouseX, mouseY, this.getX(), this.getY() + offsetY, this.getWidth(), 40) && mouseButton == 0) {
				languageManager.setCurrentLanguage(lang);
			}
			
			offsetY+=50;
		}
	}

	public void keyTyped(char typedChar, int keyCode) {
		languageScroll.onKey(keyCode);
	}
}
