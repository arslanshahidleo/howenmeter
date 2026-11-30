package com.nordcab.meter.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import kotlin.math.roundToInt

/** Drag confirmation only. A tap, cancelled gesture or disabled state cannot trigger a trip command. */
@Composable
internal fun SwipeTripControl(label: String, enabled: Boolean, color: Color, modifier: Modifier = Modifier, onConfirm: () -> Unit) {
    var offset by remember { mutableFloatStateOf(0f) }
    val latestConfirm by rememberUpdatedState(onConfirm)
    BoxWithConstraints(modifier.height(56.dp).background(if (enabled) color.copy(alpha = 0.10f) else Color(0xFFF0E5E8), RoundedCornerShape(10.dp))) {
        val travel = with(LocalDensity.current) { (maxWidth - 56.dp).toPx().coerceAtLeast(0f) }
        LaunchedEffect(label, enabled, travel) { offset = 0f }
        Box(Modifier.fillMaxSize().semantics(mergeDescendants = true) {
            contentDescription = label
            stateDescription = if (enabled) "Swipe right to confirm" else "Unavailable"
            if (!enabled) disabled()
        }.pointerInput(label, enabled, travel) {
            if (enabled) detectHorizontalDragGestures(
                onDragStart = { offset = 0f },
                onDragCancel = { offset = 0f },
                onDragEnd = {
                    val confirmed = travel > 0f && offset >= travel * 0.6f
                    offset = 0f
                    if (confirmed) latestConfirm()
                },
                onHorizontalDrag = { change, delta -> change.consume(); offset = (offset + delta).coerceIn(0f, travel) },
            )
        }, contentAlignment = Alignment.Center) {
            Text(label, Modifier.padding(start = 42.dp, end = 4.dp), color = if (enabled) color else Color(0xFF79555E), fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Box(Modifier.align(Alignment.CenterStart).offset { IntOffset(offset.roundToInt(),0) }.padding(4.dp).size(48.dp).background(if (enabled) color else Color(0xFFC8A6AE), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                Text("»", color = Color.White, fontSize = 28.sp)
            }
        }
    }
}

/** One control driven by acknowledged trip state. Opening configuration does not mark a trip active. */
@Composable
internal fun TripSwipeButton(active: Boolean, enabled: Boolean, modifier: Modifier = Modifier, onStart: () -> Unit, onStop: () -> Unit) {
    SwipeTripControl(
        label = if (active) "Stop trip" else "Start trip",
        enabled = enabled,
        color = if (active) Color(0xFFB92337) else Color(0xFF047857),
        modifier = modifier,
        onConfirm = if (active) onStop else onStart,
    )
}
