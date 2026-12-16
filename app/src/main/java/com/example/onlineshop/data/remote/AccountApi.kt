package com.example.onlineshop.data.remote

import org.json.JSONObject

class AccountApi(private val client: ApiClient) {
    suspend fun mfaStatus(token: String): Boolean =
        client.request("GET", "${client.identity}/account/mfa-status", token)
            .getJSONObject("result").getBoolean("isTwoFactorEnabled")

    suspend fun sendSettingsOtp(token: String): String = client.request(
        "POST", "${client.identity}/auth/send-otp", token, JSONObject().put("type", "ProfileUpdate")
    ).getString("ticketId")

    suspend fun verifySettingsOtp(token: String, ticketId: String, code: String): String =
        client.request(
            "POST", "${client.identity}/auth/verify-otp", token,
            JSONObject().put("otpId", ticketId).put("code", code)
        ).getString("verificationId")

    suspend fun setMfaStatus(token: String, enable: Boolean, verificationId: String): Boolean =
        client.request(
            "POST", "${client.identity}/account/mfa-status", token,
            JSONObject().put("enable", enable).put("verificationId", verificationId)
        )
            .getJSONObject("result").getBoolean("isTwoFactorEnabled")
}
