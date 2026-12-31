# Proposal

## Why

Intentio's current screens expose the core workflows but do not yet share the visual hierarchy, compact controls, and purple-and-white appearance shown in the supplied design concepts. Category icons are also absent, making categories harder to scan across settings, daily entry, and progress.

## What Changes

- Refresh the three main screens and bottom navigation to follow the supplied concepts' cohesive purple/lavender and white visual language while retaining English UI copy.
- Rework daily entry, monthly progress, and settings into clearer icon-led sections and controls without changing their existing tracking behavior.
- Let users choose a category icon from a curated built-in set, persist it, and show it wherever the category is presented.
- Migrate existing categories to a stable default icon without losing categories, activities, goals, or outcomes.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `activity-tracking`: add selectable, persisted category icons and requirements for the concept-aligned navigation and screen presentation.

## Impact

- Affected Compose UI: app navigation, daily entry, monthly progress, settings, and theme tokens.
- Affected category data flow: domain model, repository, Room entity/schema migration, and category editor/display components.
- Tests: settings/category icon selection and persistence, migration defaults and data preservation, icon display across screens, and navigation/screen interaction regressions.
- No new library is expected; the project already includes Compose Material icons and Room migrations.