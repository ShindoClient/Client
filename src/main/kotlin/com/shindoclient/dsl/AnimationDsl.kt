package com.shindoclient.dsl

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.utils.buffer.ScreenAnimation


fun SimpleAnimation.setValue(value: Number) = setValue(value.toFloat())

fun SimpleAnimation.getValueI(): Int = value.toInt()

fun SimpleAnimation.setAnimation(
	value: Number,
	speed: Number,
) = setAnimation(value.toFloat(), speed.toDouble())

fun ScreenAnimation.wrap(
	glRender: Runnable?,
	task: Runnable,
	x: Number,
	y: Number,
	width: Number,
	height: Number,
	animationProgress: Float,
	alphaProgress: Float,
	stencil: Boolean,
	blurStrength: Float
) = wrap(glRender, task, x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), animationProgress, alphaProgress, stencil, blurStrength)

fun ScreenAnimation.wrap(
	task: Runnable,
	x: Number,
	y: Number,
	width: Number,
	height: Number,
	animationProgress: Float,
	alphaProgress: Float,
	stencil: Boolean,
) = wrap(
	null,
	task,
	x.toFloat(),
	y.toFloat(),
	width.toFloat(),
	height.toFloat(),
	animationProgress,
	alphaProgress,
	stencil,
)

fun ScreenAnimation.wrap(
	task: Runnable,
	x: Number,
	y: Number,
	width: Number,
	height: Number,
	animationProgress: Float,
	alphaProgress: Float,
) = wrap(
	null,
	task,
	x.toFloat(),
	y.toFloat(),
	width.toFloat(),
	height.toFloat(),
	animationProgress,
	alphaProgress,
	false,
)

fun ScreenAnimation.wrap(
	task: Runnable,
	x: Number,
	y: Number,
	width: Number,
	height: Number,
	progress: Float,
) = wrap(null, task, x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), progress, progress, false)
