package com.krivykh.animeapp.profile.data.download

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Environment
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.krivykh.animeapp.profile.domain.ResumeDownloadException
import com.krivykh.animeapp.profile.domain.ResumeDownloader
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import java.io.File

class DownloadManagerResumeDownloader(private val context: Context) : ResumeDownloader {

    private val downloadManager: DownloadManager by lazy {
        context.getSystemService(DownloadManager::class.java)
    }

    override suspend fun download(url: String): String {
        deletePreviousFile()
        val downloadId = enqueueAndAwait(buildRequest(url))
        return queryLocalUri(downloadId).let(::toContentUri)
    }

    private fun deletePreviousFile() {
        context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?.resolve(FILE_NAME)
            ?.delete()
    }

    private fun buildRequest(url: String): DownloadManager.Request =
        DownloadManager.Request(url.replaceFirst("http://", "https://").toUri())
            .setTitle("Резюме")
            .setDescription("Скачивание файла")
            .setMimeType("application/pdf")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI or DownloadManager.Request.NETWORK_MOBILE)
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, FILE_NAME)

    private suspend fun enqueueAndAwait(request: DownloadManager.Request): Long {
        val completedIds = Channel<Long>(Channel.UNLIMITED)
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                completedIds.trySend(intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, NO_ID))
            }
        }

        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
            ContextCompat.RECEIVER_EXPORTED
        )

        return try {
            val id = downloadManager.enqueue(request)
            completedIds.receiveAsFlow().first { it == id }
        } finally {
            context.unregisterReceiver(receiver)
            completedIds.close()
        }
    }

    private fun queryLocalUri(downloadId: Long): String {
        downloadManager.query(DownloadManager.Query().setFilterById(downloadId))?.use { cursor ->
            if (cursor.moveToFirst()) {
                val status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                val localUri = cursor.getString(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_LOCAL_URI))
                if (status == DownloadManager.STATUS_SUCCESSFUL && localUri != null) {
                    return localUri
                }
            }
        }
        throw ResumeDownloadException()
    }

    private fun toContentUri(localUri: String): String =
        FileProvider
            .getUriForFile(context, "${context.packageName}.provider", File(requireNotNull(localUri.toUri().path)))
            .toString()

    private companion object {
        const val FILE_NAME = "resume.pdf"
        const val NO_ID = -1L
    }
}
