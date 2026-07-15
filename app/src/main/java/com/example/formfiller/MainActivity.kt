package com.example.formfiller

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.formfiller.ui.screens.profile.ProfileEditorScreen
import com.example.formfiller.ui.screens.profile.ProfileListScreen
import com.example.formfiller.ui.screens.profile.ProfileViewModel
import com.example.formfiller.ui.screens.quickfill.QuickFillScreen
import com.example.formfiller.ui.screens.settings.SettingsScreen
import com.example.formfiller.ui.screens.test.TestFormScreen
import com.example.formfiller.ui.theme.FormFillerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FormFillerTheme {
                AutoFillProAppNavigation()
            }
        }
    }
}

@Composable
fun AutoFillProAppNavigation() {
    val navController = rememberNavController()
    val viewModel: ProfileViewModel = hiltViewModel()

    NavHost(navController = navController, startDestination = "profile_list") {
        composable("profile_list") {
            ProfileListScreen(
                viewModel = viewModel,
                onEditProfile = { id ->
                    val route = if (id != null) "profile_editor?id=$id" else "profile_editor"
                    navController.navigate(route)
                },
                onQuickFillClick = { navController.navigate("quick_fill") },
                onSettingsClick = { navController.navigate("settings") },
                onTestFormClick = { navController.navigate("test_form") }
            )
        }
        composable(
            route = "profile_editor?id={id}",
            arguments = listOf(navArgument("id") { 
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")
            ProfileEditorScreen(
                viewModel = viewModel,
                profileId = id,
                onBack = { navController.popBackStack() }
            )
        }
        composable("quick_fill") {
            QuickFillScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("settings") {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
        composable("test_form") {
            TestFormScreen(onBack = { navController.popBackStack() })
        }
    }
}
