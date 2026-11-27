# سیستم طراحی روزیار

مرجع کامل بصری: [DESIGN.md](DESIGN.md). این سند قرارداد پیاده‌سازی است.

## زبان بصری

Modern Editorial + Soft Premium + Minimal Organic. پس‌زمینه کاغذی گرم، کارت‌های لایه‌ای، هدرهای ادیتوریال، گوشه‌های نرم و سایه‌های بسیار ملایم.

## رنگ

- پایه روشن: `#F5F2EB`، سطح `#FBF9F4`، کارت `#FFFDF9`، مرکب `#1B1C28`.
- پایه تاریک: `#0F1015`، سطح `#171920`، کارت `#1B1D25`، مرکب `#F3F0E8`.
- تأکیدی‌ها: نیلی `#38386C`، اسطوخودوس `#A495D9`، نعنا `#4FCFAD`، کهربا `#D49A43`، مرجانی `#D96359`.
- چهار انتخاب تأکید (`AccentChoice`) و شش رنگ معنایی (`ColorKey`) وجود دارد.
- توکن‌ها در `ui/theme/Tokens.kt`.

## تایپوگرافی

- Vazirmatn در چهار وزن: Regular، Medium، SemiBold، Bold.
- مجوز SIL OFL 1.1 در `app/src/main/assets/OFL-Vazirmatn.txt`.
- مقیاس نوشته کاربر (0.85 تا 1.3) روی Typography اعمال می‌شود.
- اعداد و تاریخ‌ها همیشه فارسی و RTL.

## فاصله و شکل

- حاشیه افقی صفحه: ۲۰dp.
- فاصله بخش‌ها: ۲۴–۲۸dp؛ فاصله درون کارت: ۱۲–۱۶dp.
- گوشه کارت: ۱۸–۲۶dp؛ دکمه‌ها و چیپ‌ها: شعاع کامل یا ۱۴dp.
- سایه فقط در کارت‌های شاخص؛ بدون elevation سنگین.

## کامپوننت‌ها

`RoozyaarButton`، `RoozyaarIconButton`، `RoozyaarProgressRing`، `RoozyaarTaskItem`، `RoozyaarHabitCard`، `RoozyaarGoalCard`، `RoozyaarTimeline`، `RoozyaarBottomBar`، `RoozyaarBottomSheet`، `RoozyaarDialog`، `RoozyaarDatePicker`، `RoozyaarTextField`، `RoozyaarChip`، `RoozyaarEmptyState`، `RoozyaarStatisticsChart`، `RoozyaarSparkline`، `EditorialHeader`.

## حرکت

- انیمیشن‌های کوتاه ۱۵۰–۳۰۰ms.
- `LocalReduceMotion` برای خاموش‌کردن حرکت.
- بازخورد لمسی قابل خاموش‌کردن.
- هیچ انیمیشن تزئینی سنگین یا بی‌پایان.

## حالت‌ها

هر صفحه باید چهار حالت داشته باشد: خالی، در حال بارگذاری (در صورت نیاز)، پر، و خطا/بدون نتیجه. عملیات حذف باید تأیید یا Undo داشته باشد.

## دسترس‌پذیری

- حداقل ناحیه لمسی ۴۴dp.
- `contentDescription` برای آیکون‌های کنشی.
- کنتراست متن اصلی و ثانویه در هر دو تم بررسی شود.
- پشتیبانی از مقیاس نوشته سیستم و تنظیم داخلی.
- RTL کامل؛ آیکون‌های جهت‌دار در RTL آینه می‌شوند.
