# Tatarchani o‘rganamiz

“Татарча өйрәнәбез — Tatarcha o‘rganamiz” o‘quv qo‘llanmasining Android ilovasi.
Kotlin va Jetpack Compose’da yozilgan, internet va ruxsatlarsiz (permission) ishlaydi.

- **Darslar** – 26 ta bo‘lim (PDF), kattalashtirish va telefonga saqlash
- **Test** – 70 ta savoldan tasodifiy 10 tasi
- **Lug‘at** – o‘zbekcha ↔ tatarcha qidiruv
- **Profil** – muallif haqida ma’lumot va bog‘lanish

## Yig‘ish (build)

Kerak: JDK 17 yoki yangiroq va Android SDK (compileSdk 37.2). Eng oson yo‘li – papkani
Android Studio’da ochish.

```bash
./gradlew assembleDebug        # sinov APK: app/build/outputs/apk/debug/
./gradlew testDebugUnitTest    # testlar
```

| | |
|---|---|
| Package (applicationId) | `uz.tatarcha.organamiz` |
| Minimal Android | 7.0 (API 24) |
| targetSdk | 36 |

## Imzolangan AAB (Play Market uchun)

Imzo kaliti **Git’ga qo‘yilmaydi**, u alohida (shaxsiy xabar orqali) beriladi.

1. `signing/` papkasini (`upload.jks`, `password.txt`) loyiha papkasi **yoniga** qo‘ying.
2. Loyiha ildizida `keystore.properties` yarating:
   ```properties
   storeFile=../signing/upload.jks
   passwordFile=../signing/password.txt
   keyAlias=upload
   ```
3. ```bash
   ./gradlew bundleRelease
   ```
   Natija: `app/build/outputs/bundle/release/app-release.aab`

## Play Market’ga joylash

1. [Play Console](https://play.google.com/console) akkauntini oching.
2. Yangi ilova yarating, AAB’ni yuklang. *Play App Signing*ni yoqilgan holda qoldiring.
3. Do‘kon sahifasi: matnlar [`store/listing.md`](store/listing.md), rasmlar [`store/`](store/) papkasida.
4. *Privacy policy* havolasi:
   `https://github.com/EsanovOtabek/tatarcha-organamiz/blob/main/PRIVACY.md`
5. *Data safety*: ilova hech qanday ma’lumot yig‘maydi va uzatmaydi. Reklama yo‘q.
6. **Shaxsiy (personal) akkaunt** 2023-yil 13-noyabrdan keyin ochilgan bo‘lsa, productionga
   chiqarishdan oldin kamida **12 tester** bilan **14 kun** uzluksiz yopiq test (closed testing)
   o‘tkazish shart ([Google talabi](https://support.google.com/googleplay/android-developer/answer/14151465)).

Har bir yangi versiyada `app/build.gradle.kts` ichidagi `versionCode` ni oshiring.

## Kontent qayerda

- `app/src/main/assets/lessons/` – dars PDF’lari, ro‘yxati `assets/lessons.json`
- `app/src/main/assets/questions.json` – test savollari
- `app/src/main/assets/dictionary.json` – lug‘at
- `app/src/main/res/values/strings.xml` – interfeys matnlari va muallif haqida
- `design/logo.svg` – logotip
