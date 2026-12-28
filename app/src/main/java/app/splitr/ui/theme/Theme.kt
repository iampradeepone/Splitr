package app.splitr.ui.theme

import app.splitr.R
import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/** Light or dark, decided by [SplitrTheme]. Colours below read it, so the whole app switches live. */
object ThemeState {
    var dark by mutableStateOf(false)
}

private fun pick(light: Long, dark: Long): Color = Color(if (ThemeState.dark) dark else light)
private fun pick(light: Color, dark: Color): Color = if (ThemeState.dark) dark else light

/**
 * "Forest and paper" (v1.17): warm paper ground, flat white cards, deep forest
 * green for the big money moments, teal for actions, honey for highlights and coral only for what
 * needs you. Dark mode is near-black with a green cast, cards lifted a step, money colours softened.
 */
object C {
    // Surfaces
    val Porcelain get() = pick(0xFFF7F2ED, 0xFF111413)
    val Surface get() = pick(0xFFFFFFFF, 0xFF1B1F1E)
    val SurfaceElevated get() = pick(0xFFFFFFFF, 0xFF232826)
    /** Tiles behind icons, chips, progress tracks and the segmented-control track. */
    val Stone get() = pick(0xFFEBE8E0, 0xFF262B29)
    val Track get() = Stone
    /** The raised segment inside a segmented control. */
    val SegmentOn get() = pick(0xFFFFFFFF, 0xFF414846)
    /** Inset dividers inside cards. */
    val Line get() = pick(0xFFF0EBE3, 0xFF2A2F2D)
    /** A step stronger: outlined buttons, input outlines, rings around badges. */
    val Line2 get() = pick(0xFFE0D5CB, 0xFF3A403E)
    /** The footers' big line (v1.29): warm grey on paper, a dim paper at night so it stays quiet. */
    val FootInk get() = pick(0xFFC4B8AA, 0xFF4A504E)
    /** Subtle border for dark-mode depth */
    val GlassBorder get() = pick(Color(0x14000000), Color(0x1FA8DDCF))

    // Text
    val Ink get() = pick(0xFF1B1D1C, 0xFFEEEBE5)
    val Graphite get() = pick(0xFF3D413F, 0xFFCBCFCB)
    /** Secondary text: 6.0:1 on paper, 4.9:1 on stone. */
    val Muted get() = pick(0xFF5F6467, 0xFFA3ABA8)
    /** Disabled text and decorative marks only. */
    val Faint get() = pick(0xFFB9B2A6, 0xFF4A504E)

    // Primary
    /** Primary colour as text and icons. */
    val Evergreen get() = pick(0xFF0B7577, 0xFF8FD3C7)
    val EvergreenBright get() = pick(0xFF0B7577, 0xFFA8DDCF)
    /** Selected states and soft badges. */
    val EvergreenTint get() = pick(0xFFE3EEEB, 0xFF1E3330)
    /** Quieter chart bars beside forest. */
    val Sage get() = pick(0xFFA8CFC6, 0xFF2D5A53)
    /** Solid primary fill for buttons; text on it is [OnBrand]. */
    val BrandFill get() = pick(0xFF0B7577, 0xFF0B7577)
    val OnBrand get() = Color(0xFFFFFFFF)
    /** Selected chip: forest fill with white text. */
    // Selection (G5): near-black ink in light, near-white in dark, so a chosen chip or tab never
    // shares the teal of actions
    // The bottom bar (G8): charcoal in both themes, the active tab and the + in coral
    val Bar get() = Color(0xFF222726)
    val BarIdle get() = Color(0xFFA9AFAC)
    val BarActive get() = Color(0xFFFF7163)
    val OnBarActive get() = Color(0xFF1B1D1C)
    val BarLine get() = Color(0xFF2E3432)
    val ChipOn get() = pick(0xFF1B1D1C, 0xFFEEEBE5)
    val OnChip get() = pick(0xFFFFFFFF, 0xFF111413)
    /** Forest as a colour on paper: chart bars, selected tab underline, active tab icon. */
    val Forest get() = pick(0xFF0B3C36, 0xFFA8DDCF)

