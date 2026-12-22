package com.shindoclient.dsl

fun <T> T.equals(vararg values: T): Boolean {
	return values.any { this == it }
}

fun List<String>.longestString(): String? =
	maxByOrNull { it.length }