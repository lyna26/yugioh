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
│   ├── public/
│   ├── package.json
│   └── vite.config.js        # Dev proxy: /api -> http://localhost:8080
├── src/main/java/            # Spring Boot application
├── src/main/resources/
│   └── application.yml       # Database and JWT configuration
├── pom.xml                   # Builds the frontend and embeds it in the jar
└── mvnw / mvnw.cmd
```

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
| `GET /api/decks` | List the current user's decks |
| `POST /api/decks` | Create a deck |
| `GET /api/decks/{id}` | Get a deck |
| `PATCH /api/decks/{id}` | Rename a deck |
| `DELETE /api/decks/{id}` | Delete a deck |
| `POST /api/deckbuilder/addCard` | Add a card to a deck section |
| `POST /api/deckbuilder/removeCard` | Remove a card from a deck |
| `GET /api/cardSearcher?cardName=...` | Search cards by name |

All routes except `/api/auth/**` require a bearer access token.

## Configuration

- API base URL: the frontend uses relative URLs in production, so no
  configuration is needed when served by Spring Boot. For a separate frontend
  deployment, set `VITE_API_URL` at build time.
- Database and JWT settings: `src/main/resources/application.yml`.
