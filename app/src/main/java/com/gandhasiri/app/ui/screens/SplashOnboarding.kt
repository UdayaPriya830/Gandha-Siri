package com.gandhasiri.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.navigation.NavController
import com.gandhasiri.app.navigation.Screen
import com.gandhasiri.app.ui.theme.*
import kotlinx.coroutines.delay

// ── Splash ─────────────────────────────────────────────────────────────────
@Composable
fun SplashScreen(nav: NavController) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
        delay(2000)
        nav.navigate(Screen.Onboarding.route) { popUpTo(Screen.Splash.route) { inclusive = true } }
    }
    Box(
        Modifier.fillMaxSize().background(SandalDark),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(visible, enter = fadeIn() + scaleIn()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(120.dp).clip(CircleShape).background(HeartwoodGold),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🌿", fontSize = 52.sp)
                }
                Spacer(Modifier.height(24.dp))
                Text("Gandha-Siri", style = MaterialTheme.typography.displayLarge,
                    color = SandalCream, fontWeight = FontWeight.Bold)
                Text("ಗಂಧ ಸಿರಿ", style = MaterialTheme.typography.headlineMedium, color = HeartwoodGold)
                Spacer(Modifier.height(12.dp))
                Text("Protecting Karnataka's Green Gold",
                    style = MaterialTheme.typography.bodyLarge, color = SandalLight,
                    textAlign = TextAlign.Center)
            }
        }
    }
}

// ── Onboarding ─────────────────────────────────────────────────────────────
private data class OnboardPage(val emoji: String, val title: String, val subtitle: String, val bg: Color)

@Composable
fun OnboardingScreen(nav: NavController) {
    val pages = listOf(
        OnboardPage("🌳", "Register Every Tree",
            "Tag each sandalwood tree with a photo, GPS location, and girth measurement.", SandalDark),
        OnboardPage("🛡️", "Guard Against Theft",
            "Activate the Panic Button to instantly alert your neighbours about suspicious activity.", ForestGreen),
        OnboardPage("⚖️", "Harvest the Right Way",
            "Follow the step-by-step legal guide to notify the Forest Department and sell legally.", SandalMid),
    )
    var page by remember { mutableIntStateOf(0) }

    Box(Modifier.fillMaxSize().background(pages[page].bg)) {
        Column(
            Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(pages[page].emoji, fontSize = 96.sp)
            Spacer(Modifier.height(32.dp))
            Text(pages[page].title, style = MaterialTheme.typography.headlineLarge,
                color = Color.White, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            Text(pages[page].subtitle, style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(0.85f), textAlign = TextAlign.Center)
            Spacer(Modifier.height(48.dp))

            // Dot indicators
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pages.indices.forEach { i ->
                    Box(Modifier.size(if (i == page) 24.dp else 8.dp, 8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (i == page) HeartwoodGold else Color.White.copy(0.4f)))
                }
            }
            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    if (page < pages.size - 1) page++
                    else nav.navigate(Screen.Home.route) { popUpTo(Screen.Onboarding.route) { inclusive = true } }
                },
                colors = ButtonDefaults.buttonColors(containerColor = HeartwoodGold),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (page < pages.size - 1) "Next →" else "Get Started",
                    style = MaterialTheme.typography.titleMedium, color = SandalDark, fontWeight = FontWeight.Bold)
            }
        }
    }
}
