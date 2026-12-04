package com.shindoclient

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.*
import com.shindoclient.gui.modmenu.GuiModMenu
import com.shindoclient.utils.OptifineUtils
import com.shindoclient.utils.TargetUtils
import net.minecraft.client.Minecraft
import net.minecraft.network.play.server.S2EPacketCloseWindow
import net.minecraft.util.ResourceLocation
import org.apache.commons.lang3.StringUtils

class ShindoHandler {
	private val mc: Minecraft = Minecraft.getMinecraft()

	private val instance: Shindo

	private val prevOfflineName: String? = null
	private val offlineSkin: ResourceLocation? = null

	init {
		instance = Shindo.getInstance()
	}

	@EventTarget
	fun onTick(event: EventTick?) {
		OptifineUtils.disableFastRender()
	}

	@EventTarget
	fun onJoinServer(event: EventJoinServer) {
		for (p in instance.getProfileManager().getProfiles()) {
			if (!p.getServerIp().isEmpty() && StringUtils.containsIgnoreCase(event.ip, p.getServerIp())) {
				instance.getModManager().disableAll()
				instance.getProfileManager().load(p.getJsonFile())
				break
			}
		}

		instance.getRestrictedMod().joinServer(event.ip)
	}

	@EventTarget
	fun onLoadWorld(event: EventLoadWorld?) {
		instance.getRestrictedMod().joinWorld()
	}

	@EventTarget
	fun onUpdate(event: EventUpdate?) {
		TargetUtils.onUpdate()
	}

	@EventTarget
	fun onClickMouse(event: EventClickMouse?) {
		if (mc.gameSettings.keyBindTogglePerspective.isPressed) {
			mc.gameSettings.thirdPersonView = (mc.gameSettings.thirdPersonView + 1) % 3
			mc.renderGlobal.setDisplayListEntitiesDirty()
		}
	}

	@EventTarget
	fun onReceivePacket(event: EventReceivePacket) {
		if (event.packet is S2EPacketCloseWindow && mc.currentScreen is GuiModMenu) {
			event.isCancelled = true
		}
	}

	@EventTarget
	fun onCape(event: EventLocationCape) {
		val capeManager = instance.getCapeManager()

		if (event.playerInfo != null && event.playerInfo.gameProfile.id == mc.thePlayer.gameProfile.id) {
			val currentCape = capeManager.getCurrentCape()

			if (currentCape != capeManager.getCapeByName("None")) {
				event.isCancelled = true
				event.setCape(currentCape.getCape())
			}
		}
	}
}
