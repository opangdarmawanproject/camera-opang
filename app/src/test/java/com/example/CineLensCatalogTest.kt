package com.example

import com.example.model.FrameOverlayStyle
import com.example.model.MovieThemesCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CineLensCatalogTest {

    @Test
    fun `catalog has exactly 20 unique world cinema themes with 100 unique stickers`() {
        val themes = MovieThemesCatalog.themes
        assertEquals("Expected exactly 20 movie themes", 20, themes.size)
        assertEquals("Theme IDs must be unique", 20, themes.map { it.id }.toSet().size)
        assertEquals("Theme numbers must cover 1..20", (1..20).toList(), themes.map { it.number })

        val allStickers = themes.flatMap { it.stickers }
        assertEquals("Expected 5 stickers per theme (100 total)", 100, allStickers.size)
        assertEquals("Sticker IDs must be unique", 100, allStickers.map { it.id }.toSet().size)

        val frames = themes.map { it.frameStyle }
        assertTrue("All themes must define a non-NONE cinema frame", frames.none { it == FrameOverlayStyle.NONE })
        assertEquals("Each theme must have a distinct frame style", 20, frames.toSet().size)
    }
}
