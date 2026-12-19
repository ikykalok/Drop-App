package com.ikykalok.Drop.domain.model

enum class AppFont(val value: String, val label: String) {
    SYSTEM("system", "System Default"),
    GOOGLE_SANS("google_sans", "Google Sans"),
    SANS_FLEX("sans_flex", "Sans Flex"),
    OUTFIT("outfit", "Outfit"),
    PLUS_JAKARTA_SANS("plus_jakarta_sans", "Plus Jakarta Sans"),
    CUSTOM("custom", "Custom");

    companion object {
        fun fromValue(value: String?): AppFont =
            entries.firstOrNull { it.value == value } ?: SYSTEM
    }
}
