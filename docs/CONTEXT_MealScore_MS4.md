
# Kontextdatei für Codex: MealScore MS4

## 0. Arbeitsauftrag an Codex

Dieses Projekt ist ein semesterbegleitendes Android-Projekt im Modul „Mobile Betriebssysteme und Netzwerke“. Die App heißt **MealScore**.

Codex soll nicht unkontrolliert „die ganze App auf einmal“ bauen. Bitte arbeite blockweise, prüfbar und erklärend. Nach jedem Block stoppen, Änderungen zusammenfassen, Tests nennen und nicht automatisch mit dem nächsten großen Block weitermachen.

Ziel ist ein solider MS4-Zwischenstand in kurzer Zeit. Die App muss nicht final perfekt sein, aber wichtige Kernstrukturen dürfen nicht fehlen:

- Android-App mit mehreren Screens
    
- lokale Room-Datenbank
    
- Gericht-Erstellung
    
- Bewertungslogik
    
- lokales Speichern
    
- echter REST-Server
    
- einfache Synchronisation
    
- sichtbares Testkonzept mit laufenden Tests und geplanten Test-Skeletons
    
- klare Dokumentation
    

## 1. Projektziel

Ich entwickle eine Android-App namens **MealScore**. Die App soll Nutzerinnen und Nutzern ermöglichen:

- Lebensmittel lokal zu verwalten
    
- eigene Lebensmittel mit Nährwerten hinzuzufügen
    
- Gerichte aus Zutaten und Mengenangaben zu erstellen
    
- Gesamtnährwerte eines Gerichts zu berechnen
    
- Gerichte anhand eines Zielprofils bewerten zu lassen
    
- Gerichte lokal zu speichern
    
- ausgewählte Lebensmittel/Gerichte mit einem Server zu synchronisieren
    

Die Bewertung ist keine medizinische Ernährungsberatung. Sie ist nur eine grobe Orientierung mit einfachen Richtwerten. Die App soll verständliche Hinweise geben, z. B. ob ein Gericht proteinreich, kalorienreich, ausgewogen oder für ein Zielprofil geeignet ist.

Zielprofile:

- Ausgewogen
    
- Abnehmen
    
- Muskelaufbau
    
- Proteinreich
    

Technologischer Schwerpunkt:

- lokale Datenbank / Offline-Fähigkeit
    
- verteilte Daten
    
- REST-Server
    
- Synchronisation zwischen lokaler Room-Datenbank und Serverdatenbank
    
- JSON Import/Export
    
- automatisierte Tests
    

## 2. Kursanforderungen

Die App soll folgende Anforderungen erfüllen:

1. Nicht-triviale GUI  
    Es sollen mehrere Screens vorhanden sein, darunter dynamische Listen, Suchfelder, Filter, Dialoge/BottomSheets und ein Bewertungsbildschirm.
    
2. Offline-Fähigkeit  
    Lebensmittel, Gerichte, Zielprofile und Bewertungen sollen lokal auf dem Gerät gespeichert werden. Die App soll auch ohne Serververbindung nutzbar sein.
    
3. Klare Architektur nach MVC oder Variante davon  
    Für dieses Projekt soll **MVVM** verwendet werden:
    
    - View: Jetpack Compose Screens
        
    - ViewModel: UI-Zustand und Weitergabe von Nutzeraktionen
        
    - Repository: Vermittlung zwischen ViewModels, lokaler DB und Remote API
        
    - Model/Data: Entities, DAOs, DTOs
        
    - Services/Engines: Bewertungslogik, Sync, Import/Export
        
4. Tests  
    Es sollen Unit Tests, UI Tests und Integrationstests vorhanden sein. Einige wichtige Tests sollen bis MS4 wirklich laufen. Zusätzlich sollen weitere geplante Tests als Test-Skeletons mit TODO-Kommentar oder @Ignore/@Disabled angelegt werden, damit das vollständige Testkonzept sichtbar ist.
    

## 3. Zieltechnologien

Android-App:

- Kotlin
    
- Android Studio Projekt
    
- Jetpack Compose
    
- Navigation Compose
    
- MVVM
    
- Room für lokale Datenbank
    
- Kotlin Coroutines und Flow
    
- Retrofit mit OkHttp für REST-Kommunikation
    
- JSON über Moshi, Gson oder Kotlinx Serialization
    
- JUnit für Unit Tests
    
- Room In-Memory-Tests für Datenbank
    
- MockWebServer für API-Client/Sync-Tests
    
- Compose UI Tests für zentrale UI-Flows
    

Server:

- Java Spring Boot
    
- REST Controller
    
- H2 file-based Datenbank
    
- Spring Data JPA
    
- JSON-Endpunkte
    
- JUnit / Spring Boot Tests / MockMvc
    
- Server läuft lokal auf Port 8080
    

Wichtige Netzwerkadressen:

- Wenn Android Emulator und Server auf demselben PC laufen: App nutzt `http://10.0.2.2:8080`
    
- Wenn echtes Handy und PC im gleichen WLAN/Hotspot sind: App nutzt `http://<PC-IP>:8080`
    
- Auf dem PC selbst ist der Server über `http://localhost:8080` erreichbar
    
- `localhost` auf einem echten Handy bedeutet nicht PC, sondern das Handy selbst
    

Für MS4-Demo soll der sichere Standard sein:

- Server lokal auf L starten
    
- Android Emulator auf demselben PC verwenden
    
- Base URL in der App: `http://10.0.2.2:8080`
    

Für echte Handy-Demo optional:

- Server mit `server.address=0.0.0.0` starten
    
- Windows-Firewall für Port 8080 freigeben
    
- Handy und PC im gleichen WLAN oder Hotspot
    
- App Base URL auf `http://<PC-IP>:8080` setzen
    

## 4. Repo-Struktur

Gewünschte Struktur:

