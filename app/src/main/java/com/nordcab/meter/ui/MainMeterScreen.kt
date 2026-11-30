package com.nordcab.meter.ui

import androidx.activity.compose.BackHandler
import androidx.compose.ui.res.painterResource
import com.nordcab.meter.R
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nordcab.meter.ui.theme.NordCabRed

private val Ink = Color(0xFF080808)
private val Secondary = Color(0xFF222222)
private val Paper = Color(0xFFF7F9FC)
private val MeterPanelBackground = Color.White

data class MeterDisplayValues(val fare: String, val distance: String, val duration: String, val tariff: String, val estimate: EstimateSample? = null, val tariffOptions: List<PassengerTariffOption> = emptyList(), val operations: OperationsDisplay = OperationsDisplay(), val speed: String? = null, val previewShiftControls: Boolean = false)

private enum class ShiftPrompt { Required, Start, End }

/** Presentation only. Unavailable measurements stay unavailable until authoritative state exists. */
@Composable
fun MainMeterScreen(locationMessage: String, displayValues: MeterDisplayValues? = null, mapContent: @Composable (Boolean) -> Unit) {
    var estimateOpen by remember { mutableStateOf(false) }
    var information by remember { mutableStateOf<OperationsPage?>(null) }
    val previewShiftControls = displayValues?.previewShiftControls == true
    var previewShiftStarted by rememberSaveable { mutableStateOf(false) }
    val shiftStarted = previewShiftControls && previewShiftStarted
    var shiftPrompt by remember { mutableStateOf<ShiftPrompt?>(null) }
    var tariffChoiceOpen by remember { mutableStateOf(false) }
    val onShiftClick = { shiftPrompt = if (shiftStarted) ShiftPrompt.End else ShiftPrompt.Start }
    val onTripStart = {
        if (shiftStarted) tariffChoiceOpen = true else shiftPrompt = ShiftPrompt.Required
    }
    information?.let { page ->
        OperationsDialog(page, displayValues?.operations ?: OperationsDisplay(), { information = it }, { information = null })
        return
    }
    shiftPrompt?.let { prompt ->
        val required = prompt == ShiftPrompt.Required
        val ending = prompt == ShiftPrompt.End
        AlertDialog(
            onDismissRequest = { shiftPrompt = null },
            title = { Text(when (prompt) {
                ShiftPrompt.Required -> "Start a shift first"
                ShiftPrompt.Start -> "Start shift?"
                ShiftPrompt.End -> "End shift?"
            }) },
            text = { Text(when {
                !previewShiftControls -> "Sign in and connect an authorised shift service before starting a shift."
                required -> "Open a shift before starting a trip."
                ending -> "End the current test shift?"
                else -> "Open a test shift on this meter preview?"
            }) },
            confirmButton = {
                TextButton(onClick = {
                    when {
                        !previewShiftControls -> shiftPrompt = null
                        required -> shiftPrompt = ShiftPrompt.Start
                        else -> {
                            previewShiftStarted = !ending
                            shiftPrompt = null
                        }
                    }
                }) {
                    Text(when {
                        !previewShiftControls -> "OK"
                        required -> "Start Shift"
                        ending -> "Confirm End Shift"
                        else -> "Confirm Start Shift"
                    })
                }
            },
            dismissButton = { TextButton(onClick = { shiftPrompt = null }) { Text("Cancel") } },
        )
    }
    if (tariffChoiceOpen && shiftStarted) {
        TariffChoiceDialog(displayValues?.tariffOptions.orEmpty()) { tariffChoiceOpen = false }
    }
    BackHandler(estimateOpen) { estimateOpen = false }
    Surface(color = Paper, contentColor = Ink) {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
            val wide = maxWidth >= 1000.dp
            Column(Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxWidth().background(Color.White)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("LOCATION · $locationMessage", color = Secondary, fontSize = 11.sp, maxLines = 1, modifier = Modifier.weight(1f))
                        Text(if (displayValues != null) "DESIGN PREVIEW · DUMMY VALUES" else "DEVELOPMENT PREVIEW", color = Secondary, fontSize = 10.sp, letterSpacing = 0.7.sp)
                    }
                    HorizontalDivider(color = Color(0xFFE2E8F0))
                    Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = NordCabRed, shape = RoundedCornerShape(4.dp)) {
                            Text("N", Modifier.padding(horizontal = 8.dp, vertical = 3.dp), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(9.dp))
                        Text("NORD", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Text("CAB", color = NordCabRed, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        if (wide) {
                            Spacer(Modifier.width(20.dp))
                            Text("FLEET · VEHICLE NOT ASSIGNED", color = Secondary, fontSize = 11.sp)
                        }
                        Spacer(Modifier.weight(1f))
                        Text("Phone not connected", color = Secondary, fontSize = 12.sp)
                        if (wide) {
                            Spacer(Modifier.width(20.dp))
                            Text("Terminal not connected", color = Secondary, fontSize = 12.sp)
                        }
                    }
                    HorizontalDivider(color = Color(0xFFE2E8F0))
                }
                if (wide) {
                    Row(Modifier.weight(1f)) {
                        MeterConsole(Modifier.fillMaxWidth(0.4f).fillMaxHeight(), displayValues = displayValues, shiftStarted = shiftStarted, onShiftClick = onShiftClick, onTripStart = onTripStart) { information = it }
                        Box(Modifier.weight(1f).fillMaxHeight()) {
                            MapArea({ mapContent(estimateOpen) }) { estimateOpen = true }
                            if (estimateOpen) Box(Modifier.fillMaxSize().background(Ink.copy(alpha = 0.18f)).clickable { estimateOpen = false })
                            androidx.compose.animation.AnimatedVisibility(
                                visible = estimateOpen,
                                modifier = Modifier.align(Alignment.CenterEnd),
                                enter = slideInHorizontally { it },
                                exit = slideOutHorizontally { it },
                            ) {
                                EstimatePanel(Modifier.width(374.dp).fillMaxHeight(), displayValues?.estimate) { estimateOpen = false }
                            }
                        }
                    }
                } else {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        MeterConsole(Modifier.fillMaxWidth(), scrollable = false, displayValues = displayValues, shiftStarted = shiftStarted, onShiftClick = onShiftClick, onTripStart = onTripStart) { information = it }
                        Box(Modifier.fillMaxWidth().height(360.dp)) { MapArea({ mapContent(estimateOpen) }) { estimateOpen = true } }
                    }
                    if (estimateOpen) {
                        Dialog(onDismissRequest = { estimateOpen = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
                            EstimatePanel(Modifier.fillMaxWidth().padding(16.dp).heightIn(max = 620.dp), displayValues?.estimate) { estimateOpen = false }
                        }
                    }
                }
            }
        }
    }

}

