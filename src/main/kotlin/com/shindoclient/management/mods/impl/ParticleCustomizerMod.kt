package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import net.minecraft.enchantment.EnchantmentHelper
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.util.EnumParticleTypes
import com.shindoclient.events.impl.EventAttackEntity
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import net.minecraft.potion.Potion

class ParticleCustomizerMod : Mod(Icons.VIDEO_PERSON_SPARKLE_24, TranslateText.PARTICLE_CUSTOMIZER, TranslateText.PARTICLE_CUSTOMIZER_DESCRIPTION, ModCategory.RENDER, "", false) {
    private val alwaysSharpnessSetting = BooleanSetting(TranslateText.ALWAYS_SHARPNESS, this, false)
    private val alwaysCriticalsSetting = BooleanSetting(TranslateText.ALWAYS_CRITICALS, this, false)
    private val sharpnessSetting = BooleanSetting(TranslateText.SHARPNESS, this, true)
    private val criticalsSetting = BooleanSetting(TranslateText.CRITICALS, this, false)

    private val sharpnessAmountSetting = NumberSetting(TranslateText.SHARPNESS_AMOUNT, this, 2.0, 1.0, 10.0, true)
    private val criticalsAmountSetting = NumberSetting(TranslateText.CRITICALS_AMOUNT, this, 2.0, 1.0, 10.0, true)

    @EventTarget fun onAttackEntity(event: EventAttackEntity) {
        val player: EntityPlayer = mc.thePlayer

        val sMultiplier = sharpnessAmountSetting.getValueInt()
        val cMultiplier = criticalsAmountSetting.getValueInt()

        if (event.getEntity() !is EntityLivingBase) {
            return
        }

        val critical = criticalsSetting.isToggled() && player.fallDistance > 0.0f && !player.onGround && !player.isOnLadder() && !player.isInWater() && !player.isPotionActive(Potion.blindness) && player.ridingEntity == null
        val alwaysSharpness = alwaysSharpnessSetting.isToggled()
        val sharpness = sharpnessSetting.isToggled() && EnchantmentHelper.getModifierForCreature(player.getHeldItem(), (event.getEntity() as EntityLivingBase).getCreatureAttribute()) > 0
        val alwaysCriticals = alwaysCriticalsSetting.isToggled()

        if (critical || alwaysCriticals) {
            for (i in 0..<cMultiplier - 1) {
                mc.effectRenderer.emitParticleAtEntity(event.getEntity(), EnumParticleTypes.CRIT)
            }
        }

        if (alwaysSharpness || sharpness) {
            for (i in 0..<sMultiplier - 1) {
                mc.effectRenderer.emitParticleAtEntity(event.getEntity(), EnumParticleTypes.CRIT_MAGIC)
            }
        }
    }
}
