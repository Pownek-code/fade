# Architecture of the plain Java server

This document describes the program `apps/api-plain`: what it is, which parts it has, and how one request moves through those parts. [ADR 0006](adr/0006-plain-java-api-first.md) explains why we build it. The issues #49 to #58 (milestone "P — Plain Java API") build it, one stage at a time.

## 1. What the program is

The program is an HTTP server written with the JDK only. It holds port 8081, accepts TCP connections, reads HTTP requests, runs the code for each path, and writes HTTP responses that contain JSON. From stage 7, it stores its data in PostgreSQL.

The program is the server. Any program that connects to port 8081 and sends HTTP is a client: `curl`, `nc`, the browser, and later the web app. The program does not send HTML pages. A page for the browser and the nginx part (static files, reverse proxy) come later, as their own stages.

The program obeys the same contract as the future Spring API: the same paths, the same JSON, the same status codes, and the same database table. Thus, a client cannot see which of the two servers answers.

## 2. The big picture

```
   clients                      the plain server                     database
 ┌──────────┐                ┌─────────────────────┐              ┌────────────┐
 │ curl     │                │                     │              │            │
 │ nc       │ ──── TCP ────▶ │  apps/api-plain     │ ──── TCP ──▶ │ PostgreSQL │
 │ browser  │   port 8081    │  (one Java process) │   port 5432  │ (Docker)   │
 └──────────┘   HTTP + JSON  └─────────────────────┘   JDBC       └────────────┘
```

There are two connections in this picture. In the first connection, the clients connect to the plain server, so the plain server is the server. In the second connection, the plain server connects to PostgreSQL, so the plain server is the client. One program has both roles.

| Program | Port | Role |
|---|---|---|
| `apps/api-plain` | 8081 | Server for the clients, client of PostgreSQL |
| PostgreSQL | 5432 | Server for the plain API |
| `apps/api` (Spring) | 8080 | Not used in this track. It stays on `main` as a small skeleton. |

## 3. The layers inside the server

The server has layers. Each layer does one job and talks only to the layer directly below it. A request goes down through the layers, and the response comes back up through the same layers. The number at the right of each part is the issue that builds it.

```
  client: bytes in  |                          ^  bytes out to the client
                    v                          |
+------------------------------------------------------------------------+
| server    Listener: holds port 8081, accepts each connection     #49   |
|           ConnectionHandler: one worker thread for each socket   #51   |
|------------------------------------------------------------------------|
| http      HttpParser: bytes -> Request                           #50   |
|           HttpWriter: Response -> bytes                          #50   |
|------------------------------------------------------------------------|
| routing   Router: (method, path) -> Handler; 404, 405, 500       #52   |
|------------------------------------------------------------------------|
| waitlist  WaitlistHandler: Request -> Response (uses json)       #54   |
| json      JsonReader, JsonWriter                                 #53   |
|           WaitlistService: rules and validation                  #54   |
|           WaitlistRepository: interface for the storage          #54   |
|------------------------------------------------------------------------|
| db        JdbcWaitlistRepository: SQL with JDBC                  #55   |
|           ConnectionPool: open connections, lent and returned    #56   |
|           MigrationRunner: creates the tables at start           #55   |
+------------------------------------------------------------------------+
                    |                          ^
                    v                          |
                       PostgreSQL (port 5432)
```

