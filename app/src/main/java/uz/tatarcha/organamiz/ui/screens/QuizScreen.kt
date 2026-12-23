package uz.tatarcha.organamiz.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import uz.tatarcha.organamiz.AppViewModel
import uz.tatarcha.organamiz.R
import uz.tatarcha.organamiz.ui.theme.CorrectGreen
import uz.tatarcha.organamiz.ui.theme.WrongRed

@Composable
fun QuizScreen(viewModel: AppViewModel) {
    LaunchedEffect(Unit) {
        if (viewModel.quiz == null) viewModel.startQuiz()
    }
    val quiz = viewModel.quiz ?: return

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                stringResource(R.string.question_number, quiz.index + 1, quiz.questions.size),
                style = MaterialTheme.typography.titleMedium,
            )
            LinearProgressIndicator(
                progress = { (quiz.index + 1f) / quiz.questions.size },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(quiz.current.text, style = MaterialTheme.typography.headlineSmall)
        }

        quiz.current.options.forEachIndexed { index, option ->
            val answered = quiz.selected != null
            val isCorrect = answered && index == quiz.current.answer
            val isWrong = index == quiz.selected && !isCorrect
            val verdict = when {
                isCorrect -> stringResource(R.string.correct)
                isWrong -> stringResource(R.string.wrong)
                else -> ""
            }
            val highlight = when {
                isCorrect -> CorrectGreen
                isWrong -> WrongRed
                else -> null
            }
            Button(
                onClick = { viewModel.quiz = quiz.answer(index) },
                enabled = !answered,
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = highlight ?: MaterialTheme.colorScheme.surfaceContainer,
                    disabledContentColor = if (highlight != null) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).semantics { stateDescription = verdict },
            ) {
                val mark = when {
                    isCorrect -> "✓  "
                    isWrong -> "✗  "
                    else -> ""
                }
                Text(mark + option, style = MaterialTheme.typography.titleMedium)
            }
        }

        if (quiz.isFinished) {
            Text(
                stringResource(R.string.result, quiz.score, quiz.questions.size),
                style = MaterialTheme.typography.titleLarge,
            )
            Button(onClick = viewModel::startQuiz) { Text(stringResource(R.string.restart)) }
        } else if (quiz.selected != null) {
            Button(onClick = { viewModel.quiz = quiz.next() }) { Text(stringResource(R.string.next)) }
        }
    }
}
