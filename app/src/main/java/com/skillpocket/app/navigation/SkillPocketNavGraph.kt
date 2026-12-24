package com.skillpocket.app.navigation

import androidx.compose.runtime.Composable
import com.skillpocket.app.ui.screens.HomeScreen
import com.skillpocket.app.ui.viewmodel.SkillPocketViewModel

@Composable
fun SkillPocketNavGraph(
    viewModel: SkillPocketViewModel
) {
    HomeScreen(
        onNavigate = { destination ->
            // Other screens will be connected here.
        }
    )
}
