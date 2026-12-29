# Anforderungsspezifikation: Ziele und Aktivitäten

## Zweck

Die Android-App unterstützt eine einzelne Person dabei, Aktivitäten täglich festzuhalten und den Fortschritt bei selbst gesetzten Wochenzielen zu verfolgen. Die Daten werden ausschließlich lokal auf dem Android-Gerät gespeichert.

## Technischer Rahmen

- Android-App mit Kotlin und Jetpack Compose.
- Lokale strukturierte Speicherung mit Room auf SQLite.
- Entwicklung und Tests auf einem lokalen Android-Emulator am iMac.
- Kein Benutzerkonto, Backend, Cloud-Sync oder Internetzugriff für die Kernfunktionen.
- Datenexport und -import sind für eine spätere Ausbaustufe vorgesehen, nicht Bestandteil der ersten Version.

## Fachliches Modell

### Kategorie

- Kategorien gruppieren zusammengehörige Aktivitäten und deren Ziele.
- Beispiele: **Sport**, **Gesundheit**.
- Kategorien können in den Einstellungen angelegt und bearbeitet werden.

### Aktivität

- Eine Aktivität gehört zu einer Kategorie.
- Aktivitäten sind individuell benennbar, zum Beispiel **Fitness**, **Rennradfahren**, **Mountainbiken**, **Skitour**, **Alkohol** oder **Fleisch gegessen**.
- Pro Aktivität und Kalendertag wird festgehalten, ob sie stattgefunden hat: **Ja** oder **Nein**.
- Einträge können für den ausgewählten Tag erfasst und an vorherigen oder folgenden Tagen nachgetragen oder geändert werden.

### Wochenziel

Eine Aktivität kann ohne Ziel oder mit genau einem Wochenziel geführt werden. Ein Ziel verwendet einen dieser Modi:

- **Kein Ziel:** Aktivität nur erfassen und zählen, zum Beispiel Radfahren.
- **Maximum:** Die Aktivität soll höchstens eine bestimmte Anzahl von Tagen pro Woche vorkommen, zum Beispiel Alkohol maximal 2 Tage.
- **Minimum:** Die Aktivität soll mindestens eine bestimmte Anzahl von Tagen pro Woche vorkommen, zum Beispiel Fitness mindestens 2 Tage.

Bei Maximal- und Minimalzielen wird ein ganzzahliger Wochenwert konfiguriert. Gezählt wird die Zahl der Kalendertage mit einem Ja-Eintrag für die Aktivität. Mehrere Vorkommen derselben Aktivität an einem Tag erhöhen den Zähler nicht, da die Erfassung pro Tag Ja/Nein ist.

Beispiele:

| Kategorie | Aktivität | Zielmodus | Wochenwert |
| --- | --- | --- | ---: |
| Sport | Fitness | Minimum | 2 Tage |
| Sport | Rennradfahren | Kein Ziel | - |
| Gesundheit | Alkohol | Maximum | 2 Tage |
| Gesundheit | Viel Alkohol | Maximum | 0 Tage |
| Gesundheit | Fleisch gegessen | Maximum | 2 Tage |

Ein Ziel ist der Aktivität zugeordnet und übernimmt deren Kategorie. So werden Aktivität und zugehöriges Ziel nicht versehentlich unterschiedlichen Kategorien zugeordnet.

## Funktionen

### Einstellungen

- Kategorien anlegen und bearbeiten.
- Aktivitäten anlegen und einer Kategorie zuordnen.
- Für eine Aktivität den Zielmodus **Kein Ziel**, **Maximum** oder **Minimum** festlegen.
- Bei Maximum oder Minimum den wöchentlichen Zielwert festlegen.
- Aktivitäten und Ziele bearbeiten. Das Verhalten beim Löschen bereits verwendeter Kategorien oder Aktivitäten ist noch festzulegen.

### Hauptscreen: tägliche Eingabe

- Den aktuell ausgewählten Kalendertag sichtbar anzeigen.
- Zum vorherigen oder nächsten Tag navigieren und bei Bedarf ein Datum auswählen.
- Aktivitäten nach Kategorie gruppiert anzeigen.
- Für jede Aktivität des ausgewählten Tages Ja/Nein erfassen und bestehende Einträge ändern.
- Aktivitätseinträge lokal speichern.

### Hauptscreen: Zielauswertung

- Neben der täglichen Eingabe Zielerreichungen darstellen.
- Zwischen Wochen- und Monatsansicht wechseln können.
- In der Wochenansicht pro Aktivität den aktuellen Zähler, den Zielwert und den Status anzeigen:
  - Minimum erreicht, wenn der Zähler mindestens dem Zielwert entspricht.
  - Maximum eingehalten, wenn der Zähler höchstens dem Zielwert entspricht.
  - Ohne Ziel: Zähler anzeigen, aber keinen Zielstatus berechnen.
- In der Monatsansicht den Verlauf der Wochen des ausgewählten Monats zeigen. Die Ziele bleiben Wochenziele; die Monatsansicht erzeugt kein zusätzliches Monatsziel.
- Aktivitäten ohne Ziel weiterhin in Auswertungen zählen.

## Daten und Datenschutz

- Kategorien, Aktivitäten, Ziele und Tageseinträge verbleiben lokal auf dem Gerät.
- Es gibt keine Anmeldung und keine Übertragung der Daten an einen Server.
- Die App fordert für ihre Kernfunktionen keine Netzwerkberechtigung an.
- Export/Import ist später vorgesehen. Bei der Implementierung sollte ein versioniertes Exportformat mit stabilen Datensatz-IDs berücksichtigt werden.

## Vorgeschlagene Regeln und offene Entscheidungen

- **Wochenbeginn:** Montag bis Sonntag. 
- **Nicht erfasste Tage:** Sie sollten von einem ausdrücklich gespeicherten Nein unterscheidbar bleiben, damit eine Lücke nicht automatisch als verneinte Aktivität behandelt wird. Die genaue Darstellung und Auswirkung auf die Zielauswertung ist noch festzulegen.
- **Monatsgrenze:** Die Monatsansicht zeigt alle Wochen, die den Monat berühren, jeweils mit ihrem vollständigen Wochenzeitraum. Damit kann eine angezeigte Woche auch Tage aus dem Nachbarmonat enthalten.
- **Änderung von Zielen:** Eine Zieländerung gilt rückwirkend für vergangene Wochen.
- **Löschen von Daten:** Beim Löschen von einem Ziel wird das Ziel nicht mehr angezeigt und die historischen Daten gelöscht. Das löschen von einer Kategorie ist nur möglich, wenn in der Kategorie kein aktives Ziel existiert. 

## Nicht Bestandteil der ersten Version

- Konten, Cloud-Synchronisierung oder mehrere Benutzer.
- Backend oder Web-App.
- Export- und Importfunktion.
- Automatische Erfassung, Sensoren oder Integrationen mit anderen Diensten.
- Erinnerungen und Benachrichtigungen, sofern sie nicht später ausdrücklich ergänzt werden.