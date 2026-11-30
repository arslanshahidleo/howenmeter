package com.nordcab.meter.ui

import androidx.activity.compose.BackHandler
import androidx.compose.ui.res.painterResource
import com.nordcab.meter.R
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.ZoneId
import java.math.BigDecimal

private val TourRed=Color(0xFFA0002C)
private fun tourMoney(ore:Long)="NOK "+BigDecimal.valueOf(ore,2).toPlainString()
@Composable internal fun TourHistoryScreen(data:OperationsDisplay,onClose:()->Unit) {
    var selected by remember { mutableStateOf<RideDisplay?>(null) }
    var query by remember { mutableStateOf("") }
    var end by remember { mutableStateOf(LocalDate.now(ZoneId.of("Europe/Oslo"))) }
    var all by remember { mutableStateOf(false) }
    var filterOpen by remember { mutableStateOf(false) }
    var limit by remember { mutableIntStateOf(12) }
    BackHandler { if(selected!=null) selected=null else onClose() }
    val records=data.rides.filter { (all || it.date in end.minusDays(6)..end) && (it.id.contains(query,true)||it.date.toString().contains(query,true)) }.sortedByDescending { it.date.toString()+it.time }
    Surface(Modifier.fillMaxSize().safeDrawingPadding(),color=Color(0xFFF7F8FA),contentColor=Color(0xFF111827)) {
        Column(Modifier.padding(horizontal=28.dp,vertical=12.dp)) {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(16.dp)) {
                IconButton({ if (selected != null) selected = null else onClose() }) {
                    Icon(painterResource(R.drawable.ic_tour_left), "Back", Modifier.size(18.dp), tint = TourRed)
                }
                Text(selected?.let { "Tour #${it.id}" } ?: "Tour History",Modifier.weight(1f),fontSize=23.sp,color=TourRed,fontWeight=FontWeight.Bold)
                if(selected==null) {
                    OutlinedTextField(query,{query=it;limit=12},placeholder={Text("Search ID or Date")},singleLine=true,modifier=Modifier.width(240.dp))
                    Box { OutlinedButton({filterOpen=true}){Text("Filter")};DropdownMenu(filterOpen,{filterOpen=false}) {
                        DropdownMenuItem(text={Text("Selected week")},onClick={all=false;filterOpen=false;limit=12})
                        DropdownMenuItem(text={Text("All tours")},onClick={all=true;filterOpen=false;limit=12})
                    } }
                } else { OutlinedButton({},enabled=false){Text("Download PDF")};OutlinedButton({},enabled=false){Text("Print")} }
            }
            if(data.sample) Text("SAMPLE RECORDS",color=TourRed)
            val detail=selected
            if(detail!=null) {
                TourDetail(detail)
            } else LazyColumn(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(16.dp),contentPadding=PaddingValues(vertical=20.dp)) {
                item { Row(horizontalArrangement=Arrangement.spacedBy(18.dp)) {
                    Box(Modifier.weight(1f)){TourCard("TOTAL DISTANCE") {
                        val values=records.map { it.distance.replace(',','.').toBigDecimalOrNull() }
                        Text(if(values.any{it==null}) "Unavailable" else values.filterNotNull().fold(BigDecimal.ZERO,BigDecimal::add).toPlainString()+" KM",fontSize=32.sp,color=TourRed,fontWeight=FontWeight.Bold)
                    }}
                    Box(Modifier.weight(1f)){TourCard("TOURS RECORDED"){Text(records.size.toString(),fontSize=32.sp,color=Color(0xFF4265AA),fontWeight=FontWeight.Bold)}}
                } }
                item { Surface(color=Color.White,shape=RoundedCornerShape(8.dp)) { Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text(if(all) "All dates" else "${end.minusDays(6)} - $end",Modifier.weight(1f),fontSize=21.sp)
                    OutlinedButton({end=end.minusDays(7);all=false;limit=12}){ Icon(painterResource(R.drawable.ic_tour_left), "Previous week", Modifier.size(16.dp)) }
                    Spacer(Modifier.width(8.dp));OutlinedButton({end=end.plusDays(7);all=false;limit=12}){ Icon(painterResource(R.drawable.ic_tour_right), "Next week", Modifier.size(16.dp)) }
                } } }
                item { Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("RECENT ACTIVITY",color=Color(0xFF4265AA));Text("Showing ${minOf(limit,records.size)} of ${records.size} results")} }
                if(records.isEmpty()) item { TourCard("No tours found"){Text("Saved tours will appear when trip storage is connected.")} }
                items(records.take(limit),key={it.id}) { ride -> Surface(onClick={selected=ride},color=Color.White,shape=RoundedCornerShape(8.dp)) {
                    Row(Modifier.fillMaxWidth().padding(20.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(24.dp)) {
                        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)){Text("ID #${ride.id}",fontSize=13.sp,color=Color(0xFF4265AA));Text("${ride.date} - ${ride.time}",fontSize=21.sp,fontWeight=FontWeight.Bold);Text("${ride.duration} | Payment Type: ${ride.method}",fontSize=16.sp)}
                        Column{Text("Distance");Text("${ride.distance} KM",fontWeight=FontWeight.Bold)}
                        Column{Text("Fare");Text(tourMoney(ride.fareOre),fontSize=22.sp,color=TourRed,fontWeight=FontWeight.Bold)}
                        Icon(painterResource(R.drawable.ic_tour_right), null, Modifier.size(14.dp), tint = Color(0xFF4265AA))
                    }
                } }
                if(records.size>limit) item { OutlinedButton({limit+=12},Modifier.fillMaxWidth()){Text("LOAD PREVIOUS TOURS")} }
            }
        }
    }
}
@Composable private fun TourDetail(ride:RideDisplay) {
    LazyColumn(contentPadding=PaddingValues(vertical=18.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        item { Surface(color=Color.White,shape=RoundedCornerShape(6.dp)) {
            Row(Modifier.fillMaxWidth().padding(20.dp),horizontalArrangement=Arrangement.SpaceEvenly) {
                listOf("TOTAL FARE" to tourMoney(ride.fareOre),"DISTANCE" to "${ride.distance} km","DURATION" to ride.duration).forEachIndexed { index,(label,value) ->
                    Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Text(label,fontSize=12.sp,color=Color(0xFF6476A5))
                        Text(value,fontSize=27.sp,fontWeight=FontWeight.Bold,color=if(index==0) TourRed else Color(0xFF4265AA))
                    }
                }
            }
        } }
        item { Row(horizontalArrangement=Arrangement.spacedBy(20.dp)) {
            Column(Modifier.weight(0.41f),verticalArrangement=Arrangement.spacedBy(16.dp)) {
                TourCard("TRIP OVERVIEW") {
                    Text(ride.paymentStatus,fontSize=13.sp,color=TourRed)
                    Row(horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                        Column(Modifier.weight(1f)){DetailValue("DATE",ride.date.toString())}
                        Column(Modifier.weight(1f)){DetailValue("RECEIPT NO","#${ride.id}")}
                    }
                    Row(horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                        Column(Modifier.weight(1f)){DetailValue("PAYMENT METHOD",ride.method)}
                        Column(Modifier.weight(1f)){DetailValue("LOYVE NO","Unavailable")}
                    }
                    HorizontalDivider()
                    Row(horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                        Column(Modifier.weight(1f)){DetailValue("TRIP SOURCE","Unavailable")}
                        Column(Modifier.weight(1f)){DetailValue("DRIVER ID","Unavailable")}
                    }
                }
                TourCard("VEHICLE INFO"){Text("Vehicle details unavailable",fontSize=17.sp);Text("Company details unavailable",fontSize=13.sp,color=Color(0xFF6476A5))}
            }
            Column(Modifier.weight(0.59f)) {
                TourCard("JOURNEY DETAILS") {
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                        Column {DetailValue("PICKUP","Address not recorded")}
                        Text(ride.time,color=Color(0xFF4265AA))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                        Column {DetailValue("DESTINATION","Address not recorded")}
                        Text("--:--",color=TourRed)
                    }
                    HorizontalDivider(Modifier.padding(vertical=8.dp))
                    Text("FINANCIAL BREAKDOWN",fontSize=13.sp,color=Color(0xFF4265AA))
                    listOf("Start Price","KM Price (${ride.distance} km)","Minutes Price (${ride.duration})").forEach { label ->
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text(label,fontSize=16.sp);Text("Unavailable",fontSize=16.sp)}
                    }
                    HorizontalDivider()
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                        Text("Total Amount",fontSize=21.sp,fontWeight=FontWeight.Bold)
                        Text(tourMoney(ride.fareOre),fontSize=27.sp,color=TourRed,fontWeight=FontWeight.Bold)
                    }
                    Text("VAT breakdown unavailable",fontSize=13.sp,color=Color(0xFF6476A5))
                    Row(Modifier.fillMaxWidth().padding(top=18.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                        Button({},enabled=false,modifier=Modifier.weight(1f)){Text("SHARE")}
                        OutlinedButton({},enabled=false,modifier=Modifier.weight(1f)){Text("EMAIL")}
                    }
                }
            }
        } }
    }
}
@Composable private fun DetailValue(label:String,value:String) {Text(label,fontSize=12.sp,color=Color(0xFF6476A5));Text(value,fontSize=17.sp,fontWeight=FontWeight.Medium)}
@Composable private fun TourCard(title:String,content:@Composable ColumnScope.()->Unit) {Surface(Modifier.fillMaxWidth(),color=Color.White,shape=RoundedCornerShape(6.dp)){Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){Text(title,fontSize=13.sp,color=Color(0xFF4265AA));content()}}}
