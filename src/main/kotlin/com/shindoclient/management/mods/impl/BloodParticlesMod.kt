package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import net.minecraft.init.Blocks
import net.minecraft.entity.EntityLivingBase
import com.shindoclient.events.impl.EventUpdate
import net.minecraft.util.EnumParticleTypes
import net.minecraft.client.audio.PositionedSoundRecord
import com.shindoclient.events.impl.EventAttackEntity
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import net.minecraft.block.Block
import net.minecraft.util.ResourceLocation

class BloodParticlesMod : Mod(Icons.BRIEFCASE_MEDICAL_24, TranslateText.BLOOD_PARTICLES, TranslateText.BLOOD_PARTICLES_DESCRIPTION, ModCategory.RENDER, "redstonehypixel", false) {
    private var target: EntityLivingBase? = null

    private val amountSetting = NumberSetting(TranslateText.AMOUNT, this, 2.0, 1.0, 10.0, true)
    private val soundSetting = BooleanSetting(TranslateText.SOUND, this, true)

    @EventTarget fun onAttackEntity(event: EventAttackEntity) {
        if (event.getEntity() !is EntityLivingBase) {
            return
        }

        if (target != null) {
            for (i in 0..<amountSetting.getValueInt()) {
                mc.theWorld.spawnParticle(EnumParticleTypes.BLOCK_CRACK, target!!.posX, target!!.posY + target!!.height - 0.75, target!!.posZ, 0.0, 0.0, 0.0, Block.getStateId(Blocks.redstone_block.getDefaultState()))
            }
        }

        if (soundSetting.isToggled() && target != null) {
            mc.getSoundHandler()
                .playSound(PositionedSoundRecord(ResourceLocation("dig.stone"), 4.0f, 1.2f, (target!!.posX.toFloat()), (target!!.posY.toFloat()), (target!!.posZ.toFloat())))
        }
    }

    @EventTarget fun onUpdate(event: EventUpdate?) {
        if ((mc.objectMouseOver != null) and (mc.objectMouseOver.entityHit != null)) {
            if (mc.objectMouseOver.entityHit is EntityLivingBase) {
                target = mc.objectMouseOver.entityHit as EntityLivingBase
            }
        }
    }
}
