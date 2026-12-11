# صفقة | Safqah — تطبيق مزادات (Jetpack Compose)

ألوان التطبيق: **أبيض + أسود + لبني**
- الوضع الفاتح: خلفية بيضاء ونص أسود.
- الوضع الداكن: خلفية سوداء ونص أبيض (يتبع إعداد الجهاز تلقائياً).
- اللبني (Light Blue) لون الأزرار والأسعار والتمييز.

## التشغيل
1. فك الضغط.
2. Android Studio ← File ← Open ← اختار مجلد `Safqah`.
3. استنى Gradle Sync (محتاج إنترنت أول مرة). لو طلب ترقية AGP/Gradle اقبل.
4. شغّل على محاكي أو موبايل (Android 7.0+ / API 24).

> الصور بتتحمل من الإنترنت (صور من Unsplash بترخيصها المجاني)، فلازم الجهاز يكون عليه نت.
> لو النت قطع بتظهر مكانها صورة رمادية مدمجة في التطبيق (`res/drawable`) بدون كراش.
> عشان تحط صورك: بدّلها من `data/repository/ImageUrls.kt`.

## تغيير الألوان
كل الألوان في ملف واحد:
`app/src/main/java/com/safqah/app/core/designsystem/Color.kt`
(`LightPalette` للفاتح و`DarkPalette` للداكن).

## هيكل المشروع (الباكج: com.safqah.app)
```
app/src/main/java/com/safqah/app/
├── MainActivity.kt                (class)
├── SafqahApplication.kt           (class)
├── SafqahApp.kt                   (fun SafqahApp: Scaffold + NavHost + BottomBar)
├── core/
│   ├── designsystem/              Color.kt  Type.kt  Shape.kt  Spacing.kt  SafqahTheme.kt
│   │   └── components/            AuctionCard  CountdownBar  CountdownText  LiveBadge  PriceText
│   │                              PrimaryBidButton  QuickBidChip  SafqahBottomBar  SafqahSearchField
│   │                              SafqahTopBar  StatusBadge
│   ├── navigation/                Route.kt (sealed class)  SafqahNavHost.kt
│   └── util/                      CurrencyFormatter  ArabicNumberFormat  TimeFormatter  Ticker
├── domain/
│   ├── model/                     Auction  AuctionStatus  AuctionCategory  Bid  Asset  AssetSpec
│   │                              InspectionReport  Wallet  MyBid  MyBidState
│   └── repository/                AuctionRepository  BidRepository  WalletRepository  (interfaces)
├── data/repository/               FakeData  ImageUrls  FakeAuctionRepository  FakeBidRepository  FakeWalletRepository
├── di/                            AppModule (object)
└── feature/
    ├── home/                      HomeScreen  HomeViewModel  HomeUiState  components/{CategoryChipsRow, LiveAuctionCard, EndingSoonCard}
    ├── liveauction/               LiveAuctionScreen  LiveAuctionViewModel  LiveAuctionUiState
    │                              components/{LiveHeader, AssetMediaCard, CurrentBidCard, BidStreamList, BidRow, BidActionBar}
    ├── onetapbid/                 OneTapBidSheet  OneTapBidViewModel  OneTapBidUiState
    ├── assetdetails/              AssetDetailsScreen  AssetDetailsViewModel  AssetDetailsUiState
    │                              components/{GalleryHeader, InspectionCard, SpecsGrid, AuctionTermsCard, DepositBar}
    └── mybids/                    MyBidsScreen  MyBidsViewModel  MyBidsUiState
                                   components/{WalletCard, MyBidsTabs, MyBidCard}
```

## التدفق
- الرئيسية ← كارت المزاد الحي / سيارة / ساعة ← **غرفة المزايدة**
- الرئيسية ← كارت العقار ← **تفاصيل الأصل** ← "سدّد التأمين" ← غرفة المزايدة
- غرفة المزايدة ← "زايد الآن" ← **شاشة تأكيد المزايدة** ← تأكيد ← العطاء يظهر فوراً في السجل
- مزايداتي: المحفظة (إيداع/سحب شغالين) + 3 تبويبات + أزرار الكروت

