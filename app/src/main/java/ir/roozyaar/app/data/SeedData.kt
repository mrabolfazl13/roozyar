package ir.roozyaar.app.data

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

object SeedData {
    fun insert(db: SQLiteDatabase) {
        val today = PersianDate.todayEpochDay()
        val now = System.currentTimeMillis()
        val hour = 3_600_000L

        val tasks = listOf(
            arrayOf<Any?>(1L, "مطالعه صبحگاهی", "بیست دقیقه کتاب خواندن، بدون گوشی.", today, "07:30", "MEDIUM", "LEARNING", 1, now - 4 * hour, 0),
            arrayOf<Any?>(2L, "جلسه تیم محصول", "مرور نقشه راه هفته و بازخورد طراحی.", today, "09:00", "HIGH", "WORK", 1, now - 2 * hour, 1),
            arrayOf<Any?>(3L, "بازبینی طراحی روزیار", "بررسی صفحه داشبورد در حالت روشن و تاریک.", today, "11:30", "HIGH", "WORK", 0, null, 2),
            arrayOf<Any?>(4L, "پیاده‌روی و هوای تازه", "حداقل ۲۰ دقیقه بیرون از خانه.", today, "14:00", "MEDIUM", "HEALTH", 0, null, 3),
            arrayOf<Any?>(5L, "خرید هدیه برای سارا", "یک دفتر کوچک و یک شمع معطر.", today, "16:30", "LOW", "PERSONAL", 0, null, 4),
            arrayOf<Any?>(6L, "نوشتن سه خط ژورنال", "امروز چه چیزی حال را بهتر کرد؟", today, "19:00", "LOW", "PERSONAL", 0, null, 5),
            arrayOf<Any?>(7L, "تماس با مادرم", "", today, "20:30", "MEDIUM", "PERSONAL", 0, null, 6),
            arrayOf<Any?>(8L, "آماده کردن ارائه هفته", "سه اسلاید اصلی و یک دموی کوتاه.", today + 1, "10:00", "HIGH", "WORK", 0, null, 7),
            arrayOf<Any?>(9L, "تمدید اشتراک باشگاه", "", today + 2, null, "LOW", "HEALTH", 0, null, 8),
            arrayOf<Any?>(10L, "پرداخت قبض اینترنت", "", today - 1, null, "HIGH", "FINANCE", 0, null, 9),
            arrayOf<Any?>(11L, "مرور یادداشت‌های کتاب", "خلاصه فصل سوم را کامل کن.", today + 3, "21:00", "MEDIUM", "LEARNING", 0, null, 10),
            arrayOf<Any?>(12L, "تنظیم بودجه ماه", "", today + 4, null, "MEDIUM", "FINANCE", 0, null, 11)
        )
        for (t in tasks) {
            db.insert("tasks", null, ContentValues().apply {
                put("id", t[0] as Long)
                put("title", t[1] as String)
                put("notes", t[2] as String)
                put("dueDate", t[3] as Long)
                put("dueTime", t[4] as String?)
                put("priority", t[5] as String)
                put("category", t[6] as String)
                put("completed", t[7] as Int)
                put("completedAt", t[8] as Long?)
                put("createdAt", now - ((t[9] as Int) * 86_400_000L))
                put("sortOrder", t[9] as Int)
                put("goalId", if ((t[9] as Int) == 2 || (t[9] as Int) == 5) 1L else null)
            })
        }

        val habits = listOf(
            arrayOf<Any?>(1L, "تمرین تنفس", "پنج دقیقه تنفس آرام، پیش از شروع کار.", "🌿", "LAVENDER", 7, 0),
            arrayOf<Any?>(2L, "مطالعه ۲۰ دقیقه", "هر روز کمی خواندن، بی‌قید و شرط.", "📖", "INDIGO", 7, 1),
            arrayOf<Any?>(3L, "نوشیدن آب", "شش لیوان در طول روز.", "💧", "MINT", 7, 2),
            arrayOf<Any?>(4L, "پیاده‌روی", "حداقل ۱۵ دقیقه قدم زدن.", "🚶", "AMBER", 5, 3)
        )
        for (h in habits) {
            db.insert("habits", null, ContentValues().apply {
                put("id", h[0] as Long)
                put("title", h[1] as String)
                put("note", h[2] as String)
                put("emoji", h[3] as String)
                put("color", h[4] as String)
                put("targetPerWeek", h[5] as Int)
                put("createdAt", now - 70L * 86_400_000L)
                put("archived", 0)
                put("sortOrder", h[6] as Int)
            })
        }
        for (habitId in 1L..4L) {
            for (offset in 0..34) {
                val day = today - offset
                val done = when (habitId) {
                    1L -> offset <= 1 || offset % 3 != 2
                    2L -> offset % 2 == 0 || offset == 7
                    3L -> offset % 4 != 3
                    else -> offset % 3 == 0 || offset == 4
                }
                if (done) {
                    db.insertWithOnConflict("habit_logs", null, ContentValues().apply {
                        put("habitId", habitId)
                        put("epochDay", day)
                    }, SQLiteDatabase.CONFLICT_REPLACE)
                }
            }
        }

        val goals = listOf(
            arrayOf<Any?>(1L, "راه‌اندازی نسخه اول روزیار", "ساخت یک اپلیکیشن آرام، شخصی و واقعاً کاربردی برای مدیریت روز.", today + 45, "INDIGO", "WORK", 0),
            arrayOf<Any?>(2L, "سلامت و انرژی پایدار", "عادت‌های کوچک روزانه برای خواب، حرکت و تغذیه.", today + 90, "EMERALD", "HEALTH", 1),
            arrayOf<Any?>(3L, "یادگیری زبان انگلیسی", "رسیدن به سطح گفت‌وگوی روزمره با تمرین کوتاه روزانه.", today + 120, "AMBER", "LEARNING", 2)
        )
        for (g in goals) {
            db.insert("goals", null, ContentValues().apply {
                put("id", g[0] as Long)
                put("title", g[1] as String)
                put("description", g[2] as String)
                put("targetDate", g[3] as Long)
                put("color", g[4] as String)
                put("category", g[5] as String)
                put("createdAt", now - 40L * 86_400_000L)
                put("archived", 0)
                put("sortOrder", g[6] as Int)
            })
        }
        val milestones = listOf(
            arrayOf<Any?>(1L, 1L, "پایان طراحی سیستم دیزاین", 1, 0),
            arrayOf<Any?>(2L, 1L, "پیاده‌سازی داشبورد و وظایف", 1, 1),
            arrayOf<Any?>(3L, 1L, "تکمیل عادت‌ها و اهداف", 1, 2),
            arrayOf<Any?>(4L, 1L, "آزمون با ده کاربر واقعی", 0, 3),
            arrayOf<Any?>(5L, 1L, "انتشار نسخه آزمایشی", 0, 4),
            arrayOf<Any?>(6L, 2L, "خواب منظم هفت ساعت", 1, 0),
            arrayOf<Any?>(7L, 2L, "سه وعده سبزیجات در روز", 0, 1),
            arrayOf<Any?>(8L, 2L, "پیاده‌روی صبحگاهی", 1, 2),
            arrayOf<Any?>(9L, 3L, "ثبت‌نام در دوره گفت‌وگو", 1, 0),
            arrayOf<Any?>(10L, 3L, "تمرین روزانه ۱۵ دقیقه", 0, 1),
            arrayOf<Any?>(11L, 3L, "تماشای یک فیلم بدون زیرنویس", 0, 2)
        )
        for (m in milestones) {
            db.insert("milestones", null, ContentValues().apply {
                put("id", m[0] as Long)
                put("goalId", m[1] as Long)
                put("title", m[2] as String)
                put("done", m[3] as Int)
                put("sortOrder", m[4] as Int)
            })
        }

        val notes = listOf(
            arrayOf<Any?>(1L, "سه ایده برای آرام‌تر شدن روز", "۱. صبح‌ها ده دقیقه بدون گوشی.\n۲. یک کار مهم، نه ده کار.\n۳. شب‌ها سه خط بنویس، نه یک صفحه.", "LAVENDER", 1, "ایده", 0),
            arrayOf<Any?>(2L, "فهرست کتاب‌های پاییز", "• عادت‌های اتمی\n• هنر ظریف بی‌خیالی\n• چهار هزار هفته\n• وقتی نفس هوا باشد", "AMBER", 1, "کتاب", 1),
            arrayOf<Any?>(3L, "روزنوشت: قدم‌های کوچک", "امروز فهمیدم که نظم، سخت‌گیری نیست. نظم یعنی مهربانی با آینده خودم. یک قدم کوچک هم قدم است.", "MINT", 0, "روزنوشت", 2),
            arrayOf<Any?>(4L, "ایده‌های جلسه طراحی", "• هدر داشبورد باید شخصی باشد\n• نمودار پیشرفت، قلب صفحه است\n• رنگ‌های آرام، بدون هیاهو\n• تعامل عادت‌ها باید لذت‌بخش باشد", "INDIGO", 0, "کار", 3),
            arrayOf<Any?>(5L, "خرید هفته", "نان، پنیر، سبزی، میوه، قهوه، یک شمع کوچک برای میز کار.", "CORAL", 0, "خانه", 4)
        )
        for (n in notes) {
            db.insert("notes", null, ContentValues().apply {
                put("id", n[0] as Long)
                put("title", n[1] as String)
                put("content", n[2] as String)
                put("color", n[3] as String)
                put("pinned", n[4] as Int)
                put("tag", n[5] as String)
                put("createdAt", now - ((n[6] as Int) * 86_400_000L) - hour)
                put("updatedAt", now - ((n[6] as Int) * 86_400_000L))
            })
        }

        val focusMinutes = listOf(50, 25, 75, 45, 25, 90, 50, 25, 60, 0, 75, 45, 25, 50)
        for (i in focusMinutes.indices) {
            val minutes = focusMinutes[i]
            if (minutes > 0) {
                db.insert("focus_sessions", null, ContentValues().apply {
                    put("startedAt", now - i * 86_400_000L - 5 * hour)
                    put("minutes", minutes)
                    put("completed", 1)
                    put("label", if (i % 3 == 0) "طراحی روزیار" else "تمرکز عمیق")
                })
            }
        }
    }
}