MealScore/  
android-app/  
server/  
docs/  
CONTEXT_MealScore_MS4.md  
IMPLEMENTATION_PLAN_MS4.md  
api.md  
testkonzept.md  
ms4_status.md  
screenshots/  
01_HomeScreen.png  
02_SettingsScreen.png  
03_FoodListScreen.png  
04_FoodEditDialog.png  
05_MealListScreen.png  
06_MealEditDialog.png  
07_MealCreateScreen.png  
08_IngredientPickerScreen.png  
09_EvaluationResultScreen.png  
reference/  
Meilenstein2.pdf  
Meilenstein3.pdf  
Projekt_Ablauf.pdf  
B35_XWiki.pdf  
README.md

Wenn bereits ein Android-Projekt existiert, nicht neu erzeugen, sondern vorhandene Struktur respektieren.

## 5. Arbeitsregeln für Codex

1. Keine großen unkontrollierten Änderungen.
    
2. Immer blockweise arbeiten.
    
3. Vor größeren Änderungen zuerst kurz Plan nennen.
    
4. Nur die Dateien ändern, die für den aktuellen Block nötig sind.
    
5. Nach jedem Block erklären:
    
    - welche Dateien geändert/erstellt wurden
        
    - warum
        
    - welche Tests existieren
        
    - wie man App/Server/Tests startet
        
    - was noch offen ist
        
6. Keine Features hinzufügen, die nicht beauftragt wurden.
    
7. Keine Platzhalter-App ohne Datenlogik bauen.
    
8. Architektur beibehalten:
    
    - MVVM
        
    - Repository Pattern
        
    - Room
        
    - Retrofit/OkHttp
        
    - Spring Boot REST Server
        
    - Domain-Logik möglichst Android-unabhängig
        
9. Wenn etwas zu aufwendig ist, TODO setzen und in docs/ms4_status.md dokumentieren.
    
10. Tests früh anlegen, nicht erst am Ende.
    

## 6. Screenshots und UI-Ziel

Die Screenshots liegen in `docs/screenshots/`. Sie sind visuelle Referenz. Pixelgenaue Umsetzung ist für MS4 nicht notwendig, aber die App soll klar daran orientiert sein.

Die textuelle Beschreibung hier ist verbindlich.

### 6.1 Allgemeiner Designstil

- heller Hintergrund
    
- große klare Überschriften
    
- Farbschema: Dunkelblau, Grün, helle Blautöne
    
- Karten mit abgerundeten Ecken
    
- leichte Schatten
    
- Icons in farbigen runden/abgerundeten Flächen
    
- Bottom Navigation mit Home, Lebensmittel, Gerichte, Sync
    
- Zahnrad-Icon für Einstellungen
    
- Listen als Cards
    
- Buttons groß und gut klickbar
    

Für MS4 reicht eine saubere Compose-Umsetzung mit ähnlicher Struktur. Icons dürfen durch Material Icons ersetzt werden.

### 6.2 HomeScreen

Screenshot: `01_HomeScreen.png`

Inhalt:

- Titel/Logo „MealScore“
    
- Zahnrad oben rechts öffnet SettingsScreen
    
- Karte „Aktuelles Ziel“
    
    - aktuelles Zielprofil, z. B. „Ausgewogen“
        
    - Beschreibung
        
    - Icon
        
- Abschnitt „Was möchtest du tun?“
    
- große Navigationskarten:
    
    - Lebensmittel verwalten
        
    - Gericht erstellen & bewerten
        
    - Gerichte verwalten
        
- Karte „Tipp des Tages“
    
    - kurzer Ernährungstipp
        
    - Button/Option „Tipp-Shuffle“
        
- Bottom Navigation:
    
    - Home
        
    - Lebensmittel
        
    - Gerichte
        
    - Sync
        

MS4-Muss:

- Navigationskarten funktionieren
    
- aktuelles Zielprofil wird aus Settings geladen
    
- Tipp des Tages darf aus statischer Liste kommen
    

### 6.3 SettingsScreen

Screenshot: `02_SettingsScreen.png`

Inhalt:

- Zurückpfeil
    
- Titel „Einstellungen“
    
- Abschnitt „Zielprofil“
    
- Zielprofilkarten:
    
    - Ausgewogen
        
    - Abnehmen
        
    - Muskelaufbau
        
    - Proteinreich
        
- aktuell gewähltes Ziel mit Rahmen/Checkmark
    
- Abschnitt „Synchronisation & Daten“
    
    - Jetzt synchronisieren
        
    - Import / Export
        
    - Server-Synchronisation mit letzter Synchronisation
        
- Abschnitt „Allgemein“
    
    - Hinweise & Disclaimer
        
    - Über die App
        

MS4-Muss:

- Zielprofil auswählbar und lokal gespeichert
    
- Sync-Button ruft SyncRepository auf
    
- letzter Sync-Status sichtbar
    
- Import/Export darf zunächst einfache Demo-Funktion sein
    

### 6.4 FoodListScreen

Screenshot: `03_FoodListScreen.png`

Inhalt:

- Titel „MealScore“ und „Lebensmittel“
    
- Suchfeld „Lebensmittel suchen“
    
- Button „Neues Lebensmittel“
    
- horizontale Kategoriechips:
    
    - Alle
        
    - Obst
        
    - Gemüse
        
    - Getreide
        
    - Milchprodukte
        
    - Fleisch/Fisch usw.
        
- Liste von Lebensmitteln:
    
    - Icon
        
    - Name
        
    - Kategorie
        
    - kcal-Chip
        
    - Tags, z. B. Protein, Ballaststoffe, Kalium
        
    - Pfeil/Click zum Bearbeiten/Detail
        

MS4-Muss:

- Liste kommt aus Room
    
- Suche funktioniert
    
- Kategorie-Filter funktioniert mindestens grob
    
- Button öffnet FoodEditDialog
    
- Klick auf Item öffnet FoodEditDialog
    

### 6.5 FoodEditDialog / FoodEditBottomSheet

Screenshot: `04_FoodEditDialog.png`

Inhalt:

- Dialog/BottomSheet über dunklem Overlay
    
- Titel „Lebensmittel bearbeiten“ oder „Neues Lebensmittel“
    
- Felder:
    
    - Name
        
    - Kategorie
        
    - kcal
        
    - Protein
        
    - Kohlenhydrate
        
    - Fett
        
    - Ballaststoffe optional
        
