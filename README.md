# Video Game Tracker API — PL/SQL, Spring Boot & Docker Demo

This app is just a quick test to try PL/SQL, Spring Boot and Docker for the first time. I also had to research most things and a lot of improvements can be done.
The main goal was to test Oracle-specific database features (stored procedures, functions, triggers, and `LISTAGG`), build a basic REST API with Spring Boot and containerize the entire environment so anyone can run it locally with a single command.

---

## How to Run

1. Make sure **Docker** (and Docker Compose) is installed and running.
2. Clone the repository and start the containers from the project root: "docker compose up -d"
3. Wait a few seconds until Oracle finishes initializing the schema and seed data (`init-scripts/`), then test the endpoints in your browser.

---

## Spring Boot REST API

This is a minimal REST API adapted from an earlier personal idea (a video game backlog & progress tracker) to practice Spring Boot.

### Available Endpoints
* **`GET http://localhost:8080/api/games/catalog`**  
  Lists all available games in the master catalog along with their supported platforms (using `LISTAGG`).
* **`GET http://localhost:8080/api/games/user/1`**  
  Retrieves game list for user `1` (`Player1`), dynamically calculating the cost per hour played using a PL/SQL function.
* **`GET http://localhost:8080/api/games/user/1/add-hours?gameId=1&hours=10`**  
  Adds `10` played hours to game `1` (*Monster Hunter World*) for user `1` by invoking a PL/SQL stored procedure.  
  *(Note: This should be a `@PatchMapping`, but `@GetMapping` was used here to allow quick testing directly from the browser).*

---

## Oracle Database & PL/SQL

I used DBeaver to create and test SQL and PL/SQL code because it would facilitate to execute the scripts more easly. This program can conect to diferents database types unlike pgAdmin that only allows to connect to PostgreSQL as I used in my last job.

The database has APP_Users, Platforms, Games_Catalog, Games_Platforms y Games_User. I separated the games of the user and the catalog for scalability reasons and to not duplicate data.
Database can be improved, for example, using another table for Platforms instead of having the column inside the Games_Catalog table. I didn't do it because I wanted something fast. UPDATE: Lastly I did it to test things like "listagg".

### Database Schema
The schema is normalized into **5 tables** to avoid data duplication and support future scalability:
* **`APP_USERS`**: Registered users.
* **`GAMES_CATALOG`**: Master catalog containing static game metadata (title, cover URL, retail price, estimated completion hours).
* **`PLATFORMS` & `GAME_PLATFORMS`**: Many-to-many (`N:M`) relationship linking games to multiple platforms.
* **`GAMES_USER`**: Tracks each user's personal progress, hours played, price paid, status, and rating.

> **Design Note:** Initially, platforms were stored as a single column inside `GAMES_CATALOG` to keep the prototype simple. However, I refactored it into a proper `N:M` relationship (`PLATFORMS` + `GAME_PLATFORMS`) to enforce referential integrity and practice Oracle's **`LISTAGG`** function.

### PL/SQL Objects Included
* **Stored Procedure (`ADD_PLAYED_HOURS`)**: Validates session hours (`> 0`), updates total played hours using `RETURNING ... INTO` to avoid an extra `SELECT`, and handles custom exceptions (`RAISE_APPLICATION_ERROR`).
* **Function (`GET_COST_PER_HOUR`)**: Calculates the cost-per-hour ratio directly inside SQL queries, falling back to the catalog's retail price via `NVL` if no custom price was recorded.
* **Trigger (`TRG_GAMES_USER_MODIFIED_DATE`)**: Automatically updates `MODIFIED_DATE` (`SYSDATE`) before any row update in `GAMES_USER`.
