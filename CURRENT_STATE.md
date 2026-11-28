# وضعیت فعلی روزیار

آخرین به‌روزرسانی: ۷ آذر ۱۴۰۵ (2026-11-28)
آخرین Commit کد: `62faa78` — `test: verify publisher-signed manifest fixture`
آخرین وضعیت GitHub Actions: **سبز** — Android CI و Quality Check با آزمون‌های به‌روزرسانی و Fixture امضای واقعی.

## فاز فعلی

فاز ۰ (زیرساخت و CI) تکمیل شده است. فازهای ۲ و ۳ (کارها، عادت‌ها، هدف‌ها، یادداشت‌ها، تمرکز) در نسخه ۱.۰.۰ پیاده‌سازی شده‌اند. فاز ۴ فقط در حد موتور اولیه پیشنهاد روزانه پیش رفته و برنامه‌ریز/بازتوزیع هنوز وجود ندارند. فاز ۵ فقط شامل یادآورها است. سامانه به‌روزرسانی امضاشده به‌صورت کامل در کد اضافه شده و با Fixture امضاشده توسط ابزار انتشار تأیید شده است، اما انتشار عمومی اولین مانیفست هنوز نیازمند تنظیم Secret و Pages است.

## تکمیل‌شده و تأییدشده

- ۱۸ مسیر ناوبری واقعی و ۱۸ صفحه Compose با حالت‌های خالی، پر، جست‌وجوی بدون نتیجه و تأیید حذف.
- CRUD پایدار کارها، عادت‌ها، هدف‌ها و گام‌ها، یادداشت‌ها و جلسات تمرکز روی SQLite محلی.
- تقویم شمسی مستقل از کتابخانه خارجی، اعداد فارسی، تاریخ و ساعت جلالی.
- طراحی اختصاصی روشن/تاریک، چهار رنگ تأکیدی، مقیاس نوشته، کاهش حرکت و لرزش لمسی.
- پشتیبان JSON و بازیابی تراکنشی با گزارش نتیجه.
- یادآورهای محلی با AlarmManager، احترام به ساعات سکوت و زمان‌بندی مجدد پس از بوت.
- Workflowهای CI، Quality Check و Release؛ تولید APK دیباگ، APK ریلیز و AAB در GitHub Actions.
- ۳۴ آزمون واحد: ۸ تقویم، ۸ موتور پیشنهاد، ۵ SemVer، ۷ سیاست به‌روزرسانی و ۶ تأیید مانیفست (شامل Fixture امضاشده با ابزار Python). تشخیص سال کبیسه یک باگ واقعی را آشکار و اصلاح کرد.
- ۹ آزمون Instrumentation: ۵ دیتابیس، ۱ کارت پیشنهاد و ۳ پوشش به‌روزرسانی اختیاری/اجباری/بازار روی Emulator API 30.
- کارت «پیشنهاد امروز» با موتور قطعی و قابل توضیح: اولویت عقب‌افتادگی، اهمیت، موعد و هدف؛ محافظت از زنجیره عادت؛ هشدار هدف نزدیک و پیشنهاد تمرکز.
- **به‌روزرسانی خودکار و امن**: بررسی بی‌صدای مانیفست امضاشده در startup، دیالوگ اختیاری، صفحه تمام‌صفحه اجباری، بررسی دستی از تنظیمات، امضای RSA-3072/SHA-256، سیاست‌های optional/minimum_version/forced و محدودسازی مقصد به صفحه رسمی بازار.
- ابزار انتشار `tools/update_manager.py`، رجیستری محصول، Schema و Workflow `publish-update.yml` برای امضا و انتشار روی GitHub Pages.

## در حال انجام

- انتشار اولین مانیفست و تنظیم Secret/Pages.
- به‌روزرسانی مستندات مدیریت پروژه و ثبت شکاف‌ها.

## باقی‌مانده (به ترتیب اولویت)

