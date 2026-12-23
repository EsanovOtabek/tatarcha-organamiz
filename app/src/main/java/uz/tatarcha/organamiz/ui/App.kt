package uz.tatarcha.organamiz.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.tatarcha.organamiz.AppViewModel
import uz.tatarcha.organamiz.R
import uz.tatarcha.organamiz.ui.screens.DictionaryScreen
import uz.tatarcha.organamiz.ui.screens.LessonScreen
import uz.tatarcha.organamiz.ui.screens.LessonsScreen
import uz.tatarcha.organamiz.ui.screens.ProfileScreen
import uz.tatarcha.organamiz.ui.screens.QuizScreen

private enum class Tab(@StringRes val label: Int, @DrawableRes val icon: Int) {
    Lessons(R.string.tab_lessons, R.drawable.ic_home),
    Quiz(R.string.tab_quiz, R.drawable.ic_quiz),
    Dictionary(R.string.tab_dictionary, R.drawable.ic_dictionary),
    Profile(R.string.tab_profile, R.drawable.ic_profile),
}

@Composable
fun App(viewModel: AppViewModel = viewModel()) {
    var tab by rememberSaveable { mutableStateOf(Tab.Lessons) }
    var openFile by rememberSaveable { mutableStateOf<String?>(null) }
    val lessonsState = rememberLazyListState()
    val tabStates = rememberSaveableStateHolder()

    val openLesson = viewModel.lessons.find { it.file == openFile }
    if (openLesson != null) {
        BackHandler { openFile = null }
        LessonScreen(openLesson, onBack = { openFile = null })
        return
    }

    BackHandler(enabled = tab != Tab.Lessons) { tab = Tab.Lessons }
    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach {
                    NavigationBarItem(
                        selected = it == tab,
                        onClick = { tab = it },
                        icon = { Icon(painterResource(it.icon), contentDescription = null) },
                        label = { Text(stringResource(it.label)) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            tabStates.SaveableStateProvider(tab) {
                when (tab) {
                    Tab.Lessons -> LessonsScreen(viewModel.lessons, lessonsState) { openFile = it.file }
                    Tab.Quiz -> QuizScreen(viewModel)
                    Tab.Dictionary -> DictionaryScreen(viewModel.dictionary)
                    Tab.Profile -> ProfileScreen()
                }
            }
        }
    }
}
