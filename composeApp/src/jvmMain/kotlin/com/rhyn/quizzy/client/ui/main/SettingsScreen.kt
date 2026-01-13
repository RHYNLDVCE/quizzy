// file: src/jvmMain/kotlin/com/rhyn/quizzy/client/ui/main/SettingsScreen.kt

package com.rhyn.quizzy.client.ui.main

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.Collections

@Composable
fun SettingsScreen() {
    var ipAddress by remember { mutableStateOf("Checking...") }

    // Realtime update: Check IP every 2 seconds
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            while (true) {
                val newIp = getLocalIpAddress()
                withContext(Dispatchers.Main) {
                    ipAddress = newIp
                }
                delay(2000)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "General Settings",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // IP Address Card
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "Server Connectivity",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "This IP address is used by students to connect to the server. Ensure your laptop and the students' devices are on the same Wi-Fi network.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row {
                    Text(
                        text = "Current IP Address: ",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = ipAddress,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

/**
 * Helper to iterate network interfaces and find the active local IPv4 address.
 * Prioritizes physical interfaces (site-local) and filters out virtual ones like Tailscale/Docker.
 */
fun getLocalIpAddress(): String {
    try {
        val interfaces = NetworkInterface.getNetworkInterfaces()
        val validAddresses = ArrayList<String>()

        for (iface in Collections.list(interfaces)) {
            // 1. Basic Filters: Must be Up and not Loopback
            if (iface.isLoopback || !iface.isUp) continue

            // 2. Name Filters: Skip obvious virtual interfaces based on name
            val name = iface.name.lowercase()
            if (name.contains("tailscale") ||
                name.contains("docker") ||
                name.contains("cni") ||
                name.contains("veth")) {
                continue
            }

            val addresses = iface.inetAddresses
            for (addr in Collections.list(addresses)) {
                if (addr is Inet4Address) {
                    // 3. Site Local Preference: 192.168.x.x, 10.x.x.x, 172.16.x.x
                    // This excludes Carrier Grade NAT (100.x.x.x) used by Tailscale
                    if (addr.isSiteLocalAddress) {
                        return addr.hostAddress
                    }
                    // Keep non-site-local (but valid IPv4) as backup just in case
                    validAddresses.add(addr.hostAddress)
                }
            }
        }

        // Return backup if no site-local found, or error
        return validAddresses.firstOrNull() ?: "No Network Connected"
    } catch (e: Exception) {
        return "Error: ${e.message}"
    }
}