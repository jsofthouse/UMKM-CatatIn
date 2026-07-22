package id.jsofthouse.umkmcatatin.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** A badge's background/foreground pair (status chips, channel chips). */
data class StatusColors(val bg: Color, val fg: Color)

/**
 * Semantic colors from the design that don't map to a standard Material3 [androidx.compose.material3.ColorScheme]
 * role (status/channel badges, the omzet gradient card, the top toast, qty-stepper buttons).
 */
data class ExtendedColors(
    val gradientStart: Color,
    val gradientEnd: Color,
    val toastBg: Color,
    val toastOnBg: Color,
    val cancelNoteBg: Color,
    val cancelNoteFg: Color,
    val incButtonBg: Color,
    val incButtonFg: Color,
    val neutralChipBg: Color,
    val neutralChipFg: Color,
    val inactiveNavIcon: Color,
    val cardBorder: Color,
    val dashedBorder: Color,
    val chartBarInactive: Color,
    val channelWaChart: Color,
    val channelLangsungChart: Color,
    val statusBaru: StatusColors,
    val statusDiproses: StatusColors,
    val statusDiantar: StatusColors,
    val statusSelesai: StatusColors,
    val statusDibatalkan: StatusColors,
    val channelWa: StatusColors,
    val channelLangsung: StatusColors
)

val LightExtendedColors = ExtendedColors(
    gradientStart = GradientStart,
    gradientEnd = GradientEnd,
    toastBg = ToastBgLight,
    toastOnBg = Color.White,
    cancelNoteBg = CancelNoteBgLight,
    cancelNoteFg = CancelNoteFgLight,
    incButtonBg = IncButtonBgLight,
    incButtonFg = IncButtonFgLight,
    neutralChipBg = LightNeutralChipBg,
    neutralChipFg = LightNeutralChipFg,
    inactiveNavIcon = LightInactiveNavIcon,
    cardBorder = LightCardBorder,
    dashedBorder = LightDashedBorder,
    chartBarInactive = ChartBarInactiveLight,
    channelWaChart = ChannelWaChartColor,
    channelLangsungChart = ChannelLangsungChartColor,
    statusBaru = StatusColors(StatusBaruBgLight, StatusBaruFgLight),
    statusDiproses = StatusColors(StatusDiprosesBgLight, StatusDiprosesFgLight),
    statusDiantar = StatusColors(StatusDiantarBgLight, StatusDiantarFgLight),
    statusSelesai = StatusColors(StatusSelesaiBgLight, StatusSelesaiFgLight),
    statusDibatalkan = StatusColors(StatusDibatalkanBgLight, StatusDibatalkanFgLight),
    channelWa = StatusColors(ChannelWaBgLight, ChannelWaFgLight),
    channelLangsung = StatusColors(ChannelLangsungBgLight, ChannelLangsungFgLight)
)

val DarkExtendedColors = ExtendedColors(
    gradientStart = GradientStart,
    gradientEnd = GradientEnd,
    toastBg = DarkSurfaceVariant,
    toastOnBg = DarkOnBackground,
    cancelNoteBg = CancelNoteBgDark,
    cancelNoteFg = CancelNoteFgDark,
    incButtonBg = IncButtonBgDark,
    incButtonFg = IncButtonFgDark,
    neutralChipBg = NeutralChipBgDark,
    neutralChipFg = NeutralChipFgDark,
    inactiveNavIcon = DarkOnSurfaceVariant,
    cardBorder = DarkOutline,
    dashedBorder = DarkOutlineVariant,
    chartBarInactive = ChartBarInactiveDark,
    channelWaChart = ChannelWaFgDark,
    channelLangsungChart = ChannelLangsungFgDark,
    statusBaru = StatusColors(StatusBaruBgDark, StatusBaruFgDark),
    statusDiproses = StatusColors(StatusDiprosesBgDark, StatusDiprosesFgDark),
    statusDiantar = StatusColors(StatusDiantarBgDark, StatusDiantarFgDark),
    statusSelesai = StatusColors(StatusSelesaiBgDark, StatusSelesaiFgDark),
    statusDibatalkan = StatusColors(StatusDibatalkanBgDark, StatusDibatalkanFgDark),
    channelWa = StatusColors(ChannelWaBgDark, ChannelWaFgDark),
    channelLangsung = StatusColors(ChannelLangsungBgDark, ChannelLangsungFgDark)
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

object UmkmTheme {
    val extendedColors: ExtendedColors
        @Composable get() = LocalExtendedColors.current
}