## الربط بسيرفر حقيقي
البيانات حالياً تجريبية داخل التطبيق. لما يكون عندك API:
1. اكتب `ApiAuctionRepository` و`ApiBidRepository` و`ApiWalletRepository` تنفذ نفس الـ interfaces في `domain/repository`.
2. بدّلهم في `di/AppModule.kt` بدل الـ Fake.
3. احذف `FakeData.kt`.

---

## الميزات الجديدة (v1.1)

### 1) القائمة الجانبية (زر الـ 3 شرط)
اضغط الزر أعلى يمين الشاشة أو اسحب من الحافة اليمنى. فيها: الرئيسية، المزاد المباشر، مزايداتي، بطاقاتي، الإشعارات، عن التطبيق، تسجيل الدخول/الخروج.
الكود: `feature/account/AppDrawerContent.kt` + `SafqahApp.kt`.

### 2) الإشعارات
- زر الجرس أعلى الشاشة يفتح شاشة الإشعارات (النقطة الحمراء = فيه غير مقروء).
- أول تشغيل على Android 13+ بيطلب إذن الإشعارات.
- إشعار نظام حقيقي بيظهر عند: تسجيل عطاء، إيداع/سحب، إضافة بطاقة، تسجيل الدخول، وزر "إرسال إشعار تجريبي".
- تنبيه "تم تجاوز عطاءك" الحقيقي (وهو التطبيق مقفول) يحتاج سيرفر + Firebase Cloud Messaging.

### 3) البطاقات
من القائمة الجانبية ← بطاقاتي ← إضافة بطاقة. فيها تحقق Luhn وتاريخ الانتهاء وCVV، وبتحفظ **آخر 4 أرقام فقط** على الجهاز.
الإيداع من شاشة المحفظة بيطلب اختيار بطاقة. العملية **تجريبية** ولا تخصم أي مبلغ.
الدفع الحقيقي يحتاج بوابة دفع (Moyasar / HyperPay / Tap / Stripe) تحوّل البطاقة لـ Token من سيرفرهم.

### 4) تسجيل الدخول بحساب Google (Gmail)
مش هيشتغل إلا بعد ما تحط **Web Client ID** في `data/auth/AuthConfig.kt`:

1. ادخل https://console.cloud.google.com وأنشئ Project.
2. **APIs & Services ← OAuth consent screen**: اختار External، اكتب اسم التطبيق وإيميلك، وفي **Test users** ضيف إيميلك.
3. **Credentials ← Create credentials ← OAuth client ID**:
   - النوع **Android**: Package name = `com.safqah.app` و SHA-1 (تحت).
   - النوع **Web application**: خد منه **Client ID** وحطه في `AuthConfig.GOOGLE_WEB_CLIENT_ID`.
4. SHA-1: Android Studio ← تبويب **Gradle** على اليمين ← `app` ← `Tasks` ← `android` ← **signingReport**، وانسخ SHA1 من `Variant: debug`.
5. المحاكي لازم يكون **Google Play** (الأيقونة فيها Play) ومسجل عليه حساب Google.

> التطبيق بياخد الاسم والإيميل والصورة من حساب Google. لو هتعتمد عليه كحساب حقيقي لازم تتحقق من الـ ID Token على السيرفر بتاعك.

---

## الأقسام (v1.2): سيارات / عقارات / ساعات / مجوهرات
كل قسم له صفحة مستقلة (`feature/category/`):
- من الرئيسية: اضغط على أي تصنيف (سيارات فاخرة، عقارات مميزة، ...) يفتح صفحة القسم. "الكل" يفضل في الرئيسية.
- من القائمة الجانبية: قسم "الأقسام".
- داخل الصفحة: فلتر الحالة (الكل / جارية / قريباً / منتهية) + ترتيب (الأقرب انتهاءً / الأعلى سعراً / الأكثر مزايدة).
- المزاد القادم عليه زر "ذكّرني" بيبعت إشعار، والمنتهي بيعرض الترسية النهائية.

### إضافة قسم جديد (مثلاً "أراضي")
1. `domain/model/AuctionCategory.kt`: أضف `LAND("أراضي")`.
2. `feature/category/CategoryUi.kt`: أضف أيقونته داخل `when`.
3. `data/repository/FakeData.kt`: أضف مزادات بـ `category = AuctionCategory.LAND`.
القائمة الجانبية وشرائح الرئيسية بتتحدث لوحدها.

