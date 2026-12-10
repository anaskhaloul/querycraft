# QueryCraft

**Learn SQL by doing.** QueryCraft is an interactive SQL learning studio with a sequenced path of practical challenges, a browser-based query editor and a realistic fictional company dataset. Write a query, inspect the result, and get a clear signal when your result solves the exercise.

## Why this project

QueryCraft demonstrates Java backend engineering around a useful learning workflow: a Spring REST API, safe SQL parsing, a restricted database account, deterministic sample data, challenge validation, and a responsive web interface. It runs as a single Docker service; no separate database container or frontend build is needed.

## Highlights

- Nine guided challenges cover filtering, sorting, joins, aggregation, self joins, subqueries and window functions.
- Run SQL with Ctrl+Enter, inspect returned rows and copy results as tab-separated text.
- Compare query output with each challenge's expected result; solved lessons persist in the current browser.
- Explore a schema drawer that explains columns, keys and table relationships.
- Execute queries through a dedicated H2 user granted `SELECT` only. The API accepts one parsed `SELECT`, applies a three-second timeout and returns at most 100 rows.
- Use fictional sample data for 12 employees, 5 departments, 5 projects and 18 project assignments.

## Technology

| Layer | Tools |
|---|---|
| Backend | Java 8, Spring Boot 2.7, Spring Web, Spring JDBC, Bean Validation |
| SQL safety | JSqlParser, restricted H2 read-only user |
| Database | H2 in-memory sample database |
| Frontend | HTML, CSS, vanilla JavaScript, Fetch API |
| Local environment | Docker Compose |

## Run locally

Requirements: Docker Desktop with Compose enabled.

```bash
docker compose up --build
```

Open **http://localhost:8082**. QueryCraft uses port 8082 so it can run beside NexusDesk (8080) and PulseTrack (8081). The sample dataset is initialized in memory at startup; restarting the app restores the original fictional data. The Compose port is bound to localhost only. To stop it, press **Ctrl+C** in the terminal.

## Learning path

| # | Challenge | Concepts |
|---|---|---|
| 01 | Meet the team | `SELECT`, `ORDER BY` |
| 02 | Find senior earners | `WHERE`, comparisons, sorting |
| 03 | Put names to teams | `INNER JOIN`, aliases |
| 04 | A team snapshot | `COUNT`, `AVG`, `GROUP BY` |
| 05 | Where the hours go | Three-table joins |
| 06 | Departments with momentum | `HAVING` |
| 07 | Build the reporting map | Self join |
| 08 | Above the company average | Scalar subqueries |
| 09 | Rank pay within each team | `ROW_NUMBER`, `PARTITION BY` |

## API

| Method | Route | Purpose |
|---|---|---|
| `GET` | `/api/challenges` | Return challenge instructions and starter queries |
| `POST` | `/api/query` | Validate and run one read-only SQL query; optionally check challenge results |

Example request:

```json
{
  "challengeId": "select-starter",
  "sql": "SELECT first_name, last_name, job_title, salary FROM employees ORDER BY salary DESC"
}
```

Successful queries return columns, rows, elapsed time, and a challenge result. Invalid SQL returns a short explanation. The server rejects multi-statement input and non-`SELECT` statements before execution; the database user also has only `SELECT` grants on the sample tables.

## Architecture

```text
Browser editor → POST /api/query → JSqlParser read-only check → H2 query_reader
                         │                                      └─ SELECT grants only
                         └→ expected-result comparison per challenge
```

## Scope

This local portfolio demo has no accounts or shared progress sync. Challenge completion is stored only in browser local storage. The sample company and records are fictional. It is intended for learning SQL and demonstrating backend/frontend integration, not as a multi-tenant hosted SQL service.
