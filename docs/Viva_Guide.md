# Viva guide — answers you should understand, not memorize blindly

**Why Kotlin, not Flutter?** The lab example includes Kotlin activity navigation. I chose Kotlin/XML because this is a native Android project and I can demonstrate individual layouts, activities and database calls clearly.

**Why Room instead of a remote database?** Room stores records offline. The project is scoped to one manager on one device for Milestone 2; cloud synchronization is later work.

**How does login work?** Registration stores a unique email and a salted PBKDF2 hash. Login retrieves that account and verifies the entered password. SharedPreferences holds only the user ID of the current session, not the password.

**Can anyone use an email and sign in?** No. Registration requires a password, and login checks it against the stored hash. This is not a production multi-device identity service and has no email verification.

**How do meals work?** `meal_sessions` identifies a date + Breakfast/Lunch/Dinner and its rate. `meal_attendance` stores the present/absent state for each roommate. The monthly query sums only present entries.

**Why keep each meal's rate on its session?** If lunch cost changes tomorrow, yesterday's saved charge remains the same.

**What happens if attendance is changed?** `saveMeal()` uses a Room database transaction: update the session, remove that session's previous attendance and insert the new set together.

**How is a bill calculated?** Meter use equals current minus previous reading. Multiply by the price per unit. Split the resulting amount equally, or weight it by joined days in the month.

**Why store paisa rather than Double?** Whole paisa amounts avoid floating-point currency errors. The split operation distributes every remaining paisa so shares sum to the bill exactly.

**Why does the app have a dashboard?** It reads saved roommate, meal and expense records and shows current-month totals. Those are not yet payments or debt settlements.

**What is a foreign key?** A column connecting one table to another; e.g. `roommates.ownerId` refers to `users.id` and `meal_attendance.sessionId` to `meal_sessions.id`.

**What's missing?** Payment tracking, settlements, PDF reports, notifications, calendar and full move-out-date handling. These are planned for the final submission.
