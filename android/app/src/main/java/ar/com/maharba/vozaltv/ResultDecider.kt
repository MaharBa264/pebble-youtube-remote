package ar.com.maharba.vozaltv

import java.text.Normalizer

object ResultDecider {
    data class Decision(val direct: VideoResult?, val options: List<VideoResult>)

    fun decide(query: String, results: List<VideoResult>): Decision {
        if (results.isEmpty()) return Decision(null, emptyList())
        val queryWords = words(query)
        val scored = results.map { it to score(query, it.title) }
        val first = scored[0]
        val secondScore = scored.getOrNull(1)?.second ?: 0.0
        // Una consulta corta (p.ej. "autos") siempre es ambigua aunque el
        // primer titulo la contenga literalmente.
        val direct = queryWords.size >= 3 && first.second >= 0.72 && first.second - secondScore >= 0.18
        return if (direct) Decision(first.first, emptyList())
        else Decision(null, results.take(3))
    }

    private fun score(query: String, title: String): Double {
        val q = words(query)
        val t = words(title)
        if (q.isEmpty()) return 0.0
        val overlap = q.count { it in t }.toDouble() / q.size
        val exactBonus = if (normalize(title).contains(normalize(query))) 0.25 else 0.0
        return (overlap + exactBonus).coerceAtMost(1.0)
    }

    private fun words(text: String) = normalize(text).split(Regex("\\s+"))
        .filter { it.length > 1 }.toSet()
    private fun normalize(text: String) = Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "").replace(Regex("[^a-z0-9 ]"), " ").trim()
}
