package com.gabrielifrim.hora.core.ui.theme

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Fond des widgets. Il dépend du fond d'écran, donc du téléphone : rangé dans les
 * préférences et non en base, pour qu'une restauration ne l'impose pas à un autre appareil.
 * Stocké par nom.
 */
enum class WidgetLook {
    /** Voile sombre translucide, texte blanc : le fond d'écran transparaît, comme les dossiers HyperOS. */
    GLASS,

    /** Tons tirés du fond d'écran par Android (12 et plus) ; la palette de l'app avant. */
    WALLPAPER,

    /** La palette de l'app, opaque. */
    PALETTE,
    ;

    companion object {
        private const val PREFS = "widgets"
        private const val KEY = "look"

        private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        fun read(context: Context): WidgetLook =
            prefs(context).getString(KEY, null)?.let { name -> entries.firstOrNull { it.name == name } } ?: GLASS

        fun write(context: Context, look: WidgetLook) = prefs(context).edit().putString(KEY, look.name).apply()

        /** Chaque changement de choix, pour redessiner les widgets. */
        fun changes(context: Context): Flow<WidgetLook> = callbackFlow {
            val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key -> if (key == KEY) trySend(read(context)) }
            prefs(context).registerOnSharedPreferenceChangeListener(listener)
            awaitClose { prefs(context).unregisterOnSharedPreferenceChangeListener(listener) }
        }

        /**
         * Couleurs du widget pour ce choix. L'alpha de [HoraColors.background] est l'opacité du
         * fond : seul le verre est translucide. Le verre prend les repères d'agenda de Nocturne,
         * faits pour un fond sombre ; les autres choix gardent ceux de la palette.
         */
        fun colors(context: Context, look: WidgetLook, palette: HoraColors): HoraColors = when (look) {
            GLASS -> HoraPalettes.Nocturne.copy(
                // 38 % de noir : le texte blanc reste lisible sur un fond d'écran clair.
                background = Color(0x610A0C10),
                ink = Color.White,
                ink2 = Color.White.copy(alpha = 0.78f),
                rule = Color.White.copy(alpha = 0.22f),
                accent = Color.White,
            )
            WALLPAPER -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) wallpaper(context, palette) else palette
            PALETTE -> palette
        }

        // Tons extrêmes des palettes neutres d'Android : l'écart 50 / 900 dépasse 7:1 quel que soit le fond d'écran.
        @androidx.annotation.RequiresApi(Build.VERSION_CODES.S)
        private fun wallpaper(context: Context, palette: HoraColors): HoraColors {
            fun c(id: Int) = Color(context.getColor(id))
            return if (palette.isDark) palette.copy(
                background = c(android.R.color.system_neutral1_900),
                ink = c(android.R.color.system_neutral1_50),
                ink2 = c(android.R.color.system_neutral2_200),
                rule = c(android.R.color.system_neutral2_700),
                accent = c(android.R.color.system_accent1_200),
            ) else palette.copy(
                background = c(android.R.color.system_neutral1_50),
                ink = c(android.R.color.system_neutral1_900),
                ink2 = c(android.R.color.system_neutral2_700),
                rule = c(android.R.color.system_neutral2_200),
                accent = c(android.R.color.system_accent1_600),
            )
        }
    }
}
