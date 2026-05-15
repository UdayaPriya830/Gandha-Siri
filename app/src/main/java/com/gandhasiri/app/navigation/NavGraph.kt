package com.gandhasiri.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.gandhasiri.app.ui.screens.*

@Composable
fun GandhaSiriNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route)        { SplashScreen(navController) }
        composable(Screen.Onboarding.route)    { OnboardingScreen(navController) }
        composable(Screen.Home.route)          { HomeScreen(navController) }
        composable(Screen.TreeList.route)      { TreeListScreen(navController) }
        composable(Screen.TreeRegister.route)  { TreeRegisterScreen(navController) }
        composable(Screen.TreeDetail.route)    { back ->
            val treeId = back.arguments?.getString("treeId") ?: return@composable
            TreeDetailScreen(navController, treeId)
        }
        composable(Screen.TreeMap.route)       { TreeMapScreen(navController) }
        composable(Screen.GrowthTracker.route) { back ->
            val treeId = back.arguments?.getString("treeId") ?: return@composable
            GrowthTrackerScreen(navController, treeId)
        }
        composable(Screen.Maturity.route)      { back ->
            val treeId = back.arguments?.getString("treeId") ?: return@composable
            MaturityScreen(navController, treeId)
        }
        composable(Screen.Security.route)      { SecurityScreen(navController) }
        composable(Screen.PanicAlert.route)    { PanicAlertScreen(navController) }
        composable(Screen.LegalGuide.route)    { LegalGuideScreen(navController) }
        composable(Screen.AiChat.route)        { AiChatScreen(navController) }
        composable(Screen.Profile.route)       { ProfileScreen(navController) }
    }
}
