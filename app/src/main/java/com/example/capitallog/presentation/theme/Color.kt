package com.example.capitallog.presentation.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Тёмная палитра с мягкими пастельными акцентами.
val DarkBackground = Color(0xFF141414)
val DarkSurface = Color(0xFF1C1C1C)
val DarkSurfaceHigh = Color(0xFF262626)
val DarkOnSurface = Color(0xFFF2F2F2)
val DarkOnSurfaceVariant = Color(0xFFA6A6A6)
val DarkOutline = Color(0xFF3B3B3B)

val AccentLime = Color(0xFFE4E8A4)
val AccentLimeOn = Color(0xFF1D2008)
val AccentLavender = Color(0xFFCBC8F2)
val AccentMint = Color(0xFFC9DECB)
val AccentPink = Color(0xFFEBC8DF)
val AccentYellow = Color(0xFFE6E3A1)
val AccentWhite = Color(0xFFEDEDED)

val ExpenseRed = Color(0xFFFF9E96)
val ExpenseRedOn = Color(0xFF3A0B08)
val ExpenseRedContainer = Color(0xFF4A2522)

// Светлая палитра: тёплый светлый фон, белые карточки, тёмно-оливковый акцент.
val LightBackground = Color(0xFFF3F4EC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceHigh = Color(0xFFE9EBDF)
val LightOnSurface = Color(0xFF1A1C16)
val LightOnSurfaceVariant = Color(0xFF5F6358)
val LightOutline = Color(0xFFD3D6C8)
val LightPrimary = Color(0xFF45521B)
val LightError = Color(0xFFB3261E)
val LightErrorContainer = Color(0xFFF9DEDC)

// Текст на светлом градиенте.
val GradientInk = Color(0xFF1A1A1A)

// Фирменный градиент: шапка главного экрана и карточка результата.
val HeaderGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFB8C6B6), Color(0xFFE0E4A6), Color(0xFFC9C6F0)),
)

// Цвета столбцов в отчёте по категориям (по порядку убывания).
val ReportColors = listOf(AccentPink, AccentMint, AccentYellow, AccentLavender, AccentWhite)
