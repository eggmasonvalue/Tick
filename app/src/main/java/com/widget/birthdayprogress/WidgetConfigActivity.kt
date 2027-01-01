package com.widget.birthdayprogress

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale
import kotlin.math.roundToInt

class WidgetConfigActivity : ComponentActivity() {

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setResult(RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val initialConfig = WidgetPrefs.load(this, appWidgetId)

        setContent {
            val isDark = isSystemInDarkTheme()
            val colorScheme = if (isDark) {
                dynamicDarkColorScheme(this)
            } else {
                dynamicLightColorScheme(this)
            }
            val systemTypography = remember { buildSystemExpressiveTypography(this) }

            MaterialExpressiveTheme(
                colorScheme = colorScheme,
                typography = systemTypography,
                motionScheme = MotionScheme.expressive()
            ) {
                WidgetConfigScreen(
                    initialConfig = initialConfig,
                    onSave = { config ->
                        WidgetPrefs.save(this, appWidgetId, config)
                        val manager = AppWidgetManager.getInstance(this)
                        BirthdayWidgetProvider.updateAppWidget(this, manager, appWidgetId)

                        val resultValue = Intent().putExtra(
                            AppWidgetManager.EXTRA_APPWIDGET_ID,
                            appWidgetId
                        )
                        setResult(RESULT_OK, resultValue)
                        finish()
                    }
                )
            }
        }
    }
}

private fun resolveSystemFontFamily(
    context: Context,
    resName: String,
    fallbackName: String
): FontFamily {
    val id = context.resources.getIdentifier(resName, "string", "android")
    val familyName = if (id != 0) context.resources.getString(id) else fallbackName
    val tf = Typeface.create(familyName.ifBlank { fallbackName }, Typeface.NORMAL)
    return FontFamily(tf)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun buildSystemExpressiveTypography(context: Context): Typography {
    val headlineFamily = resolveSystemFontFamily(context, "config_headlineFontFamily", "google-sans")
    val bodyFamily = resolveSystemFontFamily(context, "config_bodyFontFamily", "google-sans-text")

    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = headlineFamily),
        displayMedium = base.displayMedium.copy(fontFamily = headlineFamily),
        displaySmall = base.displaySmall.copy(fontFamily = headlineFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = headlineFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = headlineFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = headlineFamily),
        titleLarge = base.titleLarge.copy(fontFamily = headlineFamily),
        titleMedium = base.titleMedium.copy(fontFamily = bodyFamily),
        titleSmall = base.titleSmall.copy(fontFamily = bodyFamily),
        bodyLarge = base.bodyLarge.copy(fontFamily = bodyFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = bodyFamily),
        bodySmall = base.bodySmall.copy(fontFamily = bodyFamily),
        labelLarge = base.labelLarge.copy(fontFamily = bodyFamily),
        labelMedium = base.labelMedium.copy(fontFamily = bodyFamily),
        labelSmall = base.labelSmall.copy(fontFamily = bodyFamily),
        displayLargeEmphasized = base.displayLargeEmphasized.copy(fontFamily = headlineFamily),
        displayMediumEmphasized = base.displayMediumEmphasized.copy(fontFamily = headlineFamily),
        displaySmallEmphasized = base.displaySmallEmphasized.copy(fontFamily = headlineFamily),
        headlineLargeEmphasized = base.headlineLargeEmphasized.copy(fontFamily = headlineFamily),
        headlineMediumEmphasized = base.headlineMediumEmphasized.copy(fontFamily = headlineFamily),
        headlineSmallEmphasized = base.headlineSmallEmphasized.copy(fontFamily = headlineFamily),
        titleLargeEmphasized = base.titleLargeEmphasized.copy(fontFamily = headlineFamily),
        titleMediumEmphasized = base.titleMediumEmphasized.copy(fontFamily = bodyFamily),
        titleSmallEmphasized = base.titleSmallEmphasized.copy(fontFamily = bodyFamily),
        bodyLargeEmphasized = base.bodyLargeEmphasized.copy(fontFamily = bodyFamily),
        bodyMediumEmphasized = base.bodyMediumEmphasized.copy(fontFamily = bodyFamily),
        bodySmallEmphasized = base.bodySmallEmphasized.copy(fontFamily = bodyFamily),
        labelLargeEmphasized = base.labelLargeEmphasized.copy(fontFamily = bodyFamily),
        labelMediumEmphasized = base.labelMediumEmphasized.copy(fontFamily = bodyFamily),
        labelSmallEmphasized = base.labelSmallEmphasized.copy(fontFamily = bodyFamily)
    )
}

