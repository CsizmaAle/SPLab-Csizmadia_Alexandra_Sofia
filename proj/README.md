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

First press **Importa MITRE** to fill the database. News is fetched every 30 minutes or with **Adu stiri acum**.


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


### H2 database

The data is saved in `~/h2db/cyberhub`.

H2 console: `http://localhost:8081/h2-console`


