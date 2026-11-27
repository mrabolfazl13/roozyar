# گزارش تست

## آخرین اجرای CI

| Workflow | Run | نتیجه |
|---|---|---|
| Android CI | [46075012299](https://github.com/mrabolfazl13/roozyar/actions/runs/46075012299) | ✅ موفق |
| Quality Check | [46075012271](https://github.com/mrabolfazl13/roozyar/actions/runs/46075012271) | ✅ موفق |
| Android Release | [46075039070](https://github.com/mrabolfazl13/roozyar/actions/runs/46075039070) | ✅ موفق (بدون امضا) |

## آزمون واحد

- ۸ آزمون در `PersianDateTest`: تبدیل نوروز ۱۴۰۳، رفت‌وبرگشت یک سال کامل، روز هفته، سال کبیسه، ارقام فارسی، جداکننده هزارگان و قالب تاریخ.
- نتیجه: **۸ از ۸ موفق**.
- باگ واقعی کشف‌شده: `isLeapYear` مقدار بازگشتی `jalCal` را اشتباه تفسیر می‌کرد و ۱۳۹۹ را کبیسه نمی‌شناخت. اصلاح شد.

## Lint و Build

- `lintDebug` بدون خطای مسدودکننده.
- `assembleDebug` موفق و APK در Artifact آپلود شد.
- `assembleRelease` و `bundleRelease` موفق؛ APK و AAB آپلود شدند.
- در نبود Secretهای امضا، خروجی Release بدون امضا است و گام `apksigner verify` عمداً اجرا نمی‌شود.

## پوشش‌نداده

- آزمون Instrumentation برای SQLite، مهاجرت، Backup/Restore.
- آزمون Compose/UI و اسکرین‌شات.
- آزمون دستگاه واقعی برای اعلان‌ها، Doze و بوت.
- آزمون عملکرد و Startup.

## قدم بعدی

افزودن `androidTest` برای CRUD و مهاجرت، سپس `createAndroidComposeRule` برای ثبت کار و مشاهده در داشبورد، و اجرای Emulator API 30 در CI.
