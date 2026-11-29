package com.shindoclient.utils

import net.minecraft.client.Minecraft
import net.minecraft.client.settings.GameSettings
import com.shindoclient.injection.mixin.ShindoTweaker
import java.lang.IllegalArgumentException
import java.lang.reflect.Field

object OptifineUtils {
    private lateinit var gameSettings_ofFastRender: Field
    private val mc: Minecraft = Minecraft.getMinecraft()

    init {
        try {
            Class.forName("Config")

            gameSettings_ofFastRender = GameSettings::class.java.getDeclaredField("ofFastRender")
            gameSettings_ofFastRender.setAccessible(true)
        } catch (ignore: ClassNotFoundException) {
        } catch (e: NoSuchFieldException) {
        }
    }

    fun disableFastRender() {
        if (ShindoTweaker.hasOptifine) {
            try {
                gameSettings_ofFastRender!!.set(mc.gameSettings, false)
            } catch (e: IllegalArgumentException) {
            } catch (e: IllegalAccessException) {
            }
        }


        //mc.gameSettings.useVbo = true;
        mc.gameSettings.fboEnable = true
    }
}
