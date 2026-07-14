package ar.com.maharba.vozaltv

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class YouTubeSearchClient {
    fun search(query: String, apiKey: String): List<VideoResult> {
        val encoded = URLEncoder.encode(query, Charsets.UTF_8.name())
        val endpoint = "https://www.googleapis.com/youtube/v3/search" +
            "?part=snippet&type=video&safeSearch=moderate&maxResults=5&q=$encoded&key=${URLEncoder.encode(apiKey, "UTF-8")}" 
        val connection = URL(endpoint).openConnection() as HttpURLConnection
        connection.connectTimeout = 10_000
        connection.readTimeout = 10_000
        connection.setRequestProperty("Accept", "application/json")
        try {
            val body = (if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream)
                .bufferedReader().use { it.readText() }
            if (connection.responseCode !in 200..299) {
                val detail = runCatching { JSONObject(body).getJSONObject("error").getString("message") }.getOrDefault("HTTP ${connection.responseCode}")
                throw IllegalStateException(detail)
            }
            val items = JSONObject(body).getJSONArray("items")
            return buildList {
                for (i in 0 until items.length()) {
                    val item = items.getJSONObject(i)
                    val snippet = item.getJSONObject("snippet")
                    add(VideoResult(
                        item.getJSONObject("id").getString("videoId"),
                        decode(snippet.getString("title")),
                        decode(snippet.getString("channelTitle"))))
                }
            }
        } finally { connection.disconnect() }
    }

    private fun decode(value: String) = value
        .replace("&amp;", "&").replace("&quot;", "\"")
        .replace("&#39;", "'").replace("&lt;", "<").replace("&gt;", ">")
}

