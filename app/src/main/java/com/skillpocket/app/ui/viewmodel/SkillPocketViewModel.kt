package com.skillpocket.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.skillpocket.app.SkillPocketApplication
import com.skillpocket.app.core.model.AppLanguage
import com.skillpocket.app.core.model.AppThemeMode
import com.skillpocket.app.core.model.CvTemplate
import com.skillpocket.app.data.repository.SkillPocketRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SkillPocketUiState(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val cvTemplate: CvTemplate = CvTemplate.MODERN,
    val portfolioHeadline: String = ""
)

class SkillPocketViewModel(
    private val preferencesManager:
        com.skillpocket.app.core.datastore.PreferencesManager,
    val repository: SkillPocketRepository
) : ViewModel() {

    val uiState: StateFlow<SkillPocketUiState> =
        combine(
            preferencesManager.themeMode,
            preferencesManager.language,
            preferencesManager.cvTemplate,
            preferencesManager.portfolioHeadline
        ) { theme, language, template, headline ->

            SkillPocketUiState(
                themeMode = theme,
                language = language,
                cvTemplate = template,
                portfolioHeadline = headline
            )

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SkillPocketUiState()
        )

    // Database data streams

    val profile = repository.observeProfile()
    val skills = repository.observeSkills()
    val experiences = repository.observeExperiences()
    val education = repository.observeEducation()
    val projects = repository.observeProjects()
    val certificates = repository.observeCertificates()
    val languages = repository.observeLanguages()
    val achievements = repository.observeAchievements()

    // Theme settings

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            preferencesManager.setThemeMode(mode)
        }
    }

    // Language settings

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesManager.setLanguage(language)
        }
    }

    // CV template settings

    fun setCvTemplate(template: CvTemplate) {
        viewModelScope.launch {
            preferencesManager.setCvTemplate(template)
        }
    }

    // Portfolio headline settings

    fun setPortfolioHeadline(headline: String) {
        viewModelScope.launch {
            preferencesManager.setPortfolioHeadline(headline)
        }
    }

    companion object {

        fun factory(
            application: SkillPocketApplication
        ): ViewModelProvider.Factory {

            return object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {

                    if (modelClass.isAssignableFrom(
                            SkillPocketViewModel::class.java
                        )
                    ) {
                        return SkillPocketViewModel(
                            preferencesManager =
                                application.preferencesManager,
                            repository = application.repository
                        ) as T
                    }

                    throw IllegalArgumentException(
                        "Unknown ViewModel class: ${modelClass.name}"
                    )
                }
            }
        }
    }
}
