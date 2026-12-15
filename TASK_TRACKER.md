# پیگیری کارهای روزکاو

وضعیت‌ها: `DONE`، `IN_PROGRESS`، `BLOCKED`، `REVIEW`، `TODO`.
هیچ کاری بدون شواهد اجرا و تست به `DONE` منتقل نمی‌شود.

| شناسه | کار | وضعیت | معیار تکمیل قابل اندازه‌گیری | شواهد |
|---|---|---|---|---|
| INF-01 | CI ساخت و تست | DONE | Workflow سبز با Unit Test، Lint و APK | Run 46112790740 |
| INF-02 | Quality Check | DONE | Wrapper validation، ممنوعیت Keystore، اعتبارسنجی رجیستری، Lint | Run 46112790694 |
| INF-03 | Release APK/AAB | DONE | آپلود APK و AAB در هر اجرا | Run 46075039070 |
| INF-04 | امضای Release در CI | BLOCKED | `apksigner verify` روی خروجی CI | نیاز به Secretهای کاربر |
| INF-05 | انتشار مانیفست به‌روزرسانی | REVIEW | Workflow امضا و انتشار روی Pages | `publish-update.yml`؛ نیاز به Secret و Pages |
| UPD-01 | هسته به‌روزرسانی امن | DONE | SemVer، CanonicalJson، تأیید RSA و سیاست‌ها | ۱۸ آزمون واحد + Fixture ابزار انتشار |
| UPD-02 | UI اختیاری/اجباری و بررسی دستی | DONE | دیالوگ، صفحه اجباری، ردیف تنظیمات، عدم نمایش پس از «بعداً» | ۳ آزمون Compose |
| UPD-03 | ابزار و رجیستری انتشار | DONE | validate-config، create، sign، verify و Schema | اجرای محلی validate-config |
| UPD-04 | اولین مانیفست عمومی | BLOCKED | دریافت ۲۰۰ از آدرس Pages و بررسی در اپ | نیاز به Secret، Pages و انتشار در بازار |
| CAL-01 | آزمون تقویم شمسی | DONE | ۸ آزمون سبز، شامل رفت‌وبرگشت یک سال | `PersianDateTest` |
| CAL-02 | اصلاح سال کبیسه | DONE | `isLeapYear(1399)=true` و `isLeapYear(1400)=false` | CI سبز |
| DB-01 | آزمون CRUD دیتابیس | DONE | آزمون Instrumentation برای هفت جدول | ۵ آزمون سبز، Run 46075757994 |
| DB-02 | سیاست مهاجرت | DONE | تست ارتقا از نسخه ۱ به ۳ روی فایل v1 واقعی | `DatabaseMigrationTest`، ۴ آزمون سبز |
| DB-03 | یادآور دقیق کار | DONE | آلارم دقیق، احترام به ساعات سکوت، باززمان‌بندی پس از بوت | `TaskReminderScheduler` + ۸ آزمون `ReminderTimesTest` |
| FB-01 | تمرکز پایدار | DONE | زنده‌ماندن تایمر پس از خروج از صفحه و ثبت یک‌بار جلسه | `FocusTimerStore` + `FocusTimerService` |
| BLD-01 | R8 و shrinkResources | DONE | APK ریلیز امضاشده و کوچک‌تر | ۱.۷ مگابایت، Run `49605831075` |
| UI-01 | آزمون Compose ثبت کار | TODO | ساخت کار، بازگشت و مشاهده در فهرست | آزمون کارت پیشنهاد سبز است |
| UI-02 | آزمون Compose کارت پیشنهاد | DONE | نمایش دلیل، عنوان و اجرای اکشن | ۱ آزمون سبز روی Emulator |
| UI-03 | اسکرین‌شات خودکار صفحه‌ها | TODO | آپلود تصاویر ۱۸ صفحه در CI | — |
| INT-01 | Priority Engine | IN_PROGRESS | حداقل ۱۰ سناریوی آزمون و دلیل قابل نمایش | امتیازدهی و ترتیب پیاده شد؛ ۳ آزمون مرتب‌سازی |
| INT-06 | پیشنهاد روز و کارت داشبورد | REVIEW | پیشنهاد با دلیل، هدف قابل ناوبری و آزمون واحد | ۸ آزمون موتور، کارت در داشبورد، Run 46076475258 |
| INT-02 | Daily Planner | TODO | تولید برنامه بدون تداخل زمانی و با محدودیت انرژی | — |
| INT-03 | Workload Balancer | TODO | توزیع مجدد کارهای عقب‌افتاده با تست مرزی | — |
| INT-04 | Smart Rescheduler | TODO | پیشنهاد زمان جایگزین با دلیل | — |
| INT-05 | Personal Insights | TODO | حداقل ۳ بینش از داده واقعی، بدون ادعای قطعی | — |
| DAY-01 | Daily Briefing | TODO | خلاصه صبحگاهی از داده امروز | — |
| DAY-02 | Daily/Weekly Review | TODO | ثبت بازبینی و نمایش روند | — |
| DAY-03 | Mood Journal | TODO | ثبت حال‌وهوا و نمودار هفتگی | — |
| SRCH-01 | جست‌وجوی سراسری | DONE | نتیجه از چهار نوع موجودیت با هایلایت | `GlobalSearch` + `SearchScreen` + ۱۴ آزمون واحد، Run `49638682569` |
| REC-01 | کارهای تکرارشونده | DONE | زایش نسخه بعدی هنگام انجام و حذف آن با بازگردانی | `RecurrenceRule` + ۷ آزمون واحد و ۳ آزمون Instrumentation، Run `49638682569` |
| REP-01 | گزارش ماهانه | TODO | محاسبه از جلسات و وظایف واقعی | — |
| WID-01 | ویجت Glance | DONE | ویجت امروز با به‌روزرسانی واقعی و تیک‌زدن از صفحه اصلی | `TodayWidget` + ۹ آزمون `TodaySnapshotTest`، Run `49628178538` |
| REL-01 | بسته انتشار کافه‌بازار | TODO | آیکون، اسکرین‌شات، توضیحات، سیاست حریم خصوصی | — |