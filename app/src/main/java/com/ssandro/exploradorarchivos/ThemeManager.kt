package com.ssandro.exploradorarchivos

import android.content.Context
import android.content.SharedPreferences

/**
 * Gestor de temas que maneja la configuración y cambio de temas en la aplicación
 */
class ThemeManager(context: Context) {

    companion object {
        private const val PREF_NAME = "theme_preferences"
        private const val KEY_THEME = "current_theme"

        const val THEME_DEFAULT = 0
        const val THEME_GUINDA = 1
        const val THEME_AZUL = 2

        // Singleton instance
        @Volatile private var INSTANCE: ThemeManager? = null

        fun getInstance(context: Context): ThemeManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ThemeManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    /**
     * Obtiene el ID del tema actualmente seleccionado
     */
    fun getCurrentTheme(): Int {
        return prefs.getInt(KEY_THEME, THEME_DEFAULT)
    }

    /**
     * Guarda la selección de tema
     */
    fun setTheme(themeId: Int) {
        prefs.edit().putInt(KEY_THEME, themeId).apply()
    }

    /**
     * Devuelve el recurso de estilo correspondiente al tema actual
     */
    fun getThemeResourceId(): Int {
        return when (getCurrentTheme()) {
            THEME_GUINDA -> R.style.Theme_FileExplorer_Guinda
            THEME_AZUL -> R.style.Theme_FileExplorer_Azul
            else -> R.style.Theme_ExploradorArchivos
        }
    }

    /**
     * Devuelve el nombre del tema actual
     */
    fun getThemeName(): String {
        return when (getCurrentTheme()) {
            THEME_GUINDA -> "Guinda"
            THEME_AZUL -> "Azul"
            else -> "Predeterminado"
        }
    }
}