Two more parts sit next to the layers and touch all of them. `Main` with `Config` (#57) reads the configuration, creates each object, and connects the objects together. The operations part (#58) adds the health check, the request log and the graceful shutdown.

### Why the layers are separate

Each layer knows as little as possible about the other layers. The `http` layer knows how to read and write HTTP, but it does not know that a waitlist exists. The `WaitlistService` knows the rules of the waitlist, but it does not know HTTP, so it never sees a status code or a header. The service also does not know SQL. It knows only the `WaitlistRepository` interface.

This separation gives three advantages. First, you can test each layer alone: you test the parser with a string of bytes, the router with a `Request` object, and the service with an in-memory repository, with no network and no database. Second, you can replace one layer and keep the others: stage 7 replaces the in-memory storage with PostgreSQL, and the service does not change. Third, each layer maps to exactly one Spring piece, so the comparison later is clear.

The cost is more classes and more files for a small program. We accept this cost, because the purpose of this program is to show each part.

## 4. The life of one request

This is the path of `POST /api/waitlist` with the body `{"email":"Ana@Example.com"}`, after all ten stages:

1. The client connects to port 8081. The operating system completes the TCP handshake and puts the connection in a queue.
2. The `Listener` thread calls `accept()`. It gets a `Socket` for this client and gives the socket to a worker thread from the pool.
3. The worker sets a read timeout on the socket, so that a slow client cannot hold the thread for ever.
4. The `HttpParser` reads the request line and the headers up to the empty line. It reads exactly `Content-Length` bytes of body. It makes a `Request` object. Bytes that are not valid HTTP give `400 Bad Request`.
5. The `Router` looks up the pair (`POST`, `/api/waitlist`) in its table and finds the `WaitlistHandler`.
6. The `WaitlistHandler` gives the body to the `JsonReader` and gets the email.
7. The `WaitlistService` trims the email, makes it lower case (`ana@example.com`), and validates it. An email that is not valid gives `400` with Problem Details.
8. The `JdbcWaitlistRepository` borrows a connection from the `ConnectionPool`, runs an `INSERT` with a `PreparedStatement`, computes the position, and gives the connection back to the pool.
9. The service returns the position and tells the handler whether the email is new. The handler makes a `Response`: `201 Created` for a new email or `200 OK` for a known one, with the body that the `JsonWriter` makes, for example `{"position":42}`.
10. The `HttpWriter` writes the status line, the headers (`Content-Type`, `Content-Length`, `Connection: close`) and the body into the socket.
11. The worker closes the socket, writes one log line (method, path, status, duration), and goes back to the pool.

At stage 1, only steps 1, 2 and 11 exist. Each stage adds its steps.

## 5. Threads

The server uses two kinds of thread.

One listener thread does only one thing: it calls `accept()` in a loop. It never reads a request, so a slow client cannot stop new connections.

A pool of worker threads does all the other work for each connection. A pool has a fixed number of threads, for example 16. When all the workers are busy, new connections wait in a queue. The pool gives a limit, so that 10 000 clients cannot make 10 000 threads and use all the memory.

Stage 1 has no pool. The listener thread itself handles each connection, one at a time. This is simple, and it shows the problem clearly: while one client is slow, all the other clients wait. Stage 3 (#51) fixes the problem. It first uses one new thread for each connection, then a fixed pool, and then compares both with the virtual threads of Java 21.

Data that many workers use at the same time must be safe for threads. In this program, that is the in-memory waitlist (#54) and the connection pool (#56).

## 6. Errors

Each error has exactly one place where it becomes a status code.

| Problem | Where it is found | Response |
|---|---|---|
| The bytes are not valid HTTP | `HttpParser` | `400 Bad Request` |
| No route has this path | `Router` | `404 Not Found` |
| The path exists, but not with this method | `Router` | `405 Method Not Allowed`, with an `Allow` header |
| The data is not valid (for example, a bad email) | `WaitlistService` | `400`, Problem Details (RFC 9457) |
| An unexpected exception in a handler | `Router` | `500 Internal Server Error`. The error is logged, and the server continues. |
| The database does not answer | `/health` | `503`, with `{"status":"DOWN"}` |

An error in one request must never stop the server. It ends only that request.

## 7. Packages and files

The code uses one package for each part, under `com.fade.plain`. The parts of the server itself (`server`, `http`, `routing`, `json`, `db`) are general tools: they know nothing about the waitlist. The waitlist is a feature, so all its classes stay together in one package. When Fade gets more features later, each feature gets its own package, and the tools stay shared.

```
apps/api-plain/
├── build.gradle.kts            Gradle with the `application` plugin, JDK 21
├── settings.gradle.kts
├── gradlew, gradle/            the Gradle wrapper
└── src/
    ├── main/
    │   ├── java/com/fade/plain/
    │   │   ├── Main.java       start, configuration, wiring of all objects   #49, #57
    │   │   ├── server/         Listener, ConnectionHandler                    #49, #51
    │   │   ├── http/           Request, Response, Status, HttpParser,
    │   │   │                   HttpWriter, ProblemDetails                     #50, #54
    │   │   ├── routing/        Router, Handler                                #52
    │   │   ├── json/           JsonWriter, JsonReader                         #53
    │   │   ├── waitlist/       WaitlistHandler, WaitlistService,
    │   │   │                   WaitlistRepository, InMemoryWaitlistRepository,
    │   │   │                   JdbcWaitlistRepository                         #54, #55
    │   │   ├── db/             ConnectionPool, MigrationRunner                #55, #56
    │   │   ├── config/         Config                                         #57
    │   │   └── ops/            HealthHandler, RequestLog, shutdown hook       #58
    │   └── resources/db/migration/
    │       └── V1__create_waitlist_entry.sql                                   #55
    └── test/java/com/fade/plain/  the same packages, one test class for each part
```

These names are a plan, not a law. If a stage shows that a different split is better, change the plan and update this document in the same PR.

## 8. What each part replaces in Spring

| Part of the plain server | Stage | Spring piece that does the same job |
|---|---|---|
| `Listener` | #49 | Tomcat connector |
| `HttpParser`, `HttpWriter`, `Request`, `Response` | #50 | Tomcat HTTP processing, `HttpServletRequest`, `HttpServletResponse` |
| `ConnectionHandler` and the worker pool | #51 | Tomcat worker pool (200 threads), `spring.threads.virtual.enabled` |
| `Router`, `Handler` | #52 | `DispatcherServlet`, `@RestController`, `@GetMapping` |
| `JsonReader`, `JsonWriter` | #53 | Jackson, message converters, `@RequestBody` |
| `WaitlistService` validation, `ProblemDetails` | #54 | `@Valid`, Bean Validation, `ResponseEntityExceptionHandler` |
| `JdbcWaitlistRepository`, `MigrationRunner` | #55 | Spring Data JPA, Hibernate, Flyway |
| `ConnectionPool` | #56 | HikariCP |
| `Config`, the wiring in `Main` | #57 | `Environment`, `@ConfigurationProperties`, the application context |
| `HealthHandler`, `RequestLog`, shutdown hook | #58 | Actuator, graceful shutdown in Spring Boot |

## 9. Tests

Each layer has unit tests that use no network: the parser gets a string of bytes, the router gets a `Request` object, and the service gets an in-memory repository. A few end-to-end tests start the real server on a free port, connect with a real socket, and check the bytes of the response. From stage 7, the tests for the database use a real PostgreSQL through Testcontainers.

## 10. What is not in this program

This program does not go to the internet. It does not have TLS (HTTPS), keep-alive, chunked bodies, HTTP/2, HTML pages, static files, or a reverse proxy. Each of these is a possible later stage. A plain proxy in the style of nginx can come after #58, as a second program that stands in front of this one.
