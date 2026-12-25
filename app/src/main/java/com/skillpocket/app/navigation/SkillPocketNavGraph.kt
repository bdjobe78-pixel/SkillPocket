package com.skillpocket.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.skillpocket.app.ui.screens.CertificatesScreen
import com.skillpocket.app.ui.screens.CvScreen
import com.skillpocket.app.ui.screens.EducationScreen
import com.skillpocket.app.ui.screens.ExperienceScreen
import com.skillpocket.app.ui.screens.HomeScreen
import com.skillpocket.app.ui.screens.PortfolioScreen
import com.skillpocket.app.ui.screens.ProfileScreen
import com.skillpocket.app.ui.screens.ProjectsScreen
import com.skillpocket.app.ui.screens.SkillsScreen
import com.skillpocket.app.ui.viewmodel.SkillPocketViewModel

@Composable
fun SkillPocketNavGraph(
    viewModel: SkillPocketViewModel
) {
    val navController = rememberNavController()
    val back: () -> Unit = { navController.popBackStack() }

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
        composable("profile") { ProfileScreen(viewModel, back) }
        composable("skills") { SkillsScreen(viewModel, back) }
        composable("experience") { ExperienceScreen(viewModel, back) }
        composable("education") { EducationScreen(viewModel, back) }
        composable("projects") { ProjectsScreen(viewModel, back) }
        composable("certificates") { CertificatesScreen(viewModel, back) }
        composable("cv") { CvScreen(viewModel, back) }
        composable("portfolio") { PortfolioScreen(viewModel, back) }
    }
}
