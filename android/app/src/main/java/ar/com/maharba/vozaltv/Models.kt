package ar.com.maharba.vozaltv

data class VideoResult(val id: String, val title: String, val channel: String)

object Protocol {
    val APP_UUID = java.util.UUID.fromString("0de45a1a-c121-4e7d-9a39-e106a89a7ce1")
    const val QUERY = 1u
    const val SELECT_RESULT = 2u
    const val STATE = 10u
    const val MESSAGE = 11u
    const val RESULT_COUNT = 12u
    const val RESULT_0 = 20u
    const val READY = 0
    const val SEARCHING = 1
    const val OPTIONS = 2
    const val PLAYING = 3
    const val ERROR = 4
}

