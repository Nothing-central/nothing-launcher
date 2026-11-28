package com.nothing.launcher.data

enum class ThemeId(val title: String, val description: String) {
    MINIMAL("Minimal", "Just your app names. No icons, no clutter. Tap to open, swipe to search."),
    SEARCH("Search", "Your phone starts with a search bar. Type a name, it opens."),
    FREESCREEN("Freescreen", "Drag your icons anywhere on a blank canvas. Total freedom."),
    LIST("List", "A clean vertical list with a clock. Calm and readable."),
    ICONS("Icons", "Just icons. No labels. Pure and simple."),
    GHOST("Ghost", "Nothing but your wallpaper. Tap to search, long press for settings.");

    val key: String get() = name.lowercase()

    companion object {
        fun from(value: String?): ThemeId? = entries.firstOrNull { it.name == value }
    }
}
