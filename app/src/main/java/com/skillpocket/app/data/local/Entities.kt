package com.skillpocket.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.skillpocket.app.core.model.AppLanguage
import com.skillpocket.app.core.model.AppThemeMode
import com.skillpocket.app.core.model.CvTemplate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "skillpocket_prefs"
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val CV_TEMPLATE = stringPreferencesKey("cv_template")
        val PORTFOLIO_HEADLINE = stringPreferencesKey("portfolio_headline")
    }

    val themeMode: Flow<AppThemeMode> = context.dataStore.data.map { prefs ->
        AppThemeMode.from(prefs[Keys.THEME_MODE])
    }

    val language: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        AppLanguage.from(prefs[Keys.LANGUAGE])
    }

    val cvTemplate: Flow<CvTemplate> = context.dataStore.data.map { prefs ->
        CvTemplate.from(prefs[Keys.CV_TEMPLATE])
    }

    val portfolioHeadline: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.PORTFOLIO_HEADLINE] ?: ""
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.storageValue }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.tag }
    }

    suspend fun setCvTemplate(template: CvTemplate) {
        context.dataStore.edit { it[Keys.CV_TEMPLATE] = template.key }
    }

    suspend fun setPortfolioHeadline(headline: String) {
        context.dataStore.edit { it[Keys.PORTFOLIO_HEADLINE] = headline }
    }
}
