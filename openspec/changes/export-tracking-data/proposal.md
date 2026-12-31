# Proposal

## Why

Users currently have no way to preserve or move their locally stored tracking history outside the app. A user-initiated JSON export shared through Android's standard Sharesheet gives users a portable copy of their categories, activities, goals, and logged outcomes without adding network synchronization or import behavior.

## What Changes

- Add a clearly labeled Share action to the Settings screen that exports all persisted tracking data as a JSON file and opens Android's standard Sharesheet.
- Preserve record identifiers and relationships, category icon keys, activity creation dates, weekly goals, and every stored daily outcome in a versioned export document.
- Keep export on-device until the user chooses a share target; do not add server transmission, automatic backup, or file import.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `activity-tracking`: Add explicit user-initiated export and sharing of all locally persisted tracking data.

## Impact

- Settings UI and its Compose tests.
- Repository and Room DAO read APIs for a complete export snapshot, including all stored daily outcome rows.
- JSON serialization and temporary export-file generation.
- Android Sharesheet integration using a content URI and temporary read permission; app manifest/provider configuration may be required.
- No new network permission or server dependency.
