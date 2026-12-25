# INKORA 0.9.19.2 — Test report

**Palm-contact fix status: pending the slow diagonal-line test on Huawei MatePad SE 11.**

The native Android build uses package `com.inkora.app`, versionCode 41 and the same release signing certificate as 0.9.19.1. The APK passed alignment and signature verification. The signing certificate SHA-256 is `5a3addc053cb5a82e113aa7f2b6af06580399c469df778f39f6be30ec630f142`.

All 56 host test classes passed. The tests include secondary pointer down/up rejection, pen takeover when a contact is already down, rejection through the remaining contact's lift, pinch centroid stability at varying scales, viewport locks, notebook pull-to-add release rules and cross-page stroke geometry. Host tests do not exercise the Huawei digitizer or Android's rendering pipeline.

| Acceptance check | Huawei MatePad SE 11 |
| --- | --- |
| Slow diagonal line with palm down and up mid-stroke | Pending |
| Palm down before pen, immediate writing without panning | Pending |
| Finger scroll without ink and finger toolbar tap | Pending |
| Repeated pinch, one-finger handoff and preview retention | Pending |
| Fling deceleration and stopping on touch | Pending |
| Fling to end followed by a separate deliberate pull | Pending |

**Checks run on physical hardware: none.** No Android device was connected to the build environment. Frame pacing, cache behavior during very fast scrolling and in-place installation were not measured on a device. A newly reached, uncached PDF or slide may show its page placeholder until the worker completes the preview.
