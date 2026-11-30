package com.nordcab.meter.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nordcab.meter.R
import com.nordcab.meter.ui.theme.MeterAppTheme
import com.nordcab.meter.ui.theme.NordCabRed

private val Charcoal = Color(0xFF181C22)
private val Muted = Color(0xFF657080)
private val Line = Color(0xFFDFE3E9)

@Composable
fun LoginScreen() {
    Surface(color = Color(0xFFF7F8FA), modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.safeDrawingPadding().imePadding()) {
            if (maxWidth >= 720.dp) {
                Row(Modifier.fillMaxSize()) {
                    BrandPanel(Modifier.weight(0.42f).fillMaxHeight())
                    LoginForm(Modifier.weight(0.58f).fillMaxHeight())
                }
            } else {
                // One scroll container keeps fields reachable with the IME and large font sizes.
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    Surface(color = Charcoal) {
                        Column(Modifier.fillMaxWidth().padding(24.dp)) {
                            Wordmark()
                        }
                    }
                    LoginForm(Modifier.fillMaxWidth(), scrollable = false)
                }
            }
        }
    }
}

@Composable
private fun Wordmark() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(color = Color.White)) { append("NORD") }
                withStyle(SpanStyle(color = Color(0xFFEF566C))) { append("CAB") }
            },
            fontSize = 25.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp,
        )
        Spacer(Modifier.width(16.dp))
        Box(Modifier.width(1.dp).height(20.dp).background(Color(0xFF454B55)))
        Spacer(Modifier.width(16.dp))
        Text(stringResource(R.string.login_brand_product), fontSize = 11.sp, letterSpacing = 2.sp, color = Color(0xFFB7BFCC))
    }
}

@Composable
private fun BrandPanel(modifier: Modifier) {
    Box(modifier.clipToBounds().background(Charcoal)) {
        Canvas(Modifier.fillMaxSize()) {
            val road = Path().apply {
                moveTo(-size.width * 0.3f, size.height * 1.03f)
                cubicTo(size.width * 1.35f, size.height * 0.98f, -size.width * 0.1f, size.height * 0.65f, size.width * 1.35f, size.height * 0.59f)
            }
            drawPath(road, Color(0xFF282E37), style = Stroke(78.dp.toPx()))
            drawPath(road, Color(0xFF373C46), style = Stroke(1.dp.toPx()))
            drawLine(Color(0xFFB92337), Offset(36.dp.toPx(), size.height * 0.29f), Offset(74.dp.toPx(), size.height * 0.29f), 3.dp.toPx())
        }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(36.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Wordmark()
            Column(Modifier.padding(vertical = 28.dp)) {
                Text(stringResource(R.string.login_brand_heading), fontSize = 40.sp, lineHeight = 47.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                Spacer(Modifier.height(18.dp))
                Text(stringResource(R.string.login_brand_description), fontSize = 16.sp, lineHeight = 25.sp, color = Color(0xFFB7BFCC))
            }
            Text(stringResource(R.string.commissioning_status), color = Color(0xFFCAD0DA), fontSize = 12.sp)
        }
    }
}

@Composable
private fun LoginForm(modifier: Modifier, scrollable: Boolean = true) {
    // Credentials are transient UI input only, intentionally not rememberSaveable.
    var driverId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()
    val contentModifier = if (scrollable) modifier.verticalScroll(scroll) else modifier
    Column(
        contentModifier.padding(horizontal = 40.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
            Text(stringResource(R.string.login_driver_access), color = NordCabRed, fontSize = 11.sp, letterSpacing = 1.8.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text(stringResource(R.string.login_title), color = Charcoal, fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(stringResource(R.string.login_subtitle), color = Muted, fontSize = 14.sp)
            Spacer(Modifier.height(24.dp))
            OutlinedTextField(
                value = driverId,
                onValueChange = { driverId = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.login_driver_id)) },
                placeholder = { Text(stringResource(R.string.login_driver_hint)) },
                leadingIcon = { Icon(painterResource(R.drawable.ic_driver), contentDescription = null, modifier = Modifier.size(20.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Line, unfocusedContainerColor = Color.White, focusedContainerColor = Color.White),
                keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Next),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.login_password)) },
                placeholder = { Text(stringResource(R.string.login_password_hint)) },
                leadingIcon = { Icon(painterResource(R.drawable.ic_lock), contentDescription = null, modifier = Modifier.size(20.dp)) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            painterResource(if (passwordVisible) R.drawable.ic_eye_off else R.drawable.ic_eye),
                            contentDescription = stringResource(if (passwordVisible) R.string.login_hide_password else R.string.login_show_password),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Line, unfocusedContainerColor = Color.White, focusedContainerColor = Color.White),
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(disabledContainerColor = Color(0xFFE9D4D8), disabledContentColor = Color(0xFF78505A)),
            ) {
                Text(stringResource(R.string.login_sign_in), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
            Spacer(Modifier.height(18.dp))
            Surface(color = Color(0xFFF0F1F4), shape = RoundedCornerShape(10.dp)) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
                    Text(stringResource(R.string.login_setup_title), color = Color(0xFF3D4653), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.login_setup_detail), color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(stringResource(R.string.login_support), color = Muted, fontSize = 11.sp, lineHeight = 17.sp)
        }
    }
}

@Preview(widthDp = 1024, heightDp = 600)
@Composable
private fun LoginLandscapePreview() { MeterAppTheme { LoginScreen() } }

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun LoginPortraitPreview() { MeterAppTheme { LoginScreen() } }
