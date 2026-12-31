# Proposal

## Why

Daily yes/no entry makes occasional activities feel like they require a response every day, even when the user only wants to record positive occurrences. Activities also currently appear in weekly reports before they were created, producing weeks that are not meaningful for that activity.

## What Changes

- **BREAKING** Change daily outcomes to a positive-only model: no record is the default, and users can record or clear a Yes; explicit No outcomes are no longer part of the experience.
- Add an activity start date. New activities use their local creation date; existing activities use their earliest recorded outcome date, or the migration date when they have no outcomes.
- Show weekly report rows only for weeks on or after the week containing the activity start date.
- Treat legacy explicit No outcomes as unrecorded in the updated entry and report experience.

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `activity-tracking`: Define positive-only daily logging, activity start dates, and report periods bounded by each activity's start week.

## Impact

The Room activity and daily-outcome persistence model and migration, domain/repository APIs, daily-entry and monthly-report Compose screens, and related tests will change. Weekly progress continues to count positive occurrences; no external dependencies or network behavior are added.