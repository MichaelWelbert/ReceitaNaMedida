package br.com.receitanamedida.presentation.ui.theme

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

private object RawRecipeColor {
    val Terracotta = Color(0xFFD9542B)
    val TerracottaSoft = Color(0xFFF0764B)
    val TerracottaDeep = Color(0xFFB8421E)
    val Blob = Terracotta

    // Neutros e estados seguem a mesma hierarquia do VaiVolta. O terracota
    // ocupa somente o papel de accent da identidade Receita na Medida.
    val LBackground = Color(0xFFFCFCFC)
    val LSurface = Color(0xFFFFFFFF)
    val LVariant = Color(0xFFF1F1F4)
    val LSunken = Color(0xFFF7F7F9)
    val LOutline = Color(0xFFEEEEF0)
    val LInk = Color(0xFF101014)
    val LInkStrong = Color(0xFF3A3A3E)
    val LInkVariant = Color(0xFF5B5B60)
    val LInkMuted = Color(0xFF8E8E93)
    val LInkDisabled = Color(0xFFB4B4B9)
    val LTint = Color(0xFFFCE5DE)
    val LTintInk = Color(0xFFA33E22)
    val LTile = Color(0xFFFAD8CC)

    val DBackground = Color(0xFF15161B)
    val DSurface = Color(0xFF1E2027)
    val DVariant = Color(0xFF272A33)
    val DSunken = Color(0xFF23252C)
    val DOutline = Color(0xFF2F323C)
    val DInk = Color(0xFFF3F3F6)
    val DInkStrong = Color(0xFFE3E4E9)
    val DInkVariant = Color(0xFFB9BBC3)
    val DInkMuted = Color(0xFF8B8E98)
    val DInkDisabled = Color(0xFF6C6F79)
    val DTint = Color(0xFF3A211D)
    val DTintInk = Color(0xFFF2A287)
    val DTile = Color(0xFF4B2925)

    val Danger = Color(0xFFEF4444)
    val LDangerTint = Color(0xFFFBDDDD)
    val DDangerTint = Color(0xFF3A1F21)
    val LDangerInk = Color(0xFFC93A42)
    val DDangerInk = Color(0xFFFF9094)
    val LInfoTint = Color(0xFFE7F2FD)
    val DInfoTint = Color(0xFF17293F)
    val LInfoInk = Color(0xFF1D5FBF)
    val DInfoInk = Color(0xFF8FBDF5)
    val LSuccessTint = Color(0xFFD6F5E3)
    val DSuccessTint = Color(0xFF12301F)
    val LSuccessInk = Color(0xFF12855A)
    val DSuccessInk = Color(0xFF5FD39B)

    val LWarnSurface = Color(0xFFFFF8E7)
    val DWarnSurface = Color(0xFF332912)
    val LWarnBorder = Color(0xFFF3DFAB)
    val DWarnBorder = Color(0xFF4A3A17)
    val LWarnTitle = Color(0xFF3A2A02)
    val DWarnTitle = Color(0xFFFBE9C4)
    val LWarnText = Color(0xFF7A6532)
    val DWarnText = Color(0xFFC9B686)
    val LWarnIcon = Color(0xFFC58A0B)
    val DWarnIcon = Color(0xFFF0BA55)
}

@Immutable
data class RecipeColors(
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
    val onSurfaceDisabled: Color,
    val danger: Color,
    val dangerTint: Color,
    val dangerInk: Color,
    val infoTint: Color,
    val infoInk: Color,
    val warningSurface: Color,
    val warningBorder: Color,
    val warningTitle: Color,
    val warningText: Color,
    val warningIcon: Color,
    val successTint: Color,
    val successInk: Color,
)

private val LightRecipeColors = RecipeColors(
    accent = RawRecipeColor.Terracotta,
    accentSoft = RawRecipeColor.TerracottaSoft,
    accentDeep = RawRecipeColor.TerracottaDeep,
    accentTint = RawRecipeColor.LTint,
    accentInk = RawRecipeColor.LTintInk,
    onAccent = Color.White,
    tile = RawRecipeColor.LTile,
    blob = RawRecipeColor.Blob,
    surfaceSunken = RawRecipeColor.LSunken,
    onSurfaceStrong = RawRecipeColor.LInkStrong,
    onSurfaceMuted = RawRecipeColor.LInkMuted,
    onSurfaceDisabled = RawRecipeColor.LInkDisabled,
    danger = RawRecipeColor.Danger,
    dangerTint = RawRecipeColor.LDangerTint,
    dangerInk = RawRecipeColor.LDangerInk,
    infoTint = RawRecipeColor.LInfoTint,
    infoInk = RawRecipeColor.LInfoInk,
    warningSurface = RawRecipeColor.LWarnSurface,
    warningBorder = RawRecipeColor.LWarnBorder,
    warningTitle = RawRecipeColor.LWarnTitle,
    warningText = RawRecipeColor.LWarnText,
    warningIcon = RawRecipeColor.LWarnIcon,
    successTint = RawRecipeColor.LSuccessTint,
    successInk = RawRecipeColor.LSuccessInk,
)