    // Accent: honey highlights, the sparkle, progress on forest
    val Brass get() = pick(0xFFE0A500, 0xFFF0C98F)
    val BrassText get() = pick(0xFF6E4E0A, 0xFFF0C98F)
    val BrassTint get() = pick(0xFFFCE7B6, 0xFF3A3120)
    /** Text and icons on a solid honey fill. */
    val OnBrass get() = Color(0xFF0B3C36)
    /** Honey as a fill: highlight cards, the primary button on forest. */
    val Honey get() = Color(0xFFFCE7B6)

    // Money: green in, coral out
    val MoneyIn get() = pick(0xFF357065, 0xFF7BC1B4)
    val MoneyInTint get() = pick(0xFFEBF1EF, 0xFF1E3330)
    val Ember get() = pick(0xFFB8402F, 0xFFFF9A8C)
    val EmberText get() = pick(0xFFB8402F, 0xFFFF9A8C)
    val EmberTint get() = pick(0xFFFFE3DF, 0xFF3A2320)
    /** Coral as a fill: the "needs you" dot and badges. */
    val Coral get() = Color(0xFFFF7163)
    /** Coral for large text (headlines): 3.6:1 on white, unlike [Coral] which is for shapes. */
    val CoralText get() = pick(0xFFE35A4B, 0xFFFF9A8C)
    /** Fill for destructive buttons (Delete); white text on it. */
    val DangerFill get() = pick(0xFFB8402F, 0xFFA8463A)

    // Warning and pending
    val Warning get() = pick(0xFFFFF6DE, 0xFF3A3120)
    val WarningText get() = pick(0xFF7A5A00, 0xFFF0C98F)
    /** Failed payments. */
    val Failed get() = pick(0xFF942B21, 0xFFFF9A8C)
    val FailedTint get() = pick(0xFFFBE9E6, 0xFF3A2320)

    /** Chat-bubble tint used in message previews. */
    val Bubble get() = pick(0xFFEBF1EF, 0xFF1E3330)

    /** Deep forest surfaces in both modes: hero card, logo tile, previews. */
    val Night get() = pick(0xFF0B3C36, 0xFF0E443D)
    val NightEnd get() = pick(0xFF0B3C36, 0xFF0C3C36)
    /** Behind small labels on forest. */
    val HeroStart get() = pick(0xFF0B3C36, 0xFF0E443D)
    val HeroGradient get() = Brush.linearGradient(listOf(HeroStart, NightEnd))
    private val InkShadow = Color(0xFF3C2814)
    private val HeroShadow = Color(0xFF0B3C36)
    val SurfaceShadowAmbient = InkShadow.copy(alpha = 0.05f)
    val SurfaceShadowSpot = InkShadow.copy(alpha = 0.08f)
    val HeroShadowAmbient = HeroShadow.copy(alpha = 0.18f)
    val HeroShadowSpot = HeroShadow.copy(alpha = 0.26f)
    val OnWhiteTeal = Color(0xFF0B7577)
    val HeroBorder get() = pick(Color(0x00000000), Color(0x1FA8DDCF))

    // On forest (fixed in both modes)
    val OnInk = Color(0xFFF7F2ED)
    val OnInkMuted = Color(0xFFC9D9D5)
    val OwedOnInk = Color(0xFFA8DDCF)
    val OweOnInk = Color(0xFFFFB3A8)
    val BrassOnInk = Color(0xFFFCE7B6)

    // Glass on forest (hero cards, undo bar, notices): paper at fixed alphas, same in both modes
    /** Faintest fill: tiles inside a hero card. */
    val InkGlassSoft = Color(0x14F7F2ED)
    /** Icon discs and chips on forest. */
    val InkGlass = Color(0x1FF7F2ED)
    /** Progress tracks on forest. */
    val InkTrack = Color(0x29F7F2ED)
    /** Dividers and hairline borders on forest. */
    val InkHairline = Color(0x2EF7F2ED)
    /** The dot grid on forest. */
    val InkDots = Color(0x33F7F2ED)

    // Status pills on forest
    val PillNeutral = Color(0x33A8DDCF)
    val PillIn = Color(0x33A8DDCF)
    val PillOut = Color(0x33FFB3A8)

