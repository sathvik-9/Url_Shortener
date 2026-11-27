# URL Shortener

A Spring Boot REST API that maps long URLs to seven-character short codes and stores them in PostgreSQL. You can create, look up, update, and delete those mappings.

## Run locally

Install JDK 21 and Docker with Docker Compose. Use the included Maven Wrapper to build and run the application.

1. Start PostgreSQL from the project directory.

   ```sh
   docker compose up -d postgres
   ```

2. Start the application.

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   On macOS or Linux, run `./mvnw spring-boot:run`.

The API listens at `http://localhost:8081`. The Compose configuration creates the `url_shortener_db` database on port `5432`. Spring Boot reads the connection settings from `src/main/resources/application.properties`.

## React frontend

With Spring Boot running, use Node.js 20.19+ or 22.12+ and run these commands from the project directory.

```sh
cd frontend
npm install
npm run dev
```

Open the URL printed by Vite, normally `http://localhost:5173`. Vite forwards `/urls` requests to Spring Boot on port `8081`. Copied links use the frontend's address, so recipients need access to that frontend and its API. The frontend resolves each code through the API before opening the destination.

Run `npm run build` from `frontend` to generate `frontend/dist`. For production hosting, serve the build and route `/urls` on the same origin to Spring Boot.

## API

| Method | Path | Behavior | Success |
| --- | --- | --- | --- |
| `POST` | `/urls` | Create a mapping and generate a short code | `201 Created` |
| `GET` | `/urls` | List saved mappings | `200 OK` |
| `GET` | `/urls/{shortUrl}` | Look up a mapping by short code and return it as JSON | `200 OK` |
| `GET` | `/urls/{shortUrl}/stats` | Return the saved mapping, including its timestamps | `200 OK` |
| `PUT` | `/urls/{shortUrl}` | Change the destination while preserving the short code | `200 OK` |
| `DELETE` | `/urls/{id}` | Delete a mapping by numeric ID | `204 No Content` |
| `DELETE` | `/urls/short/{shortUrl}` | Delete a mapping by short code | `204 No Content` |

For `POST` and `PUT`, set `Content-Type: application/json` and send the destination in `url`.

```json
{
  "url": "https://example.com/articles/getting-started"
}
```

Read `shortUrl` from the `POST` response and use it in subsequent requests. For example, if the generated code is `aB3dE7x`, use `GET /urls/aB3dE7x` to retrieve the destination and `PUT /urls/aB3dE7x` to update it.
