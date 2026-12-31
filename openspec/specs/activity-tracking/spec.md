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
The system SHALL let users create and edit named activities, each assigned to exactly one category and associated with the local calendar date on which it was defined; v1 SHALL NOT provide activity deletion.

#### Scenario: Create an activity
- **WHEN** the user creates an activity and assigns it to a category
- **THEN** the activity is available under that category for daily entry and reports, and its local creation date is recorded

#### Scenario: Edit an activity
- **WHEN** the user changes an activity's name or category
- **THEN** the updated activity details are used for subsequent entry and reporting without deleting its recorded history or changing its creation date

#### Scenario: Backfill existing activities
- **WHEN** the system upgrades activities that do not have a creation date
- **THEN** each activity uses the date of its earliest existing outcome, or the local migration date if it has no outcomes

### Requirement: Daily outcomes are recorded per activity and date
The system SHALL store at most one positive outcome for each activity and local calendar date; an absent outcome SHALL be the default Not recorded state, and explicit negative outcomes SHALL NOT be recorded.

#### Scenario: Record or change an outcome
- **WHEN** the user selects Yes or Not recorded for an activity on the selected date
- **THEN** Yes stores one positive outcome, Not recorded clears any existing outcome, and no explicit negative outcome is stored

#### Scenario: Leave a date unrecorded
- **WHEN** the user has not selected Yes for an activity on a date
- **THEN** the date remains Not recorded without storing a default or negative outcome

#### Scenario: Navigate and select dates
- **WHEN** the user moves to the previous or next date, or selects another date
- **THEN** the selected date is visible and its existing positive outcomes can be viewed or changed

#### Scenario: Interpret legacy negative outcomes
- **WHEN** the system displays an outcome created before positive-only logging
- **THEN** a legacy negative outcome is presented as Not recorded and is not counted as a positive outcome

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
- **WHEN** a weekly count is calculated for dates with no outcome or a legacy explicit No outcome
- **THEN** neither kind of date increases the count, and both are shown as Not recorded

### Requirement: Monthly reporting preserves weekly goal periods
The system SHALL provide a month-only report that shows each activity's complete Monday-through-Sunday weeks intersecting the selected month, beginning with the week containing that activity's creation date.

#### Scenario: Show weeks intersecting a month
- **WHEN** the user opens a month's report for an activity
- **THEN** every week that contains at least one date in that month and is on or after the week containing the activity's creation date is shown with its complete Monday-through-Sunday range and weekly counts and statuses

#### Scenario: Omit weeks before an activity was defined
- **WHEN** the selected month contains no week on or after an activity's creation week
- **THEN** no weekly rows or goal-summary weeks are shown for that activity

#### Scenario: Navigate between months
- **WHEN** the user moves to the previous or next month
- **THEN** the report shows that month's eligible weeks for each activity

#### Scenario: Show daily outcome statuses
- **WHEN** an eligible week is shown in the monthly report
- **THEN** positive outcomes are shown as Yes and dates without a positive outcome are shown as Not recorded

#### Scenario: Show weekly goal status for each activity
- **WHEN** an activity with a configured weekly goal is shown
- **THEN** its calendar section shows a weekly status beside the seven daily status cells for each eligible week, using the configured goal and that week's positive outcomes

#### Scenario: Summarize monthly goal results
- **WHEN** an activity with a configured weekly goal is shown for a month
- **THEN** its section shows how many of its displayed eligible weeks meet the configured goal out of the total displayed eligible weeks

#### Scenario: Show activities without goals
- **WHEN** an activity has no configured weekly goal
- **THEN** its calendar section shows each displayed eligible week's count without a goal status or goal-attainment summary

#### Scenario: Show compact week date ranges
- **WHEN** an eligible complete week is shown in the monthly report
- **THEN** its date range appears to the left of the daily status cells in `dd.mm - dd.mm` format, and the weekly status appears to their right

#### Scenario: Label the calendar columns
- **WHEN** an activity's monthly calendar is shown
- **THEN** the seven compact day columns are labeled Monday through Sunday and the rightmost weekly status column is labeled as the week result

#### Scenario: Keep the report month-only
- **WHEN** the user views the report
- **THEN** the report provides month navigation without a separate week or year view

### Requirement: Monthly report content has consistent edge spacing
The system SHALL present monthly report details with visible, consistent horizontal spacing from the category card edges, keeping activity labels, goal summaries, date ranges, and weekly results aligned within the report content area.

#### Scenario: View a monthly report on a phone or tablet
- **WHEN** the user views an expanded category in the monthly report
- **THEN** activity details and the status legend have clear horizontal insets, and weekly summaries and result cells align to the inset content edge

