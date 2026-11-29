package com.shindoclient.management.mods;

import com.shindoclient.Shindo;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.nanovg.NanoVGManager;
import com.shindoclient.management.nanovg.font.Fonts;

public class SimpleHUDMod extends HUDMod {

	public SimpleHUDMod(String icon, TranslateText nameTranslate, TranslateText descriptionText, String alias, boolean restricted) {
		super(icon, nameTranslate, descriptionText, alias, restricted);
	}

	public void draw() {
		
		Shindo instance = Shindo.getInstance();
		NanoVGManager nvg = instance.getNanoVGManager();
		boolean hasIcon = getIcon() != null;
		float addX = hasIcon ? this.getTextWidth(getIcon(), 9.5F, Fonts.LEGACYICON) + 4 : 0;
		
		if(getText() != null) {
			float bgWidth = (this.getTextWidth(this.getText(), 9, getHudFont(1)) + 10) + addX;

			this.drawBackground(bgWidth, 18);
			this.drawText(this.getText(), 5.5F + addX, 5.5F, 9, getHudFont(1));

			if(hasIcon) {
				this.drawText(getIcon(), 5.5F, 4F, 10.4F, Fonts.LEGACYICON);
			}

			this.setWidth((int) bgWidth);
			this.setHeight(18);
		}
	}
	
	public String getText() {
		return null;
	}
	
	public String getIcon() {
		return null;
	}
}
