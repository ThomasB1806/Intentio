# Tasks

## 1. Category Icon Data and Migration

- [x] 1.1 Define a curated category icon catalog with stable string keys, a folder default, and a safe unknown-key fallback; verify catalog keys are unique and the default/fallback resolve to valid icons.
- [x] 1.2 Add the category icon key to the domain, repository, and Room models, then add and register the version 2-to-3 migration with a non-null default; extend migration tests to verify existing categories receive the default and all related tracking data is preserved.

## 2. Category Icon Editing and Display

- [x] 2.1 Add accessible single-selection icon controls to category create/edit and pass the selected key through repository create/update; extend settings Compose tests to create, edit, and reload a category with its chosen icon.
- [x] 2.2 Render the selected category icon alongside category names in Settings, Daily entry, and Progress using the shared catalog; add Compose assertions for selected category identity and icon descriptions in all three screens.

## 3. Shared Theme and Navigation

- [x] 3.1 Replace dynamic-color defaults with coordinated purple/lavender light and dark theme tokens for surfaces, borders, selected controls, and tracking statuses; verify theme previews or Compose assertions cover both palettes and maintain text contrast.
- [x] 3.2 Refresh persistent bottom navigation to match the concepts while preserving all three routes and accessible selected state; extend navigation UI tests to verify switching destinations and selected indication.

## 4. Settings Presentation

- [x] 4.1 Reorganize category and activity management into the concept's icon-led sections and compact create/edit dialogs while retaining existing validation and deletion constraints; update settings Compose tests for create/edit flows, validation, and deletion behavior.

## 5. Daily Entry Presentation

- [x] 5.1 Rework daily entry around a prominent date control, grouped category sections, and a two-state Yes / Not recorded activity control; update Compose tests for date selection, category grouping, saved state, and clearing outcomes.

## 6. Monthly Progress Presentation

- [x] 6.1 Reorganize Progress into category sections with the concept's month control and compact weekly calendar hierarchy, preserving existing goal and outcome calculations; update report tests for month navigation, category icons, weekly summaries, and narrow-phone layout.

## 7. Integration Verification

- [x] 7.1 Run `./gradlew :app:testDebugUnitTest :app:connectedDebugAndroidTest :app:assembleDebug` and resolve regressions while confirming schema migration, main navigation, and existing date/month boundaries remain covered.