- Hinweis „Nur für eigene Lebensmittel bearbeitbar“
    
- Sync-Freigabe:
    
    - Switch oder Checkbox „Darf synchronisiert/geteilt werden“
        
- Aktion:
    
    - Löschen/Archivieren
        
    - Abbrechen
        
    - Speichern
        

MS4-Muss:

- neues Lebensmittel speichern
    
- eigenes Lebensmittel bearbeiten
    
- eigenes Lebensmittel archivieren
    
- predefined Lebensmittel nur eingeschränkt bearbeiten oder Hinweis anzeigen
    
- Sync-Freigabe setzt `isPublic`
    

### 6.6 MealListScreen

Screenshot: `05_MealListScreen.png`

Inhalt:

- Titel „Gerichte verwalten“
    
- Suchfeld
    
- Button „Neues Gericht“
    
- Kategoriechips:
    
    - Alle
        
    - Frühstück
        
    - Mittag
        
    - Abend
        
    - Snack
        
- Liste eigener Gerichte:
    
    - Name
        
    - Kategorie/Mahlzeittyp
        
    - Hinweis „Eigenes Gericht“
        
    - MealScore als Kreis/Zahl
        
    - Pfeil zum Detail/Bearbeiten
        

MS4-Muss:

- Liste kommt aus Room
    
- neue Gerichte erscheinen nach Speichern
    
- Suche/Filter mindestens grob
    
- Klick öffnet MealEditDialog
    

### 6.7 MealEditDialog / MealEditBottomSheet

Screenshot: `06_MealEditDialog.png`

Inhalt:

- Titel „Gericht bearbeiten“
    
- Name
    
- Kategorie
    
- Zutaten als Liste/Chips/Textübersicht
    
- Button zum Bearbeiten der Zutaten
    
- Notizen/Zubereitung
    
- Hinweis „Nur für eigene Gerichte bearbeitbar“
    
- Sync-Freigabe
    
- Löschen/Archivieren
    
- Abbrechen
    
- Speichern
    

MS4-Muss:

- Name/Kategorie/Notizen bearbeiten
    
- Archivieren
    
- Zutatenanzeige
    
- Sync-Freigabe setzt `isPublic`
    

### 6.8 MealCreateScreen

Screenshot: `07_MealCreateScreen.png`

Inhalt:

- Titel „Gericht erstellen“
    
- Name des Gerichts
    
- optional Portionen-Feld
    
- Abschnitt Zutaten
    
- Button „Zutat hinzufügen“
    
- Liste bereits hinzugefügter Zutaten mit Menge
    
- Button „Gericht bewerten“
    
- Bottom Navigation
    

MS4-Muss:

- Name eingeben
    
- Zutaten hinzufügen
    
- Mengen speichern
    
- Gericht bewerten
    
- Ergebnis an EvaluationResultScreen übergeben
    

### 6.9 IngredientPickerScreen

Screenshot: `08_IngredientPickerScreen.png`

Inhalt:

- Titel „Zutat hinzufügen“
    
- Suchfeld
    
- Text „Oder wähle eine Kategorie aus, um loszulegen“
    
- Kategorien als große Cards:
    
    - Fleisch
        
    - Fisch
        
    - Milchprodukte
        
    - Käse
        
    - Getreide
        
    - Gemüse
        
- Nach Kategorie/Suche werden Lebensmittel angezeigt
    
- Nutzer wählt Lebensmittel
    
- Menge und Einheit werden eingegeben
    

MS4-Muss:

- Suche nach Lebensmitteln aus Room
    
- Kategorieauswahl
    
- Auswahl eines Lebensmittels
    
- Menge in Gramm eintragen
    
- Zutat zum aktuellen Gericht hinzufügen
    

### 6.10 EvaluationResultScreen

Screenshot: `09_EvaluationResultScreen.png`

Inhalt:

- Titel „Score von <Gericht>“
    
- große Score-Karte
    
    - OverallScore, z. B. 9.6
        
    - Label, z. B. allgemein / sehr gut
        
    - kurzer Bewertungssatz
        
- Teilscore-Karten:
    
    - Protein
        
    - Kalorien
        
    - Makros
        
    - Ausgewogenheit
        
- Tipps / Erklärung
    
- Buttons:
    
    - Nicht speichern
        
    - Lokal speichern
        
    - Lokal + Sync
        

MS4-Muss:

- Score kommt aus echter EvaluationEngine
    
- Teilwerte werden berechnet
    
- Tipps werden generiert
    
- Lokal speichern speichert Gericht in Room
    
- Lokal + Sync speichert lokal und setzt `isPublic=true`, `syncStatus=PENDING_UPLOAD`; danach optional sofort Sync starten
    

## 7. Fachliches Datenmodell

### 7.1 FoodItem

Felder:

- id: Long
    
- serverId: Long?
    
- ownerDeviceId: String?
    
- name: String
    
- category: FoodCategory oder String
    
- kcalPer100g: Double
    
- proteinPer100g: Double
    
- carbsPer100g: Double
    
- fatPer100g: Double
    
- fiberPer100g: Double?
    
- tags: List<String> oder String serialisiert
    
- sourceType: FoodSourceType
    
- isUserCreated: Boolean
    
- isPublic: Boolean
    
- isArchived: Boolean
    
- syncStatus: SyncStatus
    
- updatedAt: Long
    
- deletedAt: Long?
    

FoodSourceType:

- PREDEFINED
    
- USER_CREATED
    
- REMOTE_SHARED
    

### 7.2 Meal

Felder:

- id: Long
    
- serverId: Long?
    
- ownerDeviceId: String?
    
- name: String
    
- category: MealCategory oder String
    
- notes: String
    
- portions: Int
    
- isUserCreated: Boolean
    
- isPublic: Boolean
    
- isArchived: Boolean
    
- lastScore: Double?
    
- syncStatus: SyncStatus
    
- updatedAt: Long
    
- deletedAt: Long?
    

### 7.3 MealIngredient

Felder:

- id: Long
    
- mealId: Long
    
