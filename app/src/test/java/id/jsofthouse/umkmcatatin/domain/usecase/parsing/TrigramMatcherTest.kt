package id.jsofthouse.umkmcatatin.domain.usecase.parsing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrigramMatcherTest {

    @Test
    fun `identical strings score 1`() {
        assertEquals(1.0, TrigramMatcher.similarity("nasi goreng", "nasi goreng"), 0.0001)
    }

    @Test
    fun `completely different strings score near zero`() {
        assertTrue(TrigramMatcher.similarity("nasi goreng", "es teh manis") < 0.15)
    }

    @Test
    fun `abbreviation has significant overlap with full name`() {
        val score = TrigramMatcher.similarity("nasgor", "nasi goreng")
        assertTrue("expected notable overlap, got $score", score > 0.15)
    }

    @Test
    fun `blank input scores zero`() {
        assertEquals(0.0, TrigramMatcher.similarity("", "nasi goreng"), 0.0001)
        assertEquals(0.0, TrigramMatcher.similarity("nasi goreng", ""), 0.0001)
    }
}
