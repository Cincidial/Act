package com.cincidialstudios.act.pages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cincidialstudios.act.R
import com.cincidialstudios.act.controls.EntryDialog
import com.cincidialstudios.act.db.AppDatabase
import com.cincidialstudios.act.db.Dao
import com.cincidialstudios.act.db.Exercise
import com.cincidialstudios.act.db.Routine
import com.cincidialstudios.act.utcNow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable data class RoutinePageData(val id: Int)

@Composable
fun RoutinePage(data: RoutinePageData) {
    val scope = rememberCoroutineScope()
    val showEditNameDialog = remember { mutableStateOf(false) }
    val showNewItemDialog = remember { mutableStateOf(false) }
    val allExercises = remember { mutableStateOf(listOf<Dao.GetAllExercisesWithTagsAndLastDateResult>()) }
    val routine = remember { mutableStateOf(Routine(0, "Title", "Loading", utcNow())) }
    val exercises = remember { mutableStateOf(listOf<Dao.GetRoutineExercisesResult>()) }
    val exerciseSelection = allExercises.value.filter { x -> !exercises.value.any { it.exerciseId == x.id } }

    LaunchedEffect(Unit) {
        allExercises.value = AppDatabase.getDao().getAllExercisesWithTagsAndLastDate()
        routine.value = AppDatabase.getDao().getRoutine(data.id)
        exercises.value = AppDatabase.getDao().getRoutineExercises(data.id)
    }

    Scaffold(modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(modifier = Modifier.size(50.dp), onClick = { showNewItemDialog.value = true }) {
                Icon(ImageVector.vectorResource(R.drawable.float_add), "New")
            }
        }
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding)) {
            Text(routine.value.name, fontSize = 26.sp, modifier = Modifier.fillMaxWidth().clickable { showEditNameDialog.value = true })
            HorizontalDivider()

            if (showEditNameDialog.value) {
                EntryDialog(
                    "Edit Name",
                    routine.value.name,
                    KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    { showEditNameDialog.value = false }
                ) {
                    scope.launch(Dispatchers.IO) {
                        routine.value = routine.value.copy(name = it)
                        AppDatabase.getDao().updateRoutine(routine.value)
                        showEditNameDialog.value = false
                    }
                }
            }

            // Display exercises here

            if (showNewItemDialog.value) {
                // Show a dialog to select an exercise here
                showNewItemDialog.value = false
            }
        }
    }
}

@Composable
private fun ExerciseSelectorDialog(selection: List<Dao.GetAllExercisesWithTagsAndLastDateResult>, onDismiss: () -> Unit, onSelect: (exerciseId: Int) -> Unit) {
    Dialog(onDismissRequest = onDismiss) {

    }
}