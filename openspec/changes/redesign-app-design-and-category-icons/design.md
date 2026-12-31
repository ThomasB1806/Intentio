# Design

## Context

See proposal.md for motivation and specs/activity-tracking/spec.md for the observable requirements. The app is a single-activity Compose app with three bottom-navigation destinations. Categories currently contain only an ID and name, are persisted in Room schema version 2, and are rendered independently by Settings, DailyEntryScreen, and ReportsScreen. Compose Material icons and Room migrations are already available.

## Goals / Non-Goals

**Goals:**
- Establish a shared component and color language across navigation, daily entry, monthly progress, and settings.
- Add durable category icon selection without changing the local-only data boundary or existing category/activity relationships.
- Preserve current date/month navigation, daily outcome semantics, goal calculations, and report periods.

**Non-Goals:**
- Translating the app UI to German; keep the existing English copy.
- Adding arbitrary/custom image uploads, user-defined icons, or a new icon dependency.
- Changing activity management, positive-only daily logging, goal behavior, or monthly reporting rules.

## Decisions

### Persist stable category icon keys

Add an `iconKey` to the category data model and Room entity. Define a curated icon catalog whose stable string keys map to Material `ImageVector`s; store the key, not an enum ordinal or vector representation. Use a folder key as the default for new categories and as the database migration default for existing rows. Reject or safely display the default for unknown keys so a later catalog change cannot make a category unreadable.

This is preferable to persisting an ordinal, which can silently change meaning when options are reordered, or storing icon/vector data, which is not a stable persistence format. Update repository create/update paths so category edits retain or explicitly replace the icon.

### Share category icon rendering

Use one icon-key-to-vector mapping and a small shared rendering surface from settings, daily entry, and progress. Category editing presents the curated options as a compact, accessible single-selection grid, with selected state distinguishable without color alone. Existing screen tests and semantics should identify categories by their names and stable test tags, not vector implementation details.

### Apply the reference hierarchy within existing destinations

Keep the three existing navigation routes and persistent bottom navigation, refreshing icons, selected treatment, spacing, and labels to match the supplied concepts. Daily entry uses a prominent date control and category-grouped activity sections with a two-state Yes / Not recorded control. Progress keeps the month selector and existing weekly calendar/goal summaries within category sections. Settings groups category and activity management with clearer icon-led rows and create/edit dialogs. Use icon buttons for previous/next and edit/delete actions with accessible descriptions; preserve existing test tags where practical.

Retain the current English language and adapt text layout to narrow phone widths. Preserve the report's compact seven-day grid behavior rather than copying mockup dimensions literally.

### Use a fixed app palette with system-aware contrast

Replace platform dynamic colors as the default source of the palette with explicit theme tokens matching the purple/lavender accents and light surfaces in the concepts. Provide a coordinated dark color scheme when the system requests dark mode, keeping text and selected states contrast-safe. Reuse semantic theme colors for surfaces, borders, selected controls, positive outcomes, and goal status rather than scattering new literal colors through screens.

This gives the app a consistent identity across devices while retaining system dark-mode support; relying on Android dynamic colors could make the same screens drift away from the supplied visual direction.

### Migrate Room schema without destructive fallback

Increment the database schema version and add a migration from version 2 that adds a non-null `iconKey` column with the stable folder key as its SQL default. Register the migration alongside the existing 1-to-2 migration. Do not use destructive migration, since category associations and recorded history must survive upgrades.

## Risks / Trade-offs

- [Persisted keys can outlive or be renamed in the icon catalog] -> Treat keys as stable data identifiers; keep a fallback renderer and test unknown-key behavior.
- [A Room migration can block startup or lose category associations if its schema/default is incorrect] -> Test an upgrade from the previous schema and verify categories, activities, goals, and outcomes remain intact.
- [The monthly calendar is dense on narrow screens] -> Preserve its established width-focused test and validate the redesigned layout at narrow phone widths.
- [Purple accents and status colors may reduce contrast or make states color-dependent] -> Use semantic contrast-aware tokens, explicit selected/accessibility state, and labels or semantics for progress outcomes.

## Migration Plan

1. Add the stable icon-key catalog and schema migration with a folder default, then update the repository and domain mapping.
2. Update category create/edit UI and render the selected icon in every main category grouping.
3. Apply shared theme tokens and refresh navigation and screen components without changing tracking calculations.
4. Verify migration/data preservation, category icon create/edit/display behavior, existing daily and monthly semantics, navigation, and narrow-width layout.

Rollback is an app-version rollback only if supported by the release process; the migration is additive and leaves existing columns and records intact. Do not downgrade the database or discard the icon column.