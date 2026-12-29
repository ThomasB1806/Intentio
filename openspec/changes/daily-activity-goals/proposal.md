    # Proposal

## Why

Intentio is currently a Compose starter screen, so it cannot yet support its intended purpose: tracking personal activities and progress toward weekly goals. A local-first implementation will provide the core workflow while keeping personal records on the device.

## What Changes

- Add category and activity management, with activities assigned to one category.
- Allow category deletion only when it contains no activities; do not cascade-delete activity history.
- Add date-based yes/no activity records, preserving the distinction between an explicit “no” and an unrecorded day.
- Add optional weekly minimum or maximum goals per activity and show progress in weekly and monthly views.
- Persist categories, activities, goals, and records locally with Room; the core app will not require network access or accounts.
- Preserve historical daily records when a goal is removed; activity deletion is not included in v1.
- Defer data export/import, cloud sync, reminders, and integrations.

## Capabilities

### New Capabilities
- `activity-tracking`: Manage categories and activities, record daily outcomes, configure weekly goals, and review progress.

### Modified Capabilities

## Impact

- Replaces the starter screen in `app/src/main` with the tracking, settings, and reporting workflows.
- Adds Room persistence and supporting domain/data layers and tests.
- Updates Android configuration as needed to ensure core functionality does not request network access.
