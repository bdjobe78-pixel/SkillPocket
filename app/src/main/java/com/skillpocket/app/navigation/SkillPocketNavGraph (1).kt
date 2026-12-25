package com.skillpocket.app.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.skillpocket.app.ui.screens.HomeScreen
import com.skillpocket.app.ui.screens.ProfileScreen
import com.skillpocket.app.ui.screens.SkillsScreen
import com.skillpocket.app.ui.viewmodel.SkillPocketViewModel

@Composable
fun SkillPocketNavGraph(
    viewModel: SkillPocketViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                onNavigate = { destination ->
                    navController.navigate(destination)
                }
            )
        }

        composable("profile") {
            ProfileScreen(viewModel) {
                navController.popBackStack()
            }
        }

        composable("skills") {
            SkillsScreen(viewModel) {
                navController.popBackStack()
            }
        }

        composable("experience") {
            PlaceholderScreen("Experience") {
                navController.popBackStack()
            }
        }

        composable("education") {
            PlaceholderScreen("Education") {
                navController.popBackStack()
            }
        }

        composable("projects") {
            PlaceholderScreen("Projects") {
                navController.popBackStack()
            }
        }

        composable("certificates") {
            PlaceholderScreen("Certificates") {
                navController.popBackStack()
            }
        }

        composable("cv") {
            PlaceholderScreen("Build CV") {
                navController.popBackStack()
            }
        }

        composable("portfolio") {
            PlaceholderScreen("Portfolio") {
                navController.popBackStack()
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = onBack) {
            Text("Back to Dashboard")
        }
    }
}
