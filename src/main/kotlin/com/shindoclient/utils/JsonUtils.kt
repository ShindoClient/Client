package com.shindoclient.utils

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.util.regex.Pattern

@Suppress("UNUSED")
object JsonUtils {
    fun hasProperty(jsonObject: JsonObject, key: String): Boolean {
        return getProperty(jsonObject, key) != null
    }

    fun getStringProperty(jsonObject: JsonObject, key: String, defaultValue: String?): String? {
        val value = getProperty(jsonObject, key)

        if (value == null || !value.isJsonPrimitive || !value.getAsJsonPrimitive().isString) {
            return defaultValue
        }

        return value.getAsJsonPrimitive().asString
    }

    fun getFloatProperty(jsonObject: JsonObject, key: String, defaultValue: Float): Float {
        return getNumberProperty(jsonObject, key, defaultValue)!!.toFloat()
    }

    fun getDoubleProperty(jsonObject: JsonObject, key: String, defaultValue: Double): Double {
        return getNumberProperty(jsonObject, key, defaultValue)!!.toDouble()
    }

    fun getLongProperty(jsonObject: JsonObject, key: String, defaultValue: Long): Long {
        return getNumberProperty(jsonObject, key, defaultValue)!!.toLong()
    }

    fun getIntProperty(jsonObject: JsonObject, key: String, defaultValue: Int): Int {
        return getNumberProperty(jsonObject, key, defaultValue)!!.toInt()
    }

    fun getNumberProperty(jsonObject: JsonObject, key: String, defaultValue: Number?): Number? {
        val value = getProperty(jsonObject, key)

        if (value == null || !value.isJsonPrimitive || !value.getAsJsonPrimitive().isNumber) {
            return defaultValue
        }

        return value.getAsJsonPrimitive().asNumber
    }

    fun getBooleanProperty(jsonObject: JsonObject, key: String, defaultValue: Boolean): Boolean {
        val value = getProperty(jsonObject, key)

        if (value == null || !value.isJsonPrimitive || !value.getAsJsonPrimitive().isBoolean) {
            return defaultValue
        }

        return value.getAsJsonPrimitive().asBoolean
    }

    fun getArrayProperty(jsonObject: JsonObject, key: String): JsonArray? {
        val result = getProperty(jsonObject, key)

        if (result == null || !result.isJsonArray) {
            return JsonArray()
        }

        return result.getAsJsonArray()
    }

    fun getObjectProperty(jsonObject: JsonObject, key: String): JsonObject? {
        val result = getProperty(jsonObject, key)

        if (result == null || !result.isJsonObject) {
            return null
        }

        return result.getAsJsonObject()
    }

    fun getProperty(jsonObject: JsonObject, key: String): JsonElement? {
        requireNotNull(key != null) { "Property key cannot be null" }
        if (key.isEmpty()) {
            return jsonObject
        }

        val tokens = tokenizeKey(key)
        var parent = jsonObject

        for (i in tokens.indices) {
            val child = parent.get(tokens[i]!!.replace("\\.", ","))

            if (i + 1 == tokens.size) {
                return child
            }

            if (child is JsonObject) {
                parent = child.getAsJsonObject()
                continue
            }
            break
        }

        return null
    }

    private fun tokenizeKey(key: String): Array<String?> {
        return Pattern.compile("(?<!\\\\),").split(key)
    }
}
