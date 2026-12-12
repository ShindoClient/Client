package com.shindoclient.management.screenshot

import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.utils.JsonUtils
import com.shindoclient.utils.file.FileUtils
import java.io.File
import java.io.FileReader
import java.io.FileWriter
import java.util.concurrent.CopyOnWriteArrayList


class ScreenshotManager {

	private val screenshots = CopyOnWriteArrayList<Screenshot>()
	private val removeScreenshots = CopyOnWriteArrayList<File>()
	private var prevSize = 0

	init {
		val fileManager = getInstance().getFileManager()
		val screenshotCacheDir = File(fileManager.getCacheDir(), "screenshot")
		val dataJson = File(screenshotCacheDir, "Data.json")
		val removeScreenshots = loadData()

		if (!screenshotCacheDir.exists()) {
			fileManager.createDir(screenshotCacheDir)
		}

		if (!dataJson.exists()) {
			fileManager.createFile(dataJson)
		}

		for (f in fileManager.getScreenshotDir().listFiles()!!) {
			if (removeScreenshots.isNotEmpty() && removeScreenshots.contains(f.getName())) {
				f.delete()
			}
		}

		loadScreenshots()
	}

	fun loadData(): ArrayList<String?> {
		val fileManager = getInstance().getFileManager()
		val screenshotCacheDir = File(fileManager.getCacheDir(), "screenshot")
		val dataJson = File(screenshotCacheDir, "Data.json")

		val output = ArrayList<String?>()

		try {
			FileReader(dataJson).use { reader ->
				val gson = GsonBuilder().create()
				val jsonObject = gson.fromJson<JsonObject?>(reader, JsonObject::class.java)
				if (jsonObject != null) {
					val jsonArray = JsonUtils.getArrayProperty(jsonObject, "Remove Screenshots")

					if (jsonArray != null) {
						val iterator = jsonArray.iterator()

						while (iterator.hasNext()) {
							val jsonElement = iterator.next()
							val rJsonObject = gson.fromJson<JsonObject?>(jsonElement, JsonObject::class.java)

							output.add(JsonUtils.getStringProperty(rJsonObject!!, "Screenshot", "null"))
						}
					}
				}
			}
		} catch (e: Exception) {
			ShindoLogger.error("Failed to load screenshot data", e)
		}

		return output
	}

	fun saveData() {
		val fileManager = getInstance().getFileManager()
		val screenshotCacheDir = File(fileManager.getCacheDir(), "screenshot")
		val dataJson = File(screenshotCacheDir, "Data.json")

		try {
			FileWriter(dataJson).use { writer ->
				val jsonObject = JsonObject()
				val jsonArray = JsonArray()
				val gson = GsonBuilder().setPrettyPrinting().create()

				for (f in removeScreenshots) {
					val innerJsonObject = JsonObject()

					innerJsonObject.addProperty("Screenshot", f.getName())

					jsonArray.add(innerJsonObject)
				}

				jsonObject.add("Remove Screenshots", jsonArray)
				gson.toJson(jsonObject, writer)
			}
		} catch (e: Exception) {
			ShindoLogger.error("Failed to save screenshot data", e)
		}
	}

	fun loadScreenshots() {
		val screenshotDir = getInstance().getFileManager().getScreenshotDir()

		if (prevSize != screenshotDir.listFiles()!!.size) {
			prevSize = screenshotDir.listFiles()!!.size

			for (f in screenshotDir.listFiles()!!) {
				if (FileUtils.getExtension(f).equals("png")) {
					if (!removeScreenshots.contains(f) && getScreenshotByFile(f) == null) {
						screenshots.add(Screenshot(f))
						getInstance().getNanoVGManager().loadImage(f)
					}
				}
			}
		}
	}

	fun getNextScreenshot(currentScreenshot: Screenshot?): Screenshot {
		val max = screenshots.size
		var index = screenshots.indexOf(currentScreenshot)

		if (index < max - 1) {
			index++
		} else {
			index = 0
		}

		return screenshots[index]
	}

	fun getBackScreenshot(currentScreenshot: Screenshot?): Screenshot {
		val max = screenshots.size
		var index = screenshots.indexOf(currentScreenshot)

		if (index > 0) {
			index--
		} else {
			index = max - 1
		}

		return screenshots[index]
	}

	fun getScreenshotByFile(file: File?): Screenshot? {
		for (sc in screenshots) {
			if (sc.getImage() == file) {
				return sc
			}
		}

		return null
	}

	fun delete(screenshot: Screenshot) {
		removeScreenshots.add(screenshot.getImage())
		screenshots.remove(screenshot)
		saveData()
		loadScreenshots()
	}

	fun getScreenshots(): CopyOnWriteArrayList<Screenshot> {
		return screenshots
	}
}
