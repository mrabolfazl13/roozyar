# چک‌لیست انتشار

## نسخه

- [x] `versionName = 1.0.0` و `versionCode = 1`
- [x] نام «روزکاو» و بستهٔ `ir.roozkav.app`
- [x] `minSdk 26`، `targetSdk 36`
- [x] مجوز قلم Vazirmatn در Assets
- [x] CI دیباگ/ریلیز و Quality Check
- [ ] افزایش `versionCode` برای انتشار بعدی

## امضا

- [x] AAB/APK امضاشدهٔ `ir.roozkav.app` از CI
- [x] Secretهای CI: `ROOZYAR_KEYSTORE_BASE64`، `ROOZYAR_KEYSTORE_PASSWORD`، `ROOZYAR_KEY_ALIAS`، `ROOZYAR_KEY_PASSWORD`
- [x] تأیید `apksigner verify` روی خروجی CI
- [x] Keystore در Git نیست.

## کیفیت

- [x] Unit Test سبز
- [x] Lint بدون خطای مسدودکننده
- [x] Instrumentation Test (۹ آزمون، Emulator API 30)
- [ ] آزمون UI و اسکرین‌شات ۱۸ صفحه
- [ ] آزمون دستگاه واقعی برای اعلان و بوت
- [ ] بازبینی RTL و دسترس‌پذیری صفحه‌به‌صفحه

## به‌روزرسانی

- [x] تأیید امضای RSA-3072/SHA-256 پیش از اعتماد به مانیفست
- [x] سیاست‌های optional، minimum_version و forced با آزمون واحد
- [x] مقصد فقط صفحه رسمی بازار؛ بدون مجوز نصب و بدون دانلود APK
- [x] بررسی خودکار در Build دیباگ غیرفعال است
- [ ] Secret گیت‌هاب: `UPDATE_SIGNING_PRIVATE_KEY_PEM`
- [x] GitHub Pages روی شاخه `gh-pages`
- [ ] انتشار اولین مانیفست stable با `version_code` بالاتر از نسخه نصب‌شده
- [ ] وجود صفحه رسمی `ir.roozkav.app` در بازار
- [x] انتشار سیاست حریم خصوصی روی GitHub Pages
- [ ] بررسی دستی «تنظیمات → به‌روزرسانی روزکاو» روی دستگاه واقعی

## بسته انتشار

- [x] سیاست حریم خصوصی مکتوب و لینک‌شدنی (پس از انتشار Pages)
- [x] توضیحات کافه‌بازار (نام، کوتاه، کامل، تغییرات)
- [x] اسکرین‌شات‌های نهایی (۷ تصویر ۱۰۸۰×۲۱۶۰، بازسازی HTML)
- [x] آیکون ۵۱۲×۵۱۲ و سربرگ ۱۴۴۰×۵۷۶
- [x] متن ردهٔ سنی و توضیح مجوزها
- [x] نسخه نهایی AAB از CI
- [x] فایل `.bin` بازار برای همان AAB

## حریم خصوصی

- [x] بدون حساب، بدون Analytics و بدون ارسال داده کاربر
- [x] تنها درخواست شبکه، مانیفست عمومی به‌روزرسانی در Build ریلیز است
- [x] پشتیبان فقط با انتخاب کاربر
- [x] بررسی `allowBackup` و سیاست پشتیبان سیستم (غیرفعال)