# رادار حلها بلس — HalhaPlus Radar

تطبيق أندرويد محلي بالكامل (بدون روت أو خوادم خارجية) لمراقبة إشعارات **واتساب** و**واتساب أعمال** و**تليجرام**، وتصفية الرسائل العربية بذكاء وفق قواعد مخصصة، وتسجيل الصيدات، وإرسال ردود تلقائية شبيهة بالبشر في الخلفية عبر `RemoteInput API`.

## المميزات الرئيسية
- **مراقبة الإشعارات المحلية (`RadarNotificationListenerService`)**: يدعم `MessagingStyle` والبيانات القياسية مع ذاكرة منع التكرار (`DeduplicationCache`) لمدة 10 ثوانٍ.
- **محرك تصفية عربي ذكي (`MessageFilterEngine`)**: توحيد الهمزات (`أ/إ/آ -> ا`)، التاء المربوطة (`ة -> ه`)، الألف المقصورة (`ى -> ي`)، وإزالة التشكيل، مع قوائم المجموعات والكلمات الإيجابية والسلبية.
- **محرك الرد التلقائي الآمن (`AutoReplyManager`)**: تأخير عشوائي بشري، فترة تهدئة لكل مرسل/مجموعة، حد يومي للردود، استبدال `{الاسم}` و`{المجموعة}`، ووضع التنبيه فقط (`ALERT_ONLY`).
- **خدمة خلفية مستمرة (`RadarForegroundService`)**: نوع `specialUse` مع إشعار حالة مستمر وإدارة صلاحيات النظام.
- **واجهة عربية RTL داكنة (Jetpack Compose + Material 3)**: لوحة التحكم، سجل الصيد، القواعد، والإعدادات.

## التقنيات المستخدمة
- Kotlin 100% + Coroutines & StateFlow
- Jetpack Compose + Material 3 + Navigation Compose
- Room Database (KSP) + Jetpack DataStore (Preferences)
- MVVM + Clean Repository Pattern + Manual DI (`AppContainer`)
- `minSdk = 26` | `compileSdk = 35` | `targetSdk = 35`

## البناء والتشغيل
```bash
./gradlew assembleDebug
```
أو عبر **GitHub Actions** من تبويب Actions لتحميل ملف `HalhaPlus-Radar-Debug-APK` مباشرة.
