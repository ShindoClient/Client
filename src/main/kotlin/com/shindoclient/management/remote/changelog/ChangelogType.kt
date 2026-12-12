package com.shindoclient.management.remote.changelog

import com.shindoclient.management.nanovg.font.lucide.Lucide
import java.awt.Color

enum class ChangelogType {
	ADDED(0, Lucide.Plus, Color(0, 142, 65)), FIXED(1, Lucide.RefreshCw, Color(207, 112, 3)), REMOVED(2, Lucide.Minus, Color(209, 34, 34)), ERROR(999, Lucide.Bug, Color(143, 0, 0));

	private val id: Int
	private val string: String
	private val color: Color

	constructor(id: Int, string: String, color: Color) {
		this.id = id
		this.string = string
		this.color = color
	}

	fun getId(): Int {
		return id
	}

	fun getText(): String {
		return string
	}

	fun getColor(): Color {
		return color
	}

	companion object {
		@JvmStatic
		fun getTypeById(id: Int): ChangelogType {
			for (type in entries) {
				if (type.getId() == id) {
					return type
				}
			}

			return ERROR
		}
	}

}
