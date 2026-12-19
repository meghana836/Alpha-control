package com.alpha.control

import android.content.Context
import android.content.Intent
import android.net.wifi.WifiManager
import android.net.Uri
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
import java.io.BufferedReader
import java.io.FileReader
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

private val Purple = Color(0xFF6D4AFF)
private val Ink = Color(0xFF211B35)
private val Muted = Color(0xFF777286)
private val Back = Color(0xFFF7F5FC)

data class LanDevice(val ip: String, val mac: String?, val isThisPhone: Boolean = false)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AlphaControlApp(this) }
    }
}

@Composable
fun AlphaControlApp(activity: MainActivity) {
    var tab by remember { mutableIntStateOf(0) }
    var devices by remember { mutableStateOf<List<LanDevice>>(emptyList()) }
    var scanning by remember { mutableStateOf(false) }
    var scanMessage by remember { mutableStateOf("Scan your local Wi-Fi to discover reachable devices.") }
    var gateway by remember { mutableStateOf("192.168.1.1") }
    var localIp by remember { mutableStateOf("--") }

    fun scanNetwork() {
        if (scanning) return
        scanning = true
        scanMessage = "Scanning the local network…"
        Thread {
            val result = discoverDevices(activity)
            activity.runOnUiThread {
                devices = result.first
                gateway = result.second
                localIp = result.third
                scanning = false
                scanMessage = if (result.first.isEmpty()) {
                    "No devices responded. Some devices hide from network scans; check that this phone is connected to the same Wi-Fi."
                } else {
                    "Found ${result.first.size} reachable device(s). This is a local network scan, not the router's full client list."
                }
            }
        }.start()
    }

    LaunchedEffect(Unit) { scanNetwork() }

    MaterialTheme(colorScheme = lightColorScheme(primary = Purple, background = Back, surface = Color.White)) {
        Scaffold(
            containerColor = Back,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf(Icons.Default.Wifi to "Network", Icons.Default.Devices to "Devices", Icons.Default.Security to "Control", Icons.Default.Settings to "Settings").forEachIndexed { i, item ->
                        NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = { Icon(item.first, null) }, label = { Text(item.second) })
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(Purple, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Wifi, null, tint = Color.White)
                    }
                    Spacer(Modifier.width(11.dp))
                    Column {
                        Text("ALPHA CONTROL", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text("Your network. Your rules.", fontSize = 12.sp, color = Muted)
                    }
                }
                Spacer(Modifier.height(20.dp))
                when (tab) {
                    0 -> NetworkScreen(gateway, localIp, scanning, scanMessage, ::scanNetwork) {
                        // Fall back to the known Airtel gateway if DHCP detection is unavailable.
                        val parts = gateway.split(".")
                        val validGateway = parts.size == 4 && parts.all { it.toIntOrNull() in 0..255 }
                        val routerAddress = if (validGateway) gateway else "192.168.1.1"
                        activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("http://$routerAddress")))
                    }
                    1 -> DevicesScreen(devices, scanning, scanMessage, ::scanNetwork)
                    2 -> ControlScreen()
                    else -> SettingsScreen(gateway, localIp)
                }
            }
        }
    }
}

@Composable
private fun NetworkScreen(gateway: String, localIp: String, scanning: Boolean, message: String, onScan: () -> Unit, onRouter: () -> Unit) {
    Text("Network overview", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
    Spacer(Modifier.height(14.dp))
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Router, null, tint = Purple, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Wi-Fi gateway", fontWeight = FontWeight.SemiBold, color = Ink)
                    Text(gateway, color = Muted, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = Back)
            Spacer(Modifier.height(12.dp))
            Text("This phone's local IP", fontSize = 12.sp, color = Muted)
            Text(localIp, fontWeight = FontWeight.SemiBold, color = Ink)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onRouter, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.OpenInBrowser, null)
                Spacer(Modifier.width(8.dp))
                Text("Open router admin page")
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    Button(onClick = onScan, enabled = !scanning, modifier = Modifier.fillMaxWidth()) {
        if (scanning) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
        else Icon(Icons.Default.Radar, null)
        Spacer(Modifier.width(8.dp))
        Text(if (scanning) "Scanning…" else "Scan Wi-Fi devices")
    }
    Spacer(Modifier.height(8.dp))
    Text(message, color = Muted, fontSize = 12.sp)
    Spacer(Modifier.height(14.dp))
    Text("Important", color = Ink, fontWeight = FontWeight.Bold)
    Text("Finding a device does not give this app permission to disconnect it. Router-level controls are kept disabled until the exact Airtel router model and its supported management method are verified.", color = Muted, fontSize = 13.sp)
}

