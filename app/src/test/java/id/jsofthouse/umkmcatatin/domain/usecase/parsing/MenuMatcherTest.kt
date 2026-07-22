package id.jsofthouse.umkmcatatin.domain.usecase.parsing

import id.jsofthouse.umkmcatatin.domain.model.MatchStatus
import id.jsofthouse.umkmcatatin.domain.model.MenuItem
import id.jsofthouse.umkmcatatin.util.normalizeForMatching
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MenuMatcherTest {

    private val matcher = MenuMatcher()
    private val nasiGoreng = MenuItem(id = 1, name = "Nasi Goreng Spesial", price = 18_000)
    private val ayamGeprek = MenuItem(id = 2, name = "Ayam Geprek Sambal Bawang", price = 16_000)
    private val catalog = listOf(nasiGoreng, ayamGeprek)

    private fun context(aliasesByMenuId: Map<Long, List<String>> = emptyMap()) =
        MenuMatchContext(catalog = catalog, aliasesByMenuId = aliasesByMenuId, ignoreWords = emptySet())

    @Test
    fun `blank input is unknown`() {
        val result = matcher.match("", context())
        assertEquals(MatchStatus.UNKNOWN, result.status)
        assertNull(result.menuItem)
    }

    @Test
    fun `empty catalog is unknown`() {
        val result = matcher.match("nasi goreng", MenuMatchContext(emptyList(), emptyMap(), emptySet()))
        assertEquals(MatchStatus.UNKNOWN, result.status)
        assertNull(result.menuItem)
    }

    @Test
    fun `alias exact match is AUTO with full confidence`() {
        val result = matcher.match("nasgor", context(mapOf(1L to listOf("nasgor"))))
        assertEquals(nasiGoreng, result.menuItem)
        assertEquals(MatchStatus.AUTO, result.status)
        assertEquals(1.0, result.confidence, 0.0001)
    }

    @Test
    fun `menu name itself acts as an implicit exact alias`() {
        val result = matcher.match("Nasi Goreng Spesial".normalizeForMatching(), context())
        assertEquals(nasiGoreng, result.menuItem)
        assertEquals(MatchStatus.AUTO, result.status)
        assertEquals(1.0, result.confidence, 0.0001)
    }

    @Test
    fun `partial substring of menu name is AUTO via contains tier`() {
        val result = matcher.match("geprek sambal bawang", context())
        assertEquals(ayamGeprek, result.menuItem)
        assertEquals(MatchStatus.AUTO, result.status)
        assertEquals(0.95, result.confidence, 0.0001)
    }

    @Test
    fun `single-word typo in a multi-word name still resolves to the right menu, not unknown`() {
        // "sambel" (typo) instead of "sambal" — bukan exact/contains, tapi 3 dari 4 token identik.
        val result = matcher.match("ayam geprek sambel bawang", context())
        assertEquals(ayamGeprek, result.menuItem)
        assertTrue("expected non-trivial confidence, got ${result.confidence}", result.confidence > 0.7)
        assertTrue(result.status != MatchStatus.UNKNOWN)
    }

    @Test
    fun `completely unrelated text is unknown`() {
        val result = matcher.match("es kelapa muda", context())
        assertEquals(MatchStatus.UNKNOWN, result.status)
    }
}
