package com.shindoclient.management.mods.impl.minimap

class ChunkTile {
	private val chunkX: Int
	private val chunkZ: Int
	private val offset: Int

	constructor(chunkX: Int, chunkZ: Int, offset: Int) {
		this.chunkX = chunkX
		this.chunkZ = chunkZ
		this.offset = offset
	}

	fun getChunkX(): Int {
		return this.chunkX
	}

	fun getChunkZ(): Int {
		return this.chunkZ
	}

	fun getOffset(): Int {
		return this.offset
	}
}
