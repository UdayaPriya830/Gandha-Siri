package com.gandhasiri.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.gandhasiri.app.navigation.Screen
import com.gandhasiri.app.ui.theme.*
import com.gandhasiri.app.viewmodel.GandhaSiriViewModel
import java.text.SimpleDateFormat
import java.util.*

// ── Tree List ──────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreeListScreen(nav: NavController, vm: GandhaSiriViewModel = hiltViewModel()) {
    val trees by vm.trees.collectAsState()

    Scaffold(
        containerColor = SandalCream,
        topBar = {
            TopAppBar(
                title = { Text("My Trees 🌳", color = SandalCream, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SandalDark),
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = SandalCream)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { nav.navigate(Screen.TreeRegister.route) },
                containerColor = ForestGreen, contentColor = SandalCream
            ) { Icon(Icons.Default.Add, "Add Tree") }
        },
        bottomBar = { BottomNavBar(nav, Screen.TreeList.route) }
    ) { padding ->
        if (trees.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🌱", fontSize = 64.sp)
                    Spacer(Modifier.height(16.dp))
                    Text("No trees registered yet", style = MaterialTheme.typography.titleLarge, color = SandalMid)
                    Text("Tap + to register your first tree!", style = MaterialTheme.typography.bodyMedium, color = SandalLight)
                }
            }
        } else {
            LazyColumn(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(trees) { tree ->
                    Card(
                        onClick = { nav.navigate(Screen.TreeDetail.createRoute(tree.treeId)) },
                        colors = CardDefaults.cardColors(containerColor = SandalCream),
                        elevation = CardDefaults.cardElevation(2.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SandalLight.copy(0.3f))
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = tree.photoPath,
                                contentDescription = "Tree photo",
                                modifier = Modifier.size(72.dp).clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(tree.treeId, style = MaterialTheme.typography.labelSmall,
                                    color = HeartwoodGold, fontWeight = FontWeight.Bold)
                                Text(tree.nickname.ifBlank { "Sandalwood Tree" },
                                    style = MaterialTheme.typography.titleMedium, color = SandalDark)
                                Text("Girth: ${tree.girthCm} cm  •  ${tree.plantingYear}",
                                    style = MaterialTheme.typography.bodySmall, color = SandalMid)
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (tree.girthCm / 60f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                                    color = ForestGreen, trackColor = SandalLight.copy(0.3f)
                                )
                            }
                            Icon(Icons.Default.ChevronRight, null, tint = SandalLight)
                        }
                    }
                }
            }
        }
    }
}

// ── Tree Register ──────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreeRegisterScreen(nav: NavController, vm: GandhaSiriViewModel = hiltViewModel()) {
    val ctx = LocalContext.current
    var farmerName by remember { mutableStateOf("") }
    var village    by remember { mutableStateOf("") }
    var girth      by remember { mutableStateOf("") }
    var year       by remember { mutableStateOf(Calendar.getInstance().get(Calendar.YEAR).toString()) }
    var nickname   by remember { mutableStateOf("") }
    var notes      by remember { mutableStateOf("") }
    var photoUri   by remember { mutableStateOf<Uri?>(null) }
    var lat        by remember { mutableDoubleStateOf(12.9716) }  // default Bangalore
    var lng        by remember { mutableDoubleStateOf(77.5946) }
    var registered by remember { mutableStateOf<String?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        photoUri = uri
    }

    Scaffold(
        containerColor = SandalCream,
        topBar = {
            TopAppBar(
                title = { Text("Register New Tree", color = SandalCream, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SandalDark),
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = SandalCream)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Photo picker
            Box(
                Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp))
                    .background(SandalMid.copy(0.1f)).border(2.dp, SandalLight, RoundedCornerShape(12.dp))
                    .clickable { launcher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (photoUri != null) {
                    AsyncImage(model = photoUri, contentDescription = null,
                        modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CameraAlt, null, tint = SandalMid, modifier = Modifier.size(48.dp))
                        Text("Tap to capture tree photo", color = SandalMid)
                    }
                }
            }

            OutlinedTextField(farmerName, { farmerName = it }, Modifier.fillMaxWidth(),
                label = { Text("Farmer Name") }, leadingIcon = { Icon(Icons.Default.Person, null) })
            OutlinedTextField(village, { village = it }, Modifier.fillMaxWidth(),
                label = { Text("Village Name") }, leadingIcon = { Icon(Icons.Default.LocationCity, null) })
            OutlinedTextField(girth, { girth = it }, Modifier.fillMaxWidth(),
                label = { Text("Current Girth (cm)") }, leadingIcon = { Icon(Icons.Default.Straighten, null) })
            OutlinedTextField(year, { year = it }, Modifier.fillMaxWidth(),
                label = { Text("Planting Year") }, leadingIcon = { Icon(Icons.Default.CalendarMonth, null) })
            OutlinedTextField(nickname, { nickname = it }, Modifier.fillMaxWidth(),
                label = { Text("Tree Nickname (optional)") })
            OutlinedTextField(notes, { notes = it }, Modifier.fillMaxWidth(),
                label = { Text("Notes (optional)") }, minLines = 2)

            // GPS note
            Card(colors = CardDefaults.cardColors(containerColor = ForestGreen.copy(0.1f)),
                shape = RoundedCornerShape(8.dp)) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = ForestGreen)
                    Spacer(Modifier.width(8.dp))
                    Text("GPS: ${"%.4f".format(lat)}, ${"%.4f".format(lng)}",
                        style = MaterialTheme.typography.bodySmall, color = ForestGreen)
                }
            }

            registered?.let { id ->
                Card(colors = CardDefaults.cardColors(containerColor = ForestGreen.copy(0.15f)),
                    shape = RoundedCornerShape(8.dp)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("✅ Tree Registered!", color = ForestGreen, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Text("ID: $id", color = SandalDark, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Button(
                onClick = {
                    if (farmerName.isNotBlank() && girth.isNotBlank()) {
                        vm.registerTree(
                            farmerName, village, photoUri?.toString() ?: "",
                            lat, lng, girth.toFloatOrNull() ?: 0f,
                            year.toIntOrNull() ?: 2024, nickname, notes
                        ) { id ->
                            registered = id
                        }
                    }
                },
                Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SandalMid),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, null, tint = SandalCream)
                Spacer(Modifier.width(8.dp))
                Text("Register Tree & Generate ID", color = SandalCream, fontWeight = FontWeight.Bold)
            }
        }
    }
}