@Composable
private fun MeterConsole(
    modifier: Modifier,
    scrollable: Boolean = true,
    displayValues: MeterDisplayValues? = null,
    shiftStarted: Boolean,
    onShiftClick: () -> Unit,
    onTripStart: () -> Unit,
    onInformation: (OperationsPage) -> Unit,
) {
    var moreOpen by remember { mutableStateOf(false) }
    val panel = modifier.background(MeterPanelBackground)
    BoxWithConstraints(panel) {
    val compactHeight = maxHeight < 360.dp
    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = if (compactHeight) 4.dp else 16.dp)) {
        val details = if (scrollable && !compactHeight) Modifier.weight(1f) else Modifier
        Column(details, verticalArrangement = Arrangement.spacedBy(if (compactHeight) 2.dp else 12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("FARE", color = Secondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Button(
                    onClick = onShiftClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (shiftStarted) NordCabRed else Color(0xFF087A45),
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(if (shiftStarted) "End Shift" else "Start Shift", fontWeight = FontWeight.Bold)
                }
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(displayValues?.fare ?: "—", color = Ink, fontSize = 50.sp, lineHeight = 54.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, maxLines = 1)
                Text(" NOK", Modifier.padding(bottom = 6.dp), color = Color(0xFF181818), fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Text("Meter not commissioned", color = Secondary, fontSize = 12.sp)
            HorizontalDivider(color = Color(0xFFEDF1F6))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Metric(displayValues?.distance ?: "— km", "DISTANCE", R.drawable.ic_meter_location, Modifier.weight(1f))
                Metric(displayValues?.speed ?: displayValues?.duration ?: "—", if (displayValues?.speed != null) "SPEED" else "DURATION", R.drawable.ic_meter_clock, Modifier.weight(1f))
            }
            Text(if (displayValues != null) "Sample tariff · ${displayValues.tariff}" else "No active tariff", color = Secondary, fontSize = 14.sp)

        }
        if (!compactHeight) {
        if (!scrollable) Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TripSwipeButton(active = false, enabled = true, modifier = Modifier.fillMaxWidth(), onStart = onTripStart, onStop = {})
        }

        HorizontalDivider(color = Color(0xFFEDF1F6))
        Row(Modifier.fillMaxWidth().padding(top = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("History", "Shift", "More").forEach { label ->
                Box {
                TextButton(onClick = {
                    when (label) {
                        "History" -> onInformation(OperationsPage.HISTORY)
                        "Shift" -> onInformation(OperationsPage.SHIFT)
                        else -> moreOpen = true
                    }
                }) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val icon = when (label) { "History" -> R.drawable.ic_meter_clock; "Shift" -> R.drawable.ic_meter_shift; else -> R.drawable.ic_meter_more }
                        Icon(painterResource(icon), null, Modifier.size(21.dp), tint = Secondary)
                        Spacer(Modifier.height(5.dp))
                        Text(label, color = Secondary, fontSize = 11.sp)
                    }
                }
                if (label == "More") DropdownMenu(expanded = moreOpen, onDismissRequest = { moreOpen = false }) {
                    listOf("Driver profile" to OperationsPage.PROFILE, "Earnings" to OperationsPage.EARNINGS, "Shifts" to OperationsPage.SHIFT, "Trip history" to OperationsPage.HISTORY).forEach { (title, destination) ->
                        DropdownMenuItem(text = { Text(title, fontSize = 18.sp) }, onClick = { moreOpen = false; onInformation(destination) })
                    }
                }
                }
            }
        }
    }
}

}
}

