# Work remaining after Milestone 2

The following features are planned for the **final** version, not implemented in this submission.

| Priority | Feature | Planned outcome |
| --- | --- | --- |
| 1 | Payment records | Record partial/full payments, paid/unpaid status and timestamps |
| 2 | Settlement calculation | Compute outstanding balances and suggested transfers |
| 3 | Meal calendar | Month view with per-date breakfast/lunch/dinner attendance |
| 4 | PDF report | Shareable monthly statement for each roommate |
| 5 | Notifications | Remind the manager about daily attendance and due dates |
| 6 | Billing refinements | Exit dates, mid-month move-out, expense editing and validation edge cases |
| 7 | QA and accessibility | Instrumented Android UI tests, screen-reader labels and configuration tests |
| Later | Cloud sync | Optional Firebase authentication and separate roommate devices |

## Recommended working order

Finish payment tables and the balance screen first. Then add PDF output and the calendar. Keep the app offline until the core features work reliably. Only add cloud synchronization if the final deadline allows it.

## Known Milestone 2 limitations

- A single device controls one household per registered manager account.
- Current-month occupancy allocation uses the join date for *active* roommates; it does not yet model move-out days.
- When inactive, a roommate is no longer eligible for new bills, though previously recorded shares remain stored.
- Saved bills can be viewed in the current-month history but are not yet editable.
- Dashboard totals are charge estimates/records, not reconciled wallet balances.
