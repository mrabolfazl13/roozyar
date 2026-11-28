# سامانه به‌روزرسانی روزیار

این پوشه مانیفست‌های امضاشده را نگه می‌دارد. سامانه بدون سرور و حساب کاربری کار می‌کند: GitHub Actions مانیفست را امضا می‌کند، GitHub Pages آن را منتشر می‌کند و کلاینت اندروید فقط برای بررسی نسخه یک درخواست HTTPS می‌فرستد.

## قواعد

- **دانلود و نصب اندروید فقط از برنامه بازار انجام می‌شود.** روزیار هیچ APKای دانلود یا نصب نمی‌کند، `REQUEST_INSTALL_PACKAGES` ندارد و FileProvider برای نصب ندارد.
- مانیفست اندروید فقط وقتی پذیرفته می‌شود که `download_url` دقیقاً صفحه رسمی همین برنامه در بازار باشد: `https://cafebazaar.ir/app/ir.roozyaar.app` یا `bazaar://details?id=ir.roozyaar.app`.
- برنامه ابتدا مانیفست را با کلید عمومی داخل APK اعتبارسنجی می‌کند؛ سپس کاربر را با دیپ‌لینک به بازار می‌فرستد. نصب و بررسی امضای بسته توسط بازار و اندروید انجام می‌شود.
- `sha256` برای حسابرسی فایل تحویلی است. برنامه اندروید آن را برای نصب مستقیم استفاده نمی‌کند، چون فایلی دریافت نمی‌کند.
- هیچ به‌روزرسانی‌ای فقط به دلیل وجود نسخه جدید اجباری نمی‌شود. `force_update` باید صریحاً `true` باشد و سیاست نیز اجازه بدهد.
- خطای شبکه، امضای نامعتبر، مانیفست ناقص یا نبود بازار نباید برنامه را از کار بیندازد. فقط مانیفست معتبر و الزام صریح می‌تواند صفحه به‌روزرسانی اجباری را نشان دهد.
- درخواست بررسی نسخه هیچ شناسه کاربر، پایگاه داده، محتوای محلی یا عادت مصرف را ارسال نمی‌کند.
- بررسی خودکار فقط در Build Release انجام می‌شود؛ Build دیباگ برای تست محلی هیچ درخواستی نمی‌فرستد.

## مسیر انتشار

برای محصول، پلتفرم و کانال یک فایل مستقل وجود دارد:

```text
updates/roozyar/android/stable.json
updates/roozyar/android/beta.json
```

آدرس عمومی پیش‌فرض:

```text
https://mrabolfazl13.github.io/roozyar/roozyar/android/stable.json
```

Workflow فایل‌های داخل `updates/` را به ریشه شاخه `gh-pages` منتشر می‌کند. در تنظیمات GitHub باید Pages روی شاخه `gh-pages` و پوشه `/ (root)` تنظیم شود. در صورت نیاز، آدرس پایه را با متغیر محیطی `UPDATE_MANIFEST_BASE_URL` هنگام Build تغییر دهید.

## قالب مانیفست

```json
{
  "payload": {
    "product_id": "roozyar",
    "platform": "android",
    "latest_version": "1.1.0",
    "minimum_supported_version": "1.0.0",
    "force_update": false,
    "update_policy": "optional",
    "release_channel": "stable",
    "download_url": "https://cafebazaar.ir/app/ir.roozyaar.app",
    "sha256": "<64 hex>",
    "release_notes": "تغییرات این نسخه",
    "published_at": "2026-11-28T10:00:00Z",
    "version_code": 2
  },
  "manifest_signature": "<base64 RSA signature>"
}
```

امضا روی JSON فشرده و مرتب‌شده `payload` است، نه روی فایل زیباسازی‌شده. قالب canonical در Kotlin (`CanonicalJson.kt`) و Python (`tools/update_manager.py`) یکسان است. هر تغییر در payload، امضا را باطل می‌کند.

### سیاست‌ها

| سیاست | `force_update` | رفتار |
|---|---|---|
| `optional` | `false` | دیالوگ اختیاری با گزینه «بعداً» |
| `minimum_version` | `true` و نسخه فعلی کمتر از حداقل | اجباری؛ در غیر این صورت اختیاری |
| `forced` | `true` | اجباری برای همه نسخه‌های قدیمی‌تر |
| هر سیاستی | `false` | هرگز اجباری نمی‌شود |

`minimum_supported_version` باید کمتر یا مساوی `latest_version` باشد. برای اندروید `version_code` باید مثبت و بزرگ‌تر از versionCode فعلی باشد؛ کاهش نسخه رد می‌شود.

## امضا و کلید

- الگوریتم: RSA-3072، `SHA256withRSA`.
- کلید عمومی داخل برنامه: `app/src/main/res/raw/update_public_key.pem`.
- کلید خصوصی محلی: `.release/update_signing_private.pem` (در `.gitignore`). هرگز آن را Commit یا در لاگ چاپ نکنید.
- Secret گیت‌هاب: `UPDATE_SIGNING_PRIVATE_KEY_PEM` شامل کل متن PEM.
- اگر کلید خصوصی را گم کنید، دیگر نمی‌توانید برای نسخه‌های نصب‌شده مانیفست معتبر بسازید؛ از آن نسخه فایل پشتیبان امن نگه دارید.

## انتشار یک به‌روزرسانی

1. APK امضاشده را در بازار منتشر کنید و `sha256` فایل را محاسبه کنید.
2. در GitHub، Actions → «Publish signed update manifest» → Run workflow.
3. نسخه، `version_code`، هش، یادداشت انتشار و سیاست را وارد کنید.
4. Workflow مانیفست را می‌سازد، با کلید خصوصی امضا می‌کند، با کلید عمومی داخل مخزن بررسی می‌کند و روی `gh-pages` می‌گذارد.
5. در برنامه، «تنظیمات → به‌روزرسانی روزیار» را بزنید و مانیفست منتشرشده را بررسی کنید.

## اجرای محلی ابزار

```bash
python tools/update_manager.py validate-config
python tools/update_manager.py create --help
python tools/update_manager.py sign --help
python tools/update_manager.py verify --manifest path/to/manifest.json
```
