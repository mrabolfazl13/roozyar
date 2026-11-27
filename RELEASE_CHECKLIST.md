# چک‌لیست انتشار

## نسخه

- [x] `versionName = 1.0.0` و `versionCode = 1`
- [x] `minSdk 26`، `targetSdk 36`
- [x] مجوز قلم Vazirmatn در Assets
- [x] CI دیباگ/ریلیز و Quality Check
- [ ] افزایش `versionCode` برای انتشار بعدی

## امضا

- [x] APK امضاشده نسخه ۱.۰.۰ به‌صورت محلی تولید شده است.
- [ ] Secretهای CI: `ROOZYAR_KEYSTORE_BASE64`، `ROOZYAR_KEYSTORE_PASSWORD`، `ROOZYAR_KEY_ALIAS`، `ROOZYAR_KEY_PASSWORD`
- [ ] تأیید `apksigner verify` روی خروجی CI
- [x] Keystore در Git نیست.

## کیفیت

- [x] Unit Test سبز
- [x] Lint بدون خطای مسدودکننده
- [ ] Instrumentation Test
- [ ] آزمون UI و اسکرین‌شات ۱۸ صفحه
- [ ] آزمون دستگاه واقعی برای اعلان و بوت
- [ ] بازبینی RTL و دسترس‌پذیری صفحه‌به‌صفحه

## بسته انتشار

- [ ] سیاست حریم خصوصی مکتوب و لینک‌شدنی
- [ ] توضیحات کافه‌بازار/گوگل‌پلی
- [ ] اسکرین‌شات‌های نهایی
- [ ] آیکون و Feature Graphic
- [ ] رتبه‌بندی محتوا
- [ ] نسخه نهایی AAB از CI

## حریم خصوصی

- [x] بدون اینترنت، بدون حساب، بدون Analytics
- [x] پشتیبان فقط با انتخاب کاربر
- [ ] بررسی `allowBackup` و سیاست پشتیبان سیستم
