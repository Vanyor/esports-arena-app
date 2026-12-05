package com.example.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val nativeLabel: String,
) {
    ENGLISH(
        code = "en",
        displayName = "English",
        nativeLabel = "English",
    ),
    HINDI(
        code = "hi",
        displayName = "Hindi",
        nativeLabel = "हिंदी",
    ),
    ;

    val formattedLabel: String
        get() = if (displayName == nativeLabel) displayName else "$displayName / $nativeLabel"

    companion object {
        fun fromCode(code: String?): AppLanguage {
            val normalized = code?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull { it.code == normalized } ?: ENGLISH
        }
    }
}

object AppPreferences {
    private const val PREFS_NAME = "esports_arena_prefs"
    private const val KEY_APP_LANGUAGE = "app_language"

    private val _languageFlow = MutableStateFlow(AppLanguage.ENGLISH)
    val languageFlow: StateFlow<AppLanguage> = _languageFlow.asStateFlow()

    @Volatile
    private var isInitialized = false

    fun observeLanguage(context: Context): StateFlow<AppLanguage> {
        if (!isInitialized) {
            getSelectedLanguage(context)
        }
        return languageFlow
    }

    fun getSelectedLanguage(context: Context): AppLanguage {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = AppLanguage.fromCode(prefs.getString(KEY_APP_LANGUAGE, AppLanguage.ENGLISH.code))
        isInitialized = true
        if (_languageFlow.value != saved) {
            _languageFlow.value = saved
        }
        return saved
    }

    fun setSelectedLanguage(context: Context, language: AppLanguage) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit {
            putString(KEY_APP_LANGUAGE, language.code)
        }
        isInitialized = true
        _languageFlow.value = language
    }
}
