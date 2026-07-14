package ar.com.maharba.vozaltv

import org.junit.Assert.*
import org.junit.Test

class ResultDeciderTest {
    @Test fun `elige directo cuando el titulo coincide claramente`() {
        val results = listOf(
            VideoResult("12345678901", "Pink Floyd - Comfortably Numb (Pulse)", "Pink Floyd"),
            VideoResult("12345678902", "Comfortably Numb guitar lesson", "Clases"))
        val decision = ResultDecider.decide("pink floyd comfortably numb pulse", results)
        assertEquals(results.first(), decision.direct)
        assertTrue(decision.options.isEmpty())
    }

    @Test fun `ofrece opciones cuando la consulta es ambigua`() {
        val results = listOf(
            VideoResult("12345678901", "Autos clasicos", "Canal A"),
            VideoResult("12345678902", "Cars trailer", "Canal B"),
            VideoResult("12345678903", "Carrera de autos", "Canal C"))
        val decision = ResultDecider.decide("autos", results)
        assertNull(decision.direct)
        assertEquals(3, decision.options.size)
    }
}