    // Camera overlay (scanner): always over a dark live feed
    val OnCamera = Color(0xFFFFFFFF)
    val OnCameraMuted = Color(0xCCFFFFFF)

    /** Soft forest glow behind hero art. */
    val Glow = Color(0x2E0B7577)

    /** Light mode pastel avatars: (background, text) */
    val AvatarsLight = listOf(
        Color(0xFF0B3C36) to Color(0xFFF7F2ED), // forest
        Color(0xFFFCE7B6) to Color(0xFF6E4E0A), // honey
        Color(0xFFFFE3DF) to Color(0xFF9A2F20), // coral
        Color(0xFFEBF1EF) to Color(0xFF357065), // mint
        Color(0xFFEBE8E0) to Color(0xFF1B1D1C), // stone
        Color(0xFFE8E3F8) to Color(0xFF2D234E), // lavender
    )

    /** Dark mode rich jewel tone avatars: (background, text) */
    val AvatarsDark = listOf(
        Color(0xFF2E4A45) to Color(0xFFEEEBE5), // forest
        Color(0xFF3A3120) to Color(0xFFF0C98F), // honey
        Color(0xFF3A2320) to Color(0xFFFFB3A8), // coral
        Color(0xFF1E3330) to Color(0xFF7BC1B4), // mint
        Color(0xFF2C312F) to Color(0xFFDAD6CF), // stone
        Color(0xFF2A2346) to Color(0xFFD8CEF6), // lavender
    )

    /** Avatar colours: dynamically adapts between light pastels and dark jewel tones. */
    val Avatars get() = if (ThemeState.dark) AvatarsDark else AvatarsLight

    /** One colour per top-level category; subcategories share their category's colour. */
    val CategoryColors: Map<String, Color>
        get() = mapOf(
            "food_drink" to pick(0xFFB0661A, 0xFFE9A35A),
            "housing_utilities" to pick(0xFF8A6A2F, 0xFFD2AE72),
            "travel_transport" to pick(0xFF2F6596, 0xFF8DB5E0),
            "entertainment_social" to pick(0xFF5E7A1E, 0xFFB8D47E),
            "subscriptions_services" to pick(0xFF6450A8, 0xFFB3A5EA),
            "general_other" to pick(0xFF9A3F72, 0xFFE59AC6),
        )

    /** Colour for a category or subcategory id. */
    fun categoryColor(id: String): Color =
        CategoryColors[id] ?: CategoryColors[app.splitr.data.Categories.mainOf(id).id] ?: Muted
}

/** Spacing on a 4dp grid. Screens use [Gutter] at the sides. */
object Space {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
}

/**
 * Screen size, set once per configuration by [SplitrTheme]: small phones (under 360dp wide) get
 * tighter side margins; tablets and unfolded foldables (840dp and up) get a side rail instead of
 * the bottom bar and a wider content column.
 */
object ScreenState {
    var narrow by mutableStateOf(false)
    var expanded by mutableStateOf(false)
}

/** Side padding for every screen: 20dp, 16dp on small phones. */
val Gutter get() = if (ScreenState.narrow) 16.dp else 20.dp

/** Widest a screen's content grows on tablets and in landscape. */
val MaxContentWidth get() = if (ScreenState.expanded) 680.dp else 600.dp

/**
 * Corner radii: four steps, 8 / 14 / 20 / 28dp (C7). Neighbours like 16 and 18 used to be hard to
 * tell apart. The names say where each is used; several share a step.
 */
object Radius {
    // Squarer corners (G3): 4 / 6 / 8 dp, with 16 dp left only for sheet tops.
    // Replaces the 8 / 14 / 20 / 28 steps of C7.
    /** Tags and small badges. */
    val xs = 4.dp
    /** Inline rows, small buttons. */
    val sm = 6.dp
    /** Chips, fields, segmented controls. */
    val md = 6.dp
    /** Forms, inset cards and every button. */
    val field = 6.dp
    /** Tiles, list rows inside panels. */
    val lg = 8.dp
    /** Compact standalone cards. */
    val card = 8.dp
    /** Panels and cards. */
    val xl = 8.dp
    /** Sheet tops and the few full-bleed blocks. */
    val hero = 16.dp
}

