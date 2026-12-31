package com.tom.intentio.data.export

import android.content.Intent
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TrackingExportShareIntentTest {
    @Test
    fun chooserSharesJsonUriWithReadOnlyGrant() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val exportUri = Uri.parse(
            "content://${context.packageName}.fileprovider/tracking_exports/export.json"
        )

        val chooser = TrackingExportShareIntent.createChooser(context, exportUri)
        val sendIntent = chooser.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)

        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        assertNotNull(sendIntent)
        assertEquals(Intent.ACTION_SEND, sendIntent!!.action)
        assertEquals(TrackingExportShareIntent.MIME_TYPE, sendIntent.type)
        assertEquals(
            exportUri,
            sendIntent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        )
        assertEquals(exportUri, sendIntent.clipData?.getItemAt(0)?.uri)
        assertTrue(sendIntent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertFalse(sendIntent.flags and Intent.FLAG_GRANT_WRITE_URI_PERMISSION != 0)
    }
}
