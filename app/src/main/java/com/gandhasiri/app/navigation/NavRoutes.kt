package com.gandhasiri.app.navigation

sealed class Screen(val route: String) {
    object Splash       : Screen("splash")
    object Onboarding   : Screen("onboarding")
    object Home         : Screen("home")
    object TreeList     : Screen("tree_list")
    object TreeRegister : Screen("tree_register")
    object TreeDetail   : Screen("tree_detail/{treeId}") {
        fun createRoute(treeId: String) = "tree_detail/$treeId"
    }
    object TreeMap      : Screen("tree_map")
    object GrowthTracker: Screen("growth_tracker/{treeId}") {
        fun createRoute(treeId: String) = "growth_tracker/$treeId"
    }
    object Maturity     : Screen("maturity/{treeId}") {
        fun createRoute(treeId: String) = "maturity/$treeId"
    }
    object Security     : Screen("security")
    object PanicAlert   : Screen("panic_alert")
    object LegalGuide   : Screen("legal_guide")
    object AiChat       : Screen("ai_chat")
    object Profile      : Screen("profile")
}
