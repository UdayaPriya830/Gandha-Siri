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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.gandhasiri.app.navigation.Screen
import com.gandhasiri.app.ui.theme.*
import com.gandhasiri.app.viewmodel.GandhaSiriViewModel
import java.text.SimpleDateFormat
import java.util.*

// ── Tree Detail ────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreeDetailScreen(nav: NavController, treeId: String, vm: GandhaSiriViewModel = hiltViewModel()) {
    val trees by vm.trees.collectAsState()
    val tree  = trees.firstOrNull { it.treeId == treeId } ?: return

    Scaffold(
        containerColor = SandalCream,
        topBar = {
            TopAppBar(
                title = { Text(tree.treeId, color = HeartwoodGold, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SandalDark),
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = SandalCream)
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            // Hero image
            AsyncImage(model = tree.photoPath, contentDescription = "Tree",
                modifier = Modifier.fillMaxWidth().height(220.dp), contentScale = ContentScale.Crop)

            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(tree.nickname.ifBlank { "Sandalwood Tree" },
                    style = MaterialTheme.typography.headlineMedium, color = SandalDark, fontWeight = FontWeight.Bold)

                // Info chips row
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoChip("📅 ${tree.plantingYear}")
                    InfoChip("📏 ${tree.girthCm} cm")
                    InfoChip("📍 ${"%0.3f".format(tree.latitude)}")
                }

                // Maturity progress
                val pct = vm.maturityPercent(tree.girthCm)
                val harvestYear = vm.estimateHarvest(tree.girthCm, tree.plantingYear)
                Card(colors = CardDefaults.cardColors(containerColor = ForestGreen.copy(0.1f)),
                    shape = RoundedCornerShape(12.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Heartwood Maturity", style = MaterialTheme.typography.titleMedium,
                            color = ForestGreen, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { pct / 100f },
                            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                            color = if (pct >= 70) ForestGreen else HeartwoodGold,
                            trackColor = SandalLight.copy(0.3f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("$pct% ready", style = MaterialTheme.typography.bodySmall, color = SandalMid)
                            Text("Est. harvest: $harvestYear", style = MaterialTheme.typography.bodySmall,
                                color = HeartwoodGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Action buttons
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { nav.navigate(Screen.GrowthTracker.createRoute(treeId)) },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, SandalMid)
                    ) {
                        Icon(Icons.Default.ShowChart, null, tint = SandalMid)
                        Spacer(Modifier.width(4.dp))
                        Text("Growth", color = SandalMid)
                    }
                    OutlinedButton(
                        onClick = { nav.navigate(Screen.Maturity.createRoute(treeId)) },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, ForestGreen)
                    ) {
                        Icon(Icons.Default.Nature, null, tint = ForestGreen)
                        Spacer(Modifier.width(4.dp))
                        Text("Maturity", color = ForestGreen)
                    }
                }

                if (tree.notes.isNotBlank()) {
                    Card(colors = CardDefaults.cardColors(containerColor = HeartwoodGold.copy(0.1f))) {
                        Column(Modifier.padding(12.dp)) {
                            Text("Notes", style = MaterialTheme.typography.labelLarge, color = HeartwoodGold)
                            Text(tree.notes, style = MaterialTheme.typography.bodyMedium, color = SandalDark)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoChip(text: String) {
    Surface(shape = RoundedCornerShape(20.dp), color = SandalMid.copy(0.15f)) {
        Text(text, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall, color = SandalDark)
    }
}

// ── Growth Tracker ─────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrowthTrackerScreen(nav: NavController, treeId: String, vm: GandhaSiriViewModel = hiltViewModel()) {
    val logs by vm.getGirthLogs(treeId).collectAsState()
    var showSheet  by remember { mutableStateOf(false) }
    var newGirth   by remember { mutableStateOf("") }
    var newNote    by remember { mutableStateOf("") }
    val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    Scaffold(
        containerColor = SandalCream,
        topBar = {
            TopAppBar(
                title = { Text("Growth Tracker", color = SandalCream, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SandalDark),
                navigationIcon = { IconButton(onClick = { nav.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, null, tint = SandalCream) }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showSheet = true }, containerColor = ForestGreen) {
                Icon(Icons.Default.Add, null, tint = SandalCream)
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState())) {
            Text("Tree: $treeId", style = MaterialTheme.typography.labelLarge, color = HeartwoodGold)
            Spacer(Modifier.height(16.dp))

            if (logs.isEmpty()) {
                Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                    Text("No growth data yet. Tap + to add a measurement.",
                        color = SandalMid, textAlign = TextAlign.Center)
                }
            } else {
                // Simple bar chart using composables
                Text("Girth History (cm)", style = MaterialTheme.typography.titleMedium,
                    color = SandalDark, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                val maxGirth = logs.maxOfOrNull { it.girthCm } ?: 1f
                logs.forEachIndexed { i, log ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(fmt.format(Date(log.loggedAt)),
                            style = MaterialTheme.typography.bodySmall, color = SandalMid,
                            modifier = Modifier.width(90.dp))
                        Box(Modifier.weight(1f).height(24.dp).clip(RoundedCornerShape(4.dp))
                            .background(SandalLight.copy(0.2f))) {
                            Box(Modifier.fillMaxHeight()
                                .fillMaxWidth(log.girthCm / maxGirth)
                                .background(if (i == logs.lastIndex) ForestGreen else SandalMid)
                                .clip(RoundedCornerShape(4.dp)))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("${log.girthCm}cm", style = MaterialTheme.typography.bodySmall,
                            color = SandalDark, fontWeight = FontWeight.Bold)
                    }
                }

                if (logs.size >= 2) {
                    Spacer(Modifier.height(16.dp))
                    val growth = logs.last().girthCm - logs.first().girthCm
                    Card(colors = CardDefaults.cardColors(containerColor = ForestGreen.copy(0.1f))) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.TrendingUp, null, tint = ForestGreen)
                            Spacer(Modifier.width(8.dp))
                            Text("Total growth: +${"%.1f".format(growth)} cm",
                                color = ForestGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        ModalBottomSheet(onDismissRequest = { showSheet = false },
            containerColor = SandalCream) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Add Measurement", style = MaterialTheme.typography.titleLarge,
                    color = SandalDark, fontWeight = FontWeight.Bold)
                OutlinedTextField(newGirth, { newGirth = it }, Modifier.fillMaxWidth(),
                    label = { Text("Girth (cm)") })
                OutlinedTextField(newNote, { newNote = it }, Modifier.fillMaxWidth(),
                    label = { Text("Note (optional)") })
                Button(
                    onClick = {
                        newGirth.toFloatOrNull()?.let { g ->
                            vm.addGirthMeasurement(treeId, g, newNote)
                            showSheet = false; newGirth = ""; newNote = ""
                        }
                    },
                    Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) { Text("Save Measurement", color = SandalCream) }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

// ── Maturity Calculator ────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaturityScreen(nav: NavController, treeId: String, vm: GandhaSiriViewModel = hiltViewModel()) {
    val trees by vm.trees.collectAsState()
    val tree  = trees.firstOrNull { it.treeId == treeId }
    var girth by remember { mutableStateOf(tree?.girthCm?.toString() ?: "") }
    var age   by remember { mutableStateOf(
        tree?.let { (Calendar.getInstance().get(Calendar.YEAR) - it.plantingYear).toString() } ?: "") }

    val pct         = vm.maturityPercent(girth.toFloatOrNull() ?: 0f)
    val harvestYear = vm.estimateHarvest(girth.toFloatOrNull() ?: 0f, tree?.plantingYear ?: 2020)

    Scaffold(
        containerColor = SandalCream,
        topBar = {
            TopAppBar(
                title = { Text("Maturity Calculator 🌱", color = SandalCream, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SandalDark),
                navigationIcon = { IconButton(onClick = { nav.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, null, tint = SandalCream) }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(24.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Big circular percentage display
            Box(Modifier.size(180.dp).clip(androidx.compose.foundation.shape.CircleShape)
                .background(SandalDark), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$pct%", style = MaterialTheme.typography.displayLarge,
                        color = if (pct >= 70) ForestGreen else HeartwoodGold, fontWeight = FontWeight.Bold)
                    Text("Maturity", style = MaterialTheme.typography.bodySmall, color = SandalLight)
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = HeartwoodGold.copy(0.15f)),
                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Estimated Harvest Year", style = MaterialTheme.typography.titleMedium, color = SandalMid)
                    Text("$harvestYear", style = MaterialTheme.typography.displayLarge,
                        color = HeartwoodGold, fontWeight = FontWeight.Bold)
                }
            }

            OutlinedTextField(girth, { girth = it }, Modifier.fillMaxWidth(),
                label = { Text("Current Girth (cm)") })
            OutlinedTextField(age, { age = it }, Modifier.fillMaxWidth(),
                label = { Text("Tree Age (years)") })

            Card(colors = CardDefaults.cardColors(containerColor = SandalMid.copy(0.1f))) {
                Text(
                    "⚠️ This is a simulated estimate based on standard Santalum album growth models. " +
                    "Heartwood readiness is confirmed at ≥60 cm girth by the Forest Department.",
                    Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall, color = SandalMid
                )
            }
        }
    }
}
