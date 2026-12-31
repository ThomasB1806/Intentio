# Spec Delta

## ADDED Requirements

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
