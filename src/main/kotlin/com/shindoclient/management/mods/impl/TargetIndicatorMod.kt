package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventRender3D
import com.shindoclient.management.color.AccentColor
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.ColorSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.ColorUtils
import com.shindoclient.utils.Render3DUtils
import com.shindoclient.utils.TargetUtils
import net.minecraft.client.renderer.GlStateManager
import java.awt.Color

class TargetIndicatorMod: Mod(Lucide.HIGHLIGHT_24, TranslateText.TARGET_INDICATOR, TranslateText.TARGET_INDICATOR_DESCRIPTION, ModCategory.RENDER, "", false) {
	private val customColorSetting = BooleanSetting(TranslateText.CUSTOM_COLOR, this, false)
	private val colorSetting = ColorSetting(TranslateText.COLOR, this, Color.RED, false)

	@EventTarget
	fun onRender3D(event: EventRender3D?) {
		val currentColor: AccentColor = Shindo.getInstance().getColorManager().getCurrentColor()

		if (TargetUtils.getTarget() != null && TargetUtils.getTarget() != mc.thePlayer) {
			Render3DUtils.drawTargetIndicator(TargetUtils.getTarget(), 0.67, if (customColorSetting.isToggled()) ColorUtils.applyAlpha(colorSetting.getColor(), 255) else currentColor.getInterpolateColor())
			GlStateManager.enableBlend()
		}
	}
}
