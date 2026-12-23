package uz.tatarcha.organamiz.data

import java.text.Collator
import java.util.Locale

enum class Direction { UzbekToTatar, TatarToUzbek }

/** A headword in the source language with all of its translations. */
data class Entry(val source: String, val translations: String)

fun dictionaryEntries(words: List<Word>, direction: Direction): List<Entry> {
    val pairs = words.flatMap { word ->
        word.uzbek.map { uzbek ->
            when (direction) {
                Direction.UzbekToTatar -> uzbek to word.tatar
                Direction.TatarToUzbek -> word.tatar to uzbek
            }
        }
    }
    val language = if (direction == Direction.UzbekToTatar) "uz" else "tt"
    val collator = Collator.getInstance(Locale.forLanguageTag(language))
    return pairs.groupBy({ it.first }, { it.second })
        .map { (source, translations) -> Entry(source, translations.distinct().joinToString(", ")) }
        .sortedWith(compareBy(collator) { it.source })
}

/** Entries whose headword contains [query]; prefix matches come first. */
fun search(entries: List<Entry>, query: String): List<Entry> {
    val needle = normalize(query)
    if (needle.isEmpty()) return entries
    return entries.filter { normalize(it.source).contains(needle) }
        .sortedByDescending { normalize(it.source).startsWith(needle) }
}

// Phone keyboards type ' or ` where the Uzbek text uses ‘ and ’.
private val apostrophes = Regex("[‘’ʻʼ`´]")

private fun normalize(text: String) = text.trim().lowercase().replace(apostrophes, "'")
