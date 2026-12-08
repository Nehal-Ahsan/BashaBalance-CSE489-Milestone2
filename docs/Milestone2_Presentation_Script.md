# Milestone 2 video — 5 to 8 minutes (record your own working demo)

**Target duration: 6:30.** Replace narration if the running app behaves differently. Show the emulator and real Kotlin files; do not claim untested functionality.

**0:00–0:35 / Introduction**

“Assalamu Alaikum. This is BashaBalance, my CSE489 Android project. It helps students sharing an apartment record their three daily meals and common bills. For Milestone 2 I built the login system and four features; payment management and final reports are still planned.”

**0:35–1:25 / Register, login, logout**

Create a test account. Log out and log in again. In Android Studio show `RegisterActivity.kt`, `LoginActivity.kt` and `util/Auth.kt`.

“I store the manager account in Room and verify a salted password hash. Only the session user ID is remembered locally.”

**1:25–2:20 / Roommates**

Add three roommates; edit one phone number. Open `MembersFragment.kt` and `RoommateEntity`.

“Each roommate has a name, optional phone and joining date. I can deactivate somebody without deleting old records.”

**2:20–3:40 / Meals**

Show Breakfast at ৳30 with two present, Lunch at ৳60 with three present and Dinner at ৳50 with one present. Save each, switch back, show monthly totals. Open `MealsFragment.kt` and `MealDao`.

“Each date has three separate meal sessions, and present roommates are charged the rate saved for that session.”

**3:40–4:50 / Bills**

Use previous meter 1250, current 1400 and rate ৳8. Preview ৳1200. Split equally among three: ৳400 each. Save and reopen history. Explain `BillsFragment.kt` and `BillingMath.kt`.

“Bill calculations are done in paisa and saved as expenses plus individual shares.”

**4:50–5:35 / Home and code structure**

Show the monthly overview and Kotlin directories `data`, `ui`, `util`. Explain Room entities/DAOs and transactions.

**5:35–6:15 / Next steps**

“Next I will add payment tracking, roommate settlements, PDF reports, notifications and a meal calendar. At this stage the app shows recorded charges, not completed payments.”

**6:15–6:30 / Close**

“Thank you.”

## Recording checklist

- Use a **real app run**, not screenshots of a design tool.
- The video must be between 5 and 8 minutes.
- Demonstrate registration and login, four project features, code explanation and the next work plan.
- Upload to Google Drive and ensure the instructor can open it.
