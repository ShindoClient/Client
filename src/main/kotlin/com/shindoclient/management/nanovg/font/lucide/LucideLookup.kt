package com.shindoclient.management.nanovg.font.lucide

import com.google.gson.JsonParser

private const val CODEPOINTS_RESOURCE = "/assets/minecraft/shindo/fonts/lucide/codepoints.json"

private val codePoints: Map<String, Int> by lazy {
    val stream = Lucide::class.java.getResourceAsStream(CODEPOINTS_RESOURCE)
        ?: error("Missing $CODEPOINTS_RESOURCE, run: groovy scripts/generate-lucide.groovy")
    stream.reader(Charsets.UTF_8).use { reader ->
        JsonParser().parse(reader).asJsonObject.entrySet().associate { it.key to it.value.asInt }
    }
}

val Lucide.names: Set<String> get() = codePoints.keys

fun Lucide.byName(name: String): LucideGlyph? = codePoints[name]?.let { LucideGlyph(it) }
