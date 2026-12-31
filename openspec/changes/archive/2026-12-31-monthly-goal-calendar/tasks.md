# Tasks

## 1. Month Navigation and Calendar Layout

- [x] 1.1 Replace week/month mode selection with previous/next month navigation and a month-year title; add Compose UI assertions for month changes across a year boundary and the absence of week/year mode controls.
- [x] 1.2 Render each complete week with the compact date range at left, seven tightly grouped day cells under weekday labels, and the weekly status at the far right; verify the first and last weeks for a midweek month start.

## 2. Activity and Goal Status

- [x] 2.1 Render a separate calendar section for each activity and distinguish recorded yes, recorded no, and unrecorded day states; add Compose UI coverage for all three states.
- [x] 2.2 Show each configured goal's weekly result at the right and a met-weeks/total-weeks summary; add Compose UI coverage for minimum and maximum goals.
- [x] 2.3 Preserve weekly yes counts for activities without goals and omit goal status and summaries for them; verify this behavior in the monthly report test.

## 3. Report Verification

- [x] 3.1 Verify the calendar grid remains readable at a narrow phone width and run `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.tom.intentio.ui.reports.ReportsScreenTest`.