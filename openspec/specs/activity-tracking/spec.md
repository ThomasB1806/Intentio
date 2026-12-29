# activity-tracking Specification

## Purpose

Intentio lets one person record daily activities and review progress toward optional weekly goals. The capability keeps these records on the device and makes missing entries distinct from explicit answers.

## Requirements

### Requirement: Categories can be managed
The system SHALL let users create and edit categories, and SHALL allow a category to be deleted only when it contains no activities.

#### Scenario: Delete an empty category
- **WHEN** the user deletes a category that has no activities
- **THEN** the category is removed

#### Scenario: Prevent deleting a category with activities
- **WHEN** the user attempts to delete a category that contains one or more activities
- **THEN** the system prevents the deletion and preserves the category and its activities

### Requirement: Activities belong to categories
The system SHALL let users create and edit named activities, each assigned to exactly one category; v1 SHALL NOT provide activity deletion.

#### Scenario: Create an activity
- **WHEN** the user creates an activity and assigns it to a category
- **THEN** the activity is available under that category for daily entry and reports

#### Scenario: Edit an activity
- **WHEN** the user changes an activity's name or category
- **THEN** the updated activity details are used for subsequent entry and reporting without deleting its recorded history

### Requirement: Daily outcomes are recorded per activity and date
The system SHALL store at most one yes-or-no outcome for each activity and local calendar date; an absent outcome SHALL remain distinguishable from an explicit no.

#### Scenario: Record or change an outcome
- **WHEN** the user selects yes or no for an activity on the selected date
- **THEN** that date has one stored outcome for the activity, and a later selection replaces it

#### Scenario: Leave a date unrecorded
- **WHEN** the user has not selected an outcome for an activity on a date
- **THEN** the date remains unrecorded and is not represented as an explicit no

#### Scenario: Navigate and select dates
- **WHEN** the user moves to the previous or next date, or selects another date
- **THEN** the selected date is visible and its existing outcomes can be viewed or changed

### Requirement: Weekly goals can be configured per activity
The system SHALL allow each activity to have no goal or exactly one weekly minimum or maximum goal with a non-negative integer day count.

#### Scenario: Configure a goal
- **WHEN** the user selects no goal, minimum, or maximum for an activity
- **THEN** the activity has only that selected goal mode, and minimum or maximum uses the configured integer target

#### Scenario: Count an activity at most once per date
- **WHEN** weekly progress is calculated for an activity
- **THEN** each date with a yes outcome contributes one to its count, regardless of repeated interactions on that date

### Requirement: Weekly progress reflects recorded yes outcomes
The system SHALL calculate weekly counts from yes outcomes in Monday-through-Sunday calendar weeks, show counts for activities without goals, and evaluate configured goals using the current count.

#### Scenario: Evaluate a minimum goal
- **WHEN** a weekly count is at least the activity's minimum target
- **THEN** the report marks the minimum as achieved

#### Scenario: Evaluate a maximum goal
- **WHEN** a weekly count is no greater than the activity's maximum target
- **THEN** the report marks the maximum as met

#### Scenario: Show an activity without a goal
- **WHEN** an activity has no configured goal
- **THEN** the report shows its weekly count without a goal status

#### Scenario: Ignore no and unrecorded dates in the count
- **WHEN** a weekly count is calculated for dates with no outcomes or explicit no outcomes
- **THEN** neither kind of date increases the yes-outcome count, and the daily view still distinguishes them

### Requirement: Monthly reporting preserves weekly goal periods
The system SHALL let users review the weeks that intersect a selected month, displaying each complete Monday-through-Sunday week without creating a monthly goal.

#### Scenario: Show weeks intersecting a month
- **WHEN** the user opens a month's report
- **THEN** every week that contains at least one date in that month is shown with its complete Monday-through-Sunday range and weekly counts and statuses

### Requirement: Goal edits apply to historical weeks
The system SHALL evaluate past weekly reports using the activity's currently configured goal.

#### Scenario: Change a goal after recorded weeks
- **WHEN** the user changes an activity's goal mode or target
- **THEN** reports for past weeks use the updated goal and retain their recorded daily outcomes

### Requirement: Removing a goal preserves activity history
The system SHALL remove a goal without deleting the activity or its daily outcomes.

#### Scenario: Remove a goal
- **WHEN** the user changes an activity from a minimum or maximum goal to no goal
- **THEN** the goal status is no longer shown and all daily outcomes remain available for reporting

### Requirement: Tracking data remains local
The system SHALL store categories, activities, goals, and daily outcomes on the device, SHALL NOT transmit them to a server, and SHALL NOT request network permission for core functionality.

#### Scenario: Use core tracking without network access
- **WHEN** the user manages categories or activities, records outcomes, or views reports
- **THEN** those functions work without an account, network connection, or network permission

#### Scenario: Keep tracking data out of automatic cloud backup
- **WHEN** Android backup or device transfer is configured for the app
- **THEN** categories, activities, goals, and daily outcomes are excluded from automatic backup and transfer