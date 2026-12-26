package com.shindoclient.gui.minecraft.comps

import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import java.awt.Color

object McText {
	private const val CODES = "0123456789abcdef"
	private val FORMATTING = Regex("\u00A7.")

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

	fun strip(line: String): String = line.replace(FORMATTING, "")

	fun width(nvg: NanoVGManager, line: String, size: Float): Float = nvg.getTextWidth(strip(line), size, Fonts.REGULAR)

	fun drawCentered(nvg: NanoVGManager, line: String, centerX: Float, y: Float, maxWidth: Float, base: Color, size: Float) {
		val width = width(nvg, line, size).coerceAtMost(maxWidth)
		draw(nvg, line, centerX - width / 2f, y, width + 1f, base, size)
	}

	fun wrap(nvg: NanoVGManager, text: String, maxWidth: Float, size: Float): List<String> {
		val lines = ArrayList<String>()
		var active = ""

		for (paragraph in text.split("\n")) {
			var line = ""
			for (word in paragraph.split(" ")) {
				val candidate = if (line.isEmpty()) active + word else "$line $word"
				if (line.isNotEmpty() && width(nvg, candidate, size) > maxWidth) {
					lines.add(line)
					active = activeFormat(line)
					line = active + word
				} else {
					line = candidate
				}
			}
			lines.add(line)
			active = activeFormat(line)
		}

		return lines
	}

	private fun activeFormat(line: String): String {
		val last = FORMATTING.findAll(line).lastOrNull { it.value[1].lowercaseChar() in "0123456789abcdefr" }
		return last?.value ?: ""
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