### Requirement: Monthly calendar remains legible at compact widths
The system SHALL keep each monthly calendar's complete date range, seven daily status cells, and weekly result distinct and visible at compact device widths.

#### Scenario: View a monthly report on a narrow screen
- **WHEN** the available report width is compact
- **THEN** the date range, daily status cells, and weekly result do not overlap or become clipped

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

### Requirement: Users can export all tracking data as JSON
The system SHALL create a versioned JSON snapshot containing every locally persisted category, activity, weekly goal, and daily outcome while preserving identifiers and relationships.

#### Scenario: Export a populated tracking database
- **WHEN** the user requests a data export
- **THEN** the JSON document contains a format version and arrays for categories, activities, weekly goals, and daily outcomes, including every persisted record and its identifiers and foreign-key references

#### Scenario: Preserve record fields in the export
- **WHEN** the JSON document is created
- **THEN** categories include their IDs, names, and icon keys; activities include their IDs, category IDs, names, and creation dates; goals include activity IDs, modes, and target day counts; and outcomes include their IDs, activity IDs, dates, and stored values

#### Scenario: Export an empty database
- **WHEN** the user requests an export with no tracking records
- **THEN** the JSON document remains valid and contains empty arrays for all record types

### Requirement: Users can share an export using Android's Sharesheet
The system SHALL let the user initiate a file share from Settings and SHALL provide the JSON export to Android's standard Sharesheet as a read-only file with temporary access for the selected recipient.

#### Scenario: Start a data share
- **WHEN** the user taps the Share action in Settings
- **THEN** Android's standard Sharesheet opens with the JSON export attached and a JSON-compatible MIME type

#### Scenario: Recipient reads the shared export
- **WHEN** the user selects a compatible share target
- **THEN** the recipient can read the exported file through a temporary content URI grant without receiving write access to the source file

#### Scenario: User dismisses the Sharesheet
- **WHEN** the user dismisses the Sharesheet without choosing a recipient
- **THEN** the app's tracking data remains unchanged

#### Scenario: Export or share preparation fails
- **WHEN** the app cannot create or provide the JSON file
- **THEN** the app reports that sharing could not be started and leaves all tracking data unchanged

### Requirement: Export remains explicitly user initiated and local
The system SHALL generate an export only in response to a user's Share action and SHALL NOT add automatic or server-based transmission of tracking data.

#### Scenario: No export without user action
- **WHEN** the user has not requested a share
- **THEN** the app does not create or transmit a tracking-data export

#### Scenario: Share without network access
- **WHEN** the user requests an export while the device has no network connection
- **THEN** the app can prepare and share the local JSON file without requiring network access

### Requirement: Categories have selectable icons
The system SHALL let users assign one icon from the built-in icon set to each category and retain that selection when the category is edited.

#### Scenario: Choose an icon for a category
- **WHEN** the user creates or edits a category and selects an icon
- **THEN** the category is saved with that icon

#### Scenario: Preserve categories during upgrade
- **WHEN** the app upgrades categories that have no saved icon
- **THEN** each existing category receives a valid default icon and its name and related tracking data remain unchanged

### Requirement: Category icons appear with category names
The system SHALL display each category's selected icon alongside its name wherever categories are presented in the main workflows.

#### Scenario: View categories across the app
- **WHEN** the user views categories in Settings, Daily entry, or Progress
- **THEN** each category name is accompanied by its selected icon

### Requirement: Main destinations follow the supplied navigation concept
The system SHALL provide persistent Daily entry, Progress, and Settings destinations with a clear visual indication of the currently selected destination.

#### Scenario: Navigate between main destinations
- **WHEN** the user selects a main destination
- **THEN** its screen is shown, its navigation item is visibly selected, and the other destinations remain available

### Requirement: Daily entry follows the supplied screen organization
The system SHALL present daily activities grouped by category, with date navigation and the existing Yes and Not recorded outcomes available for each activity.

#### Scenario: View and record daily activities
- **WHEN** the user opens Daily entry for a date
- **THEN** activities are grouped under their categories and each activity can be marked Yes or Not recorded for that date

### Requirement: Progress follows the supplied monthly screen organization
The system SHALL present monthly progress grouped by category while retaining month navigation and the existing complete-week outcome and goal summaries.

#### Scenario: View monthly progress
- **WHEN** the user opens Progress for a month
- **THEN** eligible activity weeks and their daily and weekly results are organized under their categories

### Requirement: Main screens use a consistent purple-and-white visual language
The system SHALL use a coordinated purple and lavender accent palette, clear text contrast, and consistent visual hierarchy across Daily entry, Progress, and Settings.

#### Scenario: Move between main screens
- **WHEN** the user navigates among Daily entry, Progress, and Settings
- **THEN** the palette, typography hierarchy, and selected-control treatment remain visually consistent