fun avatarColors(index: Int): Pair<Color, Color> {
    val list = C.Avatars
    return list[((index % list.size) + list.size) % list.size]
}

/*
 * Type: Poppins (the official Google Fonts build; SIL OFL 1.1, licence in assets/licenses), four
 * static weights. Regular, Medium and SemiBold carry the app; Bold is the ceiling. Its figures are
 * all the same width, so amounts line up in lists without a feature switch.
 */
private val poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
    // Older styles asked for ExtraBold: they get SemiBold, the weight used for numbers
    Font(R.font.poppins_semibold, FontWeight.ExtraBold),
)

/** Poppins, the one typeface. Kept under the old names so every style follows. */
val Sans: FontFamily = poppins
/** Numbers and titles: the same face. */
val Serif: FontFamily = Sans
val SerifDisplay: FontFamily = Sans

object T {
    // Serif: numbers and titles. All figures use tabular numbers.
    val display get() = TextStyle(fontFamily = SerifDisplay, fontWeight = FontWeight.SemiBold, fontSize = 36.sp, letterSpacing = (-0.8).sp, fontFeatureSettings = "tnum", color = C.Ink)
    val title get() = TextStyle(fontFamily = SerifDisplay, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = (-0.3).sp, color = C.Ink)
    // Key numbers in Regular (G2): lighter and calmer
    val amount get() = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Normal, fontSize = 21.sp, fontFeatureSettings = "tnum", color = C.Ink)

    // Sans: everything else
    val heading get() = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 24.sp, color = C.Ink)
    val bodyStrong get() = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 22.sp, color = C.Ink)
    val body get() = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp, color = C.Graphite)
    val meta get() = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp, color = C.Muted)
    val label get() = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 13.sp, color = C.Ink)
    /** 14sp label: larger buttons and list actions. */
    val labelLarge get() = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 18.sp, color = C.Ink)
    /** 12.5sp: secondary lines in dense rows and chart axes. */
    val small get() = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 12.5.sp, lineHeight = 17.sp, color = C.Muted)
    /** Smallest UI text. 12sp, the floor Android recommends for readable text. */
    val caption get() = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp, color = C.Muted)
    /** 12sp label: dense chips, captions with emphasis. */
    val labelSmall get() = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = C.Ink)
    /** 13sp body: secondary paragraphs in cards and sheets. */
    val bodySmall get() = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp, color = C.Graphite)
    /** 15sp body: lead paragraphs (intro, empty states). */
    val bodyLarge get() = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp, color = C.Graphite)
    /** 20sp serif: sheet and card titles. */
    val titleSmall get() = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 28.sp, letterSpacing = (-0.2).sp, color = C.Ink)
    /** 28sp serif figure: secondary hero numbers. */
    val displaySmall get() = TextStyle(fontFamily = SerifDisplay, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, letterSpacing = (-0.6).sp, fontFeatureSettings = "tnum", color = C.Ink)
    /** 34sp serif figure: hero card amounts. */
    val displayMedium get() = TextStyle(fontFamily = SerifDisplay, fontWeight = FontWeight.SemiBold, fontSize = 34.sp, letterSpacing = (-0.8).sp, fontFeatureSettings = "tnum", color = C.Ink)
    /** 15sp serif figure: amounts on the right of list rows. */
    val amountRow get() = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Normal, fontSize = 15.sp, fontFeatureSettings = "tnum", color = C.Ink)
    /** 10sp tag, below the 12sp floor: only for a short tag ("UPI") inside a small solid badge. */
    val badge get() = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, lineHeight = 12.sp, letterSpacing = 0.3.sp, color = C.Ink)
    /** 17sp serif figure: amounts in rows and sheet headers. */
    val amountSmall get() = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Normal, fontSize = 17.sp, fontFeatureSettings = "tnum", color = C.Ink)
    /** Small section and day label, sentence case (no caps, no tracking). */
    val overline get() = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp, color = C.Muted)
    /** 15sp button label: every button, dialogs and sheets included. */
    val button get() = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
}

