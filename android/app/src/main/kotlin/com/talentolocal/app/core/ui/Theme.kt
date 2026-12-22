package com.talentolocal.app.core.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val VerdeTalento = Color(0xFF0F766E)
val VerdeProfundo = Color(0xFF064E3B)
val VerdeClaro = Color(0xFFCCFBF1)
val AmbarTalento = Color(0xFFF59E0B)
val FondoTalento = Color(0xFFF6F8F7)
val TextoPrincipal = Color(0xFF17211E)
val TextoSecundario = Color(0xFF5F6F69)
val BordeSuave = Color(0xFFE1E8E5)

private val ColoresClaros = lightColorScheme(
    primary = VerdeTalento,
    onPrimary = Color.White,
    primaryContainer = VerdeClaro,
    onPrimaryContainer = VerdeProfundo,
    secondary = AmbarTalento,
    onSecondary = Color(0xFF3B2600),
    secondaryContainer = Color(0xFFFFE7B3),
    onSecondaryContainer = Color(0xFF3B2600),
    tertiary = Color(0xFF2563EB),
    background = FondoTalento,
    onBackground = TextoPrincipal,
    surface = Color.White,
    onSurface = TextoPrincipal,
    surfaceVariant = Color(0xFFEDF2F0),
    onSurfaceVariant = TextoSecundario,
    outline = Color(0xFF9AA8A3),
    outlineVariant = BordeSuave,
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B)
)

private val ColoresOscuros = darkColorScheme(
    primary = Color(0xFF5EEAD4),
    onPrimary = Color(0xFF003731),
    primaryContainer = Color(0xFF115E59),
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF3B2600),
    background = Color(0xFF0E1513),
    onBackground = Color(0xFFE4EBE8),
    surface = Color(0xFF151E1B),
    onSurface = Color(0xFFE4EBE8),
    surfaceVariant = Color(0xFF26332F),
    onSurfaceVariant = Color(0xFFB8C7C2),
    outline = Color(0xFF84938E),
    outlineVariant = Color(0xFF3A4944),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC)
)

private val Tipografia = Typography(
    headlineLarge = Typography().headlineLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = Typography().headlineMedium.copy(fontWeight = FontWeight.Bold),
    titleLarge = Typography().titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = Typography().titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = Typography().labelLarge.copy(fontWeight = FontWeight.SemiBold)
)

private val Formas = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TalentoLocalTheme(
    oscuro: Boolean = isSystemInDarkTheme(),
    contenido: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (oscuro) ColoresOscuros else ColoresClaros,
        typography = Tipografia,
        shapes = Formas,
        content = contenido
    )
}
