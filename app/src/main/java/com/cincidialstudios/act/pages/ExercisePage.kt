package com.cincidialstudios.act.pages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cincidialstudios.act.R
import com.cincidialstudios.act.controls.ConfirmationDialog
import com.cincidialstudios.act.controls.EntryDialog
import com.cincidialstudios.act.controls.ExerciseDataEntryField
import com.cincidialstudios.act.controls.LazyCardColumn
import com.cincidialstudios.act.db.AppDatabase
import com.cincidialstudios.act.db.Exercise
import com.cincidialstudios.act.db.Log
import com.cincidialstudios.act.db.Note
import com.cincidialstudios.act.db.Tag
import com.cincidialstudios.act.utcNow
import com.cincidialstudios.act.utcToLocalFormattedString
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable data class ExercisePageData(val id: Int)

private enum class ExerciseTabs(val label: String, val icon: Int, val capitalization: KeyboardCapitalization) {
    LOGS("Logs", R.drawable.log, KeyboardCapitalization.Words),
    TAGS("Tags", R.drawable.tag, KeyboardCapitalization.Words),
    NOTES("Notes", R.drawable.note, KeyboardCapitalization.Sentences),
}

private enum class ExerciseLogData(val label: String, val keyboard: KeyboardType, val getter: (log: Log) -> String, val setter: (log: Log, value: String) -> Log) {
    SETS("Sets", KeyboardType.Number, { it.sets.toString() }, { log, value -> log.copy(sets = value.toIntOrNull() ?: 0) }),
    REPS("Reps", KeyboardType.Number, { it.reps.toString() }, { log, value -> log.copy(reps = value.toIntOrNull() ?: 0) }),
    WEIGHT("Lbs", KeyboardType.Number, { it.weight.toString() }, { log, value -> log.copy(weight = value.toFloatOrNull() ?: 0f) }),
    SECONDS("Sec", KeyboardType.Number, { it.seconds.toString() }, { log, value -> log.copy(seconds = value.toIntOrNull() ?: 0) }),
    NOTE("Note", KeyboardType.Text, { it.note }, { log, value -> log.copy(note = value) }),
}
private val nonNoteDataTypes = ExerciseLogData.entries.filter { logData -> logData != ExerciseLogData.NOTE }

