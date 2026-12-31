# Proposal

## Why

The current report presents weekly progress as text rows and makes users switch between week and month modes, so daily outcomes and goal attainment are not easy to compare at a glance. A month-only calendar view will make each activity's daily history and weekly goal results visible together.

## What Changes

- Replace the week/month mode selector with a single month view and previous/next month navigation.
- Show each activity in its own calendar section, with a status cell for each day and a weekly goal status beside the seven day cells. Activities without a configured goal continue to show their weekly counts without a goal status.
- Include every complete Monday-through-Sunday week that intersects the selected month. Put the compact `dd.mm - dd.mm` range to the left of the day cells and the weekly status to their right.
- Keep the existing app language; this change does not add a year view or a separate weekly view.

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `activity-tracking`: Define the month-only calendar presentation for daily outcomes and weekly goal results while preserving complete intersecting weeks and counts for activities without goals.

## Impact

The Android Compose reports screen and its UI tests will change. Existing `WeekRange` and `WeeklyProgressCalculator` behavior should be reused; no persistence schema or external dependency changes are expected.