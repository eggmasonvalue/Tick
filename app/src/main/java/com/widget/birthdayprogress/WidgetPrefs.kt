package com.widget.birthdayprogress

import android.content.Context
import java.time.LocalDate

enum class TrackingMode {
    ANNUAL,
    MILESTONE
}

enum class TextTone {
    WHITE,
    BLACK
}

enum class BgTintRole {
    PRIMARY,
    SECONDARY,
    TERTIARY
}

enum class WidgetFont(val label: String) {
    SYSTEM("System"),
    PIXEL("Pixel"),
    MONO("Mono"),
    SERIF("Serif"),
    TALL("Tall"),
    ROUNDED("Rounded")
}

data class WidgetConfig(
    val trackingMode: TrackingMode = TrackingMode.ANNUAL,
    val targetYear: Int = LocalDate.now().year,
    val month: Int = LocalDate.now().monthValue,
    val day: Int = LocalDate.now().dayOfMonth,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val showRemaining: Boolean = false,
    val textTone: TextTone = TextTone.WHITE,
    val widgetFont: WidgetFont = WidgetFont.SYSTEM,
    val textFillPercent: Int = 70,
    val isSemiTransparent: Boolean = false,
    val opacityPercent: Int = 30,
    val bgTintRole: BgTintRole = BgTintRole.PRIMARY
)

object WidgetPrefs {
    private const val PREFS_NAME = "birthday_widget_prefs"

    private fun key(widgetId: Int, field: String) = "w_${widgetId}_$field"

    fun save(context: Context, widgetId: Int, config: WidgetConfig) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(key(widgetId, "mode"), config.trackingMode.name)
            .putInt(key(widgetId, "year"), config.targetYear)
            .putInt(key(widgetId, "month"), config.month)
            .putInt(key(widgetId, "day"), config.day)
            .putLong(key(widgetId, "created"), config.createdAtMillis)
            .putBoolean(key(widgetId, "remaining"), config.showRemaining)
            .putString(key(widgetId, "textTone"), config.textTone.name)
            .putString(key(widgetId, "font"), config.widgetFont.name)
            .putInt(key(widgetId, "fill"), config.textFillPercent)
            .putBoolean(key(widgetId, "semi"), config.isSemiTransparent)
            .putInt(key(widgetId, "opacity"), config.opacityPercent)
            .putString(key(widgetId, "bgTint"), config.bgTintRole.name)
            .apply()
    }

    fun load(context: Context, widgetId: Int): WidgetConfig {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = LocalDate.now()
        val mode = runCatching {
            TrackingMode.valueOf(prefs.getString(key(widgetId, "mode"), TrackingMode.ANNUAL.name)!!)
        }.getOrDefault(TrackingMode.ANNUAL)
        val textTone = runCatching {
            TextTone.valueOf(prefs.getString(key(widgetId, "textTone"), TextTone.WHITE.name)!!)
        }.getOrDefault(TextTone.WHITE)
        val font = runCatching {
            WidgetFont.valueOf(prefs.getString(key(widgetId, "font"), WidgetFont.SYSTEM.name)!!)
        }.getOrDefault(WidgetFont.SYSTEM)
        val bgTint = runCatching {
            BgTintRole.valueOf(prefs.getString(key(widgetId, "bgTint"), BgTintRole.PRIMARY.name)!!)
        }.getOrDefault(BgTintRole.PRIMARY)

        return WidgetConfig(
            trackingMode = mode,
            targetYear = prefs.getInt(key(widgetId, "year"), today.year),
            month = prefs.getInt(key(widgetId, "month"), today.monthValue),
            day = prefs.getInt(key(widgetId, "day"), today.dayOfMonth),
            createdAtMillis = prefs.getLong(key(widgetId, "created"), System.currentTimeMillis()),
            showRemaining = prefs.getBoolean(key(widgetId, "remaining"), false),
            textTone = textTone,
            widgetFont = font,
            textFillPercent = prefs.getInt(key(widgetId, "fill"), 70),
            isSemiTransparent = prefs.getBoolean(key(widgetId, "semi"), false),
            opacityPercent = prefs.getInt(key(widgetId, "opacity"), 30),
            bgTintRole = bgTint
        )
    }

    fun delete(context: Context, widgetId: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .remove(key(widgetId, "mode"))
            .remove(key(widgetId, "year"))
            .remove(key(widgetId, "month"))
            .remove(key(widgetId, "day"))
            .remove(key(widgetId, "created"))
            .remove(key(widgetId, "remaining"))
            .remove(key(widgetId, "textTone"))
            .remove(key(widgetId, "font"))
            .remove(key(widgetId, "fill"))
            .remove(key(widgetId, "semi"))
            .remove(key(widgetId, "opacity"))
            .remove(key(widgetId, "bgTint"))
            .apply()
    }
}
