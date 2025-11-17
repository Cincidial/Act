package com.cincidialstudios.act.pages

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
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
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cincidialstudios.act.R
import com.cincidialstudios.act.asFormattedString
import com.cincidialstudios.act.controls.StringItemDialog
import com.cincidialstudios.act.db.AppDatabase
import com.cincidialstudios.act.db.Log
import com.cincidialstudios.act.db.Note
import com.cincidialstudios.act.db.Tag
import com.cincidialstudios.act.utcNow
import kotlinx.coroutines.CoroutineScope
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
                    ExerciseTabs.LOGS -> ExerciseLogs(logs, scope)
                    ExerciseTabs.TAGS -> ExerciseTags(tags)
                    ExerciseTabs.NOTES -> ExerciseNotes(notes)
                }

                if (showNewItemDialog.value) {
                    when (currentTab) {
                        ExerciseTabs.LOGS -> {
                            LogDialog(Log(0, data.id, utcNow(), 0, 0, 0f, 0, ""), { showNewItemDialog.value = false }) {
                                showNewItemDialog.value = false
                                scope.launch(Dispatchers.IO) {
                                    AppDatabase.getDao().insertLog(it)
                                    logs.value = AppDatabase.getDao().getExerciseLogs(data.id)
                                }
                            }
                        }
                        ExerciseTabs.TAGS, ExerciseTabs.NOTES -> {
                            StringItemDialog(currentTab.label, "", { showNewItemDialog.value = false }) {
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
private fun ExerciseLogs(logs: MutableState<List<Log>>, scope: CoroutineScope) {
    val showEditLogDialog = remember { mutableStateOf<Log?>(null) }

    if (showEditLogDialog.value != null) {
        LogDialog(showEditLogDialog.value!!, { showEditLogDialog.value = null }) {
            showEditLogDialog.value = null
            scope.launch(Dispatchers.IO) {
                AppDatabase.getDao().updateLog(it)
                logs.value = AppDatabase.getDao().getExerciseLogs(it.exerciseId)
            }
        }
    }

    Column(modifier = Modifier.fillMaxHeight().verticalScroll(rememberScrollState())) {
        for (log in logs.value.sortedByDescending { it.date }) {
            Card(modifier = Modifier.wrapContentSize().padding(3.dp), shape = RoundedCornerShape(16.dp), onClick = { showEditLogDialog.value = log }) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(7.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(log.date.asFormattedString(), fontSize = 22.sp)
                        Button({ scope.launch(Dispatchers.IO) {
                            AppDatabase.getDao().deleteLog(log)
                            logs.value = AppDatabase.getDao().getExerciseLogs(log.exerciseId)
                        }}) { Icon(ImageVector.vectorResource(R.drawable.delete_row), "Delete") }
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(7.dp), horizontalArrangement = Arrangement.SpaceAround) {
                        OutlinedTextField(
                            state = rememberTextFieldState(log.sets.toString()),
                            label = { Text("Sets") },
                            readOnly = true,
                            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                            modifier = Modifier.width(85.dp).padding(horizontal = 2.dp).focusable(false)
                        )
                        OutlinedTextField(
                            state = rememberTextFieldState(log.reps.toString()),
                            label = { Text("Reps") },
                            readOnly = true,
                            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                            modifier = Modifier.width(85.dp).padding(horizontal = 2.dp).focusable(false)
                        )
                        OutlinedTextField(
                            state = rememberTextFieldState(log.weight.toString()),
                            label = { Text("Lbs") },
                            readOnly = true,
                            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                            modifier = Modifier.width(85.dp).padding(horizontal = 2.dp).focusable(false)
                        )
                        OutlinedTextField(
                            state = rememberTextFieldState(log.seconds.toString()),
                            label = { Text("Sec") },
                            readOnly = true,
                            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                            modifier = Modifier.width(85.dp).padding(horizontal = 2.dp).focusable(false)
                        )
                    }
                    OutlinedTextField(
                        state = rememberTextFieldState(log.note),
                        label = { Text("Note") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().padding(start = 3.dp, end = 3.dp, bottom = 10.dp).focusable(false)
                    )
                }
            }
        }
    }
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

@Composable
fun LogDialog(log: Log, onDismissRequest: () -> Unit, onConfirmation: (log: Log) -> Unit) {
    val setsInput = rememberTextFieldState(log.sets.toString())
    val repsInput = rememberTextFieldState(log.reps.toString())
    val weightInput = rememberTextFieldState(log.weight.toString())
    val secondsInput = rememberTextFieldState(log.seconds.toString())
    val noteInput = rememberTextFieldState(log.note)

    Dialog(onDismissRequest = { onDismissRequest() }) {
        Card(modifier = Modifier.wrapContentHeight().wrapContentWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier.wrapContentWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(text = "Add/Edit Log", fontSize = 21.sp, modifier = Modifier.padding(5.dp))
                Row(modifier = Modifier.fillMaxWidth().padding(7.dp), horizontalArrangement = Arrangement.SpaceAround) {
                    OutlinedTextField(
                        state = setsInput,
                        label = { Text("Sets") },
                        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(75.dp).padding(horizontal = 2.dp)
                    )
                    OutlinedTextField(
                        state = repsInput,
                        label = { Text("Reps") },
                        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(75.dp).padding(horizontal = 2.dp)
                    )
                    OutlinedTextField(
                        state = weightInput,
                        label = { Text("Lbs") },
                        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(75.dp).padding(horizontal = 2.dp)
                    )
                    OutlinedTextField(
                        state = secondsInput,
                        label = { Text("Sec") },
                        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(75.dp).padding(horizontal = 2.dp)
                    )
                }
                OutlinedTextField(
                    state = noteInput,
                    label = { Text("Note") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp)
                )
                Row(modifier = Modifier.fillMaxWidth().padding(7.dp), horizontalArrangement = Arrangement.SpaceAround) {
                    TextButton(onClick = { onDismissRequest() }) { Text("Cancel", color = Color.Red) }
                    Button(onClick = { onConfirmation(Log(
                        log.id,
                        log.exerciseId,
                        log.date,
                        setsInput.text.toString().toInt(),
                        repsInput.text.toString().toInt(),
                        weightInput.text.toString().toFloat(),
                        secondsInput.text.toString().toInt(),
                        noteInput.text.toString()
                    )) }) { Text("Save") }
                }
            }
        }
    }
}