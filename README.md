# Hujjatlar — Android ilova (Capacitor 9)

Word (.docx), Excel (.xlsx, .xls, .csv, .ods) va PDF fayllarni internetsiz ochadigan Android ilova.
Ilova ID: `uz.hujjatlar.app`. minSdk 26 (Android 8), targetSdk 37.

## Nima qo'shildi (veb versiyaga nisbatan)
- **"Bilan ochish"**: Telegram, Fayllar, Gmail va boshqa ilovalarda .docx / .xlsx / .xls / .csv / .pdf faylni bosganda ro'yxatda "Hujjatlar" chiqadi.
- **"Ulashish"** orqali yuborilgan faylni ham ochadi.
- Ilovadagi "Ulashish" tugmasi Android'ning o'z ulashish oynasini ochadi.
- Telefonning "Orqaga" tugmasi: qidiruvni yopadi → bosh sahifaga qaytadi → ilovadan chiqadi.
- Ikonka va ochilish ekrani (ko'k fon).

Asosiy kod:
- `www/index.html` — ilovaning o'zi (veb versiya bilan bir xil fayl)
- `android/app/src/main/java/uz/hujjatlar/app/FileIntentPlugin.java` — boshqa ilovadan kelgan faylni qabul qiladi
- `android/app/src/main/AndroidManifest.xml` — "Bilan ochish" uchun intent-filter'lar

## APK yig'ish

### 1-usul: GitHub (kompyuterga hech narsa o'rnatmasdan)
1. Shu papkani GitHub'dagi yangi repoga yuklang.
2. Repo ichida **Actions** bo'limiga o'ting, "Android APK" ishi o'zi boshlanadi (~5 daqiqa).
3. Tugagach, **Artifacts → Hujjatlar-apk** dan APK'ni yuklab, telefonga o'rnating.

### 2-usul: Android Studio
1. Node.js 24+ va Android Studio o'rnating.
2. Papkada: `npm install`, so'ng `npx cap sync android`, so'ng `npx cap open android`.
3. Android Studio'da ▶ Run (telefon USB orqali ulangan bo'lsin).

## Google Play'ga chiqarish
1. Android Studio: **Build → Generate Signed App Bundle** → yangi keystore yarating.
   Keystore faylini va parolini albatta saqlab qo'ying: usiz ilovani yangilab bo'lmaydi.
2. Hosil bo'lgan `.aab` faylni Play Console'ga yuklang.
3. Har yangilanishda `android/app/build.gradle` dagi `versionCode` ni 1 ga oshiring.
4. Play Console uchun maxfiylik siyosati kerak: ilova fayllarni hech qayerga yubormaydi, hammasi telefonda qoladi.

## Veb qismini yangilash
`www/index.html` ni o'zgartirgach: `npx cap sync android`.
