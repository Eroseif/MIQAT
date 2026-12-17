package com.miqat.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.miqat.app.events.Banner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.miqat.app.AppViewModel
import com.miqat.app.UiState
import com.miqat.app.events.Banners
import com.miqat.app.hijri.HijriCalendar
import kotlinx.coroutines.delay
import java.time.LocalDate

/**
 * Notices for today's events, shown when the app is opened. Closing one (X) hides it for the rest of the day.
 * They are built only from today's date, so a notice for a past day can never appear.
 */
@Composable
fun TodayBanners(state: UiState, vm: AppViewModel) {
    val userEvents by vm.events.collectAsState()
    var today by remember { mutableStateOf(LocalDate.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            val n = LocalDate.now()
            if (n != today) today = n
        }
    }
    val cal = remember(state.calendarMethod, state.dayAdjustment) { HijriCalendar(state.calendarMethod, state.dayAdjustment) }
    val dismissed = if (state.dismissedFor == today.toString()) state.dismissed else emptySet()
    val all = remember(today, cal, userEvents) { Banners.forToday(today, cal, userEvents) }

    // Check for official announcements: every 10 minutes, and every minute around the moon-sighting nights.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val h = remember(today, cal) { cal.fromGregorian(today) }
    val sightingTime = h.day >= 29 && h.month in listOf(8, 9, 11)
    LaunchedEffect(lifecycle, sightingTime) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                vm.refreshNews()
                delay(if (sightingTime) 60_000 else 600_000)
            }
        }
    }

    // New official announcements (last 48 hours) that have not been read yet.
    val nowMs = System.currentTimeMillis()
    val news = state.news.items
        .filter { it.id !in state.seenNews && it.isRecent(nowMs) }
        .map { Banner("news|${it.id}", "${it.country}: ${it.title} — ${it.date.format(shortDate)}", "Official announcement · ${it.authority.ifBlank { it.sourceName }}") }
    val shown = (news + all.filter { it.key !in dismissed }).take(3)

    if (shown.isNotEmpty()) {
        Column(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            shown.forEach { b ->
                val shape = RoundedCornerShape(14.dp)
                Row(
                    Modifier.fillMaxWidth().clip(shape).background(CardGrey).border(1.dp, White, shape)
                        .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(Modifier.weight(1f).padding(top = 4.dp)) {
                        Text(b.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        if (b.detail.isNotBlank()) Text(b.detail, color = LightGrey, fontSize = 11.sp)
                    }
                    IconButton(onClick = { if (b.key.startsWith("news|")) vm.markNewsSeen(listOf(b.key.removePrefix("news|"))) else vm.dismissBanner(b.key) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close notice", tint = White)
                    }
                }
            }
        }
    }
}
