# Design

## Context

See proposal.md for motivation and specs/activity-tracking/spec.md for the behavior contract. Activities currently have no creation date, the Room database is at version 1, and daily outcomes store a Boolean. The monthly report currently renders every week intersecting the selected month for every activity.

## Goals / Non-Goals

**Goals:**
- Represent a daily entry as either a positive occurrence or no stored outcome.
- Preserve existing positive history and avoid presenting legacy negative entries as negative results.
- Bound each activity's monthly report to weeks starting with its creation week.

**Non-Goals:**
- Change Monday-through-Sunday goal periods, goal thresholds, or goal editing behavior.
- Add quantities, multiple occurrences per activity per day, or activity deletion.
- Add user-editable start dates or alter existing daily-entry date navigation.

## Decisions

- **Persist activity creation date as a local calendar date.** Add `createdDate` to the activity record and domain model. New activities receive the device's local date when created; editing an activity's name or category leaves the date unchanged. A timestamp was considered, but reports operate on local calendar days and week boundaries, so time-of-day adds no useful behavior.
- **Backfill activity dates during the Room migration.** For each existing activity, use its earliest daily-outcome date; if it has no outcomes, use the local date on which the migration runs. Store the result so later changes to the device date cannot shift historical report boundaries. The earliest outcome may be an explicit legacy No, because it is evidence that the activity was already being tracked.
- **Make the domain and write API positive-only while retaining legacy rows.** The daily-entry UI offers Not recorded and Yes; Not recorded is represented by absence, and clearing Yes deletes the outcome. New writes cannot store false. Keep the existing Boolean database column during this migration to avoid deleting user data; filter legacy false rows when reading outcomes so the UI and reports treat them as Not recorded. A future schema cleanup that physically removes those rows is not required for this behavior.
- **Filter report weeks per activity.** From the selected month's intersecting weeks, include only weeks whose Monday is on or after the Monday of the activity's creation week. Keep existing goal calculations and thresholds for the creation week; do not prorate a weekly target. If a month has no eligible weeks for an activity, omit its report section and summary rather than showing an empty `0 / 0` result.
- **Use the existing activity-tracking capability and UI test surfaces.** Update the existing repository, daily-entry, and monthly-report tests. Keep the same month navigation and weekly calendar layout, replacing the negative status treatment with the neutral Not recorded state.

## Risks / Trade-offs

- [Legacy false rows remain in the database] -> Filter them at the repository boundary and expose no API that can create new false outcomes; retaining them avoids destructive migration.
- [The earliest legacy outcome is only an estimate of when an activity was defined] -> Use it as the effective start date as agreed, and persist it once during migration.
- [Activities created midweek have a partial first week but retain the full weekly target] -> Keep the current weekly goal logic unchanged and test the creation-week boundary explicitly.
- [Past months before an activity's creation week no longer show that activity] -> This is intentional; omit its section and goal summary for those months.

## Migration Plan

1. Increase the Room database version and add `createdDate` to activities.
2. Backfill existing activities from their earliest outcome date, falling back to the local migration date for activities without outcomes.
3. Keep legacy outcome rows intact, but expose only positive outcomes through the repository and domain model.
4. Update activity creation and report filtering, then verify the migration against a version-1 database containing both activities with and without outcomes.

## Open Questions

None.