@Composable
private fun rememberWidgetFontFamilies(context: Context): Map<WidgetFont, FontFamily> = remember(context) {
    mapOf(
        WidgetFont.SYSTEM to resolveSystemFontFamily(context, "config_headlineFontFamily", "google-sans"),
        WidgetFont.PIXEL to FontFamily(Font(R.font.font_pixel)),
        WidgetFont.MONO to FontFamily(Font(R.font.font_mono)),
        WidgetFont.SERIF to FontFamily(Font(R.font.font_serif)),
        WidgetFont.TALL to FontFamily(Font(R.font.font_tall)),
        WidgetFont.ROUNDED to FontFamily(Font(R.font.font_rounded))
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun WidgetConfigScreen(
    initialConfig: WidgetConfig,
    onSave: (WidgetConfig) -> Unit
) {
    val context = LocalContext.current
    val currentYear = remember { LocalDate.now().year }
    val fontFamilies = rememberWidgetFontFamilies(context)

    var trackingMode by remember { mutableStateOf(initialConfig.trackingMode) }
    var targetYear by remember { mutableIntStateOf(initialConfig.targetYear) }
    var month by remember { mutableIntStateOf(initialConfig.month) }
    var day by remember { mutableIntStateOf(initialConfig.day) }
    var showRemaining by remember { mutableStateOf(initialConfig.showRemaining) }
    var textTone by remember { mutableStateOf(initialConfig.textTone) }
    var widgetFont by remember { mutableStateOf(initialConfig.widgetFont) }
    var textFillPercent by remember { mutableIntStateOf(initialConfig.textFillPercent.coerceIn(40, 95)) }
    var isSemiTransparent by remember { mutableStateOf(initialConfig.isSemiTransparent) }
    var opacityPercent by remember { mutableIntStateOf(initialConfig.opacityPercent.coerceIn(5, 85)) }
    var bgTintRole by remember { mutableStateOf(initialConfig.bgTintRole) }
    var showDatePicker by remember { mutableStateOf(false) }

    val effectiveYear = if (trackingMode == TrackingMode.MILESTONE) targetYear else currentYear
    val maxDaysInMonth = remember(effectiveYear, month) {
        YearMonth.of(effectiveYear, month).lengthOfMonth()
    }
    val clampedDay = day.coerceIn(1, maxDaysInMonth)

    val currentConfig = WidgetConfig(
        trackingMode = trackingMode,
        targetYear = targetYear,
        month = month,
        day = clampedDay,
        createdAtMillis = initialConfig.createdAtMillis,
        showRemaining = showRemaining,
        textTone = textTone,
        widgetFont = widgetFont,
        textFillPercent = textFillPercent,
        isSemiTransparent = isSemiTransparent,
        opacityPercent = opacityPercent,
        bgTintRole = bgTintRole
    )

    val previewText = remember(currentConfig) {
        YearProgressCalculator.formatPercentage(currentConfig)
    }
    val (previewTextArgb, previewBgArgb) = remember(currentConfig) {
        BirthdayWidgetProvider.resolveColors(context, currentConfig)
    }

    val shortMonthName = Month.of(month).getDisplayName(JavaTextStyle.SHORT, Locale.getDefault())
    val fullMonthName = Month.of(month).getDisplayName(JavaTextStyle.FULL, Locale.getDefault())
    val formattedDate = if (trackingMode == TrackingMode.MILESTONE) {
        "$fullMonthName $clampedDay, $targetYear"
    } else {
        "$fullMonthName $clampedDay"
    }
    val summarySubtitle = buildString {
        append(if (trackingMode == TrackingMode.ANNUAL) "Annual" else "Milestone")
        append(" · ")
        append(if (trackingMode == TrackingMode.MILESTONE) "$shortMonthName $clampedDay, $targetYear" else "$shortMonthName $clampedDay")
        append(" · ")
        append(if (showRemaining) "Remaining" else "Elapsed")
    }

    val sizeSliderState = rememberSliderState(
        value = textFillPercent.toFloat(),
        trackRange = 40f..95f
    )
    val opacitySliderState = rememberSliderState(
        value = opacityPercent.toFloat(),
        trackRange = 5f..85f
    )

    val surfaceBg = MaterialTheme.colorScheme.surfaceContainerLow
    val segmentedColors = ListItemDefaults.segmentedColors()

    Scaffold(
        containerColor = surfaceBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Tick",
                        style = MaterialTheme.typography.titleLargeEmphasized
                    )
                },
                actions = {
                    Button(
                        onClick = { onSave(currentConfig) },
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Text("Save")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = surfaceBg
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Pinned Live Widget Preview
            LiveWidgetPreview(
                previewText = previewText,
                textTone = textTone,
                textColor = Color(previewTextArgb),
                bgColor = Color(previewBgArgb),
                isSemiTransparent = isSemiTransparent,
                opacityPercent = opacityPercent,
                textFillPercent = textFillPercent,
                fontFamily = fontFamilies.getValue(widgetFont),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )

            // Scrollable Expressive Segmented Controls
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Section 1: Schedule
                Column {
                    SectionHeader("Schedule")
                    Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                        // 1a. Cycle Type (Connected ToggleButton Group)
                        ListItem(
                            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 3),
                            colors = segmentedColors,
                            content = {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = "Cycle",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                                    ) {
                                        ToggleButton(
                                            checked = trackingMode == TrackingMode.ANNUAL,
                                            onCheckedChange = { if (it) trackingMode = TrackingMode.ANNUAL },
                                            shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Annual", maxLines = 1)
                                        }
                                        ToggleButton(
                                            checked = trackingMode == TrackingMode.MILESTONE,
                                            onCheckedChange = {
                                                if (it) {
                                                    trackingMode = TrackingMode.MILESTONE
                                                    if (targetYear < currentYear) targetYear = currentYear
                                                }
                                            },
                                            shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Milestone", maxLines = 1)
                                        }
                                    }
                                }
                            }
                        )

                        // 1b. Target Date (Clickable Segmented ListItem -> Material 3 DatePickerDialog)
                        ListItem(
                            onClick = { showDatePicker = true },
                            shapes = ListItemDefaults.segmentedShapes(index = 1, count = 3),
                            colors = segmentedColors,
                            supportingContent = {
                                Text(formattedDate)
                            },
                            trailingContent = {
                                FilledTonalButton(
                                    onClick = { showDatePicker = true },
                                    shapes = ButtonDefaults.shapes(),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text("Pick")
                                }
                            },
                            content = {
                                Text(
                                    text = if (trackingMode == TrackingMode.ANNUAL) "Anniversary date" else "Target date",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        )

                        // 1c. Display Mode (Switch)
                        ListItem(
                            onClick = { showRemaining = !showRemaining },
                            shapes = ListItemDefaults.segmentedShapes(index = 2, count = 3),
                            colors = segmentedColors,
                            trailingContent = {
                                Switch(
                                    checked = showRemaining,
                                    onCheckedChange = { showRemaining = it }
                                )
                            },
                            content = {
                                Text(
                                    text = "Show remaining",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        )
                    }
                }

                // Section 2: Typography
                Column {
                    SectionHeader("Typography")
                    Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                        // 2a. Font Picker (2x3 Expressive Specimen Tile Grid)
                        ListItem(
                            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 3),
                            colors = segmentedColors,
                            content = {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = "Font",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    val tileShapes = ToggleButtonShapes(
                                        shape = RoundedCornerShape(16.dp),
                                        pressedShape = RoundedCornerShape(10.dp),
                                        checkedShape = RoundedCornerShape(24.dp)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        WidgetFont.entries.chunked(3).forEach { rowFonts ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                rowFonts.forEach { font ->
                                                    val selected = widgetFont == font
                                                    FilledTonalToggleButton(
                                                        checked = selected,
                                                        onCheckedChange = { if (it) widgetFont = font },
                                                        shapes = tileShapes,
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text(
                                                            text = font.label,
                                                            fontFamily = fontFamilies.getValue(font),
                                                            fontSize = 15.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            maxLines = 1,
                                                            softWrap = false
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        )

                        // 2b. Auto-Scale Fill Slider (M3 1.5.0 SliderState API)
                        ListItem(
                            shapes = ListItemDefaults.segmentedShapes(index = 1, count = 3),
                            colors = segmentedColors,
                            content = {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Text fill",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        ValuePill("$textFillPercent%")
                                    }
                                    Slider(
                                        state = sizeSliderState,
                                        onValueChange = {
                                            sizeSliderState.value = it
                                            textFillPercent = it.roundToInt()
                                        }
                                    )
                                }
                            }
                        )

                        // 2c. Text Color (Compact Connected FilledTonalToggleButtons with Swatches)
                        ListItem(
                            shapes = ListItemDefaults.segmentedShapes(index = 2, count = 3),
                            colors = segmentedColors,
                            trailingContent = {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                                ) {
                                    FilledTonalToggleButton(
                                        checked = textTone == TextTone.WHITE,
                                        onCheckedChange = { if (it) textTone = TextTone.WHITE },
                                        shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        Text("White", maxLines = 1)
                                    }
                                    FilledTonalToggleButton(
                                        checked = textTone == TextTone.BLACK,
                                        onCheckedChange = { if (it) textTone = TextTone.BLACK },
                                        shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        Text("Black", maxLines = 1)
                                    }
                                }
                            },
                            content = {
                                Text(
                                    text = "Text color",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        )
                    }
                }

                // Section 3: Background
                Column {
                    SectionHeader("Background")
                    val bgItemCount = if (isSemiTransparent) 3 else 1
                    Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                        // 3a. Transparent vs Tinted Switch
                        ListItem(
                            onClick = { isSemiTransparent = !isSemiTransparent },
                            shapes = ListItemDefaults.segmentedShapes(index = 0, count = bgItemCount),
                            colors = segmentedColors,
                            trailingContent = {
                                Switch(
                                    checked = isSemiTransparent,
                                    onCheckedChange = { isSemiTransparent = it }
                                )
                            },
                            content = {
                                Text(
                                    text = "Tinted background",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        )

                        AnimatedVisibility(
                            visible = isSemiTransparent,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                                // 3b. Dynamic Wallpaper Tint Swatches
                                val scheme = MaterialTheme.colorScheme
                                val tintRoles = listOf(
                                    Triple(BgTintRole.PRIMARY, "Primary", scheme.primaryContainer),
                                    Triple(BgTintRole.SECONDARY, "Secondary", scheme.secondaryContainer),
                                    Triple(BgTintRole.TERTIARY, "Tertiary", scheme.tertiaryContainer)
                                )
                                ListItem(
                                    shapes = ListItemDefaults.segmentedShapes(index = 1, count = 3),
                                    colors = segmentedColors,
                                    content = {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = "Wallpaper tint",
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                                            ) {
                                                tintRoles.forEachIndexed { index, (role, label, swatch) ->
                                                    val shapes = when (index) {
                                                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                                        tintRoles.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                                    }
                                                    ToggleButton(
                                                        checked = bgTintRole == role,
                                                        onCheckedChange = { if (it) bgTintRole = role },
                                                        shapes = shapes,
                                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        ColorDot(
                                                            color = swatch,
                                                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                                                            sizeDp = 11
                                                        )
                                                        Spacer(Modifier.width(5.dp))
                                                        Text(
                                                            text = label,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            maxLines = 1,
                                                            softWrap = false
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                )

                                // 3c. Opacity Slider (M3 1.5.0 SliderState API)
                                ListItem(
                                    shapes = ListItemDefaults.segmentedShapes(index = 2, count = 3),
                                    colors = segmentedColors,
                                    content = {
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Opacity",
                                                    style = MaterialTheme.typography.titleSmall
                                                )
                                                ValuePill("$opacityPercent%")
                                            }
                                            Slider(
                                                state = opacitySliderState,
                                                onValueChange = {
                                                    opacitySliderState.value = it
                                                    opacityPercent = it.roundToInt()
                                                }
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showDatePicker) {
        val initialDateYear = if (trackingMode == TrackingMode.MILESTONE) {
            targetYear.coerceIn(currentYear, currentYear + 20)
        } else {
            currentYear
        }
        val initialMillis = remember(initialDateYear, month, clampedDay) {
            LocalDate.of(initialDateYear, month, clampedDay)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        }
        val yearRange = if (trackingMode == TrackingMode.MILESTONE) {
            currentYear..(currentYear + 20)
        } else {
            currentYear..currentYear
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            yearRange = yearRange
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                Button(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            if (trackingMode == TrackingMode.MILESTONE) {
                                targetYear = picked.year
                            }
                            month = picked.monthValue
                            day = picked.dayOfMonth
                        }
                        showDatePicker = false
                    },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text("Done")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker = false },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text(
                        text = if (trackingMode == TrackingMode.ANNUAL) {
                            "Pick month & day"
                        } else {
                            "Pick target date"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp)
                    )
                }
            )
        }
    }
}

@Composable
private fun LiveWidgetPreview(
    previewText: String,
    textTone: TextTone,
    textColor: Color,
    bgColor: Color,
    isSemiTransparent: Boolean,
    opacityPercent: Int,
    textFillPercent: Int,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier
) {
    val pillBg by animateColorAsState(
        targetValue = if (isSemiTransparent && opacityPercent > 0) {
            bgColor.copy(alpha = opacityPercent / 100f)
        } else {
            Color.Transparent
        },
        label = "pillBg"
    )

    val previewSp = (16f + (textFillPercent - 40) * 0.42f).sp
    val shadowColor = if (textTone == TextTone.WHITE) Color(0x88000000) else Color(0x55FFFFFF)

    Box(
        modifier = modifier
            .height(84.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(pillBg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = previewText,
            color = textColor,
            fontSize = previewSp,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            style = TextStyle(
                shadow = Shadow(
                    color = shadowColor,
                    offset = Offset(0f, 2f),
                    blurRadius = 6f
                )
            )
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLargeEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 12.dp, bottom = 6.dp)
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ValuePill(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = CircleShape
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMediumEmphasized,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun ColorDot(
    color: Color,
    borderColor: Color,
    sizeDp: Int = 12
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, borderColor, CircleShape)
    )
}
