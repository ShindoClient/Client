package com.shindoclient.management.file

import com.shindoclient.ShindoMeta
import com.shindoclient.logger.ShindoLogger
import net.minecraft.client.Minecraft
import java.io.File
import java.io.IOException

class FileManager {
	private var shindoDir: File
	private var profileDir: File
	private var cacheDir: File
	private var musicDir: File
	private var addonsDir: File
	private var screenshotDir: File
	private var soarDir: File
	private var customCapeDir: File
	private var capeCacheDir: File
	private var externalDir: File
	private var migrationSuccess = false

	init {
		shindoDir = File(Minecraft.getMinecraft().mcDataDir, "shindo")
		soarDir = File(Minecraft.getMinecraft().mcDataDir, "soar")
		profileDir = File(shindoDir, "profile")
		musicDir = File(shindoDir, "music")
		externalDir = File(shindoDir, "external")
		addonsDir = File(shindoDir, "addons")
		cacheDir = File(shindoDir, "cache")
		screenshotDir = File(shindoDir, "screenshots")
		customCapeDir = File(cacheDir, "custom-cape")
		capeCacheDir = File(cacheDir, "cape")

		try {
			if (!shindoDir.exists()) {
				if (soarDir.exists()) {
					migrationSuccess = soarDir.renameTo(shindoDir)
					if (!migrationSuccess) createDir(shindoDir)
				} else {
					createDir(shindoDir)
				}
			}

			if (!profileDir.exists()) createDir(profileDir)
			if (!externalDir.exists()) createDir(externalDir)
			if (!addonsDir.exists()) createDir(addonsDir)
			if (!musicDir.exists()) createDir(musicDir)
			if (!cacheDir.exists()) createDir(cacheDir)
			if (!screenshotDir.exists()) createDir(screenshotDir)
			if (!customCapeDir.exists()) createDir(customCapeDir)
			if (!capeCacheDir.exists()) createDir(capeCacheDir)

			createVersionFile()
		} catch (e: Exception) {
			ShindoLogger.error("Something has gone very wrong while trying to create the shindo folder which may result in crashes later", e)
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

	fun getShindoDir() = shindoDir
	fun getProfileDir() = profileDir
	fun getMusicDir() = musicDir
	fun getExternalDir() = externalDir
	fun getAddonsDir() = addonsDir
	fun getCacheDir() = cacheDir
	fun getScreenshotDir() = screenshotDir
	fun getCustomCapeDir() = customCapeDir
	fun getCapeCacheDir() = capeCacheDir

}
