# MealScore

MealScore ist eine offline-fähige Android-App zur Verwaltung, Zusammenstellung
und zielabhängigen Bewertung eigener Gerichte. Ausgewählte Lebensmittel und
Gerichte sollen später mit einem lokalen REST-Server synchronisiert werden.

## Projektstand

Block 0 ist eingerichtet:

- Android-Startprojekt mit Kotlin und Jetpack Compose
- eigenständiges Spring-Boot-Serverprojekt
- H2-Dateidatenbank für den Server
- Health-Endpunkt unter `GET /api/health`
- Gradle-Builds und erste Basistests

Die fachlichen Funktionen werden anschließend blockweise gemäß
`docs/CONTEXT_MealScore_MS4.md` umgesetzt.

## Projektstruktur

```text
MealScore/
├── app/       Android-App
├── server/    Spring-Boot-REST-Server
├── docs/      Anforderungen, Referenzen und Dokumentation
└── gradle/    gemeinsamer Gradle-Wrapper für die Build-Befehle
```

Die Android-App liegt direkt unter `app/`. Sie wird nicht nach `android-app/`
verschoben, weil ein bestehendes Android-Studio-Projekt weiterverwendet werden
soll.

## Voraussetzungen

- Android Studio mit eingebettetem JBR 21
- Android SDK Platform 36.1
- Android SDK Build Tools 36.1
- Internetzugriff beim ersten Gradle-Build

Falls PowerShell standardmäßig Java 8 verwendet, vor Builds einmalig:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

Android Studio verwendet sein JBR normalerweise automatisch.

## Android-App bauen und testen

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

Die Debug-APK liegt anschließend unter:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Zum Starten in Android Studio einen Emulator oder ein angeschlossenes Gerät
auswählen und die Run-Konfiguration `app` starten.

## Server bauen und testen

```powershell
.\gradlew.bat -p server test build
```

Server starten:

```powershell
.\gradlew.bat -p server bootRun
```

Danach:

- Health: `http://localhost:8080/api/health`
- H2-Konsole: `http://localhost:8080/h2-console`
- JDBC-URL: `jdbc:h2:file:./data/mealscore`
- Benutzer: `sa`
- Passwort: leer

## Android-Zugriff auf den Server

- Android-Emulator: `http://10.0.2.2:8080`
- PC-Browser: `http://localhost:8080`
- echtes Gerät im selben Netzwerk: `http://<PC-IP>:8080`

Die Android-Netzwerkanbindung wird in den späteren Remote-API- und Sync-Blöcken
implementiert.

## Git

Das Repository ist auf dem Branch `main` initialisiert. Android Studio erkennt
es automatisch. Änderungen können dort im Fenster `Commit` oder im Terminal
verwaltet werden:

```powershell
git status
git add .
git commit -m "Initialize MealScore project"
```

Ein Remote-Repository kann später ergänzt werden:

```powershell
git remote add origin <GITHUB-URL>
git push -u origin main
```

## Nächste Blöcke

Als Nächstes folgt Block 1: Android-unabhängiges Domain-Modell,
Nährwertberechnung, Score-Berechnung, Empfehlungen und JVM-Unit-Tests.
