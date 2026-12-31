package com.tom.intentio.data.export

import android.content.Context
import android.content.Intent
import com.tom.intentio.data.TrackingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun interface TrackingDataSharer {
    suspend fun share()
}

class AndroidTrackingDataSharer(
    private val context: Context,
    private val repository: TrackingRepository,
    private val launchChooser: (Intent) -> Unit = { context.startActivity(it) }
) : TrackingDataSharer {
    private val fileStore = TrackingExportFileStore(context)

    override suspend fun share() {
        val snapshot = repository.exportSnapshot()
        val json = withContext(Dispatchers.Default) {
            TrackingExportJson.serialize(snapshot)
        }
        val exportUri = withContext(Dispatchers.IO) {
            fileStore.writeExport(json)
        }
        launchChooser(TrackingExportShareIntent.createChooser(context, exportUri))
    }
}
