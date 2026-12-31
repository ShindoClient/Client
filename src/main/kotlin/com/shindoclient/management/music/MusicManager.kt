package com.shindoclient.management.music

import com.adamratzman.spotify.SpotifyApiOptions
import com.adamratzman.spotify.SpotifyClientApi
import com.adamratzman.spotify.SpotifyScope
import com.adamratzman.spotify.getSpotifyAuthorizationState
import com.adamratzman.spotify.getSpotifyPkceCodeChallenge
import com.adamratzman.spotify.getSpotifyPkceCodeVerifier
import com.adamratzman.spotify.models.Token
import com.adamratzman.spotify.models.Track
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.shindoclient.Shindo
import com.shindoclient.ShindoMeta
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.music.cache.MusicCache
import com.shindoclient.management.music.data.SpotifyArtistData
import com.shindoclient.management.music.data.SpotifyAuthData
import com.shindoclient.management.music.data.SpotifyTrackData
import com.shindoclient.utils.Multithreading.runAsync
import kotlinx.coroutines.runBlocking
import java.awt.Desktop
import java.io.File
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import com.sun.net.httpserver.HttpServer

class MusicManager {
	private val gson = GsonBuilder().create()
	private val cache = MusicCache()
	private val tokenFile = File(Shindo.getInstance().getFileManager().getCacheDir(), "spotify.json")
	@Volatile private var auth: SpotifyAuthData? = readAuth()
	@Volatile private var spotifyApi: SpotifyClientApi? = null
	@Volatile private var status = if (auth == null) SpotifyConnectionStatus.DISCONNECTED else SpotifyConnectionStatus.CONNECTED
	@Volatile private var lastError: String? = null

	fun getStatus(): SpotifyConnectionStatus = status
	fun getLastError(): String? = lastError
	fun getCache(): MusicCache = cache

	fun connect() {
		if (status == SpotifyConnectionStatus.AUTHORIZING) return
		status = SpotifyConnectionStatus.AUTHORIZING
		lastError = null
		runAsync {
			try {
				val verifier = getSpotifyPkceCodeVerifier()
				val state = getSpotifyAuthorizationState()
				val challenge = getSpotifyPkceCodeChallenge(verifier)
				val authorizationUrl = requestAuthorizationUrl(state, challenge)
				val callback = awaitBrowserCallback(state, authorizationUrl)
				val token = exchangeCode(callback.first, verifier)
				auth = token
				writeAuth(token)
				spotifyApi = createApi(token)
				status = SpotifyConnectionStatus.CONNECTED
			} catch (error: Exception) {
				lastError = error.message ?: "Spotify authentication failed"
				status = SpotifyConnectionStatus.ERROR
				ShindoLogger.error("Spotify authentication failed", error)
			}
		}
	}

	fun disconnect() {
		auth = null
		spotifyApi = null
		status = SpotifyConnectionStatus.DISCONNECTED
		lastError = null
		tokenFile.delete()
		cache.clear()
	}

	fun searchTracks(query: String, onComplete: (List<SpotifyTrackData>) -> Unit = {}) {
		if (query.isBlank() || status != SpotifyConnectionStatus.CONNECTED) return
		cache.tracks[query.trim().lowercase()]?.let { onComplete(it); return }
		runAsync {
			try {
				val result = runBlocking { getApi().search.searchTrack(query, limit = 20).items.map(::SpotifyTrackData) }
				cache.tracks[query.trim().lowercase()] = result
				onComplete(result)
			} catch (error: Exception) {
				lastError = error.message ?: "Spotify search failed"
				ShindoLogger.error("Spotify track search failed", error)
			}
		}
	}

	fun searchArtists(query: String, onComplete: (List<SpotifyArtistData>) -> Unit = {}) {
		if (query.isBlank() || status != SpotifyConnectionStatus.CONNECTED) return
		cache.artists[query.trim().lowercase()]?.let { onComplete(it); return }
		runAsync {
			try {
				val result = runBlocking { getApi().search.searchArtist(query, limit = 20).items.map(::SpotifyArtistData) }
				cache.artists[query.trim().lowercase()] = result
				onComplete(result)
			} catch (error: Exception) {
				lastError = error.message ?: "Spotify search failed"
				ShindoLogger.error("Spotify artist search failed", error)
			}
		}
	}

	private fun getApi(): SpotifyClientApi {
		spotifyApi?.let { return it }
		val saved = auth ?: error("Spotify is not connected")
		val api = createApi(saved)
		spotifyApi = api
		return api
	}

	private fun createApi(data: SpotifyAuthData): SpotifyClientApi {
		val token = Token.restore(data.accessToken, data.expiresAt, data.refreshToken, listOf(SpotifyScope.UserReadPlaybackState, SpotifyScope.UserReadCurrentlyPlaying))
		return SpotifyClientApi(null, null, token, SpotifyApiOptions(
			automaticRefresh = true,
			requiredScopes = listOf(SpotifyScope.UserReadPlaybackState, SpotifyScope.UserReadCurrentlyPlaying),
			refreshTokenProducer = { refreshToken(auth?.refreshToken ?: data.refreshToken) },
		))
	}

