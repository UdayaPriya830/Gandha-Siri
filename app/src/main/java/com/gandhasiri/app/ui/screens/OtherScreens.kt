package com.gandhasiri.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.gandhasiri.app.BuildConfig
import com.gandhasiri.app.navigation.Screen
import com.gandhasiri.app.ui.theme.*
import com.gandhasiri.app.viewmodel.GandhaSiriViewModel
import kotlinx.coroutines.*
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

// ── AI Chat ────────────────────────────────────────────────────────────────
private data class ChatMsg(val role: String, val text: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiChatScreen(nav: NavController) {
    val messages = remember {
        mutableStateListOf<ChatMsg>(
            ChatMsg(
                "assistant",
                "Namaskara! 🌿 I am Gandha-Siri's AI assistant. Ask me anything about sandalwood farming, pest control, or legal procedures!"
            )
        )
    }
    var input by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val quickQuestions = listOf(
        "When can I harvest my tree?",
        "How to prevent pest attacks?",
        "What is the legal procedure?",
        "Best fertilizer for sandalwood?"
    )

    suspend fun sendToAI(userMsg: String) {
        messages.add(ChatMsg("user", userMsg))
        loading = true
        try {
            // ── Smart Hardcoded AI Responses (works offline, no API key needed) ──
            val lowerMsg = userMsg.lowercase()
            val reply = when {
                lowerMsg.contains("harvest") || lowerMsg.contains("cut") ->
                    "🌿 Sandalwood can be harvested when the girth reaches 60 cm (about 15-20 years). " +
                    "You must notify the Forest Department and get a Harvest Permit before cutting. " +
                    "Sell only through authorized KSDL depots. Use the Legal Guide in this app for step-by-step procedure!"

                lowerMsg.contains("pest") || lowerMsg.contains("insect") || lowerMsg.contains("disease") ->
                    "🐛 Common sandalwood pests: Spike disease (spread by insects), stem borers, and root rot. " +
                    "Prevention: Apply neem oil spray monthly, maintain proper spacing between trees, " +
                    "remove infected branches immediately. Contact your local Agriculture Department for free consultation."

                lowerMsg.contains("fertilizer") || lowerMsg.contains("water") || lowerMsg.contains("grow") ->
                    "💧 Sandalwood needs a host plant (like Red Gram or Casuarina) to grow well — it is semi-parasitic! " +
                    "Water once a week for first 2 years, then monthly. " +
                    "Apply compost + neem cake twice a year. Avoid waterlogging — good drainage is essential."

                lowerMsg.contains("legal") || lowerMsg.contains("law") || lowerMsg.contains("police") || lowerMsg.contains("permit") ->
                    "⚖️ Karnataka Forest Act rules: \n" +
                    "1. Minimum girth 60 cm before harvest\n" +
                    "2. Submit Form 14 to Forest Range Officer\n" +
                    "3. Wait 7-14 days for inspection\n" +
                    "4. Get written Harvest Permit\n" +
                    "5. Transport only with Transit Pass\n" +
                    "6. Sell at KSDL authorized depot only\n" +
                    "Check the Legal Guide screen for full details!"

                lowerMsg.contains("theft") || lowerMsg.contains("steal") || lowerMsg.contains("smuggl") || lowerMsg.contains("security") ->
                    "🛡️ Protect your trees: \n" +
                    "• Install perimeter fencing and solar lights\n" +
                    "• Register all trees with unique Tree ID in this app\n" +
                    "• Add neighbour contacts and use Panic Button if suspicious\n" +
                    "• Inform local police station about your farm\n" +
                    "• Digital Tree Register is legal proof of ownership!"

                lowerMsg.contains("price") || lowerMsg.contains("sell") || lowerMsg.contains("profit") || lowerMsg.contains("money") ->
                    "💰 Sandalwood is one of the most valuable trees in the world!\n" +
                    "• Heartwood price: ₹8,000 - ₹12,000 per kg\n" +
                    "• A mature tree yields 10-20 kg heartwood\n" +
                    "• One tree can earn ₹1-2 lakhs\n" +
                    "• Sell ONLY through KSDL authorized depots for legal and best price."

                lowerMsg.contains("girth") || lowerMsg.contains("measure") || lowerMsg.contains("size") ->
                    "📏 How to measure girth: Use a measuring tape around the tree trunk at 1.3 meters height (breast height). " +
                    "Record this in the Growth Tracker every 6 months. " +
                    "Sandalwood grows 1.5-2 cm girth per year on average. " +
                    "Target: 60 cm girth for harvest eligibility."

                lowerMsg.contains("plant") || lowerMsg.contains("seed") || lowerMsg.contains("sapling") ->
                    "🌱 Planting tips for Sandalwood (Santalum album):\n" +
                    "• Best season: June-July (monsoon)\n" +
                    "• Spacing: 4m x 4m between trees\n" +
                    "• Always plant a host tree nearby (Red Gram, Casuarina)\n" +
                    "• Soil: Well-drained red or laterite soil\n" +
                    "• Avoid black cotton soil — causes root rot\n" +
                    "• Get certified saplings from Karnataka Forest Dept nursery"

                else ->
                    "🌿 Namaskara! I can help you with:\n" +
                    "• When & how to harvest sandalwood\n" +
                    "• Pest control and disease prevention\n" +
                    "• Fertilizer and watering tips\n" +
                    "• Legal procedures and permits\n" +
                    "• Security and theft prevention\n" +
                    "• Price and selling information\n\n" +
                    "Please ask me any of these topics! ಧನ್ಯವಾದ 🙏"
            }
            messages.add(ChatMsg("assistant", reply))
        } catch (e: Exception) {
            messages.add(
                ChatMsg(
                    "assistant",
                    "⚠️ Assistant temporarily unavailable.\n\nError: ${e.message}"
                )
            )
        }
        loading = false
        listState.animateScrollToItem(messages.size - 1)
    }

    Scaffold(
        containerColor = SandalCream,
        topBar = {
            TopAppBar(
                title = { Text("AI Assistant 🤖", color = SandalCream, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SandalDark),
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = SandalCream)
                    }
                }
            )
        },
        bottomBar = { BottomNavBar(nav, Screen.AiChat.route) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Quick question chips
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickQuestions.forEach { q ->
                    SuggestionChip(
                        onClick = { scope.launch { sendToAI(q) } },
                        label = { Text(q, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            // Messages
            LazyColumn(
                Modifier.weight(1f).padding(horizontal = 12.dp),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { msg ->
                    val isUser = msg.role == "user"
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        if (!isUser) {
                            Box(
                                Modifier.size(32.dp).clip(CircleShape).background(SandalDark),
                                contentAlignment = Alignment.Center
                            ) { Text("🌿", fontSize = 16.sp) }
                            Spacer(Modifier.width(6.dp))
                        }
                        Box(
                            Modifier.widthIn(max = 280.dp)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 16.dp, topEnd = 16.dp,
                                        bottomStart = if (isUser) 16.dp else 4.dp,
                                        bottomEnd = if (isUser) 4.dp else 16.dp
                                    )
                                )
                                .background(if (isUser) SandalMid else Color.White)
                                .padding(12.dp)
                        ) {
                            Text(
                                msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isUser) Color.White else SandalDark
                            )
                        }
                    }
                }
                if (loading) {
                    item {
                        Row {
                            Box(
                                Modifier.size(32.dp).clip(CircleShape).background(SandalDark),
                                contentAlignment = Alignment.Center
                            ) { Text("🌿", fontSize = 16.sp) }
                            Spacer(Modifier.width(6.dp))
                            Box(
                                Modifier.clip(RoundedCornerShape(16.dp)).background(Color.White).padding(12.dp)
                            ) {
                                Text("Thinking... 🌱", color = SandalMid, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            // Input bar
            Row(
                Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Ask about your farm...") },
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 3
                )
                FloatingActionButton(
                    onClick = {
                        val msg = input.trim()
                        if (msg.isNotBlank() && !loading) {
                            input = ""
                            scope.launch { sendToAI(msg) }
                        }
                    },
                    containerColor = SandalMid,
                    contentColor = SandalCream,
                    modifier = Modifier.size(48.dp)
                ) { Icon(Icons.Default.Send, null) }
            }
        }
    }
}

// ── Tree Map (OpenStreetMap — no API key needed) ────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreeMapScreen(nav: NavController, vm: GandhaSiriViewModel = hiltViewModel()) {
    val trees by vm.trees.collectAsState()
    val context = LocalContext.current

    Scaffold(
        containerColor = SandalCream,
        topBar = {
            TopAppBar(
                title = { Text("Tree Map 📍", color = SandalCream, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SandalDark),
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = SandalCream)
                    }
                }
            )
        },
        bottomBar = { BottomNavBar(nav, Screen.TreeMap.route) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {

            // Stats bar
            Card(
                Modifier.fillMaxWidth().padding(12.dp),
                colors = CardDefaults.cardColors(containerColor = ForestGreen.copy(0.1f))
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Forest, null, tint = ForestGreen)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${trees.size} trees registered on your farm",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ForestGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // ── OpenStreetMap (Free, no API key needed) ──
            AndroidView(
                factory = { ctx ->
                    org.osmdroid.views.MapView(ctx).apply {
                        org.osmdroid.config.Configuration.getInstance()
                            .load(ctx, ctx.getSharedPreferences("osm", 0))
                        setTileSource(org.osmdroid.tileprovider.tilesource.TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        controller.setZoom(15.0)
                        // Default center: Bangalore, Karnataka
                        controller.setCenter(org.osmdroid.util.GeoPoint(12.9716, 77.5946))
                    }
                },
                update = { mapView ->
                    mapView.overlays.clear()
                    trees.forEach { tree ->
                        val marker = org.osmdroid.views.overlay.Marker(mapView)
                        marker.position = org.osmdroid.util.GeoPoint(tree.latitude, tree.longitude)
                        marker.title = tree.treeId
                        marker.snippet = "Girth: ${tree.girthCm}cm | Planted: ${tree.plantingYear}"
                        marker.setAnchor(
                            org.osmdroid.views.overlay.Marker.ANCHOR_CENTER,
                            org.osmdroid.views.overlay.Marker.ANCHOR_BOTTOM
                        )
                        mapView.overlays.add(marker)
                    }
                    if (trees.isNotEmpty()) {
                        mapView.controller.setCenter(
                            org.osmdroid.util.GeoPoint(
                                trees.first().latitude,
                                trees.first().longitude
                            )
                        )
                    }
                    mapView.invalidate()
                },
                modifier = Modifier.fillMaxWidth().weight(1f)
            )

            // Tree list below map
            if (trees.isNotEmpty()) {
                Text(
                    "Registered Trees",
                    style = MaterialTheme.typography.titleMedium,
                    color = SandalDark,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                trees.forEach { tree ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SandalCream),
                        border = BorderStroke(1.dp, SandalLight.copy(0.3f)),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, null, tint = ForestGreen)
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    tree.treeId,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HeartwoodGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Lat: ${"%.4f".format(tree.latitude)}  Lng: ${"%.4f".format(tree.longitude)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SandalMid
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

// ── Profile ────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(nav: NavController, vm: GandhaSiriViewModel = hiltViewModel()) {
    val trees by vm.trees.collectAsState()

    Scaffold(
        containerColor = SandalCream,
        topBar = {
            TopAppBar(
                title = { Text("Profile 👨‍🌾", color = SandalCream, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SandalDark)
            )
        },
        bottomBar = { BottomNavBar(nav, Screen.Profile.route) }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Avatar
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(88.dp).clip(CircleShape).background(SandalMid),
                        contentAlignment = Alignment.Center
                    ) { Text("🌿", fontSize = 40.sp) }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        trees.firstOrNull()?.farmerName ?: "Farmer",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SandalDark,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        trees.firstOrNull()?.villageName ?: "Karnataka",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SandalMid
                    )
                }
            }

            // Stats
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(
                    "${trees.size}" to "Trees",
                    "${trees.count { it.girthCm >= 60 }}" to "Harvest Ready",
                    "${(trees.size * 100 / (trees.size + 1))}%" to "Score"
                ).forEach { (value, label) ->
                    Card(
                        Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = SandalDark)
                    ) {
                        Column(
                            Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                value,
                                style = MaterialTheme.typography.headlineMedium,
                                color = HeartwoodGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(label, style = MaterialTheme.typography.labelSmall, color = SandalLight)
                        }
                    }
                }
            }

            Text(
                "About Gandha-Siri",
                style = MaterialTheme.typography.titleMedium,
                color = SandalDark,
                fontWeight = FontWeight.Bold
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = SandalCream),
                border = BorderStroke(1.dp, SandalLight.copy(0.3f))
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "Version" to "1.0.0",
                        "Theme" to "Android + Gen-AI",
                        "Map" to "OpenStreetMap (OSM)",
                        "AI" to "Smart Farming Assistant",
                        "Domain" to "Natural Resources",
                        "State" to "Karnataka"
                    ).forEach { (k, v) ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(k, color = SandalMid, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                v, color = SandalDark, fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        if (k != "Karnataka") Divider(color = SandalLight.copy(0.3f))
                    }
                }
            }
        }
    }
}
