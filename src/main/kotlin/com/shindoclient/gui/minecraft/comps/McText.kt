package com.shindoclient.gui.minecraft.comps

import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import java.awt.Color

object McText {
	private const val CODES = "0123456789abcdef"

	private val COLORS = intArrayOf(
		0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
		0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF,
	)

	private class Run(val text: String, val color: Color)

	private fun parse(line: String, base: Color): List<Run> {
		val runs = ArrayList<Run>()
		val buffer = StringBuilder()
		var color = base
		var index = 0

		fun flush() {
			if (buffer.isNotEmpty()) {
				runs.add(Run(buffer.toString(), color))
				buffer.setLength(0)
			}
		}

		while (index < line.length) {
			val char = line[index]
			if (char == '\u00A7' && index + 1 < line.length) {
				val code = line[index + 1].lowercaseChar()
				val colorIndex = CODES.indexOf(code)
				if (colorIndex >= 0) {
					flush()
					color = Color(COLORS[colorIndex])
				} else if (code == 'r') {
					flush()
					color = base
				}
				index += 2
				continue
			}
			buffer.append(char)
			index++
		}
		flush()

		return runs
	}

	fun draw(nvg: NanoVGManager, line: String, x: Float, y: Float, maxWidth: Float, base: Color, size: Float) {
		var offset = 0f

		for (run in parse(line, base)) {
			val remaining = maxWidth - offset
			val width = nvg.getTextWidth(run.text, size, Fonts.REGULAR)

			if (width > remaining) {
				var end = run.text.length
				while (end > 0 && nvg.getTextWidth(run.text.substring(0, end), size, Fonts.REGULAR) > remaining) end--
				if (end > 0) nvg.drawText(run.text.substring(0, end), x + offset, y, run.color, size, Fonts.REGULAR)
				return
			}

			nvg.drawText(run.text, x + offset, y, run.color, size, Fonts.REGULAR)
			offset += width
		}
	}
}
