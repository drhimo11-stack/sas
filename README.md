# درع (Shield)

درع تطبيق Android عربي للانضباط الذاتي. يعتمد على **Accessibility Service** لمراقبة شريط العنوان في مجموعة محددة من المتصفحات، ومقارنة النطاق بقائمة حجب محلية. عند التطابق يعيد التطبيق المستخدم إلى الشاشة الرئيسية ويحاول إنهاء عملية المتصفح في الخلفية، ثم يسجل المحاولة ويعرض تنبيهًا مع عبارة تحفيزية.

**لا يوجد VPN ولا اعتراض DNS ولا hosts file.**

> **ملاحظة تقنية مهمة:** `ActivityManager.killBackgroundProcesses()` هو API رسمي لقتل العمليات الخلفية للتطبيق المستهدف، وليس زر "Force stop" الكامل الذي يظهر في إعدادات Android. الجمع بينه وبين `GLOBAL_ACTION_HOME` يعطي السلوك المطلوب عمليًا عندما ينتقل المتصفح إلى الخلفية، لكن لا يمكن لتطبيق عادي ضمان قتل كل عملية متصفح في كل نسخة Android/OEM.

## الميزات

- حجب نطاقات من `res/raw/blocked_domains.txt` مع دعم `/data/data/com.shield.app/files/extra_domains.txt`.
- مطابقة suffix: حجب `pornhub.com` يشمل `www.pornhub.com` و`fr.pornhub.com`.
- مراقبة Chrome وFirefox وEdge وSamsung Internet وOpera وBrave وغيرها من الحزم المحددة.
- حجب YouTube Shorts وInstagram Reels.
- حماية شاشة Device Admin أثناء فترة القفل.
- قفل من 1 إلى 365 يومًا.
- كشف إرجاع ساعة الجهاز للخلف وإضافة مدة الإرجاع إلى القفل.
- PIN من 4 إلى 8 أرقام باستخدام PBKDF2-HMAC-SHA256، 100,000 iteration، مع salt عشوائي وbackoff ضد التخمين.
- Room للإحصاءات: اليوم، الأسبوع، الإجمالي، وأعلى 10 نطاقات.
- إشعار مرتفع الأولوية مع عبارات عربية دورية.
- واجهة Compose + Material 3، RTL إجباري.

## المتطلبات

- Android 8.0+ (API 26)
- Target SDK 34
- Kotlin 1.9.24
- Compose Compiler 1.5.14
- Gradle 8.7
- JDK 17
- لا تحتاج Android Studio لبناء النسخة عبر GitHub Actions.

## بناء APK عبر GitHub Actions

1. أنشئ مستودعًا جديدًا على GitHub باسم مثل `shield` من خلال حسابك على GitHub.
2. ارفع **محتويات** هذا المجلد إلى جذر المستودع، بحيث يكون `build.gradle.kts` في الجذر و`.github/workflows/build-apk.yml` في مكانه.
3. نفّذ Commit إلى `main` أو `master`.
4. افتح تبويب **Actions** في المستودع.
5. شغّل workflow المسمى **Build Shield APK** إذا لم يبدأ تلقائيًا، أو ادفع Commit جديدًا.
6. بعد نجاح المهمة، افتح آخر run.
7. في أسفل صفحة الـrun ستجد artifact باسم `shield-debug-apk`.
8. نزّل الـartifact وفك الضغط لتحصل على `app-debug.apk`.

الـworkflow يثبت Android SDK 34 وBuild Tools 34.0.0، ويستخدم JDK 17 وGradle 8.7.

## الرفع بدون Git

يمكنك استخدام واجهة GitHub:

- افتح المستودع.
- اختر **Add file → Upload files**.
- اسحب الملفات والمجلدات الموجودة داخل `shield-app`، وليس مجلد `shield-app` نفسه.
- تأكد أن `.github/workflows/build-apk.yml` موجود في المسار الصحيح.
- اضغط **Commit changes**.

## الرفع باستخدام Git CLI

```bash
cd shield-app
git init
git branch -M main
git add .
git commit -m "Initial Shield app"
git remote add origin https://github.com/YOUR_USERNAME/shield.git
git push -u origin main
```

استبدل `YOUR_USERNAME` باسم حساب GitHub الخاص بك.

## تثبيت APK على الهاتف

1. نزّل `app-debug.apk` من artifact.
2. انقل الملف إلى الهاتف.
3. افتح مدير الملفات واضغط APK.
4. إذا طلب Android السماح بالتثبيت من مصدر غير معروف، فعّل **Install unknown apps** لمدير الملفات الذي تستخدمه.
5. أكمل التثبيت.
6. افتح درع وأنشئ PIN.
7. من الشاشة الرئيسية فعّل **Accessibility Service**.
8. فعّل **Device Administrator** إذا أردت حماية إضافية من إلغاء التثبيت.
9. اختبر أولًا بنطاق تجريبي تضيفه إلى `extra_domains.txt`.

