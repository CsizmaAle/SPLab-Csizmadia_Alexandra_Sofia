# Cyber Awareness Hub

Spring Boot app that shows MITRE ATT&CK as a tree and brings in cybersecurity news.

- **Main:** [`ProjApplication.java`](src/main/java/com/example/proj/ProjApplication.java)
- **Command:** [`commands`](src/main/java/com/example/proj/commands)
- **Adapter:** [`mitre`](src/main/java/com/example/proj/mitre), [`news/RssNewsSource.java`](src/main/java/com/example/proj/news/RssNewsSource.java)
- **Strategy + Composite:** [`tree`](src/main/java/com/example/proj/tree)
- **Visitor:** [`summary`](src/main/java/com/example/proj/summary)
- **Chain of Responsibility:** [`news`](src/main/java/com/example/proj/news)
- **Proxy:** [`content`](src/main/java/com/example/proj/content)
- **Observer (+ SSE):** [`observers`](src/main/java/com/example/proj/observers)


### Run code

```bash
cd proj
./mvnw spring-boot:run
```

The app starts on `http://localhost:8081`. Stop it with `Ctrl + C`.

First press **Importa MITRE** to fill the database: news fetched before the import finishes gets no suggestions. News is fetched every 30 minutes or with **Adu stiri acum**.


### Endpoints

| Method | URL | Description |
|---|---|---|
| POST | `/import/mitre` | starts the MITRE import, returns a `requestId` |
| GET | `/requests/{id}` | status of an import or news fetch |
| GET | `/tree/{view}` | tree roots (`groups` or `tactics`) |
| GET | `/tree/{view}/{nodeId}/children` | children of a node |
| GET | `/nodes/{id}` | one node |
| GET | `/nodes/{id}/summary` | summary of a node |
| GET | `/nodes/{id}/content` | full text of a news item |
| POST | `/nodes` | adds a group or tactic |
| POST | `/nodes/{parentId}/children` | adds a node under another one |
| DELETE | `/nodes/{id}` | deletes one of your nodes |
| GET | `/search?q=...` | search |
| POST | `/news/fetch` | fetches news now |
| GET | `/news` | latest 50 news items |
| POST | `/news/{id}/save/{parentId}` | saves a news item under a node |
| GET | `/news/stream` | new news items, live (SSE) |


### Database

The data is kept in PostgreSQL on another machine ([Supabase](https://supabase.com)). The address is read from `db.properties`, which is not in git:

```bash
cp db.properties.example db.properties
```

Fill it in with the values from Supabase: **Connect → Session pooler**. The tables are created at the first start.

Without `db.properties` the app uses a local H2 database, saved in `~/h2db/cyberhub`.
The startup log shows which one is used: `jdbc:postgresql` or `jdbc:h2`.

Free Supabase projects are paused after about 7 days without activity. Resume the project from the dashboard before starting the app.


### Tests

| Type | What it checks | Command | Tests |
|---|---|---|---|
| All | everything below | `./mvnw test` | 115 |
| Unit | one class at a time, without Spring or a database | `./mvnw test -Dgroups=unit` | 47 |
| Integration | repositories, import and controllers, with Spring and a database | `./mvnw test -DexcludedGroups=unit,regresie,validare` | 51 |
| Regression | the API answers the same after the database was moved | `./mvnw test -Dgroups=regresie` | 9 |
| Validation | the app does what [`idee_proiect.txt`](idee_proiect.txt) asks, through the API, like a user | `./mvnw test -Dgroups=validare` | 8 |

By default the tests use an in-memory H2 database, so they never touch the real data. To run them all on PostgreSQL:

```bash
cp db.properties.example db-test.properties   # fill it in, same as db.properties
SPRING_PROFILES_ACTIVE=postgres ./mvnw test
```

They only write to the `test`, `http` and `validare` schemas; the real data is in `public`.
