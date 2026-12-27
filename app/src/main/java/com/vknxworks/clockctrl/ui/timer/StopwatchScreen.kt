package com.vknxworks.clockctrl.ui.timer
import com.vknxworks.clockctrl.ui.theme.islandTicking
import androidx.compose.ui.text.drawText
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.text
import androidx.compose.ui.semantics.semantics
import com.vknxworks.clockctrl.ui.common.rememberNowState
import com.vknxworks.clockctrl.ui.nav.ScrollToTopOnReselect
import com.vknxworks.clockctrl.ui.nav.StopwatchRoute
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.text.style.TextOverflow
import com.vknxworks.clockctrl.ui.theme.EggKind
import com.vknxworks.clockctrl.ui.theme.rememberEgg

import android.content.ClipData
import android.content.ClipboardManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material3.TextButton
import com.vknxworks.clockctrl.data.Backups
import com.vknxworks.clockctrl.ui.lock.AppLock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.clockctrl.R
import com.vknxworks.clockctrl.alarm.Watch
import com.vknxworks.clockctrl.alarm.formatMs
import com.vknxworks.clockctrl.container
import com.vknxworks.clockctrl.data.ClockStore
import com.vknxworks.clockctrl.data.Stopwatch
import com.vknxworks.clockctrl.ui.common.rememberNow
import com.vknxworks.clockctrl.ui.components.TabTitle
import com.vknxworks.clockctrl.ui.components.bottomClearance
import com.vknxworks.clockctrl.ui.components.topDivider
import com.vknxworks.clockctrl.ui.theme.CtrlColors
import com.vknxworks.clockctrl.ui.theme.CtrlShapes
import com.vknxworks.clockctrl.ui.theme.CtrlType
import com.vknxworks.clockctrl.ui.theme.Gutter

