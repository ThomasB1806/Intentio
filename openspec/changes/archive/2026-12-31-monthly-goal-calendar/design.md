# Design

## Context

See proposal.md for motivation and specs/activity-tracking/spec.md for the required report behavior. `ReportsScreen` currently switches between a single week and a month, obtains full weeks through `WeekRange.intersecting`, and calculates per-activity results with `WeeklyProgressCalculator`. `DailyOutcome` distinguishes explicit yes/no records from missing dates by record presence. The existing Compose UI test covers month boundaries and counts for activities without goals.

## Goals / Non-Goals

**Goals:**
- Render one month at a time with complete Monday-through-Sunday rows for each activity.
- Keep daily outcome status and weekly goal evaluation derived from existing domain data and calculations.
- Keep the date, seven day cells, and weekly status legible in a narrow phone layout.

**Non-Goals:**
- Add persisted data, change goal calculations, or change the repository contract.
- Add week/year modes, language localization, or new report filters.

## Decisions

- Keep month selection in `ReportsScreen` and navigate by one `YearMonth` at a time. Use previous/next controls and a month-and-year title; remove the mode selector and week navigation. This avoids retaining a mode that the requested report no longer offers.
- Render an activity-focused section for each activity, with one row per intersecting `WeekRange`. Keep each week complete even when some dates fall outside the selected month. Put the compact date range at the left, seven tightly grouped day cells in the middle, a flexible gap, and one weekly goal status at the far right. Align weekday headings over the seven cells and label the final column as the week result.
- Derive day-cell state from the existing outcomes: recorded yes, recorded no, or no record. Use distinct success, not-achieved, and neutral treatments; do not infer a no from a missing record.
- Use `WeeklyProgressCalculator` for each activity/week pair. For activities with goals, show the current goal result per week and a section summary of weeks meeting the goal over the displayed weeks. For activities without goals, retain the existing weekly yes-count display and omit goal status.
- Use the app's existing Material 3 theme and English copy. Keep the report vertically scrollable and make grid tracks compact and stable so rows do not shift when labels or state change.

Alternatives considered: retaining the week/month selector would conflict with the requested month-only flow; calculating new report-specific goal results would duplicate existing domain behavior; grouping only by category would not provide the requested independent section for each activity goal.

## Risks / Trade-offs

- [Dense calendar rows on narrow devices] -> Use compact date labels, fixed/equal day-cell tracks, and a narrow weekly-status track; verify the UI at the supported phone width.
- [Calendar rows can leave unused space on wide screens] -> Keep the seven day cells together with a small consistent gap, then use flexible space before the separate weekly-status column on the right.
- [Activities without goals do not have a meaningful achievement status] -> Preserve their weekly yes counts and leave the goal-status position empty rather than inventing a goal result.

## Migration Plan

No data migration is required. Replace the report presentation and update its UI tests; existing stored outcomes and weekly goals remain unchanged.