@Composable
fun ExercisePage(data: ExercisePageData) {
    val scope = rememberCoroutineScope()
    var currentTab by rememberSaveable { mutableStateOf(ExerciseTabs.LOGS) }
    val showEditNameDialog = remember { mutableStateOf(false) }
    val showNewItemDialog = remember { mutableStateOf(false) }
    val showClearLogsConfirmation = remember { mutableStateOf(false) }
    val exercise = remember { mutableStateOf(Exercise(0, "Loading")) }
    val tags = remember { mutableStateOf(listOf<Tag>()) }
    val logs = remember { mutableStateOf(listOf<Log>()) }
    val notes = remember { mutableStateOf(listOf<Note>()) }

    val logsListState = rememberLazyListState()
    val tagsListState = rememberLazyListState()
    val notesListState = rememberLazyListState()

    LaunchedEffect(Unit) {
        exercise.value = AppDatabase.getDao().getExercise(data.id)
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
                FloatingActionButton(modifier = Modifier.size(50.dp), onClick = {
                    if (currentTab == ExerciseTabs.LOGS) {
                        scope.launch(Dispatchers.IO) {
                            val latestLog = logs.value.firstOrNull() ?: Log(0, data.id, utcNow(), 0, 0, 0f, 0, "")
                            AppDatabase.getDao().insertLog(Log(0, data.id, utcNow(), latestLog.sets, latestLog.reps, latestLog.weight, latestLog.seconds, ""))
                            val newLogs = AppDatabase.getDao().getExerciseLogs(data.id)
                            withContext(Dispatchers.Main) {
                                logs.value = newLogs
                                if (newLogs.isNotEmpty()) {
                                    logsListState.animateScrollToItem(0)
                                }
                            }
                        }
                    } else {
                        showNewItemDialog.value = true
                    }
                }) {
                    Icon(ImageVector.vectorResource(R.drawable.float_add), "New")
                }
            }
        ) { innerPadding ->
            Column(Modifier.padding(innerPadding)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        exercise.value.name,
                        fontSize = 26.sp,
                        modifier = Modifier.weight(1f, fill = false).clickable { showEditNameDialog.value = true }
                    )
                    Button(onClick = { showClearLogsConfirmation.value = true }) {
                        Text("Clear Logs")
                    }
                }

                if (showEditNameDialog.value) {
                    EntryDialog(
                        "Edit Name",
                        exercise.value.name,
                        KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        { showEditNameDialog.value = false }
                    ) {
                        scope.launch(Dispatchers.IO) {
                            exercise.value = exercise.value.copy(name = it)
                            AppDatabase.getDao().updateExercise(exercise.value)
                            showEditNameDialog.value = false
                        }
                    }
                }

                if (showClearLogsConfirmation.value) {
                    ConfirmationDialog(
                        "Clear all logs?",
                        onDismissRequest = { showClearLogsConfirmation.value = false },
                        onConfirmation = {
                            showClearLogsConfirmation.value = false
                            scope.launch(Dispatchers.IO) {
                                AppDatabase.getDao().deleteExerciseLogs(data.id)
                                val newLogs = AppDatabase.getDao().getExerciseLogs(data.id)
                                withContext(Dispatchers.Main) {
                                    logs.value = newLogs
                                }
                            }
                        }
                    )
                }

                when (currentTab) {
                    ExerciseTabs.LOGS -> ExerciseLogs(logs, scope, logsListState)
                    ExerciseTabs.TAGS -> ExerciseTags(tags, scope, tagsListState)
                    ExerciseTabs.NOTES -> ExerciseNotes(notes, scope, notesListState)
                }

                if (showNewItemDialog.value && currentTab != ExerciseTabs.LOGS) {
                    EntryDialog("Add ${currentTab.label}", "", KeyboardOptions(capitalization = currentTab.capitalization), { showNewItemDialog.value = false }) {
                        showNewItemDialog.value = false

                        if (it.isNotEmpty()) {
                            scope.launch(Dispatchers.IO) {
                                when (currentTab) {
                                    ExerciseTabs.TAGS -> {
                                        AppDatabase.getDao().insertTag(Tag(0, data.id, it))
                                        val newTags = AppDatabase.getDao().getExerciseTags(data.id)
                                        withContext(Dispatchers.Main) {
                                            tags.value = newTags
                                            if (newTags.isNotEmpty()) {
                                                tagsListState.animateScrollToItem(0)
                                            }
                                        }
                                    }
                                    ExerciseTabs.NOTES -> {
                                        AppDatabase.getDao().insertNote(Note(0, data.id, it))
                                        val newNotes = AppDatabase.getDao().getExerciseNotes(data.id)
                                        withContext(Dispatchers.Main) {
                                            notes.value = newNotes
                                            if (newNotes.isNotEmpty()) {
                                                notesListState.animateScrollToItem(0)
                                            }
                                        }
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

@Composable
private fun ExerciseLogs(logs: MutableState<List<Log>>, scope: CoroutineScope, listState: LazyListState) {
    val showEditLogDialog = remember { mutableStateOf<Pair<ExerciseLogData, Log>?>(null) }
    if (showEditLogDialog.value != null) {
        EntryDialog(
            showEditLogDialog.value!!.first.label,
            showEditLogDialog.value!!.first.getter(showEditLogDialog.value!!.second),
            KeyboardOptions(capitalization = ExerciseTabs.LOGS.capitalization, keyboardType = showEditLogDialog.value!!.first.keyboard),
            { showEditLogDialog.value = null }
        ) {
            scope.launch(Dispatchers.IO) {
                AppDatabase.getDao().updateLog(showEditLogDialog.value!!.first.setter(showEditLogDialog.value!!.second, it))
                logs.value = AppDatabase.getDao().getExerciseLogs(showEditLogDialog.value!!.second.exerciseId)

                showEditLogDialog.value = null
            }
        }
    }

    LazyCardColumn(
        data = logs.value,
        key = { _, log -> log.id },
        state = listState,
        onDelete = {
            scope.launch(Dispatchers.IO) {
                AppDatabase.getDao().deleteLog(it)
                val newLogs = AppDatabase.getDao().getExerciseLogs(it.exerciseId)
                withContext(Dispatchers.Main) {
                    logs.value = newLogs
                }
            }
        }) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(it.date.utcToLocalFormattedString(), fontSize = 22.sp)
                Spacer(Modifier.padding(horizontal = 3.dp))
                ExerciseDataEntryField(ExerciseLogData.NOTE.getter(it).ifEmpty { ExerciseLogData.NOTE.label }, Modifier.fillMaxWidth()) {
                    showEditLogDialog.value = Pair(ExerciseLogData.NOTE, it)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                nonNoteDataTypes.forEach { type ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(type.label)
                        ExerciseDataEntryField(type.getter(it), Modifier.width(85.dp)) {
                            showEditLogDialog.value = Pair(type, it)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseTags(tags: MutableState<List<Tag>>, scope: CoroutineScope, listState: LazyListState) {
    val showEditLogDialog = remember { mutableStateOf<Tag?>(null) }
    if (showEditLogDialog.value != null) {
        EntryDialog(
            "Edit ${showEditLogDialog.value!!.tag}",
            showEditLogDialog.value!!.tag,
            KeyboardOptions(capitalization = ExerciseTabs.TAGS.capitalization),
            { showEditLogDialog.value = null }
        ) {
            scope.launch(Dispatchers.IO) {
                AppDatabase.getDao().updateTag(showEditLogDialog.value!!.copy(tag = it))
                val newTags = AppDatabase.getDao().getExerciseTags(showEditLogDialog.value!!.exerciseId)
                withContext(Dispatchers.Main) {
                    tags.value = newTags
                }
                showEditLogDialog.value = null
            }
        }
    }

    LazyCardColumn(
        data = tags.value,
        key = { _, tag -> tag.id },
        state = listState,
        onDelete = {
            scope.launch(Dispatchers.IO) {
                AppDatabase.getDao().deleteTag(it)
                val newTags = AppDatabase.getDao().getExerciseTags(it.exerciseId)
                withContext(Dispatchers.Main) {
                    tags.value = newTags
                }
            }
        },
        cardClick = { showEditLogDialog.value = it }
    ) { Text(it.tag, fontSize = 22.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
}

@Composable
private fun ExerciseNotes(notes: MutableState<List<Note>>, scope: CoroutineScope, listState: LazyListState) {
    val showEditLogDialog = remember { mutableStateOf<Note?>(null) }
    if (showEditLogDialog.value != null) {
        EntryDialog(
            "Edit Note",
            showEditLogDialog.value!!.note,
            KeyboardOptions(capitalization = ExerciseTabs.NOTES.capitalization),
            { showEditLogDialog.value = null }
        ) {
            scope.launch(Dispatchers.IO) {
                AppDatabase.getDao().updateNote(showEditLogDialog.value!!.copy(note = it))
                val newNotes = AppDatabase.getDao().getExerciseNotes(showEditLogDialog.value!!.exerciseId)
                withContext(Dispatchers.Main) {
                    notes.value = newNotes
                }
                showEditLogDialog.value = null
            }
        }
    }

    LazyCardColumn(
        data = notes.value,
        key = { _, note -> note.id },
        state = listState,
        onDelete = {
            scope.launch(Dispatchers.IO) {
                AppDatabase.getDao().deleteNote(it)
                val newNotes = AppDatabase.getDao().getExerciseNotes(it.exerciseId)
                withContext(Dispatchers.Main) {
                    notes.value = newNotes
                }
            }
        },
        cardClick = { showEditLogDialog.value = it }
    ) { Text(it.note, fontSize = 22.sp, modifier = Modifier.fillMaxWidth()) }
}