/** The display sizes once offered in Profile. 1 is the phone's own size; smaller fits more on screen. */
val DisplaySizes = listOf(1f, 0.9f, 0.85f)

/**
 * Splitr's fixed display size (v1.28): everything is drawn at 90% of the phone's size, so screens
 * fit more without a setting. The phone's own font and display size still apply on top.
 */
const val AppScale = 0.9f

/** The scale [SplitrTheme] draws at, for windows that start again at the phone's own (see [AppScaled]). */
private val LocalAppScale = androidx.compose.runtime.staticCompositionLocalOf { 1f }

/**
 * Splitr's display size inside a sheet or dialog. Each opens in its own window, which resets the
 * density to the phone's, so without this their text, icons and margins came out 11% larger than
 * the page behind them.
 */
@Composable
fun AppScaled(content: @Composable () -> Unit) {
    val base = androidx.compose.ui.platform.LocalDensity.current
    val scale = LocalAppScale.current
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalViewConfiguration provides scaledTouch(androidx.compose.material3.LocalMinimumInteractiveComponentSize.current),
        androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(base.density * scale, base.fontScale),
        content = content,
    )
}

/** The phone's view configuration with [touch] as the smallest tap target. */
@Composable
private fun scaledTouch(touch: androidx.compose.ui.unit.Dp): androidx.compose.ui.platform.ViewConfiguration {
    val viewConfig = androidx.compose.ui.platform.LocalViewConfiguration.current
    return remember(viewConfig, touch) {
        object : androidx.compose.ui.platform.ViewConfiguration by viewConfig {
            override val minimumTouchTargetSize = androidx.compose.ui.unit.DpSize(touch, touch)
        }
    }
}

/**
 * [scale] shrinks everything Splitr draws (spacing, icons and text together) without changing the
 * phone's own display or font settings, which still apply on top.
 */
@Composable
fun SplitrTheme(mode: String = "system", scale: Float = 1f, content: @Composable () -> Unit) {
    val dark = when (mode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    if (ThemeState.dark != dark) ThemeState.dark = dark
    val config = androidx.compose.ui.platform.LocalConfiguration.current
    val narrow = config.screenWidthDp < 360
    val expanded = config.screenWidthDp >= 840
    if (ScreenState.narrow != narrow) ScreenState.narrow = narrow
    if (ScreenState.expanded != expanded) ScreenState.expanded = expanded
    val view = LocalView.current
    // A dark full-bleed screen (the intro) keeps the status-bar icons light in both themes
    val overHero = app.splitr.ui.components.HeroBars.count > 0
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark && !overHero
                // Light icons over the charcoal tab bar (G8), and in dark theme
                isAppearanceLightNavigationBars = !dark && app.splitr.ui.components.HeroBars.navOnCharcoal == 0
            }
            window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(C.Porcelain.toArgb()))
        }
    }
    MaterialTheme(
        colorScheme = if (dark) darkColorScheme(
            primary = C.BrandFill,
            onPrimary = C.OnBrand,
            primaryContainer = C.EvergreenTint,
            onPrimaryContainer = C.Evergreen,
            secondary = C.Evergreen,
            onSecondary = C.OnBrand,
            secondaryContainer = C.EvergreenTint,
            onSecondaryContainer = C.Evergreen,
            tertiary = C.Brass,
            onTertiary = C.OnBrass,
            background = C.Porcelain,
            onBackground = C.Ink,
            surface = C.Surface,
            onSurface = C.Ink,
            surfaceVariant = C.Stone,
            onSurfaceVariant = C.Graphite,
            outline = C.Line2,
            outlineVariant = C.Line,
            error = C.Ember,
            onError = Color.White,
            errorContainer = C.EmberTint,
            onErrorContainer = C.EmberText,
        ) else lightColorScheme(
            primary = C.BrandFill,
            onPrimary = C.OnBrand,
            primaryContainer = C.EvergreenTint,
            onPrimaryContainer = C.Evergreen,
            secondary = C.Evergreen,
            onSecondary = C.OnBrand,
            secondaryContainer = C.EvergreenTint,
            onSecondaryContainer = C.Evergreen,
            tertiary = C.Brass,
            onTertiary = C.OnBrass,
            background = C.Porcelain,
            onBackground = C.Ink,
            surface = C.Surface,
            onSurface = C.Ink,
            surfaceVariant = C.Stone,
            onSurfaceVariant = C.Graphite,
            outline = C.Line2,
            outlineVariant = C.Line,
            error = C.Ember,
            onError = Color.White,
            errorContainer = C.EmberTint,
            onErrorContainer = C.EmberText,
        ),
    ) {
        // Text and icons without an explicit colour follow the theme
        val base = androidx.compose.ui.platform.LocalDensity.current
        val size = scale.coerceIn(0.8f, 1f)
        // Drawing at 90% also shrank touch targets (48dp became 43). Scale the minimum back up so
        // every tap target is still 48dp on the phone (C3)
        val touch = (48f / size).let { kotlin.math.ceil(it).dp }
        val scaledConfig = scaledTouch(touch)
        androidx.compose.runtime.CompositionLocalProvider(
            LocalAppScale provides size,
            androidx.compose.material3.LocalMinimumInteractiveComponentSize provides touch,
            androidx.compose.ui.platform.LocalViewConfiguration provides scaledConfig,
            androidx.compose.material3.LocalContentColor provides C.Ink,
            androidx.compose.material3.LocalTextStyle provides TextStyle(fontFamily = Sans, color = C.Ink),
            androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(base.density * size, base.fontScale),
            content = content,
        )
    }
}

