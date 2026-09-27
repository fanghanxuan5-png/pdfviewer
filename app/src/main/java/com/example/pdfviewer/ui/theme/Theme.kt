package com.example.pdfviewer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PrimaryAccent,
    secondary = SecondaryAccent,
    background = PaperBackground,
    surface = PaperSurface,
    onPrimary = PaperSurface,
    onSecondary = PaperSurface,
    onBackground = ReaderTextPrimary,
    onSurface = ReaderTextPrimary,
    outline = BorderDivider
)

@Composable
fun PdfViewerTheme(
    content: @Composable () -> Unit
) {
    // Only light theme is enabled for this MVP
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
