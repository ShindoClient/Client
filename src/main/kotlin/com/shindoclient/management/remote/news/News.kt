package com.shindoclient.management.remote.news

class News {
	private val title: String
	private val subTitle: String
	private val body: String

	constructor(title: String, subTitle: String, body: String) {
		this.title = title
		this.subTitle = subTitle
		this.body = body
	}

	fun getTitle(): String {
		return title
	}

	fun getSubTitle(): String {
		return subTitle
	}

	fun getBody(): String {
		return body
	}
}
