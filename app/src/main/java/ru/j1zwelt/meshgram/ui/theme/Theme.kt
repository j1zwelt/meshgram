package ru.j1zwelt.meshgram.ui.theme

import android.annotation.SuppressLint
import android.app.LocaleManager
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@SuppressLint("LocalContextConfigurationRead")
@Composable
fun MeshgramTheme(
    darkTheme: Int,
    languageCode: Int,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val isDark = when (darkTheme) {
        2 -> true
        1 -> false
        else -> isSystemInDarkTheme()
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        isDark -> DarkColorScheme
        else -> LightColorScheme
    }

    val languageTag: String? = when (languageCode) {
        2 -> "ru"
        1 -> "en"
        else -> null
    }

    val context = LocalContext.current

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        LaunchedEffect(languageTag) {
            val localeManager = context.getSystemService(LocaleManager::class.java)
            val currentTags = localeManager?.applicationLocales?.toLanguageTags() ?: ""
            val targetTags = languageTag ?: ""

            if (currentTags != targetTags) {
                localeManager?.applicationLocales = if (languageTag != null) {
                    LocaleList.forLanguageTags(languageTag)
                } else {
                    LocaleList.getEmptyLocaleList()
                }
            }
        }
    }

    val localizedContext = remember(languageTag, context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context
        } else {
            val locale = if (languageTag != null) {
                Locale.forLanguageTag(languageTag)
            } else {
                Resources.getSystem().configuration.locales[0]
            }
            Locale.setDefault(locale)
            val config = Configuration(context.resources.configuration).apply {
                setLocale(locale)
            }
            context.createConfigurationContext(config)
        }
    }

    CompositionLocalProvider(LocalContext provides localizedContext) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}