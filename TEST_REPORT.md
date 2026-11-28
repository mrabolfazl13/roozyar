# گزارش تست

## آخرین اجرای CI

| Workflow | Run | نتیجه |
|---|---|---|
| Android CI | [46112790740](https://github.com/mrabolfazl13/roozyar/actions/runs/46112790740) | ✅ موفق (Unit + Lint + APK + Emulator) |
| Quality Check | [46112790694](https://github.com/mrabolfazl13/roozyar/actions/runs/46112790694) | ✅ موفق |
| Android Release | [46075039070](https://github.com/mrabolfazl13/roozyar/actions/runs/46075039070) | ✅ موفق (بدون امضا) |

## آزمون واحد

- ۸ آزمون در `PersianDateTest`: تبدیل نوروز ۱۴۰۳، رفت‌وبرگشت یک سال کامل، روز هفته، سال کبیسه، ارقام فارسی، جداکننده هزارگان و قالب تاریخ.
- ۸ آزمون در `DailyIntelligenceTest`: ترتیب عقب‌افتاده، حذف آینده/انجام‌شده، پیشنهاد شروع، اولویت عقب‌افتاده، حفظ زنجیره، هدف نزدیک، پیشنهاد تمرکز و خلاصه روز.
- ۵ آزمون در `SemVerTest`: تحلیل نسخه، ترتیب عددی، pre-release، بی‌اثر بودن build metadata و رد نسخه‌های نامعتبر.
- ۷ آزمون در `UpdatePolicyEngineTest`: اختیاری، forced، minimum_version، بی‌اثر بودن force در optional، نسخه برابر/کمتر، versionCode نزولی و حداقل نامعتبر.
- ۶ آزمون در `UpdateManifestVerifierTest`: امضای معتبر، دست‌کاری payload، محصول/کانال اشتباه، مقصد غیربازار، نبود version_code و پذیرش Fixture امضاشده با `tools/update_manager.py` و کلید واقعی.
- نتیجه: **۳۴ از ۳۴ موفق**.
- باگ واقعی کشف‌شده: `isLeapYear` مقدار بازگشتی `jalCal` را اشتباه تفسیر می‌کرد و ۱۳۹۹ را کبیسه نمی‌شناخت. اصلاح شد.

## آزمون Instrumentation

- ۹ آزمون روی Emulator API 30 با موفقیت اجرا شد:
  - ۵ آزمون دیتابیس: ماندگاری CRUD کار، Toggle و حذف آبشاری عادت، گام‌های هدف و جدا شدن کار، رفت‌وبرگشت کامل پشتیبان، حفظ داده در فایل نامعتبر.
  - ۱ آزمون Compose برای نمایش و اکشن کارت پیشنهاد.
  - ۳ آزمون Compose برای پوشش به‌روزرسانی: دیالوگ اختیاری و «بعداً»، صفحه اجباری بدون «بعداً»، و فراخوانی بازکردن بازار.
- گزارش: `app/build/reports/androidTests/connected/debug/index.html`
- زمان اجرای Job: حدود ۲ دقیقه و ۲۶ ثانیه.

## Lint و Build

- `lintDebug` بدون خطای مسدودکننده.
- `assembleDebug` موفق و APK در Artifact آپلود شد.
- `assembleRelease` و `bundleRelease` موفق؛ APK و AAB آپلود شدند.
- در نبود Secretهای امضا، خروجی Release بدون امضا است و گام `apksigner verify` عمداً اجرا نمی‌شود.

## پوشش‌نداده

- آزمون مهاجرت دیتابیس.
- آزمون سفر کامل UI و اسکرین‌شات.
- آزمون دستگاه واقعی برای اعلان‌ها، Doze، بوت و انتقال به بازار.
- آزمون End-to-End دریافت مانیفست واقعی از GitHub Pages؛ تا انتشار اولین مانیفست ممکن نیست.
- آزمون عملکرد و Startup.

## قدم بعدی

تنظیم Secret امضای مانیفست و Pages، انتشار اولین مانیفست، سپس آزمون دستی مسیر «تنظیمات → به‌روزرسانی روزیار» روی دستگاه واقعی. پس از آن آزمون مهاجرت دیتابیس و سفر کامل ثبت کار.