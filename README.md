# MiniArchiv – Verwaltung von Dokumentmetadaten

Full-Stack-Anwendung zur Verwaltung von Dokumentmetadaten: Anlegen, Suchen, Filtern, Bearbeiten, Löschen und Datei-Upload.

## Schnellstart

Voraussetzung: Docker + Docker Compose installiert.

```bash
docker compose up --build
Danach läuft:

| Was | Wo |
| --- | --- |
| Frontend | http://localhost:5173 |
| Backend API | http://localhost:8080/api/documents |
| OpenAPI / Swagger | http://localhost:8080/swagger-ui.html |
| Health / Metriken | http://localhost:8080/actuator/health |
| PostgreSQL | localhost:5432 (User: postgres / Passwort: postgres / DB: miniarchiv) |

Stoppen mit `Ctrl+C` oder `docker compose down`.

### Lokale Entwicklung ohne Docker
# Terminal 1 – DB
docker run -d -e POSTGRES_DB=miniarchiv -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres -p 5432:5432 postgres:16-alpine

# Terminal 2 – Backend
cd backend && mvn spring-boot:run

# Terminal 3 – Frontend
cd frontend && npm install && npm run dev
## Architektur
Vue 3 (Frontend, Port 5173) → Spring Boot (Backend, Port 8080) → PostgreSQL (Port 5432)
Dateien → Filesystem-Volume (/data/uploads), Metadaten → DB
Schichten im Backend: `Controller → Service → Repository (JPA) → PostgreSQL`.
Dateien werden nicht als BLOB in der DB gespeichert, sondern auf dem Filesystem, in der DB steht nur der Pfad. Das hält die DB schlank und Downloads schnell.

Frontend: Vue 3 + Vite + TypeScript + Vue Router. Views: Dashboard (Liste, Suche, Filter), Create (Formular), Details (Ansehen, Bearbeiten, Löschen, Download).

## Entscheidungen & Begründungen

- *Java 21 + Spring Boot 3.3:* LTS, Standard im deutschen Markt, Vorerfahrung vorhanden, wenig Boilerplate durch Starter.
- *PostgreSQL statt SQLite:* Echte relationale DB, unterstützt sauber Suche, Filter, Sortierung und Paginierung. SQLite wäre für Mehrbenutzer / Concurrent Uploads zu schwach.
- *JPA / Hibernate:* Kein handgeschriebenes SQL für CRUD, Filter über @Query abbildbar.
- *Dateien auf Filesystem statt DB:* BLOBs blähen DB auf, Filesystem ist schneller für Download und einfacher zu sichern.
- *Wahlmodul W3 – Observability:* Spring Boot Actuator (health, metrics), strukturiertes Logging via Spring Boot. Schnell umsetzbar, hoher Nutzen für Betrieb.

## API – Kurzüberblick
Methode | Pfad | Status
GET | /api/documents?search=&category=&tag=&page=0&size=20&sort=createdAt,desc | 200
GET | /api/documents/{id} | 200 / 404
POST | /api/documents (multipart: data=JSON + file) | 201 / 400
PUT | /api/documents/{id} | 200 / 400 / 404
DELETE | /api/documents/{id} | 204 / 404
GET | /api/documents/{id}/download | 200 / 404
Fehlerformat einheitlich: `{"status":400,"errors":[{"field":"title","message":"..."}]}` oder `{"status":404,"message":"..."}`. Ungültige Eingaben führen nie zu 500.

Validierung: Titel 3–100 Pflicht, Beschreibung max. 2000, Kategorie Pflicht, Tags max. 10, Ablaufdatum in Zukunft, Datei PDF/PNG/JPG/DOCX/XLSX max. 10 MB.

## Features im Überblick

- *US1 – Dokument anlegen:* Titel, Beschreibung, Kategorie, Tags, Ablaufdatum mit Validierung
- *US2 – Datei anhängen:* PDF, PNG, JPG, DOCX, XLSX, max. 10 MB, mit verständlicher Fehlermeldung
- *US3 – Liste und Suche:* Suche in Titel/Beschreibung (Teiltreffer, case-insensitive), Filter nach Kategorie und Tag, Sortierung nach Erstellungsdatum und Titel, Paginierung 20 pro Seite
- *US4 – Detail, Bearbeiten, Löschen:* Detailansicht mit Download, Bearbeiten der Metadaten, Löschen mit Bestätigungsdialog
- *US5 – Saubere API-Konventionen:* REST, korrekte Statuscodes, einheitliches Fehlerformat, OpenAPI via Swagger

## KI-Einsatz

KI-Assistent (Chatbot) wurde für Boilerplate (Controller/Service/DTOs, Vue-Komponenten, Docker-Files) und Fehlersuche (z.B. Maven mainClass, Windows curl-Quoting) eingesetzt.
Vorgehen: Jede generierte Datei selbst gelesen, manuell getestet (curl / Swagger / Klick-Test im Browser: Anlegen → Suchen → Bearbeiten → Löschen → Download), Fehler im Log geprüft und selbst korrigiert. Keine Datei ungeprüft übernommen.

## Bekannte offene Punkte / Bei mehr Zeit

- Tags in der Document Entity. Mit ElementCollection wird es recht simpel angelegt und persistiert, hat aber keine Prüfung ob es bereits gleiche Tags gibt was dazu führt dass gleiche Tags da mehrwach erstellt werden. Besser wäre es eine eigene Tabelle anzulegen mit unique Tags und auf diese dann in der Document Tabelle verweisen.
- Category im Backend umgesetzt und im Frontend auch (an 3 Stellen) -> Sollte man aus dem Backend holen und damit die Daten nicht mehrfach halten
- Keine Authentifizierung / JWT (W2) – bewusst nicht umgesetzt
- Keine E2E-Tests (W4) – nur manuelle Tests
- CI Script könnte sicherlich verbessert werden um das Backend beim Security nicht erneut zu bauen und stattdessen das Artifact zu benutzen
- Code Formatierung / Prettier wurden nicht umgesetzt
- Wenig Zeit gehabt um all das sauber zu testen

## Projektstruktur
miniarchiv/
├── backend/                 # Spring Boot 3.3, Java 21, Maven
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/com/miniarchiv/
│       ├── controller/      # REST-Controller
│       ├── service/         # Business-Logik + Datei-Handling
│       ├── repository/      # JPA Repository
│       ├── model/           # Entity + Enum
│       ├── dto/             # Request / Response DTOs
│       └── exception/       # GlobalExceptionHandler
├── frontend/                # Vue 3 + Vite + TypeScript
│   ├── Dockerfile
│   ├── nginx.conf
│   └── src/
│       ├── views/           # Dashboard, Create, Details
│       ├── router/
│       └── api.ts
├── docker-compose.yml
└── README.md