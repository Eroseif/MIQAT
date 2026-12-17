package com.miqat.app.events

import com.miqat.app.hijri.HijriCalendar
import com.miqat.app.hijri.Occasion
import java.time.LocalDate

/** A notice for TODAY only. [key] includes the date, so closing it today never affects another day. */
data class Banner(val key: String, val text: String, val detail: String)

object Banners {
    private fun islamicText(o: Occasion): String = when (o) {
        Occasion.ISLAMIC_NEW_YEAR -> "Today is the Islamic New Year"
        Occasion.ASHURA -> "Today is Ashura (10 Muharram)"
        Occasion.MAWLID -> "Today is Mawlid (12 Rabi' al-Awwal)"
        Occasion.RAMADAN_START -> "Today is the first day of Ramadan"
        Occasion.LAST_TEN -> "The last ten days of Ramadan begin today"
        Occasion.EID_AL_FITR -> "Today is Eid al-Fitr. Eid Mubarak!"
        Occasion.ARAFAH -> "Today is the Day of Arafah"
        Occasion.EID_AL_ADHA -> "Today is Eid al-Adha. Eid Mubarak!"
    }

    fun forToday(today: LocalDate, cal: HijriCalendar, user: List<UserEvent>): List<Banner> {
        val out = ArrayList<Banner>()
        val h = cal.fromGregorian(today)
        if (h.day >= 29) {
            val what = when (h.month) {
                8 -> "Ramadan"
                9 -> "Eid al-Fitr"
                11 -> "Dhu al-Hijjah and Eid al-Adha"
                else -> null
            }
            if (what != null) {
                out.add(Banner("$today|sighting|${h.month}", "Moon-sighting night for $what", "Official announcements from each country appear in News"))
            }
        }
        for (o in cal.occasions(h)) {
            if (o == Occasion.LAST_TEN && h.day != 21) continue
            out.add(Banner("$today|islamic|${o.name}", islamicText(o), "Estimated date · confirmed locally by moon sighting"))
        }
        for (u in UkHolidays.on(today)) {
            out.add(Banner("$today|uk|${u.name}", "Today is ${u.name}", if (u.bankHoliday) "UK bank holiday" else "UK observance"))
        }
        for (a in AlgerianHolidays.on(today, cal)) {
            out.add(Banner("$today|dz|${a.name}", "Today is ${a.name}", a.note))
        }
        for (e in CalEvents.userEventsOn(user, today)) {
            out.add(Banner("$today|user|${e.id}", "Today: ${e.title}", e.description))
        }
        return out
    }
}
