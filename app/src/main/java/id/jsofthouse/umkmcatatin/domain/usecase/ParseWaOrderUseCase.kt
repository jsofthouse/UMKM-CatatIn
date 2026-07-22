package id.jsofthouse.umkmcatatin.domain.usecase

import id.jsofthouse.umkmcatatin.domain.model.MatchStatus
import id.jsofthouse.umkmcatatin.domain.model.ParsedOrderDraft
import id.jsofthouse.umkmcatatin.domain.model.ParsedOrderItem
import id.jsofthouse.umkmcatatin.domain.usecase.parsing.MenuMatchContext
import id.jsofthouse.umkmcatatin.domain.usecase.parsing.MenuMatcher
import id.jsofthouse.umkmcatatin.util.normalizeForMatching
import id.jsofthouse.umkmcatatin.util.stripIgnoreWords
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
 * Parses pasted WhatsApp order text into a draft order, matching each line against the store's own
 * [MenuMatchContext] (katalog ACTIVE + alias + ignore words) lewat [MenuMatcher]. Runs 100% locally
 * (no network) per Aturan Keras #1 — result is a draft for the user to review/edit before saving,
 * never written to the DB directly. Baris yang gagal match tetap masuk sebagai item UNKNOWN (bukan
 * di-skip diam-diam), supaya user bisa pilih menu manual — lihat docs/UI_FLOW.md.
 */
class ParseWaOrderUseCase @Inject constructor(
    private val menuMatcher: MenuMatcher
) {

    fun execute(text: String, context: MenuMatchContext): ParsedOrderDraft {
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
            val cleaned = rest.trim().normalizeForMatching().stripIgnoreWords(context.ignoreWords)
            if (cleaned.isBlank()) {
                skipped++
                continue
            }

            val result = menuMatcher.match(cleaned, context)
            val menu = result.menuItem
            // UNKNOWN tidak pernah membawa saran menu, meski MenuMatcher sempat punya kandidat skor
            // tertinggi di bawah threshold — user harus pilih manual, bukan auto-fill kandidat lemah.
            items += if (menu != null && result.status != MatchStatus.UNKNOWN) {
                ParsedOrderItem(
                    menuItemId = menu.id,
                    name = menu.name,
                    price = menu.price,
                    qty = qty,
                    matchStatus = result.status,
                    confidence = result.confidence,
                    matchedText = cleaned
                )
            } else {
                ParsedOrderItem(
                    menuItemId = null,
                    name = titleCase(cleaned),
                    price = 0,
                    qty = qty,
                    matchStatus = MatchStatus.UNKNOWN,
                    confidence = result.confidence,
                    matchedText = cleaned
                )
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

    private fun titleCase(str: String): String =
        str.split(" ").filter { it.isNotEmpty() }.joinToString(" ") { word ->
            word.take(1).uppercase() + word.drop(1).lowercase()
        }
}
