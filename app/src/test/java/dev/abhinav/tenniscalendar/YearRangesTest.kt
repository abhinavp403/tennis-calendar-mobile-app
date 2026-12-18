package dev.abhinav.tenniscalendar

import dev.abhinav.tenniscalendar.ui.stats.yearRanges
import org.junit.Assert.assertEquals
import org.junit.Test

class YearRangesTest {
    @Test fun `single year`() = assertEquals("2026", yearRanges(listOf(2026)))

    @Test fun `consecutive years collapse`() =
        assertEquals("2021–2027", yearRanges(listOf(2027, 2026, 2025, 2024, 2023, 2022, 2021)))

    @Test fun `gaps split ranges`() =
        assertEquals("2019, 2021–2023, 2025", yearRanges(listOf(2023, 2019, 2021, 2025, 2022)))

    @Test fun `two consecutive years use a range`() = assertEquals("2026–2027", yearRanges(listOf(2026, 2027)))

    @Test fun `duplicates and empty`() {
        assertEquals("2026", yearRanges(listOf(2026, 2026)))
        assertEquals("", yearRanges(emptyList()))
    }
}
