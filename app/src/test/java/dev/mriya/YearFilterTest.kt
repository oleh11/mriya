package dev.mriya

import dev.mriya.domain.YearFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class YearFilterTest {
    private val years = listOf(2027, 2026, 2025)

    @Test
    fun `defaults to the current year, not an upcoming one`() {
        assertEquals(2026, YearFilter.selected(YearFilter.DEFAULT, years, 2026))
    }

    @Test
    fun `falls back to the newest past year, then the nearest upcoming one`() {
        assertEquals(2024, YearFilter.selected(YearFilter.DEFAULT, listOf(2027, 2024, 2023), 2026))
        assertEquals(2027, YearFilter.selected(YearFilter.DEFAULT, listOf(2028, 2027), 2026))
        assertNull(YearFilter.selected(YearFilter.DEFAULT, emptyList(), 2026))
    }

    @Test
    fun `explicit choices win, and a vanished year falls back to the default`() {
        assertNull(YearFilter.selected(YearFilter.ALL_TIME, years, 2026))
        assertEquals(2027, YearFilter.selected(2027, years, 2026))
        assertEquals(2026, YearFilter.selected(2019, years, 2026))
    }
}
