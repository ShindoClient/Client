package com.shindoclient.management.profile.mainmenu

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.shindoclient.Shindo
import com.shindoclient.management.file.FileManager
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.profile.mainmenu.impl.Background
import com.shindoclient.management.profile.mainmenu.impl.CustomBackground
import com.shindoclient.management.profile.mainmenu.impl.DefaultBackground
import com.shindoclient.management.profile.mainmenu.impl.PanoramaBackground
import com.shindoclient.utils.JsonUtils
import com.shindoclient.utils.file.FileUtils
import net.minecraft.util.ResourceLocation
import java.io.File
import java.io.FileReader
import java.io.FileWriter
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

        backgrounds.add(DefaultBackground(0, TranslateText.GRADIENT, ResourceLocation("shindo/mainmenu/background.png")))
        backgrounds.add(DefaultBackground(1, TranslateText.NIGHT, ResourceLocation("shindo/mainmenu/background-night.png")))
        backgrounds.add(DefaultBackground(2, TranslateText.DOLPHIN, ResourceLocation("shindo/mainmenu/background-dolphin.png")))
        backgrounds.add(DefaultBackground(3, TranslateText.UNITY, ResourceLocation("shindo/mainmenu/background-unity.png")))
        backgrounds.add(PanoramaBackground(4, TranslateText.PANO, ResourceLocation("shindo/mainmenu/pano-thumb.png")))
        backgrounds.add(DefaultBackground(5, TranslateText.SHIMMER, ResourceLocation("shindo/mainmenu/shimmer.png")))
        backgrounds.add(DefaultBackground(6, TranslateText.NORTHEN_WISPERS, ResourceLocation("shindo/mainmenu/background-northenwispers.png")))
        backgrounds.add(DefaultBackground(999, TranslateText.ADD, null))

        val removeImages = load()

        for (f in bgCacheDir.listFiles()) {
            if (FileUtils.getExtension(f) == "png") {
                if (removeImages.isNotEmpty() && removeImages.contains(f.getName())) {
                    f.delete()
                } else {
                    addCustomBackground(f)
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
                val gson = Gson()
                val jsonObject = gson.fromJson<JsonObject?>(reader, JsonObject::class.java)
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
                val gson = Gson()

                for (bg in removeBackgrounds) {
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
