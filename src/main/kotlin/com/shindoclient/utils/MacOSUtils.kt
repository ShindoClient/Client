package com.shindoclient.utils

import net.minecraft.util.Util
import java.awt.Image
import java.lang.Exception
import javax.imageio.ImageIO

object MacOSUtils {
    @JvmStatic
    fun setDockIcon(path: String) {
        if (Util.getOSType() != Util.EnumOS.OSX) return  // Redundant check

        val icon = MacOSUtils::class.java.getResourceAsStream(path) // you could probably use resource location but users can then change it with a TexturePack
        if (icon != null) {
            try {
                val appClass = Class.forName("com.apple.eawt.Application")
                appClass.getMethod("setDockIconImage", Image::class.java).invoke(appClass.getMethod("getApplication").invoke(null), ImageIO.read(icon))
            } catch (e: Exception) {
                System.err.println("[ MacOS Utils ] Error setting dock icon: " + e.message)
            }
        } else {
            System.err.println("[ MacOS Utils ] Icon file could not be found")
        }
    }
}