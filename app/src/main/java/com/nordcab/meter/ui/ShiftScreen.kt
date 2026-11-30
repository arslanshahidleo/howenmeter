package com.nordcab.meter.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nordcab.meter.R
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

data class ShiftSummary(
    val onlineMinutes: Long? = null,
    val earningsOre: Long? = null,
    val settlementOre: Long? = null,
    val synced: Boolean? = null,
    val driverDetails: List<Pair<String, String>> = emptyList(),
    val metrics: List<Pair<String, String>> = emptyList(),
    val stats: List<Pair<String, String>> = emptyList(),
    val finances: List<Pair<String, String>> = emptyList(),
)

private val Red = Color(0xFFA0002C)
private val Blue = Color(0xFF304F90)
private val Paper = Color(0xFFF5F6F8)
private fun amount(ore: Long?) = ore?.let { "NOK ${BigDecimal.valueOf(it, 2).toPlainString()}" } ?: "Unavailable"
private fun hours(minutes: Long) = "${minutes / 60} h ${minutes % 60} min"

@Composable
internal fun ShiftScreen(data: OperationsDisplay, onClose: () -> Unit) {
    var month by remember { mutableStateOf(YearMonth.from(LocalDate.now(ZoneId.of("Europe/Oslo")))) }
    var selected by remember { mutableStateOf<ShiftDisplay?>(null) }
    val back = { if (selected == null) onClose() else selected = null }
    BackHandler(onBack = back)
    val detail = selected
    val rows = data.shifts.filter { YearMonth.from(it.date) == month }.sortedByDescending { it.date }
    Surface(Modifier.fillMaxSize().safeDrawingPadding(), color = Paper, contentColor = Color(0xFF17191D)) {
        Column {
            Surface(color = if (detail == null) Red else Paper, contentColor = if (detail == null) Color.White else Red) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    ShiftArrow(false, "Back", back)
                    Column(Modifier.weight(1f)) {
                        Text(if (detail == null) "My Shifts" else "Shift Details", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text(detail?.date?.toString() ?: "Review your driving sessions", fontSize = 14.sp)
                    }
                    if (detail != null) {
                        TextButton({}, enabled = false) { Text("Print") }
                        Button({}, enabled = false) { Text("PDF Export") }
                    }
                }
            }
            if (data.sample) Text("SAMPLE RECORDS", Modifier.padding(horizontal = 24.dp, vertical = 6.dp), color = Red)
            if (detail != null) {
                ShiftDetails(detail)
            } else {
                LazyColumn(contentPadding = PaddingValues(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    item {
                        ShiftCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${month.atDay(1)} to ${month.atEndOfMonth()}", Modifier.weight(1f), fontSize = 18.sp)
                                ShiftArrow(false, "Previous month") { month = month.minusMonths(1) }
                                ShiftArrow(true, "Next month") { month = month.plusMonths(1) }
                            }
                        }
                    }
                    item {
                        val minutes = rows.map { it.summary.onlineMinutes }
                        val earnings = rows.map { it.summary.earningsOre }
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Box(Modifier.weight(1f)) { ShiftStat("TOTAL HOURS", if (minutes.any { it == null }) "Unavailable" else hours(minutes.filterNotNull().sum())) }
                            Box(Modifier.weight(1f)) { ShiftStat("ESTIMATED EARNINGS", amount(earnings.takeUnless { values -> values.any { it == null } }?.filterNotNull()?.sum())) }
                        }
                    }
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Recent Activity", Modifier.weight(1f), fontSize = 21.sp, fontWeight = FontWeight.Bold)
                            TextButton({}, enabled = false) { Text("SYNC ALL PENDING") }
                        }
                    }
                    if (rows.isEmpty()) item { ShiftCard { Text("No saved shifts this month") } }
                    items(rows, key = { it.id }) { shift ->
                        Surface(onClick = { selected = shift }, color = Color.White, shape = RoundedCornerShape(9.dp), border = BorderStroke(1.dp, if (shift.summary.synced == false) Red else Color(0xFFE2E5EB))) {
                            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text("#${shift.id}  |  ${shift.started} - ${shift.ended}", color = Blue)
                                    Text(shift.date.toString(), fontSize = 21.sp, fontWeight = FontWeight.Bold)
                                    Text("${shift.tripIds.size} tours completed")
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(when (shift.summary.synced) { true -> "Synced"; false -> "Unsynced"; null -> "Sync unavailable" }, color = if (shift.summary.synced == false) Red else Blue)
                                    Text(amount(shift.summary.earningsOre), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(14.dp))
                                Icon(painterResource(R.drawable.ic_tour_right), null, Modifier.size(14.dp), tint = Blue)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShiftDetails(shift: ShiftDisplay) {
    val summary = shift.summary
    LazyColumn(contentPadding = PaddingValues(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Surface(color = Red, contentColor = Color.White, shape = RoundedCornerShape(9.dp)) {
                Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("SETTLEMENT TOTAL")
                        Text(amount(summary.settlementOre), fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    }
                    Column { Text("DISTANCE"); Text("${shift.distance} km", fontWeight = FontWeight.Bold) }
                    Column { Text("ONLINE TIME"); Text(shift.onlineTime, fontWeight = FontWeight.Bold) }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    ShiftFields("Driver Details", listOf("Shift ID" to "#${shift.id}", "Driver" to shift.driver, "Vehicle" to shift.vehicle) + summary.driverDetails)
                    ShiftFields("Shift Metrics", listOf("Start Time" to shift.started, "End Time" to shift.ended, "Total KM" to shift.distance, "Number of Tours" to shift.tripIds.size.toString()) + summary.metrics)
                }
                Box(Modifier.weight(1f)) { ShiftFields("Shift Stats", listOf("Total KM Driven" to shift.distance, "Tours By Car" to shift.tripIds.size.toString()) + summary.stats) }
                Box(Modifier.weight(1f)) { ShiftFields("Financial Details", summary.finances.ifEmpty { listOf("Breakdown" to "Unavailable") }) }
            }
        }
    }
}

@Composable
private fun ShiftArrow(right: Boolean, label: String, onClick: () -> Unit) {
    IconButton(onClick) {
        Icon(painterResource(if (right) R.drawable.ic_tour_right else R.drawable.ic_tour_left), label, Modifier.size(17.dp))
    }
}

@Composable
private fun ShiftStat(label: String, value: String) = ShiftCard {
    Text(label, color = Blue)
    Text(value, color = Red, fontSize = 28.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun ShiftFields(title: String, entries: List<Pair<String, String>>) = ShiftCard {
    Text(title, color = Blue, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    entries.forEach { (label, value) ->
        HorizontalDivider(color = Paper)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label, Modifier.weight(1f), fontSize = 15.sp)
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ShiftCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), color = Color.White, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, Color(0xFFE2E5EB))) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp), content = content)
    }
}
