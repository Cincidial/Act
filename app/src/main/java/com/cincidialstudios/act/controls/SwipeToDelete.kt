package com.cincidialstudios.act.controls

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.cincidialstudios.act.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun SwipeToDelete(onDelete: () -> Unit, composable: @Composable () -> Unit) {
    val scope = rememberCoroutineScope()
    val swipeState = rememberSwipeToDismissBoxState()
    val showConfirmation = remember { mutableStateOf(false) }

    if (showConfirmation.value) {
        ConfirmationDialog("Delete?", onDismissRequest = {
            showConfirmation.value = false
            scope.launch(Dispatchers.Main) {
                swipeState.reset()
            }
        }) {
            showConfirmation.value = false
            onDelete()
        }
    }

    SwipeToDismissBox(swipeState, enableDismissFromEndToStart = false, backgroundContent = {
        when (swipeState.dismissDirection) {
            SwipeToDismissBoxValue.StartToEnd -> {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.delete_row),
                    contentDescription = "Remove item",
                    modifier = Modifier.fillMaxSize().background(Color.Red).wrapContentSize(Alignment.CenterStart).padding(12.dp),
                    tint = Color.White
                )
            }
            SwipeToDismissBoxValue.Settled -> {}
            else -> {}
        }
    }, onDismiss = {
        if (it == SwipeToDismissBoxValue.StartToEnd) {
            showConfirmation.value = true
        }
    }) { composable() }
}