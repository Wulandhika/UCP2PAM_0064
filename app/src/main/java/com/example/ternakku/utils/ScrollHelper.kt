package com.example.ternakku.utils

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

@Composable
fun rememberScrollStep(): Float {
    val density = LocalDensity.current

    return with(density) {
        180.dp.toPx()
    }
}

// Untuk LazyColumn
suspend fun LazyListState.scrollBertahap(
    jarak: Float
) {
    animateScrollBy(jarak)
}

// Untuk Column dengan verticalScroll
suspend fun ScrollState.scrollBertahap(
    jarak: Float
) {
    val target = (value + jarak.toInt())
        .coerceIn(0, maxValue)

    animateScrollTo(target)
}