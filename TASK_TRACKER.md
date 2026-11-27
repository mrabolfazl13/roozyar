# پیگیری کارهای روزیار

وضعیت‌ها: `DONE`، `IN_PROGRESS`، `BLOCKED`، `REVIEW`، `TODO`.
هیچ کاری بدون شواهد اجرا و تست به `DONE` منتقل نمی‌شود.

| شناسه | کار | وضعیت | معیار تکمیل قابل اندازه‌گیری | شواهد |
|---|---|---|---|---|
| INF-01 | CI ساخت و تست | DONE | Workflow سبز با Unit Test، Lint و APK | Run 46075012299 |
| INF-02 | Quality Check | DONE | Wrapper validation، ممنوعیت Keystore، Lint | Run 46075012271 |
| INF-03 | Release APK/AAB | DONE | آپلود APK و AAB در هر اجرا | Run 46075039070 |
| INF-04 | امضای Release در CI | BLOCKED | `apksigner verify` روی خروجی CI | نیاز به Secretهای کاربر |
| CAL-01 | آزمون تقویم شمسی | DONE | ۸ آزمون سبز، شامل رفت‌وبرگشت یک سال | `PersianDateTest` |
| CAL-02 | اصلاح سال کبیسه | DONE | `isLeapYear(1399)=true` و `isLeapYear(1400)=false` | CI سبز |
| DB-01 | آزمون CRUD دیتابیس | TODO | آزمون Instrumentation برای هفت جدول | — |
| DB-02 | سیاست مهاجرت | TODO | تست ارتقا از نسخه ۱ به ۲ | — |
| UI-01 | آزمون Compose ثبت کار | TODO | ساخت کار، بازگشت و مشاهده در فهرست | — |
| UI-02 | اسکرین‌شات خودکار صفحه‌ها | TODO | آپلود تصاویر ۱۸ صفحه در CI | — |
| INT-01 | Priority Engine | TODO | حداقل ۱۰ سناریوی آزمون و دلیل قابل نمایش | — |
| INT-02 | Daily Planner | TODO | تولید برنامه بدون تداخل زمانی و با محدودیت انرژی | — |
| INT-03 | Workload Balancer | TODO | توزیع مجدد کارهای عقب‌افتاده با تست مرزی | — |
| INT-04 | Smart Rescheduler | TODO | پیشنهاد زمان جایگزین با دلیل | — |
| INT-05 | Personal Insights | TODO | حداقل ۳ بینش از داده واقعی، بدون ادعای قطعی | — |
| DAY-01 | Daily Briefing | TODO | خلاصه صبحگاهی از داده امروز | — |
| DAY-02 | Daily/Weekly Review | TODO | ثبت بازبینی و نمایش روند | — |
| DAY-03 | Mood Journal | TODO | ثبت حال‌وهوا و نمودار هفتگی | — |
| SRCH-01 | جست‌وجوی سراسری | TODO | نتیجه از چهار نوع موجودیت با هایلایت | — |
| REP-01 | گزارش ماهانه | TODO | محاسبه از جلسات و وظایف واقعی | — |
| WID-01 | ویجت Glance | TODO | ویجت امروز با به‌روزرسانی واقعی | — |
| REL-01 | بسته انتشار کافه‌بازار | TODO | آیکون، اسکرین‌شات، توضیحات، سیاست حریم خصوصی | — |
