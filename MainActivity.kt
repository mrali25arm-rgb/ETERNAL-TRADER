package com.eternaltrader.app

import android.os.Bundle\nimport android.content.Intent\nimport android.net.Uri\nimport androidx.activity.compose.rememberLauncherForActivityResult\nimport androidx.activity.result.contract.ActivityResultContracts\nimport java.io.BufferedReader\nimport java.io.InputStreamReader
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.Room
import com.eternaltrader.app.data.Trade
import com.eternaltrader.app.data.TradeDatabase
import kotlinx.coroutines.launch

private val Gold = Color(0xFFD6A84F)
private val Bg = Color(0xFF090909)
private val Panel = Color(0xFF1A1A1A)
private val Green = Color(0xFF20D477)
private val Red = Color(0xFFFF514D)
private val Muted = Color(0xFFB8B8B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = TradeDatabase.get(this).tradeDao()
        setContent { EternalApp(dao) }
    }
}

@Composable
private fun EternalApp(dao: com.eternaltrader.app.data.TradeDao) {
    val trades by dao.observeAll().collectAsStateWithLifecycle(initialValue = emptyList())
    val count by dao.observeCount().collectAsStateWithLifecycle(initialValue = 0)
    val pips by dao.observeNetPips().collectAsStateWithLifecycle(initialValue = 0.0)
    var page by remember { mutableStateOf("home") }
    val scope = rememberCoroutineScope()

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold, background = Bg, surface = Panel,
            onPrimary = Color.Black, onBackground = Color.White, onSurface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Panel, contentColor = Gold) {
                    NavigationBarItem(
                        selected = page == "home", onClick = { page = "home" },
                        icon = { Icon(Icons.Default.Dashboard, null) }, label = { Text("داشبورد") }
                    )
                    NavigationBarItem(
                        selected = page == "add", onClick = { page = "add" },
                        icon = { Icon(Icons.Default.Add, null) }, label = { Text("ثبت معامله") }
                    )
                    NavigationBarItem(
                        selected = page == "journal", onClick = { page = "journal" },
                        icon = { Icon(Icons.Default.Book, null) }, label = { Text("ژورنال") }
                    )
                }
            }
        ) { padding ->
            when (page) {
                "add" -> AddTradeScreen(Modifier.padding(padding)) { trade ->
                    scope.launch { dao.insert(trade); page = "journal" }
                }
                "journal" -> JournalScreen(trades, Modifier.padding(padding)) { trade ->
                    scope.launch { dao.delete(trade) }
                }
                else -> DashboardScreen(count, pips, trades.size, Modifier.padding(padding), dao)
            }
        }
    }
}