- foodItemId: Long
    
- amount: Double
    
- unit: UnitType oder String
    

Für MS4 primär Gramm verwenden. Stück, EL, Prise können später intern auf Gramm geschätzt werden.

### 7.4 UserGoal

Enum:

- BALANCED
    
- WEIGHT_LOSS
    
- MUSCLE_GAIN
    
- HIGH_PROTEIN
    

### 7.5 EvaluationResult

Felder:

- overallScore: Double
    
- proteinScore: Double
    
- calorieScore: Double
    
- macroScore: Double
    
- balanceScore: Double
    
- tips: List<String>
    
- totalKcal: Double
    
- totalProtein: Double
    
- totalCarbs: Double
    
- totalFat: Double
    
- totalFiber: Double?
    

### 7.6 SyncStatus

Enum:

- LOCAL_ONLY
    
- PENDING_UPLOAD
    
- SYNCED
    
- CONFLICT
    
- ERROR
    

### 7.7 LocalSettings

Felder:

- deviceId: String
    
- ownerName: String?
    
- currentGoal: UserGoal
    
- lastSyncAt: Long
    
- serverBaseUrl: String
    

Beim ersten App-Start wird `deviceId` erzeugt und dauerhaft lokal gespeichert.

## 8. Lokale Datenbank / Room

Room verwenden.

Entities:

- FoodItemEntity
    
- MealEntity
    
- MealIngredientEntity
    
- LocalSettingsEntity oder DataStore/SharedPreferences
    
- optional EvaluationResultEntity
    

DAOs:

FoodDao:

- insertFood
    
- updateFood
    
- archiveFood
    
- getFoodById
    
- observeFoods
    
- observeActiveFoods
    
- searchFoods
    
- filterFoodsByCategory
    
- observeOwnFoods
    
- observeArchivedFoods
    
- getPendingUploadFoods
    
- getFoodByServerId
    

MealDao:

- insertMeal
    
- updateMeal
    
- archiveMeal
    
- insertIngredient
    
- updateIngredient
    
- deleteIngredientsForMeal
    
- observeMeals
    
- searchMeals
    
- filterMeals
    
- getMealWithIngredients
    
- getPendingUploadMeals
    
- getMealByServerId
    

SettingsDao oder SettingsRepository:

- getDeviceId
    
- setDeviceId
    
- getCurrentGoal
    
- setCurrentGoal
    
- getLastSyncAt
    
- setLastSyncAt
    
- getServerBaseUrl
    
- setServerBaseUrl
    

Seed-Daten lokal:

Bitte Datei verwenden:

`android-app/app/src/main/assets/seed_foods.json`

Beim ersten Start importieren:

- Apfel
    
- Banane
    
- Brokkoli
    
- Haferflocken
    
- Milch 3,5 %
    
- Hähnchenbrust
    
- Reis
    
- Paprika
    
- Zucchini
    
- Olivenöl
    
- Salz
    
- Pfeffer
    
- Quark
    
- Magerquark
    
- Lachs
    
- Ei
    
- Kartoffeln
    
- Nudeln
    
- Feta
    
- Mozzarella
    

## 9. Serverdatenbank und manuelle Datenpflege

Server verwendet Spring Boot + H2 file-based DB.

Serverdaten liegen in:

- FoodServerEntity
    
- MealServerEntity
    
- MealIngredientServerEntity oder eingebettete Ingredient DTOs
    
- optional UserDeviceEntity
    

Für MS4 kein echtes Login-System. Stattdessen:

- `ownerDeviceId`
    
- `ownerName` optional
    
- `isPublic`
    

Manuelle Datenpflege:

1. Server-Seed über JSON:
    
    - `server/src/main/resources/seed-foods.json`
        
    - Beim Serverstart importieren, falls DB leer ist
        
2. Optional H2 Console:
    
    - H2-Konsole für Entwicklung aktivieren
        
    - Daten im Browser ansehen/bearbeiten
        
3. Optional Admin-Endpunkt:
    
    - `POST /api/admin/seed`
        
    - für MS4 nicht zwingend
        

Empfehlung:  
Für viele Lebensmittel später Seed-JSON pflegen. Nicht manuell direkt in Android Room-DB schreiben.

## 10. Architektur / Packages Android

Vorgeschlagene Packages:

de.htw.mealscore  
MainActivity.kt  
MealScoreApp.kt

de.htw.mealscore.ui  
navigation/  
theme/  
components/  
screens/home/  
screens/settings/  
screens/food/  
screens/meal/  
screens/sync/

de.htw.mealscore.domain  
model/  
evaluation/  
repository/

de.htw.mealscore.data  
local/  
entity/  
dao/  
database/  
seed/  
remote/  
dto/  
api/  
repository/  
sync/  
importexport/

de.htw.mealscore.server ist nicht in Android, sondern separates Spring-Boot-Projekt unter server/.

## 11. Komponenten

1. View / GUI  
    Compose Screens, Navigation, Dialoge, Nutzerinteraktion.
    
2. ViewModels  
    HomeViewModel, FoodViewModel, MealViewModel, MealCreateViewModel, SettingsViewModel, SyncViewModel.
    
3. Repositories  
    FoodRepository, MealRepository, SettingsRepository, SyncRepository.
    
4. LocalDatabase / Room  
    Entities, DAOs, Database.
    
5. EvaluationEngine  
    NutritionCalculator, ScoreCalculator, RecommendationEngine.
    
6. ImportExportService  
    JSON Export/Import.
    
7. RemoteApiClient  
    Retrofit/OkHttp Client.
    
8. SyncService / SyncRepository  
    Synchronisiert lokale und entfernte Daten.
    
9. REST Server  
    Separates Spring Boot Projekt.
    

Wichtig:  
ViewModels verwenden keine DAOs direkt und kein Retrofit direkt. Zugriff über Repositories.

## 12. Bewertungslogik

Die Bewertungslogik muss nicht wissenschaftlich perfekt sein, aber nachvollziehbar und testbar.

Ablauf:

1. Zutaten eines Gerichts werden geladen.
    
