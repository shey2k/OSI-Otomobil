
package com.osi.otomobil

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest

object CarPhotos {

    private const val TAG = "OSI_CAR_PHOTOS"
    private const val REQUEST_INTERVAL = 10_000L
    private const val RETRY_WAIT = 60_000L

    private var appContext: Context? = null
    private val requestMutex = Mutex()
    private var lastRequestTime = 0L

    fun initialize(context: Context) {
        appContext = context.applicationContext
    }

    suspend fun findPhoto(
        brand: String,
        model: String
    ): String? = withContext(Dispatchers.IO) {

        val context = appContext
        if (context == null) {
            Log.e(TAG, "CarPhotos.initialize çağrılmamış.")
            return@withContext null
        }

        val cacheDirectory = File(context.filesDir, "car_photo_cache")

        if (!cacheDirectory.exists()) {
            cacheDirectory.mkdirs()
        }

        val cacheFile = File(
            cacheDirectory,
            createCacheName("$brand|$model") + ".img"
        )

        if (cacheFile.exists() && cacheFile.length() > 0) {
            Log.d(TAG, "Önbellekten yüklendi: $brand $model")
            return@withContext cacheFile.absolutePath
        }

        requestMutex.withLock {

            if (cacheFile.exists() && cacheFile.length() > 0) {
                return@withLock cacheFile.absolutePath
            }

            val elapsed = System.currentTimeMillis() - lastRequestTime
            val remaining = REQUEST_INTERVAL - elapsed

            if (remaining > 0) {
                Log.d(TAG, "İstek için ${remaining / 1000} saniye bekleniyor.")
                delay(remaining)
            }

            val searchText = "$brand $model car"

            var imageUrl = requestPhotoUrl(searchText)

            if (imageUrl == null) {
                Log.w(TAG, "İlk arama başarısız. 60 saniye sonra tekrar denenecek.")
                delay(RETRY_WAIT)
                imageUrl = requestPhotoUrl(searchText)
            }

            if (imageUrl.isNullOrBlank()) {
                Log.e(TAG, "Fotoğraf bulunamadı: $searchText")
                return@withLock null
            }

            val downloaded = downloadImage(imageUrl, cacheFile)

            if (downloaded) {
                Log.d(TAG, "Fotoğraf indirildi: $brand $model")
                return@withLock cacheFile.absolutePath
            }

            null
        }
    }

    private suspend fun requestPhotoUrl(
        searchText: String
    ): String? = withContext(Dispatchers.IO) {

        var connection: HttpURLConnection? = null

        try {
            val encodedSearch = URLEncoder.encode(searchText, "UTF-8")

            val apiUrl =
                "https://commons.wikimedia.org/w/api.php" +
                        "?action=query" +
                        "&generator=search" +
                        "&gsrsearch=$encodedSearch" +
                        "&gsrnamespace=6" +
                        "&gsrlimit=20" +
                        "&prop=imageinfo" +
                        "&iiprop=url" +
                        "&iiurlwidth=900" +
                        "&format=json"

            Log.d(TAG, "Aranıyor: $searchText")

            connection = URL(apiUrl).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.setRequestProperty(
                "User-Agent",
                "OSI-Otomobil-App/1.0 (Android)"
            )

            lastRequestTime = System.currentTimeMillis()

            val responseCode = connection.responseCode
            Log.d(TAG, "HTTP kodu: $responseCode")

            if (responseCode != HttpURLConnection.HTTP_OK) {
                val errorText = connection.errorStream
                    ?.bufferedReader()
                    ?.use { it.readText() }

                Log.e(TAG, "Sunucu hatası: $errorText")
                return@withContext null
            }

            val response = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            val json = JSONObject(response)

            val pages = json.optJSONObject("query")
                ?.optJSONObject("pages")
                ?: return@withContext null

            val pageKeys = pages.keys()

            while (pageKeys.hasNext()) {
                val page = pages.optJSONObject(pageKeys.next())
                    ?: continue

                val title = page.optString("title", "")

                val validImage =
                    title.endsWith(".jpg", true) ||
                            title.endsWith(".jpeg", true) ||
                            title.endsWith(".png", true) ||
                            title.endsWith(".webp", true)

                if (!validImage) continue

                val imageInfo = page.optJSONArray("imageinfo")
                    ?.optJSONObject(0)
                    ?: continue

                val imageUrl = imageInfo.optString(
                    "thumburl",
                    imageInfo.optString("url", "")
                )

                if (imageUrl.startsWith("https://")) {
                    Log.d(TAG, "Fotoğraf bulundu: $title")
                    return@withContext imageUrl
                }
            }

            null

        } catch (e: Exception) {
            Log.e(TAG, "Arama hatası", e)
            null
        } finally {
            connection?.disconnect()
        }
    }

    private suspend fun downloadImage(
        imageUrl: String,
        destination: File
    ): Boolean = withContext(Dispatchers.IO) {

        var connection: HttpURLConnection? = null
        val temporaryFile = File(
            destination.parentFile,
            destination.name + ".part"
        )

        try {
            connection = URL(imageUrl).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 15000
            connection.readTimeout = 20000
            connection.setRequestProperty(
                "User-Agent",
                "OSI-Otomobil-App/1.0 (Android)"
            )

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                Log.e(TAG, "Fotoğraf indirme hatası: ${connection.responseCode}")
                return@withContext false
            }

            connection.inputStream.use { input ->
                temporaryFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            if (temporaryFile.length() <= 0) {
                temporaryFile.delete()
                return@withContext false
            }

            if (destination.exists()) {
                destination.delete()
            }

            val renamed = temporaryFile.renameTo(destination)

            if (!renamed) {
                temporaryFile.copyTo(destination, overwrite = true)
                temporaryFile.delete()
            }

            destination.exists() && destination.length() > 0

        } catch (e: Exception) {
            Log.e(TAG, "Fotoğraf indirme hatası", e)
            temporaryFile.delete()
            false
        } finally {
            connection?.disconnect()
        }
    }

    private fun createCacheName(value: String): String {
        val bytes = MessageDigest
            .getInstance("SHA-256")
            .digest(value.toByteArray())

        return bytes.joinToString("") {
            "%02x".format(it)
        }
    }
}
