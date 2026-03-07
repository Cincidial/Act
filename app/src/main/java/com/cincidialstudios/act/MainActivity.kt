package com.cincidialstudios.act

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.cincidialstudios.act.db.AppDatabase
import com.cincidialstudios.act.pages.ExercisePage
import com.cincidialstudios.act.pages.ExercisePageData
import com.cincidialstudios.act.pages.Home
import com.cincidialstudios.act.pages.HomePage
import com.cincidialstudios.act.pages.RoutinePage
import com.cincidialstudios.act.pages.RoutinePageData
import com.cincidialstudios.act.ui.theme.ActTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppDatabase.buildDb(this)

        enableEdgeToEdge()
        setContent {
            ActTheme {
                ActApp()
            }
        }
    }
}

@Composable
fun ActApp() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Home) {
        composable<Home> { HomePage(
            onNavigateToRoutine = { id -> navController.navigate(route = RoutinePageData(id)) },
            onNavigateToExercise = { id -> navController.navigate(route = ExercisePageData(id)) }) }
        composable<RoutinePageData> { x -> RoutinePage(
            data = x.toRoute(),
            onNavigateToExercise = { id -> navController.navigate(route = ExercisePageData(id)) },
            onNavigateBack = { navController.popBackStack() } )}
        composable<ExercisePageData> { x -> ExercisePage(x.toRoute()) }
    }
}