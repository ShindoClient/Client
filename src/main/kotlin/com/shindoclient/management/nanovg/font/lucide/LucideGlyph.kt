package com.shindoclient.management.nanovg.font.lucide

@JvmInline
value class LucideGlyph(val codePoint: Int) {
    val text: String get() = codePoint.toChar().toString()
}
