package uz.tatarcha.organamiz.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Teal = Color(0xFF0B6E74)
val CorrectGreen = Color(0xFF2E7D32)
val WrongRed = Color(0xFFC62828)

private val colors = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCDEDEA),
    onPrimaryContainer = Color(0xFF00363A),
    secondary = Teal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCDEDEA),
    onSecondaryContainer = Color(0xFF00363A),
    background = Color(0xFFF4F8F8),
    surface = Color(0xFFF4F8F8),
    surfaceContainer = Color(0xFFE6F0F0),
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color.White,
)

@Composable
fun TatarchaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, content = content)
}
