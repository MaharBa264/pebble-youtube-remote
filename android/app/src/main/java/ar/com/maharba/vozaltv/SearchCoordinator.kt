package ar.com.maharba.vozaltv

import android.content.Context
import io.rebble.pebblekit2.client.DefaultPebbleSender
import io.rebble.pebblekit2.common.model.PebbleDictionaryItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicReference

class SearchCoordinator(private val context: Context) {
    private val config = AppConfig(context)
    private val search = YouTubeSearchClient()
    private val tv = TvCommandClient()
    private val pending = AtomicReference<List<VideoResult>>(emptyList())

    suspend fun processQuery(query: String) {
        if (!config.ready()) {
            sendState(Protocol.ERROR, "Falta configurar telefono o TV")
            return
        }
        sendState(Protocol.SEARCHING, query)
        runCatching {
            val results = withContext(Dispatchers.IO) {
                search.search(query, config.apiKey)
            }
            val decision = ResultDecider.decide(query, results)
            when {
                decision.direct != null -> play(decision.direct)
                decision.options.isNotEmpty() -> {
                    pending.set(decision.options)
                    sendOptions(decision.options)
                }
                else -> sendState(Protocol.ERROR, "No encontre videos")
            }
        }.onFailure { sendState(Protocol.ERROR, shortError(it)) }
    }

    suspend fun select(index: Int) {
        val video = pending.get().getOrNull(index)
        if (video == null) sendState(Protocol.ERROR, "La opcion ya vencio") else play(video)
    }

    suspend fun testTv(videoId: String = "dQw4w9WgXcQ") {
        withContext(Dispatchers.IO) {
            tv.play(config.tvAddress, config.pairingCode, videoId)
        }
    }

    private suspend fun play(video: VideoResult) {
        runCatching {
            withContext(Dispatchers.IO) {
                tv.play(config.tvAddress, config.pairingCode, video.id)
            }
        }
            .onSuccess {
                pending.set(emptyList())
                sendState(Protocol.PLAYING, video.title.take(90))
            }
            .onFailure { sendState(Protocol.ERROR, shortError(it)) }
    }

    private suspend fun sendOptions(options: List<VideoResult>) {
        val message = mutableMapOf<UInt, PebbleDictionaryItem>(
            Protocol.STATE to PebbleDictionaryItem.UInt8(Protocol.OPTIONS),
            Protocol.MESSAGE to PebbleDictionaryItem.Text("Elegi un resultado"),
            Protocol.RESULT_COUNT to PebbleDictionaryItem.UInt8(options.size))
        options.forEachIndexed { index, item ->
            message[Protocol.RESULT_0 + index.toUInt()] = PebbleDictionaryItem.Text(item.title.take(90))
        }
        send(message)
    }

    private suspend fun sendState(state: Int, text: String) = send(mapOf(
        Protocol.STATE to PebbleDictionaryItem.UInt8(state),
        Protocol.MESSAGE to PebbleDictionaryItem.Text(text.take(120))))

    private suspend fun send(data: Map<UInt, PebbleDictionaryItem>) {
        val sender = DefaultPebbleSender(context)
        try { sender.sendDataToPebble(Protocol.APP_UUID, data) } finally { sender.close() }
    }

    private fun shortError(error: Throwable) = (error.message ?: error.javaClass.simpleName).take(110)
}
