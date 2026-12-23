package uz.tatarcha.organamiz.data

import org.json.JSONArray
import org.json.JSONObject

data class Lesson(val title: String, val description: String, val file: String)

/** [answer] is the index of the correct entry in [options]. */
data class Question(val text: String, val options: List<String>, val answer: Int)

data class Word(val tatar: String, val uzbek: List<String>)

fun parseLessons(json: String): List<Lesson> = JSONArray(json).objects().map {
    Lesson(it.getString("title"), it.getString("description"), it.getString("file"))
}

fun parseQuestions(json: String): List<Question> = JSONArray(json).objects().map {
    Question(it.getString("text"), it.getJSONArray("options").strings(), it.getInt("answer"))
}

/** The dictionary is a `{ "tatar": ["uzbek", ...] }` object. */
fun parseDictionary(json: String): List<Word> {
    val root = JSONObject(json)
    return root.keys().asSequence()
        .map { Word(it, root.getJSONArray(it).strings()) }
        .toList()
}

private fun JSONArray.objects() = List(length()) { getJSONObject(it) }

private fun JSONArray.strings() = List(length()) { getString(it) }
