package com.nordcab.meter.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import com.nordcab.meter.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.ZoneId
import java.math.BigDecimal

enum class OperationsPage { HISTORY, SHIFT, EARNINGS, PROFILE, MORE }
data class RideDisplay(val id:String,val date:LocalDate,val time:String,val fareOre:Long,val distance:String,val duration:String,val tariff:String,val passengers:String,val method:String,val paymentStatus:String)
data class ShiftDisplay(val id:String,val date:LocalDate,val started:String,val ended:String,val driver:String,val vehicle:String,val onlineTime:String,val distance:String,val tripIds:List<String>, val summary: ShiftSummary = ShiftSummary())
data class OperationsDisplay(val rides:List<RideDisplay> = emptyList(),val shifts:List<ShiftDisplay> = emptyList(),val sample:Boolean=false, val profilePhoto: Int? = null)
@Composable internal fun OperationsDialog(page:OperationsPage,data:OperationsDisplay,onNavigate:(OperationsPage)->Unit,onClose:()->Unit) {
    when (page) {
        OperationsPage.HISTORY -> { TourHistoryScreen(data, onClose); return }
        OperationsPage.SHIFT -> { ShiftScreen(data, onClose); return }
        OperationsPage.EARNINGS -> { EarningsScreen(data, onClose); return }
        else -> Unit
    }
    BackHandler(onBack = onClose)
    Surface(Modifier.fillMaxSize().safeDrawingPadding(), color = Color(0xFFF5F7FA)) {
        Row {
            Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                    Box(Modifier.fillMaxWidth()) {
                        IconButton(onClose, Modifier.align(Alignment.CenterStart)) {
                            Icon(painterResource(R.drawable.ic_tour_left), "Back", Modifier.size(18.dp), tint = ProfileRed)
                        }
                        Text("Driver Profile", Modifier.align(Alignment.Center), color = ProfileRed, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if(data.sample) Text("DESIGN PREVIEW - SAMPLE RECORDS")
                when(page) {
                    OperationsPage.HISTORY, OperationsPage.SHIFT, OperationsPage.EARNINGS -> Unit
                    OperationsPage.PROFILE -> {
                        Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)) {
                            Surface(Modifier.size(96.dp), shape = CircleShape, color = Color(0xFFE1E5EC)) {
                                val photo = data.profilePhoto
                                if (photo != null) Image(painterResource(photo), "Sample profile photo", Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                                else Box(contentAlignment = Alignment.Center) { Text("DR", fontSize = 28.sp) }
                            }
                            Text(if (data.sample) "Sample Driver" else "No driver signed in", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            Text(if (data.sample) "Sample profile" else "Not authenticated")
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            ProfileCard("Personal Information", Modifier.weight(1f), R.drawable.ic_meter_profile_person, listOf(
                                "Email address" to if (data.sample) "driver@example.com" else "Unavailable",
                                "Phone number" to "Unavailable",
                                "Residential address" to "Unavailable",
                            ))
                            ProfileCard("Taxi & Legal", Modifier.weight(1f), R.drawable.ic_profile_legal, listOf(
                                "Taxi number" to if (data.sample) "SAMPLE-104" else "Not assigned",
                                "Licence registration" to "Unavailable",
                            ), showExport = true)
                        }
                    }
                    OperationsPage.MORE -> listOf(OperationsPage.PROFILE,OperationsPage.EARNINGS).forEach { dest->Button({onNavigate(dest)}){Text(dest.name)} }
                }
            }
        }
    }
}
private val ProfileRed = Color(0xFFA0002C)

@Composable
private fun ProfileCard(title: String, modifier: Modifier, icon: Int, fields: List<Pair<String, String>>, showExport: Boolean = false) {
    Surface(modifier, shape = RoundedCornerShape(10.dp), color = Color.White) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(painterResource(icon), null, Modifier.size(24.dp), tint = ProfileRed)
                Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            HorizontalDivider()
            fields.forEach { (label, value) ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(label.uppercase(java.util.Locale.ROOT), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Surface(Modifier.fillMaxWidth(), color = Color(0xFFF0F1F3), shape = RoundedCornerShape(5.dp)) {
                        Text(value, Modifier.padding(12.dp), fontSize = 17.sp)
                    }
                }
            }
            if (showExport) OutlinedButton({}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Export Taxi Data") }
        }
    }
}