@Composable
private fun Metric(value: String, label: String, icon: Int, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = RoundedCornerShape(8.dp), color = Paper, border = BorderStroke(1.dp, Color(0xFFDCE4EF))) {
            Icon(painterResource(icon), null, Modifier.padding(9.dp).size(19.dp), tint = Ink)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label, color = Secondary, fontSize = 10.sp, letterSpacing = 0.5.sp)
            Text(value, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, maxLines = 1)
        }
    }
}

@Composable
private fun MapArea(mapContent: @Composable () -> Unit, onEstimate: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        mapContent()
        ElevatedButton(
            onClick = onEstimate,
            modifier = Modifier.align(Alignment.TopEnd).padding(20.dp).heightIn(min = 48.dp),
            colors = ButtonDefaults.elevatedButtonColors(containerColor = Color.White, contentColor = NordCabRed),
            shape = RoundedCornerShape(8.dp),
        ) { Icon(painterResource(R.drawable.ic_meter_calculator), null, Modifier.size(20.dp)); Spacer(Modifier.width(10.dp)); Text("Estimate fare", fontSize = 15.sp, fontWeight = FontWeight.Bold) }

    }
}

@Composable
private fun EstimatePanel(modifier: Modifier, sample: EstimateSample?, onClose: () -> Unit) {
    // Transient presentation only: never stores addresses or changes a trip/fare.
    var draft by remember(sample) { mutableStateOf(EstimateDraft(sample)) }
    Surface(modifier, color = Color.White, shadowElevation = 8.dp) {
        Column(Modifier.imePadding().padding(horizontal = 18.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_meter_calculator), null, Modifier.size(18.dp), tint = NordCabRed)
                Spacer(Modifier.width(10.dp))
                Text("Fare Estimate", Modifier.weight(1f), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onClose) { Text("×", color = Secondary, fontSize = 25.sp, modifier = Modifier.semantics { contentDescription = "Dismiss fare estimate" }) }
            }
            HorizontalDivider(color = Color(0xFFEDF1F6))
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                EstimateAddress("PICKUP (FROM)", "From", draft.origin, Color(0xFF059669), "○") { draft = draft.withOrigin(it) }
                EstimateAddress("DESTINATION (TO)", "To", draft.destination, NordCabRed, "⌖") { draft = draft.withDestination(it) }
                Button(
                    onClick = { draft = draft.showSample() }, enabled = draft.matchesSample,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 42.dp), shape = RoundedCornerShape(7.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06245B)),
                ) { Text("Calculate estimate", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                if (draft.result != null) {
                    EstimateResultCard(requireNotNull(draft.result))
                } else {
                    Surface(color = Paper, shape = RoundedCornerShape(9.dp)) {
                        Text("Route service and tariff setup are required before estimates can be calculated.", Modifier.padding(14.dp), color = Secondary, fontSize = 12.sp)
                    }
                }
                Text("Fixed fare needs driver authorisation and connected tariffs.", fontSize = 10.sp, color = Secondary)
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onClose, modifier = Modifier.weight(1f).heightIn(min = 44.dp), shape = RoundedCornerShape(7.dp), border = BorderStroke(1.dp, Color(0xFFCFDAE8))) {
                    Text("Close", color = Ink, fontSize = 12.sp)
                }
                Button(onClick = {}, enabled = false, modifier = Modifier.weight(1f).heightIn(min = 44.dp), shape = RoundedCornerShape(7.dp), colors = ButtonDefaults.buttonColors(disabledContainerColor = Color(0xFFE5B7C0), disabledContentColor = Color(0xFF753846))) {
                    Text("Apply to Fixed", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun EstimateAddress(label: String, description: String, value: String, tint: Color, symbol: String, onChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, fontSize = 9.sp, color = Secondary, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = value, onValueChange = onChange, singleLine = true,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = description },
            placeholder = { Text(if (description == "From") "Enter pickup address" else "Enter destination", fontSize = 11.sp) },
            leadingIcon = { Text(symbol, color = tint, fontSize = 20.sp, fontWeight = FontWeight.Bold) },
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp, color = Ink, fontWeight = FontWeight.Bold),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Paper, focusedContainerColor = Paper, unfocusedBorderColor = Color(0xFFE2E8F0)),
        )
    }
}

