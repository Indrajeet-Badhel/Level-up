# Level Up

An offline-first Android study planner for DSA, aptitude, machine learning, and backend engineering. Checkpoints, notes, practice logs and review queues are stored on the device.

## Update workflow

Settings > Check for updates reads `update.json` from the `main` branch. When its `versionCode` exceeds the installed version, the app downloads the APK from `releases/` in this repository and launches Android's installer. Internet access and user confirmation are required. Android may ask for permission to install apps from this source.

To publish a new version: increment the version in `AndroidManifest.xml`, build and sign with the **original private signing key**, place the signed APK in `releases/`, and update `update.json` with the same version code and APK URL. Commit and push the APK before the updated manifest, or in the same commit. Never commit the signing key. Back up the signing key securely: losing it means future APKs cannot update existing installations.

The APK installer checks that updates have the same package name and signing certificate. User progress remains in app storage for normal in-place updates; users should back up their notes before installing an update.

## Local build

The manual build script uses the Android SDK and JDK paths defined in `build-manual.ps1`; adjust them for your machine. It requires the existing signing keystore at `build-manual/debug.keystore`. This file is ignored by Git and must be backed up separately. Run `powershell -ExecutionPolicy Bypass -File .\build-manual.ps1`. The generated APK is `build-manual/LevelUp.apk`.

The update endpoint and installer require a network connection; all other app features operate offline. No salary or placement outcome is guaranteed.

