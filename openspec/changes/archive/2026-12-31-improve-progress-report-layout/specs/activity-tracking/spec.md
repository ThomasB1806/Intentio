# Spec Delta

## ADDED Requirements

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