package id.jsofthouse.umkmcatatin.util

private val NON_ALNUM = Regex("[^a-z0-9\\s]")
private val MULTI_SPACE = Regex("\\s+")

/** Lowercase, hapus tanda baca berlebih, rapikan spasi — basis matching parsing WA & alias. */
fun String.normalizeForMatching(): String =
    lowercase().trim().replace(NON_ALNUM, " ").replace(MULTI_SPACE, " ").trim()

/** Buang token yang ada di [ignoreWords] (partikel/sapaan umum chat WA). Input diasumsikan sudah dinormalisasi. */
fun String.stripIgnoreWords(ignoreWords: Set<String>): String =
    if (ignoreWords.isEmpty()) this
    else split(" ").filter { it.isNotBlank() && it !in ignoreWords }.joinToString(" ")
