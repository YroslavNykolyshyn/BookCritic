package com.bc.api.utils

import android.content.Context
import android.net.Uri
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import kotlin.coroutines.cancellation.CancellationException

@Singleton
class CoverDownloader @Inject constructor(
    @ApplicationContext private val context: Context,
    private val client: OkHttpClient,
) {
    /** Returns a file:// Uri to a temp file, or null if the download failed. */
    suspend fun download(url: String): Uri? = withContext(Dispatchers.IO) {
        val file = File.createTempFile("cover_", ".jpg", context.cacheDir)
        try {
            val request = Request.Builder().url(url).build()
            val ok = client.newCall(request).execute().use { response ->
                val body = response.body
                if (!response.isSuccessful || body == null) {
                    false
                } else {
                    body.byteStream().use { input ->
                        file.outputStream().use { output -> input.copyTo(output) }
                    }
                    true
                }
            }
            if (ok) Uri.fromFile(file) else { file.delete(); null }
        } catch (e: CancellationException) {
            file.delete()
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to download cover", e)
            file.delete()
            null
        }
    }

    companion object {
        const val TAG = "CoverDownloader"
    }
}