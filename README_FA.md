# NEXUS Android

رابط اندرویدی NEXUS به سرور Windows v12 متصل می‌شود. سرور ویندوز جداگانه اجرا می‌شود و کد سرور داخل APK قرار ندارد.

## ساخت APK با GitHub Actions
1. محتوای این ZIP را در ریشه مخزن GitHub جایگزین کن.
2. تغییرات را روی شاخه `main` ثبت کن.
3. از تب Actions، گردش کار `Build NEXUS Mobile APK` را باز کن.
4. پس از موفقیت، از بخش Artifacts فایل `NEXUS-Mobile-APK` را دانلود کن.

این پروژه از Gradle نصب‌شده در GitHub Actions استفاده می‌کند و به فایل `gradlew` داخل مخزن نیاز ندارد.

## ساختار
- `app/build.gradle`: تنظیمات ماژول اندروید
- `app/src/main/java/com/nexus/assistant/MainActivity.java`: رابط کاربری و ارتباط با سرور
- `app/src/main/AndroidManifest.xml`: مجوز اینترنت و Activity لانچر
- `app/src/main/res`: منابع رابط کاربری

## اتصال به سرور v12
راهنمای کامل اتصال و مسیرهای API در `INTEGRATION_V12_FA.md` قرار دارد.

## وضعیت آزمون
ساختار پروژه و فایل‌های موردنیاز Gradle و Manifest اصلاح شده‌اند. اجرای Build در GitHub Actions هنوز انجام نشده و APK روی گوشی واقعی آزمایش نشده است.
