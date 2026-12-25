package com.stradale.game.util

import com.stradale.game.model.GameState
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.Base64
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

/**
 * Encodes and decodes a complete [GameState] into a portable, offline backup key
 * prefixed with `STRADALE-KEY-1:` using GZIP + URL-safe Base64.
 */
object StradaleKeyCodec {

    private const val PREFIX = "STRADALE-KEY-1:"

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(state: GameState): String {
        val rawJson = json.encodeToString(state).toByteArray(Charsets.UTF_8)
        val baos = ByteArrayOutputStream()
        GZIPOutputStream(baos).use { gzip ->
            gzip.write(rawJson)
        }
        val b64 = Base64.getUrlEncoder().withoutPadding().encodeToString(baos.toByteArray())
        return PREFIX + b64
    }

    fun decode(key: String): GameState? {
        val cleaned = key.trim().replace("\\s+".toRegex(), "")
        if (!cleaned.startsWith(PREFIX)) return null
        val payload = cleaned.removePrefix(PREFIX)
        if (payload.isBlank()) return null

        return runCatching {
            val compressed = Base64.getUrlDecoder().decode(payload)
            val rawJson = GZIPInputStream(ByteArrayInputStream(compressed))
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            json.decodeFromString<GameState>(rawJson)
        }.getOrNull()
    }
}
