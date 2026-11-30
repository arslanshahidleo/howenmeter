package com.nordcab.meter.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nordcab.meter.R
import com.nordcab.meter.ui.theme.NordCabRed

/** Example display strings, injected by the debug host; never an operational tariff. */
data class TariffPreviewRates(val name: String, val start: String, val perKm: String, val perMinute: String, val minimum: String = "—")
data class PassengerTariffOption(val id: String, val label: String, val rates: TariffPreviewRates?)
private enum class FareModel { METERED, FIXED }
private val TariffInk = Color(0xFF080808)
private val TariffMuted = Color(0xFF222222)
private val TariffPaper = Color(0xFFF7F9FC)
private val TariffBorder = Color(0xFFE1E7EF)

/** A disposable UI draft: no trip, configuration, persistence or payment side effects. */
@Composable
internal fun TariffChoiceDialog(options: List<PassengerTariffOption>, onClose: () -> Unit) {
    var passengers by remember { mutableStateOf(options.firstOrNull()?.id) }
    var model by remember { mutableStateOf(FareModel.METERED) }
    var fixedAmount by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.padding(20.dp).widthIn(max = 900.dp).fillMaxWidth().heightIn(max = 560.dp).imePadding(), shape = RoundedCornerShape(14.dp), color = Color.White, contentColor = TariffInk) {
            Column {
                Surface(color = TariffPaper) {
                    Row(Modifier.fillMaxWidth().padding(start = 22.dp, end = 8.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = Color(0xFFF7E5E9), shape = RoundedCornerShape(20.dp)) {
                            Icon(painterResource(R.drawable.ic_meter_calculator), null, Modifier.padding(8.dp).size(18.dp), tint = NordCabRed)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("CONFIGURE TRIP PARAMETERS", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Select passenger capacity and billing tariff type", fontSize = 16.sp, color = TariffMuted)
                        }
                        IconButton(onClick = onClose, modifier = Modifier.semantics { contentDescription = "Dismiss tariff selection" }) {
                            Text("×", fontSize = 24.sp, color = TariffMuted)
                        }
                    }
                }
                HorizontalDivider(color = TariffBorder)
                BoxWithConstraints(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(22.dp)) {
                    val twoColumns = maxWidth >= 680.dp
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionLabel("1. PASSENGER GROUP")
                        options.chunked(if (twoColumns) 2 else 1).forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                row.forEach { option ->
                                    PassengerCard(option.label, "Passenger tariff", R.drawable.ic_meter_passenger, passengers == option.id, Modifier.weight(1f)) { passengers = option.id }
                                }
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        SectionLabel("2. FARE MODEL")
                        ChoiceColumns(twoColumns, first = { cardModifier ->
                            TariffCard(model == FareModel.METERED, "Metered Fare", cardModifier, { model = FareModel.METERED }) {
                                ModelHeading("Metered Fare", R.drawable.ic_meter_clock, model == FareModel.METERED)
                                Surface(color = Color.White, shape = RoundedCornerShape(7.dp), border = BorderStroke(1.dp, TariffBorder)) {
                                    Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        val rates = options.find { it.id == passengers }?.rates
                                        RateLine("Applicable rate:", rates?.name ?: "Not configured")
                                        RateLine("Start fee:", rates?.start ?: "—")
                                        RateLine("Km rate:", rates?.perKm ?: "—")
                                        RateLine("Time rate:", rates?.perMinute ?: "—")
                                        RateLine("Minimum fare:", rates?.minimum ?: "—")
                                        if (rates != null) Text("REFERENCE RATES · DAY", fontSize = 14.sp, color = NordCabRed, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }, second = { cardModifier ->
                            TariffCard(model == FareModel.FIXED, "Agreed Fixed Price", cardModifier, { model = FareModel.FIXED }) {
                                ModelHeading("Agreed Fixed Price", R.drawable.ic_meter_shift, model == FareModel.FIXED)
                                Surface(color = TariffPaper, shape = RoundedCornerShape(7.dp), border = BorderStroke(1.dp, TariffBorder)) {
                                    Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Text("ENTER FIXED CONTRACT AMOUNT:", fontSize = 14.sp, color = TariffMuted, fontWeight = FontWeight.Bold)
                                        OutlinedTextField(
                                            value = fixedAmount, onValueChange = { fixedAmount = it },
                                            isError = fixedAmount.isNotEmpty() && !isValidFixedAmount(fixedAmount),
                                            supportingText = { if (fixedAmount.isNotEmpty() && !isValidFixedAmount(fixedAmount)) Text("Enter a positive amount with up to 2 decimals.") }, enabled = model == FareModel.FIXED,
                                            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Fixed fare (NOK)" },
                                            placeholder = { Text("e.g. 750,00", fontSize = 18.sp) },
                                            suffix = { Text("NOK", fontSize = 15.sp) },
                                            singleLine = true, shape = RoundedCornerShape(5.dp),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            textStyle = TextStyle(fontSize = 22.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = TariffInk),
                                        )
                                        Text("Fixed amount includes all extras, regardless of time or distance.", fontSize = 15.sp, lineHeight = 20.sp, color = TariffMuted)
                                    }
                                }
                            }
                        })
                        Text("Trip start requires driver authorisation and meter configuration.", color = TariffMuted, fontSize = 16.sp)
                    }
                }
                HorizontalDivider(color = TariffBorder)
                Surface(color = TariffPaper) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = onClose, shape = RoundedCornerShape(7.dp), border = BorderStroke(1.dp, TariffBorder)) { Text("Cancel", color = TariffInk, fontSize = 18.sp) }
                        Spacer(Modifier.weight(1f))
                        Button(onClick = {}, enabled = false, modifier = Modifier.widthIn(max = 400.dp).weight(2f, fill = false), shape = RoundedCornerShape(7.dp), colors = ButtonDefaults.buttonColors(disabledContainerColor = Color(0xFFE5B7C0), disabledContentColor = Color(0xFF753846))) {
                            Text("Engage Taximeter & Start Trip", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) { Text(text, fontSize = 16.sp, color = TariffMuted, fontWeight = FontWeight.Bold) }

@Composable
private fun ChoiceColumns(wide: Boolean, first: @Composable (Modifier) -> Unit, second: @Composable (Modifier) -> Unit) {
    if (wide) Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        first(Modifier.weight(1f).fillMaxHeight())
        second(Modifier.weight(1f).fillMaxHeight())
    } else Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        first(Modifier.fillMaxWidth())
        second(Modifier.fillMaxWidth())
    }
}

@Composable
private fun TariffCard(selected: Boolean, label: String, modifier: Modifier, onClick: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.selectable(selected, role = Role.RadioButton, onClick = onClick).semantics { contentDescription = label }, shape = RoundedCornerShape(11.dp), color = if (selected) Color(0xFFFFF8F9) else Color.White, border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) NordCabRed else TariffBorder)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
private fun PassengerCard(title: String, subtitle: String, icon: Int, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    TariffCard(selected, title, modifier, onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(color = if (selected) Color.White else TariffPaper, shape = RoundedCornerShape(7.dp), border = BorderStroke(1.dp, if (selected) Color(0xFFF2CDD5) else TariffBorder)) {
                Icon(painterResource(icon), null, Modifier.padding(9.dp).size(21.dp), tint = if (selected) NordCabRed else TariffMuted)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, fontSize = 15.sp, color = TariffMuted)
            }
        }
    }
}

@Composable
private fun ModelHeading(title: String, icon: Int, selected: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(icon), null, Modifier.size(18.dp), tint = if (selected) NordCabRed else TariffMuted)
        Spacer(Modifier.width(8.dp))
        Text(title, Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        RadioButton(selected, onClick = null, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun RateLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, Modifier.weight(1f), fontSize = 15.sp, color = TariffMuted)
        Text(value, fontSize = 15.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    }
}
