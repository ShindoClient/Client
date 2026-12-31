package com.shindoclient.management.music.data

data class SpotifyAuthData(
	val accessToken: String,
	val refreshToken: String,
	val expiresAt: Long,
)