### أين ملفات الواجهة (UI)؟
- المكونات المشتركة: `core/designsystem/components/`
- الشاشات: `feature/*/…Screen.kt` والمكونات جنبها في `feature/*/components/`
- الثيم والألوان: `core/designsystem/Color.kt` و`Type.kt` و`Shape.kt`

---

## v1.3: الوضع الداكن، الإعدادات، المحفظة، الفلاتر، جوجل

- **الوضع الداكن:** مفتاح "الوضع الداكن" في القائمة الجانبية، وتحكم كامل في **الإعدادات ← المظهر** (تلقائي / فاتح / داكن). الاختيار بيتحفظ، وأيقونات شريط الحالة بتتغير معاه.
- **الإعدادات:** من القائمة الجانبية. فيها المظهر، تفعيل/إيقاف تنبيهات (المزايدات / المحفظة / المزادات)، الحساب، البطاقات، عن التطبيق.
- **المحفظة:** زر "المحفظة" في الشريط السفلي بيفتح شاشة مستقلة: الرصيد، إيداع، سحب (بحد أقصى الرصيد المتاح)، البطاقة الأساسية، وسجل العمليات. ضغطك على رصيدك أعلى الشاشة بيفتحها كمان.
- **الفلاتر (أيقونة جنب البحث):** تفتح نافذة تصفية: القسم، نطاق السعر، الترتيب، فحص معتمد فقط، البث المباشر فقط. النقطة الحمراء على الأيقونة = فلاتر مفعّلة.
- **تسجيل الدخول بجوجل:**
  - **بدون أي إعداد:** الزر يفتح شاشة اختيار حساب Gmail الموجود على الجهاز، ويربط الإيميل بالتطبيق.
  - **تسجيل دخول كامل (اسم + صورة + Token):** ضع `GOOGLE_WEB_CLIENT_ID` في `data/auth/AuthConfig.kt` وسيستخدمه التطبيق تلقائياً.

---

## v1.4: الشاشة الافتتاحية واللوجو
- اسم «صفقة» يظهر أعلى الشاشة (يتكشف من اليمين لليسار)، ثم **ينزل لنص الشاشة** بارتداد خفيف، واللوجو **في نص الشاشة** والاسم تحته. ثم يظهر التطبيق.
- الكود: `feature/splash/SplashScreen.kt` (التوقيت والحركة)، واللوجو: `core/designsystem/components/AppLogo.kt`.
- أيقونة التطبيق (Launcher) بقت نفس اللوجو: `res/drawable/ic_launcher.xml`.
- لتغيير السرعة عدّل قيم `tween(...)` و`delay(...)` في `SplashScreen.kt`.

---

## v1.5: إضافة عقار + الكاميرا + إصلاح السعر والتوقيت
- **إضافة عقار:** زر "إضافة عقار" عائم في الرئيسية، وفي القائمة الجانبية، وأيقونة في صفحة "عقارات مميزة". الكود: `feature/addlisting/`.
- **الكاميرا والمعرض:** بتفتح تطبيق الكاميرا (من غير صلاحية CAMERA)، والصور بتتنسخ لمساحة التطبيق (`files/listings`) وبتتحفظ بـ FileProvider. حتى 10 صور، وأول صورة هي الغلاف.
- **العملة والسعر:** `CurrencyFormatter` هو المكان الوحيد للعملة (`SYMBOL`). الأسعار بتتكتب بعزل اتجاهي فالرقم والعملة و(+) ما بيتبدلوش في الجمل العربي. `PriceText` بقى نص واحد على سطر واحد.
- **التوقيت:** العداد بيدعم أكتر من 24 ساعة (`يومان 03:12:45`)، وبيتحدث على حدود الثانية، وتاريخ بدء المزاد بيتحسب من الوقت الفعلي بتوقيت الجهاز (كان نص ثابت قديم).

---

## v2.0

