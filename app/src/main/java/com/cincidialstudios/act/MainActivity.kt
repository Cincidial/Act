package com.cincidialstudios.act

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.cincidialstudios.act.ui.theme.ActTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ActTheme {
                ActApp()
            }
        }
    }
}

private enum pages

private enum class HomeTabs(val label: String, val icon: Int) {
    ROUTINES("Routines", R.drawable.routine),
    EXERCISES("Exercises", R.drawable.exercise),
}

@Composable
fun ActApp() {
    var currentPage =
}

@Composable
fun Home() {
    var currentTab by rememberSaveable { mutableStateOf(HomeTabs.ROUTINES) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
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
                FloatingActionButton(
                    modifier = Modifier.size(50.dp),
                    onClick = {  }
                ) { Icon(ImageVector.vectorResource(R.drawable.float_add), "New") }
            }) { innerPadding ->
            Greeting(
                name = "Android",
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}