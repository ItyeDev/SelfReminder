# SelfReminder – Android App Development Prompt

## Overview

Build a native Android task manager application called **SelfReminder**. The app allows users to manage tasks and sub-tasks with flexible reminder, recurrence, and snooze capabilities. The app UI and all text must be in **English**.

---

## Target Platform

- **Minimum SDK**: Android 16 (API level 35+, targeting Android 16)
- **Language**: Kotlin
- **Architecture**: MVVM with Repository pattern
- **Local Database**: Room (SQLite)
- **Dependency Injection**: Hilt
- **UI**: Jetpack Compose with Material 3

---

## Core Features

### 1. Task Management

- Users can **add**, **edit**, and **delete** tasks.
- Each task has:
  - Title (required)
  - Description (optional)
  - Due date/time (optional)
  - Reminder (optional) — see Reminder Rules below
  - Recurrence (optional) — see Recurrence Rules below
  - Completion status (done / not done)
  - List of sub-tasks (optional)

### 2. Sub-Task Management

- Each task can have one or more **sub-tasks**.
- Users can **add**, **edit**, and **delete** sub-tasks within a task.
- Each sub-task has:
  - Title (required)
  - Completion status (done / not done)
  - Reminder (optional) — see Reminder Rules below

### 3. Search, Filter & Sort

- **Search**: full-text search across task and sub-task titles from a search bar on the Task List screen.
- **Filter**: filter the active task list by:
  - Has reminder / No reminder
  - Has sub-tasks / No sub-tasks
- **Sort**: sort the active task list by:
  - Creation date (default, newest first)
  - Due date (nearest first)
  - Title (A–Z)

### 4. Reminder Rules

- **Task without sub-tasks**: A single reminder can be set on the task itself.
- **Task with sub-tasks**: Reminders are set **per sub-task**, not on the parent task. If a task gains sub-tasks after a task-level reminder was set, migrate or prompt the user to reassign that reminder to the sub-tasks.
- A reminder consists of a specific **date and time** at which the user will be notified.

### 5. Recurrence Rules

- A reminder can optionally be set to **repeat**:
  - Daily
  - Weekly (same day of week)
  - Monthly (same day of month)
  - Custom interval (every N days)
- When a recurring reminder is acknowledged (snoozed or dismissed), the next occurrence is automatically scheduled.
- Recurrence is only applicable to tasks without sub-tasks. Sub-task reminders are one-off only.
- The user can stop recurrence at any time from the Task Detail screen.

### 6. Reminder Notifications

- When a reminder fires, display an **Android notification** with:
  - Task (and sub-task) title
  - Action buttons: **Snooze** and **Dismiss**
- Notifications must work even when the app is in the background or closed.
- Use `AlarmManager` (with exact alarms, handling Android 12+ exact alarm permissions) and a `BroadcastReceiver` to trigger notifications on time.
- Define a dedicated **notification channel** (`reminders`) so users can control importance, sound, and vibration from system settings.
- Snooze and Dismiss actions must be available on the **lock screen** (set `Notification.VISIBILITY_PUBLIC`).

### 7. Snooze

- When the user taps **Snooze** on a notification, present a choice of snooze durations:
  - 5 minutes
  - 10 minutes
  - 15 minutes
  - 30 minutes
  - 1 hour
  - 2 hours
  - Tomorrow (same time, next day)
  - Custom (user picks a date/time)
- After snoozing, reschedule the alarm for the chosen duration and show a confirmation snackbar.
- The Snooze bottom sheet is also accessible from within the **Task Detail screen** (not only from notifications).

### 8. Dismiss / Postpone

- When the user taps **Dismiss** on a notification, the task (or sub-task) is moved to the **Recycle Bin** — it is soft-deleted (not permanently removed) and its pending alarm is cancelled.
- Tasks in the Recycle Bin can be **restored** to their original state, including re-scheduling any reminder they had.
- Tasks in the Recycle Bin can also be **permanently deleted** (with a confirmation dialog).
- Optionally offer a **Postpone** option that lets the user set a completely new reminder date/time via a date-time picker instead of dismissing to the bin.

---

## Screens & Navigation

Use **Jetpack Navigation Compose** with the following screens:

| Screen | Description |
|---|---|
| **Task List** | Main screen showing all tasks. Each task row shows title, due date (if set), reminder/recurrence indicator, sub-task count, and completion checkbox. Includes search bar and filter/sort controls. |
| **Task Detail / Edit** | Full-screen form to create or edit a task. Includes fields for title, description, due date/time, reminder picker, recurrence picker, and a sub-task section. |
| **Sub-Task Edit** | Inline or bottom-sheet form to add/edit a sub-task within the Task Detail screen. Includes title and reminder picker. |
| **Snooze Picker** | Bottom sheet shown after tapping Snooze on a notification or from within the Task Detail screen, listing snooze duration options including Custom. |
| **Recycle Bin** | Screen listing all soft-deleted tasks. Each row shows the task title, reason (completed / dismissed), and the date it was moved to the bin. Actions: **Restore** (returns task to the active list and re-schedules any future reminders) and **Delete Permanently** (with confirmation dialog). An **Empty Bin** button clears all items (with confirmation). Tasks are auto-purged after **30 days**. |
| **Onboarding** | First-run 3-step walkthrough (shown once): (1) adding tasks, (2) setting reminders, (3) the Recycle Bin. Skippable. |

---

## Permissions

Request and handle the following permissions at runtime:

- `POST_NOTIFICATIONS` (Android 13+)
- `SCHEDULE_EXACT_ALARM` / `USE_EXACT_ALARM` (Android 12+)
- `RECEIVE_BOOT_COMPLETED` (to reschedule alarms after device reboot)

