package com.shindoclient.management.music.cache

import com.shindoclient.management.music.data.SpotifyArtistData
import com.shindoclient.management.music.data.SpotifyTrackData
import java.util.concurrent.ConcurrentHashMap

class MusicCache {
	val tracks: MutableMap<String, List<SpotifyTrackData>> = ConcurrentHashMap()
	val artists: MutableMap<String, List<SpotifyArtistData>> = ConcurrentHashMap()

	fun clear() {
		tracks.clear()
		artists.clear()
	}
}