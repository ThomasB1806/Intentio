package com.tom.intentio.data.export

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.tom.intentio.R

object TrackingExportShareIntent {
    const val MIME_TYPE = "application/json"

    fun createChooser(context: Context, exportUri: Uri): Intent {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = MIME_TYPE
            putExtra(Intent.EXTRA_STREAM, exportUri)
            clipData = ClipData.newUri(
                context.contentResolver,
                context.getString(R.string.share_tracking_data),
                exportUri
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, context.getString(R.string.share_tracking_data))
    }
}
