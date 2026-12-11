package com.example.codelearn.data.remote

import com.example.codelearn.domain.model.RunResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Real remote code execution through a Judge0 service (https://judge0.com).
 * Nothing is simulated: if the service is unreachable the caller receives an IOException.
 */
class Judge0Client(private val baseUrl: String, private val apiKey: String) {

    companion object {
        private const val FIELDS = "stdout,stderr,compile_output,status,time,message"

        fun languageId(language: String): Int = when (language) {
            "python" -> 71
            "javascript" -> 63
            "java" -> 62
            "cpp" -> 54
            "php" -> 68
            "kotlin" -> 78
            "sql" -> 82
            else -> throw IllegalArgumentException("Unsupported language: $language")
        }
    }

    suspend fun run(language: String, source: String, stdin: String): RunResult = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("language_id", languageId(language))
            .put("source_code", source)
            .put("stdin", stdin)
            .toString()
        val created = request("POST", "/submissions?base64_encoded=false&wait=false", body)
        val token = created.optString("token")
        if (token.isBlank()) throw IOException("Execution service did not return a token")

        var result: JSONObject? = null
        for (attempt in 0 until 25) {
            delay(1000)
            val r = request("GET", "/submissions/$token?base64_encoded=false&fields=$FIELDS", null)
            val id = r.optJSONObject("status")?.optInt("id") ?: 0
            if (id > 2) {
                result = r
                break
            }
        }
        val r = result ?: throw IOException("Execution timed out. Please try again.")
        val status = r.optJSONObject("status")?.optString("description") ?: "Unknown"
        val stdout = r.optString("stdout").let { if (it == "null") "" else it }
        val err = listOf(r.optString("compile_output"), r.optString("stderr"), r.optString("message"))
            .filter { it.isNotBlank() && it != "null" }
            .joinToString("\n")
        val time = r.optString("time").takeIf { it.isNotBlank() && it != "null" }
        RunResult(stdout, if (status == "Accepted") "" else err.ifBlank { status }, status, time)
    }

    private fun request(method: String, path: String, body: String?): JSONObject {
        val url = URL(baseUrl.trimEnd('/') + path)
        val conn = url.openConnection() as HttpURLConnection
        try {
            conn.requestMethod = method
            conn.connectTimeout = 15_000
            conn.readTimeout = 30_000
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Accept", "application/json")
            if (apiKey.isNotBlank()) {
                if (baseUrl.contains("rapidapi", ignoreCase = true)) {
                    conn.setRequestProperty("X-RapidAPI-Key", apiKey)
                    conn.setRequestProperty("X-RapidAPI-Host", url.host)
                } else {
                    conn.setRequestProperty("X-Auth-Token", apiKey)
                }
            }
            if (body != null) {
                conn.doOutput = true
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
            if (code !in 200..299) {
                throw IOException(
                    when (code) {
                        429 -> "Execution service rate limit reached. Try again shortly or configure your own Judge0 key."
                        401, 403 -> "Execution service rejected the request. Check JUDGE0_API_KEY in local.properties."
                        else -> "Execution service error ($code)"
                    }
                )
            }
            return JSONObject(text)
        } finally {
            conn.disconnect()
        }
    }
}
