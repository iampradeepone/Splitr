<div align="center">

<img src="docs/readme/hero.svg" alt="Splitr: splitting bills, not friendships. A phone shows Home with the overall balance, who to remind, quick links and groups, beside a settled trip, a UPI payment and a split expense." width="100%">

<br>

**Splitr is an offline Android app for sharing costs with friends, flatmates and travel groups.**<br>
Add expenses as they happen, and Splitr works out who owes whom and settles the group in the fewest payments.<br>
No account, no sign-up, no cloud.

<br>

![Version](https://img.shields.io/badge/version-1.32-0B3C36?style=for-the-badge&labelColor=0B3C36&color=FCE7B6)
![Android](https://img.shields.io/badge/Android-8.0%2B-0B7577?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.1-0B7577?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-0B7577?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Tests](https://img.shields.io/badge/unit%20tests-400%2B-0B3C36?style=for-the-badge)
![Offline](https://img.shields.io/badge/works-offline-0B3C36?style=for-the-badge)

**[⬇ Download Splitr for Android](https://github.com/iampradeepone/Splitr/raw/main/releases/Splitr.apk)** (version 1.32, Android 8.0 or newer)

[**Features**](#-features) &nbsp;·&nbsp; [**How it works**](#-how-it-works) &nbsp;·&nbsp; [**Design**](#-design) &nbsp;·&nbsp; [**Get started**](#-get-started) &nbsp;·&nbsp; [**Privacy**](#-privacy) &nbsp;·&nbsp; [**Changelog**](docs/CHANGELOG.md)

</div>

<br>

## ✦ Why Splitr

<table>
<tr>
<td width="33%" valign="top">

### 🔒 Yours alone
Your data lives on your phone. Splitr's own manifest doesn't ask for the internet, and nothing is tracked, uploaded or sold.

</td>
<td width="33%" valign="top">

### 🤝 Fair to the paisa
Money is kept in whole paise, never floating point. Five ways to split, several payers per bill, and rounding that always adds up.

</td>
<td width="33%" valign="top">

### ⚡ Settled fast
Splitr turns a tangle of IOUs into the fewest payments, then opens your UPI app with the amount filled in.

</td>
</tr>
</table>

<br>

## ✦ Features

### Split anything

| | |
| --- | --- |
| **Five split modes** | Equally, exact amounts, percentages, shares, or equal with +/− adjustments. A live summary shows what's left to assign. |
| **Split with a friend** | No group needed. Pick who paid, then *split equally*, *they owe it all* or *custom amounts*. The button tells you the result: "Save, Kavya owes you ₹1,200". |
| **Just me** | A private expense tracker for what you spend on your own, with its own budget. |
| **Several payers** | One bill, paid by more than one person. Balances, reports and Insights count every payer. |
| **65 currencies** | Pick from one-tap chips or search by place ("Bali", "Dubai"). Each group remembers its last rate; balances stay in rupees. |
| **Smart categories** | Splitr guesses the category from the description. Search the picker ("petrol" finds Fuel), or tap one this group used recently. |
| **Trip dates** | Give a trip its first and last day, and the wrap-up knows exactly when it ends. |

### Settle up

| | |
| --- | --- |
| **Fewest payments** | Nets everyone's balance and matches who owes with who's owed. Switch to *Every debt* to see each one. |
| **Pay by UPI** | One tap opens your UPI app with the payee and amount filled in. Splitr reads the app's reply and shows done, pending or failed. |
| **How it was paid** | Every payment remembers UPI, cash or another way, and Activity shows it ("by UPI"). |
| **Friendly reminders** | Friendly, short or firm messages, sent on WhatsApp or SMS, with your UPI link inside. A follow-up stays quiet if the debt is already settled. |
| **Payment moment** | A paper receipt stamped with a tick, a chime and a haptic when a payment goes through. "Goa trip is now settled for you." |

### See where it went

| | |
| --- | --- |
| **Insights** | Spending by day, week or month, where it went by category, who paid, and a fair "vs last period". Tap any bar to see the expenses behind it. |
| **Trip wrap-up** | The total, each day's spending, the biggest spend and biggest day, who paid the most and who paid what, shareable as an image. |
| **Search and Activity** | Find any expense by name, note, place, category or amount. Every change is logged with undo, for one group or all of them. |
| **Reports** | A chat-ready image (optionally with your UPI QR, to get paid), an A4 PDF, a spreadsheet or plain text. |

### Share and stay safe

| | |
| --- | --- |
| **Phone-to-phone sync** | Scan a QR code, or connect nearby over Bluetooth or Wi-Fi Direct. Changes merge by time, and each connection must prove it knows the group first. |
| **Encrypted backups** | Password-protected `.splitr` files (AES-256-GCM, key from PBKDF2). A restore is all or nothing. |
| **App lock** | Fingerprint or screen lock on launch and after 30 seconds away. Screenshots can be blocked. |

<br>

## ✦ How it works

1. **Add an expense.** Type the amount on Splitr's number pad, pick who paid and how to split. The category fills itself in.
2. **Splitr keeps the score.** Balances are worked out fresh from expenses and payments every time, so they can't drift.
3. **Settle in the fewest payments.** Pay by UPI from Settle up, or mark a payment received. Everyone squares up to the paisa.

<details>
<summary><b>Under the hood</b></summary>

<br>

- **Money is whole paise** (`Long`), never floating point. Amounts are capped at ₹1,000 crore so nothing overflows.
- **Rounding:** equal splits hand leftover paise to the first people; percentage and share splits use largest-remainder rounding; *every debt* rounds each bill as a table so every share and payer total comes out exact.
- **Simplification** nets everyone's balance, then matches debtors with creditors for the minimum number of transfers.
- **Sync** exchanges a group file. Every expense, payment and member has a UUID and an `updatedAt` time; the newer copy wins. Deletions are soft, so they sync too. An edit is always stamped newer than the version it replaces, so a phone with a slow clock can't lose its own edits.
- **Database:** Room (SQLite) at schema version 7, with migrations from every earlier version.

</details>

<br>

## ✦ Design

**Forest & Paper:** warm paper, deep forest cards, honey for highlights and coral for money you owe. Calm and premium, with the numbers that matter set large.

<img src="docs/readme/palette.svg" alt="The six Splitr colours: Forest #0B3C36, Teal #0B7577, Honey #FCE7B6, Paper #F7F2ED, Mint #A8DDCF and Coral #FF7163." width="100%">

| | |
| --- | --- |
| **Type** | Poppins throughout (SIL Open Font License, in `assets/licenses`). Amounts use fixed-width digits, with the ₹ and paise set smaller. |
| **Icons** | Custom line icons at a 1.5 stroke; the selected tab turns filled. |
| **Motion** | Cards grow into the screens they open. Tab icons answer a tap (the roof nods, the bars grow), and amounts roll from the old figure to the new. Everything calms down with reduced motion. |
| **Haptics** | One vocabulary: a tick for chips and segments, a toggle for switches, a confirm when something is saved or paid. |
| **Light and dark** | Every colour has a night version, and text meets WCAG AA contrast in both. |
| **Phones to tablets** | Tablets and unfolded foldables get a side rail and two panes for Groups, Insights and Settle up. |

The tokens live in `ui/theme/Theme.kt`: colours (`C`), the type scale (`T`), spacing (`Space`, `Gutter`), corner radii (`Radius`) and motion (`Dur`, in `ui/components/Motion.kt`).

<br>

## ✦ Get started

| Requirement | Version |
| --- | --- |
| Android Studio | Ladybug (2024.2) or newer |
| JDK | 17 |
| Android SDK | 35 |
| Device or emulator | Android 8.0 (API 26) or newer |

**In Android Studio:** open the `Splitr` folder with **File › Open**, wait for Gradle sync, connect a phone (or start an emulator) and press **Run**.

**From the command line:**

```bash
./gradlew assembleDebug          # build a debug APK → app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug           # build and install on a connected device
./gradlew testDebugUnitTest      # run the unit tests (no device needed)
```

<details>
<summary><b>Tests</b></summary>

<br>

`app/src/test` holds 400+ JVM unit tests. Reports land in `app/build/reports/tests/testDebugUnitTest/index.html`.

| File | Covers |
| --- | --- |
| `MoneyTest`, `MoneyCorrectnessTest` | Indian number grouping, parsing, limits, signed adjustments |
| `SplitTest` | All five split modes, rounding, saved default splits |
| `BalancesTest` | Balances, several payers, fewest payments, every debt, Insights |
| `StoriesTest` | When each story appears, trip dates, the month comparison, ordering |
| `TripHintsTest` | Tolls reminder, settle-up nudge, day-by-day totals, recent titles |
| `CatalogTest` | Names, group types, categories, currencies, search |
| `PendingTest`, `ProfileTest` | Who owes whom on Home, profile names and day labels |
| `RepositoryTest` | Edit and undo, two-phone sync and merge, group files, backup and restore |
| `BackupTest` | Encryption, wrong passwords, tampering, damaged files |
| `PaymentsTest` | UPI links and app replies, CSV, reminders and report text |
| `SyncWireTest` | Sync chunking, group tags, join codes and the handshake |
| `MotionTest`, `AppLockSessionTest` | Easing at the edges, the app lock grant |

Add a test with every logic change: one that fails before the fix and passes after it.

</details>

<details>
<summary><b>Performance audit</b></summary>

<br>

Use a dedicated English-language test device on Android 13 or later. The fixture creates a trip with 1,200 expenses across a year, 300 of them on one day.

```bash
./gradlew :app:installDebug :app:installDebugAndroidTest
adb shell am instrument -w -e performanceFixture true -e class app.splitr.data.PerformanceFixture app.splitr.test/androidx.test.runner.AndroidJUnitRunner
./gradlew :app:generateReleaseBaselineProfile
./gradlew :benchmark:connectedBenchmarkReleaseAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=app.splitr.benchmark.PerformanceBenchmark
```

For the debug leak test, grant camera and Nearby devices permissions, turn on Bluetooth, then run this before replacing the debug APK:

```bash
adb shell am instrument -w -e performanceLeakAudit true -e class app.splitr.PerformanceLeakTest app.splitr.test/androidx.test.runner.AndroidJUnitRunner
```

</details>

<details>
<summary><b>Previews and release builds</b></summary>

<br>

**Previews.** Screens and key components have `@SplitrPreviews` (light, dark and 200% font at 360dp). Screens that use the ViewModel take the small `SplitrOps` interface, so previews pass `PreviewOps` with sample data from `PreviewData`.

**Release builds.** Signing keys aren't in the repository (`*.jks` and `*.keystore` are ignored). Create a keystore, put its details in `local.properties` or environment variables, and add a `signingConfigs` block to `app/build.gradle.kts`. Never commit the keystore or its passwords.

</details>

<details>
<summary><b>Project structure</b></summary>

<br>

```
app/src/main/java/app/splitr/
├── MainActivity.kt          Entry point, app lock, theme, shortcuts
├── AppViewModel.kt          UI state and actions
├── SplitrOps.kt             What the screens need from the ViewModel
├── data/
│   ├── Entities.kt          Room entities: groups, members, expenses, shares, payments
│   ├── Database.kt          DAO, database and migrations (v1 → v7)
│   ├── Repository.kt        Writes, undo, sync merge, backup and export
│   ├── Model.kt             AppData, balances, simplification, money, categories
│   ├── TripHints.kt         Nudges, day-by-day totals, the trip wrap-up
│   └── Stories.kt           For you stories, not shown in the app for now
├── ui/
│   ├── Nav.kt               Navigation, bottom bar and side rail
│   ├── theme/Theme.kt       Colour, type, spacing and radius tokens
│   ├── components/          Buttons, sheets, icons, tab motion, QR, date pickers
│   └── screens/             Home, Groups, Add expense, Settle up, Insights,
│                            Trip wrap-up, Sharing, Profile and more
└── util/
    ├── Sharing.kt           Report images, PDF, CSV and share cards
    ├── Payments.kt          UPI links and replies, sync wire format
    ├── NearbySync.kt        Bluetooth and Wi-Fi Direct sync
    ├── Backup.kt            AES-256-GCM encrypted backups
    └── Reminders.kt         Follow-up reminders and notifications
```

All user-facing text is in `app/src/main/res/values/strings.xml`.

</details>

<br>

## ✦ Tech stack

| Area | Library |
| --- | --- |
| Language | Kotlin 2.1 |
| UI | Jetpack Compose with Material 3 (BOM 2024.12.01) |
| Navigation | Navigation Compose 2.8 |
| Storage | Room 2.6 (SQLite) |
| Background work | WorkManager 2.9 |
| Phone-to-phone sync | Nearby Connections 19.3 |
| QR codes | ZXing (zxing-android-embedded 4.3) |
| Security | AndroidX Biometric, AES-256-GCM via `javax.crypto` |
| Build | Android Gradle Plugin 8.7, Gradle 8.10 |

Min SDK 26 · target and compile SDK 35.

<br>

## ✦ Privacy

> **Nothing leaves your phone unless you send it.**

- Everything is stored in the app's private storage. No analytics, no ads, no account.
- Group data only leaves when you share it: a sync, a report you send, or a backup you save.
- Android's automatic Google Drive backup is turned off for Splitr's data. Moving phones uses an encrypted `.splitr` backup.
- Splitr never processes payments or touches your bank. UPI payments happen in your own UPI app.

| Permission | Why |
| --- | --- |
| Camera | Scanning a friend's group QR code |
| Bluetooth, Nearby Wi-Fi devices | Phone-to-phone sync (marked never-for-location) |
| Location, Wi-Fi state (Android 12 and older) | Android needs them to find nearby phones there; Splitr never reads your location |
| Notifications | Payment reminders and budget alerts |

Contacts are picked with the system picker, so Splitr needs no contacts permission and reads only the chosen name.

<br>

## ✦ Accessibility

- Main actions use 48dp touch targets, and switches, tabs and radio choices tell TalkBack their state.
- Screens reflow at 200% font size: quick links stack, rows wrap and long names shrink to fit.
- All text is in `strings.xml`, in sentence case, with plurals for counts.

<br>

## ✦ Contributing

Issues and pull requests are welcome. Please:

1. Keep Splitr offline-first: no network calls, analytics or new permissions.
2. Use the theme tokens (`C`, `T`, `Space`, `Radius`, `Dur`) and shared components, not hard-coded values.
3. Put new text in `strings.xml`, in sentence case.
4. Keep logic out of screens: put it in `data/` or `util/` and add a unit test.
5. Add a Room migration for any schema change.
6. Run `./gradlew testDebugUnitTest assembleDebug` before opening a pull request.

<br>

## ✦ What's new in 1.32

- **Calmer pages:** Home leads with the balance, a group's expenses sit in one panel, and every page has one main button.
- **One group is enough:** with a single group, Home shows who owes whom, the latest expenses and Add expense in one card.
- **Edit profile in its own sheet:** your face and name stay in view and change as you edit. Nothing changes until you save.
- **Insights opens on your latest spending,** never on an empty month, with arrows to step back through the dates.
- **Payments in one step,** with a paper receipt when it's done, and QR codes that scan more easily.
- **New share cards, report image and PDF,** matching the app.
- **Clearer backup and restore:** see your password as you type, and see the backup's date before you restore.
- **Fits more phones:** layouts for a phone on its side, small screens, large text and long names, and better TalkBack labels.

Every version is in the [changelog](docs/CHANGELOG.md).

<br>

<div align="center">

<sub>Splitting bills, not friendships.</sub>

</div>
