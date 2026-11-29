package com.shindoclient.management.mods.impl;

import java.awt.Color;

import com.shindoclient.Shindo;
import com.shindoclient.management.color.AccentColor;
import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventRender3D;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.BooleanSetting;
import com.shindoclient.management.mods.settings.impl.ColorSetting;
import com.shindoclient.management.nanovg.font.Icons;
import com.shindoclient.utils.ColorUtils;
import com.shindoclient.utils.Render3DUtils;
import com.shindoclient.utils.TargetUtils;
import net.minecraft.client.renderer.GlStateManager;

public class TargetIndicatorMod extends Mod {

	private BooleanSetting customColorSetting = new BooleanSetting(TranslateText.CUSTOM_COLOR, this, false);
	private ColorSetting colorSetting = new ColorSetting(TranslateText.COLOR, this, Color.RED, false);
    
	public TargetIndicatorMod() {
		super(Icons.HIGHLIGHT_24, TranslateText.TARGET_INDICATOR, TranslateText.TARGET_INDICATOR_DESCRIPTION, ModCategory.RENDER, "", false);
	}

	@EventTarget
	public void onRender3D(EventRender3D event) {
		
		AccentColor currentColor = Shindo.getInstance().getColorManager().getCurrentColor();
		
		if(TargetUtils.getTarget() != null && !TargetUtils.getTarget().equals(mc.thePlayer)) {
			Render3DUtils.drawTargetIndicator(TargetUtils.getTarget(), 0.67, customColorSetting.isToggled() ? ColorUtils.applyAlpha(colorSetting.getColor(), 255) : currentColor.getInterpolateColor());
			GlStateManager.enableBlend();
		}
	}
}
