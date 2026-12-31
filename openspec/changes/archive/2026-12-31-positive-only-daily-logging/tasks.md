# Tasks

## 1. Activity Start Date and Migration

- [x] 1.1 Add a local creation date to persisted and domain activities, set it when creating an activity, preserve it during edits, and verify repository tests cover creation and edit behavior.
- [x] 1.2 Add the Room version migration that backfills each existing activity from its earliest outcome date or the local migration date when it has no outcomes; verify migration tests cover both cases and preserve existing records.

## 2. Positive-Only Daily Outcomes

- [x] 2.1 Change the domain and repository APIs to represent and write positive outcomes only, filtering legacy false rows as absent and retaining clear behavior; verify repository tests cover positive reads, legacy false rows, and clearing.
- [x] 2.2 Update daily entry to offer only Not recorded and Yes, with Not recorded as the default and selecting it clearing a positive entry; verify Compose tests cover default, recording, clearing, and absence of a No control.
- [x] 2.3 Update weekly progress calculation to count only positive outcomes and preserve minimum/maximum evaluation; verify unit tests cover counts, unrecorded dates, and both goal modes.

## 3. Activity-Bounded Monthly Reports

- [x] 3.1 Filter each activity's monthly weeks to its creation week and later, omit its section when the month has no eligible weeks, and replace negative report styling with Yes and Not recorded; verify report tests cover pre-creation months and the creation week.
- [x] 3.2 Verify goal summaries use only eligible displayed weeks and that activities without goals retain weekly counts; extend report tests for the filtered summary denominator and no-goal behavior.

## 4. Integration Verification

- [x] 4.1 Run `./gradlew :app:testDebugUnitTest :app:connectedDebugAndroidTest` and verify domain, Room migration, daily-entry, and monthly-report tests pass together.

## Workflow follow-up

- After implementation and review, archive the change and verify its activity-tracking spec delta is merged.