package com.shindoclient.management.screenshot

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.shindoclient.Shindo
import com.shindoclient.management.file.FileManager
import com.shindoclient.utils.JsonUtils
import com.shindoclient.utils.file.FileUtils
import java.io.File
import java.io.FileReader
import java.io.FileWriter
import java.lang.Exception
import java.util.ArrayList
import java.util.concurrent.CopyOnWriteArrayList

class ScreenshotManager {
    val screenshots: CopyOnWriteArrayList<Screenshot> = CopyOnWriteArrayList<Screenshot>()
    private val removeScreenshots = CopyOnWriteArrayList<File>()
    private var prevSize = 0

    init {
        val fileManager: FileManager = Shindo.Companion.getInstance().getFileManager()
        val screenshotCacheDir = File(fileManager.getCacheDir(), "screenshot")
        val dataJson = File(screenshotCacheDir, "Data.json")
        val removeScreenshots = loadData()

        if (!screenshotCacheDir.exists()) {
            fileManager.createDir(screenshotCacheDir)
        }

        if (!dataJson.exists()) {
            fileManager.createFile(dataJson)
        }

        for (f in fileManager.getScreenshotDir().listFiles()) {
            if (!removeScreenshots.isEmpty() && removeScreenshots.contains(f.getName())) {
                f.delete()
            }
        }

        loadScreenshots()
    }

    fun loadData(): ArrayList<String?> {
        val fileManager: FileManager = Shindo.Companion.getInstance().getFileManager()
        val screenshotCacheDir = File(fileManager.getCacheDir(), "screenshot")
        val dataJson = File(screenshotCacheDir, "Data.json")

        val output = ArrayList<String?>()

        try {
            FileReader(dataJson).use { reader ->
                val gson = Gson()
                val jsonObject = gson.fromJson<JsonObject?>(reader, JsonObject::class.java)
                if (jsonObject != null) {
                    val jsonArray = JsonUtils.getArrayProperty(jsonObject, "Remove Screenshots")

                    if (jsonArray != null) {
                        val iterator = jsonArray.iterator()

                        while (iterator.hasNext()) {
                            val jsonElement = iterator.next()
                            val rJsonObject = gson.fromJson<JsonObject?>(jsonElement, JsonObject::class.java)

                            output.add(JsonUtils.getStringProperty(rJsonObject, "Screenshot", "null"))
                        }
                    }
                }
            }
        } catch (e: Exception) {
        }

        return output
    }

    fun saveData() {
        val fileManager: FileManager = Shindo.Companion.getInstance().getFileManager()
        val screenshotCacheDir = File(fileManager.getCacheDir(), "screenshot")
        val dataJson = File(screenshotCacheDir, "Data.json")

        try {
            FileWriter(dataJson).use { writer ->
                val jsonObject = JsonObject()
                val jsonArray = JsonArray()
                val gson = Gson()

                for (f in removeScreenshots) {
                    val innerJsonObject = JsonObject()

                    innerJsonObject.addProperty("Screenshot", f.getName())

                    jsonArray.add(innerJsonObject)
                }

                jsonObject.add("Remove Screenshots", jsonArray)
                gson.toJson(jsonObject, writer)
            }
        } catch (e: Exception) {
        }
    }

    fun loadScreenshots() {
        val screenshotDir: File = Shindo.Companion.getInstance().getFileManager().getScreenshotDir()

        if (prevSize != screenshotDir.listFiles().size) {
            prevSize = screenshotDir.listFiles().size

            for (f in screenshotDir.listFiles()) {
                if (FileUtils.getExtension(f) == "png") {
                    if (!removeScreenshots.contains(f) && getScreenshotByFile(f) == null) {
                        screenshots.add(Screenshot(f))
                        Shindo.Companion.getInstance().getNanoVGManager().loadImage(f)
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

        return screenshots.get(index)
    }

    fun getBackScreenshot(currentScreenshot: Screenshot?): Screenshot {
        val max = screenshots.size
        var index = screenshots.indexOf(currentScreenshot)

        if (index > 0) {
            index--
        } else {
            index = max - 1
        }

        return screenshots.get(index)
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
}
