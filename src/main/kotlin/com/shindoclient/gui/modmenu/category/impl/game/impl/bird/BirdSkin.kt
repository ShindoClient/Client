package com.shindoclient.gui.modmenu.category.impl.game.impl.bird

import net.minecraft.util.ResourceLocation

class BirdSkin {

	val id: String
	val displayName: String
	val birdUp: ResourceLocation
	val birdMid: ResourceLocation
	val birdDown: ResourceLocation
	val birdShadow: ResourceLocation
	val pipeCap: ResourceLocation
	val pipeBody: ResourceLocation
	val ground: ResourceLocation
	val background: ResourceLocation
	val playButton: ResourceLocation
	val exitButton: ResourceLocation
	val scoreCard: ResourceLocation
	val highScoreStar: ResourceLocation
	val highScoreStarBlank: ResourceLocation
	val title: ResourceLocation

	constructor(id: String, displayName: String, birdUp: ResourceLocation, birdMid: ResourceLocation, birdDown: ResourceLocation, birdShadow: ResourceLocation, pipeCap: ResourceLocation, pipeBody: ResourceLocation, ground: ResourceLocation, background: ResourceLocation, playButton: ResourceLocation, exitButton: ResourceLocation, scoreCard: ResourceLocation, highScoreStar: ResourceLocation, highScoreStarBlank: ResourceLocation, title: ResourceLocation) {
		this.id = id
		this.displayName = displayName
		this.birdUp = birdUp
		this.birdMid = birdMid
		this.birdDown = birdDown
		this.birdShadow = birdShadow
		this.pipeCap = pipeCap
		this.pipeBody = pipeBody
		this.ground = ground
		this.background = background
		this.playButton = playButton
		this.exitButton = exitButton
		this.scoreCard = scoreCard
		this.highScoreStar = highScoreStar
		this.highScoreStarBlank = highScoreStarBlank
		this.title = title
	}



	fun withBirdSprites(id: String, displayName: String, birdUp: ResourceLocation, birdMid: ResourceLocation, birdDown: ResourceLocation, birdShadow: ResourceLocation): BirdSkin {
		return BirdSkin(id, displayName, birdUp, birdMid, birdDown, if (birdShadow != null) birdShadow else this.birdShadow, pipeCap, pipeBody, ground, background, playButton, exitButton, scoreCard, highScoreStar, highScoreStarBlank, title)
	}

	fun getBirdFrame(frameIndex: Int): ResourceLocation? {
		val idx = ((frameIndex % 3) + 3) % 3
		return if (idx == 0) birdUp else (if (idx == 1) birdMid else birdDown)
	}

	companion object {
		val DEFAULT: BirdSkin = fromFolder("default", "Default", "shindo/games/bird")
		fun fromFolder(id: String, displayName: String, basePath: String): BirdSkin {
			val dir = if (basePath.endsWith("/")) basePath else ("$basePath/")
			return BirdSkin(id, displayName, ResourceLocation(dir + "bird_up.png"), ResourceLocation(dir + "bird_mid.png"), ResourceLocation(dir + "bird_down.png"), ResourceLocation(dir + "shadow_bird.png"), ResourceLocation(dir + "pipe_cap.png"), ResourceLocation(dir + "pipe_body.png"), ResourceLocation(dir + "ground.png"), ResourceLocation(dir + "background.png"), ResourceLocation(dir + "play_button.png"), ResourceLocation(dir + "exit_button.png"), ResourceLocation(dir + "rectangle_background.png"), ResourceLocation(dir + "high_score_star_text.png"), ResourceLocation(dir + "high_score_star_blank.png"), ResourceLocation(dir + "title.png"))
		}


	}
}