# معماری روزیار

## نمای کلی

روزیار یک اپلیکیشن اندروید تک‌ماژوله با Kotlin و Jetpack Compose است. داده‌های کاربر کاملاً محلی‌اند و هیچ Backend، حساب کاربری یا Analytics وجود ندارد. تنها ارتباط شبکه‌ای، دریافت یک مانیفست عمومی و امضاشده به‌روزرسانی در Build ریلیز است.

```text
MainActivity
  └─ AppViewModel (StateFlow<AppData>، عملیات CRUD، پیام‌ها، تنظیمات)
       ├─ RoozyaarRepository
       │    ├─ RoozyaarDatabase (SQLiteOpenHelper، نسخه ۱)
       │    └─ Backup JSON (export/import)
       ├─ SettingsStore (SharedPreferences + StateFlow)
       └─ ReminderScheduler (AlarmManager)

domain/
  └─ DailyIntelligence: امتیازدهی، اولویت‌بندی و پیشنهاد روز با قاعده قطعی

ui/
  ├─ AppShell: NavHost، BottomBar، FAB، Snackbar
  ├─ theme: Palette، Type، Background، RTL
  ├─ components: دیزاین‌سیستم اختصاصی
  └─ screens: ۱۸ صفحه
```

## لایه‌ها

- **UI**: Compose؛ صفحه‌ها داده و اکشن‌ها را از `AppViewModel` می‌گیرند. ناوبری با Navigation Compose و مسیرهای رشته‌ای انجام می‌شود.
- **State**: `AppViewModel` کل `AppData` را در `StateFlow` نگه می‌دارد و پس از هر تغییر، از Repository بازخوانی می‌کند.
- **Data**: `RoozyaarRepository` کوئری‌های SQL و نگاشت Cursor به مدل‌ها را انجام می‌دهد. پشتیبان‌گیری JSON در همین لایه است.
- **Settings**: `SettingsStore` روی SharedPreferences؛ شامل تم، رنگ، اندازه نوشته، اعلان و آخرین پشتیبان.
- **Notifications**: `ReminderScheduler` با AlarmManager؛ `ReminderReceiver` اعلان می‌سازد و `BootReceiver` پس از بوت دوباره زمان‌بندی می‌کند.
- **Update**: `UpdateViewModel` در startup یک بررسی بی‌صدا انجام می‌دهد. `UpdateRepository` فقط HTTPS را می‌پذیرد، اندازه پاسخ را محدود می‌کند و مانیفست را پیش از اعتماد به هر فیلد با کلید عمومی داخل APK تأیید می‌کند. سیاست‌ها در `UpdatePolicyEngine` خالص و بدون وابستگی اندروید هستند. مقصد نهایی فقط صفحه رسمی بازار است؛ هیچ APKای دانلود یا نصب نمی‌شود. در Build دیباگ بررسی غیرفعال است.

## تصمیم‌های فعلی و انحراف از سند مرجع

| موضوع | سند مرجع | پیاده‌سازی فعلی | وضعیت |
|---|---|---|---|
| ماژول‌بندی | core/feature/domain/data | تک‌ماژول `app` | انحراف آگاهانه برای نسخه ۱ |
| دیتابیس | Room | SQLiteOpenHelper دستی | انحراف؛ مهاجرت به Room در برنامه نیست تا نیاز واقعی اثبات شود |
| DI | Hilt | ساخت مستقیم در `MainActivity`/`AppViewModel` | انحراف |
| پس‌زمینه | WorkManager | AlarmManager | کافی برای یادآورهای ساده |
| ویجت | Glance | ندارد | باقی‌مانده |
| هوش | موتورهای محلی | `DailyIntelligence` قاعده‌محور | بخشی؛ برنامه‌ریز/بازتوزیع باقی‌مانده |
| به‌روزرسانی | سرور اختصاصی/فروشگاه | مانیفست امضاشده در GitHub Pages + انتقال به بازار | آگاهانه؛ بدون دانلود مستقیم APK |

## قواعد

- هیچ داده کاربر، پایگاه داده یا شناسه‌ای از دستگاه خارج نمی‌شود؛ تنها درخواست شبکه، مانیفست عمومی به‌روزرسانی بدون داده کاربر است.
- همه تاریخ‌ها با `PersianDate` و همه اعداد نمایشی با ارقام فارسی‌اند.
- صفحه‌ها نباید Mock داشته باشند؛ هر دکمه باید به Repository یا ناوبری واقعی وصل باشد.
- تغییر اسکیمای SQLite باید با افزایش نسخه و `onUpgrade` صریح همراه باشد.
- Build و تست Buildمحور فقط در GitHub Actions.

## ریسک‌ها

1. نگه‌داشتن کل داده در حافظه برای کاربران با هزاران رکورد مقیاس‌پذیر نیست.
2. `SQLiteOpenHelper` بدون Foreign Key و مهاجرت، ریسک ناسازگاری دارد.
3. نبود آزمون Instrumentation یعنی رفتار واقعی دستگاه تأیید نشده است.
4. وابستگی به AlarmManager در حالت Doze نیازمند آزمون دستگاه واقعی است.