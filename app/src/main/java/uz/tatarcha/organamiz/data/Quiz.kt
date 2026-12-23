package uz.tatarcha.organamiz.data

import kotlin.random.Random

const val QUIZ_LENGTH = 10

data class Quiz(
    val questions: List<Question>,
    val index: Int = 0,
    val selected: Int? = null,
    val score: Int = 0,
) {
    val current: Question get() = questions[index]
    val isFinished: Boolean get() = index == questions.lastIndex && selected != null

    /** Only the first answer to a question counts. */
    fun answer(option: Int): Quiz =
        if (selected != null) this
        else copy(selected = option, score = if (option == current.answer) score + 1 else score)

    fun next(): Quiz =
        if (selected == null || isFinished) this else copy(index = index + 1, selected = null)

    companion object {
        /** Picks random questions and shuffles the options of each one. */
        fun random(all: List<Question>, random: Random = Random.Default): Quiz = Quiz(
            all.shuffled(random).take(QUIZ_LENGTH).map { question ->
                val options = question.options.shuffled(random)
                Question(question.text, options, options.indexOf(question.options[question.answer]))
            },
        )
    }
}
