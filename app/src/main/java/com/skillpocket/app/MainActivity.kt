package com.skillpocket.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.skillpocket.app.core.datastore.PreferencesManager
import com.skillpocket.app.core.model.AppLanguage
import com.skillpocket.app.navigation.SkillPocketNavGraph
import com.skillpocket.app.ui.theme.SkillPocketTheme
import com.skillpocket.app.ui.viewmodel.SkillPocketViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Locale

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        val appContext = newBase.applicationContext as? SkillPocketApplication
        val prefs = appContext?.preferencesManager ?: PreferencesManager(newBase)
        val lang = runBlocking { prefs.language.first() }
        val locale = Locale.forLanguageTag(lang.tag)
        Locale.setDefault(locale)

        val config = newBase.resources.configuration
        config.setLocale(locale)
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val pocketApp = application as SkillPocketApplication

        setContent {
            val viewModel: SkillPocketViewModel = viewModel(
                factory = SkillPocketViewModel.factory(pocketApp)
            )
            val uiState by viewModel.uiState.collectAsState()

            LaunchedEffect(uiState.language) {
                val targetTag = when (uiState.language) {
                    AppLanguage.ENGLISH -> "en"
                    AppLanguage.BENGALI -> "bn"
                }
                val currentTags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
                if (currentTags != targetTag) {
                    AppCompatDelegate.setApplicationLocales(
                        LocaleListCompat.forLanguageTags(targetTag)
                    )
                }
            }

            SkillPocketTheme(themeMode = uiState.themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SkillPocketNavGraph(viewModel = viewModel)
                }
            }
        }
    }
}
