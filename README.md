# dummy-api

A Spring Boot 3.3.5 REST playground split into two independently runnable modules:

| Module   | Type                    | Port | Purpose                                                                 |
|----------|-------------------------|------|-------------------------------------------------------------------------|
| `server` | Spring MVC + Reactor    | 8080 | Classic REST endpoints, reactive endpoints (`Mono`/`Flux`), error demos |
| `client` | Non-web Boot application| none | Runnable demo plus reusable services for `RestTemplate`, `RestClient` and `WebClient` |

The server is stateless: responses are generated/echoed from the request and DTOs are duplicated in each module (no shared module).

## Run

Start the server first:

```powershell
.\mvnw.cmd -pl server spring-boot:run
```

Then, in another terminal, run the client demo:

```powershell
.\mvnw.cmd -pl client spring-boot:run
```

The client runs every endpoint through all three HTTP clients and prints the results, including expected 4xx/5xx failures. Disable the demo with `--demo.enabled=false`.

Build everything (with tests):

```powershell
.\mvnw.cmd clean verify
```

Build executable jars without tests:

```powershell
.\mvnw.cmd -DskipTests package
java -jar server\target\dummy-api-server-0.0.1-SNAPSHOT.jar
java -jar client\target\dummy-api-client-0.0.1-SNAPSHOT.jar
```

The client base URL is configured with `client.base-url` (default `http://localhost:8080`).

## Server endpoints

### `/api/classic` — Spring MVC, blocking

| Method | Path                                    | Variation                                              |
|--------|-----------------------------------------|--------------------------------------------------------|
| GET    | `/ping`                                 | no input                                               |
| GET    | `/greeting?name=Ada`                    | required query parameter                               |
| GET    | `/greeting/optional?name=Ada&excited=true` | optional query parameters with defaults              |
| GET    | `/items?name=widget&limit=2`            | multiple query parameters                              |
| GET    | `/items/tags?tags=red&tags=blue`        | multi-value query parameter                            |
| GET    | `/items/{id}?verbose=true`              | path variable + query parameter                        |
| POST   | `/items/form`                           | `application/x-www-form-urlencoded` body               |
| POST   | `/items/json`                           | JSON body (`CreateItemRequest`)                        |
| POST   | `/items/json-list`                      | JSON array body                                        |
| GET    | `/headers`                              | `@RequestHeader` binding                               |

### `/api/reactive` — `Mono`/`Flux` on the MVC stack

| Method | Path                                  | Returns                                      |
|--------|---------------------------------------|----------------------------------------------|
| GET    | `/ping`                               | `Mono<MessageDto>`                           |
| GET    | `/greeting?name=Ada`                  | `Mono<GreetingDto>`                          |
| GET    | `/items?name=react&limit=3`           | `Flux<ItemDto>`                              |
| GET    | `/items/{id}?verbose=true`            | `Mono<ItemDto>` (errors for id <= 0)         |
| POST   | `/items/form`                         | `Mono<ItemDto>` from form data               |
| POST   | `/items/json`                         | `Mono<ItemDto>` from JSON                    |
| GET    | `/stream?count=5`                     | `Flux<ItemDto>` as `application/x-ndjson`    |
| GET    | `/error`                              | `Mono` that fails with a 404 `ApiError`      |

### `/api/errors` — exception demos

| Method | Path                   | Expected response              |
|--------|------------------------|--------------------------------|
| GET    | `/not-found/{id}`      | 404 `NOT_FOUND`                |
| GET    | `/bad-request`         | 400 `DEMO_BAD_REQUEST`         |
| GET    | `/conflict`            | 409 `DEMO_CONFLICT`            |
| GET    | `/boom`                | 500 `INTERNAL_ERROR`           |
| GET    | `/missing-param`       | 400 `MISSING_PARAMETER`        |
| POST   | `/malformed-json`      | 400 `UNREADABLE_BODY`          |

All errors from the global handler use the same body:

```json
{
  "timestamp": "2026-01-01T12:00:00Z",
  "status": 404,
  "error": "Not Found",
  "code": "NOT_FOUND",
  "message": "Item with id 42 was not found",
  "path": "/api/errors/not-found/42"
}
```

## Client services

Each service covers the endpoints relevant to its style:

- `RestTemplateApiService` — blocking `RestTemplate`.
- `RestClientApiService` — fluent `RestClient`, still blocking.
- `WebClientApiService` — returns `Mono`/`Flux`; only the demo blocks to print.

The `RestTemplate`/`RestClient` services keep the NDJSON stream as raw `String`; `WebClient` consumes it as `Flux<ItemDto>`.

## HTTP logging

The client depends on `com.tosan.tools.client-logger:http-client-logger-spring-boot-starter`. `HttpClientConfig` injects Boot-managed `RestTemplateBuilder`, `RestClient.Builder` and `WebClient.Builder` beans, so the starter's customizers instrument all three clients automatically. Constructing clients with `new RestTemplateBuilder()`, `RestClient.builder()` or `WebClient.builder()` directly would bypass those customizers.

Every outbound exchange emits four readable lines on dedicated loggers, plus a structured exception line on failures:

- `HTTP_EXCHANGE.INVOKE` — client type, HTTP method and URL.
- `HTTP_EXCHANGE.REQUEST` — method, URL, masked headers and JSON body.
- `HTTP_EXCHANGE.RESPONSE` — status, masked headers/body.
- `HTTP_EXCHANGE.EXCEPTION` — structured JSON for transport failures and HTTP 4xx/5xx.
- `HTTP_EXCHANGE.STATUS` — final outcome, status code and duration.

Transport exceptions are logged at `ERROR`; HTTP 4xx at `WARN`; HTTP 5xx at `ERROR`. The JSON contains `service` (the Java service method, derived via `StackWalker`), `exchangeId`, method, URL, `errorType`, `errorCode`, `httpStatus`, and an `exception` object with `name`, `message`, `localizedMessage`, up to 10 stack frames and a `rootCause`. HTTP errors use `ApiError.code` and the HTTP status. The RESPONSE line no longer prints the stack trace.

The client sets `logging.level.root: WARN`; the starter's shared `logback-http-logging.xml` include enables the phase/exception loggers. `client/src/main/resources/logback.xml` includes it with:

```xml
<include resource="logback-http-logging.xml"/>
```

The logback config is console-only, uses standard Logback, has `scan="false"`, and defines a default `APP_VERSION`; no Logstash dependency or encoder is required. The library also auto-instruments any `RestTemplate` bean, `RestClient.Builder` bean and `WebClient.Builder` bean, including custom builders; `HttpClientConfig` explicitly names its RestClient `dummy-api-rest-client` via `HttpLoggingRestClientCustomizer`. Only outbound calls are logged; the server module has no inbound logging.

All DTOs in both modules are classes with tosan-builder `toString` methods. The client passes DTOs to the library through `DtoLogging`/`HttpLogDtoContext` (RestTemplate and RestClient) and `HttpLogDto.ATTRIBUTE` (WebClient). REQUEST/RESPONSE `body=` is the DTO `toString` — compact by default and 2-space pretty-printed because `http-logging.pretty-json: true` is set in this demo. Sensitive DTO fields are masked by tosan, and HTTP headers are masked by the library's `HttpDataMasker`. The library uses one shared `httpLoggingObjectMapper` bean; all JSON parsing/masking/formatting goes through it, with compact/pretty writers selected per output. Error responses use `ApiError` for 4xx/5xx. Form requests log the `CreateItemRequest` representation instead of the raw form body; NDJSON bodies remain omitted.
