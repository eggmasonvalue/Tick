package com.widget.birthdayprogress

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.res.ResourcesCompat

class BirthdayWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        updateAppWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            WidgetPrefs.delete(context, appWidgetId)
        }
    }

    companion object {
        fun resolveTypeface(context: Context, font: WidgetFont): Typeface {
            return when (font) {
                WidgetFont.SYSTEM -> {
                    val id = context.resources.getIdentifier("config_headlineFontFamily", "string", "android")
                    val name = if (id != 0) context.resources.getString(id) else "google-sans"
                    Typeface.create(name.ifBlank { "sans-serif-medium" }, Typeface.NORMAL)
                }
                WidgetFont.PIXEL -> ResourcesCompat.getFont(context, R.font.font_pixel) ?: Typeface.MONOSPACE
                WidgetFont.MONO -> ResourcesCompat.getFont(context, R.font.font_mono) ?: Typeface.MONOSPACE
                WidgetFont.SERIF -> ResourcesCompat.getFont(context, R.font.font_serif) ?: Typeface.SERIF
                WidgetFont.TALL -> ResourcesCompat.getFont(context, R.font.font_tall) ?: Typeface.DEFAULT_BOLD
                WidgetFont.ROUNDED -> ResourcesCompat.getFont(context, R.font.font_rounded) ?: Typeface.SANS_SERIF
            }
        }

        fun resolveColors(context: Context, config: WidgetConfig): Pair<Int, Int> {
            val textColor = when (config.textTone) {
                TextTone.WHITE -> Color.WHITE
                TextTone.BLACK -> Color.BLACK
            }

            if (!config.isSemiTransparent) {
                return textColor to Color.TRANSPARENT
            }

            val isNight = (context.resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
            val scheme = if (isNight) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }

            val bgColor = when (config.bgTintRole) {
                BgTintRole.PRIMARY -> scheme.primaryContainer.toArgb()
                BgTintRole.SECONDARY -> scheme.secondaryContainer.toArgb()
                BgTintRole.TERTIARY -> scheme.tertiaryContainer.toArgb()
            }

            return textColor to bgColor
        }

        private fun renderTextBitmap(
            context: Context,
            text: String,
            typeface: Typeface,
            textColor: Int,
            widthPx: Int,
            heightPx: Int,
            fillPercent: Int
        ): Bitmap {
            val safeW = widthPx.coerceIn(120, 1400)
            val safeH = heightPx.coerceIn(60, 800)
            val bitmap = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val fill = fillPercent.coerceIn(35, 95) / 100f
            val targetW = safeW * fill
            val targetH = safeH * fill

            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.typeface = typeface
                color = textColor
                textAlign = Paint.Align.CENTER
                setShadowLayer(
                    safeH * 0.04f,
                    0f,
                    safeH * 0.015f,
                    if (textColor == Color.WHITE) 0x88000000.toInt() else 0x55FFFFFF
                )
            }

            // Measure at reference size 100f and scale to fit targetW x targetH
            val refSize = 100f
            paint.textSize = refSize
            val bounds = Rect()
            paint.getTextBounds(text, 0, text.length, bounds)
            val measuredW = bounds.width().coerceAtLeast(1).toFloat()
            val measuredH = bounds.height().coerceAtLeast(1).toFloat()

            val scale = minOf(targetW / measuredW, targetH / measuredH)
            paint.textSize = (refSize * scale).coerceAtLeast(16f)
            paint.getTextBounds(text, 0, text.length, bounds)

            val cx = safeW / 2f
            val cy = safeH / 2f - bounds.exactCenterY()
            canvas.drawText(text, cx, cy, paint)

            return bitmap
        }

        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val config = WidgetPrefs.load(context, appWidgetId)
            val text = YearProgressCalculator.formatPercentage(config)
            val (textColor, bgColor) = resolveColors(context, config)
            val typeface = resolveTypeface(context, config.widgetFont)

            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val minWidthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 220).coerceAtLeast(60)
            val minHeightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 64).coerceAtLeast(40)
            val dm = context.resources.displayMetrics
            val widthPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, minWidthDp.toFloat(), dm).toInt()
            val heightPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, minHeightDp.toFloat(), dm).toInt()

            val textBitmap = renderTextBitmap(
                context = context,
                text = text,
                typeface = typeface,
                textColor = textColor,
                widthPx = widthPx,
                heightPx = heightPx,
                fillPercent = config.textFillPercent
            )

            val views = RemoteViews(context.packageName, R.layout.widget_birthday)
            views.setImageViewBitmap(R.id.widget_text_img, textBitmap)

            if (config.isSemiTransparent && config.opacityPercent > 0) {
                val alpha = ((config.opacityPercent.coerceIn(0, 100) / 100f) * 255f).toInt()
                views.setViewVisibility(R.id.widget_bg, View.VISIBLE)
                views.setInt(R.id.widget_bg, "setColorFilter", bgColor)
                views.setInt(R.id.widget_bg, "setImageAlpha", alpha)
            } else {
                views.setViewVisibility(R.id.widget_bg, View.GONE)
            }

            // Tap widget to refresh immediately
            val refreshIntent = Intent(context, BirthdayWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, intArrayOf(appWidgetId))
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                appWidgetId,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