2. Pro Zutat werden Nährwerte anhand Menge berechnet.
    
3. Gesamtwerte werden addiert.
    
4. Falls portions > 1, werden Gesamtwerte pro Portion geteilt.
    
5. Je nach UserGoal werden Teil-Scores berechnet.
    
6. OverallScore wird berechnet.
    
7. Tipps werden erzeugt.
    

Teil-Scores:

- ProteinScore
    
- CalorieScore
    
- MacroScore
    
- BalanceScore
    

Beispielgewichtung:

BALANCED:

- ProteinScore 25 %
    
- CalorieScore 25 %
    
- MacroScore 25 %
    
- BalanceScore 25 %
    

WEIGHT_LOSS:

- ProteinScore 30 %
    
- CalorieScore 35 %
    
- MacroScore 15 %
    
- BalanceScore 20 %
    

MUSCLE_GAIN:

- ProteinScore 40 %
    
- CalorieScore 20 %
    
- MacroScore 20 %
    
- BalanceScore 20 %
    

HIGH_PROTEIN:

- ProteinScore 55 %
    
- CalorieScore 15 %
    
- MacroScore 15 %
    
- BalanceScore 15 %
    

Bitte Konstanten zentral halten.

## 13. REST-Server

Der REST-Server ist Pflicht für MS4 und darf nicht auf MS5 verschoben werden.

Server-Funktionen:

- Lebensmittel speichern
    
- Lebensmittel abrufen
    
- Lebensmittel aktualisieren
    
- Lebensmittel archivieren/löschen
    
- Gerichte speichern
    
- Gerichte abrufen
    
- Gerichte aktualisieren
    
- Gerichte archivieren/löschen
    
- Delta-Sync über updatedSince
    

Minimal-Endpunkte:

Food:

- GET /api/foods
    
- GET /api/foods?updatedSince=...
    
- GET /api/foods/{id}
    
- POST /api/foods
    
- PUT /api/foods/{id}
    
- DELETE /api/foods/{id}
    

Meal:

- GET /api/meals
    
- GET /api/meals?updatedSince=...
    
- GET /api/meals/{id}
    
- POST /api/meals
    
- PUT /api/meals/{id}
    
- DELETE /api/meals/{id}
    

Sync:

- GET /api/sync?updatedSince=...
    

Health:

- GET /api/health
    

Für MS4 reicht keine Authentifizierung. `ownerDeviceId` wird im DTO übertragen.

## 14. DTOs

FoodDto:

- serverId
    
- ownerDeviceId
    
- name
    
- category
    
- kcalPer100g
    
- proteinPer100g
    
- carbsPer100g
    
- fatPer100g
    
- fiberPer100g
    
- tags
    
- isPublic
    
- isArchived
    
- updatedAt
    
- deletedAt
    

MealDto:

- serverId
    
- ownerDeviceId
    
- name
    
- category
    
- notes
    
- portions
    
- lastScore
    
- isPublic
    
- isArchived
    
- updatedAt
    
- deletedAt
    
- ingredients
    

MealIngredientDto:

- amount
    
- unit
    
- foodServerId optional
    
- foodSnapshot optional
    

Für MS4 Meal-Sync einfacher machen:  
MealIngredientDto darf einen FoodSnapshot enthalten, damit ein fremdes Gerät das Gericht auch versteht, wenn das FoodItem noch nicht lokal existiert.

## 15. Synchronisation

Keine naive Lösung „immer alles herunterladen“. Stattdessen einfache Delta-Synchronisation.

Jeder synchronisierbare Eintrag hat:

- localId
    
- serverId
    
- ownerDeviceId
    
- updatedAt
    
- syncStatus
    
- isPublic
    
- isArchived
    
- deletedAt optional
    

Sync-Ablauf:

1. Lade `lastSyncAt` lokal.
    
2. Suche lokale Einträge mit:
    
    - syncStatus = PENDING_UPLOAD
        
    - isPublic = true
        
3. Lade diese Einträge aus Room.
    
4. Wandle sie in DTOs um.
    
5. Sende Foods per POST/PUT an Server.
    
6. Sende Meals per POST/PUT an Server.
    
7. Server gibt gespeicherte DTOs mit serverId und updatedAt zurück.
    
8. Lokale Einträge werden aktualisiert:
    
    - serverId setzen
        
    - syncStatus = SYNCED
        
    - updatedAt vom Server übernehmen
        
9. App ruft `GET /api/sync?updatedSince=<lastSyncAt>` auf.
    
10. Server liefert neue/geänderte öffentliche Foods und Meals.
    
11. App speichert neue Einträge lokal.
    
12. Wenn serverId lokal bereits existiert, lokal aktualisieren statt Duplikat erzeugen.
    
13. lastSyncAt wird nach erfolgreichem Sync aktualisiert.
    

Offline-Verhalten:

- Wenn Server nicht erreichbar ist, bleiben lokale Daten erhalten.
    
- syncStatus bleibt PENDING_UPLOAD oder wird ERROR.
    
- Später kann erneut synchronisiert werden.
    

Konflikte:

Für MS4 reicht:

- Server gewinnt oder last-write-wins.
    
- In docs/ms4_status.md dokumentieren.
    

Nicht für MS4:

- echtes Login
    
- komplexe Rechteverwaltung
    
- Merge-Konfliktlösung
    
- automatischer Hintergrund-Sync
    

## 16. JSON Import/Export

ImportExportService:

- exportFoodsToJson()
    
- importFoodsFromJson(json)
    
- exportMealsToJson()
    
- importMealsFromJson(json)
    

Für MS4 reicht:

- JSON-String anzeigen/kopieren oder intern speichern
    
- Beispiel-Import aus Datei/String
    
- Android Storage Access Framework kann für MS5 verbessert werden
    

## 17. Implementierungsplan MS4

### Block 0: Setup

Ziel:  
Projektstruktur steht.

Aufgaben:

- Android-Projekt prüfen
    
- server/ Spring-Boot-Projekt anlegen
    
- docs/ anlegen
    
- README anlegen
    
- Git initialisieren
    

Fertig, wenn:

