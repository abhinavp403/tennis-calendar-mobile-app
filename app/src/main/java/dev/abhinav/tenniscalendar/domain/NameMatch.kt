package dev.abhinav.tenniscalendar.domain

import java.text.Normalizer

/**
 * Accent-insensitive player-name matching, ported from the web `PlayerSearch`. A query matches when,
 * after stripping diacritics and lowercasing, it is contained in either the full name or the
 * abbreviated name — so "carlos", "alcaraz", and "c. alcaraz" all match "Carlos Alcaraz".
 */
object NameMatch {

    fun fold(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .lowercase()
            .trim()

    /**
     * The folded surname (last whitespace token), so "C. Alcaraz", "Carlos Alcaraz" and "Alcaraz"
     * all reduce to "alcaraz". Used as a lenient key when the exact abbreviated form differs between
     * the results feed and the player/country list.
     */
    fun surname(text: String): String {
        val folded = fold(text)
        return folded.substringAfterLast(' ').trim(' ', '.').ifBlank { folded }
    }

    fun matches(query: String, fullName: String, abbreviated: String): Boolean {
        val q = fold(query)
        if (q.isEmpty()) return false
        return fold(fullName).contains(q) || fold(abbreviated).contains(q)
    }

    /**
     * The item in [items] that is the same player as [name]. Exact (accent-folded) name first;
     * failing that, a lenient match so a spelling difference between feeds ("J. Sinner" vs
     * "Jannik Sinner") still resolves: same surname and same first initial, and only when exactly
     * one item qualifies, so "A. Zverev" never picks up "M. Zverev" and an ambiguous surname gives
     * no match rather than a wrong one.
     */
    fun <T> bestMatch(items: List<T>, name: String, nameOf: (T) -> String): T? {
        val target = fold(name)
        items.firstOrNull { fold(nameOf(it)) == target }?.let { return it }

        val surname = surname(name)
        val initial = target.firstOrNull()
        return items.singleOrNull { surname(nameOf(it)) == surname && fold(nameOf(it)).firstOrNull() == initial }
    }
}
