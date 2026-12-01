package com.tvunboxed.receiver

import fi.iki.elonen.NanoHTTPD
import org.json.JSONObject
import java.io.File

interface ReceiverApi {
    fun status(): JSONObject
    fun play(url: String, type: String, title: String, positionMs: Long): JSONObject
    fun pause(): JSONObject
    fun resume(): JSONObject
    fun stop(): JSONObject
    fun seek(positionMs: Long): JSONObject
}

class ReceiverServer(port: Int, private val api: ReceiverApi) : NanoHTTPD(port) {

    override fun serve(session: IHTTPSession): Response {
        return try {
            val path = session.uri ?: "/"
            if (session.method == Method.GET && path == "/api/status") {
                return json(api.status())
            }
            if (session.method == Method.POST && path == "/api/play") {
                val body = readJson(session)
                val url = body.optString("url", "").trim()
                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    return json(err("url must be http/https"), Response.Status.BAD_REQUEST)
                }
                val type = body.optString("type", "video").trim().lowercase().ifBlank { "video" }
                if (type !in setOf("video", "audio", "image")) {
                    return json(err("type must be video/audio/image"), Response.Status.BAD_REQUEST)
                }
                val title = body.optString("title", "").take(200)
                val pos = body.optLong("positionMs", 0L).coerceAtLeast(0L)
                return json(api.play(url, type, title, pos))
            }
            if (session.method == Method.POST && path == "/api/pause") return json(api.pause())
            if (session.method == Method.POST && path == "/api/resume") return json(api.resume())
            if (session.method == Method.POST && path == "/api/stop") return json(api.stop())
            if (session.method == Method.POST && path == "/api/seek") {
                val body = readJson(session)
                val pos = body.optLong("positionMs", 0L).coerceAtLeast(0L)
                return json(api.seek(pos))
            }
            json(err("not found"), Response.Status.NOT_FOUND)
        } catch (e: Exception) {
            json(err(e.message ?: "error"), Response.Status.INTERNAL_ERROR)
        }
    }

    private fun readJson(session: IHTTPSession): JSONObject {
        val files = HashMap<String, String>()
        return try {
            session.parseBody(files)
            var raw = files["postData"] ?: "{}"
            val maybeFile = File(raw)
            if (raw.isNotBlank() && maybeFile.isFile) raw = maybeFile.readText(Charsets.UTF_8)
            if (raw.isBlank()) JSONObject() else JSONObject(raw)
        } catch (_: Exception) {
            JSONObject()
        }
    }

    private fun json(obj: JSONObject, status: Response.IStatus = Response.Status.OK): Response =
        newFixedLengthResponse(status, "application/json; charset=utf-8", obj.toString())

    companion object {
        fun err(message: String): JSONObject = JSONObject().put("ok", false).put("error", message)
    }
}
