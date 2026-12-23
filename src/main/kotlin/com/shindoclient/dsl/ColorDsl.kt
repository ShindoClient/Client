package com.shindoclient.dsl

import com.shindoclient.animation.ColorAnimation
import com.shindoclient.management.color.Theme
import com.shindoclient.management.color.palette.ColorType
import java.awt.Color

fun ColorAnimation.reset(color: Color = Color(0, 0, 0, 0)) = setColor(color)

fun Theme.getBackgroundColors(): List<Color> =
	ColorType.entries.map { getBackgroundColor(it) }

fun Theme.getFontColors(): List<Color> =
	ColorType.entries.map { getFontColor(it) }