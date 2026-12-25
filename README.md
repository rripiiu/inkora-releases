# INKORA — 0.9.24

Native Android digital notebook application. `app` contains the Android UI, handwriting, storage, PDF and study workspaces; `core-ink` contains the independently testable geometry and ink algorithms.

The main library uses opaque surfaces in both themes. It reads catalog entries and folder paths from the existing repositories. The notebook list, navigation tree and selected-page preview are implemented in `LibraryWorkspace.java`. Use **Settings → Accessibility → App language** to follow the system or choose Arabic or English. Long press a folder for actions. Choose **Folders → Manage Folders** to reach the existing file manager.

The five main sections share LibraryWorkspace. Choose System, Light, Dark or AMOLED in Settings → Appearance. Accent color edits stay in memory until Apply. Editor overlays use solid rendering even for saved glass preferences. The original glass sources and notices are retained for attribution. Explicit paper modes are independent of the chrome. Automatic paper still follows the selected theme.

## Build

Open this directory in Android Studio with JDK 17+, Android SDK 36 and compatible Gradle for Android Gradle Plugin 8.10.1. Run `gradle :app:assembleDebug`. A debug build uses its own signing identity. To update the distributed development APK without uninstalling, sign with the original owner-controlled INKORA development key. The private key is intentionally excluded from this archive.

## Tests

```sh
mkdir -p build/test
javac -d build/test $(find core-ink/src -name '*.java')
for file in core-ink/src/test/java/com/inkora/ink/*Test.java; do
  test=$(basename "$file" .java)
  java -cp build/test "com.inkora.ink.$test" || exit 1
done
```

See `MIDNIGHT-AUDIT-0.9.6.md` for the Midnight Studio changelog, reference mapping, architecture, performance and regression verification, and `MIDNIGHT-DESIGN-SYSTEM-0.9.6.md` for the design system. The 36 static original cover resources and their generator are included. Previous release records are retained. This is a signed development release with verified JVM tests and APK build, not a fully device-certified production release.

## PDF translation (0.9.38)

Select English text in a PDF and choose **Translate**. In a scanned PDF,
select a region and choose **Extract & translate**. Review the extracted text
before translating. **Copy translation** copies just the Arabic result as
plain text. Open **Show original text** to compare it with the source.

PDF translation is powered by Google Translate through
[ML Kit on-device translation](https://developers.google.com/ml-kit/language/translation).
The first use may require a model download. OCR uses the bundled English
Tesseract model. Neither translation nor OCR inserts an annotation.

## Direct APK updates (0.9.34)

Under **Settings → About → App updates**, select **Check for updates**. INKORA
uses `rripiiu/inkora-releases` by default in 0.9.35. In 0.9.34, enter that
repository once before checking. An explicitly selected repository is retained. The direct APK updater queries
the latest published stable release. Release tags use `v0.9.35` (or `0.9.35`) and
the release asset uses `INKORA-0.9.35.apk` for that example. Match the APK's
version name to the tag, increase the version code, and keep the package name and
signing certificate consistent. Publish the signed APK as a release asset.
After the download is verified, select **Install update**. Android asks the user
to confirm installation and may require enabling installation from this source.
For a Play-distributed build, use Google Play's update mechanism.
