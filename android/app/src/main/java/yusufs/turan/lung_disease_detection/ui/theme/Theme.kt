package yusufs.turan.lung_disease_detection.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFB8D8D4),
    onPrimary = Color(0xFF18383B),
    primaryContainer = Color(0xFF264B50),
    onPrimaryContainer = Color(0xFFD9E9E7),
    secondary = Color(0xFFC8D8D3),
    secondaryContainer = Color(0xFF344B46),
    tertiary = Color(0xFFCCD0EA),
    background = Color(0xFF101917),
    surface = Color(0xFF17211F),
    surfaceVariant = Color(0xFF26322F),
    onBackground = Color(0xFFE7EEEA),
    onSurface = Color(0xFFE7EEEA),
    onSurfaceVariant = Color(0xFFC2CEC9),
    outline = Color(0xFF52605C),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF690005)
)

private val LightColorScheme = lightColorScheme(
    primary = MedicalPrimary,
    onPrimary = MedicalOnPrimary,
    primaryContainer = MedicalPrimaryContainer,
    onPrimaryContainer = MedicalOnPrimaryContainer,
    secondary = MedicalSecondary,
    onSecondary = MedicalOnPrimary,
    secondaryContainer = MedicalSecondaryContainer,
    tertiary = MedicalTertiary,
    tertiaryContainer = MedicalTertiaryContainer,
    background = MedicalBackground,
    surface = MedicalSurface,
    surfaceVariant = MedicalSurfaceSoft,
    onBackground = MedicalText,
    onSurface = MedicalText,
    onSurfaceVariant = MedicalTextMuted,
    outline = MedicalOutline,
    error = MedicalError,
    errorContainer = MedicalErrorContainer
)

@Composable
fun Lung_Disease_DetectionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