## ملف النطاقات الإضافي

الملف الاختياري هو:

`/data/data/com.shield.app/files/extra_domains.txt`

كل سطر نطاق واحد. الأسطر التي تبدأ بـ `#` تعليقات.

مثال:

```text
# custom domains
.example.test
example2.test
```

القائمة الإضافية تُقرأ عند تشغيل خدمة إمكانية الوصول. لإعادة تحميلها بعد تعديلها، أعد تشغيل الخدمة أو أعد تشغيل التطبيق/الهاتف.

## الصلاحيات

- **Accessibility Service:** الآلية الأساسية لقراءة عقد واجهة المتصفح ومراقبة عنوان URL، وكذلك مراقبة شاشات محددة.
- **Device Administrator:** يساعد على منع إلغاء تثبيت التطبيق أثناء كونه مسؤول جهاز.
- **KILL_BACKGROUND_PROCESSES:** يسمح بطلب إنهاء العمليات الخلفية للمتصفح.
- **POST_NOTIFICATIONS:** عرض إشعارات الحجب على Android 13+.
- **RECEIVE_BOOT_COMPLETED:** معرفة أن الجهاز أعاد التشغيل وحفظ حالة الخدمة السابقة.
- **WAKE_LOCK / FOREGROUND_SERVICE / FOREGROUND_SERVICE_SPECIAL_USE:** موجودة للتوافق مع متطلبات Android المستقبلية؛ النسخة الحالية لا تستخدم VPN ولا تبدأ Foreground Service للحجب.
- **INTERNET / ACCESS_NETWORK_STATE:** محجوزة لاستخدامات مستقبلية؛ القائمة الحالية محلية ولا تحتاج شبكة.

## الخصوصية

لا يرسل التطبيق عناوين URL أو الإحصاءات إلى خادم. سجل Room محلي، والقائمة الإضافية محلية. التطبيق لا يحتوي على VPN ولا DNS interception.

## القيود المهمة

1. **Accessibility Service تعتمد على واجهة المتصفح.** إذا غيّر المتصفح resource IDs أو أخفى النصوص، قد لا يمكن قراءة URL.
2. **Incognito/Private browsing:** إذا تعذر العثور على URL في Chrome وتم العثور على مؤشرات "Incognito" في شجرة إمكانية الوصول، يعامل درع الوضع الخاص كحالة محظورة ويعيد المستخدم للشاشة الرئيسية. هذا الكشف ليس مضمونًا على كل إصدار Chrome.
3. **متصفح غير موجود في قائمة الحزم لن تتم مراقبته.**
4. **إمكانية الوصول ليست جدار حماية للنظام.** مستخدم لديه Root أو تحكم كامل بالنظام يستطيع تعطيل/تجاوز التطبيق.
5. Android لا يوفر API عامة لتطبيق عادي تُمكّنه من إعادة تفعيل Accessibility Service لنفسه بعد إعادة التشغيل. الـBootReceiver يسجل أن الجهاز أعاد التشغيل ويحافظ على الحالة، لكن إذا أزال Android تفعيل الخدمة فعليًا فسيحتاج المستخدم إلى إعادة تفعيلها من إعدادات إمكانية الوصول.
6. Device Admin ليس Device Owner/MDM. لذلك لا ينبغي اعتباره حماية غير قابلة للتجاوز.
7. زر "تعطيل" العام في بعض شاشات Settings قد تختلف تسميته حسب الشركة المصنعة وإصدار Android.
8. `killBackgroundProcesses()` ليس equivalent مضمونًا لـ`force-stop` الكامل في كل إصدارات Android؛ لذلك السلوك يعتمد على سياسة النظام والمتصفح.

## بنية المشروع

```text
shield-app/
├── .github/workflows/build-apk.yml
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradle/wrapper/gradle-wrapper.properties
├── gradlew
├── gradlew.bat
├── README.md
├── LICENSE
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/shield/app/
        │   ├── ShieldApplication.kt
        │   ├── BootReceiver.kt
        │   ├── MainActivity.kt
        │   ├── accessibility/
        │   ├── blocklist/
        │   ├── admin/
        │   ├── lock/
        │   ├── pin/
        │   ├── stats/
        │   ├── quote/
        │   └── ui/
        └── res/
```

## الترخيص

MIT. راجع `LICENSE`.
