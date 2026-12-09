package com.example.tasky.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Paleta accesible de Tasky.
 *
 * Todos los pares de color usados para texto cumplen al menos 4.5:1 (WCAG 2.2 AA)
 * sobre blanco o sobre el fondo [Background]; los elementos gráficos cumplen 3:1
 * (WCAG 2.2 AA, criterio 1.4.11). Los ratios indicados se calcularon con la
 * fórmula de luminancia relativa de WCAG 2.2.
 */
object TaskyColors {
    /** Lila de marca: 5.87:1 sobre blanco y blanco 5.87:1 sobre él. */
    val Brand = Color(0xFF4F5FAE)

    /** Variante más oscura para estados presionados o textos sobre fondos claros: 6.87:1. */
    val BrandDark = Color(0xFF3F51B5)

    val OnBrand = Color(0xFFFFFFFF)

    /** Fondo general de las tarjetas de contenido. */
    val Background = Color(0xFFF5F5F5)

    val Surface = Color(0xFFFFFFFF)

    /** Texto principal: 16.6:1 sobre blanco. */
    val TextPrimary = Color(0xFF1D1B20)

    /** Texto secundario: 6.05:1 sobre blanco y 5.55:1 sobre #F5F5F5. */
    val TextSecondary = Color(0xFF5F6368)

    /** Bordes de controles interactivos: 5.1:1 sobre blanco (mínimo 3:1). */
    val Border = Color(0xFF6F6F6F)

    /** Errores: 5.16:1 sobre #F5F5F5 y 5.7:1 sobre blanco. */
    val Error = Color(0xFFC62828)

    /** Confirmaciones y pagos: 5.13:1 sobre blanco. */
    val Success = Color(0xFF2E7D32)

    /** Indicadores de calificación y advertencias: 5.93:1 sobre blanco. */
    val Warning = Color(0xFF8A5A00)

    /** Información: 5.75:1 sobre blanco. */
    val Info = Color(0xFF1565C0)

    /** Fondo de error suave, con texto [Error] encima. */
    val ErrorContainer = Color(0xFFFFEBEE)

    /** Fondo de éxito suave, con texto [Success] encima. */
    val SuccessContainer = Color(0xFFE8F5E9)

    /** Fondo informativo suave, con texto [Info] encima. */
    val InfoContainer = Color(0xFFE3F2FD)

    /** Fondo de advertencia suave, con texto [Warning] encima. */
    val WarningContainer = Color(0xFFFFF3E0)

    /** Fondo de superficie variante (lila claro): 4.5:1 sobre texto oscuro. */
    val SurfaceVariant = Color(0xFFE8EAF6)
}
