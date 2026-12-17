package com.miqat.app

import com.miqat.app.events.CalEvents
import com.miqat.app.events.UkHolidays
import com.miqat.app.events.UserEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HolidayTests {
    private fun names(d: LocalDate) = UkHolidays.on(d).map { it.name }

    @Test fun easterDates() {
        assertEquals(LocalDate.of(2026, 4, 5), UkHolidays.easter(2026))
        assertEquals(LocalDate.of(2027, 3, 28), UkHolidays.easter(2027))
    }

    @Test fun bankHolidays2026() {
        assertTrue("Good Friday" in names(LocalDate.of(2026, 4, 3)))
        assertTrue("Easter Monday" in names(LocalDate.of(2026, 4, 6)))
        assertTrue("Early May bank holiday" in names(LocalDate.of(2026, 5, 4)))
        assertTrue("Spring bank holiday" in names(LocalDate.of(2026, 5, 25)))
        assertTrue("Summer bank holiday" in names(LocalDate.of(2026, 8, 31)))
        assertTrue("Christmas Day" in names(LocalDate.of(2026, 12, 25)))
        assertTrue("Boxing Day (substitute day)" in names(LocalDate.of(2026, 12, 28)))
    }

    @Test fun christmasSubstitutes2027() {
        assertTrue("Christmas Day (substitute day)" in names(LocalDate.of(2027, 12, 27)))
        assertTrue("Boxing Day (substitute day)" in names(LocalDate.of(2027, 12, 28)))
    }

    @Test fun yearlyUserEventRepeatsOnlyAfterItsFirstDate() {
        val e = UserEvent(dateEpochDay = LocalDate.of(1990, 5, 12).toEpochDay(), title = "Birthday", yearly = true)
        assertTrue(CalEvents.userMatches(e, LocalDate.of(2027, 5, 12)))
        assertFalse(CalEvents.userMatches(e, LocalDate.of(1989, 5, 12)))
        assertFalse(CalEvents.userMatches(e, LocalDate.of(2027, 5, 13)))
    }

    @Test fun oneOffUserEventMatchesOnlyItsDate() {
        val e = UserEvent(dateEpochDay = LocalDate.of(2026, 12, 1).toEpochDay(), title = "Trip")
        assertTrue(CalEvents.userMatches(e, LocalDate.of(2026, 12, 1)))
        assertFalse(CalEvents.userMatches(e, LocalDate.of(2027, 12, 1)))
    }
}

class AlgerianHolidayTests {
    private val cal = com.miqat.app.hijri.HijriCalendar(com.miqat.app.hijri.CalendarMethod.UMM_AL_QURA, 0)
    private fun names(d: LocalDate) = com.miqat.app.events.AlgerianHolidays.on(d, cal).map { it.name }

    @Test fun fixedDateHolidays() {
        assertTrue("Independence Day" in names(LocalDate.of(2026, 7, 5)))
        assertTrue("Revolution Day" in names(LocalDate.of(2026, 11, 1)))
        assertTrue("Yennayer (Amazigh New Year)" in names(LocalDate.of(2027, 1, 12)))
        assertTrue("Labour Day" in names(LocalDate.of(2027, 5, 1)))
    }

    @Test fun ordinaryDayHasNoAlgerianHoliday() {
        assertTrue(names(LocalDate.of(2026, 11, 10)).isEmpty())
    }
}

class BannerAndMapTests {
    private val cal = com.miqat.app.hijri.HijriCalendar(com.miqat.app.hijri.CalendarMethod.UMM_AL_QURA, 0)

    @Test fun ramadanFirstDayBannerAppearsExactlyOnce() {
        val hits = (1..28).map { LocalDate.of(2027, 2, it) }
            .filter { d -> com.miqat.app.events.Banners.forToday(d, cal, emptyList()).any { it.text == "Today is the first day of Ramadan" } }
        assertEquals(1, hits.size)
    }

