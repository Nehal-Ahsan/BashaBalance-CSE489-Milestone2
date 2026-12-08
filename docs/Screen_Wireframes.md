# Milestone 2 wireframes (implemented navigation only)

These are the screen flows targeted by the XML layouts. For the final hand-in, include real screenshots after Android Studio validation.

```text
          +-------------+
          | Login       | <-----------------------+
          | Email/pass  |                         |
          +------+------+
                 |   \ register                 | logout
                 |   +---------------+           |
                 |                   v           |
                 |              +----------+     |
                 |              | Register |     |
                 |              | Flat name|     |
                 |              +----+-----+     |
                 |                   |           |
                 v                   v           |
 +-------------------------------------------------------------+
 | BashaBalance | Apartment name                               |
 +-------------------------------------------------------------+
 | Home           Members           Meals           Bills       |
 |                                                               |
 | Monthly        Add/Edit          Date selector  Category       |
 | overview       Deactivate        B / L / D      Meter inputs   |
 | Roommate       Joined-on         Meal rate      Split method  |
 | breakdown      date              Attendance     Preview/Save  |
 | Logout                            Month totals  Bill history  |
 +-------------------------------------------------------------+
```

## Functionality by screen

- **Login:** email, password, login button, registration link.
- **Register:** manager name, apartment name, email, password and confirmation.
- **Home:** current-month records and roommate-level breakdown; logout.
- **Members:** member list, add form, edit form, deactivate/reactivate.
- **Meals:** date picker; Breakfast/Lunch/Dinner; meal rate; attendance; monthly meal totals.
- **Bills:** category, meter readings or amount, equal/occupancy split, preview/save, saved bill history.

The payment, PDF, reminders and calendar screens are not in this milestone.
