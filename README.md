# Yu-Gi-Oh Deck Builder

Full-stack Yu-Gi-Oh deck builder: a Spring Boot backend and a React (Vite) frontend
in a single repository and a single deployable jar.

## Stack

- **Backend**: Java 21, Spring Boot 3.5, Spring Security, Spring Data JPA, SQL Server
- **Frontend**: React 19, React Router, Vite
- **Build**: Maven Wrapper (`mvnw`) + npm

## Project structure

```
yugioh/
├── frontend/                 # React application (imported with its Git history)
│   ├── src/
│   │   ├── app/              # Application shell and routes
│   │   ├── features/         # Feature modules: auth, cards, decks, home
│   │   └── shared/           # API client and shared styles
│   ├── public/
│   ├── package.json
│   ├── jsconfig.json         # `@` -> `frontend/src` alias for editors
│   └── vite.config.js        # Dev proxy: /api -> http://localhost:8080
├── src/main/java/com/example/yugioh/
│   ├── domain/               # Entities, value objects, rules, domain exceptions
│   ├── application/          # Use cases, services and ports
│   │   ├── port/in/          # Inbound ports (use case interfaces)
│   │   ├── port/out/         # Outbound ports (repository/gateway interfaces)
│   │   └── service/          # Application services implementing inbound ports
│   └── infrastructure/       # Adapters around the domain
│       ├── in/               # REST controllers, batch jobs, security filter
│       ├── out/              # JPA persistence, security adapters, YGOPRO client
│       └── config/           # Spring configuration and properties
├── src/main/resources/
│   └── application.yml       # Database and JWT configuration
├── pom.xml                   # Builds the frontend and embeds it in the jar
└── mvnw / mvnw.cmd
```

## Architecture

**Backend: hexagonal architecture.** Dependencies point inward: `infrastructure`
depends on `application`, which depends on `domain`. The domain has no framework
or persistence dependency. Application services implement inbound ports
(`application/port/in`) and use outbound ports (`application/port/out`), which
are implemented by infrastructure adapters. JPA entities and repositories live
in `infrastructure/out/persistence`, never in the domain or application layers.

**Frontend: feature-based architecture.** Code is grouped by business feature
(`features/auth`, `features/cards`, `features/decks`, `features/home`) rather
than by technical type. Each feature owns its components and styles, while
cross-feature code (HTTP client, shared styles) lives in `shared/`. The `@` alias
maps to `frontend/src`, so imports stay stable when files move inside a feature.


## Prerequisites

- JDK 21 or newer (`JAVA_HOME` set)
- Node.js 20 or newer with npm
- A SQL Server database matching `src/main/resources/application.yml`

## Build and run (single jar)

The Maven build runs `npm ci` and `npm run build` in `frontend/`, then copies
`frontend/dist` into the jar's static resources. The final jar serves both the
REST API and the React UI.

```powershell
# Windows
.\mvnw.cmd package
java -jar target\yugioh-1.0-SNAPSHOT.jar
```

```bash
# Linux / macOS
./mvnw package
java -jar target/yugioh-1.0-SNAPSHOT.jar
```

Open <http://localhost:8080>.

## Development

Run the backend and the Vite dev server side by side. Vite proxies `/api`
requests to the backend on port 8080.

```powershell
# Terminal 1 - backend
.\mvnw.cmd spring-boot:run

# Terminal 2 - frontend
cd frontend
npm ci
npm run dev
```

Open <http://localhost:5173>.

## Tests

```powershell
.\mvnw.cmd test
```

## API routes

| Route | Description |
| --- | --- |
| `POST /api/auth/login` | Sign in |
| `POST /api/auth/register` | Create an account |
| `POST /api/auth/logout` | Sign out |
| `POST /api/profile/images/{type}` | Upload an avatar, playmate or sleeves image |
| `GET /api/decks` | List the current user's decks |
| `POST /api/decks` | Create a deck |
| `GET /api/decks/{id}` | Get a deck |
| `PATCH /api/decks/{id}` | Rename a deck |
| `DELETE /api/decks/{id}` | Delete a deck |
| `POST /api/deckbuilder/addCard` | Add a card to a deck section |
| `POST /api/deckbuilder/removeCard` | Remove a card from a deck |
| `POST /api/deckbuilder/shuffle` | Shuffle all cards in the deck sections |
| `POST /api/deckbuilder/sort` | Sort the cards of each deck section by name |
| `POST /api/deckbuilder/clear` | Empty all deck sections |
| `POST /api/deckbuilder/save` | Save the deck |
| `GET /api/cardSearcher?cardName=...` | Search cards by name |

All routes except `/api/auth/**` require a bearer access token.

## Configuration

- API base URL: the frontend uses relative URLs in production, so no
  configuration is needed when served by Spring Boot. For a separate frontend
  deployment, set `VITE_API_URL` at build time.
- Database and JWT settings: `src/main/resources/application.yml`.
- Profile image storage: files are saved under `yugioh.storage.profile-images-dir`
  (`uploads/profile-images` by default) and served from `/uploads/profile-images/**`.
