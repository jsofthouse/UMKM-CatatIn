package id.jsofthouse.umkmcatatin.domain.usecase.parsing

/**
 * Trigram similarity native Kotlin (tanpa library) — toleran typo & singkatan
 * (mis. "nasgor" vs "nasi goreng" tetap punya overlap trigram signifikan).
 * Lihat docs/PARSING_ENGINE.md.
 */
internal object TrigramMatcher {

    private fun trigrams(s: String): List<String> {
        val padded = "  $s  "
        if (padded.length < 3) return listOf(padded)
        return (0..padded.length - 3).map { padded.substring(it, it + 3) }
    }

    /** Jaccard similarity atas multiset trigram (mirip pg_trgm). Hasil 0.0..1.0. */
    fun similarity(a: String, b: String): Double {
        if (a.isBlank() || b.isBlank()) return 0.0
        val countsA = trigrams(a).groupingBy { it }.eachCount()
        val countsB = trigrams(b).groupingBy { it }.eachCount()
        var intersection = 0
        var union = 0
        for (key in countsA.keys + countsB.keys) {
            val countA = countsA[key] ?: 0
            val countB = countsB[key] ?: 0
            intersection += minOf(countA, countB)
            union += maxOf(countA, countB)
        }
        return if (union == 0) 0.0 else intersection.toDouble() / union
    }
}
