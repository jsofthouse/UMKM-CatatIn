package id.jsofthouse.umkmcatatin.domain.usecase.parsing

/**
 * Token-set matching — pecah per kata, match tiap token independen lalu gabung skor.
 * Toleran urutan kata beda (mis. "goreng nasi" tetap match "nasi goreng"). Lihat docs/PARSING_ENGINE.md.
 */
internal object TokenSetMatcher {

    /** Per token target, cari skor trigram terbaik ke token manapun di input, lalu rata-ratakan. */
    fun similarity(input: String, target: String): Double {
        val inputTokens = input.split(" ").filter { it.isNotBlank() }
        val targetTokens = target.split(" ").filter { it.isNotBlank() }
        if (inputTokens.isEmpty() || targetTokens.isEmpty()) return 0.0
        val total = targetTokens.sumOf { targetToken ->
            inputTokens.maxOf { TrigramMatcher.similarity(it, targetToken) }
        }
        return total / targetTokens.size
    }
}
