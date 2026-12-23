package uz.tatarcha.organamiz

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.tatarcha.organamiz.data.Direction
import uz.tatarcha.organamiz.data.QUIZ_LENGTH
import uz.tatarcha.organamiz.data.Quiz
import uz.tatarcha.organamiz.data.dictionaryEntries
import uz.tatarcha.organamiz.data.parseDictionary
import uz.tatarcha.organamiz.data.parseLessons
import uz.tatarcha.organamiz.data.parseQuestions
import uz.tatarcha.organamiz.data.search

private fun asset(name: String) = File("src/main/assets/$name")

class ContentTest {
    private val questions = parseQuestions(asset("questions.json").readText())
    private val words = parseDictionary(asset("dictionary.json").readText())

    @Test
    fun everyLessonHasItsPdf() {
        val missing = parseLessons(asset("lessons.json").readText())
            .filterNot { asset("lessons/${it.file}").isFile }
        assertEquals(emptyList<Any>(), missing)
    }

    @Test
    fun everyQuestionHasAValidAnswer() {
        assertTrue(questions.all { it.answer in it.options.indices })
    }

    @Test
    fun shufflingKeepsTheCorrectOption() {
        val originals = questions.groupBy { it.text }
        Quiz.random(questions).questions.forEach { shuffled ->
            val correct = originals.getValue(shuffled.text).map { it.options[it.answer] }
            assertTrue(shuffled.options[shuffled.answer] in correct)
        }
    }

    @Test
    fun quizCountsOnlyTheFirstAnswerAndStopsAtTheLastQuestion() {
        var quiz = Quiz.random(questions)
        repeat(QUIZ_LENGTH) {
            val right = quiz.current.answer
            val wrong = (right + 1) % quiz.current.options.size
            quiz = quiz.answer(right).answer(wrong).answer(right).next()
        }
        assertTrue(quiz.isFinished)
        assertEquals(QUIZ_LENGTH, quiz.score)
    }

    @Test
    fun searchUsesTheSourceLanguageAndAcceptsPlainApostrophes() {
        val fromUzbek = dictionaryEntries(words, Direction.UzbekToTatar)
        assertEquals("авыз", search(fromUzbek, "og'iz").first().translations)

        val fromTatar = dictionaryEntries(words, Direction.TatarToUzbek)
        assertEquals("og‘iz", search(fromTatar, "авыз").first().translations)
    }
}
