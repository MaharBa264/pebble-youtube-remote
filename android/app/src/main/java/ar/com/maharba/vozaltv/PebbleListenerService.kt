package ar.com.maharba.vozaltv

import io.rebble.pebblekit2.client.BasePebbleListenerService
import io.rebble.pebblekit2.common.model.PebbleDictionary
import io.rebble.pebblekit2.common.model.PebbleDictionaryItem
import io.rebble.pebblekit2.common.model.ReceiveResult
import io.rebble.pebblekit2.common.model.WatchIdentifier
import java.util.UUID

class PebbleListenerService : BasePebbleListenerService() {
    override suspend fun onMessageReceived(
        watchappUUID: UUID,
        data: PebbleDictionary,
        watch: WatchIdentifier
    ): ReceiveResult {
        if (watchappUUID != Protocol.APP_UUID) return ReceiveResult.Nack
        val coordinator = (application as VozAlTvApplication).coordinator
        val query = (data[Protocol.QUERY] as? PebbleDictionaryItem.Text)?.value
        val selection = (data[Protocol.SELECT_RESULT] as? PebbleDictionaryItem.UInt8)?.value?.toInt()
        when {
            !query.isNullOrBlank() -> coordinator.processQuery(query)
            selection != null -> coordinator.select(selection)
            else -> return ReceiveResult.Nack
        }
        return ReceiveResult.Ack
    }
}

