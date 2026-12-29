# Tasks

## 1. Persistence Foundation

- [x] 1.1 Add Room and compatible KSP configuration through the version catalog, enable Room schema export, and verify `./gradlew :app:assembleDebug` succeeds.
- [x] 1.2 Add stable-ID Room entities, relationships, unique activity/date outcomes, DAOs, and repository operations; verify in-memory Room tests cover uniqueness, category/activity ownership, goal updates/removal, and retained history.

## 2. Domain Rules

- [x] 2.1 Implement weekly count and goal evaluation for no-goal, minimum, and maximum modes; verify JVM tests cover threshold edges, duplicate-day prevention, and explicit-no versus unrecorded outcomes.
- [x] 2.2 Implement local-date week and month range calculation; verify JVM tests cover Monday/Sunday boundaries, month-intersecting full weeks, and year transitions.

## 3. Settings and Daily Entry

- [x] 3.1 Implement category and activity settings with category deletion blocked while activities exist, activity editing, and optional weekly goal configuration; verify UI or ViewModel tests cover these rules and reject invalid targets.
- [x] 3.2 Implement selected-date navigation and yes/no entry backed by the repository; verify tests cover previous/next date, date selection, loading saved values, replacing an outcome, and leaving a date unrecorded.

## 4. Reporting and Local-Only Behavior

- [x] 4.1 Implement weekly and monthly reports grouped by category with counts for every activity and goal status where applicable; verify UI/domain tests cover no-goal activities and weeks crossing month boundaries.
- [x] 4.2 Exclude the Room database from Android cloud backup and device transfer, and confirm the manifest requests no network permission; verify the final manifest and extraction rules satisfy both constraints.

## 5. Integration

- [x] 5.1 Connect daily entry, settings, and reports through the app's Compose navigation and verify `./gradlew :app:testDebugUnitTest :app:assembleDebug` succeeds.
- [x] 5.2 Run the focused Android instrumentation suite on the local emulator and verify the core tracking flow persists a record across app recreation.