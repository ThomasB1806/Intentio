# Design

## Context

See proposal.md for motivation. The app is currently a single Compose greeting screen with no persistence or navigation. Its manifest allows backup and references extraction rules, while the version catalog has no database dependencies. The spec defines a local-only data boundary and Monday-through-Sunday reporting periods.

## Goals / Non-Goals

**Goals:**
- Establish a small, testable data and presentation structure for the tracking workflows.
- Preserve records across app restarts while keeping their identities stable for a future export format.
- Make date and goal calculations deterministic and independently testable.
- Keep tracked data on-device, including excluding it from Android automatic backup and device transfer.

**Non-Goals:**
- Implement export/import, cloud sync, accounts, or remote services.
- Preserve compatibility with a prior production database; none exists yet.
- Add activity deletion or cascade deletion of recorded outcomes.

## Decisions

### Use Room behind a repository

Add Room and its compiler through the Gradle version catalog, using the KSP plugin compatible with the configured Kotlin version. Keep Room entities and DAOs in the data layer, expose domain operations through a repository, and have screen-level ViewModels provide observable state to the existing Compose app. This keeps SQL and persistence details out of UI code and allows goal/date logic to be tested without Compose.

Alternatives considered: direct SQLite queries would add schema and cursor handling without improving the app's small local data model; keeping state only in Compose would lose data on process recreation and restart.

### Model ownership and missing outcomes explicitly

Use separate category, activity, goal, and daily-outcome records with stable UUID identifiers. An activity references exactly one category; an optional goal has a unique activity reference, so it cannot acquire an independent category. A daily outcome is unique by activity ID and ISO-8601 local date, with a Boolean value; absence of a row means unrecorded, while a row with `false` means an explicit no. Removing a goal deletes only its goal record. Category deletion is rejected while any activity references it, and v1 has no activity-delete operation.

Alternatives considered: storing the goal's category separately would duplicate ownership and permit mismatches; storing a default false outcome would erase the distinction between no and missing; auto-increment IDs would be less suitable for the future portable export format mentioned in the source requirements.

### Calculate reports from local calendar dates

Represent record dates as ISO-8601 dates rather than timestamps so timezone changes cannot shift an entry to another day. A single domain calculation maps dates to Monday-through-Sunday week ranges, counts distinct yes-outcome dates, and applies the configured threshold. A monthly report selects every week intersecting the chosen month and displays the full week. Goal configuration lives on the activity's current goal record, so historical weeks use the current target without rewriting daily records.

Alternatives considered: storing timestamps and converting at report time introduces timezone-dependent date changes; creating monthly aggregates would duplicate data and risk treating weeks at month boundaries as separate goal periods.

### Enforce the local-only boundary in Android configuration

Keep network libraries and the `INTERNET` permission out of the app. Exclude the Room database and its contents from both cloud backup and device-transfer rules; the current manifest enables backup, so update the manifest and referenced extraction rules as part of implementation. Keep all report calculations local.

Alternatives considered: relying only on the absence of server code leaves the app's existing platform backup configuration able to copy private data off-device; disabling/excluding backup closes that path.

### Test domain rules separately from persistence and UI

Use JVM unit tests for goal thresholds, Monday/Sunday boundaries, month-intersecting weeks, and absent-versus-false outcomes. Use Room in-memory tests for uniqueness, relationships, updates, and goal removal retaining outcomes. Add focused Compose or instrumented coverage for daily entry, settings validation, and report navigation, while keeping UI tests around observable behavior rather than implementation details.

## Risks / Trade-offs

- [Adding Room and KSP introduces compiler/build configuration] → Keep versions centralized in the existing catalog and validate a clean debug build.
- [Incorrect week or month boundary math can misstate goals] → Use `LocalDate` and `DayOfWeek.MONDAY`, with tests for month starts/ends and year transitions.
- [Excluding data from backup means device replacement does not restore tracking history] → This is intentional under the local-only requirement; a future export/import feature can provide user-controlled portability.
- [Stable IDs and a schema will need evolution as export/import is added] → Export the Room schema and use explicit forward migrations after the first shipped database version.

## Migration Plan

There is no existing tracking database to migrate. Introduce the initial Room schema with schema export enabled; before any later release that changes it, add and test an explicit migration. Do not use destructive database fallback after the initial release. Update backup and device-transfer rules before storing user records so no historical data needs retroactive cleanup.

## Open Questions

None that block implementation; presentation details such as the exact navigation control can follow the existing Material 3 patterns.