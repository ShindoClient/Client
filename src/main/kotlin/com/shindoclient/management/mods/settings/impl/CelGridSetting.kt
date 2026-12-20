package com.shindoclient.management.mods.settings.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.Translatable
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.Setting


class CellGridSetting: Setting {
	private val columns: Int
	private val rows: Int
	private val cells: Array<BooleanArray>
	private val defaultPattern: String

	/**
	 * The pattern has one string per row, separated by "/", with 1 for a filled cell and 0 for an empty one.
	 * Example for a 5x5 plus: "00100/00100/11111/00100/00100"
	 */
	constructor(text: Translatable, parent: Mod, columns: Int, rows: Int, defaultPattern: String = ""): super(text, parent) {
		this.columns = columns
		this.rows = rows
		this.cells = Array(rows) { BooleanArray(columns) }
		this.defaultPattern = defaultPattern

		setPattern(defaultPattern)
		Shindo.getInstance().getModManager().addSettings(this)
	}

	override fun reset() {
		setPattern(defaultPattern)
		
	}
	
	fun clear() {
		for (row in cells) {
			row.fill(false)
		}
	}

	fun isCell(column: Int, row: Int): Boolean {
		if (column !in 0 until columns || row !in 0 until rows) {
			return false
		}
		return cells[row][column]
	}

	fun setCell(column: Int, row: Int, filled: Boolean) {
		if (column !in 0 until columns || row !in 0 until rows) {
			return
		}
		cells[row][column] = filled
	}

	fun isEmpty(): Boolean {
		for (row in cells) {
			if (row.any { it }) {
				return false
			}
		}
		return true
		
	}
	
	
	fun getPattern(): String {
		return cells.joinToString("/") { row -> row.joinToString("") { if (it) "1" else "0" } }
	}

	fun setPattern(pattern: String) {
		val lines = pattern.split("/")
		for (r in 0 until rows) {
			val line = lines.getOrNull(r) ?: ""
			for (c in 0 until columns) {
				cells[r][c] = line.getOrNull(c) == '1'
			}
		}
		
	}
	
	fun getColumns() = columns

	fun getRows() = rows
	
	fun getDefaultPattern() = defaultPattern
}