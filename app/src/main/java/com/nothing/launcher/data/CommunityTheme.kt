package com.nothing.launcher.data

import java.io.File

/**
 * A data-only skin for one of the built-in layout engines, parsed from the
 * `theme.json` manifest inside a `.ntheme` package. Nothing here is executable:
 * it only describes colours, a font file and optional assets.
 */
data class CommunityTheme(
    val name: String,
    val author: String,
    val version: String,
    val base: ThemeId,
    val accentHex: String,
    val backgroundHex: String,
    val fontPath: String?,
    val wallpaperPath: String?,
    val iconPack: Boolean,
    val directory: File
) {
    val accentColorValue: Long get() = parseHex(accentHex) ?: 0xFFFFD700
    val backgroundColorValue: Long get() = parseHex(backgroundHex) ?: 0xFF0A0A0A

    val fontFile: File?
        get() = fontPath?.let { File(directory, it) }?.takeIf { it.isFile }

    val wallpaperFile: File?
        get() = wallpaperPath?.let { File(directory, it) }?.takeIf { it.isFile }

    val iconDirectory: File get() = File(directory, "icons")

    companion object {
        private val HEX = Regex("^#(?:[0-9a-fA-F]{6})$")

        fun isValidHex(value: String?): Boolean = value != null && HEX.matches(value)

        fun parseHex(value: String?): Long? {
            if (!isValidHex(value)) return null
            val rgb = value!!.removePrefix("#").toLong(16)
            return 0xFF000000L or rgb
        }
    }
}