**مزايدة لحظية مترابطة** (`FakeBidRepository` + `FakeWalletRepository` + `FakeAuctionRepository`)
- ضغطة المزايدة السريعة بتحدّث فوراً: السعر الحالي، سجل العطاءات، والرصيد المحجوز/المتاح (تحديث متفائل في الشاشة ثم تأكيد من الـ repository).
- التأمين (`DepositPolicy`) بيتحجز عند أول عطاء في المزاد، ويرجع للرصيد لو اتجاوزت أو ما فزتش.
- "مزايداتي" بتتبني من العطاءات الفعلية (متصدر / تم تجاوزك / فزت / لم أفز).

**بطاقات المحفظة:** سبب عدم التحديث كان في `DepositSheet` (اختيار البطاقة بيتثبت وقت فتح النافذة). اتصلح، وبعد إضافة بطاقة بترجع لنافذة الإيداع/السحب تلقائياً.

**بحث وفلترة حقيقية:** `SearchMatcher` (عربي: تجاهل التشكيل والهمزات والتاء المربوطة، كل الكلمات لازم تتطابق، ترتيب بالأقرب) + Debounce 250ms + فلتر حالة المزاد/السعر/الفحص/البث، في الرئيسية وصفحات الأقسام.

**تحضيرات للـ API (مش طبقة API جاهزة):** `AppError` (رسائل موحدة + قابل لإعادة المحاولة) و`FakeApi` و`AppConfig` (تأخير وهمي، `FAKE_FAILURE_RATE` لتجربة الأخطاء)، وشاشات `LoadingView` / `ErrorView` / `EmptyView` / Skeleton في الرئيسية والأقسام وتفاصيل المزاد والأصل. كل الـ repositories بترجع `Result`. مفيش شبكة ولا API client في الكود لحد ما تكتبهم بنفسك.

**مزاد جديد لأي قسم** (عقارات/سيارات/ساعات/مجوهرات) مع كاميرا ومعرض، + **مزاداتي** (QR + تقييم المشتري).

**التقييم:** تقييم البائع بعد الفوز (من "مزايداتي" أو شاشة المزاد) وتقييم المشتري بعد انتهاء مزادك (`feature/rating`).

**التنبيهات** (`AuctionEventsEngine`): تجاوز عطاءك، ينتهي قريباً (قبل 5 دقائق)، نتيجة المزاد (فزت/لم تفز)، بدء/انتهاء مزادك. المحرك بيحاكي السيرفر؛ عند ربط API استبدله بـ Push/WebSocket واجعل `AppConfig.SIMULATE_MARKET_ACTIVITY = false`.

**الثيم:** `SafqahPalette` = مصدر الألوان الوحيد. ColorScheme كامل لـ Material3 (فاتح/داكن) فمفيش ألوان بنفسجية افتراضية، وألوان فوق الصور (`OnMedia`, `MediaScrim`...) وQR (`QrForeground/QrBackground`) كلها توكنات. **ممنوع** `Color(0x..)` أو `Color.White` داخل الشاشات.

**العملة:** جنيه مصري (الافتراضي) / دولار / ريال من الإعدادات. كل المبالغ مخزنة بالجنيه وتتحول عند العرض (`CurrencyFormatter`). أسعار الصرف تقريبية ثابتة في `AppCurrency.perBase`؛ اربطها بسعر صرف حي من الـ API.

**اللغات:** العربية (RTL) والإنجليزية (LTR) من الإعدادات، وتتغير فوراً. الترجمة بتتم تلقائياً في `core/i18n/Text` (بديل Text) من القاموس `EnglishStrings` (نصوص ثابتة + قوالب فيها أرقام). أي نص ما له ترجمة بيظهر بالعربي؛ أضف سطراً في `EnglishStrings` وخلاص. لإضافة لغة جديدة: أضفها في `AppLanguage` وقاموسها.

**QR:**
- رمز QR لأي مزاد/عقار (شاشة المزاد، تفاصيل العقار، مزاداتي) مع مشاركة الرابط: `safqah://auction/{id}` و`safqah://asset/{id}`.
- مسح QR: زر في الرئيسية وفي القائمة الجانبية (Google Code Scanner: بدون صلاحية كاميرا، يحتاج Google Play Services).
- كاميرا الهاتف العادية كمان بتفتح التطبيق مباشرة على المزاد (Deep Link).
- مكتبات جديدة: `zxing:core` و`play-services-code-scanner`.
