package br.com.receitanamedida.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.receitanamedida.R

private object RawReceitaColor {
    val Terracotta = Color(0xFFD9542B)
    val TerracottaSoft = Color(0xFFF0764B)
    val TerracottaDeep = Color(0xFFB8421E)
    val Blob = Color(0xFFE8633A)
    val LBackground = Color(0xFFFFFAF4)
    val LSurface = Color(0xFFFFFFFF)
    val LVariant = Color(0xFFF4EEE9)
    val LSunken = Color(0xFFFAF5F1)
    val LOutline = Color(0xFFEFE7E1)
    val LInk = Color(0xFF181310)
    val LInkStrong = Color(0xFF3B322C)
    val LInkVariant = Color(0xFF6A5B52)
    val LInkMuted = Color(0xFF9A8A80)
    val LTint = Color(0xFFFCE7DD)
    val LTintInk = Color(0xFF8F3316)
    val LTile = Color(0xFFFBD9C8)

    val DBackground = Color(0xFF16120F)
    val DSurface = Color(0xFF211B17)
    val DVariant = Color(0xFF2B2420)
    val DSunken = Color(0xFF241E1A)
    val DOutline = Color(0xFF372E29)
    val DInk = Color(0xFFF6F1ED)
    val DInkStrong = Color(0xFFE5DCD5)
    val DInkVariant = Color(0xFFBCAFA7)
    val DInkMuted = Color(0xFF8F8078)
    val DTint = Color(0xFF3B211A)
    val DTintInk = Color(0xFFF0A183)
    val DTile = Color(0xFF4A2A1E)

    val LWarnSurface = Color(0xFFFDF3E6)
    val LWarnBorder = Color(0xFFF0DCC0)
    val LWarnInk = Color(0xFF8A5A18)
    val DWarnSurface = Color(0xFF33260F)
    val DWarnBorder = Color(0xFF4B3A1B)
    val DWarnInk = Color(0xFFEDC27E)

    val LOkTint = Color(0xFFE3F1E7)
    val LOkInk = Color(0xFF2F7D4F)
    val DOkTint = Color(0xFF17301F)
    val DOkInk = Color(0xFF6CC48C)
}

@Immutable
data class ReceitaColors(
    val accent: Color,
    val accentSoft: Color,
    val accentDeep: Color,
    val accentTint: Color,
    val accentInk: Color,
    val onAccent: Color,
    val tile: Color,
    val blob: Color,
    val surfaceSunken: Color,
    val onSurfaceStrong: Color,
    val onSurfaceMuted: Color,
    val warningSurface: Color,
    val warningBorder: Color,
    val warningInk: Color,
    val successTint: Color,
    val successInk: Color,
)

private val LightReceitaColors = ReceitaColors(
    accent = RawReceitaColor.Terracotta,
    accentSoft = RawReceitaColor.TerracottaSoft,
    accentDeep = RawReceitaColor.TerracottaDeep,
    accentTint = RawReceitaColor.LTint,
    accentInk = RawReceitaColor.LTintInk,
    onAccent = Color.White,
    tile = RawReceitaColor.LTile,
    blob = RawReceitaColor.Blob,
    surfaceSunken = RawReceitaColor.LSunken,
    onSurfaceStrong = RawReceitaColor.LInkStrong,
    onSurfaceMuted = RawReceitaColor.LInkMuted,
    warningSurface = RawReceitaColor.LWarnSurface,
    warningBorder = RawReceitaColor.LWarnBorder,
    warningInk = RawReceitaColor.LWarnInk,
    successTint = RawReceitaColor.LOkTint,
    successInk = RawReceitaColor.LOkInk,
)

private val DarkReceitaColors = ReceitaColors(
    accent = RawReceitaColor.Terracotta,
    accentSoft = RawReceitaColor.TerracottaSoft,
    accentDeep = RawReceitaColor.TerracottaDeep,
    accentTint = RawReceitaColor.DTint,
    accentInk = RawReceitaColor.DTintInk,
    onAccent = Color.White,
    tile = RawReceitaColor.DTile,
    blob = RawReceitaColor.Blob,
    surfaceSunken = RawReceitaColor.DSunken,
    onSurfaceStrong = RawReceitaColor.DInkStrong,
    onSurfaceMuted = RawReceitaColor.DInkMuted,
    warningSurface = RawReceitaColor.DWarnSurface,
    warningBorder = RawReceitaColor.DWarnBorder,
    warningInk = RawReceitaColor.DWarnInk,
    successTint = RawReceitaColor.DOkTint,
    successInk = RawReceitaColor.DOkInk,
)

private val LightScheme = lightColorScheme(
    primary = RawReceitaColor.Terracotta,
    onPrimary = Color.White,
    primaryContainer = RawReceitaColor.LTint,
    onPrimaryContainer = RawReceitaColor.LTintInk,
    background = RawReceitaColor.LBackground,
    onBackground = RawReceitaColor.LInk,
    surface = RawReceitaColor.LSurface,
    onSurface = RawReceitaColor.LInk,
    surfaceVariant = RawReceitaColor.LVariant,
    onSurfaceVariant = RawReceitaColor.LInkVariant,
    outline = RawReceitaColor.LOutline,
    outlineVariant = RawReceitaColor.LOutline,
    error = RawReceitaColor.Terracotta,
    onError = Color.White,
)

