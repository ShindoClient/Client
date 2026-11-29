package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.ColorSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.injection.interfaces.IMixinMinecraft
import net.minecraft.client.entity.AbstractClientPlayer
import com.shindoclient.events.impl.EventTick
import net.minecraft.entity.player.EntityPlayer
import com.shindoclient.events.impl.EventPreRenderTick
import com.shindoclient.mobends.data.Data_Player
import com.shindoclient.events.impl.EventRenderPlayer
import com.shindoclient.mobends.AnimatedEntity
import com.shindoclient.mobends.client.model.entity.ModelBendsPlayer
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import org.lwjgl.util.vector.Vector3f
import java.awt.Color
import java.util.ArrayList
import java.util.UUID

class MoBendsMod : Mod(Icons.GESTURE_24, TranslateText.MO_BENDS, TranslateText.MO_BENDS_DESCRIPTION, ModCategory.PLAYER, "", false) {
    var currentlyRenderedEntities: MutableList<UUID?> = ArrayList<UUID?>()

    private val loaded = false
    var isRenderingGuiScreen: Boolean = false

    @JvmField val customColorSetting: BooleanSetting = BooleanSetting(TranslateText.CUSTOM_COLOR, this, false)
    @JvmField val colorSetting: ColorSetting = ColorSetting(TranslateText.COLOR, this, Color.RED, false)

    init {
        instance = this
    }

    @EventTarget fun onPreRenderTick(event: EventPreRenderTick?) {
        if (mc.theWorld == null) {
            return
        }

        for (i in Data_Player.dataList.indices) {
            Data_Player.dataList.get(i).update((mc as IMixinMinecraft).getTimer().renderPartialTicks)
        }
    }

    @EventTarget fun onTick(event: EventTick?) {
        if (mc.theWorld == null) {
            return
        }

        for (i in Data_Player.dataList.indices) {
            val data = Data_Player.dataList.get(i)
            val entity = mc.theWorld.getEntityByID(data.entityID)

            if (entity != null) {
                if (!data.entityType.equals(entity.getName(), ignoreCase = true)) {
                    Data_Player.dataList.remove(data)
                    Data_Player.add(Data_Player(entity.getEntityId()))
                } else {
                    data.motion_prev.set(data.motion)

                    data.motion.x = entity.posX.toFloat() - data.position.x
                    data.motion.y = entity.posY.toFloat() - data.position.y
                    data.motion.z = entity.posZ.toFloat() - data.position.z

                    data.position = Vector3f(entity.posX.toFloat(), entity.posY.toFloat(), entity.posZ.toFloat())
                }
            } else {
                Data_Player.dataList.remove(data)
            }
        }
    }

    @EventTarget fun onRenderPlayer(event: EventRenderPlayer) {
        if (event.getEntity() !is EntityPlayer) {
            return
        }

        if (AnimatedEntity.getByEntity(event.getEntity()) == null) {
            return
        }

        if (AnimatedEntity.getByEntity(event.getEntity()).animate) {
            val player = event.getEntity() as AbstractClientPlayer?

            if (!currentlyRenderedEntities.contains(event.getEntity().getUniqueID())) {
                currentlyRenderedEntities.add(event.getEntity().getUniqueID())
                event.setCancelled(true)

                val renderer = AnimatedEntity.getPlayerRenderer(player)
                val model = renderer.getMainModel() as ModelBendsPlayer

                model.bipedHead.isHidden = false
                model.bipedHeadwear.isHidden = false

                val entityYaw = event.getEntity().prevRotationYaw + (event.getEntity().rotationYaw - event.getEntity().prevRotationYaw) * event.getPartialTicks()
                AnimatedEntity.getPlayerRenderer(player).doRender(player, event.getX(), event.getY(), event.getZ(), entityYaw, event.getPartialTicks())
                currentlyRenderedEntities.remove(event.getEntity().getUniqueID())
            }
        }
    }

    override fun onEnable() {
        super.onEnable()

        if (Skin3DMod.Companion.getInstance().isToggled()) {
            Skin3DMod.Companion.getInstance().setToggled(false)
        }

        if (WaveyCapesMod.Companion.getInstance().isToggled()) {
            WaveyCapesMod.Companion.getInstance().setToggled(false)
        }

        if (FemaleGenderMod.Companion.getInstance().isToggled()) {
            FemaleGenderMod.Companion.getInstance().setToggled(false)
        }

        if (!loaded) {
            AnimatedEntity.register()
        }
    }

    companion object {
        @JvmField val instance: MoBendsMod?
    }
}
