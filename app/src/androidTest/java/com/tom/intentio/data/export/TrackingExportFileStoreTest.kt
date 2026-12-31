package com.tom.intentio.data.export

import androidx.core.content.FileProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TrackingExportFileStoreTest {
    @Test
    fun writesUtf8ExportToReadableCacheContentUri() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val content = "{\"name\":\"Ernährung\"}"
        val uri = TrackingExportFileStore(context).writeExport(content)

        assertEquals("content", uri.scheme)
        assertEquals("${context.packageName}.fileprovider", uri.authority)
        assertTrue(uri.path.orEmpty().contains("/tracking_exports/intentio-export-"))
        val sharedContent = context.contentResolver.openInputStream(uri)
            ?.bufferedReader(Charsets.UTF_8)
            ?.use { it.readText() }
        assertEquals(content, sharedContent)

        val fileName = uri.lastPathSegment!!.substringAfterLast('/')
        File(File(context.cacheDir, "tracking-exports"), fileName).delete()
    }

    @Test
    fun providerRejectsFilesOutsideExportDirectory() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val outsideFile = File(context.cacheDir, "not-an-export.json")
        outsideFile.writeText("{}")
        var rejected = false

        try {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outsideFile
            )
        } catch (_: IllegalArgumentException) {
            rejected = true
        } finally {
            outsideFile.delete()
        }

        assertTrue(rejected)
    }
}
