# Tasks

## 1. Snapshot and JSON format

- [x] 1.1 Add export-focused DAO/repository reads that return all categories, activities, goals, and outcome rows from one Room transaction; verify stable ordering and snapshot coverage with repository tests.
- [x] 1.2 Implement the versioned JSON document with every persisted field, stable IDs and references, ISO dates, and empty arrays; verify populated and empty database exports, including stored outcome values, with serialization tests.

## 2. Secure file sharing

- [x] 2.1 Write UTF-8 export documents to uniquely named files in a dedicated app-private cache directory and expose only that directory through a non-exported FileProvider; verify provider configuration and URI access are limited to exported files.
- [x] 2.2 Build the JSON `ACTION_SEND` chooser with the file URI, JSON MIME type, ClipData, and temporary read-only grant; verify chooser wrapping, MIME type, URI, and grant flags without launching an external target.

## 3. Settings integration

- [x] 3.1 Add a Share action with the standard share icon to Settings, invoke snapshot/file preparation off the main thread, and show a recoverable error if preparation or launch fails; verify action rendering, invocation, and error behavior with Compose tests.
- [x] 3.2 Verify the complete user flow opens the standard Sharesheet with the exported file, leaves database records unchanged when dismissed or when preparation fails, and works without network access using focused Android integration tests.
