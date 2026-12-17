package com.shindoclient.management.remote.download

import com.shindoclient.Shindo
import com.shindoclient.ShindoMeta
import com.shindoclient.management.remote.download.file.DownloadFile
import com.shindoclient.management.remote.download.file.DownloadZipFile
import com.shindoclient.utils.Multithreading
import com.shindoclient.utils.file.FileUtils
import com.shindoclient.utils.network.HttpUtils
import java.io.File

class DownloadManager {
	private var downloadFiles = ArrayList<DownloadFile>()
	private var downloaded = false

	init {
		val fileManager = Shindo.getInstance().getFileManager()
		Multithreading.runAsync { startDownloads() }
	}

	private fun startDownloads() {
		for (df in downloadFiles) {
			if (!df.outputDir.exists()) df.outputDir.mkdirs()
			when (df) {
				is DownloadZipFile -> {
					if (FileUtils.getDirectorySize(df.outputDir)!=df.unzippedSize) {
						val outputFile = File(df.outputDir, df.fileName)
						HttpUtils.downloadFile(df.url, outputFile)
						FileUtils.unzip(outputFile, df.outputDir)
						outputFile.delete()
					}
				}

				else -> {
					val outputFile = File(df.outputDir, df.fileName)
					if (outputFile.length() != df.size) HttpUtils.downloadFile(df.url, outputFile)
				}
			}
		}
		checkFiles()
	}

	private fun checkFiles() {
		for (df in downloadFiles) {
			when (df) {
				is DownloadZipFile -> {
					if (FileUtils.getDirectorySize(df.outputDir)!=df.unzippedSize) {
						startDownloads()
						return
					}
				}

				else -> {
					val outputFile = File(df.outputDir, df.fileName)
					if (outputFile.length()!=df.size) {
						startDownloads()
						return
					}
				}
			}
		}
		downloaded = true
	}

	fun add(downloadFile: DownloadFile) {
		downloadFiles.add(downloadFile)
	}

	fun isDownloaded(): Boolean = downloaded
}
