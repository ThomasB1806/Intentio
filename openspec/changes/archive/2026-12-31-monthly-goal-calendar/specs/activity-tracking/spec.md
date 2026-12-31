# Spec Delta

## MODIFIED Requirements

### Requirement: Monthly reporting preserves weekly goal periods
The system SHALL provide a month-only report that shows every activity in its own calendar section, with daily outcomes and weekly goal results for the complete Monday-through-Sunday weeks intersecting the selected month.

#### Scenario: Show weeks intersecting a month
- **WHEN** the user opens a month's report
- **THEN** every week that contains at least one date in that month is shown with its complete Monday-through-Sunday range and weekly counts and statuses

#### Scenario: Navigate between months
- **WHEN** the user moves to the previous or next month
- **THEN** the report shows that month and its intersecting complete weeks

#### Scenario: Show daily outcome statuses
- **WHEN** a week is shown in the monthly report
- **THEN** each of its seven dates has a status cell, with yes outcomes shown as achieved, explicit no outcomes shown as not achieved, and unrecorded dates shown as having no data

#### Scenario: Show weekly goal status for each activity
- **WHEN** an activity with a configured weekly goal is shown
- **THEN** its calendar section shows a weekly status beside the seven daily status cells for each displayed week, using the configured goal and that week's recorded yes outcomes

#### Scenario: Summarize monthly goal results
- **WHEN** an activity with a configured weekly goal is shown for a month
- **THEN** its section shows how many of the displayed weeks meet the configured goal out of the total displayed weeks

#### Scenario: Show activities without goals
- **WHEN** an activity has no configured weekly goal
- **THEN** its calendar section shows each displayed week's count without a goal status or goal-attainment summary

#### Scenario: Show compact week date ranges
- **WHEN** a complete week is shown in the monthly report
- **THEN** its date range appears to the left of the daily status cells in `dd.mm - dd.mm` format, and the weekly status appears to the right of those cells

#### Scenario: Label the calendar columns
- **WHEN** an activity's monthly calendar is shown
- **THEN** the seven compact day columns are labeled Monday through Sunday and the rightmost weekly status column is labeled as the week result

#### Scenario: Keep the report month-only
- **WHEN** the user views the report
- **THEN** the report provides month navigation without a separate week or year view