---

## Data Model (Room Entities)

```kotlin
enum class Recurrence { NONE, DAILY, WEEKLY, MONTHLY, CUSTOM }

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val dueDateTimeMillis: Long? = null,
    // Only used when the task has NO sub-tasks
    val reminderDateTimeMillis: Long? = null,
    val recurrence: Recurrence = Recurrence.NONE,
    val recurrenceIntervalDays: Int = 0,     // used when recurrence == CUSTOM
    val isCompleted: Boolean = false,
    val isDeleted: Boolean = false,          // true = in Recycle Bin
    val deletedReason: String = "",          // "completed" | "dismissed" | "swiped"
    val deletedAtMillis: Long? = null,       // timestamp when moved to bin
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "sub_tasks", foreignKeys = [
    ForeignKey(entity = Task::class, parentColumns = ["id"],
               childColumns = ["taskId"], onDelete = ForeignKey.CASCADE)
])
data class SubTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long,
    val title: String,
    val reminderDateTimeMillis: Long? = null,
    val isCompleted: Boolean = false
)
```

---

## Business Logic Rules

1. A task can have 0 or more sub-tasks.
2. **If a task has 0 sub-tasks**, its `Task.reminderDateTimeMillis` is active and a notification is scheduled for it.
3. **If a task has ≥ 1 sub-task**, `Task.reminderDateTimeMillis` is ignored; only `SubTask.reminderDateTimeMillis` values are used.
4. **Completing a task** (checking it as done) cancels all pending reminders for it and its sub-tasks, then moves it to the Recycle Bin (`isDeleted = true`, `deletedReason = "completed"`, `deletedAtMillis = now`). It no longer appears in the active task list.
5. Completing a sub-task cancels that sub-task's pending reminder. Sub-tasks are NOT individually moved to the Recycle Bin — they travel with their parent task.
6. **Dismissing** a task (from a notification or from the UI) sets `isDeleted = true`, `deletedReason = "dismissed"`, `deletedAtMillis = now`, cancels all related alarms, and removes it from the active task list.
7. **Swipe-to-delete** on the Task List screen sets `deletedReason = "swiped"` and soft-deletes to the Recycle Bin with an **Undo** snackbar.
8. **Restoring** a task from the Recycle Bin sets `isDeleted = false`, `deletedReason = ""`, `deletedAtMillis = null`. If the restored reminder time is in the future, re-schedule the alarm. If the reminder time has already passed, clear it and prompt the user to set a new one.
9. **Permanently deleting** a task from the Recycle Bin removes the row and all its sub-tasks from the database (cascade).
10. Tasks in the Recycle Bin are **auto-purged after 30 days** (run a cleanup job on app start).
11. **Recurring reminders**: after a recurring task's notification is snoozed or dismissed, automatically schedule the next occurrence based on the recurrence rule. Recurrence is stopped when the task is moved to the Recycle Bin.
12. When sub-tasks are added to a task that already has a task-level reminder, show a dialog: "This task now has sub-tasks. Move the reminder to all sub-tasks?". If confirmed, copy the reminder to each sub-task and clear `Task.reminderDateTimeMillis`.

---

## UI / UX Guidelines

- Follow **Material Design 3** guidelines.
- Support both **light** and **dark** themes.
- Provide a custom **app icon** and a **splash screen** (using the Splash Screen API).
- Use a **FAB** on the Task List screen to add a new task.
- Swipe-to-delete on task rows moves the task to the Recycle Bin (soft delete) with an **Undo** snackbar to immediately restore it.
- A **Recycle Bin** icon in the top-app-bar of the Task List screen navigates to the Recycle Bin screen.
- Visual indicator (bell icon) on tasks/sub-tasks that have an active reminder; show a repeat icon if the reminder is recurring.
- When a task is checked as completed, animate it out of the active list and move it to the Recycle Bin (no separate "completed" section in the active list).
- Empty state illustration/message when there are no active tasks.
- **Accessibility**: all interactive elements must have content descriptions for TalkBack; minimum touch target size 48 × 48 dp.

---

## Project Structure

```
app/
├── data/
│   ├── db/             # Room database, DAOs
│   ├── model/          # Task, SubTask, Recurrence entities
│   └── repository/     # TaskRepository
├── di/                 # Hilt modules
├── notifications/      # NotificationHelper, AlarmScheduler, BootReceiver, ReminderReceiver
├── ui/
│   ├── onboarding/     # OnboardingScreen (shown once on first launch)
│   ├── tasklist/       # TaskListScreen, TaskListViewModel
│   ├── taskdetail/     # TaskDetailScreen, TaskDetailViewModel
│   ├── recyclebin/     # RecycleBinScreen, RecycleBinViewModel
│   └── components/     # Reusable composables (SnoozeBottomSheet, ReminderPicker,
│                       #   RecurrencePicker, FilterSortSheet, PriorityChip, etc.)
└── MainActivity.kt
```

---

## Additional Notes

- All user-facing strings must be in `res/values/strings.xml` (English).
- Reschedule all active alarms in a `BootReceiver` on `BOOT_COMPLETED` so reminders survive reboots.
- Handle the case where the user revokes exact alarm permission gracefully (show a settings deep-link).
- Enable **Android Auto Backup** (`android:allowBackup="true"`, `android:fullBackupContent`) so tasks are restored when the user switches devices.
- Run a **cleanup job** on every app start to permanently delete Recycle Bin items older than 30 days.
- Write at least basic unit tests for the repository, alarm scheduling logic, recurrence calculation, and the 30-day auto-purge logic.
