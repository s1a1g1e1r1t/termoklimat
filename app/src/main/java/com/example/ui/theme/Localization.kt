package com.example.ui.theme

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.example.data.model.AppLanguage
import com.example.data.model.UiText
import java.util.Locale

val LocalAppResources = staticCompositionLocalOf<Resources> {
    error("LocalAppResources not provided")
}

val LocalAppLocale = staticCompositionLocalOf<Locale> {
    Locale.getDefault()
}

@Composable
fun rememberLocalizedResources(language: AppLanguage): Pair<Resources, Locale> {
    val context = LocalContext.current
    val locale = remember(language) { language.resolveLocale() }
    val resources = remember(context, locale) {
        createLocalizedResources(context, locale)
    }
    return resources to locale
}

private fun createLocalizedResources(context: Context, locale: Locale): Resources {
    val config = Configuration(context.resources.configuration)
    config.setLocale(locale)
    return context.createConfigurationContext(config).resources
}

@Composable
fun appString(@StringRes id: Int, vararg formatArgs: Any): String {
    val resources = LocalAppResources.current
    return if (formatArgs.isEmpty()) {
        resources.getString(id)
    } else {
        resources.getString(id, *formatArgs)
    }
}

fun UiText.asString(resources: Resources): String = when (this) {
    is UiText.Dynamic -> value
    is UiText.Res -> if (args.isEmpty()) {
        resources.getString(resId)
    } else {
        resources.getString(resId, *args.toTypedArray())
    }
}