	private fun refreshToken(refreshToken: String): Token = runBlocking {
		val response = postJson("${ShindoMeta.API}/api/spotify/refresh", "{\"refreshToken\":${gson.toJson(refreshToken)}}")
		(val accessToken, val refreshToken1 = refreshToken, val expiresIn) = gson.fromJson(response, TokenResponse::class.java)
		val updated = SpotifyAuthData(accessToken, refreshToken1.ifBlank { refreshToken }, System.currentTimeMillis() + expiresIn * 1000L)
		auth = updated
		writeAuth(updated)
		Token.restore(updated.accessToken, updated.expiresAt, updated.refreshToken, listOf(SpotifyScope.UserReadPlaybackState, SpotifyScope.UserReadCurrentlyPlaying))
	}

	private fun requestAuthorizationUrl(state: String, challenge: String): String {
		val url = URL("${ShindoMeta.API}/api/spotify/authorize?state=${encode(state)}&code_challenge=${encode(challenge)}")
		val connection = url.openConnection() as HttpURLConnection
		connection.connectTimeout = 10_000
		connection.readTimeout = 10_000
		connection.requestMethod = "GET"
		try {
			check(connection.responseCode in 200..299) { "CDN authorization endpoint returned ${connection.responseCode}" }
			return gson.fromJson(connection.inputStream.bufferedReader().use { it.readText() }, AuthorizationResponse::class.java).authorizationUrl
		} finally { connection.disconnect() }
	}

	private fun awaitBrowserCallback(expectedState: String, authorizationUrl: String): Pair<String, String> {
		val server = HttpServer.create(InetSocketAddress("127.0.0.1", CALLBACK_PORT), 0)
		val latch = CountDownLatch(1)
		var result: Pair<String, String>? = null
		var failure: String? = null
		server.createContext("/callback") { exchange ->
			val params = parseQuery(exchange.requestURI.rawQuery.orEmpty())
			val returnedState = params["state"]
			val code = params["code"]
			if (returnedState != expectedState) failure = "Spotify callback state did not match"
			else if (params.containsKey("error")) failure = "Spotify denied authorization"
			else if (code.isNullOrBlank()) failure = "Spotify callback did not include an authorization code"
			else result = code to expectedState
			val message = if (failure == null) "Spotify connected. You can close this browser window." else "Spotify connection failed. Return to the client and try again."
			val body = "<!doctype html><meta charset=\"utf-8\"><title>Spotify</title><p>$message</p>".toByteArray(StandardCharsets.UTF_8)
			exchange.responseHeaders.add("Content-Type", "text/html; charset=utf-8")
			exchange.sendResponseHeaders(200, body.size.toLong())
			exchange.responseBody.use { it.write(body) }
			latch.countDown()
		}
		server.executor = null
		server.start()
		try {
			Desktop.getDesktop().browse(URL(authorizationUrl).toURI())
			check(latch.await(3, TimeUnit.MINUTES)) { "Spotify authorization timed out" }
			check(failure == null) { failure ?: "Spotify authorization failed" }
			return result ?: error("Spotify callback was empty")
		} finally { server.stop(0) }
	}

	private fun exchangeCode(code: String, verifier: String): SpotifyAuthData {
		val body = "{\"code\":${gson.toJson(code)},\"codeVerifier\":${gson.toJson(verifier)}}"
		val response = postJson("${ShindoMeta.API}/api/spotify/token", body)
		(val accessToken, val refreshToken, val expiresIn) = gson.fromJson(response, TokenResponse::class.java)
		return SpotifyAuthData(accessToken, refreshToken, System.currentTimeMillis() + expiresIn * 1000L)
	}

	private fun postJson(url: String, body: String): String {
		val connection = URL(url).openConnection() as HttpURLConnection
		connection.connectTimeout = 10_000
		connection.readTimeout = 15_000
		connection.requestMethod = "POST"
		connection.doOutput = true
		connection.setRequestProperty("Content-Type", "application/json")
		try {
			connection.outputStream.use { it.write(body.toByteArray(StandardCharsets.UTF_8)) }
			check(connection.responseCode in 200..299) { "CDN token endpoint returned ${connection.responseCode}" }
			return connection.inputStream.bufferedReader().use { it.readText() }
		} finally { connection.disconnect() }
	}

	private fun readAuth(): SpotifyAuthData? = try {
		if (!tokenFile.isFile) null else gson.fromJson(tokenFile.readText(), SpotifyAuthData::class.java)
	} catch (_: Exception) { null }

	private fun writeAuth(data: SpotifyAuthData) {
		tokenFile.writeText(gson.toJson(data))
	}

	private fun parseQuery(query: String): Map<String, String> = query.split('&').mapNotNull {
		val parts = it.split('=', limit = 2)
		if (parts.size == 2) java.net.URLDecoder.decode(parts[0], "UTF-8") to java.net.URLDecoder.decode(parts[1], "UTF-8") else null
	}.toMap()

	private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")

	private data class AuthorizationResponse(val authorizationUrl: String = "")
	private data class TokenResponse(val accessToken: String = "", val refreshToken: String = "", val expiresIn: Long = 3600)

	companion object { private const val CALLBACK_PORT = 8888 }
}
