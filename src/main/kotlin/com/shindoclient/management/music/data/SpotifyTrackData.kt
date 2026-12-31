package com.shindoclient.management.music.data

import com.adamratzman.spotify.models.Track

data class SpotifyTrackData(
	val id: String,
	val name: String,
	val artists: List<String>,
	val album: String,
	val imageUrl: String?,
	val durationMs: Long,
	val uri: String,
) {
	constructor(track: Track) : this(
		track.id,
		track.name,
		track.artists.mapNotNull { it.name },
		track.album.name,
		track.album.images?.firstOrNull()?.url,
		track.durationMs.toLong(),
		track.uri.uri,
	)
}