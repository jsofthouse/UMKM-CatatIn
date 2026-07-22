package id.jsofthouse.umkmcatatin.domain.usecase

import id.jsofthouse.umkmcatatin.domain.model.MatchStatus
import id.jsofthouse.umkmcatatin.domain.model.MenuItem
import id.jsofthouse.umkmcatatin.domain.usecase.parsing.MenuMatchContext
import id.jsofthouse.umkmcatatin.domain.usecase.parsing.MenuMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ParseWaOrderUseCaseTest {

    private lateinit var useCase: ParseWaOrderUseCase
    private val catalog = listOf(
        MenuItem(id = 1, name = "Nasi Goreng Spesial", price = 18_000),
        MenuItem(id = 2, name = "Es Teh Manis", price = 5_000),
        MenuItem(id = 3, name = "Kerupuk", price = 2_000),
        MenuItem(id = 4, name = "Gorengan (5 pcs)", price = 8_000)
    )

    @Before
    fun setUp() {
        useCase = ParseWaOrderUseCase(MenuMatcher())
    }

    private fun ctx(
        catalog: List<MenuItem>,
        aliasesByMenuId: Map<Long, List<String>> = emptyMap()
    ) = MenuMatchContext(catalog = catalog, aliasesByMenuId = aliasesByMenuId, ignoreWords = emptySet())

    @Test
    fun `qty prefix with x is parsed`() {
        val draft = useCase.execute("2x nasi goreng spesial", ctx(catalog))
        assertEquals(1, draft.items.size)
        assertEquals(2, draft.items[0].qty)
        assertEquals("Nasi Goreng Spesial", draft.items[0].name)
    }

    @Test
    fun `qty suffix is parsed`() {
        val draft = useCase.execute("kerupuk 2", ctx(catalog))
        assertEquals(1, draft.items.size)
        assertEquals(2, draft.items[0].qty)
        assertEquals("Kerupuk", draft.items[0].name)
    }

    @Test
    fun `qty prefix without x is parsed`() {
        val draft = useCase.execute("1 es teh manis", ctx(catalog))
        assertEquals(1, draft.items.size)
        assertEquals(1, draft.items[0].qty)
        assertEquals("Es Teh Manis", draft.items[0].name)
    }

    @Test
    fun `an prefix extracts and title-cases customer name`() {
        val draft = useCase.execute("2x nasi goreng spesial\nan: bu sari", ctx(catalog))
        assertEquals("Bu Sari", draft.customerName)
    }

    @Test
    fun `missing customer name falls back to default`() {
        val draft = useCase.execute("2x nasi goreng spesial", ctx(catalog))
        assertEquals("Pelanggan WA", draft.customerName)
    }

    @Test
    fun `unmatched line becomes an UNKNOWN item, not silently dropped`() {
        val draft = useCase.execute("2x nasi goreng spesial\nes kelapa muda 1", ctx(catalog))
        assertEquals(2, draft.items.size)
        assertEquals(0, draft.skippedLines)
        val unknown = draft.items.first { it.matchStatus == MatchStatus.UNKNOWN }
        assertNull(unknown.menuItemId)
        assertEquals(1, unknown.qty)
    }

    @Test
    fun `greeting and label lines are ignored, not skipped`() {
        val draft = useCase.execute(
            "Halo kak, mau order:\n2x nasi goreng spesial\nan: bu sari",
            ctx(catalog)
        )
        assertEquals(1, draft.items.size)
        assertEquals(0, draft.skippedLines)
    }

    @Test
    fun `multiple items on separate lines are all matched`() {
        val draft = useCase.execute(
            "Titip ya kak:\n3x nasi goreng spesial\n3 teh anget\ngorengan 1",
            ctx(
                listOf(
                    MenuItem(id = 1, name = "Nasi Goreng Spesial", price = 18_000),
                    MenuItem(id = 5, name = "Teh Anget", price = 3_000),
                    MenuItem(id = 4, name = "Gorengan (5 pcs)", price = 8_000)
                )
            )
        )
        assertEquals(3, draft.items.size)
        assertTrue(draft.items.any { it.name == "Nasi Goreng Spesial" && it.qty == 3 })
        assertTrue(draft.items.any { it.name == "Teh Anget" && it.qty == 3 })
        assertTrue(draft.items.any { it.name == "Gorengan (5 pcs)" && it.qty == 1 })
    }

    @Test
    fun `blank text yields no items and no crash`() {
        val draft = useCase.execute("", ctx(catalog))
        assertEquals(0, draft.items.size)
        assertEquals(0, draft.skippedLines)
    }

    @Test
    fun `alias exact match resolves to AUTO with full confidence`() {
        val draft = useCase.execute(
            "nasgor 1",
            ctx(catalog, aliasesByMenuId = mapOf(1L to listOf("nasgor")))
        )
        assertEquals(1, draft.items.size)
        val item = draft.items[0]
        assertEquals(1L, item.menuItemId)
        assertEquals(MatchStatus.AUTO, item.matchStatus)
        assertEquals(1.0, item.confidence, 0.0001)
    }
}
