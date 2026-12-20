package com.shindoclient.management.color

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.utils.ColorUtils.applyAlpha
import java.awt.Color
import java.util.*


enum class Theme {
	// @formatter:off
	DARK(0, "Dark",
		background = scale(darkest = Color(11, 11, 11), dark = Color(19, 19, 20), normal = Color(34, 35, 39), light = Color(42, 43, 48), lightest = Color(50, 51, 57)),
		font = scale(darkest = Color(255, 255, 255), dark = Color(255, 255, 255), normal = Color(235, 235, 235), light = Color(225, 225, 225), lightest = Color(215, 215, 215))
	),

	LIGHT(1, "Light",
		background = scale(darkest = Color(255, 255, 255), dark = Color(254, 254, 254), normal = Color(238, 238, 238), light = Color(230, 230, 230), lightest = Color(222, 222, 222)),
		font = scale(darkest = Color(22, 22, 22), dark = Color(54, 54, 54), normal = Color(107, 117, 129), light = Color(140, 149, 160), lightest = Color(175, 181, 189))
	),

	DARK_BLUE(2, "Dark Blue",
		background = scale(darkest = Color(19, 24, 36), dark = Color(22, 28, 41), normal = Color(27, 36, 52), light = Color(30, 40, 57), lightest = Color(32, 43, 63)),
		font = scale(darkest = Color(187, 200, 225), dark = Color(157, 175, 211), normal = Color(116, 131, 164), light = Color(93, 109, 143), lightest = Color(76, 88, 116))
	),

	MIDNIGHT(3, "Midnight",
		background = scale(darkest = Color(53, 61, 68), dark = Color(47, 54, 61), normal = Color(36, 41, 46), light = Color(30, 35, 39), lightest = Color(25, 28, 31)),
		font = scale(darkest = Color(255, 255, 255), dark = Color(255, 255, 255), normal = Color(235, 235, 235), light = Color(225, 225, 225), lightest = Color(215, 215, 215))
	),

	DARK_PURPLE(4, "Dark Purple",
		background = scale(darkest = Color(37, 12, 60), dark = Color(44, 14, 72), normal = Color(53, 24, 90), light = Color(60, 27, 101), lightest = Color(66, 30, 112)),
		font = scale(darkest = Color(255, 255, 255), dark = Color(234, 226, 252), normal = Color(194, 186, 212), light = Color(172, 161, 197), lightest = Color(150, 137, 181))
	),

	SEA(5, "Sea",
		background = scale(darkest = Color(218, 233, 255), dark = Color(203, 224, 255), normal = Color(190, 216, 238), light = Color(178, 209, 235), lightest = Color(166, 202, 232)),
		font = scale(darkest = Color(0, 0, 0), dark = Color(32, 32, 32), normal = Color(106, 106, 106), light = Color(143, 143, 143), lightest = Color(180, 180, 180))
	),

	SAKURA(6, "Sakura",
		background = scale(darkest = Color(255, 172, 156), dark = Color(255, 191, 178), normal = Color(255, 223, 226), light = Color(255, 246, 246), lightest = Color(255, 255, 255)),
		font = scale(darkest = Color(13, 13, 13), dark = Color(35, 35, 35), normal = Color(80, 80, 80), light = Color(103, 103, 103), lightest = Color(125, 125, 125))
	),

	CATPPUCCIN_MOCHA(7, "Catppuccin Mocha",
		background = scale(darkest = Color(58, 59, 80), dark = Color(49, 50, 68), normal = Color(30, 30, 46), light = Color(22, 22, 34), lightest = Color(14, 14, 21)),
		font = scale(darkest = Color(209, 217, 245), dark = Color(205, 214, 244), normal = Color(245, 194, 231), light = Color(244, 190, 229), lightest = Color(244, 185, 228))
	),

	CATPPUCCIN_LATTE(8, "Catppuccin Latte",
		background = scale(darkest = Color(225, 229, 236), dark = Color(230, 233, 239), normal = Color(239, 241, 245), light = Color(244, 245, 248), lightest = Color(248, 249, 251)),
		font = scale(darkest = Color(51, 53, 70), dark = Color(76, 79, 105), normal = Color(140, 143, 161), light = Color(173, 175, 188), lightest = Color(206, 207, 215))
	),

	BIRD(9, "Twoot twoot",
		background = scale(darkest = Color(27, 44, 57), dark = Color(25, 40, 52), normal = Color(20, 32, 43), light = Color(18, 28, 38), lightest = Color(16, 25, 33)),
		font = scale(darkest = Color(255, 255, 255), dark = Color(255, 255, 255), normal = Color(136, 153, 171), light = Color(85, 102, 120), lightest = Color(43, 52, 61))
	),

