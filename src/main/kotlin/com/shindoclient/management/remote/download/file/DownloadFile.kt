package com.shindoclient.management.remote.download.file

import java.io.File

open class DownloadFile(
	val url: String,
	val fileName: String,
	val outputDir: File,
	val size: Long,
)
