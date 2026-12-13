package com.outlandishomar.acta.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private object NoIndication : androidx.compose.foundation.IndicationNodeFactory {
    override fun create(interactionSource: androidx.compose.foundation.interaction.InteractionSource): androidx.compose.ui.node.DelegatableNode {
        return object : androidx.compose.ui.Modifier.Node() {}
    }

    override fun equals(other: Any?): Boolean = other === this
    override fun hashCode(): Int = System.identityHashCode(this)
}

@Composable
fun ActaTheme(content: @Composable () -> Unit) {
    val onAccentColor = if (Blue500.calculateLuminance() <= 0.5f) Color.White else Color(0xFF1E1E1E)
    val colorScheme = lightColorScheme(
        primary            = Blue500,
        onPrimary          = onAccentColor,
        primaryContainer   = Blue50,
        onPrimaryContainer = Blue500,
        secondary          = Blue100,
        onSecondary        = Blue500,
        background         = White,
        onBackground       = TextPrimary,
        surface            = White,
        onSurface          = TextPrimary,
        surfaceVariant     = Grey100,
        onSurfaceVariant   = TextSecondary,
        outline            = Divider,
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        content = {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.foundation.LocalIndication provides NoIndication
            ) {
                content()
            }
        }
    )
}