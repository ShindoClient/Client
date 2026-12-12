package com.shindoclient.types

class CircQueue<T> {
	private val arr: Array<out T>
	private var head = 0
	private var size = 0

	@SafeVarargs
	constructor(vararg arr: T) {
		this.arr = arr
		this.size = arr.size
	}

	fun peek(): T {
		return arr[head]
	}

	fun poll(): T {
		val vl = arr[head]
		head = (head + 1) % size
		return vl
	}
}
