# Design

## Context

See proposal.md for the motivation and user-visible scope. `ReportsScreen` already gives the page 24dp outer padding, but expanded activity reports and the status legend use the full category-card content width. The calendar currently uses a 68dp date column, seven 18dp cells with 4dp gaps, and a 32dp result column separated by a flexible spacer. At a 320dp screen width, adding 16dp insets on both sides requires compact calendar metrics to prevent overflow. The existing `ReportsScreenTest` includes a 320dp-width geometry test.

## Goals / Non-Goals

**Goals:**
- Establish a shared 16dp horizontal inset for report details and the status legend.
- Keep the date, day grid, and weekly result aligned and visible at compact widths.
- Preserve the existing report information and semantics.

**Non-Goals:**
- Change the report's date range, goal calculations, month navigation, or stored data.
- Redesign category headers or introduce a separate tablet screen.

## Decisions

- Apply horizontal padding to each expanded activity report and the status legend. Keep the weekly result column and goal summary aligned to the trailing edge of this inset content; retain a flexible gap between the day grid and result column.
  - Alternative: pad only the whole category card. This would also change the existing category header's alignment and is unnecessary for the reported body-spacing issue.
- Select calendar metrics from the available content width. Keep the current 68dp date column, 18dp day cells, 4dp gaps, and 32dp result column when the track fits. For compact widths, use approximately a 64dp date column, 16dp day cells, 3dp gaps, and a 28dp result column; use the same cell size and gaps in the weekday header and weekly rows. The compact track is 222dp wide, fitting the 240dp content area of the existing 320dp test after 16dp side insets.
  - Alternative: allow horizontal scrolling. This can hide the weekly result while the day grid is being inspected, so prefer fitting the complete week in the available width.
- Preserve the full `dd.MM - dd.MM` date text. It may wrap within its date column, but must remain fully visible and not overlap the day grid.

## Risks / Trade-offs

- [Risk] Smaller status cells can be harder to distinguish at compact widths -> Keep their status colors and semantic descriptions unchanged, and reduce the cell size only when the standard track does not fit.
- [Risk] The existing geometry test assumes the result nearly touches the row edge -> Update it to assert the result remains inside the content inset and does not overlap the day grid.

## Migration Plan

No data migration is needed. This is a UI-only change and can be reverted by restoring the previous report spacing and calendar metrics.