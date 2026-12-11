package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.impl.EventTick
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.lucide.Lucide
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.item.ItemBlock
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToLong

class GodbridgeAssistMod: HUDMod(Lucide.RotateCw, TranslateText.GODBRIDGE_ASSIST, TranslateText.GODBRIDGE_ASSIST_DESCRIPTION, "", false) {
	private var shiftedTicks = 0

	@EventTarget
	fun EventTick.onTick() {
		if (mc.inGameHasFocus) {
			if (mc.gameSettings.keyBindSneak.isKeyDown) {
				shiftedTicks++
			} else {
				shiftedTicks = 0
			}
		}
	}

	@EventTarget
	fun EventNVG.onRender2D() {
		val nvg: NanoVGManager = Shindo.getInstance().getNanoVGManager()
		val sr = ScaledResolution(mc)

		if (mc.inGameHasFocus) {
			if (!mc.thePlayer.isCollidedVertically) {
				return
			}

			if (!mc.gameSettings.keyBindSneak.isKeyDown) {
				return
			}

			if (mc.thePlayer.inventory.getStackInSlot(mc.thePlayer.inventory.currentItem) == null) {
				return
			}

			if (mc.thePlayer.inventory.getStackInSlot(mc.thePlayer.inventory.currentItem).item !is ItemBlock) {
				return
			}

			if (shiftedTicks < 5) {
				return
			}

			if (abs(abs(mc.thePlayer.rotationYaw % 90.0f) - 45.0f) >= 5.0f) {
				return
			}

			if (mc.thePlayer.rotationPitch <= 70.0f || mc.thePlayer.rotationPitch >= 80.0f) {
				return
			}

			if ((abs(mc.thePlayer.posX - floor(mc.thePlayer.posX)) * 10.0).roundToLong() != 3L && (abs(mc.thePlayer.posX - floor(mc.thePlayer.posX)) * 10.0).roundToLong() != 7L && (abs(mc.thePlayer.posZ - floor(mc.thePlayer.posZ)) * 10.0).roundToLong() != 3L && (abs(mc.thePlayer.posZ - floor(mc.thePlayer.posZ)) * 10.0).roundToLong() != 7L) {
				return
			}

			val alpha = ((abs(abs(mc.thePlayer.rotationYaw.toDouble() % 90.0) - 45.0) / 5) * 255).toInt()
			val round = ((abs(abs(mc.thePlayer.rotationYaw.toDouble() % 90.0) - 45.0) / 5) * 360).toInt()

			nvg.drawArc((sr.scaledWidth / 2).toFloat(), (sr.scaledHeight / 2).toFloat(), 12f, -90f, round.toFloat(), 1.6f, getFontColor(alpha))
		}
	}
}