- Android-App startet
    
- Server startet
    
- GitHub-Repo vorbereitet
    
- README enthält Startanweisungen
    

### Block 1: Domain-Modell und Evaluation

Ziel:  
Bewertungslogik ohne UI/DB.

Dateien:

- FoodItem.kt
    
- Meal.kt
    
- MealIngredient.kt
    
- UserGoal.kt
    
- EvaluationResult.kt
    
- NutritionValues.kt
    
- NutritionCalculator.kt
    
- ScoreCalculator.kt
    
- RecommendationEngine.kt
    
- EvaluationEngine.kt
    

Tests:

- NutritionCalculatorTest
    
- ScoreCalculatorTest
    
- RecommendationEngineTest
    
- EvaluationEngineTest
    

Fertig, wenn:

- Beispielgericht bewertbar
    
- wichtige Unit Tests laufen
    

### Block 2: Room lokal

Ziel:  
Offline-Datenbank.

Dateien:

- FoodItemEntity.kt
    
- MealEntity.kt
    
- MealIngredientEntity.kt
    
- FoodDao.kt
    
- MealDao.kt
    
- MealScoreDatabase.kt
    
- SeedDataImporter.kt
    

Tests:

- FoodDaoTest
    
- MealDaoTest
    

Fertig, wenn:

- Seed-Lebensmittel lokal geladen werden
    
- Food/Meal speichern/laden möglich
    

### Block 3: Repository und ViewModel

Ziel:  
MVVM-Struktur.

Dateien:

- FoodRepository.kt
    
- MealRepository.kt
    
- SettingsRepository.kt
    
- HomeViewModel.kt
    
- FoodViewModel.kt
    
- MealViewModel.kt
    
- MealCreateViewModel.kt
    
- SettingsViewModel.kt
    

Tests:

- FoodViewModelTest
    
- MealCreateViewModelTest
    
- SettingsViewModelTest
    

Fertig, wenn:

- ViewModels Daten aus Repositories liefern
    
- Zielprofil lokal gespeichert wird
    

### Block 4: UI-Grundgerüst

Ziel:  
Alle Hauptscreens navigierbar.

Dateien:

- MealScoreNavGraph.kt
    
- HomeScreen.kt
    
- SettingsScreen.kt
    
- FoodListScreen.kt
    
- MealListScreen.kt
    
- MealCreateScreen.kt
    
- IngredientPickerScreen.kt
    
- EvaluationResultScreen.kt
    
- gemeinsame UI-Komponenten
    

Tests:

- HomeScreenTest
    
- SettingsScreenTest
    

Fertig, wenn:

- App wirkt vollständig navigierbar
    
- zentrale Buttons funktionieren
    

### Block 5: CRUD und Gerichtfluss

Ziel:  
Kernfunktion läuft.

Aufgaben:

- Lebensmittel hinzufügen/bearbeiten/archivieren
    
- Gericht erstellen
    
- Zutaten hinzufügen
    
- Mengen eintragen
    
- Bewertung anzeigen
    
- lokal speichern
    
- MealScore in Liste anzeigen
    

Tests:

- FoodScreenTest
    
- MealFlowTest
    
- Repository Integration Tests
    

Fertig, wenn:  
Lebensmittel lokal speichern → Gericht erstellen → bewerten → speichern → in Gerichte-Liste sehen funktioniert.

### Block 6: Server

Ziel:  
Echter REST-Server.

Dateien:

- Server Application
    
- FoodServerEntity
    
- MealServerEntity
    
- FoodController
    
- MealController
    
- SyncController
    
- Repositories
    
- DTOs
    
- application.properties
    

Tests:

- FoodControllerTest
    
- MealControllerTest
    
- SyncControllerTest
    

Fertig, wenn:

- Server startet
    
- Postman/Browser GET funktioniert
    
- POST Food funktioniert
    
- GET updatedSince funktioniert
    

### Block 7: Remote API Android

Ziel:  
App kann Server aufrufen.

Dateien:

- RemoteApi.kt
    
- RetrofitClient.kt
    
- FoodDto.kt
    
- MealDto.kt
    
- Mapper.kt
    

Tests:

- RemoteApiClientTest mit MockWebServer
    

Fertig, wenn:

- Android kann Health/Foods abrufen
    
- MockWebServer-Tests laufen
    

### Block 8: Sync

Ziel:  
Einfache echte Synchronisation.

Dateien:

- SyncRepository.kt
    
- SyncResult.kt
    
- SyncStatus.kt
    
- SyncViewModel.kt
    
- SyncScreen.kt
    

Tests:

- SyncRepositoryTest
    

Fertig, wenn:

- lokales public Food wird hochgeladen
    
- Serverdaten werden heruntergeladen
    
- keine Duplikate bei serverId
    
- Offline-Fehler löscht nichts
    

### Block 9: Import/Export

Ziel:  
JSON-Austausch.

Dateien:

- ImportExportService.kt
    
- ImportExportViewModel.kt optional
    

Tests:

- ImportExportServiceTest
    

Fertig, wenn:

- Foods/Meals als JSON exportierbar
    
- Beispiel-JSON importierbar
    

### Block 10: Test-Skeletons und Testkonzept

Ziel:  
Vollständiges Testkonzept sichtbar.

Aufgaben:

- wichtige laufende Tests
    
- zusätzliche geplante Testnamen als Skeletons mit TODO-Kommentar
    
- docs/testkonzept.md aktualisieren
    

Fertig, wenn:

- 30–50 echte/sinnvolle Tests oder Test-Skeletons existieren
    
- wichtigste Tests laufen
    
- geplante Tests sind klar dokumentiert
    

### Block 11: MS4-Dokumentation

Ziel:  
Abgabe verständlich.

Dateien:

- docs/ms4_status.md
    
- docs/api.md
    
- docs/testkonzept.md
    
- README.md
    

Inhalt:

- Projektstand
    
- GitHub-Link
    
- Appstart
    
- Serverstart
    
- Architektur
    
- Komponenten
    
- Teststatus
    
- Was funktioniert
    
- Was noch offen ist
    