@Composable
fun StopwatchScreen() {
    val context = LocalContext.current
    val texts = LocalResources.current
    val data by ClockStore.data.collectAsStateWithLifecycle()
    val sw = data.stopwatch
    // Easter egg: stopping the stopwatch at exactly 10.00 seconds.
    val egg = rememberEgg()
    val perfect = stringResource(R.string.egg_ten)
    LaunchedEffect(sw.running, sw.accumulatedMs) {
        if (!sw.running && sw.accumulatedMs / 10 == 1000L) egg.fire(perfect, EggKind.Gold)
    }
    val laps = sw.laps
    // Each lap's own time: the split minus the one before it. Worked out when a lap is added, not on every tick.
    val lapTimes = remember(laps) { laps.mapIndexed { i, total -> total - (if (i == 0) 0L else laps[i - 1]) } }
    val best = remember(lapTimes) { if (lapTimes.size > 1) lapTimes.indexOf(lapTimes.min()) else -1 }
    val worst = remember(lapTimes) { if (lapTimes.size > 1) lapTimes.indexOf(lapTimes.max()) else -1 }
    val ordered = remember(lapTimes) { lapTimes.withIndex().reversed() }
    val header = listOf(stringResource(R.string.laps_col_lap), stringResource(R.string.laps_col_time), stringResource(R.string.laps_col_total))
    // Lap export: the laps as a CSV file in a place you pick.
    val saveLaps = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val app = context.applicationContext
        app.container.appScope.launch(Dispatchers.Main) {
            val ok = runCatching {
                withContext(Dispatchers.IO) {
                    // Read now: the stopwatch may have been reset from its notification, or can't be read after a new start.
                    val saved = ClockStore.load(app).stopwatch.laps
                    if (saved.isEmpty()) error("no laps")
                    val text = Backups.lapsCsv(saved, header)
                    com.vknxworks.clockctrl.data.ChosenFile.write(app.contentResolver, uri) { it.write(text.toByteArray(Charsets.UTF_8)) }
                }
            }.isSuccess
            // Nothing got as far as the file: a new one is still empty then.
            if (!ok) withContext(Dispatchers.IO) { com.vknxworks.clockctrl.data.ChosenFile.deleteIfEmpty(app.contentResolver, uri) }
            Toast.makeText(context, if (ok) R.string.laps_saved else R.string.laps_save_failed, Toast.LENGTH_LONG).show()
        }
    }

    // The time and its buttons stay put above the laps. In a low window (a phone on its side) they would leave the
    // laps no room at all: there they scroll along with the list.
    val top: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            // The running time redraws many times a second; it has its own composable so the rest doesn't.
            StopwatchReadout(sw)
            Spacer(Modifier.height(18.dp))
            Row(Modifier.widthIn(max = 420.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                when {
                    sw.running -> {
                        Btn(stringResource(R.string.lap), Icons.Outlined.Flag, accent = false, Modifier.weight(1f)) { Watch.lap(context, fromApp = true) }
                        Btn(stringResource(R.string.pause), Icons.Outlined.Pause, accent = true, Modifier.weight(1f)) { Watch.pause(context, fromApp = true) }
                    }
                    // Stopped with time on the clock.
                    sw.accumulatedMs > 0 -> {
                        Btn(stringResource(R.string.reset), Icons.Outlined.Replay, accent = false, Modifier.weight(1f)) { Watch.reset(context, fromApp = true) }
                        Btn(stringResource(R.string.resume), Icons.Outlined.PlayArrow, accent = true, Modifier.weight(1f)) { Watch.start(context, fromApp = true) }
                    }
                    else -> Btn(stringResource(R.string.start), Icons.Outlined.PlayArrow, accent = true, Modifier.weight(1f)) { Watch.start(context, fromApp = true) }
                }
            }
        }
    }
    val actions: @Composable () -> Unit = {
        if (laps.isNotEmpty()) {
            androidx.compose.foundation.layout.FlowRow(Modifier.fillMaxWidth().padding(horizontal = Gutter), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = {
                    val text = Backups.lapsText(laps) { n -> texts.getString(R.string.lap_n, n) }
                    // Android shows its own "Copied" confirmation.
                    context.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText(texts.getString(R.string.tab_stopwatch), text))
                }) {
                    Icon(Icons.Outlined.ContentCopy, null, Modifier.size(18.dp), tint = CtrlColors.AccentText)
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.laps_copy), color = CtrlColors.AccentText)
                }
                TextButton(onClick = {
                    AppLock.expectReturn()
                    saveLaps.launch("clockctrl-laps-${LocalDate.now()}.csv")
                }) {
                    Icon(Icons.Outlined.FileDownload, null, Modifier.size(18.dp), tint = CtrlColors.AccentText)
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.laps_save), color = CtrlColors.AccentText)
                }
            }
        }
    }
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding()) {
    val low = maxHeight < 520.dp
    Column(Modifier.fillMaxSize()) {
        TabTitle(stringResource(R.string.tab_stopwatch))
        if (!low) {
            top()
            actions()
        }
        val list = rememberLazyListState()
        ScrollToTopOnReselect(StopwatchRoute, list)
        // Turned on its side with laps on screen: start at the time, not somewhere in the laps.
        LaunchedEffect(low) { if (low) list.scrollToItem(0) }
        // A new lap goes in above the first row: at the top of the list, stay at the top so the newest lap is in view.
        LaunchedEffect(laps.size) { if (list.firstVisibleItemIndex <= 1 && !list.isScrollInProgress) list.scrollToItem(0) }
        LazyColumn(Modifier.fillMaxSize(), state = list, contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)) {
            if (low) {
                item(key = "top") { top() }
                item(key = "actions") { actions() }
            }
            itemsIndexed(ordered, key = { _, it -> it.index }) { _, (i, lap) ->
                val color = when (i) {
                    best -> CtrlColors.AccentText
                    worst -> CtrlColors.Error
                    else -> CtrlColors.Text
                }
                Row(Modifier.fillMaxWidth().topDivider().padding(horizontal = Gutter, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.lap_n, i + 1), style = MaterialTheme.typography.bodyLarge, color = color, modifier = Modifier.weight(1f))
                    Text(formatMs(lap, hundredths = true), style = CtrlType.Data.copy(fontSize = 15.sp), color = color, modifier = Modifier.padding(end = 18.dp))
                    Text(formatMs(laps[i], hundredths = true), style = CtrlType.Data.copy(fontSize = 15.sp), color = CtrlColors.Muted)
                }
            }
            item { Spacer(Modifier.bottomClearance(0.dp)) }
        }
    }
    }
}

