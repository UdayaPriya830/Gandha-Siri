package com.gandhasiri.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.gandhasiri.app.navigation.Screen
import com.gandhasiri.app.ui.theme.*
import com.gandhasiri.app.viewmodel.GandhaSiriViewModel

// ── Security Checklist ─────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityScreen(nav: NavController) {
    val items = remember {
        mutableStateListOf(
            "Perimeter fencing installed" to false,
            "Solar lighting around trees" to false,
            "Watchman / guard assigned" to false,
            "Neighbours informed & alerted" to false,
            "Local police station notified" to false,
            "Regular night patrol scheduled" to false,
            "CCTV / camera installed" to false,
        )
    }
    val score = (items.count { it.second } * 100f / items.size).toInt()
    val scoreColor = when {
        score >= 70 -> ForestGreen
        score >= 40 -> HeartwoodGold
        else        -> Color.Red
    }

    Scaffold(
        containerColor = SandalCream,
        topBar = {
            TopAppBar(
                title = { Text("Security Checklist 🛡️", color = SandalCream, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SandalDark),
                navigationIcon = { IconButton(onClick = { nav.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, null, tint = SandalCream) }
                }
            )
        },
        bottomBar = { BottomNavBar(nav, Screen.Security.route) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {

            // Score card
            Card(colors = CardDefaults.cardColors(containerColor = SandalDark),
                shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(20.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Farm Security Score", style = MaterialTheme.typography.titleMedium, color = SandalLight)
                    Spacer(Modifier.height(8.dp))
                    Text("$score%", style = MaterialTheme.typography.displayLarge,
                        color = scoreColor, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { score / 100f },
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                        color = scoreColor, trackColor = SandalMid.copy(0.3f)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(when {
                        score >= 70 -> "✅ Your farm is well protected!"
                        score >= 40 -> "⚠️ Improve your security measures"
                        else        -> "🚨 Your farm is at risk — act now!"
                    }, style = MaterialTheme.typography.bodySmall, color = scoreColor)
                }
            }

            Text("Checklist Items", style = MaterialTheme.typography.titleMedium,
                color = SandalDark, fontWeight = FontWeight.Bold)

            items.forEachIndexed { i, (label, checked) ->
                Card(colors = CardDefaults.cardColors(
                    containerColor = if (checked) ForestGreen.copy(0.1f) else SandalCream),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (checked) ForestGreen.copy(0.4f) else SandalLight.copy(0.3f))
                ) {
                    Row(Modifier.padding(12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            null, tint = if (checked) ForestGreen else SandalLight, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium,
                            color = if (checked) ForestGreen else SandalDark)
                        Switch(checked = checked,
                            onCheckedChange = { items[i] = label to it },
                            colors = SwitchDefaults.colors(checkedThumbColor = ForestGreen,
                                checkedTrackColor = ForestGreen.copy(0.3f)))
                    }
                }
            }

            Button(
                onClick = { nav.navigate(Screen.PanicAlert.route) },
                Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Warning, null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("Panic Alert →", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ── Panic Alert ────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanicAlertScreen(nav: NavController, vm: GandhaSiriViewModel = hiltViewModel()) {
    val contacts by vm.contacts.collectAsState()
    var name     by remember { mutableStateOf("") }
    var phone    by remember { mutableStateOf("") }
    var alertSent by remember { mutableStateOf(false) }

    // Pulsing animation for panic button
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(1f, 1.12f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "scale")

    Scaffold(
        containerColor = SandalCream,
        topBar = {
            TopAppBar(
                title = { Text("Panic Alert 🚨", color = SandalCream, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Red.copy(0.85f)),
                navigationIcon = { IconButton(onClick = { nav.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, null, tint = SandalCream) }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            // Panic button
            Box(contentAlignment = Alignment.Center) {
                Box(Modifier.size(200.dp).scale(scale).clip(CircleShape).background(Color.Red.copy(0.2f)))
                Button(
                    onClick = {
                        vm.sendPanicAlert(12.9716, 77.5946)
                        alertSent = true
                    },
                    modifier = Modifier.size(160.dp).clip(CircleShape),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    shape = CircleShape
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🚨", fontSize = 36.sp)
                        Text("TAP TO\nALERT", color = Color.White,
                            fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            if (alertSent) {
                Card(colors = CardDefaults.cardColors(containerColor = ForestGreen.copy(0.15f))) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = ForestGreen)
                        Spacer(Modifier.width(8.dp))
                        Text("Alert sent to ${contacts.size} neighbour(s)!",
                            color = ForestGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Divider(color = SandalLight.copy(0.4f))

            // Add contact
            Text("Emergency Contacts", style = MaterialTheme.typography.titleMedium,
                color = SandalDark, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, Modifier.weight(1f), label = { Text("Name") })
                OutlinedTextField(phone, { phone = it }, Modifier.weight(1f), label = { Text("Phone") })
            }
            OutlinedButton(onClick = {
                if (name.isNotBlank() && phone.isNotBlank()) {
                    vm.addContact(name, phone)
                    name = ""; phone = ""
                }
            }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.PersonAdd, null, tint = SandalMid)
                Spacer(Modifier.width(4.dp))
                Text("Add Contact", color = SandalMid)
            }

            contacts.forEach { c ->
                Card(colors = CardDefaults.cardColors(containerColor = SandalCream),
                    border = BorderStroke(1.dp, SandalLight.copy(0.3f))) {
                    Row(Modifier.padding(12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, null, tint = SandalMid)
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(c.name, fontWeight = FontWeight.Bold, color = SandalDark)
                            Text(c.phone, style = MaterialTheme.typography.bodySmall, color = SandalMid)
                        }
                        IconButton(onClick = { vm.deleteContact(c) }) {
                            Icon(Icons.Default.Delete, null, tint = Color.Red.copy(0.7f))
                        }
                    }
                }
            }
        }
    }
}

// ── Legal Guide ────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalGuideScreen(nav: NavController) {
    val steps = remember {
        listOf(
            Triple("Step 1: Measure Tree Girth",
                "Ensure your sandalwood tree has a minimum girth of 60 cm at breast height (1.3 m). " +
                "Only trees meeting this threshold can be legally harvested.",
                false),
            Triple("Step 2: Submit Application",
                "Submit Form 14 to your local Forest Range Officer (FRO). Include your Tree Register " +
                "export from Gandha-Siri as supporting evidence of legal ownership.",
                false),
            Triple("Step 3: Forest Department Inspection",
                "The FRO will inspect the tree within 7–14 working days. Ensure all access roads to " +
                "your farm are clear for the inspection team.",
                false),
            Triple("Step 4: Receive Harvest Permit",
                "Upon approval, you will receive a written Harvest Permit. Keep this document safe — " +
                "it is required at every stage of transport and sale.",
                false),
            Triple("Step 5: Hire Licensed Felling Agency",
                "Only government-approved felling agencies may cut the tree. Unauthorized felling is " +
                "a criminal offense under the Karnataka Forest Act.",
                false),
            Triple("Step 6: Transport with Transit Pass",
                "All timber movement requires a Forest Department Transit Pass. The pass must " +
                "accompany the wood from farm to depot.",
                false),
            Triple("Step 7: Sell Through Authorized Depot",
                "Sell your sandalwood only at Karnataka Soaps & Detergents Limited (KSDL) or other " +
                "government-authorized purchase depots. Illegal sale is punishable by up to 7 years imprisonment.",
                false),
        )
    }
    val completedSteps = remember { mutableStateListOf(*Array(steps.size) { false }) }

    Scaffold(
        containerColor = SandalCream,
        topBar = {
            TopAppBar(
                title = { Text("Legal Harvest Guide ⚖️", color = SandalCream, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SandalDark),
                navigationIcon = { IconButton(onClick = { nav.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, null, tint = SandalCream) }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {

            Card(colors = CardDefaults.cardColors(containerColor = HeartwoodGold.copy(0.15f))) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, null, tint = HeartwoodGold)
                    Spacer(Modifier.width(8.dp))
                    Text("${completedSteps.count { it }}/${steps.size} steps completed",
                        color = HeartwoodGold, fontWeight = FontWeight.Bold)
                }
            }

            steps.forEachIndexed { i, (title, desc, _) ->
                val done = completedSteps[i]
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (done) ForestGreen.copy(0.08f) else SandalCream),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (done) ForestGreen.copy(0.4f) else SandalLight.copy(0.3f))
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(28.dp).clip(CircleShape)
                                .background(if (done) ForestGreen else SandalMid),
                                contentAlignment = Alignment.Center) {
                                Text("${i+1}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium,
                                color = if (done) ForestGreen else SandalDark, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = SandalMid)
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = done, onCheckedChange = { completedSteps[i] = it },
                                colors = CheckboxDefaults.colors(checkedColor = ForestGreen))
                            Text(if (done) "Completed ✓" else "Mark as done",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (done) ForestGreen else SandalMid)
                        }
                    }
                }
            }
        }
    }
}
