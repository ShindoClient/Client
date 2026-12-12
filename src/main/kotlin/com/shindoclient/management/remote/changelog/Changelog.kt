package com.shindoclient.management.remote.changelog

class Changelog {
	private val text: String
	private val type: ChangelogType

	constructor(text: String, type: ChangelogType) {
		this.text = text
		this.type = type
	}

	fun getText(): String {
		return text
	}

	fun getType(): ChangelogType {
		return type
	}
}
