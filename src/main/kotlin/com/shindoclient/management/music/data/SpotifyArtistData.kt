package com.shindoclient.management.music.data

import com.adamratzman.spotify.models.Artist

data class SpotifyArtistData(
	val id: String,
	val name: String,
	val imageUrl: String?,
	val popularity: Int,
) {
	constructor(artist: Artist) : this(
		artist.id,
		artist.name.orEmpty(),
		artist.images?.firstOrNull()?.url,
		artist.popularity.toInt().coerceAtLeast(0),
	)
}