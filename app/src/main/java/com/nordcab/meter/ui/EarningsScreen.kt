package com.nordcab.meter.ui

import android.app.DatePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nordcab.meter.R
import java.math.BigDecimal
import java.time.LocalDate
import java.time.ZoneId

private val EarningsRed = Color(0xFF900426)
private fun revenue(ore: Long) = "NOK " + BigDecimal.valueOf(ore, 2).toPlainString()

@Composable
internal fun EarningsScreen(data: OperationsDisplay, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val today = remember { LocalDate.now(ZoneId.of("Europe/Oslo")) }
    var dates by remember { mutableStateOf(today.minusDays(6)..today) }
    val tours = data.rides.filter { it.date in dates }.sortedByDescending { it.date.toString() + it.time }
    val total = tours.fold(0L) { sum, tour -> Math.addExact(sum, tour.fareOre) }
    val online = data.shifts.filter { it.date in dates }.map { it.summary.onlineMinutes }
    val minutes = online.takeIf { it.isNotEmpty() && it.none { value -> value == null } }?.filterNotNull()?.sum()
    val chooseDates: () -> Unit = {
        val first = dates.start
        DatePickerDialog(context, { _, year, month, day ->
            val start = LocalDate.of(year, month + 1, day)
            val end = maxOf(start, dates.endInclusive)
            DatePickerDialog(context, { _, endYear, endMonth, endDay ->
                val chosenEnd = LocalDate.of(endYear, endMonth + 1, endDay)
                if (chosenEnd >= start) dates = start..chosenEnd
            }, end.year, end.monthValue - 1, end.dayOfMonth).show()
        }, first.year, first.monthValue - 1, first.dayOfMonth).show()
    }
    Surface(Modifier.fillMaxSize().safeDrawingPadding(), color = Color(0xFFF5F6F8)) {
        Row {
            Surface(Modifier.width(280.dp).fillMaxHeight(), color = EarningsRed, contentColor = Color.White) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    IconButton(onBack) { Icon(painterResource(R.drawable.ic_tour_left), "Back", Modifier.size(19.dp)) }
                    Text("Earnings", fontSize = 29.sp, fontWeight = FontWeight.Bold)
                    OutlinedButton(chooseDates) { Text("${dates.start} to ${dates.endInclusive}", color = Color.White) }
                    Text("TOTAL REVENUE", fontSize = 15.sp)
                    Text(revenue(total), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    EarningsStat("Income", revenue(total))
                    EarningsStat("Recorded tours", tours.size.toString())
                    EarningsStat("Online time", minutes?.let { "${it / 60} h ${it % 60} min" } ?: "Unavailable")
                    EarningsStat("Break time", "Unavailable")
                }
            }
            LazyColumn(Modifier.weight(1f).fillMaxHeight(), contentPadding = PaddingValues(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item { Text("Earnings Table", fontSize = 25.sp, fontWeight = FontWeight.Bold) }
                if (data.sample) item { Text("SAMPLE RECORDS", color = EarningsRed) }
                item {
                    Row(Modifier.fillMaxWidth().background(EarningsRed).padding(14.dp)) {
                        Text("TOUR", Modifier.weight(1f), color = Color.White)
                        Text("JOURNEY DETAILS", Modifier.weight(1.4f), color = Color.White)
                        Text("AMOUNT", color = Color.White)
                    }
                }
                if (tours.isEmpty()) item { Text("No earnings for this date range", Modifier.padding(12.dp)) }
                items(tours, key = { it.id }) { tour ->
                    Surface(color = Color.White) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(Modifier.weight(1f)) {
                                Text("#${tour.id}", fontWeight = FontWeight.Bold)
                                Text(tour.date.toString())
                            }
                            Column(Modifier.weight(1.4f)) {
                                Text("${tour.time} | ${tour.duration} | ${tour.distance} km")
                                Text("${tour.method} | ${tour.paymentStatus}")
                            }
                            Text(revenue(tour.fareOre), color = EarningsRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                item { Text("Revenue reflects recorded fares. Payment status is shown per tour.", fontSize = 13.sp) }
            }
        }
    }
}

@Composable
private fun EarningsStat(label: String, value: String) {
    Surface(Modifier.fillMaxWidth(), color = Color.White.copy(alpha = 0.12f), contentColor = Color.White) {
        Column(Modifier.padding(12.dp)) {
            Text(label, fontSize = 14.sp)
            Text(value, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        }
    }
}
