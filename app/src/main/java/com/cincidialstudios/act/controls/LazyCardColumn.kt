package com.cincidialstudios.act.controls

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
inline fun<T> LazyCardColumn(
    data: List<T>,
    noinline key: ((Int, T) -> Any)?,
    noinline onDelete: (T) -> Unit,
    state: LazyListState = rememberLazyListState(),
    crossinline cardClick: (T) -> Unit = {},
    crossinline composable: @Composable (T) -> Unit
) {
    LazyColumn(state = state, modifier = Modifier.fillMaxHeight().padding(horizontal = 8.dp)) {
        itemsIndexed(data, key = key) { _, it ->
            SwipeToDelete({ onDelete(it) }) {
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                    shape = RectangleShape,
                    border = BorderStroke(Dp.Hairline, Color.Green),
                    onClick = { cardClick(it) }) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).padding(7.dp)) {
                        composable(it)
                    }
                }
            }
        }
    }
}