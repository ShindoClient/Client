package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.lucide.Lucide
import java.util.*

class MemoryUsageMod: SimpleHUDMod(Lucide.MemoryStick, TranslateText.MEMORY_USAGE, TranslateText.MEMORY_USAGE_DESCRIPTION, "", false) {
	private val animation = SimpleAnimation()

	private val designSetting = ComboSetting(TranslateText.DESIGN, this, TranslateText.SIMPLE, ArrayList(listOf(Option(TranslateText.SIMPLE), Option(TranslateText.FANCY))))
	private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)

	@EventTarget
	fun onRender2D(event: EventNVG?) {
		val design = designSetting.getOption()
		val nvg: NanoVGManager = Shindo.getInstance().getNanoVGManager()

		if (design.getTranslate() == TranslateText.SIMPLE) {
			this.draw()
		} else {
			drawNanoVG(nvg)
		}
	}

	private fun drawNanoVG(nvg: NanoVGManager?) {
		animation.setAnimation(((this.getUsingMemory() / 100f) * 360), 16.0)

		this.drawBackground(54f, 60f)
		this.drawCenteredText("Memory", 27f, 9f, 9f, getHudFont(1))
		this.drawCenteredText(this.getUsingMemory().toString() + "%", 27f, 36f, 9f, getHudFont(1))

		this.drawArc(27f, 35.5f, 16.5f, -90f, 360f, 1.6f, this.getFontColor(120))
		this.drawArc(27f, 35.5f, 16.5f, -90f, animation.getValue() - 90, 1.6f, this.getFontColor())

		this.setWidth(54)
		this.setHeight(60)
	}

	override fun getText(): String {
		val mem = "Mem: " + this.getUsingMemory() + "%"

		return mem
	}

	override fun getIcon(): String? {
		return if (iconSetting.isToggled()) Lucide.Server else null
	}

	private fun getUsingMemory(): Long {
		val runtime = Runtime.getRuntime()

		return (runtime.totalMemory() - runtime.freeMemory()) * 100L / runtime.maxMemory()
	}
}
