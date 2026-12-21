package com.shindoclient.management.profile.mainmenu

import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.shindoclient.Shindo
import com.shindoclient.management.file.FileManager
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.profile.mainmenu.impl.*
import com.shindoclient.utils.JsonUtils
import com.shindoclient.utils.file.FileUtils.getExtension
import net.minecraft.util.ResourceLocation
import java.io.File
import java.io.FileReader
import java.io.FileWriter
import java.util.*
import java.util.concurrent.CopyOnWriteArrayList


class BackgroundManager {
	private val backgrounds: CopyOnWriteArrayList<Background> = CopyOnWriteArrayList<Background>()
	private val removeBackgrounds = CopyOnWriteArrayList<CustomBackground>()
	private var currentBackground: Background

	init {
		val fileManager: FileManager = Shindo.getInstance().getFileManager()
		val bgCacheDir = File(fileManager.getCacheDir(), "background")
		val dataJson = File(bgCacheDir, "Data.json")

		if (!bgCacheDir.exists()) {
			fileManager.createDir(bgCacheDir)
		}

		if (!dataJson.exists()) {
			fileManager.createFile(dataJson)
		}

		backgrounds.add(DefaultBackground(0, TranslateText.GRADIENT, ResourceLocation("shindo/mainmenu/background.webp")))
		backgrounds.add(DefaultBackground(1, TranslateText.NIGHT, ResourceLocation("shindo/mainmenu/background-night.webp")))
		backgrounds.add(DefaultBackground(2, TranslateText.DOLPHIN, ResourceLocation("shindo/mainmenu/background-dolphin.webp")))
		backgrounds.add(DefaultBackground(3, TranslateText.UNITY, ResourceLocation("shindo/mainmenu/background-unity.webp")))
		backgrounds.add(PanoramaBackground(4, TranslateText.PANO, ResourceLocation("shindo/mainmenu/pano-thumb.webp")))
		backgrounds.add(DefaultBackground(5, TranslateText.SHIMMER, ResourceLocation("shindo/mainmenu/shimmer.webp")))
		backgrounds.add(DefaultBackground(6, TranslateText.NORTHEN_WISPERS, ResourceLocation("shindo/mainmenu/background-northenwispers.webp")))
		backgrounds.add(DefaultBackground(999, TranslateText.ADD, null))

		val removeImages = load()

		val cachedFiles = bgCacheDir.listFiles()
		if (cachedFiles != null) {
			for (f in cachedFiles) {
				val ext = getExtension(f)!!.lowercase(Locale.getDefault())
				if (ext == "png" || ext == "jpg" || ext == "jpeg") {
					if (removeImages.isNotEmpty() && removeImages.contains(f.getName())) {
						f.delete()
					} else {
						addCustomBackground(f)
					}
				}
			}
		}

		currentBackground = getBackgroundById(0)
	}

	fun load(): ArrayList<String?> {
		val fileManager: FileManager = Shindo.getInstance().getFileManager()
		val bgCacheDir = File(fileManager.getCacheDir(), "background")
		val dataJson = File(bgCacheDir, "Data.json")
		val output = ArrayList<String?>()

		try {
			FileReader(dataJson).use { reader ->
				val gson = GsonBuilder().create()
				val jsonObject = gson.fromJson(reader, JsonObject::class.java)
				if (jsonObject != null) {
					val jsonArray = JsonUtils.getArrayProperty(jsonObject, "Remove Images")

					if (jsonArray != null) {
						val iterator = jsonArray.iterator()

						while (iterator.hasNext()) {
							val jsonElement = iterator.next()
							val rJsonObject = gson.fromJson(jsonElement, JsonObject::class.java)

							output.add(JsonUtils.getStringProperty(rJsonObject, "Image", "null"))
						}
					}
				}
			}
		} catch (e: Exception) {
		}

		return output
	}

	fun save() {
		val fileManager: FileManager = Shindo.getInstance().getFileManager()
		val bgCacheDir = File(fileManager.getCacheDir(), "background")
		val dataJson = File(bgCacheDir, "Data.json")

		try {
			FileWriter(dataJson).use { writer ->
				val jsonObject = JsonObject()
				val jsonArray = JsonArray()
				val gson = GsonBuilder().setPrettyPrinting().create()

				removeBackgrounds.forEach { bg ->
					val innerJsonObject = JsonObject()
					innerJsonObject.addProperty("Image", bg.getImage().getName())
					jsonArray.add(innerJsonObject)
				}

				jsonObject.add("Remove Images", jsonArray)
				gson.toJson(jsonObject, writer)
			}
		} catch (e: Exception) {
		}
	}

	fun getBackgrounds() = backgrounds

	fun getBackgroundById(id: Int): Background {
		for (bg in backgrounds) {
			if (bg.getId() == id) {
				return bg
			}
		}

		return getBackgroundById(0)
	}

	fun getMaxId(): Int {
		var maxId = 0

		for (bg in backgrounds) {
			if (bg.getId() != 999 && bg.getId() > maxId) {
				maxId = bg.getId()
			}
		}

		return maxId
	}

	fun addCustomBackground(image: File) {
		val maxId = this.getMaxId()
		val index = backgrounds.indexOf(getBackgroundById(999))

		backgrounds.add(index, CustomBackground(maxId + 1, image.getName().replace(".png", ""), image))
	}

	fun addShaderBackground(file: File) {
		val maxId = getMaxId()
		val index = backgrounds.indexOf(getBackgroundById(999))

		backgrounds.add(index, ShaderBackground(maxId + 1, file.getName().replace(".glsl", ""), file))
	}

	fun removeCustomBackground(cusBackground: CustomBackground) {
		val nvg: NanoVGManager = Shindo.getInstance().getNanoVGManager()

		nvg.getAssetManager().removeImage(nvg.getContext(), cusBackground.getImage())
		backgrounds.remove(cusBackground)
		removeBackgrounds.add(cusBackground)

		save()
	}

	fun getCurrentBackground(): Background {
		return currentBackground
	}

	fun setCurrentBackground(currentBackground: Background) {
		this.currentBackground = currentBackground
	}
}