@Composable
private fun EstimateResultCard(sample: EstimateSample) {
    Surface(color = Color(0xFFFFF8F9), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, Color(0xFFF4C8D0))) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("ESTIMATED COST", Modifier.weight(1f), color = Secondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Surface(color = Color(0xFFFFF5D1), shape = RoundedCornerShape(3.dp), border = BorderStroke(1.dp, Color(0xFFF5D878))) {
                    Text("Sample only", Modifier.padding(horizontal = 6.dp, vertical = 3.dp), fontSize = 9.sp, color = Color(0xFF854D0E))
                }
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(sample.cost, fontSize = 28.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, maxLines = 1)
                Text(" NOK", Modifier.padding(bottom = 3.dp), color = Secondary, fontSize = 13.sp)
            }
            Text("Design sample, not a calculated quote. Actual route, traffic, waiting time and tolls affect cost.", color = Secondary, fontSize = 9.sp, lineHeight = 13.sp)
            HorizontalDivider(color = Color(0xFFF8DFE4))
            Row(Modifier.fillMaxWidth()) {
                EstimateResultMetric("Est. Distance", sample.distance, R.drawable.ic_meter_location, Modifier.weight(1f))
                EstimateResultMetric("Est. Time", sample.time, R.drawable.ic_meter_clock, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun EstimateResultMetric(label: String, value: String, icon: Int, modifier: Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(icon), null, Modifier.size(16.dp), tint = Secondary)
        Spacer(Modifier.width(8.dp))
        Column {
            Text(label, fontSize = 9.sp, color = Secondary)
            Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }
    }
}