@Composable
private fun DevicesScreen(devices: List<LanDevice>, scanning: Boolean, message: String, onScan: () -> Unit) {
    Text("Discovered devices", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
    Spacer(Modifier.height(8.dp))
    Text(message, color = Muted, fontSize = 12.sp)
    Spacer(Modifier.height(12.dp))
    OutlinedButton(onClick = onScan, enabled = !scanning, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Default.Refresh, null)
        Spacer(Modifier.width(8.dp))
        Text("Scan again")
    }
    Spacer(Modifier.height(10.dp))
    if (devices.isEmpty()) {
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Devices, null, tint = Purple, modifier = Modifier.size(32.dp))
                Spacer(Modifier.height(8.dp))
                Text("No scan results yet", fontWeight = FontWeight.SemiBold, color = Ink)
                Text("Tap Scan again while connected to your home Wi-Fi.", color = Muted, fontSize = 12.sp)
            }
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
            items(devices, key = { it.ip }) { device ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (device.isThisPhone) Icons.Default.PhoneAndroid else Icons.Default.Devices, null, tint = Purple)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(if (device.isThisPhone) "This phone" else "Network device", fontWeight = FontWeight.SemiBold, color = Ink)
                            Text(device.ip, color = Muted, fontSize = 12.sp)
                            Text(device.mac ?: "MAC not available", color = Muted, fontSize = 11.sp)
                        }
                        Text("Reachable", color = Color(0xFF26834A), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlScreen() {
    Text("Device controls", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
    Spacer(Modifier.height(14.dp))
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(18.dp)) {
            Icon(Icons.Default.Lock, tint = Purple, contentDescription = null, modifier = Modifier.size(30.dp))
            Spacer(Modifier.height(10.dp))
            Text("Router integration not verified", fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(6.dp))
            Text("Pause, disconnect and restore actions are not enabled yet. Your Airtel router must expose a supported local API or management interface. A normal Android app cannot force another device off Wi-Fi by itself.", color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            Text("Permanent blocking is intentionally excluded. Any future restriction will be temporary and include a restore action.", color = Purple, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun SettingsScreen(gateway: String, localIp: String) {
    Text("Settings", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
    Spacer(Modifier.height(14.dp))
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(18.dp)) {
            Text("Current network details", fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(10.dp))
            Text("Gateway: $gateway", color = Muted, fontSize = 13.sp)
            Text("Phone IP: $localIp", color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            Text("App version 1.1 • Local network discovery", color = Purple, fontSize = 12.sp)
        }
    }
}

private fun discoverDevices(context: Context): Triple<List<LanDevice>, String, String> {
    val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
    @Suppress("DEPRECATION")
    val dhcp = wifi.dhcpInfo
    val ipInt = dhcp?.ipAddress ?: 0
    val mask = dhcp?.netmask ?: 0
    val gatewayInt = dhcp?.gateway ?: 0
    if (ipInt == 0 || mask == 0) return Triple(emptyList(), "Unavailable", "Unavailable")

    fun ipString(value: Int): String = listOf(value and 255, (value shr 8) and 255, (value shr 16) and 255, (value shr 24) and 255).joinToString(".")
    val local = ipString(ipInt)
    val router = ipString(gatewayInt)
    val network = ipInt and mask
    val broadcast = network or mask.inv()
    val found = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()
    found.add(local)
    found.add(router)

    val pool = Executors.newFixedThreadPool(48)
    val tasks = (network + 1 until broadcast).filter { it != ipInt && it != gatewayInt }.map { candidate ->
        pool.submit {
            val address = ipString(candidate)
            try {
                val host = InetAddress.getByName(address)
                var alive = host.isReachable(300)
                if (!alive) {
                    for (port in intArrayOf(80, 443, 5555, 8008)) {
                        try {
                            Socket().use { it.connect(InetSocketAddress(address, port), 180) }
                            alive = true
                            break
                        } catch (_: Exception) { }
                    }
                }
                if (alive) found.add(address)
            } catch (_: Exception) { }
        }
    }
    tasks.forEach { try { it.get(5, TimeUnit.SECONDS) } catch (_: Exception) { } }
    pool.shutdownNow()

    val macs = HashMap<String, String>()
    try {
        BufferedReader(FileReader("/proc/net/arp")).useLines { lines ->
            lines.drop(1).forEach { line ->
                val parts = line.trim().split(Regex("\\s+"))
                if (parts.size >= 4 && parts[3] != "00:00:00:00:00:00") macs[parts[0]] = parts[3]
            }
        }
    } catch (_: Exception) { }
    val result = found.map { address -> LanDevice(address, macs[address], address == local) }.sortedBy { it.ip }
    return Triple(result, router, local)
}
