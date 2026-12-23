package uz.tatarcha.organamiz

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import uz.tatarcha.organamiz.data.Direction
import uz.tatarcha.organamiz.data.Quiz
import uz.tatarcha.organamiz.data.dictionaryEntries
import uz.tatarcha.organamiz.data.parseDictionary
import uz.tatarcha.organamiz.data.parseLessons
import uz.tatarcha.organamiz.data.parseQuestions

class AppViewModel(application: Application) : AndroidViewModel(application) {
    val lessons = parseLessons(asset("lessons.json"))

    private val words by lazy { parseDictionary(asset("dictionary.json")) }
    val dictionary by lazy { Direction.entries.associateWith { dictionaryEntries(words, it) } }

    private val questions by lazy { parseQuestions(asset("questions.json")) }
    var quiz by mutableStateOf<Quiz?>(null)

    fun startQuiz() {
        quiz = Quiz.random(questions)
    }

    private fun asset(name: String): String =
        getApplication<Application>().assets.open(name).bufferedReader().use { it.readText() }
}
