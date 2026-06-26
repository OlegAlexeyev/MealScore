# Implementierungsplan MealScore MS4

Die Umsetzung erfolgt blockweise. Nach jedem Block werden Änderungen,
Build-Ergebnis, Tests und offene Punkte dokumentiert. Der nächste Block beginnt
erst nach Freigabe.

## Architekturentscheidungen

- Repository-Struktur: `app/`, `server/`, `docs/`
- Android-Package: `de.htw.mealscore`
- Android: Kotlin, Jetpack Compose, MVVM, Room, Retrofit/OkHttp
- Server: Java 21, Spring Boot, Spring Data JPA, H2
- Bewertungsskala intern und in Detailansichten: `0.0` bis `10.0`
- Mengen in MS4 zunächst ausschließlich in Gramm
- Textuelle UI-Beschreibung hat Vorrang vor widersprüchlichen Screenshots
- Bottom Navigation: Home, Lebensmittel, Gerichte, Sync

## Blockfolge

0. Setup, Build, Git, Servergrundprojekt und Startdokumentation
1. Domain-Modell und Evaluation mit Unit-Tests
2. Room-Datenbank, Seed-Daten und DAO-Tests
3. Repositories und ViewModels
4. UI-Grundgerüst und Navigation
5. CRUD und vollständiger Gerichtfluss
6. REST-Server für Foods, Meals und Delta-Sync
7. Android Remote API
8. Synchronisation
9. einfacher JSON-Import und -Export
10. Test-Skeletons und vollständiges Testkonzept
11. MS4-Status, API-Dokumentation und Abgabedokumentation

## Block 0 – Abschlusskriterien

- Android-App und Unit-Tests bauen
- Spring-Boot-Server und Tests bauen
- `GET /api/health` antwortet
- Git-Repository auf Branch `main` ist initialisiert
- Start- und Testbefehle stehen im README
