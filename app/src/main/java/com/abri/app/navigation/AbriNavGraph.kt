package com.abri.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.abri.app.ui.screens.auth.RegisterScreen
import com.abri.app.ui.screens.auth.VerifyScreen
import com.abri.app.ui.screens.contacts.ContactsScreen
import com.abri.app.ui.screens.dashboard.DashboardScreen
import com.abri.app.ui.screens.onboarding.OnboardingScreen
import com.abri.app.ui.screens.settings.SettingsScreen

sealed class AbriRoute(val path: String) {
    data object Onboarding : AbriRoute("onboarding")
    data object Register : AbriRoute("register")
    data object Verify : AbriRoute("verify/{email}") {
        fun build(email: String) = "verify/$email"
    }
    data object Dashboard : AbriRoute("dashboard")
    data object Contacts : AbriRoute("contacts")
    data object Settings : AbriRoute("settings")
}

@Composable
fun AbriNavGraph(
    navController: NavHostController = rememberNavController(),
    onRequestContactsPermission: () -> Unit = {}
) {
    // TODO : le point de départ doit vérifier le token DataStore et sauter directement
    // vers Dashboard si l'utilisateur est déjà connecté, plutôt que de toujours démarrer sur Onboarding.
    NavHost(navController = navController, startDestination = AbriRoute.Onboarding.path) {

        composable(AbriRoute.Onboarding.path) {
            OnboardingScreen(
                onStart = { navController.navigate(AbriRoute.Register.path) },
                onAlreadyHaveAccount = { navController.navigate(AbriRoute.Register.path) }
            )
        }

        composable(AbriRoute.Register.path) {
            RegisterScreen(
                onBack = { navController.popBackStack() },
                onCodeSent = { email -> navController.navigate(AbriRoute.Verify.build(email)) }
            )
        }

        composable(AbriRoute.Verify.path) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email").orEmpty()
            VerifyScreen(
                email = email,
                onBack = { navController.popBackStack() },
                onVerified = {
                    navController.navigate(AbriRoute.Dashboard.path) {
                        popUpTo(AbriRoute.Onboarding.path) { inclusive = true }
                    }
                }
            )
        }

        composable(AbriRoute.Dashboard.path) {
            DashboardScreen(
                onOpenSettings = { navController.navigateToTab(AbriRoute.Settings.path) },
                onOpenContacts = { navController.navigateToTab(AbriRoute.Contacts.path) },
                onRequestContactsPermission = onRequestContactsPermission
            )
        }

        composable(AbriRoute.Contacts.path) {
            ContactsScreen(
                onOpenHome = { navController.navigateToTab(AbriRoute.Dashboard.path) },
                onOpenSettings = { navController.navigateToTab(AbriRoute.Settings.path) },
                onRequestContactsPermission = onRequestContactsPermission
            )
        }

        composable(AbriRoute.Settings.path) {
            SettingsScreen(
                onBackToHome = { navController.navigateToTab(AbriRoute.Dashboard.path) },
                onOpenContacts = { navController.navigateToTab(AbriRoute.Contacts.path) }
            )
        }
    }
}

/**
 * Navigation entre les 3 onglets de la barre du bas : Dashboard reste toujours l'ancre
 * du back stack, pour éviter d'empiler Accueil/Contacts/Paramètres indéfiniment
 * quand on bascule plusieurs fois entre les onglets.
 */
private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(AbriRoute.Dashboard.path) { inclusive = route == AbriRoute.Dashboard.path }
        launchSingleTop = true
    }
}