    @Test fun bannerKeysCarryTheDateSoTomorrowIsADifferentNotice() {
        val e = UserEvent(id = 7, dateEpochDay = LocalDate.of(1990, 5, 12).toEpochDay(), title = "Birthday", description = "Cake", yearly = true)
        val a = com.miqat.app.events.Banners.forToday(LocalDate.of(2027, 5, 12), cal, listOf(e)).first { it.text == "Today: Birthday" }
        assertEquals("Cake", a.detail)
        assertTrue(a.key.startsWith("2027-05-12|"))
        assertTrue(com.miqat.app.events.Banners.forToday(LocalDate.of(2027, 5, 13), cal, listOf(e)).none { it.text == "Today: Birthday" })
    }

    @Test fun duplicateMosqueEntriesAreMerged() {
        val named = com.miqat.app.data.Mosque("node/1", "Central Mosque", 52.0, -2.0, null)
        val building = com.miqat.app.data.Mosque("way/2", "Mosque (name not mapped)", 52.0001, -2.0, null)
        val far = com.miqat.app.data.Mosque("node/3", "Other Masjid", 52.01, -2.0, null)
        val out = com.miqat.app.data.MosqueRepository.dedupe(listOf(building, named, far))
        assertEquals(2, out.size)
        assertTrue(out.any { it.name == "Central Mosque" })
        assertTrue(out.none { it.name == "Mosque (name not mapped)" })
    }
}

class NewsParserTests {
    private fun item(id: String = "dz-1", url: String = "https://example.org/x", date: String = "2027-02-08", source: String = "Ministry") =
        """{"id":"$id","country":"dz","countryName":"Algeria","authority":"Ministry","event":"ramadan_start","date":"$date","announcedAt":"2027-02-06T18:30:00Z","sourceName":"$source","sourceUrl":"$url"}"""

    private fun feed(vararg items: String) = """{"version":1,"updated":"2027-02-06T19:00:00Z","items":[${items.joinToString(",")}]}"""

    @Test fun validItemIsParsed() {
        val f = com.miqat.app.news.NewsParser.parse(feed(item()))
        assertEquals(1, f.items.size)
        val a = f.items[0]
        assertEquals("DZ", a.countryCode)
        assertEquals("First day of Ramadan", a.title)
        assertEquals(LocalDate.of(2027, 2, 8), a.date)
        assertEquals("2027-02-06T19:00:00Z", f.updated)
    }

    @Test fun itemsWithoutAnOfficialHttpsSourceAreDropped() {
        val f = com.miqat.app.news.NewsParser.parse(
            feed(item(id = "a", url = "http://example.org"), item(id = "b", url = ""), item(id = "c", source = ""), item(id = "d", date = "soon"), item(id = "ok"))
        )
        assertEquals(listOf("ok"), f.items.map { it.id })
    }

    @Test fun newestAnnouncementFirstAndDuplicateIdsRemoved() {
        val older = item(id = "x").replace("2027-02-06T18:30:00Z", "2027-02-01T10:00:00Z")
        val newer = item(id = "y")
        val f = com.miqat.app.news.NewsParser.parse(feed(older, newer, newer))
        assertEquals(listOf("y", "x"), f.items.map { it.id })
    }

    @Test fun brokenJsonThrowsSoTheLastGoodCopyIsKept() {
        var failed = false
        try { com.miqat.app.news.NewsParser.parse("{ not json") } catch (e: Exception) { failed = true }
        assertTrue(failed)
    }

    @Test fun announcementIsRecentOnlyForFortyEightHours() {
        val a = com.miqat.app.news.NewsParser.parse(feed(item())).items[0]
        val t = java.time.Instant.parse("2027-02-06T18:30:00Z").toEpochMilli()
        assertTrue(a.isRecent(t + 3_600_000L))
        assertFalse(a.isRecent(t + 49 * 3_600_000L))
    }
}
