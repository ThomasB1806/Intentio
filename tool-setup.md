# Entwicklungsumgebung einrichten

Diese Anleitung richtet eine lokale Android-Entwicklungsumgebung auf dem iMac ein. Verwendet werden Android Studio, Kotlin, Jetpack Compose, Room und ein Android-Emulator. Die App kann damit lokal gestartet und getestet werden, ohne sie auf ein echtes Gerät zu übertragen.

## Benötigte Werkzeuge

- **Android Studio Stable**: IDE, Projektvorlagen, SDK-Verwaltung und Emulator.
- **Android SDK**: Plattform, Build Tools und Platform Tools. Android Studio installiert sie im Setup.
- **Android Emulator**: virtuelles Android-Gerät für lokale Tests.
- **Git**: empfohlen für Versionsverwaltung. Es ist nicht erforderlich, um die App im Emulator auszuführen.

Kotlin, Jetpack Compose, Room und Gradle müssen nicht separat als globale Programme installiert werden. Kotlin und die Bibliotheken werden im Android-Projekt konfiguriert; der Gradle Wrapper des Projekts lädt die passende Gradle-Version.

## Installation

### 1. iMac prüfen

Prüfe vorab die aktuellen [Systemanforderungen für Android Studio](https://developer.android.com/studio/install). Für Android Studio mit Emulator empfiehlt Google mindestens 16 GB RAM; mehr Arbeitsspeicher und freier SSD-Speicher verbessern den Entwicklungsalltag. Die Unterstützung von Intel-Macs wird laut Android-Dokumentation zurückgefahren. Lade deshalb das zur CPU passende Paket und prüfe die aktuelle Intel-Unterstützung, falls dein iMac einen Intel-Prozessor hat.

### 2. Android Studio installieren

1. Öffne die [offizielle Downloadseite für Android Studio](https://developer.android.com/studio).
2. Lade die stabile macOS-Version passend zu deinem iMac herunter: Apple-Chip oder Intel.
3. Öffne die heruntergeladene DMG-Datei und ziehe Android Studio in den Ordner **Programme**.
4. Starte Android Studio und folge dem Setup-Assistenten.
5. Übernimm für den Anfang die empfohlenen Einstellungen und installiere die vorgeschlagenen Android-SDK-Komponenten.
6. Akzeptiere die SDK-Lizenzen im Assistenten.

Android Studio enthält eine passende Java-Laufzeitumgebung (JBR). Für dieses Setup ist keine separate JDK-Installation nötig. Installiere auch Gradle nicht global; Projekte verwenden den mitgelieferten Gradle Wrapper.
Android Studio enthält eine Java-Laufzeitumgebung (JBR), die auch Gradle ausführen kann. Android-Studio-Builds verwenden das im Projekt konfigurierte **Gradle JDK**. Terminal-Builds, etwa aus dem VS-Code-Terminal, verwenden dagegen `JAVA_HOME` oder andernfalls `java` aus `PATH`. Eine globale JDK-Installation ist daher nicht zwingend nötig, aber ein Terminal-Build braucht eine erreichbare Java-Laufzeit.

Auf diesem iMac ist Android Studio mit JBR 25.0.4 vorhanden. Ein separates JDK und ein globales Gradle sind derzeit nicht installiert; `java` funktioniert im normalen Terminal aktuell nicht. Sobald das Projekt angelegt ist, kann der Gradle Wrapper aus dem VS-Code-Terminal bei Bedarf gezielt mit dem gebündelten JBR gestartet werden:

```zsh
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew tasks
```

Das setzt `JAVA_HOME` nur für diesen einzelnen Aufruf und ändert keine globale Konfiguration. Ob JBR 25.0.4 für den später gewählten Gradle- und Android-Gradle-Plugin-Stand passt, zeigt der erste Build; Android Studio kann im Fehlerfall ein kompatibles Gradle JDK für dieses Projekt auswählen. Eine global installierte Gradle-Version ist nicht erforderlich: `./gradlew` verwendet die im Projekt festgelegte Version. Vermeide, versehentlich `gradle` statt `./gradlew` aufzurufen.

### 3. SDK-Komponenten kontrollieren

1. Öffne in Android Studio **Tools > SDK Manager**.
2. Unter **SDK Platforms** installiere mindestens eine aktuelle stabile Android-Plattform.
3. Unter **SDK Tools** stelle sicher, dass **Android SDK Build-Tools**, **Android SDK Platform-Tools**, **Android SDK Command-line Tools** und **Android Emulator** installiert sind.
4. Übernimm Änderungen mit **Apply** und akzeptiere erforderliche Lizenzen.

Android Studio kann fehlende SDK-Komponenten später ebenfalls erkennen und anbieten, sie nachzuinstallieren.

### 4. Android-Emulator anlegen

1. Öffne **Tools > Device Manager**. Auf dem Startbildschirm von Android Studio findest du den Geräte-Manager unter **More Actions > Virtual Device Manager**.
2. Wähle **Create Device** und anschließend ein übliches Telefonprofil, zum Beispiel ein Pixel-Profil.
3. Wähle eine empfohlene stabile Systemversion und lade das Image bei Bedarf herunter.
4. Wähle ein System-Image, das zur Prozessorarchitektur deines iMacs passt. Android Studio zeigt verfügbare Images für deinen Rechner an.
5. Behalte zunächst die Standardkonfiguration bei und schließe mit **Finish** ab.
6. Starte den Emulator über **Launch** im Device Manager.

Details bietet die offizielle Anleitung zum [Erstellen und Verwalten virtueller Geräte](https://developer.android.com/studio/run/managing-avds).

### 5. Projekt mit Kotlin und Compose erstellen

1. Wähle auf dem Android-Studio-Startbildschirm **New Project**.
2. Wähle eine Vorlage für eine leere Compose-Aktivität, üblicherweise **Empty Activity**.
3. Vergib den App-Namen und einen eindeutigen Paketnamen. Setze **Save location** auf den bereits bestehenden Git-Root dieses Projekts: `/Users/tom/projects/apps/Intentio`. Verwende nicht den übergeordneten Ordner und erzeuge keinen zusätzlichen Unterordner `Intentio`.
4. Wähle **Kotlin**. Übernimm für den ersten Start die vorgeschlagene Mindestversion von Android; sie kann später anhand der gewünschten Geräteunterstützung angepasst werden.
5. Prüfe vor dem Erstellen, dass der angezeigte Zielpfad exakt auf `/Users/tom/projects/apps/Intentio` endet. Erstelle das Projekt dort und warte, bis die Gradle-Synchronisierung abgeschlossen ist.
6. Falls Android Studio das Anlegen im bestehenden, nicht leeren Ordner ablehnt, brich ab, statt ein zweites Projekt oder Git-Repository in einem Unterordner anzulegen. Erzeuge das Projekt dann vorübergehend außerhalb des Repositorys und übertrage anschließend nur die neu generierten Android-/Gradle-Dateien in den bestehenden Git-Root. Behalte `.git/`, `README.md`, `.github/`, `openspec/`, `tool-setup.md` und `requirement-spec.md`; überschreibe keine davon.

Das Projekt verwendet damit das vorhandene Git-Repository. Initialisiere in Android Studio kein zusätzliches Repository. Nach dem Erstellen sollten `settings.gradle.kts`, die Gradle-Build-Dateien und der Ordner `app/` direkt im Repository-Root liegen.

Die genaue Bezeichnung der Projektvorlage kann sich zwischen Android-Studio-Versionen ändern. Entscheidend ist, dass die Vorlage Kotlin und Jetpack Compose verwendet.

### 6. App im Emulator starten

1. Stelle sicher, dass der Emulator läuft.
2. Wähle ihn im Geräte-Menü der Android-Studio-Symbolleiste aus.
3. Klicke auf **Run** (grünes Dreieck).
4. Warte auf den ersten Build und prüfe, ob die Beispiel-App im Emulator erscheint.
5. Bei weiteren Änderungen kannst du erneut **Run** verwenden. Android Studio installiert die neue Entwicklerversion lokal im Emulator.

Für die App-Entwicklung werden Kotlin, Jetpack Compose und Room als Projektabhängigkeiten eingebunden. Room speichert strukturierte App-Daten lokal in einer SQLite-Datenbank. Siehe die offizielle [Room-Dokumentation](https://developer.android.com/training/data-storage/room).

### 7. Git installieren oder prüfen (empfohlen)

Öffne Terminal und führe `git --version` aus. Wenn Git nicht vorhanden ist, installiert macOS beim ersten Aufruf üblicherweise die Apple Command Line Tools. Folge dem angezeigten Installationsdialog und prüfe danach erneut mit `git --version`.

## Nicht erforderlich

Für den beschriebenen lokalen Start brauchst du kein Flutter, keinen separaten Kotlin-Compiler, keinen globalen Gradle-Install, keinen Server, kein Cloud-Konto und kein Backend. VS Code kann zusätzlich als Editor dienen; Android Studio bleibt für SDK, Emulator, Compose-Projekt und Ausführung erforderlich.

## Offizielle Dokumentation

- [Android Studio installieren](https://developer.android.com/studio/install)
- [Android SDK und SDK Manager](https://developer.android.com/studio/intro/update#sdk-manager)
- [Virtuelle Android-Geräte erstellen](https://developer.android.com/studio/run/managing-avds)
- [Lokale Datenbank mit Room](https://developer.android.com/training/data-storage/room)