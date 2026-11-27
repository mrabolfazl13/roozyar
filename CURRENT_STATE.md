# وضعیت فعلی روزیار

آخرین به‌روزرسانی: ۶ آذر ۱۴۰۵ (2026-11-27)
آخرین Commit کد: `cda2fa7` — `fix: remove invalid Compose test import`
آخرین وضعیت GitHub Actions: **سبز** (Android CI با Emulator، Quality Check و Android Release) — Run 46077348733

## فاز فعلی

فاز ۰ (زیرساخت و CI) تکمیل شده است. فازهای ۲ و ۳ (کارها، عادت‌ها، هدف‌ها، یادداشت‌ها، تمرکز) در نسخه ۱.۰.۰ پیاده‌سازی شده‌اند. فاز ۴ فقط در حد یک موتور اولیه پیشنهاد روزانه پیش رفته و موتورهای برنامه‌ریزی/بازتوزیع هنوز وجود ندارند. فاز ۵ (چرخه بازگشت روزانه) فقط شامل یادآورها است.

## تکمیل‌شده و تأییدشده

- ۱۸ مسیر ناوبری واقعی و ۱۸ صفحه Compose با حالت‌های خالی، پر، جست‌وجوی بدون نتیجه و تأیید حذف.
- CRUD پایدار کارها، عادت‌ها، هدف‌ها و گام‌ها، یادداشت‌ها و جلسات تمرکز روی SQLite محلی.
- تقویم شمسی مستقل از کتابخانه خارجی، اعداد فارسی، تاریخ و ساعت جلالی.
- طراحی اختصاصی روشن/تاریک، چهار رنگ تأکیدی، مقیاس نوشته، کاهش حرکت و لرزش لمسی.
- پشتیبان JSON و بازیابی تراکنشی با گزارش نتیجه.
- یادآورهای محلی با AlarmManager، احترام به ساعات سکوت و زمان‌بندی مجدد پس از بوت.
- Workflowهای CI، Quality Check و Release؛ تولید APK دیباگ، APK ریلیز و AAB در GitHub Actions.
- ۱۶ آزمون واحد (تقویم و موتور پیشنهاد) و ۶ آزمون Instrumentation (دیتابیس، پشتیبان و کارت Compose) روی Emulator API 30؛ تشخیص سال کبیسه یک باگ واقعی را آشکار و اصلاح کرد.
- کارت «پیشنهاد امروز» در داشبورد با موتور قطعی و قابل توضیح: اولویت بر اساس عقب‌افتادگی، اهمیت، موعد و هدف؛ محافظت از زنجیره عادت؛ هشدار هدف نزدیک و پیشنهاد تمرکز.

## در حال انجام

- تکمیل مستندات مدیریت پروژه و ثبت شکاف‌ها.
- افزودن آزمون UI و سفرهای Compose؛ آزمون دیتابیس اکنون در CI اجرا می‌شود.

## باقی‌مانده (به ترتیب اولویت)

1. **P0 — آزمون UI**: سفرهای Compose و اسکرین‌شات روی Emulator در CI. آزمون دیتابیس و Backup/Restore انجام شده است.
2. **P0 — امضای CI**: افزودن چهار Secret امن برای Keystore تا خروجی Release واقعاً امضاشده باشد.
3. **P1 — تکمیل موتور هوشمند**: Daily Planner، Workload Balancer، Smart Rescheduler و آزمون سناریوهای بیشتر برای Priority Engine.
4. **P1 — چرخه روزانه**: Daily Briefing، Daily Review، Weekly Review و مود ژورنال.
5. **P1 — جست‌وجوی سراسری** میان کارها، عادت‌ها، هدف‌ها و یادداشت‌ها.
6. **P2 — گزارش ماهانه، Life Timeline، ویجت Glance، Habit Garden و Achievement.**
7. **P2 — بازبینی بصری صفحه‌به‌صفحه با اسکرین‌شات CI و اصلاح RTL/دسترس‌پذیری.**

## مشکلات شناخته‌شده

- معماری فعلی تک‌ماژوله و مستقیم است: `SQLiteOpenHelper`، `SharedPreferences` و `AppViewModel`. از Room، Hilt، WorkManager و Glance استفاده نشده است.
- `onUpgrade` دیتابیس خالی است؛ تا نسخه ۱ مهاجرتی لازم نبوده، اما هر تغییر اسکیما نیازمند مهاجرت صریح است.
- اسکرین‌شات خودکار و آزمون سفر کامل UI وجود ندارد؛ آزمون کارت پیشنهاد و دیتابیس اضافه شده است.
- Release در CI فقط وقتی امضا می‌شود که Secretها تنظیم شده باشند؛ در غیر این صورت خروجی بدون امضا است.
- فایل Keystore و APK امضاشده نسخه ۱.۰.۰ در `.release/` محلی است و طبق سیاست، در Git نیست.
- اعلان‌ها و زمان‌بندی روی دستگاه واقعی به‌صورت خودکار آزمون نشده‌اند.
- «پیشنهاد روز» اکنون وجود دارد، اما «مأموریت روز»، Daily Briefing، برنامه‌ریز خودکار و بازتوزیع بار هنوز وجود ندارند.
- موتور پیشنهاد فعلی قطعی و قاعده‌محور است، نه مدل زبانی؛ این یک انتخاب آگاهانه برای توضیح‌پذیری و آفلاین بودن است.

## فایل‌های تغییرکرده در این مرحله

- `.github/workflows/android-ci.yml`
- `app/src/androidTest/java/ir/roozyaar/app/data/RepositoryInstrumentedTest.kt`
- `app/src/main/java/ir/roozyaar/app/domain/DailyIntelligence.kt`
- `app/src/test/java/ir/roozyaar/app/domain/DailyIntelligenceTest.kt`
- `app/src/main/java/ir/roozyaar/app/ui/components/Cards.kt`
- `app/src/main/java/ir/roozyaar/app/ui/screens/DashboardScreen.kt`
- `.github/workflows/android-release.yml`
- `.github/workflows/quality-check.yml`
- `app/build.gradle.kts`
- `app/src/main/java/ir/roozyaar/app/data/PersianDate.kt`
- `app/src/test/java/ir/roozyaar/app/data/PersianDateTest.kt`

## قدم بعدی دقیق

افزودن آزمون Compose برای سفر ثبت کار، سپس آزمون مهاجرت دیتابیس از نسخه ۱ به ۲. پس از آن، Secretهای امضا اضافه شوند.