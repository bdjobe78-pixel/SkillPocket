import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.dpdpdppackage com.skillpocket.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.skillpocket.app.ui.screens.HomeScreen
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
            PlaceholderScreen(
                title = "My Profile",
                onBack = { navController.popBackStack() }
            )
        }

        composable("skills") {
            PlaceholderScreen(
                title = "My Skills",
                onBack = { navController.popBackStack() }
            )
        }

        composable("experience") {
            PlaceholderScreen(
                title = "Experience",
                onBack = { navController.popBackStack() }
            )
        }

        composable("education") {
            PlaceholderScreen(
                title = "Education",
                onBack = { navController.popBackStack() }
            )
        }

        composable("projects") {
            PlaceholderScreen(
                title = "Projects",
                onBack = { navController.popBackStack() }
            )
        }

        composable("certificates") {
            PlaceholderScreen(
                title = "Certificates",
                onBack = { navController.popBackStack() }
            )
        }

        composable("cv") {
            PlaceholderScreen(
                title = "Build CV",
                onBack = { navController.popBackStack() }
            )
        }

        composable("portfolio") {
            PlaceholderScreen(
                title = "Portfolio",
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    onBack: () -> Unit
) {
    androidx.compose.foundation.layout.Column(
        modifier = androidx.compose.ui.Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
    ) {
        androidx.compose.material3.Text(
            text = title,
            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
        )

        androidx.compose.foundation.layout.Spacer(
            modifier = androidx.compose.ui.Modifier.height(20.dp)
        )

        androidx.compose.material3.Button(
            onClick = onBack
        ) {
            androidx.compose.material3.Text("Back to Dashboard")
        }
    }
}
