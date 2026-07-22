package id.jsofthouse.umkmcatatin.domain.model

data class ParsedOrderDraft(
    val customerName: String,
    val items: List<ParsedOrderItem>,
    val skippedLines: Int
)

data class ParsedOrderItem(
    val menuItemId: Long?,
    val name: String,
    val price: Long,
    val qty: Int,
    val matchStatus: MatchStatus,
    val confidence: Double,
    /** Teks input setelah normalize+ignore-word-strip — basis Unknown Item Learning saat user resolve manual. */
    val matchedText: String
)
