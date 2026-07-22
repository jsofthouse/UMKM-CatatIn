package id.jsofthouse.umkmcatatin.domain.usecase.parsing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TokenSetMatcherTest {

    @Test
    fun `different word order still scores near perfect`() {
        val score = TokenSetMatcher.similarity("goreng nasi spesial", "nasi goreng spesial")
        assertEquals(1.0, score, 0.0001)
    }

    @Test
    fun `identical strings score 1`() {
        assertEquals(1.0, TokenSetMatcher.similarity("es teh manis", "es teh manis"), 0.0001)
    }

    @Test
    fun `completely different strings score low`() {
        val score = TokenSetMatcher.similarity("nasi goreng", "es teh manis")
        assertTrue("expected low score, got $score", score < 0.3)
    }

    @Test
    fun `blank input scores zero`() {
        assertEquals(0.0, TokenSetMatcher.similarity("", "nasi goreng"), 0.0001)
        assertEquals(0.0, TokenSetMatcher.similarity("nasi goreng", ""), 0.0001)
    }
}
