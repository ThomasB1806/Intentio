# Tasks

## 1. Report Insets and Alignment

- [x] 1.1 Add a shared 16dp horizontal inset to expanded activity reports and the status legend; add Compose bounds assertions in `ReportsScreenTest` confirming the labels and legend sit inside the category-card edges and the goal summary aligns with the weekly result column.

## 2. Compact Calendar Layout

- [x] 2.1 Select standard or compact date, day-cell, gap, and result-column metrics from available width; update the 320dp geometry test to verify the full date range, seven cells, and weekly result remain visible without overlap, then verify `./gradlew :app:connectedDebugAndroidTest` and inspect the layout on phone and tablet widths.