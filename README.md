# RecipeVault

RecipeVault is a full-stack recipe manager. Users can create, edit and organize recipes with ingredients, steps, tags and images, and choose whether each recipe is public or private.

- **Backend:** Spring Boot 4 (Java 25), Spring Security with JWT auth, Spring Data JPA, PostgreSQL, MapStruct
- **Frontend:** React 19, TypeScript, Vite, Tailwind CSS, shadcn/ui, TanStack Query

## Project structure

```
RecipeVaultJava/
├── Backend/RecipeVault/        Spring Boot REST API (port 8080)
│   ├── docker-compose.yml      PostgreSQL + Adminer for local development
│   └── src/main/resources/application.properties
└── FrontEnd/TheRecipeVault/    React + Vite app (port 5173)
```

## Prerequisites

Install these before you start:

| Tool | Version | Used for |
| --- | --- | --- |
| [JDK](https://adoptium.net/) | 25 | Building and running the backend |
| [Node.js](https://nodejs.org/) | 20.19+ or 22.12+ (required by Vite 8) | Running the frontend |
| [Docker Desktop](https://www.docker.com/products/docker-desktop/) | Any recent version | Running PostgreSQL locally, and the integration tests |
| Git | Any | Cloning the repo |

You do **not** need to install Maven. The project includes the Maven wrapper (`mvnw` / `mvnw.cmd`).

## Getting started

### 1. Clone the repository

```bash
git clone https://github.com/KEBrown5/RecipeVaultJava.git
cd RecipeVaultJava
```

### 2. Start the database

Make sure Docker Desktop is running, then:

```bash
cd Backend/RecipeVault
docker compose up -d
```

This starts two containers:

- **PostgreSQL** on `localhost:5432` (user `postgres`, password `changemeinprod!`, database `postgres`)
- **Adminer**, a web UI for browsing the database, at <http://localhost:8888>. To log in, choose system *PostgreSQL*, server `db`, user `postgres`, and the password above.

These credentials match `src/main/resources/application.properties`, so no extra configuration is needed for local development.

### 3. Run the backend

From `Backend/RecipeVault`:

```bash
# macOS / Linux
./mvnw spring-boot:run

# Windows (PowerShell or cmd)
mvnw.cmd spring-boot:run
```

The first run downloads Maven and all dependencies, so it can take a few minutes. The API starts on <http://localhost:8080>.

On startup:

- Hibernate creates or updates the database tables automatically (`spring.jpa.hibernate.ddl-auto=update`).
- The `Populater` class seeds sample data (ingredients, tags, recipes) and two test accounts. It only adds what is missing, so restarting does not create duplicates.
- Uploaded images are saved to `uploads/images/`, relative to the folder you start the backend from. This folder is git-ignored.

### 4. Run the frontend

In a second terminal:

```bash
cd FrontEnd/TheRecipeVault
npm install
npm run dev
```

Open <http://localhost:5173> in your browser.

The frontend calls the API at `http://localhost:8080` (set in `src/lib/api.ts`), and the backend only accepts requests from `http://localhost:5173` (`app.cors.allowed-origins`). If you change either port, update both.

### 5. Log in

Use one of the seeded accounts:

| Email | Password |
| --- | --- |
| `TestEmail@gmail.com` | `Password` |
| `OtherTester@gmail.com` | `Password` |

You can also create your own account from the Register page.

> **Note:** One seeded recipe points at an image called `seed-cookie.jpg`. Uploaded images are not committed to git, so that image will show as missing on a fresh clone. This is expected.

## Running the tests

The backend integration tests use [Testcontainers](https://testcontainers.com/), which starts a temporary PostgreSQL container. **Docker must be running.** You do not need to start `docker compose` first.

From `Backend/RecipeVault`:

```bash
./mvnw test        # macOS / Linux
mvnw.cmd test      # Windows
```

To lint the frontend, from `FrontEnd/TheRecipeVault`:

```bash
npm run lint
```

## Useful commands

| Command (run from) | What it does |
| --- | --- |
| `docker compose up -d` (`Backend/RecipeVault`) | Start PostgreSQL and Adminer |
| `docker compose down` (`Backend/RecipeVault`) | Stop the containers |
| `./mvnw spring-boot:run` (`Backend/RecipeVault`) | Run the API with hot reload (Spring DevTools) |
| `./mvnw clean package` (`Backend/RecipeVault`) | Build a runnable JAR into `target/` |
| `npm run dev` (`FrontEnd/TheRecipeVault`) | Start the Vite dev server |
| `npm run build` (`FrontEnd/TheRecipeVault`) | Type-check and build the frontend into `dist/` |

## Configuration

All backend settings are in `Backend/RecipeVault/src/main/resources/application.properties`:

| Property | Default | Purpose |
| --- | --- | --- |
| `spring.datasource.url` / `username` / `password` | Local Docker Postgres | Database connection |
| `jwt.secret` | Development key | Key used to sign login tokens |
| `jwt.expiration` | `3600000` (1 hour) | How long a login token is valid, in milliseconds |
| `app.image-dir` | `uploads/images` | Where uploaded images are stored |
| `spring.servlet.multipart.max-file-size` | `5MB` | Maximum image upload size |
| `app.cors.allowed-origins` | `http://localhost:5173` | Frontend URLs allowed to call the API |

> ⚠️ The database password and `jwt.secret` in this file are for **local development only**. Replace them, for example with environment variables, before deploying anywhere.
