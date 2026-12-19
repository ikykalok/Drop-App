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
            id = "custom_01",
            name = "Scandinavian Sun",
            subtitle = "Golden sun & migrating birds over Nordic hills",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom01",
            previewRes = R.drawable.icon_preview_custom_01
        ),
        AppIconOption(
            id = "custom_02",
            name = "Classical Vault",
            subtitle = "Baroque ceiling fresco painting by Adrianna Geo",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom02",
            previewRes = R.drawable.icon_preview_custom_02
        ),
        AppIconOption(
            id = "custom_03",
            name = "Botanical Tapestry",
            subtitle = "Vintage William Morris floral vine pattern",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom03",
            previewRes = R.drawable.icon_preview_custom_03
        ),
        AppIconOption(
            id = "custom_04",
            name = "Alpine Valley",
            subtitle = "Pastoral mountain landscape oil painting",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom04",
            previewRes = R.drawable.icon_preview_custom_04
        ),
        AppIconOption(
            id = "custom_05",
            name = "Sakura Panels",
            subtitle = "Watercolor cherry blossom branch on four panels",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom05",
            previewRes = R.drawable.icon_preview_custom_05
        ),
        AppIconOption(
            id = "custom_06",
            name = "Solar Triumph",
            subtitle = "Vibrant expressionist silhouette against fiery sky",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom06",
            previewRes = R.drawable.icon_preview_custom_06
        ),
        AppIconOption(
            id = "custom_07",
            name = "Horizon Pair",
            subtitle = "Two figures watching endless ocean waves",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom07",
            previewRes = R.drawable.icon_preview_custom_07
        ),
        AppIconOption(
            id = "custom_08",
            name = "Paper Boat",
            subtitle = "Origami paper boat drifting on calm sea",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom08",
            previewRes = R.drawable.icon_preview_custom_08
        ),
        AppIconOption(
            id = "custom_09",
            name = "Skyline Wheel",
            subtitle = "Misty coastal Ferris wheel above city roofs",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom09",
            previewRes = R.drawable.icon_preview_custom_09
        ),
        AppIconOption(
            id = "custom_10",
            name = "Guiding Light",
            subtitle = "Glowing figure in a warm cinematic crowd",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom10",
            previewRes = R.drawable.icon_preview_custom_10
        ),
        AppIconOption(
            id = "custom_11",
            name = "Cloud Peek",
            subtitle = "Surreal eye peering through painted clouds",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom11",
            previewRes = R.drawable.icon_preview_custom_11
        ),
        AppIconOption(
            id = "custom_12",
            name = "Bound Sketch",
            subtitle = "Chained hands sketching beside a red pawn",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom12",
            previewRes = R.drawable.icon_preview_custom_12
        ),
        AppIconOption(
            id = "custom_13",
            name = "Autumn Path",
            subtitle = "Abstract ink-lined forest trail at dusk",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom13",
            previewRes = R.drawable.icon_preview_custom_13
        ),
        AppIconOption(
            id = "custom_14",
            name = "Cloud Stairway",
            subtitle = "Winding golden path ascending through blue clouds",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom14",
            previewRes = R.drawable.icon_preview_custom_14
        ),
        AppIconOption(
            id = "custom_15",
            name = "Sunset Window",
            subtitle = "Warm minimal sketch gazing at the setting sun",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom15",
            previewRes = R.drawable.icon_preview_custom_15
        ),
        AppIconOption(
            id = "custom_16",
            name = "Cloud Dreamer",
            subtitle = "Boy sitting on a plank above cumulus clouds",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom16",
            previewRes = R.drawable.icon_preview_custom_16
        ),
        AppIconOption(
            id = "custom_17",
            name = "Misty Lighthouse",
            subtitle = "Muted indigo watercolor coastal lighthouse",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom17",
            previewRes = R.drawable.icon_preview_custom_17
        ),
        AppIconOption(
            id = "custom_18",
            name = "Minimalist Villa",
            subtitle = "Clean architectural ink & watercolor home",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom18",
            previewRes = R.drawable.icon_preview_custom_18
        ),
        AppIconOption(
            id = "custom_19",
            name = "Cloud Carousel",
            subtitle = "Dreamy Ferris wheel peeking from white clouds",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom19",
            previewRes = R.drawable.icon_preview_custom_19
        ),
        AppIconOption(
            id = "custom_20",
            name = "Confetti Meadow",
            subtitle = "Snowy hills dotted with pastel balloons",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom20",
            previewRes = R.drawable.icon_preview_custom_20
        ),
        AppIconOption(
            id = "custom_21",
            name = "Blossom Horizon",
            subtitle = "Teal and slate colorblock under cherry blossoms",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom21",
            previewRes = R.drawable.icon_preview_custom_21
        ),
        AppIconOption(
            id = "custom_22",
            name = "Shadow Flight",
            subtitle = "Floral window framed by flying bird shadows",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom22",
            previewRes = R.drawable.icon_preview_custom_22
        ),
        AppIconOption(
            id = "custom_23",
            name = "Leafy Cloud",
            subtitle = "Fresh green branch crossing a fluffy white cloud",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom23",
            previewRes = R.drawable.icon_preview_custom_23
        ),
        AppIconOption(
            id = "custom_24",
            name = "Starry Sunflower",
            subtitle = "Swirling cobalt night sky & lone sunflower",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom24",
            previewRes = R.drawable.icon_preview_custom_24
        ),
        AppIconOption(
            id = "custom_25",
            name = "Cosmic Drift",
            subtitle = "Astronaut floating inside a turquoise vortex",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom25",
            previewRes = R.drawable.icon_preview_custom_25
        ),
        AppIconOption(
            id = "custom_26",
            name = "Sage Flock",
            subtitle = "Minimalist birds gliding across a sage moon",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom26",
            previewRes = R.drawable.icon_preview_custom_26
        ),
        AppIconOption(
            id = "custom_27",
            name = "Golden Canopy",
            subtitle = "Autumn branches against crisp sky panels",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom27",
            previewRes = R.drawable.icon_preview_custom_27
        ),
        AppIconOption(
            id = "custom_28",
            name = "Window Cat",
            subtitle = "Blue silhouette of a cat on a sunlit sill",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom28",
            previewRes = R.drawable.icon_preview_custom_28
        ),
        AppIconOption(
            id = "custom_29",
            name = "Bunny Collage",
            subtitle = "Playful rabbit peeking over painted squares",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom29",
            previewRes = R.drawable.icon_preview_custom_29
        ),
        AppIconOption(
            id = "custom_30",
            name = "Azure Flock",
            subtitle = "White birds soaring across watercolor sky",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom30",
            previewRes = R.drawable.icon_preview_custom_30
        ),
        AppIconOption(
            id = "custom_31",
            name = "Paper Ridge",
            subtitle = "Lone climber ascending a torn paper ridge",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom31",
            previewRes = R.drawable.icon_preview_custom_31
        ),
        AppIconOption(
            id = "custom_32",
            name = "Cobalt Tree",
            subtitle = "Delicate tree silhouette under bright blue sky",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom32",
            previewRes = R.drawable.icon_preview_custom_32
        ),
        AppIconOption(
            id = "custom_33",
            name = "Frayed Cord",
            subtitle = "Minimalist monochrome tension & rope art",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom33",
            previewRes = R.drawable.icon_preview_custom_33
        ),
        AppIconOption(
            id = "custom_34",
            name = "Flower Box",
            subtitle = "Blue butterfly above a blooming windowsill",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom34",
            previewRes = R.drawable.icon_preview_custom_34
        ),
        AppIconOption(
            id = "custom_35",
            name = "Indigo Moon",
            subtitle = "Bare winter branches across a midnight moon",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom35",
            previewRes = R.drawable.icon_preview_custom_35
        ),
        AppIconOption(
            id = "custom_36",
            name = "Spring Canopy",
            subtitle = "Sunlit white blossoms against deep blue sky",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom36",
            previewRes = R.drawable.icon_preview_custom_36
        ),
        AppIconOption(
            id = "custom_37",
            name = "Santorini Frame",
            subtitle = "Sun-drenched whitewashed window & bougainvillea",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom37",
            previewRes = R.drawable.icon_preview_custom_37
        ),
        AppIconOption(
            id = "custom_38",
            name = "Cliffside Beacon",
            subtitle = "Anime-style lighthouse overlooking azure sea",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom38",
            previewRes = R.drawable.icon_preview_custom_38
        ),
        AppIconOption(
            id = "custom_39",
            name = "Pine Flock",
            subtitle = "Birds circling high above deep blue pines",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom39",
            previewRes = R.drawable.icon_preview_custom_39
        ),
        AppIconOption(
            id = "custom_40",
            name = "Double Thumbs",
            subtitle = "Playful line-art hands rising from waves",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom40",
            previewRes = R.drawable.icon_preview_custom_40
        ),
        AppIconOption(
            id = "custom_41",
            name = "Azure Shutters",
            subtitle = "Classic blue wooden shutters framed by blossoms",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom41",
            previewRes = R.drawable.icon_preview_custom_41
        ),
        AppIconOption(
            id = "custom_42",
            name = "Park Bench",
            subtitle = "Soft watercolor trees & quiet wooden bench",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom42",
            previewRes = R.drawable.icon_preview_custom_42
        ),
        AppIconOption(
            id = "custom_43",
            name = "Crescent Cloud",
            subtitle = "Golden cloud & tiny crescent moon through leaves",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom43",
            previewRes = R.drawable.icon_preview_custom_43
        ),
        AppIconOption(
            id = "custom_44",
            name = "Yellow Ledge",
            subtitle = "Solitary figure perched on a sun-baked wall",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom44",
            previewRes = R.drawable.icon_preview_custom_44
        ),
        AppIconOption(
            id = "custom_45",
            name = "Electric Tide",
            subtitle = "Swirling cobalt brushstrokes & silhouette",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom45",
            previewRes = R.drawable.icon_preview_custom_45
        ),
        AppIconOption(
            id = "custom_46",
            name = "Sunflower Gold",
            subtitle = "Silhouetted sunflower & birds on amber gold",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom46",
            previewRes = R.drawable.icon_preview_custom_46
        ),
        AppIconOption(
            id = "custom_47",
            name = "Winged Freedom",
            subtitle = "Arms outstretched to birds in painted clouds",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom47",
            previewRes = R.drawable.icon_preview_custom_47
        ),
        AppIconOption(
            id = "custom_48",
            name = "Ocean Window",
            subtitle = "Surreal floating window above stormy waves",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom48",
            previewRes = R.drawable.icon_preview_custom_48
        ),
        AppIconOption(
            id = "custom_49",
            name = "Songbird Study",
            subtitle = "Vintage ornithology illustration of songbirds",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom49",
            previewRes = R.drawable.icon_preview_custom_49
        ),
        AppIconOption(
            id = "custom_50",
            name = "Flame Mind",
            subtitle = "Surrealist rooftop figure with blazing head",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom50",
            previewRes = R.drawable.icon_preview_custom_50
        ),
        AppIconOption(
            id = "custom_51",
            name = "Japandi Peaks",
            subtitle = "Minimalist misty mountains & crimson sun",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom51",
            previewRes = R.drawable.icon_preview_custom_51
        ),
        AppIconOption(
            id = "custom_52",
            name = "Snowy Gate",
            subtitle = "Lone traveler walking toward a mountain torii",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom52",
            previewRes = R.drawable.icon_preview_custom_52
        ),
        AppIconOption(
            id = "custom_53",
            name = "Impressionist River",
            subtitle = "Soft pastel trees reflected in calm water",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom53",
            previewRes = R.drawable.icon_preview_custom_53
        ),
        AppIconOption(
            id = "custom_54",
            name = "Lantern Alley",
            subtitle = "Warm evening streetlamp glow in quiet alley",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom54",
            previewRes = R.drawable.icon_preview_custom_54
        ),
        AppIconOption(
            id = "custom_55",
            name = "Coral Blossoms",
            subtitle = "Vibrant red-orange blooms against soft blue sky",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom55",
            previewRes = R.drawable.icon_preview_custom_55
        ),
        AppIconOption(
            id = "custom_56",
            name = "Robin & Peach",
            subtitle = "Delicate watercolor robin on a bare branch",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom56",
            previewRes = R.drawable.icon_preview_custom_56
        ),
        AppIconOption(
            id = "custom_57",
            name = "Terracotta Sun",
            subtitle = "Mid-century botanical leaves & warm sun",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom57",
            previewRes = R.drawable.icon_preview_custom_57
        ),
        AppIconOption(
            id = "custom_58",
            name = "Tranquil Ocean",
            subtitle = "Serene oil painting of rolling blue waves",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom58",
            previewRes = R.drawable.icon_preview_custom_58
        ),
        AppIconOption(
            id = "custom_59",
            name = "Cloudy Slate",
            subtitle = "Painterly cumulus clouds over calm grey horizon",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom59",
            previewRes = R.drawable.icon_preview_custom_59
        ),
        AppIconOption(
            id = "custom_60",
            name = "Emerald Canopy",
            subtitle = "Lush green foliage reaching into soft clouds",
            aliasClassName = "com.ikykalok.Drop.LauncherCustom60",
            previewRes = R.drawable.icon_preview_custom_60
        ),
    )

    fun findById(id: String): AppIconOption =
        all.firstOrNull { it.id == id } ?: all.first()
}

object AppIconManager {

    fun applyIcon(context: Context, iconId: String): AppIconOption {
        val target = AppIconCatalog.findById(iconId)
        val pm = context.packageManager
        val pkgName = context.packageName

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
