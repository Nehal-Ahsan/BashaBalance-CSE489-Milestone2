# BashaBalance — CSE489 Milestone 2

**Scope:** Android registration/login + 4 project features. This is an interim submission, not the final application.

BashaBalance helps roommates track daily meals and share common apartment bills. The Milestone 2 edition is designed for a **single apartment manager using one Android device**. It stores records locally; no server or paid API is required.

## What is implemented now

| Module | Working behaviour | Main code |
| --- | --- | --- |
| Registration and login | Email validation, local account creation, salted PBKDF2 password hashing, login/logout, remembered session | `ui/RegisterActivity.kt`, `ui/LoginActivity.kt`, `util/Auth.kt` |
| 1. Roommate records | Add, edit, deactivate/reactivate, join-date selection | `ui/MembersFragment.kt`, `data/Daos.kt` |
| 2. Three daily meals | Breakfast/lunch/dinner per date, price per meal, attendance checkboxes, save and reopen, monthly totals | `ui/MealsFragment.kt`, `data/AppDatabase.kt` |
| 3. Bill calculation | Meter and flat-amount bills, equal or join-date-based monthly splitting, preview and save | `ui/BillsFragment.kt`, `util/BillingMath.kt` |
| 4. Monthly overview | Per-roommate recorded bill share, meal charges and counts | `ui/DashboardFragment.kt` |

A completed attendance record is stored by date and meal type; saving breakfast doesn't overwrite lunch. A roommate's earlier meal rates remain associated with those earlier meal sessions. All monetary storage uses *paisa* (100 paisa = 1 BDT).

## Intentionally unfinished

Payment collection/settlement, meal calendar, PDF export, bill reminders, edit/delete bill history, full occupancy move-out logic, end-to-end tests, multi-user collaboration and Firebase sync are **not** implemented in Milestone 2. See `Doc/Next_Work.md`. The dashboard displays *recorded charges*, not confirmed payments or actual debt.

## Open in Android Studio

1. Extract the ZIP. Open the **`BashaBalance_CSE489_M2_Revised`** folder (the one containing `settings.gradle.kts`).
2. Install JDK 17 and Android SDK Platform 35; in Android Studio set **Gradle JDK = 17**. (JDK 21 may also work with the declared Gradle version, but 17 is the tested compatibility target for AGP 8.7.)
3. Allow Gradle sync. Standard Gradle launcher scripts and `gradle-wrapper.jar` are included. Initial dependency downloads require an internet connection on your PC.
4. Select **app** and run on an Android emulator (API 26+) or Android device.
5. Create an account with a dummy email and a password of at least 8 characters; there is no email verification because this is a local prototype.
6. Add three roommates; use the Meals and Bills tabs; revisit Home to see stored totals.

### Try this live demo

- Create an apartment, add Arafat, Nabil and Rafi (join date on or before the current month).
- Breakfast: rate `30`, mark two present, Save. Lunch: `60`, mark three present, Save. Dinner: `50`, mark one present, Save. Reopen breakfast to verify persisted checkboxes.
- Electricity bill: previous `1250`, current `1400`, unit rate `8`, Equal split → total ৳1200, share ৳400 each.
- Home shows meal counts and bill shares. Logout, then log in and confirm records remain.

## Project structure

```
app/src/main/
  java/com/bashabalance/app/
    data/     Entities.kt, Daos.kt, AppDatabase.kt
    ui/       Login, Register, Main + Home/Members/Meals/Bills fragments
    util/     Auth.kt, BillingMath.kt
  res/layout/  XML screens and dialog
  res/menu/    Bottom navigation
Doc/
  AI_Declaration.md, AI_Prompt_Log.md, Sources_And_References.md
  Milestone2_Presentation_Script.md, Viva_Guide.md
  Database_Schema.dbml, Database_ER_Diagram.svg, Screen_Wireframes.md
  Next_Work.md, Demo_Test_Checklist.md, Validation_Results.md
  Milestone2_Progress_Report.docx
```

The sample `Kotlin/LoginNavigation` provided by the instructor was reviewed for basic activity navigation and SharedPreferences. **Its demo login does not validate actual credentials.** BashaBalance uses Room user records and a password hash instead. The provided Flutter example was also reviewed; Kotlin/XML was selected for this native Android project. No Retrofit or external API is required.

## Submission requirements from instructor

- Milestone 2: registration/login + minimum 2–3 additional features (this ZIP has four).
- Submit project source on GitHub (public repository or access for **`rahman9909`**).
- Record a **5–8 minute** video showing implemented screens, key code, and next steps; share via Google Drive.
- Keep the AI declaration, prompts, reference materials and source documentation under `Doc/`.
- The instructor's posted Milestone 2 deadline was **December 5, 2026, 11:59 PM**. This is now past; ask whether late submission is accepted.

## Verification status

The package has undergone source/manifest/XML checks and pure Kotlin calculation tests (see `Doc/Validation_Results.md`). **It has not been compiled by Android Gradle or exercised on an Android emulator in this environment.** Test it yourself before recording or claiming successful execution.
