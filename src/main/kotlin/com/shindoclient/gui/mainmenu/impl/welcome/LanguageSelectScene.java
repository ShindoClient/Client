package com.shindoclient.gui.mainmenu.impl.welcome;

import eu.shoroa.contrib.render.Blur;
import com.shindoclient.Shindo;
import com.shindoclient.gui.mainmenu.GuiGlideMainMenu;
import com.shindoclient.gui.mainmenu.MainMenuScene;
import com.shindoclient.management.color.AccentColor;
import com.shindoclient.management.language.Language;
import com.shindoclient.management.language.LanguageManager;
import com.shindoclient.management.nanovg.NanoVGManager;
import com.shindoclient.management.nanovg.font.Fonts;
import com.shindoclient.animation.normal.Animation;
import com.shindoclient.animation.normal.Direction;
import com.shindoclient.animation.normal.other.DecelerateAnimation;
import com.shindoclient.utils.buffer.ScreenAlpha;
import com.shindoclient.utils.mouse.MouseUtils;
import com.shindoclient.utils.mouse.Scroll;
import com.shindoclient.utils.render.BlurUtils;
import net.minecraft.client.gui.ScaledResolution;

import java.awt.*;

public class LanguageSelectScene extends MainMenuScene {

	private int x, y, width, height;

	private Animation fadeAnimation;
	private ScreenAlpha screenAlpha = new ScreenAlpha();
	private Scroll scroll = new Scroll();
	LanguageManager languageManager = Shindo.getInstance().getLanguageManager();
	private Language currentLanguage = languageManager.getCurrentLanguage();

	public LanguageSelectScene(GuiGlideMainMenu parent) {
		super(parent);
	}
	
	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		
		ScaledResolution sr = new ScaledResolution(mc);
		
		width = 280;
		height = 146;
		x = sr.getScaledWidth() / 2 - (width / 2);
		y = sr.getScaledHeight() / 2 - (height / 2);
		
		if(fadeAnimation == null) {
			fadeAnimation = new DecelerateAnimation(800, 1);
			fadeAnimation.setDirection(Direction.FORWARDS);
			fadeAnimation.reset();
		}
		
		BlurUtils.drawBlurScreen(14);
		
		screenAlpha.wrap(() -> drawNanoVG(), fadeAnimation.getValueFloat());
		
		if(fadeAnimation.isDone(Direction.BACKWARDS)) {
			this.setCurrentScene(this.getSceneByClass(ThemeSelectScene.class));
		}
	}
	
	private void drawNanoVG() {
		
		Shindo instance = Shindo.getInstance();
		NanoVGManager nvg = instance.getNanoVGManager();
		AccentColor currentColor = instance.getColorManager().getCurrentColor();
		
		int offsetX = 0;
		int index = 1;

		Blur.drawBlurMod(x, y, width, height, 8);
		nvg.drawRoundedRect(x, y, width, height, 8, this.getBackgroundColor());
		nvg.drawCenteredText("Choose a Language", x + (width / 2), y + 14, Color.WHITE, 16, Fonts.MEDIUM);
		nvg.drawRect(x, y + 27, width, 1, Color.WHITE);
		
		scroll.onScroll();
		scroll.onAnimation();
		
		nvg.save();
		nvg.scissor(x, y + 27, width, height - 27);
		nvg.translate(scroll.getValue(), 0);

		for(Language lang : Language.values()) {
			nvg.drawRoundedImage(lang.getFlag(), x + offsetX + 14, y + 42, 90, 56, 4);
			nvg.drawCenteredText(lang.getName(), x + offsetX + 14 + (90 / 2), y + 111, Color.WHITE, 7F, Fonts.REGULAR);
			if(lang == currentLanguage) {
				nvg.drawGradientOutlineRoundedRect(x + offsetX + 14, y + 42, 90, 56, 6, 2, currentColor.getColor1(), currentColor.getColor2());
			}
			offsetX+=102;
			index++;
		}
		
		scroll.setMaxScroll((index - 3.58F) * 102);
		
		nvg.restore();
		
		nvg.drawRoundedRect(x + width - 86, y + height - 26, 80, 20, 6, this.getBackgroundColor());
		nvg.drawCenteredText("Next", x + width - 86 + (80 / 2), y + height - 15, Color.WHITE, 10, Fonts.REGULAR);
	}

	@Override
	public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		
		float offsetX = scroll.getValue();
		
		for(Language lang : Language.values()) {
			
			if(MouseUtils.isInside(mouseX, mouseY, x + offsetX + 14, y + 42, 90, 56) && mouseButton == 0) {
				currentLanguage = lang;
			}
			
			offsetX+=102;
		}
		
		if(MouseUtils.isInside(mouseX, mouseY, x + width - 86, y + height - 26, 80, 20) && mouseButton == 0) {
			Shindo.getInstance().getLanguageManager().setCurrentLanguage(currentLanguage);
			fadeAnimation.setDirection(Direction.BACKWARDS);
		}
	}
}
