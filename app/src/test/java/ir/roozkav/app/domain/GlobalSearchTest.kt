package ir.roozkav.app.domain

import ir.roozkav.app.data.AppData
import ir.roozkav.app.data.Goal
import ir.roozkav.app.data.Habit
import ir.roozkav.app.data.Note
import ir.roozkav.app.data.PersianDate
import ir.roozkav.app.data.Task
import ir.roozkav.app.data.TaskCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GlobalSearchTest {

    private val today = PersianDate.todayEpochDay()

    private fun task(
        id: Long,
        title: String,
        notes: String = "",
        completed: Boolean = false,
        category: TaskCategory = TaskCategory.PERSONAL,
        due: Long = today
    ) = Task(id = id, title = title, notes = notes, completed = completed, category = category, dueDate = due)

    private fun note(id: Long, title: String, content: String = "", tag: String = "", pinned: Boolean = false, updatedAt: Long = 0L) =
        Note(id = id, title = title, content = content, tag = tag, pinned = pinned, updatedAt = updatedAt)

    @Test
    fun blankQueryReturnsNothing() {
        val data = AppData(tasks = listOf(task(1, "جلسه")))
        assertTrue(GlobalSearch.search(data, "").isEmpty())
        assertTrue(GlobalSearch.search(data, "   ").isEmpty())
        assertEquals(0, GlobalSearch.count(data, "  "))
    }

    @Test
    fun findsTasksByTitleNotesAndCategoryLabel() {
        val data = AppData(
            tasks = listOf(
                task(1, title = "تماس با مدیر"),
                task(2, title = "خرید", notes = "شیر و نان"),
                task(3, title = "پیگیری", category = TaskCategory.FINANCE)
            )
        )
        assertEquals(listOf(1L), GlobalSearch.search(data, "مدیر").filter { it.kind == SearchKind.TASK }.map { it.id })
        assertEquals(listOf(2L), GlobalSearch.search(data, "نان").filter { it.kind == SearchKind.TASK }.map { it.id })
        assertEquals(listOf(3L), GlobalSearch.search(data, "مالی").filter { it.kind == SearchKind.TASK }.map { it.id })
    }

    @Test
    fun openTasksComeBeforeCompletedOnes() {
        val data = AppData(
            tasks = listOf(
                task(1, title = "جلسه قدیمی", completed = true),
                task(2, title = "جلسه تازه", completed = false)
            )
        )
        val ids = GlobalSearch.search(data, "جلسه").map { it.id }
        assertEquals(listOf(2L, 1L), ids)
        assertTrue(GlobalSearch.search(data, "جلسه").first().done.not())
        assertTrue(GlobalSearch.search(data, "جلسه").last().done)
    }

    @Test
    fun findsHabitsByNoteAndSkipsArchivedOnes() {
        val data = AppData(
            habits = listOf(
                Habit(id = 1, title = "ورزش", note = "پیاده‌روی صبح"),
                Habit(id = 2, title = "مطالعه", note = "ورزش ذهن"),
                Habit(id = 3, title = "ورزش بایگانی", archived = true)
            )
        )
        val hits = GlobalSearch.search(data, "ورزش").filter { it.kind == SearchKind.HABIT }
        assertEquals(listOf(1L, 2L), hits.map { it.id })
    }

    @Test
    fun findsGoalsByDescription() {
        val data = AppData(
            goals = listOf(
                Goal(id = 1, title = "کاهش وزن", description = "سه بار ورزش در هفته"),
                Goal(id = 2, title = "کتاب", description = "هر ماه یک کتاب")
            )
        )
        val hits = GlobalSearch.search(data, "ورزش").filter { it.kind == SearchKind.GOAL }
        assertEquals(listOf(1L), hits.map { it.id })
        assertEquals("کاهش وزن", hits.first().title)
    }

    @Test
    fun findsNotesByContentAndTagWithPinnedFirst() {
        val data = AppData(
            notes = listOf(
                note(1, "ایده", content = "پروژه جدید", updatedAt = 500),
                note(2, "لیست", content = "پروژه خرید", pinned = true, updatedAt = 100),
                note(3, "برچسب", tag = "پروژه", updatedAt = 300)
            )
        )
        val hits = GlobalSearch.search(data, "پروژه").filter { it.kind == SearchKind.NOTE }
        assertEquals(listOf(2L, 1L, 3L), hits.map { it.id })
    }

    @Test
    fun limitsResultsPerKindButCountsEverything() {
        val tasks = (1L..6L).map { task(it, title = "کار مشترک $it") }
        val data = AppData(tasks = tasks)
        val hits = GlobalSearch.search(data, "مشترک", perKind = 4)
        assertEquals(4, hits.size)
        assertEquals(6, GlobalSearch.count(data, "مشترک"))
    }

    @Test
    fun matchesAcrossAllFourKindsInFixedOrder() {
        val data = AppData(
            tasks = listOf(task(1, title = "ورزش")),
            habits = listOf(Habit(id = 2, title = "ورزش صبح")),
            goals = listOf(Goal(id = 3, title = "ورزش منظم")),
            notes = listOf(note(4, "ورزش"))
        )
        val kinds = GlobalSearch.search(data, "ورزش").map { it.kind }
        assertEquals(listOf(SearchKind.TASK, SearchKind.HABIT, SearchKind.GOAL, SearchKind.NOTE), kinds)
    }

    @Test
    fun normalizationIgnoresArabicLettersAndHalfSpace() {
        val data = AppData(
            notes = listOf(
                note(1, "علی", content = "می‌روم به باشگاه"),
                note(2, "اعداد", content = "جلسه ساعت ۱۲:۳۰")
            )
        )
        assertEquals(listOf(1L), GlobalSearch.search(data, "علي").filter { it.kind == SearchKind.NOTE }.map { it.id })
        assertEquals(listOf(1L), GlobalSearch.search(data, "میروم").filter { it.kind == SearchKind.NOTE }.map { it.id })
        assertEquals(listOf(2L), GlobalSearch.search(data, "12:30").filter { it.kind == SearchKind.NOTE }.map { it.id })
    }

    @Test
    fun noMatchReturnsEmptyList() {
        val data = AppData(tasks = listOf(task(1, "جلسه")))
        assertTrue(GlobalSearch.search(data, "هیچ‌چیز").isEmpty())
    }

    @Test
    fun matchRangesMapBackToOriginalCharacters() {
        val text = "می‌روم به باشگاه"
        val ranges = GlobalSearch.matchRanges(text, "میروم")
        assertEquals(1, ranges.size)
        assertEquals("می‌روم", text.substring(ranges.first().first, ranges.first().last + 1))
    }

    @Test
    fun matchRangesAreEmptyWhenNothingMatches() {
        assertTrue(GlobalSearch.matchRanges("سلام دنیا", "خداحافظ").isEmpty())
        assertTrue(GlobalSearch.matchRanges("سلام", "  ").isEmpty())
    }

    @Test
    fun snippetShowsTextAroundTheMatch() {
        val long = "این یک متن طولانی است که در میانه آن کلمه مهم درباره جلسه هفتگی آمده و بعد ادامه دارد"
        val data = AppData(tasks = listOf(task(1, "پیگیری", notes = long)))
        val hit = GlobalSearch.search(data, "جلسه").first()
        assertTrue(hit.snippet.contains("جلسه"))
        assertTrue(hit.snippet.length < long.length)
    }

    @Test
    fun taskMetaCarriesCategoryAndDate() {
        val data = AppData(tasks = listOf(task(1, "کار اداری", category = TaskCategory.WORK, due = today)))
        val hit = GlobalSearch.search(data, "اداری").first()
        assertTrue(hit.meta.contains("کار"))
        assertTrue(hit.meta.contains("امروز"))
        assertFalse(hit.meta.isBlank())
    }
}
