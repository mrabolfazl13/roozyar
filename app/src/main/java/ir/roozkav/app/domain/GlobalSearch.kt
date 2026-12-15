package ir.roozkav.app.domain

import ir.roozkav.app.data.AppData
import ir.roozkav.app.data.Note
import ir.roozkav.app.data.PersianDate
import ir.roozkav.app.data.Task

enum class SearchKind(val label: String) {
    TASK("کارها"),
    HABIT("عادت‌ها"),
    GOAL("هدف‌ها"),
    NOTE("یادداشت‌ها")
}

data class SearchHit(
    val kind: SearchKind,
    val id: Long,
    val title: String,
    val snippet: String,
    val meta: String,
    val done: Boolean = false
)

/**
 * One query over every entity type the app owns.
 *
 * Matching is lenient on purpose: Persian keyboards disagree about ي/ی, ك/ک, نیم‌فاصله and
 * digit shapes, so both sides are normalised before comparing. The normalised text also
 * carries a map back to original indices, which is what lets the UI highlight the exact
 * characters the user typed.
 */
object GlobalSearch {
    const val PER_KIND_LIMIT = 4

    fun search(data: AppData, query: String, perKind: Int = PER_KIND_LIMIT): List<SearchHit> {
        val q = normalize(query)
        if (q.isEmpty()) return emptyList()
        return buildList {
            addAll(taskHits(data, q, perKind))
            addAll(habitHits(data, q, perKind))
            addAll(goalHits(data, q, perKind))
            addAll(noteHits(data, q, perKind))
        }
    }

    fun count(data: AppData, query: String): Int {
        val q = normalize(query)
        if (q.isEmpty()) return 0
        val tasks = data.tasks.count { matchesTask(it, q) }
        val habits = data.habits.count { !it.archived && (contains(it.title, q) || contains(it.note, q)) }
        val goals = data.goals.count { !it.archived && (contains(it.title, q) || contains(it.description, q)) }
        val notes = data.notes.count { contains(it.title, q) || contains(it.content, q) || contains(it.tag, q) }
        return tasks + habits + goals + notes
    }

    // ---------- per kind ----------

    private fun taskHits(data: AppData, q: String, limit: Int): List<SearchHit> =
        data.tasks
            .filter { matchesTask(it, q) }
            .sortedWith(compareBy<Task>({ it.completed }, { it.dueDate }, { it.dueTime ?: "99:99" }))
            .take(limit)
            .map { task ->
                SearchHit(
                    kind = SearchKind.TASK,
                    id = task.id,
                    title = task.title,
                    snippet = snippet(task.notes, q),
                    meta = task.category.label + " · " + PersianDate.relativeDay(task.dueDate),
                    done = task.completed
                )
            }

    private fun habitHits(data: AppData, q: String, limit: Int): List<SearchHit> =
        data.habits
            .filter { !it.archived && (contains(it.title, q) || contains(it.note, q)) }
            .take(limit)
            .map { habit ->
                val streak = data.habitStreak(habit.id)
                SearchHit(
                    kind = SearchKind.HABIT,
                    id = habit.id,
                    title = habit.title,
                    snippet = snippet(habit.note, q),
                    meta = if (streak > 0) "زنجیره " + PersianDate.toPersianDigits(streak.toString()) + " روز"
                    else "عادت"
                )
            }

    private fun goalHits(data: AppData, q: String, limit: Int): List<SearchHit> =
        data.goals
            .filter { !it.archived && (contains(it.title, q) || contains(it.description, q)) }
            .sortedBy { it.targetDate }
            .take(limit)
            .map { goal ->
                val percent = (data.goalProgress(goal.id) * 100).toInt()
                SearchHit(
                    kind = SearchKind.GOAL,
                    id = goal.id,
                    title = goal.title,
                    snippet = snippet(goal.description, q),
                    meta = "پیشرفت " + PersianDate.toPersianDigits(percent.toString()) + "٪"
                )
            }

    private fun noteHits(data: AppData, q: String, limit: Int): List<SearchHit> =
        data.notes
            .filter { contains(it.title, q) || contains(it.content, q) || contains(it.tag, q) }
            .sortedWith(compareBy<Note>({ !it.pinned }, { -it.updatedAt }))
            .take(limit)
            .map { note ->
                SearchHit(
                    kind = SearchKind.NOTE,
                    id = note.id,
                    title = note.title.ifBlank { "یادداشت بی‌عنوان" },
                    snippet = snippet(note.content, q),
                    meta = note.tag.takeIf { it.isNotBlank() } ?: "یادداشت"
                )
            }

    private fun matchesTask(task: Task, q: String): Boolean =
        contains(task.title, q) || contains(task.notes, q) || contains(task.category.label, q)

    // ---------- normalisation & highlighting ----------

    /** Lower-cased, unified Persian form; ZWNJ and direction marks are dropped. */
    fun normalize(text: String): String = buildString(text.length) {
        text.forEach { ch -> normalizeChar(ch)?.let { append(it) } }
    }

    private fun normalizeChar(ch: Char): Char? = when (ch) {
        '\u200C', '\u200D', '\u200E', '\u200F', '\u0640' -> null // ZWNJ, ZWJ, direction marks, tatweel
        'ي', 'ى', 'ئ' -> 'ی'
        'ك' -> 'ک'
        'ة' -> 'ه'
        'أ', 'إ', 'آ', 'ٱ' -> 'ا'
        'ؤ' -> 'و'
        in '۰'..'۹' -> ('0' + (ch - '۰'))
        in '٠'..'٩' -> ('0' + (ch - '٠'))
        else -> ch.lowercaseChar()
    }

    fun contains(text: String, normalizedQuery: String): Boolean =
        normalizedQuery.isNotEmpty() && normalize(text).contains(normalizedQuery)

    /**
     * Inclusive ranges of [text] that match [query] after normalisation, mapped back to the
     * original string so callers can style them without touching the text itself.
     */
    fun matchRanges(text: String, query: String): List<IntRange> {
        val q = normalize(query)
        if (q.isEmpty() || text.isEmpty()) return emptyList()
        val normalized = StringBuilder(text.length)
        val origin = ArrayList<Int>(text.length)
        text.forEachIndexed { index, ch ->
            val n = normalizeChar(ch) ?: return@forEachIndexed
            normalized.append(n)
            origin.add(index)
        }
        val haystack = normalized.toString()
        val ranges = ArrayList<IntRange>()
        var from = 0
        while (from <= haystack.length - q.length) {
            val at = haystack.indexOf(q, from)
            if (at < 0) break
            ranges.add(origin[at]..origin[at + q.length - 1])
            from = at + q.length
        }
        return ranges
    }

    /** A short window of [body] around the first match, with ellipses where it was cut. */
    private fun snippet(body: String, normalizedQuery: String, window: Int = 80): String {
        val clean = body.replace(Regex("\\s+"), " ").trim()
        if (clean.isEmpty()) return ""
        val first = matchRanges(clean, normalizedQuery).firstOrNull()
        if (first == null) {
            return if (clean.length <= window) clean else clean.take(window) + "…"
        }
        val start = (first.first - 28).coerceAtLeast(0)
        val end = (first.last + 48).coerceAtMost(clean.length)
        val prefix = if (start > 0) "…" else ""
        val suffix = if (end < clean.length) "…" else ""
        return prefix + clean.substring(start, end) + suffix
    }
}
