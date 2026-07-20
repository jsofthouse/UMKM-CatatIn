package com.example.umkmcatatin.domain.usecase

import com.example.umkmcatatin.domain.model.MenuItem
import com.example.umkmcatatin.domain.model.ParsedOrderDraft
import com.example.umkmcatatin.domain.model.ParsedOrderItem
import javax.inject.Inject

private val QTY_PREFIX_X = Regex("^(\\d+)\\s*x\\s*(.+)", RegexOption.IGNORE_CASE)
private val QTY_PREFIX = Regex("^(\\d+)\\s+(.+)")
private val QTY_SUFFIX = Regex("(.+?)\\s+(\\d+)$")

private val CUSTOMER_LINE_PREFIXES = listOf("an:", "nama:")
private const val CUSTOMER_LINE_INFIX = "atas nama"
private val NOISE_LINE_PREFIXES = listOf("alamat", "selamat")
private val NOISE_LINE_INFIXES = listOf("halo", "pesan ya")
private const val DEFAULT_CUSTOMER_NAME = "Pelanggan WA"

/**
 * Parses pasted WhatsApp order text into a draft order, fuzzy-matching each line against
 * the store's own [MenuItem] catalog. Runs 100% locally (no network) per Aturan Keras #1 —
 * result is a draft for the user to review/edit before saving, never written to the DB directly.
 */
class ParseWaOrderUseCase @Inject constructor() {

    fun execute(text: String, catalog: List<MenuItem>): ParsedOrderDraft {
        val lines = text.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
        var customerName: String? = null
        val items = mutableListOf<ParsedOrderItem>()
        var skipped = 0

        for (line in lines) {
            val lower = line.lowercase()

            if (CUSTOMER_LINE_PREFIXES.any { lower.startsWith(it) } || lower.contains(CUSTOMER_LINE_INFIX)) {
                customerName = titleCase(line.substringAfter(':', missingDelimiterValue = "").trim())
                continue
            }
            if (NOISE_LINE_PREFIXES.any { lower.startsWith(it) } ||
                NOISE_LINE_INFIXES.any { lower.contains(it) } ||
                lower.endsWith(":")
            ) {
                continue
            }

            val (qty, rest) = extractQtyAndText(line)
            val match = findBestMatch(rest.trim(), catalog)
            if (match != null) {
                items += ParsedOrderItem(menuItemId = match.id, name = match.name, price = match.price, qty = qty)
            } else {
                skipped++
            }
        }

        val resolvedName = customerName?.takeIf { it.isNotBlank() } ?: DEFAULT_CUSTOMER_NAME
        return ParsedOrderDraft(customerName = resolvedName, items = items, skippedLines = skipped)
    }

    private fun extractQtyAndText(line: String): Pair<Int, String> {
        QTY_PREFIX_X.find(line)?.let { return it.groupValues[1].toInt() to it.groupValues[2] }
        QTY_PREFIX.find(line)?.let { return it.groupValues[1].toInt() to it.groupValues[2] }
        QTY_SUFFIX.find(line)?.let { return it.groupValues[2].toInt() to it.groupValues[1] }
        return 1 to line
    }

    private fun findBestMatch(rest: String, catalog: List<MenuItem>): MenuItem? {
        if (rest.isEmpty()) return null
        val restLower = rest.lowercase()
        var best: MenuItem? = null
        for (menu in catalog) {
            val nameLower = menu.name.lowercase()
            if (nameLower.contains(restLower) || restLower.contains(nameLower)) {
                if (best == null || menu.name.length > best.name.length) best = menu
            }
        }
        return best
    }

    private fun titleCase(str: String): String =
        str.split(" ").filter { it.isNotEmpty() }.joinToString(" ") { word ->
            word.take(1).uppercase() + word.drop(1).lowercase()
        }
}
