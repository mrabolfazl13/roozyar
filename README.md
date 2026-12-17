# روزکاو · Roozkav

روزکاو یک اپلیکیشن اندروید فارسی و راست‌به‌چپ برای مدیریت آرام کارها، عادت‌ها، هدف‌ها، یادداشت‌ها و زمان تمرکز است. رابط کاربری از صفر طراحی شده و به‌جای ظاهر پیش‌فرض Material، از یک زبان بصری اختصاصی الهام‌گرفته از صفحه‌آرایی مجله، لایه‌های نرم و فرم‌های آلی استفاده می‌کند.

![Android](https://img.shields.io/badge/Android-26%2B-38386C) ![Kotlin](https://img.shields.io/badge/Kotlin-2.3-A495D9) ![Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202025.08-4FCFAD)

## تجربه محصول

- **۱۸ صفحه مستقل** با مسیرهای واقعی ناوبری و حالت‌های خالی، خطا، جست‌وجوی بدون نتیجه، تکمیل‌شده، فهرست پر و محدود.
- **کاملاً فارسی و RTL**، مستقل از زبان دستگاه؛ همه تاریخ‌ها شمسی و همه اعداد فارسی‌اند.
- **داده واقعی و ماندگار** روی SQLite؛ هیچ حساب، سرور یا ارسال داده‌ای وجود ندارد.
- **طراحی سفارشی**: پالت گرم کاغذی، هدرهای ادیتوریال، کارت‌های لایه‌ای، حلقه‌های پیشرفت و نمودارهای Canvas.
- **تعامل‌های واقعی**: جست‌وجو، فیلتر، کشیدن برای حذف، بازگردانی، تأیید حذف، شیت‌های سفارشی، انتخابگر تاریخ و ساعت جلالی، میان‌بر ساخت سریع و FAB وابسته به زمینه.
- **تم روشن/تاریک/سیستم**، شش رنگ تأکیدی، اندازه نوشته، کاهش حرکت، لرزش لمسی و ذخیره تنظیمات.
- **یادآورهای محلی** با احترام به ساعات سکوت، اعلان آزمایشی و زمان‌بندی مجدد پس از بوت.
- **پشتیبان‌گیری JSON** با فایل واقعی، بازیابی، کپی متن و گزارش نتیجه.
- **به‌روزرسانی امن و بی‌سرور**: بررسی خودکار مانیفست امضاشده در GitHub Pages، دیالوگ اختیاری یا صفحه اجباری، و انتقال به صفحه رسمی بازار. روزکاو هیچ APKای دانلود یا نصب نمی‌کند.
- **پیشنهاد امروز** با موتور قاعده‌محور و دلیل قابل توضیح؛ اولویت عقب‌افتاده‌ها، حفظ زنجیره عادت و هشدار هدف نزدیک.
- **ویجت «امروز من» روی صفحه اصلی** با کارهای باز امروز، شمارنده انجام‌شده، دقایق تمرکز و زنجیره عادت؛ تیک‌زدن هر کار مستقیم از ویجت.
- **جست‌وجوی سراسری** در کارها، عادت‌ها، هدف‌ها و یادداشت‌ها با هایلایت نتیجه و تحمل املای فارسی.
- **کارهای تکرارشونده** روزانه، هفتگی و ماهانه؛ انجام هر کار، تکرار بعدی را خودکار می‌سازد.

## صفحه‌ها

| # | صفحه | مسیر |
|---|------|------|
| ۱ | داشبورد | `home` |
| ۲ | وظایف | `tasks` |
| ۳ | جزئیات/ساخت کار | `task/{taskId}` |
| ۴ | تقویم | `calendar` |
| ۵ | عادت‌ها | `habits` |
| ۶ | جزئیات/ساخت عادت | `habit/{habitId}` |
| ۷ | هدف‌ها | `goals` |
| ۸ | جزئیات/ساخت هدف | `goal/{goalId}` |
| ۹ | یادداشت‌ها | `notes` |
| ۱۰ | ویرایشگر یادداشت | `note/{noteId}` |
| ۱۱ | تمرکز | `focus` |
| ۱۲ | آمار | `stats` |
| ۱۳ | پروفایل | `profile` |
| ۱۴ | تنظیمات | `settings` |
| ۱۵ | تنظیمات اعلان | `notifications` |
| ۱۶ | ظاهر و دسترس‌پذیری | `appearance` |
| ۱۷ | پشتیبان‌گیری و بازیابی | `backup` |
| ۱۸ | درباره روزکاو | `about` |

## معماری

```text
app/src/main/java/ir/roozkav/app/
├── MainActivity.kt              # edge-to-edge + ViewModel + تم
├── AppViewModel.kt              # وضعیت اپ، CRUD، پیام‌ها، تنظیمات
├── core/update/                 # SemVer، CanonicalJson، تأیید امضای مانیفست
├── data/update/                 # دریافت مانیفست HTTPS و بازکردن بازار
├── data/
│   ├── Models.kt                # Task, Habit, Goal, Note, FocusSession, AppData
│   ├── RoozkavDatabase.kt      # SQLiteOpenHelper و اسکیمای هفت جدول
│   ├── RoozkavRepository.kt    # خواندن/نوشتن، جست‌وجو، پشتیبان، بازیابی
│   ├── SeedData.kt              # داده نمونه فقط در اجرای اول
│   ├── AppSettings.kt           # SharedPreferences و StateFlow تنظیمات
│   └── PersianDate.kt           # تبدیل و قالب‌بندی جلالی بدون وابستگی خارجی
├── notifications/               # AlarmManager، Receiver روزانه/هفتگی و Boot
└── ui/
    ├── theme/                   # توکن‌ها، تایپوگرافی وزیرمتن، پس‌زمینه، RTL
    ├── components/              # دیزاین‌سیستم و کامپوننت‌های سفارشی
    ├── navigation/Routes.kt
    ├── AppShell.kt              # NavHost، نوار پایین، FAB، Snackbar
    └── screens/                 # ۱۸ صفحه
```

### ذخیره‌سازی

- SQLite محلی با جدول‌های `tasks`، `habits`، `habit_logs`، `goals`، `milestones`، `notes` و `focus_sessions`.
- تنظیمات در `SharedPreferences` و با `StateFlow` به Compose منتقل می‌شود.
- پس از «پاک کردن همه داده‌ها»، داده نمونه دوباره ساخته نمی‌شود؛ نشانگر اجرای اول جداگانه نگه‌داری می‌شود.
- پشتیبان JSON شامل همه موجودیت‌هاست و بازیابی به‌صورت تراکنشی انجام می‌شود.

## دیزاین‌سیستم

کامپوننت‌های اصلی در `ui/components` قرار دارند و همه با نام‌های خواسته‌شده پیاده شده‌اند:

`RoozkavButton` · `RoozkavIconButton` · `RoozkavProgressRing` · `RoozkavTaskItem` · `RoozkavHabitCard` · `RoozkavGoalCard` · `RoozkavTimeline` · `RoozkavBottomBar` · `RoozkavBottomSheet` · `RoozkavDialog` · `RoozkavDatePicker` · `RoozkavTextField` · `RoozkavChip` · `RoozkavEmptyState` · `RoozkavStatisticsChart`

جزئیات توکن‌ها، سفرهای کاربر و ماتریس حالت‌ها در [DESIGN.md](DESIGN.md) آمده است.

## ساخت و انتشار

Build و تست Buildمحور فقط در GitHub Actions اجرا می‌شوند. اجرای محلی Gradle برای ساخت APK/AAB مجاز نیست.

- **Android CI**: تست واحد، Lint و APK دیباگ — [Workflow](https://github.com/mrabolfazl13/roozyar/actions/workflows/android-ci.yml)
- **Quality Check**: اعتبارسنجی Wrapper، ممنوعیت Commit شدن Keystore و Lint — [Workflow](https://github.com/mrabolfazl13/roozyar/actions/workflows/quality-check.yml)
- **Android Release**: APK و AAB — [Workflow](https://github.com/mrabolfazl13/roozyar/actions/workflows/android-release.yml)
- **Publish signed update manifest**: امضا و انتشار مانیفست روی GitHub Pages — [Workflow](https://github.com/mrabolfazl13/roozyar/actions/workflows/publish-update.yml)

نسخه ۱.۲.۰ روی [GitHub Releases](https://github.com/mrabolfazl13/roozyar/releases/tag/v1.2.0) منتشر شده و APK، AAB و فایل `.bin` کافه‌بازار برای دانلود کاربران موجود است. خروجی‌های هر اجرا هم در بخش Artifacts همان اجرا قابل دانلوداند. برای امضای Release در CI باید این Secretها تنظیم شوند:

`ROOZYAR_KEYSTORE_BASE64` · `ROOZYAR_KEYSTORE_PASSWORD` · `ROOZYAR_KEY_ALIAS` · `ROOZYAR_KEY_PASSWORD`

برای انتشار مانیفست به‌روزرسانی، Secret جداگانه `UPDATE_SIGNING_PRIVATE_KEY_PEM` لازم است. کلید عمومی داخل برنامه در `app/src/main/res/raw/update_public_key.pem` قرار دارد و کلید خصوصی هرگز Commit نمی‌شود. جزئیات در [updates/README.md](updates/README.md).

بدون Secretهای امضا، خروجی Release بدون امضا تولید می‌شود و انتشار مانیفست متوقف می‌شود.

### بستهٔ کافه‌بازار

خروجی‌های فروشگاهی در [store/bazaar](store/bazaar/README.md) آماده شده‌اند: آیکون ۵۱۲×۵۱۲، سربرگ ۱۴۴۰×۵۷۶، نام، توضیح کوتاه ۵۸ کاراکتری، توضیحات کامل، سیاست حریم خصوصی و هفت اسکرین‌شات ۱۰۸۰×۲۱۶۰ (بازسازی HTML از رابط Compose). فایل `.bin` بازار هنگام Release امضاشده در CI ساخته می‌شود و کنار AAB آپلود می‌شود.

### وضعیت کیفیت

- ۷۲ آزمون واحد (تقویم، موتور پیشنهاد، SemVer، سیاست به‌روزرسانی، تأیید مانیفست، زمان یادآور، تکرار، جست‌وجو و ویجت) و ۱۶ آزمون Instrumentation (مهاجرت دیتابیس، مخزن و Compose) روی Emulator API 30 در CI اجرا می‌شوند.
- `lintDebug` بدون خطای مسدودکننده اجرا می‌شود.
- APK دیباگ، APK ریلیز و AAB در CI تولید می‌شوند.
- آزمون سفر کامل UI و بازبینی روی دستگاه واقعی هنوز انجام نشده است.

## مستندات

- [وضعیت فعلی](CURRENT_STATE.md)
- [پیگیری کارها](TASK_TRACKER.md)
- [معماری](ARCHITECTURE.md)
- [سیستم طراحی](DESIGN_SYSTEM.md)
- [مشخصات صفحه‌ها](SCREEN_SPECIFICATIONS.md)
- [اسکیمای دیتابیس](DATABASE_SCHEMA.md)
- [موتور هوشمند](INTELLIGENCE_ENGINE.md)
- [گزارش تست](TEST_REPORT.md)
- [گزارش عملکرد](PERFORMANCE_REPORT.md)
- [چک‌لیست انتشار](RELEASE_CHECKLIST.md)
- [سامانه به‌روزرسانی](updates/README.md)

## حریم خصوصی

روزکاو هیچ داده کاربر، پایگاه داده، عادت یا شناسه‌ای را به سرور ارسال نمی‌کند. تنها درخواست شبکه، دریافت مانیفست عمومی به‌روزرسانی از GitHub Pages در Build ریلیز است؛ این درخواست هیچ داده کاربر را همراه ندارد. اعلان محلی، زمان‌بندی مجدد پس از بوت و بازکردن صفحه بازار از دسترسی‌های اعلام‌شده‌اند. فایل پشتیبان فقط با انتخاب خود کاربر از Storage Access Framework خوانده یا نوشته می‌شود.



سیاست کامل حریم خصوصی: [mrabolfazl13.github.io/roozyar/privacy.html](https://mrabolfazl13.github.io/roozyar/privacy.html). پشتیبان‌گیری خودکار سیستم‌عامل نیز در Manifest غیرفعال شده است.

روزکاو مجوز `REQUEST_INSTALL_PACKAGES` ندارد و هیچ APKای دانلود یا نصب نمی‌کند. به‌روزرسانی فقط با انتقال به صفحه رسمی برنامه در بازار انجام می‌شود.

## اعتبارها

- قلم [Vazirmatn](https://github.com/rastikerdar/vazirmatn) با مجوز SIL Open Font License 1.1؛ متن مجوز در `app/src/main/assets/OFL-Vazirmatn.txt`.
- طراحی، پیاده‌سازی و متن‌های فارسی: روزکاو.
