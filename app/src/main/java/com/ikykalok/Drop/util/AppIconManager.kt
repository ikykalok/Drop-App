package com.ikykalok.Drop.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.ikykalok.Drop.R

@Immutable
data class AppIconOption(
    val id: String,
    val name: String,
    val subtitle: String,
    val aliasClassName: String,
    @param:DrawableRes val previewRes: Int
)

object AppIconCatalog {
    const val DEFAULT_ID = "default"

    val all: List<AppIconOption> = listOf(
        AppIconOption(
            id = DEFAULT_ID,
            name = "Default Icon",
            subtitle = "The standard Drop icon",
            aliasClassName = "com.ikykalok.Drop.LauncherDefault",
            previewRes = R.drawable.ic_drop_logo
        ),
        AppIconOption(
            id = "billie_eilish",
            name = "Billie Eilish",
            subtitle = "Playful coquette bow icon",
            aliasClassName = "com.ikykalok.Drop.LauncherBillieEilish",
            previewRes = R.drawable.icon_preview_billie_eilish
        ),
        AppIconOption(
            id = "sabrina_blue",
            name = "Sabrina Blue",
            subtitle = "Classic espresso studio portrait",
            aliasClassName = "com.ikykalok.Drop.LauncherSabrinaBlue",
            previewRes = R.drawable.icon_preview_sabrina_blue
        ),
        AppIconOption(
            id = "sabrina_night",
            name = "Sabrina Night",
            subtitle = "Playful late-night stage portrait",
            aliasClassName = "com.ikykalok.Drop.LauncherSabrinaNight",
            previewRes = R.drawable.icon_preview_sabrina_night
        ),
        AppIconOption(
            id = "sadie_sink",
            name = "Sadie Sink",
            subtitle = "Red carpet candid smile icon",
            aliasClassName = "com.ikykalok.Drop.LauncherSadieSink",
            previewRes = R.drawable.icon_preview_sadie_sink
        ),
        AppIconOption(
            id = "spiral_cat",
            name = "Spiral Cat",
            subtitle = "Hypnotic optical illusion cat",
            aliasClassName = "com.ikykalok.Drop.LauncherSpiralCat",
            previewRes = R.drawable.icon_preview_spiral_cat
        ),
        AppIconOption(
            id = "pop_marilyn",
            name = "Pop Art Marilyn",
            subtitle = "Vibrant pink & cobalt retro print",
            aliasClassName = "com.ikykalok.Drop.LauncherPopMarilyn",
            previewRes = R.drawable.icon_preview_pop_marilyn
        ),
        AppIconOption(
            id = "studio_noir",
            name = "Studio Noir",
            subtitle = "Moody editorial gallery portrait",
            aliasClassName = "com.ikykalok.Drop.LauncherStudioNoir",
            previewRes = R.drawable.icon_preview_studio_noir
        ),
        AppIconOption(
            id = "starlight_smile",
            name = "Starlight Smile",
            subtitle = "Warm bokeh evening portrait",
            aliasClassName = "com.ikykalok.Drop.LauncherStarlightSmile",
            previewRes = R.drawable.icon_preview_starlight_smile
        ),
        AppIconOption(
            id = "crimson_bridal",
            name = "Crimson Bridal",
            subtitle = "Royal red & gold traditional look",
            aliasClassName = "com.ikykalok.Drop.LauncherCrimsonBridal",
            previewRes = R.drawable.icon_preview_crimson_bridal
        ),
        AppIconOption(
            id = "golden_lounge",
            name = "Golden Lounge",
            subtitle = "Warm ivory & woven amber aesthetic",
            aliasClassName = "com.ikykalok.Drop.LauncherGoldenLounge",
            previewRes = R.drawable.icon_preview_golden_lounge
        ),
        AppIconOption(
            id = "amber_glow",
            name = "Amber Glow",
            subtitle = "Soft tungsten studio portrait",
            aliasClassName = "com.ikykalok.Drop.LauncherAmberGlow",
            previewRes = R.drawable.icon_preview_amber_glow
        ),
        AppIconOption(
            id = "coastal_sun",
            name = "Coastal Sun",
            subtitle = "Golden hour cliffside portrait",
            aliasClassName = "com.ikykalok.Drop.LauncherCoastalSun",
            previewRes = R.drawable.icon_preview_coastal_sun
        ),
        AppIconOption(
            id = "mint_shades",
            name = "Mint Shades",
            subtitle = "Retro tinted shades studio look",
            aliasClassName = "com.ikykalok.Drop.LauncherMintShades",
            previewRes = R.drawable.icon_preview_mint_shades
        )
    )

    fun findById(id: String): AppIconOption =
        all.firstOrNull { it.id == id } ?: all.first()
}

object AppIconManager {

    /**
     * Switches the active launcher `<activity-alias>` safely.
     * Enables the target alias FIRST before disabling all others so the app
     * is never left without an enabled launcher entry.
     */
    fun applyIcon(context: Context, iconId: String): AppIconOption {
        val target = AppIconCatalog.findById(iconId)
        val pm = context.packageManager
        val pkgName = context.packageName

        // 1. Enable target first
        runCatching {
            val targetComponent = ComponentName(pkgName, target.aliasClassName)
            if (pm.getComponentEnabledSetting(targetComponent) != PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                pm.setComponentEnabledSetting(
                    targetComponent,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP
                )
            }
        }

        // 2. Disable all other aliases
        for (option in AppIconCatalog.all) {
            if (option.id == target.id) continue
            runCatching {
                val component = ComponentName(pkgName, option.aliasClassName)
                if (pm.getComponentEnabledSetting(component) != PackageManager.COMPONENT_ENABLED_STATE_DISABLED) {
                    pm.setComponentEnabledSetting(
                        component,
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP
                    )
                }
            }
        }

        return target
    }
}
