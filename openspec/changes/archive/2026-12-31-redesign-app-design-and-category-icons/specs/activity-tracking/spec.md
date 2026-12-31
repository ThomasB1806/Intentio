# Spec Delta

## ADDED Requirements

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