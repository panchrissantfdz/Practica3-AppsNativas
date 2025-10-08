package com.ssandro.exploradorarchivos

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * Actividad base que todas las actividades de la app deben extender
 * para mantener la consistencia del tema
 */
abstract class BaseActivity : AppCompatActivity() {

    private lateinit var themeManager: ThemeManager
    private var currentTheme: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        // Inicializar ThemeManager y aplicar el tema antes de llamar a onCreate
        themeManager = ThemeManager.getInstance(this)
        currentTheme = themeManager.getCurrentTheme()
        setTheme(themeManager.getThemeResourceId())

        super.onCreate(savedInstanceState)
    }

    override fun onResume() {
        super.onResume()
        // Verificar si el tema ha cambiado y recrear la actividad si es necesario
        if (currentTheme != themeManager.getCurrentTheme()) {
            recreate()
        }
    }

    /**
     * Cambia el tema de la aplicación
     */
    protected fun changeTheme(themeId: Int) {
        if (themeManager.getCurrentTheme() != themeId) {
            themeManager.setTheme(themeId)
            recreate()
        }
    }
}