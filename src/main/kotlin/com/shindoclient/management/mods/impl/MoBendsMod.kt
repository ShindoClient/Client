package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventPreRenderTick
import com.shindoclient.events.impl.EventRenderPlayer
import com.shindoclient.events.impl.EventTick
import com.shindoclient.injection.interfaces.IMixinMinecraft
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.ColorSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.mobends.AnimatedEntity
import com.shindoclient.mobends.client.model.entity.ModelBendsPlayer
import com.shindoclient.mobends.data.Data_Player
import net.minecraft.client.entity.AbstractClientPlayer
import net.minecraft.entity.player.EntityPlayer
import org.lwjgl.util.vector.Vector3f
import java.awt.Color
import java.util.*


class MoBendsMod: Mod(Lucide.GraphPath, TranslateText.MO_BENDS, TranslateText.MO_BENDS_DESCRIPTION, ModCategory.PLAYER, "", false) {


	private var loaded = false
	private var renderingGuiScreen: Boolean = false

	@JvmField var currentlyRenderedEntities: MutableList<UUID?> = ArrayList()

	private val customColorSetting = BooleanSetting(TranslateText.CUSTOM_COLOR, this, false)
	private val colorSetting = ColorSetting(TranslateText.COLOR, this, Color.RED, false)

	init {
		instance = this
	}

	@EventTarget
	fun onPreRenderTick(event: EventPreRenderTick?) {
		if (mc.theWorld == null) {
			return
		}

		for (i in Data_Player.dataList.indices) {
			Data_Player.dataList[i].update((mc as IMixinMinecraft).`client$getTimer`().renderPartialTicks)
		}
	}

	@EventTarget
	fun onTick(event: EventTick?) {
		if (mc.theWorld == null) {
			return
		}

		for (i in Data_Player.dataList.indices.reversed()) {
			val data = Data_Player.dataList[i]
			val entity = mc.theWorld.getEntityByID(data.entityID)

			if (entity != null) {
				if (!data.entityType.equals(entity.name, ignoreCase = true)) {
					Data_Player.dataList.removeAt(i)
					Data_Player.add(Data_Player(entity.entityId))
				} else {
					data.motion_prev.set(data.motion)

					data.motion.x = entity.posX.toFloat() - data.position.x
					data.motion.y = entity.posY.toFloat() - data.position.y
					data.motion.z = entity.posZ.toFloat() - data.position.z

					data.position = Vector3f(entity.posX.toFloat(), entity.posY.toFloat(), entity.posZ.toFloat())
				}
			} else {
				Data_Player.dataList.removeAt(i)
			}
		}
	}

	@EventTarget
	fun onRenderPlayer(event: EventRenderPlayer) {
		if (event.entity !is EntityPlayer) {
			return
		}

		if (AnimatedEntity.getByEntity(event.entity) == null) {
			return
		}

		if (AnimatedEntity.getByEntity(event.entity).animate) {
			val player = event.entity as AbstractClientPlayer?

			if (!currentlyRenderedEntities.contains(event.entity.uniqueID)) {
				currentlyRenderedEntities.add(event.entity.uniqueID)
				event.isCancelled = true

				val renderer = AnimatedEntity.getPlayerRenderer(player)
				val model = renderer.getMainModel() as ModelBendsPlayer

				model.bipedHead.isHidden = false
				model.bipedHeadwear.isHidden = false

				val entityYaw = event.entity.prevRotationYaw + (event.entity.rotationYaw - event.entity.prevRotationYaw) * event.partialTicks
				AnimatedEntity.getPlayerRenderer(player).doRender(player, event.x, event.y, event.z, entityYaw, event.partialTicks)
				currentlyRenderedEntities.remove(event.entity.uniqueID)
			}
		}
	}

	override fun onEnable() {
		super.onEnable()

		if (Skin3DMod.getInstance().isToggled()) {
			Skin3DMod.getInstance().setToggled(false)
		}

		if (WaveyCapesMod.getInstance().isToggled()) {
			WaveyCapesMod.getInstance().setToggled(false)
		}

		if (FemaleGenderMod.getInstance().isToggled()) {
			FemaleGenderMod.getInstance().setToggled(false)
		}

		if (!loaded) {
			AnimatedEntity.register()
			loaded = true
		}
	}

	fun getColorSetting(): ColorSetting {
		return colorSetting
	}

	fun getCustomColorSetting(): BooleanSetting {
		return customColorSetting
	}

	fun isRenderingGuiScreen(): Boolean {
		return renderingGuiScreen
	}

	fun setRenderingGuiScreen(renderingGuiScreen: Boolean) {
		this.renderingGuiScreen = renderingGuiScreen
	}

	companion object {
		private lateinit var instance: MoBendsMod

		@JvmStatic
		fun getInstance(): MoBendsMod {
			return instance
		}
	}
}
