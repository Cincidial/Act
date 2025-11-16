package com.cincidialstudios.act.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cincidialstudios.act.R
import com.cincidialstudios.act.controls.NewStringItemDialog
import com.cincidialstudios.act.db.AppDatabase
import com.cincidialstudios.act.db.Log
import com.cincidialstudios.act.db.Note
import com.cincidialstudios.act.db.Tag
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable data class ExercisePageData(val id: Int)

private enum class ExerciseTabs(val label: String, val icon: Int) {
    LOGS("Logs", R.drawable.log),
    TAGS("Tags", R.drawable.tag),
    NOTES("Notes", R.drawable.note),
}

@Composable
fun ExercisePage(data: ExercisePageData) {
    val scope = rememberCoroutineScope()
    var currentTab by rememberSaveable { mutableStateOf(ExerciseTabs.LOGS) }
    val showNewItemDialog = remember { mutableStateOf(false) }
    val name = rememberTextFieldState()
    val tags = remember { mutableStateOf(listOf<Tag>()) }
    val logs = remember { mutableStateOf(listOf<Log>()) }
    val notes = remember { mutableStateOf(listOf<Note>()) }

    LaunchedEffect(Unit) {
        name.setTextAndPlaceCursorAtEnd(AppDatabase.getDao().getExercise(data.id).name)
        tags.value = AppDatabase.getDao().getExerciseTags(data.id)
        logs.value = AppDatabase.getDao().getExerciseLogs(data.id)
        notes.value = AppDatabase.getDao().getExerciseNotes(data.id)
    }

    NavigationSuiteScaffold(navigationSuiteItems = {
        ExerciseTabs.entries.forEach {
            item(
                icon = { Icon(ImageVector.vectorResource(it.icon), it.label) },
                label = { Text(it.label) },
                selected = it == currentTab,
                onClick = { currentTab = it }
            )
        }
    }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize(),
            floatingActionButton = {
                FloatingActionButton(modifier = Modifier.size(50.dp), onClick = { showNewItemDialog.value = true }) {
                    Icon(ImageVector.vectorResource(R.drawable.float_add), "New")
                }
            }
        ) { innerPadding ->
            Column(Modifier.padding(innerPadding)) {
                TextField(
                    state = name,
                    label = { Text("Exercise Name") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    textStyle = TextStyle.Default.copy(fontSize = 28.sp),
                    modifier = Modifier.fillMaxWidth()
                )
                HorizontalDivider()

                when (currentTab) {
                    ExerciseTabs.LOGS -> ExerciseLogs(logs)
                    ExerciseTabs.TAGS -> ExerciseTags(tags)
                    ExerciseTabs.NOTES -> ExerciseNotes(notes)
                }

                if (showNewItemDialog.value) {
                    when (currentTab) {
                        ExerciseTabs.LOGS -> TODO()
                        ExerciseTabs.TAGS, ExerciseTabs.NOTES -> {
                            NewStringItemDialog(currentTab.label, { showNewItemDialog.value = false }) {
                                showNewItemDialog.value = false

                                if (!it.isEmpty()) {
                                    scope.launch(Dispatchers.IO) {
                                        when (currentTab) {
                                            ExerciseTabs.TAGS -> {
                                                AppDatabase.getDao().insertTag(Tag(0, data.id, it))
                                                tags.value = AppDatabase.getDao().getExerciseTags(data.id)
                                            }
                                            ExerciseTabs.NOTES -> {
                                                AppDatabase.getDao().insertNote(Note(0, data.id, it))
                                                notes.value = AppDatabase.getDao().getExerciseNotes(data.id)
                                            }
                                            else -> {}
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseLogs(logs: MutableState<List<Log>>) {

}

@Composable
private fun ExerciseTags(tags: MutableState<List<Tag>>) {
    val scope = rememberCoroutineScope()
    Column(modifier = Modifier.fillMaxHeight().verticalScroll(rememberScrollState())) {
        for (tag in tags.value) {
            Card(modifier = Modifier.wrapContentSize().padding(3.dp), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(7.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(tag.tag, fontSize = 22.sp)
                        Button({ scope.launch(Dispatchers.IO) {
                            AppDatabase.getDao().deleteTag(tag)
                            tags.value = AppDatabase.getDao().getExerciseTags(tag.exerciseId)
                        }}) { Icon(ImageVector.vectorResource(R.drawable.delete_row), "Delete") }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseNotes(notes: MutableState<List<Note>>) {
    val scope = rememberCoroutineScope()
    Column(modifier = Modifier.fillMaxHeight().verticalScroll(rememberScrollState())) {
        for (note in notes.value) {
            Card(modifier = Modifier.wrapContentSize().padding(3.dp), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(7.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(note.note, fontSize = 22.sp)
                        Button({ scope.launch(Dispatchers.IO) {
                            AppDatabase.getDao().deleteNote(note)
                            notes.value = AppDatabase.getDao().getExerciseNotes(note.exerciseId)
                        }}) { Icon(ImageVector.vectorResource(R.drawable.delete_row), "Delete") }
                    }
                }
            }
        }
    }
}