@Composable
private fun Header() {
    Column(Modifier.fillMaxWidth().padding(vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("ETERNAL", color = Gold, fontSize = 32.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
        Text("TRADER", color = Color.White, fontSize = 17.sp, letterSpacing = 5.sp)
        Text("FOREVER IN THE MARKETS", color = Gold, fontSize = 10.sp, letterSpacing = 2.sp)
    }
}

@Composable
private fun DashboardScreen(count: Int, pips: Double, tradeCount: Int, modifier: Modifier = Modifier, dao: com.eternaltrader.app.data.TradeDao) {
    Column(modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Header()
        Text("داشبورد معاملاتی", color = Gold, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("تعداد معاملات", count.toString(), Modifier.weight(1f))
            StatCard("سود/ضرر خالص", "${"%.1f".format(pips)} PIP", Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        StatCard("بازار فعال", "XAUUSD  •  GOLD", Modifier.fillMaxWidth())
        Spacer(Modifier.height(20.dp))
        Text("آخرین فعالیت", color = Color.White, fontWeight = FontWeight.Bold)
        Text(if (tradeCount == 0) "هنوز معامله‌ای ثبت نشده است." else "$tradeCount معامله در ژورنال ثبت شده است.",
            color = Muted, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(20.dp))
        Text("«انضباط، سرمایه اصلی یک تریدر است»", color = Gold, fontSize = 13.sp)
        Spacer(Modifier.height(22.dp))
        BackupRestorePanel(dao)
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(14.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .55f))) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Text(value, color = Gold, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AddTradeScreen(modifier: Modifier = Modifier, onSave: (Trade) -> Unit) {
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var direction by remember { mutableStateOf("SELL") }
    var e1 by remember { mutableStateOf("") }
    var e2 by remember { mutableStateOf("") }
    var sl by remember { mutableStateOf("") }
    var tp by remember { mutableStateOf("") }
    var outcome by remember { mutableStateOf("TP") }
    var pips by remember { mutableStateOf("") }
    var confirmations by remember { mutableStateOf("0") }
    var notes by remember { mutableStateOf("") }

    Column(modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Header()
        Text("ثبت معامله جدید", color = Gold, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
            item { Field("تاریخ", date) { date = it } }
            item { Field("ساعت", time) { time = it } }
            item {
                Text("نوع معامله", color = Gold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(selected = direction == "BUY", onClick = { direction = "BUY" }, label = { Text("BUY") })
                    Spacer(Modifier.width(10.dp))
                    FilterChip(selected = direction == "SELL", onClick = { direction = "SELL" }, label = { Text("SELL") })
                }
            }
            item { Field("نقطه ورود ۱", e1, true) { e1 = it } }
            item { Field("نقطه ورود ۲", e2, true) { e2 = it } }
            item { Field("حد ضرر (SL)", sl, true) { sl = it } }
            item { Field("حد سود (TP)", tp, true) { tp = it } }
            item {
                Text("نتیجه معامله", color = Gold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("TP", "SL", "BE").forEach { v ->
                        FilterChip(selected = outcome == v, onClick = { outcome = v }, label = { Text(v) })
                    }
                }
            }
            item { Field("سود / ضرر (PIP)", pips, true) { pips = it } }
            item { Field("تعداد تأییدیه‌های ورود", confirmations, true) { confirmations = it } }
            item { Field("یادداشت", notes) { notes = it } }
            item {
                Button(
                    onClick = {
                        onSave(
                            Trade(
                                date = date, time = time, direction = direction,
                                entry1 = e1.toDoubleOrNull(), entry2 = e2.toDoubleOrNull(),
                                stopLoss = sl.toDoubleOrNull(), takeProfit = tp.toDoubleOrNull(),
                                outcome = outcome, pipResult = pips.toDoubleOrNull(),
                                confirmations = confirmations.toIntOrNull() ?: 0, notes = notes
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black)
                ) { Text("ذخیره معامله", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun Field(label: String, value: String, numeric: Boolean = false, onValue: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onValue, label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Gold, unfocusedBorderColor = Gold.copy(alpha = .4f),
            focusedLabelColor = Gold, cursorColor = Gold
        )
    )
}

@Composable
private fun JournalScreen(trades: List<Trade>, modifier: Modifier = Modifier, onDelete: (Trade) -> Unit) {
    Column(modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Header()
        Text("ژورنال معاملات", color = Gold, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        if (trades.isEmpty()) {
            Text("هنوز معامله‌ای ثبت نشده است.", color = Muted, modifier = Modifier.padding(top = 16.dp))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(vertical = 12.dp)) {
                items(trades, key = { it.id }) { trade ->
                    Card(colors = CardDefaults.cardColors(containerColor = Panel),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .35f))) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${trade.direction}  •  XAUUSD", color = if (trade.direction == "BUY") Green else Red, fontWeight = FontWeight.Bold)
                                Text("${trade.pipResult ?: 0.0} PIP", color = Gold, fontWeight = FontWeight.Bold)
                            }
                            Text("${trade.date}  |  ${trade.time}", color = Muted, fontSize = 12.sp)
                            Text("ورود: ${trade.entry1 ?: "—"} / ${trade.entry2 ?: "—"}   SL: ${trade.stopLoss ?: "—"}   TP: ${trade.takeProfit ?: "—"}",
                                color = Color.White, fontSize = 12.sp)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("نتیجه: ${trade.outcome}  •  تأییدیه: ${trade.confirmations}", color = Muted, fontSize = 12.sp)
                                TextButton(onClick = { onDelete(trade) }) { Text("حذف", color = Red) }
                            }
                        }
                    }
                }
            }
        }
    }
}
