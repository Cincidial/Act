package com.cincidialstudios.act.controls

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.Dp

@Composable
inline fun<T> LazyCardColumn(data: List<T>, noinline key: ((Int, T) -> Any)?, noinline onDelete: (T) -> Unit, crossinline cardClick: (T) -> Unit = {}, crossinline composable: @Composable (T) -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxHeight()) {
        itemsIndexed(data, key = key) { _, it ->
            SwipeToDelete({ onDelete(it) }) {
                Card(modifier = Modifier.fillMaxWidth(),
                    shape = RectangleShape,
                    border = BorderStroke(Dp.Hairline, Color.Green),
                    onClick = { cardClick(it) }) {
                    composable(it)
                }
            }
        }
    }
}