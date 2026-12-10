package com.shindoclient.dsl

import com.shindoclient.animation.ColorAnimation
import java.awt.Color

fun ColorAnimation.reset(color: Color = Color(0, 0, 0, 0)) = setColor(color)
