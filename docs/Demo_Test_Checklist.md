# Demo / manual acceptance checklist

Use a fresh installation and an emulator or physical Android device. Tick each item only after observing it.

## Login
- [ ] Create a new account with valid email and 8+ character password
- [ ] Registration rejects bad email and mismatched passwords
- [ ] Log out and log back in using the same credentials
- [ ] Incorrect password is rejected
- [ ] Stop and relaunch the app; the signed-in session is restored

## Roommates
- [ ] Add Arafat, Nabil and Rafi; use a joining date in the current month or earlier
- [ ] Edit a phone number and reopen the saved entry
- [ ] Deactivate one roommate and confirm it is excluded from new bills
- [ ] Reactivate the roommate for the next step

## Meal attendance
- [ ] Save Breakfast on today's date at ৳30 for two attendees
- [ ] Save Lunch at ৳60 for three attendees
- [ ] Save Dinner at ৳50 for one attendee
- [ ] Switch between meals and confirm saved checkboxes remain correct
- [ ] Reopen Breakfast and check monthly meal count and total
- [ ] Choose a date before a member's join date and verify that member isn't charged

## Utility bills
- [ ] Electricity: previous 1250, current 1400, rate ৳8 → total ৳1200
- [ ] Equal split among 3 members → ৳400 each
- [ ] Save a bill and reopen the Bills tab to see its history
- [ ] Try occupancy split with different join dates and verify displayed shares sum to total
- [ ] Check previous reading larger than current → input rejected
- [ ] Check blank/negative amount → rejected

## Dashboard and data persistence
- [ ] Home shows appropriate meal counts and bill shares
- [ ] Logout/login preserves existing records
- [ ] Second manager account doesn't see first manager's data

## Submission evidence
- [ ] Gradle build succeeded (record Android Studio and device version)
- [ ] 5–8 minute real screen recording created and shared in Google Drive
- [ ] GitHub repository public or access given to `rahman9909`
- [ ] All prompt disclosures and actual references included under `Doc/`
- [ ] Any real changes/tests recorded in `Validation_Results.md`
