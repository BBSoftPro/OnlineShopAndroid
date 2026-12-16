package com.example.onlineshop.data.remote

import com.example.onlineshop.domain.model.LoginResult
import org.json.JSONObject

class AuthenticationApi(private val client: ApiClient) {
    suspend fun login(userName: String, password: String): LoginResult {
        val body = JSONObject().put("userName", userName).put("password", password)
        val result = client.request("POST", "${client.identity}/auth/login", body = body)
            .getJSONObject("result")
        return result.toLoginResult()
    }

    suspend fun sendLoginOtp(token: String): String = sendOtp(token, "Login")

    suspend fun completeMfa(partialToken: String, ticketId: String, code: String): LoginResult {
        val verificationId = verifyOtp(partialToken, ticketId, code)
        val result = client.request(
            "POST", "${client.identity}/auth/login", partialToken,
            JSONObject().put("verificationId", verificationId)
        ).getJSONObject("result")
        return result.toLoginResult()
    }

    suspend fun logout(refreshToken: String) {
        client.request(
            "POST", "${client.identity}/auth/logout",
            body = JSONObject().put("refreshToken", refreshToken)
        )
    }

    private suspend fun sendOtp(token: String, type: String): String = client.request(
        "POST", "${client.identity}/auth/send-otp", token, JSONObject().put("type", type)
    ).getString("ticketId")

    private suspend fun verifyOtp(token: String, ticketId: String, code: String): String =
        client.request(
            "POST", "${client.identity}/auth/verify-otp", token,
            JSONObject().put("otpId", ticketId).put("code", code)
        ).getString("verificationId")
}

internal fun JSONObject.toLoginResult() = LoginResult(
    getString("accessToken"),
    if (isNull("refreshToken")) null else getString("refreshToken"),
    optBoolean("requiresMfa")
)
