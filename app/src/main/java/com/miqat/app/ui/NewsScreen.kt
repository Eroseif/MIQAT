package com.miqat.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.miqat.app.AppViewModel
import com.miqat.app.UiState
import com.miqat.app.news.Announcement
import com.miqat.app.news.OfficialAuthorities
import java.text.DateFormat
import java.time.Instant
import java.util.Date

private fun announcedText(a: Announcement): String? = try {
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date.from(Instant.parse(a.announcedAt)))
} catch (e: Exception) {
    a.announcedAt.ifBlank { null }
}

/** Official announcements about Ramadan, Eid and other holidays, by country. */
@Composable
fun NewsScreen(state: UiState, vm: AppViewModel) {
    val ctx = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    val news = state.news

    // Opening the screen counts as reading: clears the unread count and the notices at the top.
    LaunchedEffect(news.items) { vm.markNewsSeen(news.items.map { it.id }) }

    val q = query.trim()
    val items = news.items.filter { q.isEmpty() || it.country.contains(q, true) || it.title.contains(q, true) }
    val directory = OfficialAuthorities.all.filter { q.isEmpty() || it.country.contains(q, true) || it.authority.contains(q, true) }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text("News", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            val status = when {
                news.fetchedAt == 0L && news.failed -> "Could not load announcements. Check your internet connection."
                news.fetchedAt == 0L -> "Checking for announcements…"
                else -> {
                    val t = DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(news.fetchedAt))
                    "Checked at $t" + if (news.stale) " · offline, showing the last saved copy" else ""
                }
            }
            Text(status, color = LightGrey, fontSize = 11.sp)
        }
        item {
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                label = { Text("Search country") }, singleLine = true, modifier = Modifier.fillMaxWidth()
            )
        }
        item { Text("OFFICIAL ANNOUNCEMENTS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LightGrey) }
        if (items.isEmpty()) {
            item {
                MiqatCard(padding = 12.dp) {
                    Text(
                        if (news.items.isEmpty()) "No announcements yet." else "No announcement matches your search.",
                        fontWeight = FontWeight.SemiBold, fontSize = 14.sp
                    )
                    Text(
                        "Countries usually announce the start of Ramadan and the Eids on the evening of 29 Sha'ban, 29 Ramadan and 29 Dhu al-Qa'dah. Each one appears here with a link to its official source.",
                        color = LightGrey, fontSize = 12.sp
                    )
                }
            }
        }
        items(items, key = { it.id }) { a ->
            MiqatCard(padding = 12.dp) {
                Text(a.country, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(a.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(a.date.format(longDate), fontSize = 14.sp)
                if (a.note.isNotBlank()) Text(a.note, color = LightGrey, fontSize = 12.sp)
                val meta = listOfNotNull(a.authority.ifBlank { null }, announcedText(a)?.let { "announced $it" }).joinToString(" · ")
                if (meta.isNotBlank()) Text(meta, color = LightGrey, fontSize = 11.sp)
                Spacer(Modifier.height(6.dp))
                MiqatButton("Official source: ${a.sourceName}") {
                    try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(a.sourceUrl))) } catch (_: Exception) {}
                }
            }
        }
        item { Text("COUNTRIES AND THEIR OFFICIAL AUTHORITIES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LightGrey) }
        items(directory, key = { it.code }) { d ->
            val latest = news.items.firstOrNull { it.countryCode == d.code || it.country.equals(d.country, true) }
            MiqatCard(padding = 12.dp) {
                Text(d.country, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text(d.authority, color = LightGrey, fontSize = 12.sp)
                Text(
                    if (latest != null) "Latest: ${latest.title} · ${latest.date.format(shortDate)}" else "No announcement yet",
                    fontSize = 12.sp
                )
            }
        }
        item {
            Text(
                "Dates appear only when an announcement is published with a link to its official source. Until then, calendar dates are estimates.",
                color = LightGrey, fontSize = 10.sp
            )
        }
    }
}
