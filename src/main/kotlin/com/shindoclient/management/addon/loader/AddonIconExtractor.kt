package com.shindoclient.management.addon.loader

import java.io.DataInputStream
import java.io.File
import java.util.jar.JarFile

object AddonIconExtractor {
	private const val MAX_BYTES = 1024 * 1024
	private const val MAX_SIZE = 1024
	private const val PNG_SIGNATURE = -0x76AFB1B8F2F5E5F6L

	fun extract(jar: File, manifest: AddonManifest, cacheDir: File): File? {
		val path = manifest.icon ?: return null

		JarFile(jar).use { file ->
			val entry = requireNotNull(file.getJarEntry(path)) { "icon '$path' not found in the jar" }
			val bytes = file.getInputStream(entry).use { input ->
				val buffer = ByteArray(MAX_BYTES + 1)
				var length = 0
				while (length < buffer.size) {
					val read = input.read(buffer, length, buffer.size - length)
					if (read < 0) break
					length += read
				}
				require(length <= MAX_BYTES) { "icon is larger than 1 MB" }
				buffer.copyOf(length)
			}

			checkPng(bytes)
			cacheDir.mkdirs()
			return File(cacheDir, "${manifest.id}.png").apply { writeBytes(bytes) }
		}
	}

	private fun checkPng(bytes: ByteArray) {
		require(bytes.size >= 24) { "icon is not a PNG" }
		val header = DataInputStream(bytes.inputStream())
		require(header.readLong() == PNG_SIGNATURE) { "icon is not a PNG" }
		header.readLong() // IHDR length and type
		require(header.readInt() in 1..MAX_SIZE && header.readInt() in 1..MAX_SIZE) { "icon must be at most ${MAX_SIZE}x$MAX_SIZE" }
	}
}
