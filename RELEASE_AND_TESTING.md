# MovieSlate — persistence, export, QA and release

## Implemented in this project

- Slate editor fields are loaded from app-private `SharedPreferences` when the app starts.
- Saving any edit writes the slate fields to local storage. Condition changes are persisted immediately.
- The existing menu on both landscape and phone layouts exposes **Export PDF** and **Export PNG image**.
- Exports are high-resolution (1600 px wide) and include company, cleanroom/intervention details, date/time, grades, operators, test personnel, condition, test number, notes, intervention ID and protocol number.
- On Android 10+, exports are written to the public Downloads collection via `MediaStore`; the item is marked visible only after writing succeeds. Failed exports are deleted. Older Android versions use the app-specific Downloads folder.
- No signing credentials or passwords are stored in source control.

## Manual QA checklist — phone and tablet

1. Edit each field, tap Save, close the app fully, reopen it and verify values remain.
2. Edit Condition to arbitrary text (including punctuation), restart and verify it remains.
3. Edit Notes with multiple lines, restart and verify line breaks remain.
4. Cancel an edit and verify the saved value is unchanged.
5. Export PDF and PNG from the menu in portrait phone layout and landscape tablet layout.
6. Open both exports from Downloads and verify text is readable, no content is clipped, and the file opens successfully.
7. Repeat export several times and verify unique filenames.
8. Test a long company name and long Notes field; confirm the on-screen layout and export remain usable.
9. Rotate the device and confirm the same saved data is displayed.

## Release build

1. In Android Studio, run **Build > Make Project** and resolve any errors.
2. Run the manual QA checklist above on a real phone and tablet/emulator.
3. Set the final `versionCode` and `versionName` in `app/build.gradle.kts` before publishing.
4. For a signed APK/AAB, use **Build > Generate Signed Bundle / APK** in Android Studio. Create a keystore, store it securely outside the repository, and back it up safely. Never commit keystore files or passwords.
5. Choose APK for direct installation or Android App Bundle (AAB) for Google Play, then test the generated release artifact before distribution.

## Build verification limitation

The Gradle wrapper could not download its configured Gradle distribution in the current environment because network DNS access to `services.gradle.org` was unavailable. Run `./gradlew assembleDebug testDebugUnitTest` in Android Studio or an environment with the configured Gradle distribution available to verify compilation and tests.
