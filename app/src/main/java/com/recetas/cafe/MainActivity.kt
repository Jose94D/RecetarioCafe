/*
 * Punto de entrada de la app.
 */
package com.recetas.cafe

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat

/** Única actividad de la app. Abre [App], en la pantalla del atajo si se entró por uno. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // La franja superior siempre es café oscuro, así que los íconos de la barra de estado van claros.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        // Estas acciones vienen de los atajos del ícono, en res/xml/shortcuts.xml.
        val start = when (intent.action) {
            "com.recetas.cafe.CRONOMETRO" -> "tec-extraer"
            "com.recetas.cafe.TECNICAS" -> TECHNIQUES_LIST
            else -> null
        }
        setContent { CafeTheme { App(start) } }
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false
    }
}
