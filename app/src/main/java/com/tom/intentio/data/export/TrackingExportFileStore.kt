package com.tom.intentio.data.export

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException

class TrackingExportFileStore(context: Context) {
    private val appContext = context.applicationContext

    fun writeExport(json: String): Uri {
        val exportDirectory = File(appContext.cacheDir, EXPORT_DIRECTORY)
        if (!exportDirectory.isDirectory && !exportDirectory.mkdirs()) {
            throw IOException("Unable to create export cache directory")
        }

        val exportFile = File.createTempFile(FILE_PREFIX, FILE_SUFFIX, exportDirectory)
        return try {
            exportFile.writeText(json, Charsets.UTF_8)
            FileProvider.getUriForFile(
                appContext,
                "${appContext.packageName}.fileprovider",
                exportFile
            )
        } catch (exception: Exception) {
            exportFile.delete()
            throw exception
        }
    }

    private companion object {
        const val EXPORT_DIRECTORY = "tracking-exports"
        const val FILE_PREFIX = "intentio-export-"
        const val FILE_SUFFIX = ".json"
    }
}