1. **P0 — انتشار اولین مانیفست**: تنظیم Secret `UPDATE_SIGNING_PRIVATE_KEY_PEM`، فعال‌کردن GitHub Pages روی شاخه `gh-pages` و اجرای Workflow پس از انتشار APK در بازار.
2. **P0 — امضای CI**: افزودن چهار Secret امن برای Keystore تا خروجی Release واقعاً امضاشده باشد.
3. **P0 — آزمون UI**: سفرهای Compose بیشتر و اسکرین‌شات روی Emulator در CI.
4. **P1 — تکمیل موتور هوشمند**: Daily Planner، Workload Balancer، Smart Rescheduler و آزمون سناریوهای بیشتر برای Priority Engine.
5. **P1 — چرخه روزانه**: Daily Briefing، Daily Review، Weekly Review و مود ژورنال.
6. **P1 — جست‌وجوی سراسری** میان کارها، عادت‌ها، هدف‌ها و یادداشت‌ها.
7. **P2 — گزارش ماهانه، Life Timeline، ویجت Glance، Habit Garden و Achievement.**
8. **P2 — بازبینی بصری صفحه‌به‌صفحه با اسکرین‌شات CI و اصلاح RTL/دسترس‌پذیری.**

## مشکلات شناخته‌شده

- معماری فعلی تک‌ماژوله و مستقیم است: `SQLiteOpenHelper`، `SharedPreferences` و `AppViewModel`. از Room، Hilt، WorkManager و Glance استفاده نشده است.
- `onUpgrade` دیتابیس خالی است؛ هر تغییر اسکیما نیازمند مهاجرت صریح است.
- اسکرین‌شات خودکار و آزمون سفر کامل UI وجود ندارد.
- Release در CI فقط وقتی امضا می‌شود که Secretها تنظیم شده باشند؛ در غیر این صورت خروجی بدون امضا است.
- مانیفست به‌روزرسانی هنوز منتشر نشده و Secret امضا تنظیم نشده است؛ بنابراین بررسی خودکار در Build ریلیز فعلی به خطای شبکه/۴۰۴ می‌رسد و بی‌صدا نادیده گرفته می‌شود.
- صفحه رسمی برنامه در بازار باید وجود داشته باشد؛ بدون آن انتقال کاربر به بازار کار نمی‌کند.
- کلید خصوصی به‌روزرسانی فقط در `.release/update_signing_private.pem` محلی است و باید پشتیبان امن داشته باشد. گم‌شدن آن یعنی عدم امکان امضای نسخه‌های بعدی برای نصب‌های موجود.
- اعلان‌ها و زمان‌بندی روی دستگاه واقعی به‌صورت خودکار آزمون نشده‌اند.
- «پیشنهاد روز» وجود دارد، اما Daily Briefing، برنامه‌ریز خودکار و بازتوزیع بار هنوز وجود ندارند.
- موتور پیشنهاد قطعی و قاعده‌محور است، نه مدل زبانی؛ انتخاب آگاهانه برای توضیح‌پذیری و آفلاین بودن.

## فایل‌های تغییرکرده در این مرحله

- `app/src/main/java/ir/roozyaar/app/core/update/`
- `app/src/main/java/ir/roozyaar/app/data/update/`
- `app/src/main/java/ir/roozyaar/app/domain/model/UpdateModels.kt`
- `app/src/main/java/ir/roozyaar/app/domain/engine/UpdatePolicyEngine.kt`
- `app/src/main/java/ir/roozyaar/app/ui/screens/update/`
- `app/src/main/java/ir/roozyaar/app/ui/AppShell.kt`
- `app/src/main/java/ir/roozyaar/app/ui/screens/SettingsScreen.kt`
- `app/src/main/res/raw/update_public_key.pem`
- `app/src/test/java/ir/roozyaar/app/core/update/`
- `app/src/test/java/ir/roozyaar/app/domain/engine/UpdatePolicyEngineTest.kt`
- `app/src/androidTest/java/ir/roozyaar/app/ui/screens/update/UpdateOverlayTest.kt`
- `tools/update_manager.py`
- `updates/`
- `.github/workflows/publish-update.yml`
- `.github/workflows/quality-check.yml`
- `README.md` و مستندات وضعیت/تست/انتشار

## قدم بعدی دقیق

Secret `UPDATE_SIGNING_PRIVATE_KEY_PEM` را در GitHub تنظیم کنید، Pages را روی `gh-pages` فعال کنید و پس از انتشار نسخه ۱.۰.۰ در بازار، اولین مانیفست stable را با `version_code=1` یا بالاتر منتشر کنید. سپس بررسی دستی «تنظیمات → به‌روزرسانی روزیار» را روی یک دستگاه واقعی انجام دهید.