private val DarkScheme = darkColorScheme(
    primary = RawReceitaColor.Terracotta,
    onPrimary = Color.White,
    primaryContainer = RawReceitaColor.DTint,
    onPrimaryContainer = RawReceitaColor.DTintInk,
    background = RawReceitaColor.DBackground,
    onBackground = RawReceitaColor.DInk,
    surface = RawReceitaColor.DSurface,
    onSurface = RawReceitaColor.DInk,
    surfaceVariant = RawReceitaColor.DVariant,
    onSurfaceVariant = RawReceitaColor.DInkVariant,
    outline = RawReceitaColor.DOutline,
    outlineVariant = RawReceitaColor.DOutline,
    error = RawReceitaColor.Terracotta,
    onError = Color.White,
)

private val LocalReceitaColors = staticCompositionLocalOf { LightReceitaColors }

object ReceitaTheme {
    val colors: ReceitaColors
        @Composable
        get() = LocalReceitaColors.current
}

object ReceitaDimen {
    val screenPadding = 24.dp
    val cardRadius = 22.dp
    val actionCardRadius = 24.dp
    val controlRadius = 18.dp
    val actionTileSize = 70.dp
    val actionIconSize = 54.dp
    val actionChevronSize = 34.dp
    val actionCardPadding = 16.dp
    val brandMarkSize = 30.dp
    val brandMarkIconSize = 18.dp
    val headerActionSize = 48.dp
    val homeTopInset = 32.dp
    val homeTitleTopPadding = 22.dp
    val homeListTopPadding = 22.dp
    val homeListBottomPadding = 24.dp
    val homeListItemGap = 12.dp
    val homeSectionTopPadding = 12.dp
    val settingsListHorizontalPadding = 16.dp
    val settingsItemVerticalPadding = 14.dp
    val settingsIconContainerSize = 40.dp
    val settingsRasterIconSize = 32.dp
    val settingsIconSize = 17.dp
    val settingsChevronSize = 17.dp
    val dialogHorizontalPadding = 22.dp
    val dialogPadding = 22.dp
    val buttonVerticalPadding = 15.dp
    val radioSize = 24.dp
    val radioDotSize = 11.dp
    val radioBorderWidth = 2.4.dp
    val topIdentityCircle = 143.dp
    val topIdentityCircleOffsetX = 78.dp
    val topIdentityCircleOffsetY = (-80).dp
    val onboardingIllustrationHeight = 300.dp
    val onboardingTitleHeight = 72.dp
    val onboardingDescriptionHeight = 84.dp
    val onboardingDescriptionToDots = 40.dp
    val onboardingCtaTopGap = 16.dp
}

object ReceitaSpacing {
    val xxs = 4.dp
    val sm = 8.dp
    val md = 9.dp
    val lg = 12.dp
    val xl = 14.dp
    val x3 = 18.dp
}

object ReceitaRadius {
    val brandMark = RoundedCornerShape(10.dp)
    val actionTile = RoundedCornerShape(22.dp)
    val settingsList = RoundedCornerShape(20.dp)
    val settingsIcon = RoundedCornerShape(14.dp)
    val control = RoundedCornerShape(18.dp)
    val dialog = RoundedCornerShape(28.dp)
    val pill = RoundedCornerShape(percent = 50)
}

object ReceitaElevation {
    val none = 0.dp
    val card = 8.dp
    val dialog = 24.dp
}

@Composable
fun receitaFontFamily(): FontFamily = FontFamily(
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
    Font(R.font.poppins_extrabold, FontWeight.ExtraBold),
)

@Composable
fun ReceitaNaMedidaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkReceitaColors else LightReceitaColors
    val scheme = if (darkTheme) DarkScheme else LightScheme
    val family = receitaFontFamily()
    val lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None,
    )

    CompositionLocalProvider(LocalReceitaColors provides colors) {
        MaterialTheme(
            colorScheme = scheme,
            typography = MaterialTheme.typography.copy(
                headlineSmall = TextStyle(
                    fontFamily = family,
                    fontSize = 30.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeightStyle = lineHeightStyle,
                ),
                titleMedium = TextStyle(
                    fontFamily = family,
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeightStyle = lineHeightStyle,
                ),
                titleSmall = TextStyle(
                    fontFamily = family,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeightStyle = lineHeightStyle,
                ),
                bodyMedium = TextStyle(
                    fontFamily = family,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeightStyle = lineHeightStyle,
                ),
                bodySmall = TextStyle(
                    fontFamily = family,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeightStyle = lineHeightStyle,
                ),
                labelLarge = TextStyle(
                    fontFamily = family,
                    fontSize = 15.5.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeightStyle = lineHeightStyle,
                ),
                labelMedium = TextStyle(
                    fontFamily = family,
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeightStyle = lineHeightStyle,
                ),
                labelSmall = TextStyle(
                    fontFamily = family,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeightStyle = lineHeightStyle,
                ),
            ),
            content = content,
        )
    }
}
