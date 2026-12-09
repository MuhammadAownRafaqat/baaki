# Baaki

Baaki (Urdu: "the balance left") is an Android app for small shopkeepers in
Pakistan who give goods on credit (udhaar). It tracks who owes what, shows the
total money owed, marks overdue customers, records payments, and opens WhatsApp
with a ready-written reminder. All data stays on the phone. The app works fully
offline and asks for no permissions.

## What version 1 does

1. Add a customer: name, phone number, optional note.
2. Add a due: customer, amount in PKR, date given, optional due date.
3. Record a payment against a customer. The running balance drops.
4. Home screen: total owed right now, number of overdue customers, and this
   month's total recovered.
5. Customer list sorted by the amount owed; overdue people are marked.
6. Customer screen: "Send reminder" opens WhatsApp (click-to-chat link) with a
   message that has the shop name and the amount. No WhatsApp Business API, no
   paid messages, no server. The owner taps send.
7. Settings: shop name (used in the reminder) and language
   (English / Urdu / Roman Urdu).

## Tech

- Kotlin, Jetpack Compose, Material 3, single activity, Navigation Compose
- Room database, local only
- MVVM: one ViewModel per screen, Kotlin coroutines and Flow
- minSdk 24, targetSdk 36, compileSdk 36, Gradle Kotlin DSL
- Amounts are whole rupees in a `Long`. Dates are epoch millis and are shown as
  `dd MMM yyyy`.

## Build

You need JDK 17 and the Android SDK with platform 36 and build-tools 36.

```bash
# 1. Point Gradle at your SDK (Android Studio writes this file for you).
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# 2. Debug build
./gradlew assembleDebug

# 3. Unit tests (validation, plus the Room repository on the JVM via Robolectric)
./gradlew testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Run

- Open the project folder in Android Studio and press Run, or
- Install the debug APK on a phone or emulator:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The app needs Android 7.0 (API 24) or newer. WhatsApp must be installed to open
the reminder. Without WhatsApp, the app falls back to any app that can share
text.

## Use it in 60 seconds

1. Open Settings, type your shop name.
2. Add a customer with a mobile number such as `03001234567`.
3. Open the customer, tap **Add due**, enter the amount and an optional due date.
4. Tap **Record payment** when money comes in. The balance and home totals update.
5. Tap **Send reminder** to open WhatsApp with the message written.

## Folder structure

```
.
├── settings.gradle.kts            Gradle settings and repositories
├── build.gradle.kts               Root build file (plugins only)
├── gradle/libs.versions.toml      Versions of all libraries
├── app/
│   ├── build.gradle.kts           App module: SDK levels, dependencies
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/pk/baaki/app/
│       │   │   ├── BaakiApp.kt            Application class
│       │   │   ├── AppContainer.kt        Creates the database, repository, settings
│       │   │   ├── MainActivity.kt        Single activity, applies the language
│       │   │   ├── data/                  Room entities, DAOs, database, repository, settings store
│       │   │   ├── util/                  Phone normalising, money, dates, reminder link, locale
│       │   │   └── ui/
│       │   │       ├── BaakiNavHost.kt    Routes between screens
│       │   │       ├── Common.kt          Top bar, money text, overdue badge, date picker
│       │   │       ├── Theme.kt           Material 3 colours
│       │   │       ├── home/              Home screen and HomeViewModel
│       │   │       ├── customer/          Customer list detail, add customer
│       │   │       ├── due/               Add due
│       │   │       ├── payment/           Record payment
│       │   │       └── settings/          Shop name and language
│       │   └── res/
│       │       ├── values/strings.xml             English
│       │       ├── values-ur/strings.xml          Urdu (right to left)
│       │       └── values-b+ur+Latn/strings.xml   Roman Urdu
│       └── test/                           JVM tests, including a Room test with Robolectric
```

## How balances and overdue work

- A customer's balance = sum of that customer's dues minus sum of payments.
- A customer is overdue when they still owe money and at least one of their dues
  has a due date in the past.
- "Recovered this month" is the sum of payments dated in the current month.

## Notes

- No internet permission, no login, no backend. Android backup is on, so the
  phone's own backup can copy the database.
- The language choice is stored on the phone and is applied before the screen
  is drawn.
- Amounts are formatted with Latin digits (Rs 1,250) in every language.
