# DutchKaro Android preview

A native Kotlin app for trying out individual shares, multiple bills and friend balances on one device. Use fictional data. The preview uses Android Views, runs without internet access and needs no account.

## Build on Windows

Open this directory in Android Studio. In SDK Manager install Android SDK Platform 36 and Build Tools 36.0.0 if missing. The phone can run Android 8 or later. The wrapper uses Gradle 9.3.1 and Android Gradle Plugin 9.1.0 with built-in Kotlin.

From the repository root in CMD, with the phone connected and authorized, run

```cmd
cd apps\android
gradlew.bat :app:testDebugUnitTest :app:assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

The first build fetches dependencies. The app itself needs no network. A locally built APK uses a different debug key from a supplied APK. Use one build source consistently. Switching signers requires uninstalling the preview, which deletes local data.

## Walkthrough

1. Choose **Load sample bills** on an empty ledger. Personal spending should be ₹717.50, receivables ₹1,757.50 and payables ₹150.
2. Open **Friends → Rahul → View bills**. Dinner contributes ₹400 and groceries ₹222.50 to his ₹622.50 balance. Priya paid for the cab, so you owe her ₹150.
3. Add a ₹100 purchase with Rahul and Aditya. Choose **By quantity** for three ₹20 packs, with quantities 1, 2 and 0. Choose **Share among selected people** for ₹40 of milk, selecting only yourself and Aditya. Review shares of ₹40, ₹40 and ₹20.
4. Close and relaunch to check that saved bills reopen. Switch themes. Clear the sample history at the bottom of the home screen when finished.

## Scope

The first native build uses a one-payer ledger. Expenses are dated today. Local names are labels, not verified identities. Identical names ignoring case are grouped. Drafts can be lost on rotation or process death. There is no bank access, payment initiation, settlement, remote notification, receipt scanner or online sync in the APK.

The encrypted snapshot is for a small preview. See [data model and milestones](ARCHITECTURE.md) before extending it.
