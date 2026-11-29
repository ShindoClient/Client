package com.shindoclient.management.mods.impl

import com.google.common.collect.Lists
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.ComboSetting
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.animation.normal.Animation
import com.shindoclient.animation.normal.easing.EaseBackIn
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.utils.buffer.ScreenAnimation
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.events.impl.EventRender2D
import com.shindoclient.utils.render.EntityProjection
import net.minecraft.client.entity.AbstractClientPlayer
import net.minecraft.entity.EntityLivingBase
import com.shindoclient.animation.normal.Direction
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.types.Rect
import net.minecraft.entity.Entity
import net.minecraft.util.ResourceLocation
import kotlin.math.min


class TargetInfoMod : HUDMod(Icons.PERSON_NOTE_24, TranslateText.TARGET_INFO, TranslateText.TARGET_INFO_DESCRIPTION, "targethud", true) {
    private val healthAnimation = SimpleAnimation()
    private val armorAnimation = SimpleAnimation()
    private val screenAnimation = ScreenAnimation()
    private var introAnimation: Animation? = null

    private val positionType = ComboSetting(TranslateText.POSITION, this, TranslateText.HUD, Lists.newArrayList<Option?>(
        Option(TranslateText.HUD),
        Option(TranslateText.WORLD)
    ))

    private var name: String? = null
    private var health = 0f
    private var armor = 0f
    private var head: ResourceLocation? = null
    private var target: Entity? = null
    private var x = 0f
    private var y = 0f
    private var w = 0f
    private var h = 0f

    override fun setup() {
        introAnimation = EaseBackIn(320, 1.0, 2.0f)
        introAnimation!!.setDirection(Direction.BACKWARDS)
    }

    @EventTarget fun onRender2D(event: EventRender2D?) {
        if (mc.objectMouseOver != null && mc.objectMouseOver.entityHit is AbstractClientPlayer) {
            val player = mc.objectMouseOver.entityHit as AbstractClientPlayer
            if (!player.isInvisible() && !player.isDead) {
                target = player
            }
        }
        if (this.isEditing()) {
            target = mc.thePlayer
        }
        introAnimation!!.setDirection(if (!(mc.objectMouseOver != null && mc.objectMouseOver.entityHit is AbstractClientPlayer && !mc.objectMouseOver.entityHit.isInvisible() && !mc.objectMouseOver.entityHit.isDead)) Direction.BACKWARDS else Direction.FORWARDS)
        if (target != null) {
            name = target!!.getName()
            if (target is EntityLivingBase) {
                health = (target as EntityLivingBase).getHealth() / (target as EntityLivingBase).getMaxHealth()
                armor = min((target as EntityLivingBase).getTotalArmorValue(), 20).toFloat()
                if (target is AbstractClientPlayer) {
                    head = (target as AbstractClientPlayer).getLocationSkin()
                    name = (target as AbstractClientPlayer).getGameProfile().getName()
                } else {
                    head = null
                }
            }
        }
        val sr = ScaledResolution(mc)
        val factor = sr.getScaleFactor()
        if (positionType.getOption().getTranslate() == TranslateText.WORLD) {
            val position: Rect? = EntityProjection.Companion.getInstance().getPositionMap().get(target)
            if (position != null) {
                x = position.x / factor
                y = position.y / factor
                w = position.width / factor
                h = position.height / factor
            }
        } else {
            x = this.getX().toFloat()
            y = this.getY().toFloat()
            w = this.getWidth().toFloat()
            h = this.getHeight().toFloat()
        }
        val finalTarget = target
        screenAnimation.wrap(Runnable { drawNanoVG(finalTarget) }, x, y, w, h, 2 - introAnimation!!.getValueFloat(), introAnimation!!.getValueFloat())
    }

    private fun drawNanoVG(target: Entity?) {
        if (name == null || head == null) {
            return
        }

        val nameWidth = this.getTextWidth(name, 10.2f, getHudFont(2))
        var width = 140

        if (nameWidth + 48f > width) {
            width = (width + nameWidth - 89).toInt()
        }

        healthAnimation.setAnimation(health, 16.0)
        armorAnimation.setAnimation(armor, 16.0)

        val nvg: NanoVGManager = Shindo.Companion.getInstance().getNanoVGManager()

        this.drawBackground(-(getX() * getScale()) + (x - (width - w) / 2f), -(getY() * getScale()) + (y - (getHeight() - h) / 2f), getWidth().toFloat(), 43f, 6 * getScale())
        nvg.translate(x - (width - w) / 2f, y - (getHeight() - h) / 2f)
        nvg.translate(-(getX() * getScale()), -(getY() * getScale()))

        if (head != null) {
            this.drawPlayerHead(head, 5f, 5f, 36f, 36f, 6f)
        }
        this.drawText(name, 45.5f, 8f, 10.2f, getHudFont(2))

        this.drawText(LegacyIcon.HEART_FILL, 51f, 25.5f, 11f, Fonts.LEGACYICON)
        this.drawText(LegacyIcon.HEART, 51f, 25.5f, 11f, Fonts.LEGACYICON)
        this.drawArc(56.5f, 30.5f, 9f, -90f, -90f + 360, 1.6f, this.getFontColor(120))
        this.drawArc(56.5f, 30.5f, 9f, -90f, -90f + (360 * healthAnimation.getValue()), 1.6f)

        this.drawText(LegacyIcon.SHIELD_FILL, 75f, 25.5f, 11f, Fonts.LEGACYICON)
        this.drawText(LegacyIcon.SHIELD, 75f, 25.5f, 11f, Fonts.LEGACYICON)
        this.drawArc(80.5f, 30.5f, 9f, -90f, -90f + 360, 1.6f, this.getFontColor(120))
        this.drawArc(80.5f, 30.5f, 9f, -90f, -90f + (18 * armorAnimation.getValue()), 1.6f)

        this.setWidth(width)
        this.setHeight(46)
    }
}

