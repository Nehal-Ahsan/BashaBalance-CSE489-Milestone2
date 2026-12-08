# Validation record — revised Milestone 2 package

These checks were performed on the source in the preparation environment. They do **not** replace Android Studio/emulator testing.

| Check | Observed result |
| --- | --- |
| XML parsing | **Pass** — 16 XML resource and manifest files parse |
| Android resource references | **Pass** — Kotlin `R.id` and `R.layout` references resolve to declared project resources |
| ViewBinding layout matching | **Pass** — eight imported binding classes match layout XML files; screen-level references checked |
| Android manifest | **Pass** — declared activities exist in Kotlin source |
| Gradle wrapper launchers | **Pass** — `gradlew`, `gradlew.bat` and valid JAR included from instructor-provided Kotlin sample |
| Standalone Kotlin business-logic compilation | **Pass** — `BillingMath.kt` compiled with local Kotlin compiler |
| Standalone calculation checks | **Pass — 12/12** scenarios covering BDT/paisa, meter billing, equal/weighted splitting, rounding, join dates and invalid inputs |
| Progress report DOCX | **Pass** — visually rendered and inspected (one page) |
| Full Android Gradle build / APK | **Not run** — no Android SDK or Gradle dependency cache available in the preparation environment |
| Emulator/physical device | **Not run** |
| GitHub and Google Drive | **Not submitted** |

**Limitations:** The Android UI source, generated Room code and full manifest resource linking have not been compiled together. Build and test in Android Studio before presenting the application as operational.
