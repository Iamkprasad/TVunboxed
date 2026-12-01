package com.tvunboxed.app.core

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class ReceiverClient(
    private val host: String,
    private val port: Int = 8765,
) {
    private val http = OkHttpClient.Builder()
        .connectTimeout(3, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()
    private val json = "application/json; charset=utf-8".toMediaType()
    private val base = "http://${host.trim()}:$port"

    fun status(): JSONObject = get("/api/status")

    fun play(url: String, type: String, title: String = "", positionMs: Long = 0L): JSONObject =
        post(
            "/api/play",
            JSONObject().put("url", url).put("type", type).put("title", title).put("positionMs", positionMs),
        )

    fun pause(): JSONObject = post("/api/pause", JSONObject())
    fun resume(): JSONObject = post("/api/resume", JSONObject())
    fun stop(): JSONObject = post("/api/stop", JSONObject())
    fun seek(positionMs: Long): JSONObject = post("/api/seek", JSONObject().put("positionMs", positionMs))

    private fun get(path: String): JSONObject {
        val req = Request.Builder().url(base + path).get().build()
        http.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            return if (body.isBlank()) JSONObject().put("ok", res.isSuccessful) else JSONObject(body)
        }
    }

    private fun post(path: String, payload: JSONObject): JSONObject {
        val req = Request.Builder().url(base + path).post(payload.toString().toRequestBody(json)).build()
        http.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            return if (body.isBlank()) JSONObject().put("ok", res.isSuccessful) else JSONObject(body)
        }
    }
}