- Plan bis MS5
    

## 18. Teststrategie

Wichtig:  
Bis MS4 sollen nicht alle Details vollständig implementiert sein müssen. Aber das Testkonzept soll vollständig sichtbar sein.

Daher:

1. Wichtige Tests wirklich implementieren und lauffähig machen.
    
2. Weitere notwendige Tests als Skeleton anlegen:
    
    - Testname
        
    - Kommentar: was später getestet wird
        
    - optional println oder assertTrue(true)
        
    - besser mit @Ignore / @Disabled markieren, damit Build nicht rot wird
        
3. docs/testkonzept.md muss erklären:
    
    - welche Tests laufen
        
    - welche geplant sind
        
    - warum manche noch Skeletons sind
        
    - wie bis MS5 vervollständigt wird
        

### 18.1 Unit Tests Evaluation

NutritionCalculatorTest:

- calculatesNutritionForSingleIngredient()
    
- calculatesNutritionForMultipleIngredients()
    
- dividesNutritionByPortions()
    
- handlesEmptyIngredientList()
    
- handlesIngredientAmountZero()
    
- rejectsNegativeAmountOrTreatsAsInvalid()
    

ScoreCalculatorTest:

- balancedMealGetsHighBalancedScore()
    
- highProteinMealGetsHighProteinScore()
    
- highCalorieMealGetsLowerWeightLossScore()
    
- muscleGainAllowsModerateHigherCalories()
    
- invalidNutritionDoesNotCrash()
    
- scoreIsAlwaysBetweenZeroAndTen()
    

RecommendationEngineTest:

- recommendsMoreProteinForLowProteinMeal()
    
- warnsAboutHighCaloriesForWeightLoss()
    
- recommendsMoreFiberWhenFiberIsLow()
    
- givesPositiveTipForBalancedMeal()
    
- createsAtLeastOneTipForEveryEvaluation()
    

EvaluationEngineTest:

- evaluatesMealForBalancedGoal()
    
- evaluatesSameMealDifferentlyForDifferentGoals()
    
- returnsTotalNutritionAndScores()
    
- handlesMealWithoutIngredients()
    

### 18.2 Room Tests

FoodDaoTest:

- insertAndReadFood()
    
- searchFoodByName()
    
- filterFoodByCategory()
    
- updateFood()
    
- archiveFood()
    
- getPendingUploadFoods()
    
- findFoodByServerId()
    
- doesNotReturnArchivedFoodsInActiveList()
    

MealDaoTest:

- insertAndReadMeal()
    
- insertMealWithIngredients()
    
- loadMealWithIngredients()
    
- updateMeal()
    
- archiveMeal()
    
- getPendingUploadMeals()
    
- findMealByServerId()
    
- deleteIngredientsForMeal()
    

### 18.3 Repository/ViewModel Tests

FoodRepositoryTest:

- addFoodStoresLocalFood()
    
- archiveOwnFood()
    
- searchFoodsReturnsFilteredResults()
    
- publicFoodGetsPendingUploadStatus()
    

MealRepositoryTest:

- saveMealWithIngredients()
    
- archiveOwnMeal()
    
- getMealWithIngredients()
    
- saveEvaluationScoreWithMeal()
    

FoodViewModelTest:

- loadsFoods()
    
- searchQueryUpdatesUiState()
    
- categoryFilterUpdatesUiState()
    
- saveFoodCallsRepository()
    
- archiveFoodCallsRepository()
    

MealCreateViewModelTest:

- addIngredientToDraftMeal()
    
- updateIngredientAmount()
    
- removeIngredient()
    
- evaluateDraftMeal()
    
- saveDraftMealLocally()
    
- saveDraftMealWithSyncFlag()
    

SettingsViewModelTest:

- loadsCurrentGoal()
    
- changesCurrentGoal()
    
- syncButtonTriggersSync()
    
- storesServerBaseUrl()
    

### 18.4 Remote API / Sync Tests

RemoteApiClientTest:

- getFoodsParsesJson()
    
- postFoodSendsCorrectJson()
    
- getMealsParsesJson()
    
- postMealSendsCorrectJson()
    
- healthEndpointWorks()
    
- http500ReturnsFailure()
    

SyncRepositoryTest:

- pendingFoodIsUploaded()
    
- pendingMealIsUploaded()
    
- downloadedFoodIsStoredLocally()
    
- downloadedMealIsStoredLocally()
    
- existingServerIdIsUpdatedNotDuplicated()
    
- lastSyncAtUpdatedAfterSuccess()
    
- serverOfflineDoesNotDeleteLocalData()
    
- privateLocalOnlyDataIsNotUploaded()
    
- archivedEntryIsSyncedAsArchived()
    

### 18.5 Server Tests

FoodControllerTest:

- postFoodCreatesFood()
    
- getFoodsReturnsFoods()
    
- getFoodsUpdatedSinceFiltersOldFoods()
    
- putFoodUpdatesFood()
    
- deleteFoodArchivesFood()
    
- healthEndpointReturnsOk()
    

MealControllerTest:

- postMealCreatesMeal()
    
- getMealsReturnsMeals()
    
- getMealsUpdatedSinceFiltersOldMeals()
    
- putMealUpdatesMeal()
    
- deleteMealArchivesMeal()
    

SyncControllerTest:

- getSyncReturnsFoodsAndMealsUpdatedSince()
    
- syncDoesNotReturnPrivateEntries()
    
- syncIncludesArchivedPublicEntries()
    

### 18.6 UI Tests

HomeScreenTest:

- homeShowsMealScoreTitle()
    
- homeShowsCurrentGoal()
    
- navigateToFoods()
    
- navigateToMeals()
    
- openSettings()
    

SettingsScreenTest:

- displaysGoalOptions()
    
- changesGoal()
    
- syncButtonVisible()
    
- importExportVisible()
    

FoodScreenTest:

- foodListVisible()
    
- searchFiltersFoodList()
    
- categoryChipFiltersFoodList()
    
- newFoodDialogOpens()
    
- saveFoodCreatesListEntry()
    
- editFoodDialogOpens()
    

MealFlowTest:

