package com.mentallyprepare.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CosmicColorScheme = darkColorScheme(
    primary = RoseDeep,          
    secondary = PurpleDeep,      
    tertiary = GoldLight,        
    background = BgInk,          
    surface = SurfaceCard,       
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = BgInk,
    onBackground = TextStarlight, 
    onSurface = TextStarlight,
    surfaceVariant = LineHairline
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CosmicColorScheme,
        typography = Typography,
        content = content
    )
}
