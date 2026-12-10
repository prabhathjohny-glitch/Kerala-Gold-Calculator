# Kerala Gold Rate Calculator for Android

Android wrapper for the published Kerala Gold Rate Calculator, powered by Prabhath Johny. The APK opens the responsive calculator directly and uses the same live gold-rate service as the website. An internet connection is required. The chart updates, estimates, and branding come from the published site.

The app opens directly in the mobile layout. The purple header displays the full app name in gold and the approved ₹ / PJ artwork. The live International Gold Rate panel and its two charts inherit the website’s auto-scroll.

The Android share sheet receives the estimate PNG and its summary text. Choose WhatsApp if installed and check the draft before sending. CSV exports go to Downloads, and Print opens Android's print dialog. These native actions require a current Android System WebView.

## Build an installable APK on GitHub

1. Extract this ZIP and upload its contents to the repository root. Include the `.github` and `app` folders and the root Gradle files. In your existing repository, the bundled `.github/workflows/build-apk.yml` replaces any earlier version of that workflow.
2. Push to `main`. Alternatively, select **Actions → Build Android APK → Run workflow**.
3. Open the completed run. In **Artifacts**, download **Kerala-Gold-Rate-Calculator-APK**.
4. Extract the artifact ZIP. Transfer `Kerala-Gold-Rate-Calculator-debug.apk` to your Android 10+ phone and open it to install the test build.

Example with Git after creating the empty GitHub repository:

```sh
git init -b main
git add .
git commit -m "Add Kerala Gold Rate Calculator Android app"
git remote add origin https://github.com/YOUR-USERNAME/YOUR-REPOSITORY.git
git push -u origin main
```

The workflow builds a debug-signed APK for testing, with no signing secrets needed. For repeat distribution, use a release keystore so updates are signed consistently. Separate GitHub runners can generate different debug keys. If an update fails with a signature mismatch, uninstall the previous test build before installing the new one.

## Build locally

Install JDK 17, Gradle 8.9, Android SDK platform 35 and build tools 35.0.0. Set the SDK path and run `gradle :app:assembleDebug`.

After installing a test build, open both international gold charts, fetch the 22K rate, calculate an estimate, and verify the WhatsApp share draft and CSV download on the phone.
