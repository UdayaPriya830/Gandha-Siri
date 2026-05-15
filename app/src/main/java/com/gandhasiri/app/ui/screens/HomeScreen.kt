package com.gandhasiri.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.gandhasiri.app.navigation.Screen
import com.gandhasiri.app.ui.theme.*
import com.gandhasiri.app.viewmodel.GandhaSiriViewModel

@Composable
fun HomeScreen(nav: NavController, vm: GandhaSiriViewModel = hiltViewModel()) {
    val trees by vm.trees.collectAsState()

    Scaffold(
        containerColor = SandalCream,
        bottomBar = { BottomNavBar(nav, Screen.Home.route) }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            // Greeting card
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SandalDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("🌿 Namaskara, Farmer!", style = MaterialTheme.typography.headlineMedium,
                        color = SandalCream, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("ನಿಮ್ಮ ಗಂಧದ ತೋಟಕ್ಕೆ ಸ್ವಾಗತ", style = MaterialTheme.typography.bodyMedium,
                        color = HeartwoodGold)
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        StatChip("${trees.size}", "Trees Registered")
                        StatChip("${(trees.size * 3.2).toInt()}%", "Security Score")
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Text("Quick Actions", style = MaterialTheme.typography.titleLarge,
                color = SandalDark, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            // 2x2 grid of action cards
            val actions = listOf(
                Triple("My Trees 🌳",    "View & manage your trees",  Screen.TreeList.route),
                Triple("Tree Map 📍",    "See trees on the map",       Screen.TreeMap.route),
                Triple("Panic Alert 🚨", "Alert your neighbours",      Screen.PanicAlert.route),
                Triple("Legal Guide ⚖️", "Harvest procedure guide",    Screen.LegalGuide.route),
                Triple("AI Assistant 🤖","Ask farming questions",       Screen.AiChat.route),
                Triple("Security 🛡️",   "Check your farm security",   Screen.Security.route),
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                actions.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { (title, sub, route) ->
                            ActionCard(Modifier.weight(1f), title, sub) { nav.navigate(route) }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            // Add tree FAB section
            Button(
                onClick = { nav.navigate(Screen.TreeRegister.route) },
                Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, null, tint = SandalCream)
                Spacer(Modifier.width(8.dp))
                Text("Register New Tree", color = SandalCream, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
fun StatChip(value: String, label: String) {
    Column {
        Text(value, style = MaterialTheme.typography.headlineMedium,
            color = HeartwoodGold, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall, color = SandalLight)
    }
}

@Composable
fun ActionCard(modifier: Modifier, title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        onClick = onClick, modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = SandalCream),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, SandalLight.copy(0.4f))
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium,
                color = SandalDark, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SandalMid)
        }
    }
}

// ── Bottom Nav Bar (shared) ────────────────────────────────────────────────
@Composable
fun BottomNavBar(nav: NavController, currentRoute: String) {
    data class NavItem(val label: String, val icon: ImageVector, val route: String)
    val items = listOf(
        NavItem("Home",     Icons.Default.Home,        Screen.Home.route),
        NavItem("Trees",    Icons.Default.Forest,      Screen.TreeList.route),
        NavItem("Map",      Icons.Default.Map,         Screen.TreeMap.route),
        NavItem("Security", Icons.Default.Security,    Screen.Security.route),
        NavItem("AI Chat",  Icons.Default.SmartToy,    Screen.AiChat.route),
    )
    NavigationBar(containerColor = SandalDark) {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick  = { nav.navigate(item.route) { launchSingleTop = true } },
                icon     = { Icon(item.icon, item.label) },
                label    = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                colors   = NavigationBarItemDefaults.colors(
                    selectedIconColor   = HeartwoodGold,
                    selectedTextColor   = HeartwoodGold,
                    unselectedIconColor = SandalLight,
                    unselectedTextColor = SandalLight,
                    indicatorColor      = SandalMid
                )
            )
        }
    }
}
