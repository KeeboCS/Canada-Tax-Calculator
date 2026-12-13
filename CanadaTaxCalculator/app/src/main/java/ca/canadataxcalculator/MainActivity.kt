package ca.canadataxcalculator

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.Image
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val cream = Color(0xFFF4F0EA)
private val panelTop = Color(0x33000000)
private val panelBottom = Color(0x33000000)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProvideTextStyle(TextStyle(shadow = Shadow(Color.Black, Offset(1f, 2f), 4f))) {
                CanadaTaxApp()
            }
        }
    }
}

@Composable
fun CanadaTaxApp() {
    val geographicRegions = remember {
        listOf("BC", "AB", "SK", "MB", "ON", "QC", "NL", "NS", "NB", "PE", "YT", "NT", "NU").map { code -> regions.first { it.code == code } }
    }
    val pagerState = rememberPagerState(initialPage = 0) { geographicRegions.size }
    val prices = remember { mutableStateMapOf<String, String>() }
    val tips = remember { mutableStateMapOf<String, String>() }
    val sales = remember { mutableStateMapOf<String, String>() }
    var gstEnabled by remember { mutableStateOf(true) }
    var provincialEnabled by remember { mutableStateOf(true) }
    LaunchedEffect(pagerState.settledPage) {
        gstEnabled = true
        provincialEnabled = true
    }
    var showInfo by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val swipePreferences = remember(context) { context.getSharedPreferences("swipe_onboarding", android.content.Context.MODE_PRIVATE) }
    var swipeDirections by remember { mutableIntStateOf(swipePreferences.getInt("swipe_directions", 0)) }
    var previousSettledPage by remember { mutableIntStateOf(pagerState.settledPage) }
    LaunchedEffect(pagerState.settledPage) {
        val page = pagerState.settledPage
        if (page != previousSettledPage) {
            val directionBit = if (page > previousSettledPage) 1 else 2
            previousSettledPage = page
            val updated = swipeDirections or directionBit
            if (updated != swipeDirections) {
                swipeDirections = updated
                swipePreferences.edit().putInt("swipe_directions", updated).apply()
            }
        }
    }

    val clipboard = LocalClipboardManager.current

    var edgePull by remember { mutableFloatStateOf(0f) }
    val maxPull = with(LocalDensity.current) { 72.dp.toPx() }
    val springOffset by animateFloatAsState(
        targetValue = edgePull,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 650f),
        label = "edgeSpring"
    )
    val edgeConnection = remember(pagerState, maxPull) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput || edgePull == 0f || available.x * edgePull >= 0f) return Offset.Zero
                val x = if (kotlin.math.abs(available.x) > kotlin.math.abs(edgePull) / 0.35f) -edgePull / 0.35f else available.x
                edgePull += x * 0.35f
                if (kotlin.math.abs(edgePull) < 0.5f) edgePull = 0f
                return Offset(x, 0f)
            }
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                val x = available.x
                if ((x > 0f && !pagerState.canScrollBackward) || (x < 0f && !pagerState.canScrollForward)) {
                    edgePull = (edgePull + x * 0.35f * (1f - kotlin.math.abs(edgePull) / maxPull)).coerceIn(-maxPull, maxPull)
                    return Offset(x, 0f)
                }
                return Offset.Zero
            }
            override suspend fun onPreFling(available: Velocity): Velocity {
                if (edgePull == 0f) return Velocity.Zero
                edgePull = 0f
                return Velocity(available.x, 0f)
            }
            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                edgePull = 0f
                return Velocity.Zero
            }
        }
    }
    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize().clipToBounds().nestedScroll(edgeConnection).graphicsLayer { translationX = springOffset }
    ) { page ->
            val pageRegion = geographicRegions[page]
            val priceText = prices[pageRegion.code] ?: ""
            val tipText = tips[pageRegion.code] ?: "0"
            val saleText = sales[pageRegion.code] ?: "0"
            val price = priceText.replace(",", ".").toDoubleOrNull() ?: 0.0
            val tip = tipText.replace(",", ".").toDoubleOrNull() ?: 0.0
            val sale = saleText.replace(",", ".").toDoubleOrNull() ?: 0.0
            val ink = if (pageRegion.code == "MB") Color.Black else Color.White
            val textShadow = if (pageRegion.code == "MB") Shadow(Color.White, Offset.Zero, 2f) else Shadow(Color.Black, Offset(1f, 2f), 4f)
            val result = calculate(price, pageRegion, gstEnabled, provincialEnabled, tip, sale)
            val currency = { v: Double -> "$" + String.format(Locale.CANADA, "%,.2f", v) }
            val taxRows = when (pageRegion.taxSystem) {
                TaxSystem.GST_ONLY -> listOf("GST" to result.gst)
                TaxSystem.GST_PST -> listOf("GST" to result.gst, pageRegion.pstName to result.provincial)
                TaxSystem.HST -> listOf("HST" to result.hst)
            }

            val backgroundRes = when (pageRegion.code) {
                "AB" -> R.drawable.background_ab
                "BC" -> R.drawable.background_bc
                "MB" -> R.drawable.background_mb
                "NB" -> R.drawable.background_nb
                "NL" -> R.drawable.background_nl
                "NS" -> R.drawable.background_ns
                "NT" -> R.drawable.background_nt
                "NU" -> R.drawable.background_nu
                "ON" -> R.drawable.background_on
                "PE" -> R.drawable.background_pe
                "QC" -> R.drawable.background_qc
                "SK" -> R.drawable.background_sk
                "YT" -> R.drawable.background_yt
                else -> R.drawable.background_bc
            }

            ProvideTextStyle(TextStyle(shadow = textShadow)) {
            Box(Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = backgroundRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.12f)))
        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            Text(pageRegion.name, color = ink, fontSize = 34.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            androidx.compose.animation.AnimatedVisibility(
                visible = swipeDirections != 3,
                exit = androidx.compose.animation.fadeOut() + androidx.compose.animation.shrinkVertically()
            ) {
                Text("Swipe to change province", color = ink.copy(alpha = .8f), fontSize = 12.sp)
            }

            Spacer(Modifier.height(18.dp))
            Column(
                modifier = Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.verticalGradient(if (pageRegion.code == "MB") listOf(Color.White.copy(alpha = .75f), Color.White.copy(alpha = .75f)) else listOf(panelTop, panelBottom)))
                    .border(1.dp, ink.copy(alpha = .85f), RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                Text("PRICE", color = ink.copy(alpha = .7f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = priceText, onValueChange = { prices[pageRegion.code] = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(12) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    placeholder = { Text("0.00", color = ink.copy(alpha = .85f)) },
                    textStyle = androidx.compose.ui.text.TextStyle(shadow = textShadow, color = ink, fontSize = 28.sp, textAlign = TextAlign.End),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ink.copy(alpha = .7f), unfocusedBorderColor = ink.copy(alpha = .65f),
                        focusedTextColor = ink, unfocusedTextColor = ink,
                        cursorColor = ink, focusedContainerColor = (if (pageRegion.code == "MB") Color.White else Color.Black).copy(alpha = .25f),
                        unfocusedContainerColor = (if (pageRegion.code == "MB") Color.White else Color.Black).copy(alpha = .25f)
                    )
                )

                if (pageRegion.taxSystem == TaxSystem.HST) {
                    TaxToggleRow("HST (${fmtRate(pageRegion.hst)}%)", currency(result.hst), gstEnabled, ink) { gstEnabled = it }
                } else {
                    TaxToggleRow("GST (${fmtRate(pageRegion.gst)}%)", currency(result.gst), gstEnabled, ink) { gstEnabled = it }
                    if (pageRegion.taxSystem == TaxSystem.GST_PST) {
                        TaxToggleRow("${pageRegion.pstName} (${fmtRate(pageRegion.pst)}%)", currency(result.provincial), provincialEnabled, ink) {
                            provincialEnabled = it
                        }
                    }
                }

                PercentageRow("Tip", tipText, { tips[pageRegion.code] = it }, currency(result.tip), ink, textShadow)
                PercentageRow("Sale", saleText, { sales[pageRegion.code] = it }, "-${currency(result.discount)}", ink, textShadow)
                HorizontalDivider(color = ink.copy(alpha = .65f))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Total:", color = ink, fontSize = 30.sp, fontWeight = FontWeight.Light)
                    Text(currency(result.total), color = ink, fontSize = 30.sp, fontWeight = FontWeight.Medium)
                }
                Text("Subtotal ${currency(result.taxableSubtotal)}  •  Tax ${currency(result.totalTax)}  •  Tip ${currency(result.tip)}",
                    color = ink.copy(alpha = .95f), fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    IconAction(Icons.Default.ContentCopy, "Copy total", ink) {
                        clipboard.setText(androidx.compose.ui.text.AnnotatedString(
                            "${pageRegion.name} total: ${currency(result.total)}"
                        ))
                    }
                    IconAction(Icons.Default.Share, "Share calculation", ink) {
                        val lines = buildString {
 
   
                           appendLine("Can Tax Calculator — ${pageRegion.name}")

                            appendLine("Price: ${currency(result.originalPrice)}")
                            appendLine("Discount: -${currency(result.discount)} (${sale.coerceIn(0.0,100.0)}%)")
                            taxRows.forEach { appendLine("${it.first}: ${currency(it.second)}") }
                            appendLine("Tip: ${currency(result.tip)} (${tip.coerceAtLeast(0.0)}%)")
                            appendLine("Total: ${currency(result.total)}")
                        }
                        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"; putExtra(Intent.EXTRA_TEXT, lines)
                        }, "Share calculation"))
                    }
                    IconAction(Icons.Default.Info, "About tax rates", ink) { showInfo = true }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("General taxable-purchase estimate • CAD", color = ink.copy(alpha = .85f), fontSize = 12.sp)
            Spacer(Modifier.height(18.dp))
        }
            }
            }
    }

    if (showInfo) {
        AlertDialog(
            onDismissRequest = { showInfo = false },
            title = { Text("About these tax rates") },
            text = { Text("Rates are general consumer defaults for the selected province or territory. Actual tax can depend on the item or service, exemptions, buyer status, delivery destination and place-of-supply rules. The calculator is an estimate, not tax or legal advice. Tip is calculated on the discounted pre-tax subtotal.") },
            confirmButton = { TextButton(onClick = { showInfo = false }) { Text("OK") } }
        )
    }
}

