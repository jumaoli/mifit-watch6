package io.github.jumaoli.mifitwatch6.ui

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/** 语言设置：system / zh / en，切换后重建 Activity 生效。 */
object Lang {
    private const val PREFS = "ui"
    private const val KEY = "lang"

    fun get(ctx: Context): String =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "system") ?: "system"

    fun set(ctx: Context, value: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, value).apply()
    }

    fun wrap(base: Context): Context {
        val v = get(base)
        if (v == "system") return base
        val locale = if (v == "en") Locale.ENGLISH else Locale.SIMPLIFIED_CHINESE
        Locale.setDefault(locale)
        val cfg = Configuration(base.resources.configuration)
        cfg.setLocale(locale)
        return base.createConfigurationContext(cfg)
    }
}
