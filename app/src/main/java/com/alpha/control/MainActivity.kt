package com.alpha.control

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Purple = Color(0xFF6D4AFF)
private val Ink = Color(0xFF211B35)
private val Muted = Color(0xFF777286)
private val Surface = Color(0xFFF7F5FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AlphaControlApp() }
    }
}

@Composable
fun AlphaControlApp() {
    var tab by remember { mutableStateOf(0) }
    MaterialTheme(colorScheme = lightColorScheme(primary = Purple, background = Surface, surface = Color.White)) {
        Scaffold(
            containerColor = Surface,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf(Icons.Default.Wifi to "Network", Icons.Default.Devices to "Devices", Icons.Default.Security to "Security", Icons.Default.Settings to "Settings").forEachIndexed { i, item ->
                        NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = { Icon(item.first, null) }, label = { Text(item.second) })
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(22.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(Purple, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Wifi, null, tint = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("ALPHA CONTROL", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text("Your network. Your rules.", fontSize = 12.sp, color = Muted)
                    }
                }
                Spacer(Modifier.height(24.dp))
                when (tab) {
                    0 -> NetworkScreen()
                    1 -> DevicesScreen()
                    2 -> InfoScreen("Security", "Temporary restrictions only. Every future device-control action must include a restore or reconnect path.")
                    else -> InfoScreen("Settings", "Alpha Control is designed to grow beyond Wi-Fi management. More modules will be added here.")
                }
            }
        }
    }
}

@Composable
private fun NetworkScreen() {
    Text("Network overview", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
    Spacer(Modifier.height(16.dp))
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Router, null, tint = Purple, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Airtel Xstream Fiber", fontWeight = FontWeight.SemiBold, color = Ink)
                    Text("Gateway: 192.168.1.1", color = Muted, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("Router control not connected", color = Purple, fontWeight = FontWeight.SemiBold)
            Text("Live pause/disconnect controls are not implemented yet. We will only enable them after verifying a supported router interface.", color = Muted, fontSize = 13.sp)
        }
    }
    Spacer(Modifier.height(18.dp))
    Text("Planned controls", fontWeight = FontWeight.Bold, color = Ink, fontSize = 17.sp)
    Spacer(Modifier.height(10.dp))
    FeatureRow("Pause internet", "Temporarily pause a selected device")
    FeatureRow("Disconnect device", "Only if the router supports it")
    FeatureRow("Restore access", "Reconnect or restore internet at any time")
}

@Composable
private fun DevicesScreen() {
    Text("Your devices", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
    Spacer(Modifier.height(8.dp))
    Text("Reference list from your router screenshots — not live discovery.", color = Muted, fontSize = 12.sp)
    Spacer(Modifier.height(14.dp))
    val devices = listOf("V2506", "V2407", "V2037", "V2439", "LGwebOSTV", "myspace")
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(devices) { device ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Devices, null, tint = Purple)
                    Spacer(Modifier.width(12.dp))
                    Text(device, color = Ink, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.weight(1f))
                    Text("Reference", color = Muted, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun FeatureRow(title: String, detail: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(15.dp)) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CheckCircleOutline, null, tint = Purple)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.SemiBold, color = Ink)
                Text(detail, fontSize = 12.sp, color = Muted)
            }
        }
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun InfoScreen(title: String, body: String) {
    Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
    Spacer(Modifier.height(16.dp))
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
        Text(body, Modifier.padding(20.dp), color = Muted, fontSize = 14.sp)
    }
}