/** The running time, and the current lap's time under it while laps are being taken. */
@Composable
private fun StopwatchReadout(sw: Stopwatch) {
    // While running the time shows tenths, ten times a second; stopped, and in the laps, it is exact to a hundredth.
    // Each redraw costs the phone a frame of its own, and hundredths were only a blur. It is drawn, not laid out: only
    // these lines redraw on a tick, and nothing else on the page is measured or composed again.
    val now = rememberNowState(if (sw.running) 100L else 1000L)
    fun shown(ms: Long) = formatMs(ms, hundredths = true).let { if (sw.running) it.dropLast(1) else it }
    val slow = sw.elapsed(rememberNow(1000L))
    val long = slow >= 3_600_000L
    Ticking(CtrlType.Hero.copy(fontSize = if (long) 48.sp else 64.sp), CtrlColors.Text, formatMs(slow)) { shown(sw.elapsed(now.longValue)) }
    if (sw.running && sw.laps.isNotEmpty()) {
        val lap = stringResource(R.string.lap_n, sw.laps.size + 1)
        val last = sw.laps.last()
        Ticking(CtrlType.Data, CtrlColors.Muted, lap + " · " + formatMs(slow - last)) { lap + " · " + shown(sw.elapsed(now.longValue) - last) }
    }
}

/**
 * One centred line of text that changes many times a second. [text] is read while drawing. A line too wide for the
 * page (very large text) is scaled down to fit. TalkBack and other readers get [spoken], which changes once a second.
 */
@Composable
private fun Ticking(style: androidx.compose.ui.text.TextStyle, color: androidx.compose.ui.graphics.Color, spoken: String, text: () -> String) {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 0)
    val density = androidx.compose.ui.platform.LocalDensity.current
    val height = with(density) { style.lineHeight.toDp() }
    val drawn = style.copy(color = color)
    // Each character is laid out once and then only drawn. Digits get the width of the widest one, so the line doesn't
    // shiver while it runs.
    val glyphs = remember(drawn, density) { HashMap<Char, androidx.compose.ui.text.TextLayoutResult>() }
    val digit = remember(drawn, density) { ('0'..'9').maxOf { d -> measurer.measure(d.toString(), drawn, maxLines = 1, softWrap = false).also { glyphs[d] = it }.size.width } }
    androidx.compose.foundation.layout.Box(
        Modifier
            .fillMaxWidth()
            .height(height)
            .semantics { this.text = androidx.compose.ui.text.AnnotatedString(spoken) }
            // Its own layer: a tick redraws this line only, not the page.
            .islandTicking()
            .drawBehind {
                val line = text()
                fun glyph(ch: Char) = glyphs.getOrPut(ch) { measurer.measure(ch.toString(), drawn, maxLines = 1, softWrap = false) }
                fun wide(ch: Char) = if (ch in '0'..'9') digit else glyph(ch).size.width
                var width = 0
                for (ch in line) width += wide(ch)
                if (width == 0) return@drawBehind
                val fit = (size.width / width).coerceAtMost(1f)
                val high = glyph('0').size.height
                withTransform({
                    translate((size.width - width * fit) / 2f, (size.height - high * fit) / 2f)
                    scale(fit, fit, androidx.compose.ui.geometry.Offset.Zero)
                }) {
                    var x = 0f
                    for (ch in line) {
                        val g = glyph(ch)
                        val w = wide(ch)
                        drawText(g, topLeft = androidx.compose.ui.geometry.Offset(x + (w - g.size.width) / 2f, 0f))
                        x += w
                    }
                }
            },
    )
}

@Composable
private fun Btn(label: String, icon: ImageVector, accent: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val bg = if (accent) CtrlColors.Accent else CtrlColors.Surface
    val fg = if (accent) CtrlColors.OnAccent else CtrlColors.Text
    Row(
        modifier.clip(CtrlShapes.Hero).background(bg).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 12.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(24.dp), tint = fg)
        Spacer(Modifier.size(8.dp))
        // One line that gets smaller when it doesn't fit ("Réinitialiser" beside "Reprendre" at the largest text),
        // instead of breaking in the middle of the word.
        val style = MaterialTheme.typography.titleMedium
        val measurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 2)
        val line = with(androidx.compose.ui.platform.LocalDensity.current) { style.lineHeight.toDp() }
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.weight(1f, fill = false).height(line), contentAlignment = Alignment.Center) {
            val wide = remember(label, style, androidx.compose.ui.platform.LocalDensity.current) { measurer.measure(label, style, maxLines = 1, softWrap = false).size.width }
            val k = if (wide > constraints.maxWidth && wide > 0) (constraints.maxWidth * 0.98f / wide).coerceIn(0.55f, 1f) else 1f
            // In pixels: Android enlarges small text more than big text, so a smaller sp size alone shrinks too little.
            val d = androidx.compose.ui.platform.LocalDensity.current
            Text(label, style = if (k < 1f) style.copy(fontSize = with(d) { (style.fontSize.toPx() * k).toSp() }) else style, color = fg, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
        }
    }
}
