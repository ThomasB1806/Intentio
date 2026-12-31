# Proposal

## Why

The Progress screen's activity names, goal descriptions, date ranges, and weekly results sit too close to the category card edges on both phones and tablets. Consistent inner spacing and clearer alignment will make the report easier to scan without changing its month-based information or meaning.

## What Changes

- Add consistent horizontal insets around activity report content and the status legend.
- Align goal summaries and weekly result columns to the inset content edge.
- Keep the calendar readable at compact widths without clipping or overlapping columns.
- Preserve existing date ranges, seven daily status cells, weekly statuses, and month navigation.

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `activity-tracking`: Define readable spacing and non-overlapping responsive layout behavior for monthly progress reports.

## Impact

The Compose report UI in `ReportsScreen.kt` and its instrumented tests in `ReportsScreenTest.kt` are affected. No data model, persistence, API, or dependency changes are expected.