/**
 * Fixed illustration colours: the intro stage, share mock-ups, the logo tile, QR codes and the
 * pixel-avatar palettes. They look the same in light and dark on purpose, so they live here
 * instead of in [C]. Use [C] for anything that should follow the theme.
 */
object Art {
    val Evergreen = Color(0xFF0B3C36)
    val EvergreenLift = Color(0xFF0E453E)
    val Paper = Color(0xFFF7F2ED)
    val PaperInk = Color(0xFF1B1D1C)
    val PaperMuted = Color(0xFF5F6467)
    val PaperRule = Color(0xFFE0D5CB)
    val PaperTint = Color(0xFFEBF1EF)
    val WhiteGlass10 = Color(0x1AFFFFFF)
    val WhiteGlass13 = Color(0x22FFFFFF)
    val WhiteGlass20 = Color(0x33FFFFFF)
    val WhiteRing = Color(0x40FFFFFF)
    val WhiteDust = Color(0x0FFFFFFF)
    val BlackGlass8 = Color(0x14000000)
    val Scrim = Color(0xB3000000)
    val BrassGlow = Color(0x33FCE7B6)
    val BrassGlowClear = Color(0x00FCE7B6)
    val BrassGlass = Color(0x1FFCE7B6)
    val MintGlow = Color(0x2EA8DDCF)
    val MintGlowClear = Color(0x00A8DDCF)
    val EvergreenGlow = Color(0x380B7577)
    val EvergreenGlowClear = Color(0x000B7577)
    val EvergreenHaze = Color(0x120B3C36)
    val CatFood = Color(0xFFE9A35A)
    val CatHome = Color(0xFFD2AE72)
    val CatTravel = Color(0xFF8DB5E0)
    val CatOutings = Color(0xFFB8D47E)
    val CatServices = Color(0xFFB3A5EA)
    val CatOther = Color(0xFFE59AC6)
    val Mint = Color(0xFFA8DDCF)
    /** Pixel-avatar palettes: (background, pixels, shading). */
    val PixelPalettes = listOf(
        Triple(Color(0xFF0B3C36), Color(0xFFA8DDCF), Color(0xFFF7F2ED)),
        Triple(Color(0xFFECE6FF), Color(0xFF6A55D8), Color(0xFF2E2470)),
        Triple(Color(0xFFFFE9D9), Color(0xFFE8742F), Color(0xFF8A3D0E)),
        Triple(Color(0xFFDCEBF7), Color(0xFF3F6FB0), Color(0xFF24527A)),
        Triple(Color(0xFFF1E6CF), Color(0xFFB98A35), Color(0xFF5A4419)),
        Triple(Color(0xFFD2AE72), Color(0xFFFFF4DC), Color(0xFF3D2C0C)),
    )
}