- openCreateMealScreen()
    
- addIngredientScreenOpens()
    
- selectIngredientAndAmount()
    
- evaluateMealShowsResult()
    
- localSaveCreatesMealListEntry()
    
- localSyncMarksMealPendingUpload()
    

SyncScreenTest:

- syncStatusVisible()
    
- syncNowButtonVisible()
    
- syncErrorDisplayedWhenServerOffline()
    
- syncSuccessDisplayedWhenServerAvailable()
    

## 19. MS4-Dokumentation

Bitte folgende Dateien anlegen/aktualisieren.

### docs/ms4_status.md

Inhalt:

- Projektstand
    
- GitHub-Link
    
- Was funktioniert
    
- Was teilweise funktioniert
    
- Was noch offen ist
    
- Reduzierungen gegenüber ursprünglicher Idee
    
- Bekannte Risiken
    
- Teststatus
    
- Serverstart
    
- Appstart
    
- Plan bis MS5
    

### docs/api.md

Inhalt:

- REST-Endpunkte
    
- Beispiel-JSON für Food
    
- Beispiel-JSON für Meal
    
- Sync-Ablauf
    
- Erklärung ownerDeviceId
    
- Erklärung updatedSince
    
- lokale Demo-Adressen
    

### docs/testkonzept.md

Inhalt:

- Unit Tests
    
- Room Tests
    
- Repository/ViewModel Tests
    
- Remote API Tests
    
- Sync Tests
    
- Server Tests
    
- UI Tests
    
- welche Tests laufen
    
- welche Tests als Skeleton geplant sind
    
- was bis MS5 vervollständigt wird
    

## 20. README

README soll enthalten:

- Projektname
    
- Kurzbeschreibung
    
- Technologien
    
- Projektstruktur
    
- Android-App starten
    
- Server starten
    
- Testbefehle
    
- Demo-Zugang / Demo-Daten
    
- Hinweis zu Emulator-URL `10.0.2.2`
    
- GitHub-Link später ergänzen
    

## 21. Priorisierung für MS4

Muss:

- Android-App startet
    
- mehrere Screens navigierbar
    
- Room speichert Lebensmittel und Gerichte
    
- Seed-Daten vorhanden
    
- Gericht erstellen und bewerten funktioniert
    
- Bewertungslogik echte Berechnung
    
- lokal speichern funktioniert
    
- Spring Boot Server startet
    
- Food-Sync funktioniert
    
- Grundstruktur für Meal-Sync vorhanden, möglichst funktionierend
    
- wichtige Tests laufen
    
- Test-Skeletons geplant
    
- MS4-Doku vorhanden
    

Soll:

- Meal-Sync funktioniert
    
- Import/Export funktioniert einfach
    
- Bearbeiten/Archivieren funktioniert für Food und Meal
    
- Sync-Screen zeigt Status
    
- Zielprofile beeinflussen Score sichtbar
    

Kann:

- Design sehr nah an Screenshots
    
- viele Lebensmittel
    
- echte Online-Deployment
    
- komplexe Konfliktlösung
    
- automatische Hintergrund-Synchronisation
    
- vollständiger Dateiimport über Android Storage Access Framework
    
- Login-System
    

## 22. Was nicht übertreiben

Nicht für MS4:

- echtes Account-System
    
- Passwort/Login/Auth
    
- perfekte Nährwertdatenbank
    
- medizinisch genaue Bewertung
    
- perfekte Konfliktlösung
    
- perfekte UI-Pixelgenauigkeit
    
- 150 voll implementierte Tests
    
- Cloud-Deployment als Pflicht
    

## 23. Startreihenfolge für Codex

Bitte in dieser Reihenfolge arbeiten:

1. Projekt analysieren, verstehen, Anforderungen verstehen, keine Änderungen.
    
2. Block 0 Setup.
    
3. Block 1 Domain + Evaluation + Unit Tests.
    
4. Block 2 Room + Seed + DAO Tests.
    
5. Block 3 Repositories + ViewModels.
    
6. Block 4 UI-Grundgerüst.
    
7. Block 5 CRUD + Gerichtfluss.
    
8. Block 6 Server.
    
9. Block 7 Remote API.
    
10. Block 8 Sync.
    
11. Block 10 Test-Skeletons und Testkonzept.
    
12. Block 11 Doku/README/MS4-Status.
    

Nach jedem Block stoppen und auf Freigabe warten.

## 24. Parallel-Lernchat

Parallel wird in einem anderen Chat online in CHatGPT eine projektorientierte Einführung in Kotlin, Android Studio, Jetpack Compose, Room, Retrofit, Spring Boot und Tests vorbereitet, es kann auch sein, das es hier im Projekt technische Rückfragen von mir geben wird. Codex soll trotzdem Code sauber erklären, aber keine langen Theoriekapitel erzeugen, wenn dadurch die Implementierung zu langsam wird.

## 25. Wichtigster vertikaler Demo-Flow

Dieser Flow muss für MS4 am Ende möglichst funktionieren:

1. App starten.
    
2. HomeScreen sehen.
    
3. Zielprofil in Settings wählen.
    
4. Lebensmittel-Liste mit Seed-Daten sehen.
    
5. Neues Lebensmittel hinzufügen.
    
6. Gericht erstellen.
    
7. Zutat auswählen und Menge eingeben.
    
8. Gericht bewerten.
    
9. Score und Tipps sehen.
    
10. Lokal speichern.
    
11. Gericht in Gerichte-Liste sehen.
    
12. Lokal + Sync wählen oder Sync im SyncScreen starten.
    
13. Server erhält Daten.
    
14. App zeigt Sync-Erfolg oder verständlichen Fehler.
    

Wenn dieser Flow funktioniert, ist MealScore kein leeres Minimalprojekt.

Wie wir das genau mit dem Server und der IMplementation/Verbingung machen, sollst du mit mir auch koplett exakt durchegehn sobald der zeitpunkt dafür gekommen ist im Implementationsverlauf. Also exakt sagen was ich wo wie machen muss, oder vorschlagen es selber zu machen falls du das kannst.