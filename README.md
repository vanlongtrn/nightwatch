# NightWatch

Synchrones Filme-Schauen als Web-Anwendung. Mehrere Nutzer schauen denselben Film
gleichzeitig und synchron – der Host steuert Play, Pause und Vorspulen, alle Gäste
sehen in Echtzeit dasselbe Bild. Dazu gibt es private Filmabende mit Einladungssystem
und einen Live-Chat.

NightWatch ist die WASP1-Erweiterung des WD-Praktikumsprojekts „MovieNight“: aus einer
server-gerenderten App mit HTTP-Sessions wurde eine Single-Page-App mit stateless
JWT-Auth, Echtzeit-Synchronisation über WebSockets und selbst-gehostetem Video über
PeerTube.

## Features

- **Synchrone WatchParty** – Play / Pause / Seek werden in Echtzeit an alle Teilnehmer verteilt (STOMP über WebSocket)
- **Private Filmabende** mit Einladungssystem (Beitrittsanfragen, die der Host annimmt oder ablehnt)
- **Echtzeit-Chat** pro Filmabend
- **Stateless Authentifizierung** über JWT mit Rollen (USER / ADMIN)
- **PeerTube-Integration** für Video-Hosting und HLS-Streaming
- **Admin-Bereich** mit vollem Zugriff auf alle Nutzer und Filmabende

## Tech Stack

| Bereich | Technologie |
|---------|-------------|
| Backend | Kotlin · Spring Boot 4 · Spring Security · JPA/Hibernate · Spring WebSocket (STOMP) |
| Frontend | React 19 · TypeScript · Vite · hls.js |
| Datenbank | PostgreSQL (Verwaltung über pgAdmin) |
| Video | PeerTube (HLS-Streaming, OAuth2-API) |
| Infrastruktur | Docker Compose · nginx (Reverse Proxy) · Swagger / OpenAPI |

## Voraussetzungen

- **Docker** und **Docker Compose** (für den Schnellstart die einzige Voraussetzung)
- Für lokale Entwicklung zusätzlich: **JDK 17** und **Node.js 22+**

## Schnellstart (Docker)

Die komplette Umgebung – Backend, Frontend, Datenbank, pgAdmin und PeerTube – startet
mit einem einzigen Befehl aus dem Projektverzeichnis:

```bash
docker compose up -d --build
```

Beim ersten Start lädt Docker die Images und baut Backend und Frontend – das kann
einige Minuten dauern. Danach sind die Dienste unter folgenden Adressen erreichbar:

| Dienst | URL | Beschreibung |
|--------|-----|--------------|
| **Frontend** | http://localhost:8080 | die eigentliche App |
| Backend API | http://localhost:10069 | REST-API + WebSocket |
| Swagger UI | http://localhost:10069/swagger-ui | interaktive API-Doku |
| PeerTube | http://localhost:9000 | Video-Plattform |
| pgAdmin | http://localhost:5050 | Datenbank-Verwaltung |

Stoppen lässt sich alles mit:

```bash
docker compose down
```

### Erster Login

Beim Start wird automatisch ein Admin-Konto angelegt:

- **Benutzer:** `admin@vanlong.de`
- **Passwort:** `12345`

Normale Nutzer registrieren sich selbst über die Registrierungsseite. Das Admin-Konto
hat Zugriff auf alle Nutzer und darf fremde Filmabende bearbeiten und löschen.

> Hinweis: Damit in der WatchParty Videos erscheinen, müssen in der PeerTube-Instanz
> (http://localhost:9000) zunächst Videos hochgeladen werden.

## Konfiguration (.env)

Die Zugangsdaten und Ports werden über Umgebungsvariablen gesetzt. Im Projekt liegt
dafür eine `.env` im Wurzelverzeichnis (für Datenbank, pgAdmin und die PeerTube-Anbindung
des Backends) sowie eine eigene `.env` im Ordner `peertube/` für die PeerTube-Instanz
selbst.

Die wichtigsten Variablen der Wurzel-`.env`:

```
POSTGRES_DB, POSTGRES_USER, POSTGRES_PW     # Datenbank
PGADMIN_MAIL, PGADMIN_PW                     # pgAdmin-Login
PEERTUBE_URL, PEERTUBE_USERNAME, PEERTUBE_PASSWORD  # Backend-Zugang zu PeerTube
```

## Lokale Entwicklung

Für die Entwicklung ohne vollständigen Docker-Build lassen sich Backend und Frontend
einzeln starten. Datenbank und PeerTube können dabei weiter aus Docker laufen:

```bash
docker compose up -d postgres peertube
```

**Backend** (Port 10069):

```bash
./gradlew bootRun
```

**Frontend** (Vite-Dev-Server auf Port 5173, mit Hot Reload):

```bash
cd frontend
npm install
npm run dev
```

Der Dev-Server leitet `/api` und `/ws` automatisch an das Backend auf Port 10069
weiter. Die App ist dann unter http://localhost:5173 erreichbar.

## Projektstruktur

```
.
├── src/main/kotlin/de/thk/gm/wd/movienight/
│   ├── auth          # Registrierung & Login (JWT)
│   ├── config        # Security, JWT-Filter, STOMP, Swagger
│   ├── user          # Nutzer & Admin
│   ├── movienight    # Filmabende (Kern-Entity)
│   ├── joinrequest   # Beitrittsanfragen zu privaten Abenden
│   ├── chat          # Echtzeit-Chat
│   ├── watchparty    # Synchronisation & Presence (STOMP)
│   ├── peertube      # Anbindung an die PeerTube-API
│   └── push          # gezielte Benachrichtigungen
├── frontend/         # React-SPA (Vite)
├── peertube/         # PeerTube-Setup (eigene docker-compose + .env)
├── postgres/         # PostgreSQL & pgAdmin
├── webapp/           # Backend-Service für Docker Compose
└── docker-compose.yml
```

## Architektur in Kürze

Der Browser lädt die React-SPA von nginx, der zugleich als Reverse Proxy `/api` und
`/ws` an das Spring-Boot-Backend weiterreicht. Das Backend authentifiziert über ein
JWT (dasselbe Token für REST und WebSocket), persistiert in PostgreSQL und holt
Video-Metadaten von PeerTube. Die Videodaten selbst streamt der Browser als HLS
direkt von PeerTube – nicht über das Backend.
