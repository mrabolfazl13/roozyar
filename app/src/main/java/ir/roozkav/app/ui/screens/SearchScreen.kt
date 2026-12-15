package ir.roozkav.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.roozkav.app.data.AppData
import ir.roozkav.app.data.PersianDate
import ir.roozkav.app.domain.GlobalSearch
import ir.roozkav.app.domain.SearchHit
import ir.roozkav.app.domain.SearchKind
import ir.roozkav.app.ui.components.RoozkavCard
import ir.roozkav.app.ui.components.RoozkavEmptyState
import ir.roozkav.app.ui.components.RoozkavIcons
import ir.roozkav.app.ui.components.RoozkavSearchField
import ir.roozkav.app.ui.components.RoozkavTopBar
import ir.roozkav.app.ui.components.SoftIcon
import ir.roozkav.app.ui.navigation.Routes
import ir.roozkav.app.ui.theme.RoozkavPalette
import ir.roozkav.app.ui.theme.RoozkavTheme

@Composable
fun SearchScreen(
    data: AppData,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    val palette = RoozkavTheme.colors
    var query by remember { mutableStateOf("") }
    val hits = remember(data, query) { GlobalSearch.search(data, query) }
    val total = remember(data, query) { GlobalSearch.count(data, query) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        RoozkavTopBar(
            title = "جست‌وجو",
            subtitle = "در کارها، عادت‌ها، هدف‌ها و یادداشت‌ها",
            onBack = onBack
        )
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            RoozkavSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "مثلاً «جلسه» یا «ورزش»…",
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
            )
            Spacer(Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                if (query.isBlank()) {
                    item {
                        RoozkavEmptyState(
                            icon = RoozkavIcons.Search,
                            title = "دنبال چه می‌گردی؟",
                            message = "در کارها، عادت‌ها، هدف‌ها و یادداشت‌ها یک‌جا بگرد. املای «ی/ک» و نیم‌فاصله مهم نیست."
                        )
                    }
                } else if (hits.isEmpty()) {
                    item {
                        RoozkavEmptyState(
                            icon = RoozkavIcons.Search,
                            title = "چیزی پیدا نشد",
                            message = "برای «" + query.trim() + "» نتیجه‌ای نبود. عبارت کوتاه‌تر یا دیگری را امتحان کن."
                        )
                    }
                } else {
                    item {
                        Text(
                            PersianDate.toPersianDigits(total.toString()) + " نتیجه برای «" + query.trim() + "»",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.muted,
                            modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
                        )
                    }
                    SearchKind.entries.forEach { kind ->
                        val group = hits.filter { it.kind == kind }
                        if (group.isNotEmpty()) {
                            item(key = "header-" + kind.name) {
                                Row(
                                    Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SoftIcon(iconFor(kind), tintFor(kind, palette), size = 26)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        kind.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.ink,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        PersianDate.toPersianDigits(group.size.toString()),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.muted
                                    )
                                }
                            }
                            items(group, key = { kind.name + "-" + it.id }) { hit ->
                                SearchHitCard(
                                    hit = hit,
                                    query = query,
                                    onClick = { onNavigate(routeFor(hit)) }
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchHitCard(hit: SearchHit, query: String, onClick: () -> Unit) {
    val palette = RoozkavTheme.colors
    val tint = tintFor(hit.kind, palette)
    RoozkavCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 11.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SoftIcon(iconFor(hit.kind), tint, size = 38)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                HighlightedText(
                    text = hit.title,
                    query = query,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (hit.done) palette.muted else palette.ink,
                    highlight = tint,
                    strike = hit.done
                )
                if (hit.snippet.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    HighlightedText(
                        text = hit.snippet,
                        query = query,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted,
                        highlight = tint,
                        maxLines = 2
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(hit.meta, style = MaterialTheme.typography.labelSmall, color = palette.muted)
            }
            Spacer(Modifier.width(6.dp))
            Icon(RoozkavIcons.ChevronLeft, null, tint = palette.muted, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun HighlightedText(
    text: String,
    query: String,
    style: TextStyle,
    color: Color,
    highlight: Color,
    maxLines: Int = 1,
    strike: Boolean = false
) {
    val annotated: AnnotatedString = remember(text, query, color, highlight, strike) {
        val ranges = GlobalSearch.matchRanges(text, query)
        buildAnnotatedString {
            append(text)
            ranges.forEach { range ->
                val start = range.first.coerceIn(0, text.length)
                val end = (range.last + 1).coerceIn(0, text.length)
                if (end > start) {
                    addStyle(
                        SpanStyle(
                            color = highlight,
                            fontWeight = FontWeight.Bold,
                            background = highlight.copy(alpha = 0.14f)
                        ),
                        start,
                        end
                    )
                }
            }
        }
    }
    Text(
        text = annotated,
        style = style,
        color = color,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        textDecoration = if (strike) TextDecoration.LineThrough else null
    )
}

private fun iconFor(kind: SearchKind) = when (kind) {
    SearchKind.TASK -> RoozkavIcons.Tasks
    SearchKind.HABIT -> RoozkavIcons.Habits
    SearchKind.GOAL -> RoozkavIcons.Goals
    SearchKind.NOTE -> RoozkavIcons.Notes
}

private fun tintFor(kind: SearchKind, palette: RoozkavPalette): Color = when (kind) {
    SearchKind.TASK -> palette.primary
    SearchKind.HABIT -> palette.mint
    SearchKind.GOAL -> palette.lavender
    SearchKind.NOTE -> palette.amber
}

private fun routeFor(hit: SearchHit): String = when (hit.kind) {
    SearchKind.TASK -> Routes.task(hit.id)
    SearchKind.HABIT -> Routes.habit(hit.id)
    SearchKind.GOAL -> Routes.goal(hit.id)
    SearchKind.NOTE -> Routes.note(hit.id)
}