@Composable
private fun TaxToggleRow(label: String, amount: String, checked: Boolean, ink: Color, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Switch(checked = checked, onCheckedChange = onChecked,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFFC83D35)))
        Text(label, color = ink, fontSize = 18.sp, modifier = Modifier.weight(1f).padding(start = 10.dp))
        Text(amount, color = ink, fontSize = 18.sp)
    }
}

@Composable
private fun PercentageRow(label: String, value: String, onValue: (String) -> Unit, amount: String, ink: Color, textShadow: Shadow) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = ink, fontSize = 18.sp, modifier = Modifier.weight(1f))
        OutlinedTextField(
            value = value, onValueChange = { onValue(it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(6)) },
            modifier = Modifier.width(82.dp), singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(shadow = textShadow, color = ink, fontSize = 16.sp, textAlign = TextAlign.Center),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ink.copy(alpha = .7f), unfocusedBorderColor = ink.copy(alpha = .65f),
                focusedTextColor = ink, unfocusedTextColor = ink,
                cursorColor = ink, focusedContainerColor = (if (ink == Color.Black) Color.White else Color.Black).copy(alpha = .25f),
                unfocusedContainerColor = (if (ink == Color.Black) Color.White else Color.Black).copy(alpha = .25f)
            )
        )
        Text("%", color = ink, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 5.dp))
        Text(amount, color = ink, fontSize = 16.sp, textAlign = TextAlign.End, modifier = Modifier.widthIn(min = 75.dp))
    }
}

@Composable
private fun IconAction(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, ink: Color, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(icon, contentDescription = description, tint = ink, modifier = Modifier.size(29.dp))
    }
}
