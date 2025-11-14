package com.cincidialstudios.act.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cincidialstudios.act.R
import com.cincidialstudios.act.asFormattedString
import com.cincidialstudios.act.db.AppDatabase
import com.cincidialstudios.act.db.Exercise
import com.cincidialstudios.act.db.Routine
import com.cincidialstudios.act.db.Tag
import com.cincidialstudios.act.utcNow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.android.awaitFrame
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable object Home

private enum class HomeTabs(val label: String, val icon: Int) {
    ROUTINES("Routine", R.drawable.routine),
    EXERCISES("Exercise", R.drawable.exercise),
}

@Composable
fun HomePage() {
    val scope = rememberCoroutineScope()
    var currentTab by rememberSaveable { mutableStateOf(HomeTabs.ROUTINES) }
    val showNewItemDialog = remember { mutableStateOf(false) }
    val routines = remember { mutableStateOf(mapOf<Routine, List<Tag>>()) }

    LaunchedEffect(Unit) {
        routines.value = AppDatabase.getDao().getAllRoutinesWithExerciseTags()
    }

    NavigationSuiteScaffold(navigationSuiteItems = {
            HomeTabs.entries.forEach {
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
            when (currentTab) {
                HomeTabs.ROUTINES -> Routines(routines, Modifier.padding(innerPadding))
                HomeTabs.EXERCISES -> {}
            }

            if (showNewItemDialog.value) {
                NewItemDialog(currentTab.label, { showNewItemDialog.value = false }) {
                    showNewItemDialog.value = false

                    if (!it.isEmpty()) {
                        scope.launch(Dispatchers.IO) {
                            when (currentTab) {
                                HomeTabs.ROUTINES -> {
                                    AppDatabase.getDao().insertRoutine(Routine(0, it, "", utcNow()))
                                    routines.value = AppDatabase.getDao().getAllRoutinesWithExerciseTags()
                                }
                                HomeTabs.EXERCISES -> AppDatabase.getDao().insertExercise(Exercise(0, it))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Routines(routines: MutableState<Map<Routine, List<Tag>>>, modifier: Modifier) {
    Column(modifier = modifier.fillMaxHeight().verticalScroll(rememberScrollState())) {
        for (pair in routines.value.toList().sortedByDescending { (routine, _) -> routine.lastCompleteDate }) {
            Card(modifier = Modifier.wrapContentSize().padding(3.dp), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(7.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(pair.first.name, fontSize = 22.sp)
                        Text(pair.first.lastCompleteDate.asFormattedString(), fontSize = 20.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        for (tag in pair.second) {
                            Card(modifier = Modifier.wrapContentSize().padding(3.dp).background(color = Color.Yellow), shape = RoundedCornerShape(16.dp)) {
                                Text(tag.tag)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NewItemDialog(title: String, onDismissRequest: () -> Unit, onConfirmation: (name: String) -> Unit) {
    val input = rememberTextFieldState()
    val focusRequester = remember { FocusRequester() }

    Dialog(onDismissRequest = { onDismissRequest() }) {
        Card(modifier = Modifier.wrapContentHeight().wrapContentWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier.wrapContentWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(text = "Add a New $title", fontSize = 21.sp, modifier = Modifier.padding(5.dp))
                OutlinedTextField(
                    state = input,
                    label = { Text("Name") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.focusRequester(focusRequester)
                )
                Row(modifier = Modifier.fillMaxWidth().padding(7.dp), horizontalArrangement = Arrangement.SpaceAround) {
                    TextButton(onClick = { onDismissRequest() }) { Text("Cancel", color = Color.Red) }
                    Button(onClick = { onConfirmation(input.text.toString()) }) { Text("Add") }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        awaitFrame()
        focusRequester.requestFocus()
    }
}