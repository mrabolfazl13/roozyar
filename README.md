# روزیار · Roozyar

روزیار یک اپلیکیشن اندروید فارسی و راست‌به‌چپ برای مدیریت آرام کارها، عادت‌ها، هدف‌ها، یادداشت‌ها و زمان تمرکز است. رابط کاربری از صفر طراحی شده و به‌جای ظاهر پیش‌فرض Material، از یک زبان بصری اختصاصی الهام‌گرفته از صفحه‌آرایی مجله، لایه‌های نرم و فرم‌های آلی استفاده می‌کند.

![Android](https://img.shields.io/badge/Android-26%2B-38386C) ![Kotlin](https://img.shields.io/badge/Kotlin-2.3-A495D9) ![Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202025.08-4FCFAD)

## تجربه محصول

- **۱۸ صفحه مستقل** با مسیرهای واقعی ناوبری و حالت‌های خالی، خطا، جست‌وجوی بدون نتیجه، تکمیل‌شده، فهرست پر و محدود.
- **کاملاً فارسی و RTL**، مستقل از زبان دستگاه؛ همه تاریخ‌ها شمسی و همه اعداد فارسی‌اند.
- **داده واقعی و ماندگار** روی SQLite؛ هیچ حساب، سرور یا ارسال داده‌ای وجود ندارد.
- **طراحی سفارشی**: پالت گرم کاغذی، هدرهای ادیتوریال، کارت‌های لایه‌ای، حلقه‌های پیشرفت و نمودارهای Canvas.
- **تعامل‌های واقعی**: جست‌وجو، فیلتر، کشیدن برای حذف، بازگردانی، تأیید حذف، شیت‌های سفارشی، انتخابگر تاریخ و ساعت جلالی، میان‌بر ساخت سریع و FAB وابسته به زمینه.
- **تم روشن/تاریک/سیستم**، چهار رنگ تأکیدی، اندازه نوشته، کاهش حرکت، لرزش لمسی و ذخیره تنظیمات.
- **یادآورهای محلی** با احترام به ساعات سکوت، اعلان آزمایشی و زمان‌بندی مجدد پس از بوت.
- **پشتیبان‌گیری JSON** با فایل واقعی، بازیابی، کپی متن و گزارش نتیجه.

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
| ۱۸ | درباره روزیار | `about` |

## معماری

```text
app/src/main/java/ir/roozyaar/app/
├── MainActivity.kt              # edge-to-edge + ViewModel + تم
├── AppViewModel.kt              # وضعیت اپ، CRUD، پیام‌ها، تنظیمات
├── data/
│   ├── Models.kt                # Task, Habit, Goal, Note, FocusSession, AppData
│   ├── RoozyaarDatabase.kt      # SQLiteOpenHelper و اسکیمای هفت جدول
│   ├── RoozyaarRepository.kt    # خواندن/نوشتن، جست‌وجو، پشتیبان، بازیابی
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

`RoozyaarButton` · `RoozyaarIconButton` · `RoozyaarProgressRing` · `RoozyaarTaskItem` · `RoozyaarHabitCard` · `RoozyaarGoalCard` · `RoozyaarTimeline` · `RoozyaarBottomBar` · `RoozyaarBottomSheet` · `RoozyaarDialog` · `RoozyaarDatePicker` · `RoozyaarTextField` · `RoozyaarChip` · `RoozyaarEmptyState` · `RoozyaarStatisticsChart`

جزئیات توکن‌ها، سفرهای کاربر و ماتریس حالت‌ها در [DESIGN.md](DESIGN.md) آمده است.

## اجرا

پیش‌نیازها: JDK 17، Android SDK 36 و Build Tools 36.1.0.

```bash
# Linux / macOS
./gradlew :app:assembleDebug

# Windows
.\gradlew.bat :app:assembleDebug
```

فایل خروجی:

```text
app/build/outputs/apk/debug/app-debug.apk
```

اگر SDK در مسیر غیرپیش‌فرض است، `sdk.dir` را در `local.properties` تنظیم کنید. این فایل و پوشه‌های `build` در Git نادیده گرفته می‌شوند.

### وضعیت کیفیت

- `:app:assembleDebug` با موفقیت اجرا می‌شود.
- `:app:lintDebug` بدون خطای مسدودکننده اجرا شده است؛ هشدارهای باقی‌مانده مربوط به نسخه‌های جدید کتابخانه‌ها و پیشنهادهای سبک Kotlin/Compose هستند.
- بازبینی روی دستگاه واقعی یا شبیه‌ساز در این محیط انجام نشده است، چون پلتفرم‌تولز و شبیه‌ساز نصب نیستند؛ صفحه‌ها از نظر کامپایل، مسیرها و منطق داده بررسی شده‌اند.

## حریم خصوصی

روزیار هیچ داده‌ای را به سرور ارسال نمی‌کند. تنها دسترسی‌های اعلام‌شده در مانیفست، اعلان محلی و زمان‌بندی مجدد پس از راه‌اندازی دستگاه است. فایل پشتیبان فقط با انتخاب خود کاربر از Storage Access Framework خوانده یا نوشته می‌شود.

## اعتبارها

- قلم [Vazirmatn](https://github.com/rastikerdar/vazirmatn) با مجوز SIL Open Font License 1.1؛ متن مجوز در `app/src/main/assets/OFL-Vazirmatn.txt`.
- طراحی، پیاده‌سازی و متن‌های فارسی: روزیار.
