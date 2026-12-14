package com.example.onlineshop

import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.math.BigDecimal
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

data class Product(
    val id: Int,
    val name: String,
    val price: String,
    val stock: Int,
    val sku: String
)

data class CartLine(val product: Product, val quantity: Int)
data class ShopOrder(val id: Int, val total: String, val status: String, val date: String)
data class LoginResult(val token: String, val refreshToken: String?, val requiresMfa: Boolean)

class ShopApi {
    private val host = if (
        Build.FINGERPRINT.contains("generic", ignoreCase = true) ||
        Build.HARDWARE.contains("ranchu", ignoreCase = true) ||
        Build.HARDWARE.contains("goldfish", ignoreCase = true)
    ) "10.0.2.2" else "127.0.0.1"
    private val identity = "http://$host:5171/api"
    private val catalog = "http://$host:5210/api"
    private val ordering = "http://$host:5199/api"

    private suspend fun request(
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
                it.write(
                    body.toString().toByteArray(Charsets.UTF_8)
                )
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

    suspend fun login(userName: String, password: String): LoginResult {
        val body = JSONObject().put("userName", userName).put("password", password)
        val result = request("POST", "$identity/auth/login", body = body).getJSONObject("result")
        return LoginResult(
            result.getString("accessToken"),
            if (result.isNull("refreshToken")) null else result.getString("refreshToken"),
            result.optBoolean("requiresMfa")
        )
    }

    suspend fun sendOtp(partialToken: String, type: String = "Login"): String {
        val response =
            request("POST", "$identity/auth/send-otp", partialToken, JSONObject().put("type", type))
        return response.getString("ticketId")
    }

    suspend fun verifyOtp(token: String, ticketId: String, code: String): String {
        val response = request(
            "POST", "$identity/auth/verify-otp", token,
            JSONObject().put("otpId", ticketId).put("code", code)
        )
        return response.getString("verificationId")
    }

    suspend fun mfaStatus(token: String): Boolean =
        request("GET", "$identity/account/mfa-status", token)
            .getJSONObject("result").getBoolean("isTwoFactorEnabled")

    suspend fun setMfaStatus(token: String, enable: Boolean, verificationId: String): Boolean =
        request(
            "POST", "$identity/account/mfa-status", token,
            JSONObject().put("enable", enable).put("verificationId", verificationId)
        )
            .getJSONObject("result").getBoolean("isTwoFactorEnabled")

    suspend fun completeMfa(partialToken: String, ticketId: String, code: String): LoginResult {
        val verificationId = verifyOtp(partialToken, ticketId, code)
        val result = request(
            "POST", "$identity/auth/login", partialToken,
            JSONObject().put("verificationId", verificationId)
        ).getJSONObject("result")
        return LoginResult(
            result.getString("accessToken"),
            if (result.isNull("refreshToken")) null else result.getString("refreshToken"),
            result.optBoolean("requiresMfa")
        )
    }

    suspend fun products(token: String): List<Product> {
        val items = request("GET", "$catalog/products?page=1&pageSize=100", token)
            .getJSONObject("result").getJSONArray("products")
        return (0 until items.length()).map { index ->
            val item = items.getJSONObject(index)
            Product(
                item.getInt("id"), item.getString("name"), item.getString("price"),
                item.getInt("stockQuantity"), item.optString("sku")
            )
        }
    }

    suspend fun cart(token: String): List<Pair<Int, Int>> {
        val items = request("GET", "$ordering/cart", token).getJSONArray("result")
        return (0 until items.length()).map { index ->
            val item = items.getJSONObject(index)
            item.getInt("productId") to item.getInt("quantity")
        }
    }

    suspend fun replaceCart(token: String, lines: List<CartLine>) {
        val items = JSONArray()
        lines.forEach { line ->
            items.put(
                JSONObject().put("productId", line.product.id).put("quantity", line.quantity)
            )
        }
        request("PUT", "$ordering/cart", token, JSONObject().put("items", items))
    }

    suspend fun orders(token: String): List<ShopOrder> {
        val items = request(
            "GET",
            "$ordering/orders?pageNumber=1&pageSize=100",
            token
        ).getJSONArray("result")
        return (0 until items.length()).map { index ->
            val item = items.getJSONObject(index)
            ShopOrder(
                item.getInt("id"), item.getString("totalPrice"),
                item.getString("status"), item.optString("orderDate")
            )
        }
    }

    suspend fun createOrder(token: String, lines: List<CartLine>) {
        val items = JSONArray()
        lines.forEach { line ->
            items.put(
                JSONObject()
                    .put("productId", line.product.id)
                    .put("quantity", line.quantity)
                    .put("price", BigDecimal(line.product.price))
            )
        }
        request(
            "POST", "$ordering/orders/create-order", token,
            JSONObject().put("items", items), UUID.randomUUID().toString()
        )
    }

    suspend fun cancelOrder(token: String, id: Int) {
        request("POST", "$ordering/orders/$id/cancel", token)
    }

    suspend fun logout(refreshToken: String) {
        request(
            "POST",
            "$identity/auth/logout",
            body = JSONObject().put("refreshToken", refreshToken)
        )
    }
}