	CALIFORNIA(10, "California",
		background = scale(darkest = Color(33, 33, 38), dark = Color(22, 22, 25), normal = Color(0, 0, 0), light = Color(0, 0, 0), lightest = Color(0, 0, 0)),
		font = scale(darkest = Color(255, 255, 255), dark = Color(230, 230, 230), normal = Color(130, 130, 130), light = Color(80, 80, 80), lightest = Color(30, 30, 30))
	),

	LAVENDER(11, "Lavender",
		background = scale(darkest = Color(218, 219, 236), dark = Color(228, 229, 241), normal = Color(250, 250, 250), light = Color(255, 255, 255), lightest = Color(255, 255, 255)),
		font = scale(darkest = Color(45, 46, 65), dark = Color(72, 75, 105), normal = Color(147, 148, 165), light = Color(184, 184, 196), lightest = Color(221, 221, 226))
	),

	CAMELLIA(12, "Camellia",
		background = scale(darkest = Color(33, 35, 40), dark = Color(30, 31, 36), normal = Color(23, 24, 28), light = Color(20, 20, 24), lightest = Color(16, 17, 20)),
		font = scale(darkest = Color(255, 255, 255), dark = Color(228, 229, 231), normal = Color(250, 56, 103), light = Color(224, 6, 59), lightest = Color(149, 4, 39))
	),

	TERMINAL(13, "Terminal",
		background = scale(darkest = Color(4, 4, 4), dark = Color(7, 7, 7), normal = Color(12, 12, 12), light = Color(15, 15, 15), lightest = Color(17, 17, 17)),
		font = scale(darkest = Color(38, 110, 8), dark = Color(33, 96, 7), normal = Color(54, 73, 0), light = Color(43, 58, 0), lightest = Color(32, 43, 0))
	),

	NORD(14, "Nord",
		background = scale(darkest = Color(65, 73, 91), dark = Color(59, 66, 82), normal = Color(46, 52, 64), light = Color(40, 45, 55), lightest = Color(33, 37, 46)),
		font = scale(darkest = Color(246, 247, 250), dark = Color(236, 239, 244), normal = Color(216, 222, 233), light = Color(206, 214, 227), lightest = Color(196, 205, 222))
	),

	GRUVBOX(15, "Gruvbox Dark Med",
		background = scale(darkest = Color(69, 64, 62), dark = Color(60, 56, 54), normal = Color(40, 40, 40), light = Color(32, 32, 32), lightest = Color(23, 23, 23)),
		font = scale(darkest = Color(247, 240, 223), dark = Color(235, 219, 178), normal = Color(168, 153, 132), light = Color(143, 125, 101), lightest = Color(110, 96, 77))
	);
	// @formatter:on
	private val id: Int
	private val tname: String
	private val backgroundColors: Map<ColorType, Color>
	private val fontColors: Map<ColorType, Color>
	private val animation: SimpleAnimation = SimpleAnimation()

	constructor(id: Int, name: String, background: Map<ColorType, Color>, font: Map<ColorType, Color>) {
		this.id = id
		this.tname = name
		this.backgroundColors = background
		this.fontColors = font
	}


	fun getName(): String {
		return tname
	}

	fun getId(): Int {
		return id
	}

	fun getBackgroundColor(type: ColorType): Color {
		return backgroundColors.getValue(type)
	}

	fun getFontColor(type: ColorType): Color {
		return fontColors.getValue(type)
	}

	fun getBackgroundColor(type: ColorType, alpha: Int): Color {
		return applyAlpha(getBackgroundColor(type), alpha)
	}

	fun getFontColor(type: ColorType, alpha: Int): Color {
		return applyAlpha(getFontColor(type), alpha)
	}

	fun getAnimation(): SimpleAnimation {
		return animation
	}

	companion object {
		fun getThemeById(id: Int): Theme {
			for (t in entries) {
				if (t.id == id) {
					return t
				}
			}

			return LIGHT
		}
	}
}

private fun scale(darkest: Color, dark: Color, normal: Color, light: Color, lightest: Color): Map<ColorType, Color> {
	val colors = EnumMap<ColorType, Color>(ColorType::class.java)

	colors[ColorType.DARKEST] = darkest
	colors[ColorType.DARK] = dark
	colors[ColorType.NORMAL] = normal
	colors[ColorType.LIGHT] = light
	colors[ColorType.LIGHTEST] = lightest

	require(colors.size == ColorType.entries.size) { "scale() is missing a ColorType, add it here and in every theme" }

	return colors
}
