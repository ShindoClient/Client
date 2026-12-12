package com.shindoclient.management.waypoint

import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.shindoclient.Shindo
import com.shindoclient.management.file.FileManager
import com.shindoclient.utils.ColorUtils
import com.shindoclient.utils.JsonUtils
import com.shindoclient.utils.ServerUtils.getServerIP
import com.shindoclient.utils.ServerUtils.isJoinServer
import net.minecraft.client.Minecraft
import java.awt.Color
import java.io.File
import java.io.FileReader
import java.io.FileWriter


class WaypointManager {
	private val mc: Minecraft = Minecraft.getMinecraft()

	private val waypoints: ArrayList<Waypoint> = ArrayList()

	init {
		val fileManager: FileManager = Shindo.getInstance().getFileManager()
		val waypointFile = File(fileManager.getShindoDir(), "Waypoint.json")

		fileManager.createFile(waypointFile)

		load(waypointFile)
	}

	fun load(file: File) {
		try {
			FileReader(file).use { reader ->
				val gson = GsonBuilder().setPrettyPrinting().create()
				val jsonObject = gson.fromJson(reader, JsonObject::class.java)
				if (jsonObject != null && jsonObject.isJsonObject) {
					val jsonArray = JsonUtils.getArrayProperty(jsonObject, "Waypoints")

					if (jsonArray != null) {
						val iterator = jsonArray.iterator()

						while (iterator.hasNext()) {
							val jsonElement = iterator.next()
							val wJsonObject = gson.fromJson(jsonElement, JsonObject::class.java)

							waypoints.add(Waypoint(JsonUtils.getStringProperty(wJsonObject, "World", "")!!, JsonUtils.getStringProperty(wJsonObject, "Name", "")!!, JsonUtils.getDoubleProperty(wJsonObject, "X", 0.0), JsonUtils.getDoubleProperty(wJsonObject, "Y", 0.0), JsonUtils.getDoubleProperty(wJsonObject, "Z", 0.0), ColorUtils.getColorByInt(JsonUtils.getIntProperty(wJsonObject, "Color", 0))))
						}
					}
				}
			}
		} catch (e: Exception) {
		}
	}

	fun save() {
		val fileManager: FileManager = Shindo.getInstance().getFileManager()
		val waypointFile = File(fileManager.getShindoDir(), "Waypoint.json")

		try {
			FileWriter(waypointFile).use { writer ->
				val gson = GsonBuilder().setPrettyPrinting().create()
				val jsonObject = JsonObject()
				val jsonArray = JsonArray()

				for (waypoint in waypoints) {
					val wJsonObject = JsonObject()

					wJsonObject.addProperty("World", waypoint.getWorld())
					wJsonObject.addProperty("Name", waypoint.getName())
					wJsonObject.addProperty("X", waypoint.getX())
					wJsonObject.addProperty("Y", waypoint.getY())
					wJsonObject.addProperty("Z", waypoint.getZ())
					wJsonObject.addProperty("Color", waypoint.getColor().rgb)

					jsonArray.add(wJsonObject)
				}

				jsonObject.add("Waypoints", jsonArray)
				gson.toJson(jsonObject, writer)
			}
		} catch (e: Exception) {
		}
	}

	fun getWorld(): String {
		if (isJoinServer()) {
			return "server-" + getServerIP() + "-" + mc.theWorld.provider.getDimensionId()
		}

		return "local-" + mc.integratedServer.folderName + "-" + mc.theWorld.provider.getDimensionId()
	}

	fun getWaypoints(): ArrayList<Waypoint> {
		return waypoints
	}

	fun addWaypoint(name: String, x: Double, y: Double, z: Double, color: Color) {
		waypoints.add(Waypoint(this.getWorld(), name, x, y, z, color))
	}
}
