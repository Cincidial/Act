package com.cincidialstudios.act.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cincidialstudios.act.R
import com.cincidialstudios.act.asFormattedString
import com.cincidialstudios.act.controls.EntryDialog
import com.cincidialstudios.act.controls.SwipeToDelete
import com.cincidialstudios.act.db.AppDatabase
import com.cincidialstudios.act.db.Dao
import com.cincidialstudios.act.db.Exercise
import com.cincidialstudios.act.db.Routine
import com.cincidialstudios.act.db.Tag
import com.cincidialstudios.act.utcNow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable object Home

private enum class HomeTabs(val label: String, val icon: Int) {
    ROUTINES("Routine", R.drawable.routine),
    EXERCISES("Exercise", R.drawable.exercise),
    TAGS("Filter", R.drawable.tag)
}

@Composable
fun HomePage(onNavigateToRoutine: (id: Int) -> Unit, onNavigateToExercise: (id: Int) -> Unit) {
    val scope = rememberCoroutineScope()
    var currentTab by rememberSaveable { mutableStateOf(HomeTabs.ROUTINES) }
    val showNewItemDialog = remember { mutableStateOf(false) }
    val routines = remember { mutableStateOf(mapOf<Routine, List<Tag>>()) }
    val exercises = remember { mutableStateOf(listOf<Dao.GetAllExercisesWithTagsAndLastDateResult>()) }
    val tags = remember { mutableStateListOf<Pair<String, Boolean>>() }
    val selectedTags = tags.filter { it.second }.map { it.first }.distinct().toHashSet()

    LaunchedEffect(Unit) {
        routines.value = AppDatabase.getDao().getAllRoutinesWithExerciseTags()
        exercises.value = AppDatabase.getDao().getAllExercisesWithTagsAndLastDate()
        tags.addAll(AppDatabase.getDao().getAllTags().map { Pair(it, false) })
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
                if (currentTab != HomeTabs.TAGS) {
                    FloatingActionButton(modifier = Modifier.size(50.dp), onClick = { showNewItemDialog.value = true }) {
                        Icon(ImageVector.vectorResource(R.drawable.float_add), "New")
                    }
                }
            }
        ) { innerPadding ->
            when (currentTab) {
                HomeTabs.ROUTINES -> Routines(routines, selectedTags, scope, onNavigateToRoutine, Modifier.padding(innerPadding))
                HomeTabs.EXERCISES -> Exercises(exercises, selectedTags, scope, onNavigateToExercise, Modifier.padding(innerPadding))
                HomeTabs.TAGS -> Filtering(tags, Modifier.padding(innerPadding))
            }

            if (showNewItemDialog.value) {
                EntryDialog("Add ${currentTab.label}", "", KeyboardOptions(capitalization = KeyboardCapitalization.Words), { showNewItemDialog.value = false }) {
                    showNewItemDialog.value = false

                    if (!it.isEmpty()) {
                        scope.launch(Dispatchers.IO) {
                            when (currentTab) {
                                HomeTabs.ROUTINES -> {
                                    AppDatabase.getDao().insertRoutine(Routine(0, it, "", utcNow()))
                                    routines.value = AppDatabase.getDao().getAllRoutinesWithExerciseTags()
                                }
                                HomeTabs.EXERCISES -> {
                                    AppDatabase.getDao().insertExercise(Exercise(0, it))
                                    exercises.value = AppDatabase.getDao().getAllExercisesWithTagsAndLastDate()
                                }
                                HomeTabs.TAGS -> {}
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Routines(routines: MutableState<Map<Routine, List<Tag>>>, selectedTags: HashSet<String>, scope: CoroutineScope, onNavigateToRoutine: (id: Int) -> Unit, modifier: Modifier) {
    val data = routines.value
        .toList()
        .sortedByDescending { (routine, _) -> routine.lastCompleteDate }
        .filter { pair -> selectedTags.isEmpty() || pair.second.any { it.tag in selectedTags } }

    Column(modifier = modifier.fillMaxHeight().verticalScroll(rememberScrollState())) {
        for (pair in data) {
            SwipeToDelete({ scope.launch(Dispatchers.IO) {
                AppDatabase.getDao().deleteRoutine(pair.first)
                routines.value = AppDatabase.getDao().getAllRoutinesWithExerciseTags()
            } }) {
                Card(modifier = Modifier.wrapContentSize().padding(3.dp), shape = RoundedCornerShape(16.dp), onClick = { onNavigateToRoutine(pair.first.id) }) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(7.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(pair.first.name, fontSize = 22.sp)
                            Text(pair.first.lastCompleteDate.asFormattedString(), fontSize = 20.sp)
                        }
                        FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            for (tag in pair.second.map { it.tag }.distinct()) {
                                FilterChip(enabled = false, selected = tag in selectedTags, onClick = {}, label = { Text(tag) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Exercises(exercises: MutableState<List<Dao.GetAllExercisesWithTagsAndLastDateResult>>, selectedTags: HashSet<String>, scope: CoroutineScope, onNavigateToExercise: (id: Int) -> Unit, modifier: Modifier) {
    val data = exercises.value
        .sortedByDescending { it.date }
        .groupBy { it.id }
        .map { (_, value) -> Pair(
            value[0],
            value.filter { it.tag != null }.map { it.tag!! }.distinct()
        ) }
        .filter { pair -> selectedTags.isEmpty() || pair.second.any { it in selectedTags } }

    LazyColumn(modifier = modifier.fillMaxHeight()) {
        itemsIndexed(data, key = { _, pair -> pair.first.id }) { _, pair ->
            SwipeToDelete({ scope.launch(Dispatchers.IO) {
                AppDatabase.getDao().deleteExercise(Exercise(pair.first.id, pair.first.name))
                exercises.value = AppDatabase.getDao().getAllExercisesWithTagsAndLastDate()
            } }) {
                Card(modifier = Modifier.wrapContentSize().padding(3.dp), shape = RoundedCornerShape(16.dp), onClick = { onNavigateToExercise(pair.first.id) }) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(7.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(pair.first.name, fontSize = 22.sp)
                            Text(pair.first.date?.asFormattedString() ?: "Never", fontSize = 20.sp)
                        }
                        FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            for (tag in pair.second) {
                                FilterChip(enabled = false, selected = tag in selectedTags, onClick = { onNavigateToExercise(pair.first.id) }, label = { Text(tag) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Filtering(tags: SnapshotStateList<Pair<String, Boolean>>, modifier: Modifier) {
    FlowRow(modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        tags.forEachIndexed { i, pair ->
            FilterChip(
                selected = pair.second,
                onClick = { tags[i] = pair.copy(second = !pair.second) },
                label = { Text(pair.first, fontSize = 20.sp) }
            )
        }
    }
}