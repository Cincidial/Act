package com.cincidialstudios.act.controls

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TagText(tag: String) {
    Text(tag, fontSize = 18.sp, modifier = Modifier.border(Dp.Hairline, Color.White, shape = RoundedCornerShape(25)).padding(6.dp))
}