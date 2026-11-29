package com.shindoclient.management.mods.impl

import com.google.common.collect.Lists
import com.google.gson.JsonParser
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import net.minecraft.client.Minecraft
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.events.impl.EventRender2D
import net.minecraft.util.Vec3
import com.shindoclient.management.mods.impl.subtitle.Subtitle
import net.minecraft.client.audio.ISound
import com.shindoclient.events.EventTarget
import net.minecraft.util.ResourceLocation
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.lang.Exception
import java.lang.StringBuilder
import java.util.ArrayList
import java.util.HashMap

class SoundSubtitlesMod : HUDMod(Icons.TEXT_ALIGN_DISTRIBUTED_24, TranslateText.SOUND_SUBTITLES, TranslateText.SOUND_SUBTITLES_DESCRIPTION, "", false) {
    private val subtitles: MutableList<Subtitle> = Lists.newArrayList<Subtitle>()
    private val soundMap = HashMap<String?, String?>()

    private val maxSetting = NumberSetting(TranslateText.MAX, this, 3.0, 1.0, 10.0, true)

    private val backgroundAnimation = SimpleAnimation(0.0f)

    init {
        instance = this

        val mapped = ResourceLocation("shindo/soundtitles/data.json")

        try {
            val obj = JsonParser().parse(read(mc.getResourceManager().getResource(mapped).getInputStream())).getAsJsonObject()
            for (entry in obj.entrySet()) {
                soundMap.put(entry.key, entry.value.getAsString())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @EventTarget fun onRender2D(event: EventRender2D?) {
        val nvg: NanoVGManager = Shindo.Companion.getInstance().getNanoVGManager()

        nvg.setupAndDraw(Runnable { drawNanoVG() })
    }

    private fun drawNanoVG() {
        val Vec3 = Vec3(mc.thePlayer.posX, mc.thePlayer.posY + mc.thePlayer.getEyeHeight().toDouble(), mc.thePlayer.posZ)
        val Vec31 = (Vec3(0.0, 0.0, -1.0)).rotatePitch(-mc.thePlayer.rotationPitch * 0.017453292f).rotateYaw(-mc.thePlayer.rotationYaw * 0.017453292f)
        val Vec32 = (Vec3(0.0, 1.0, 0.0)).rotatePitch(-mc.thePlayer.rotationPitch * 0.017453292f).rotateYaw(-mc.thePlayer.rotationYaw * 0.017453292f)
        val Vec33 = Vec31.crossProduct(Vec32)

        val subtitleWidth = 120
        val subtitleHeight = (if (this.isEditing()) 3 else subtitles.size) * 16

        val removeList = ArrayList<Subtitle?>()

        for (subtitle in subtitles) {
            if (subtitle.getStartTime() + 3000L <= Minecraft.getSystemTime()) {
                subtitle.setRemove(true)
            }

            if (subtitle.isRemove() && subtitle.isDone()) {
                removeList.add(subtitle)
            }
        }

        subtitles.removeAll(removeList)

        backgroundAnimation.setAnimation(subtitleHeight.toFloat(), 20.0)

        if (backgroundAnimation.getValue() > 1) {
            val fakeSubtitle = ArrayList<Subtitle?>()

            this.drawBackground(subtitleWidth.toFloat(), backgroundAnimation.getValue())

            var index = 1

            if (this.isEditing()) {
                val posX = mc.thePlayer.posX
                val posY = mc.thePlayer.posY
                val posZ = mc.thePlayer.posZ

                fakeSubtitle.add(Subtitle("Sound 1", Vec3(posX, posY, posZ)))
                fakeSubtitle.add(Subtitle("Sound 2", Vec3(posX, posY, posZ)))
                fakeSubtitle.add(Subtitle("Sound 3", Vec3(posX, posY, posZ)))
            }

            for (subtitle in (if (this.isEditing()) fakeSubtitle else subtitles)) {
                val Vec34 = subtitle!!.getLocation().subtract(Vec3).normalize()
                val d0 = -Vec33.dotProduct(Vec34)
                val d1 = -Vec31.dotProduct(Vec34)
                val flag = d1 > 0.5

                subtitle.animation.setAnimation((if (subtitle.isRemove()) 0 else 1).toFloat(), 17.0)

                if (subtitle.animation.getValue() < 0.1 && subtitle.isRemove()) {
                    subtitle.setDone(true)
                }

                val opacity = if (this.isEditing()) 255 else (subtitle.animation.getValue() * 255).toInt()
                var animationOffsetY = (((index - 2) * 16) + (if (this.isEditing()) 1f else subtitle.animation.getValue()) * 16)

                if (index == 1) {
                    animationOffsetY = 0f
                }

                this.drawCenteredText(subtitle.getString(), (subtitleWidth / 2).toFloat(), animationOffsetY + 8, 9f, getHudFont(1), this.getFontColor(opacity))

                if (!flag) {
                    if (d0 > 0.0) {
                        this.drawText(">", subtitleWidth - this.getTextWidth("<", 9f, getHudFont(1)) - 4.5f, animationOffsetY + 4.5f, 9f, getHudFont(1), this.getFontColor(opacity))
                    } else if (d0 < 0.0) {
                        this.drawText("<", 4.5f, animationOffsetY + 4.5f, 9f, getHudFont(1), this.getFontColor(opacity))
                    }
                }

                index++
            }

            this.setWidth(subtitleWidth)
            this.setHeight(subtitleHeight)
        }
    }

    fun soundPlay(soundIn: ISound) {
        if (subtitles.size >= maxSetting.getValue()) {
            return
        }

        var s = getSoundName(soundIn.getSoundLocation())

        if (s == null) {
            s = soundIn.getSoundLocation().getResourcePath()
        }

        if (s.isEmpty()) {
            return
        }

        if (!this.subtitles.isEmpty()) {
            for (subtitle in subtitles) {
                if (subtitle.getString() == s) {
                    subtitle.refresh(Vec3(soundIn.getXPosF().toDouble(), soundIn.getYPosF().toDouble(), soundIn.getZPosF().toDouble()))
                    return
                }
            }
        }

        this.subtitles.add(Subtitle(s, Vec3(soundIn.getXPosF().toDouble(), soundIn.getYPosF().toDouble(), soundIn.getZPosF().toDouble())))
    }

    private fun getSoundName(location: ResourceLocation): String? {
        return soundMap.get(location.getResourcePath())
    }

    @Throws(IOException::class) private fun read(stream: InputStream): String {
        val reader = BufferedReader(InputStreamReader(stream))
        val stringBuilder = StringBuilder()

        var line: String?

        while ((reader.readLine().also { line = it }) != null) {
            stringBuilder.append(line)
        }

        return stringBuilder.toString()
    }

    companion object {
        @JvmField val instance: SoundSubtitlesMod?
    }
}
