# Design

## Context

Tracking data is stored in four Room tables: categories, activities, weekly goals, and daily outcomes. Repository flows expose most data but outcome flows are date-ranged and return only positive outcomes, so they are not sufficient for a complete database snapshot. Settings is a Compose screen. The manifest currently has no content provider for sharing files.

## Goals / Non-Goals

**Goals:**

- Produce one consistent snapshot of every persisted record, including stored outcome values that are not exposed by the reporting flows.
- Serialize a small, stable, versioned JSON format with deterministic record ordering and ISO-8601 dates.
- Hand the file to Android's Sharesheet using a narrowly scoped read-only content URI.
- Keep export local until the user chooses a destination, with no new permissions, network dependency, or database migration.

**Non-Goals:**

- Importing or validating an export for restore.
- Automatic backups, scheduled exports, cloud synchronization, or sharing directly with a specific service.
- Exporting derived report summaries instead of the underlying stored records.

## Decisions

1. **Read the database as one snapshot.** Add export-focused suspend DAO queries for all rows in all four tables and assemble the snapshot inside a Room database transaction in the repository. Sort each record collection by stable ID (and outcomes by date then ID) so repeated exports of unchanged data are easy to compare. Existing outcome reporting queries are not reused because they filter rows by date and positive value.

2. **Use a versioned JSON envelope.** The root object contains `formatVersion: 1`, an `exportedAt` UTC timestamp, and arrays named `categories`, `activities`, `weeklyGoals`, and `dailyOutcomes`. Serialize every persisted field, including IDs, foreign keys, icon keys, goal mode and target, creation date, outcome date, and boolean value. Dates use `YYYY-MM-DD`; goal modes use their enum names. Always emit all four arrays, including when empty. Use the Android platform JSON API to avoid adding a serialization dependency. Import behavior is deliberately deferred, but stable IDs and an explicit format version leave a clear path for it.

3. **Generate an ephemeral share file.** Write UTF-8 JSON to a uniquely named file under an app-private cache subdirectory such as `cacheDir/exports/`. Expose only that subdirectory through AndroidX `FileProvider`, configured as non-exported with URI grants and a narrow cache-path entry. This avoids broad storage permissions and leaves the user-selected destination responsible for keeping a durable copy.

4. **Launch the standard Sharesheet.** Send an `ACTION_SEND` intent with MIME type `application/json`, the export content URI as the stream and clip data, and only temporary read permission; wrap it with `Intent.createChooser`. Do not grant write access. The Settings Share action prepares the snapshot and file before launching the chooser. Surface preparation or launch failures in Settings without changing database records; chooser dismissal also leaves records untouched.

5. **Test at data, UI, and Android integration boundaries.** Verify JSON field coverage, identifier relationships, empty arrays, and outcome values from representative data. Compose tests verify the Settings action is present and invokes the share flow. Intent/provider tests verify MIME type, chooser wrapping, URI accessibility, and read-only grant flags without relying on a real external share target.

## Risks / Trade-offs

- [Cache files can be evicted or become inaccessible after the chooser is opened] -> Use a content URI grant and a unique file for each share; the recipient must copy the content to retain it.
- [A JSON field omission could undermine a future restore path] -> Cover every current persisted entity field in serialization tests and keep `formatVersion` explicit.
- [Large histories may take time and memory to serialize] -> Build one consistent snapshot and write it off the main thread; keep the export schema flat and avoid embedding duplicate related records.
- [External share targets may retain the exported personal data] -> Share only after an explicit user action, show the Android chooser so the destination is visible, and grant read-only access to only the selected content URI.

## Migration Plan

No database migration is required. Additive app code, manifest provider configuration, and provider path metadata ship with the app. Rollback requires only removing the Share action and export components; stored tracking data is unaffected.
