package com.example.onlineshop.data.remote

import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Shared HTTP transport and local development addresses; feature APIs own their endpoints. */
class ApiClient {
    private val host = if (
        Build.FINGERPRINT.contains("generic", ignoreCase = true) ||
        Build.HARDWARE.contains("ranchu", ignoreCase = true) ||
        Build.HARDWARE.contains("goldfish", ignoreCase = true)
    ) "10.0.2.2" else "127.0.0.1"

    val identity = "http://$host:5171/api"
    val catalog = "http://$host:5210/api"
    val ordering = "http://$host:5199/api"

    suspend fun request(
        method: String, url: String, token: String? = null,
        body: JSONObject? = null, idempotencyKey: String? = null
    ): JSONObject = withContext(Dispatchers.IO) {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 10_000
            readTimeout = 15_000
            setRequestProperty("Accept", "application/json")
            if (token != null) setRequestProperty("Authorization", "Bearer $token")
            if (idempotencyKey != null) setRequestProperty("Idempotency-Key", idempotencyKey)
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
        }
        try {
            if (body != null) connection.outputStream.use {
                it.write(body.toString().toByteArray(Charsets.UTF_8))
            }
            val responseText =
                (if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
            val response =
                if (responseText.startsWith("{")) JSONObject(responseText) else JSONObject()
            if (connection.responseCode !in 200..299) {
                throw IllegalStateException(
                    response.optString("message")
                        .ifBlank { "Request failed (${connection.responseCode})" })
            }
            response
        } catch (error: IOException) {
            val service = when (connection.url.port) {
                5171 -> "Identity"
                5210 -> "Products"
                5199 -> "Ordering"
                else -> "Shop"
            }
            throw IllegalStateException(
                "Cannot connect to the $service API. Start the service and try again. For a USB phone, check the adb reverse setup.",
                error
            )
        } finally {
            connection.disconnect()
        }
    }
}
