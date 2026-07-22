package id.jsofthouse.umkmcatatin.domain.usecase.parsing

import id.jsofthouse.umkmcatatin.domain.model.MatchStatus
import id.jsofthouse.umkmcatatin.domain.model.MenuItem
import id.jsofthouse.umkmcatatin.util.normalizeForMatching
import javax.inject.Inject

data class MatchResult(val menuItem: MenuItem?, val confidence: Double, val status: MatchStatus)

private const val FUZZY_AUTO_THRESHOLD = 0.90
private const val FUZZY_CONFIRM_THRESHOLD = 0.70
private const val ALIAS_CONTAINS_CONFIDENCE = 0.95
private const val TRIGRAM_WEIGHT = 0.5
private const val TOKEN_SET_WEIGHT = 0.5

/**
 * Jantung pipeline matching parsing WA (docs/PARSING_ENGINE.md): alias exact -> alias contains ->
 * fuzzy (trigram + token-set) -> confidence score. [cleanedInput] harus sudah lewat
 * `normalizeForMatching()` + `stripIgnoreWords()` sebelum dipanggil.
 */
class MenuMatcher @Inject constructor() {

    fun match(cleanedInput: String, context: MenuMatchContext): MatchResult {
        if (cleanedInput.isBlank() || context.catalog.isEmpty()) {
            return MatchResult(null, 0.0, MatchStatus.UNKNOWN)
        }

        exactMatch(cleanedInput, context)?.let { return MatchResult(it, 1.0, MatchStatus.AUTO) }

        containsMatch(cleanedInput, context)?.let {
            return MatchResult(it, ALIAS_CONTAINS_CONFIDENCE, MatchStatus.AUTO)
        }

        return fuzzyMatch(cleanedInput, context)
    }

    private fun candidatesFor(menu: MenuItem, context: MenuMatchContext): List<String> =
        context.aliasesByMenuId[menu.id].orEmpty() + menu.name.normalizeForMatching()

    private fun exactMatch(input: String, context: MenuMatchContext): MenuItem? =
        context.catalog.firstOrNull { menu -> candidatesFor(menu, context).any { it == input } }

    private fun containsMatch(input: String, context: MenuMatchContext): MenuItem? {
        var best: MenuItem? = null
        var bestLength = -1
        for (menu in context.catalog) {
            for (candidate in candidatesFor(menu, context)) {
                if (candidate.isBlank()) continue
                if (input.contains(candidate) || candidate.contains(input)) {
                    if (candidate.length > bestLength) {
                        best = menu
                        bestLength = candidate.length
                    }
                }
            }
        }
        return best
    }

    private fun fuzzyMatch(input: String, context: MenuMatchContext): MatchResult {
        var best: MenuItem? = null
        var bestScore = 0.0
        for (menu in context.catalog) {
            val target = menu.name.normalizeForMatching()
            val score = TrigramMatcher.similarity(input, target) * TRIGRAM_WEIGHT +
                TokenSetMatcher.similarity(input, target) * TOKEN_SET_WEIGHT
            if (score > bestScore) {
                bestScore = score
                best = menu
            }
        }
        val status = when {
            bestScore >= FUZZY_AUTO_THRESHOLD -> MatchStatus.AUTO
            bestScore >= FUZZY_CONFIRM_THRESHOLD -> MatchStatus.CONFIRM
            else -> MatchStatus.UNKNOWN
        }
        return MatchResult(best, bestScore, status)
    }
}