private val DarkRecipeColors = RecipeColors(
    accent = RawRecipeColor.Terracotta,
    accentSoft = RawRecipeColor.TerracottaSoft,
    accentDeep = RawRecipeColor.TerracottaDeep,
    accentTint = RawRecipeColor.DTint,
    accentInk = RawRecipeColor.DTintInk,
    onAccent = Color.White,
    tile = RawRecipeColor.DTile,
    blob = RawRecipeColor.Blob,
    surfaceSunken = RawRecipeColor.DSunken,
    onSurfaceStrong = RawRecipeColor.DInkStrong,
    onSurfaceMuted = RawRecipeColor.DInkMuted,
    onSurfaceDisabled = RawRecipeColor.DInkDisabled,
    danger = RawRecipeColor.Danger,
    dangerTint = RawRecipeColor.DDangerTint,
    dangerInk = RawRecipeColor.DDangerInk,
    infoTint = RawRecipeColor.DInfoTint,
    infoInk = RawRecipeColor.DInfoInk,
    warningSurface = RawRecipeColor.DWarnSurface,
    warningBorder = RawRecipeColor.DWarnBorder,
    warningTitle = RawRecipeColor.DWarnTitle,
    warningText = RawRecipeColor.DWarnText,
    warningIcon = RawRecipeColor.DWarnIcon,
    successTint = RawRecipeColor.DSuccessTint,
    successInk = RawRecipeColor.DSuccessInk,
)

private val LightScheme = lightColorScheme(
    primary = RawRecipeColor.TerracottaSoft,
    onPrimary = RawRecipeColor.LInk,
    primaryContainer = RawRecipeColor.LTint,
    onPrimaryContainer = RawRecipeColor.LTintInk,
    secondary = RawRecipeColor.LVariant,
    onSecondary = RawRecipeColor.LInkStrong,
    background = RawRecipeColor.LBackground,
    onBackground = RawRecipeColor.LInk,
    surface = RawRecipeColor.LSurface,
    onSurface = RawRecipeColor.LInk,
    surfaceVariant = RawRecipeColor.LVariant,
    onSurfaceVariant = RawRecipeColor.LInkVariant,
    outline = RawRecipeColor.LOutline,
    outlineVariant = RawRecipeColor.LOutline,
    error = RawRecipeColor.Danger,
    onError = Color.White,
    errorContainer = RawRecipeColor.LDangerTint,
    onErrorContainer = RawRecipeColor.LDangerInk,
    scrim = Color(0x6B181406),
)

private val DarkScheme = darkColorScheme(
    primary = RawRecipeColor.TerracottaSoft,
    onPrimary = RawRecipeColor.LInk,
    primaryContainer = RawRecipeColor.DTint,
    onPrimaryContainer = RawRecipeColor.DTintInk,
    secondary = RawRecipeColor.DVariant,
    onSecondary = RawRecipeColor.DInkStrong,
    background = RawRecipeColor.DBackground,
    onBackground = RawRecipeColor.DInk,
    surface = RawRecipeColor.DSurface,
    onSurface = RawRecipeColor.DInk,
    surfaceVariant = RawRecipeColor.DVariant,
    onSurfaceVariant = RawRecipeColor.DInkVariant,
    outline = RawRecipeColor.DOutline,
    outlineVariant = RawRecipeColor.DOutline,
    error = RawRecipeColor.Danger,
    onError = Color.White,
    errorContainer = RawRecipeColor.DDangerTint,
    onErrorContainer = RawRecipeColor.DDangerInk,
    scrim = Color(0x9E000000),
)

private val LocalRecipeColors = staticCompositionLocalOf { LightRecipeColors }

object RecipeTheme {
    val colors: RecipeColors
        @Composable
        get() = LocalRecipeColors.current
}

object RecipeDimen {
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

object RecipeSpacing {
    val xxs = 4.dp
    val sm = 8.dp
    val md = 9.dp
    val lg = 12.dp
    val xl = 14.dp
    val x3 = 18.dp
}

object RecipeRadius {
    val brandMark = RoundedCornerShape(10.dp)
    val actionTile = RoundedCornerShape(22.dp)
    val settingsList = RoundedCornerShape(20.dp)
    val settingsIcon = RoundedCornerShape(14.dp)
    val control = RoundedCornerShape(18.dp)
    val dialog = RoundedCornerShape(28.dp)
    val pill = RoundedCornerShape(percent = 50)
}

object RecipeElevation {
    val none = 0.dp
    val card = 8.dp
    val dialog = 24.dp
}

@Composable
fun recipeFontFamily(): FontFamily = FontFamily(
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
    Font(R.font.poppins_extrabold, FontWeight.ExtraBold),
)

@Composable
fun RecipeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkRecipeColors else LightRecipeColors
    val scheme = if (darkTheme) DarkScheme else LightScheme
    val family = recipeFontFamily()
    val lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None,
    )

    CompositionLocalProvider(LocalRecipeColors provides colors) {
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
