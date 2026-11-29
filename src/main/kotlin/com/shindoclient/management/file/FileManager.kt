package com.shindoclient.management.file

import net.minecraft.client.Minecraft
import com.shindoclient.ShindoMeta
import com.shindoclient.logger.ShindoLogger
import java.io.File
import java.io.IOException
import java.lang.Exception

class FileManager {
    var glideDir: File
        private set
    var profileDir: File
        private set
    var cacheDir: File
        private set
    var screenshotDir: File
        private set
    private var soarDir: File
    var customCapeDir: File
        private set
    var capeCacheDir: File
        private set
    private var migrationSuccess = false

    init {
        glideDir = File(Minecraft.getMinecraft().mcDataDir, "glide")
        soarDir = File(Minecraft.getMinecraft().mcDataDir, "shindo")
        profileDir = File(glideDir, "profile")
        cacheDir = File(glideDir, "cache")
        screenshotDir = File(glideDir, "screenshots")
        customCapeDir = File(cacheDir, "custom-cape")
        capeCacheDir = File(cacheDir, "cape")

        try {
            if (!glideDir.exists()) {
                if (soarDir.exists()) {
                    migrationSuccess = soarDir.renameTo(glideDir)
                    if (!migrationSuccess) createDir(glideDir)
                } else {
                    createDir(glideDir)
                }
            }

            if (!profileDir.exists()) createDir(profileDir)
            if (!cacheDir.exists()) createDir(cacheDir)
            if (!screenshotDir.exists()) createDir(screenshotDir)
            if (!customCapeDir.exists()) createDir(customCapeDir)
            if (!capeCacheDir.exists()) createDir(capeCacheDir)

            createVersionFile()
        } catch (e: Exception) {
            ShindoLogger.error("Something has gone very wrong while trying to create the glide folder which may result in crashes later", e)
        }
    }

    private fun createVersionFile() {
        val versionDir = File(cacheDir, "version")

        createDir(versionDir)
        createFile(File(versionDir, ShindoMeta.VERSION_IDENTIFIER.toString() + ".tmp"))
    }

    fun createDir(file: File) {
        file.mkdir()
    }

    fun createFile(file: File) {
        try {
            file.createNewFile()
        } catch (e: IOException) {
            ShindoLogger.error("Failed to create file " + file.getName(), e)
        }
    }
}
