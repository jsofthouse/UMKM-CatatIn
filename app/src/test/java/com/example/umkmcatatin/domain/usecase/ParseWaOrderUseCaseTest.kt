package com.example.umkmcatatin.domain.usecase

import com.example.umkmcatatin.domain.model.MenuItem
import org.junit.Assert.assertEquals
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
        useCase = ParseWaOrderUseCase()
    }

    @Test
    fun `qty prefix with x is parsed`() {
        val draft = useCase.execute("2x nasi goreng spesial", catalog)
        assertEquals(1, draft.items.size)
        assertEquals(2, draft.items[0].qty)
        assertEquals("Nasi Goreng Spesial", draft.items[0].name)
    }

    @Test
    fun `qty suffix is parsed`() {
        val draft = useCase.execute("kerupuk 2", catalog)
        assertEquals(1, draft.items.size)
        assertEquals(2, draft.items[0].qty)
        assertEquals("Kerupuk", draft.items[0].name)
    }

    @Test
    fun `qty prefix without x is parsed`() {
        val draft = useCase.execute("1 es teh manis", catalog)
        assertEquals(1, draft.items.size)
        assertEquals(1, draft.items[0].qty)
        assertEquals("Es Teh Manis", draft.items[0].name)
    }

    @Test
    fun `an prefix extracts and title-cases customer name`() {
        val draft = useCase.execute("2x nasi goreng spesial\nan: bu sari", catalog)
        assertEquals("Bu Sari", draft.customerName)
    }

    @Test
    fun `missing customer name falls back to default`() {
        val draft = useCase.execute("2x nasi goreng spesial", catalog)
        assertEquals("Pelanggan WA", draft.customerName)
    }

    @Test
    fun `unmatched line is counted as skipped, not an item`() {
        val draft = useCase.execute("2x nasi goreng spesial\nes kelapa muda 1", catalog)
        assertEquals(1, draft.items.size)
        assertEquals(1, draft.skippedLines)
    }

    @Test
    fun `greeting and label lines are ignored, not skipped`() {
        val draft = useCase.execute(
            "Halo kak, mau order:\n2x nasi goreng spesial\nan: bu sari",
            catalog
        )
        assertEquals(1, draft.items.size)
        assertEquals(0, draft.skippedLines)
    }

    @Test
    fun `multiple items on separate lines are all matched`() {
        val draft = useCase.execute(
            "Titip ya kak:\n3x nasi goreng spesial\n3 teh anget\ngorengan 1",
            listOf(
                MenuItem(id = 1, name = "Nasi Goreng Spesial", price = 18_000),
                MenuItem(id = 5, name = "Teh Anget", price = 3_000),
                MenuItem(id = 4, name = "Gorengan (5 pcs)", price = 8_000)
            )
        )
        assertEquals(3, draft.items.size)
        assertTrue(draft.items.any { it.name == "Nasi Goreng Spesial" && it.qty == 3 })
        assertTrue(draft.items.any { it.name == "Teh Anget" && it.qty == 3 })
        assertTrue(draft.items.any { it.name == "Gorengan (5 pcs)" && it.qty == 1 })
    }

    @Test
    fun `blank text yields no items and no crash`() {
        val draft = useCase.execute("", catalog)
        assertEquals(0, draft.items.size)
        assertEquals(0, draft.skippedLines)
    }
}
