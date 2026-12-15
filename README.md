# spring-boot-4.1

Testing out Spring Boot 4.1 features.

## What's inside

| Feature | Where | Notes |
|---|---|---|
| **gRPC server** | `grpc/server/GreeterService` | Implements the `Greeter` service from `src/main/proto/greeter.proto`. Listens on port `9090`, with reflection and health services. |
| **gRPC client** | `grpc/client/GreeterClientRunner` | `@ImportGrpcClients` registers a `GreeterBlockingStub` for the `greeter` channel. Calls the server once at startup. |
| **Lazy JDBC connections** | `lazyconnection/*` | `GET /register/{userId}` fetches a name from a slow remote API (jsonplaceholder, about 2s delay) inside a `@Transactional` method. Then it saves a `Customer` to Postgres. With `spring.datasource.connection-fetch=lazy`, no database connection is held while the remote call runs. |
| **SSRF protection** | `ssrf/*` | `GET /api/preview?url=...` fetches a URL with `RestClient`. An `InetAddressFilter.externalAddresses()` bean blocks requests to internal addresses, and `SsrfExceptionHandler` turns the resulting `FilteredHostException` into a `403` problem detail. |
| **Docker Compose support** | `compose.yaml` | Postgres starts automatically when the app starts. |
| **Actuator** | `/actuator/metrics` | |

## Requirements

- Java 21
- Docker, for Postgres through Docker Compose

## Running

```bash
./mvnw spring-boot:run
```

On startup the client calls the local gRPC server and prints:

```
Received from gRPC server: Hello Kaljo
```

Try the registration endpoint:

```bash
curl http://localhost:8080/register/1
# {"id":1,"name":"Leanne Graham"}
```

Try to reach an internal endpoint through the URL preview. The request is blocked:

```bash
curl -i "http://localhost:8080/api/preview?url=http://localhost:8080/internal/secrets"
# HTTP/1.1 403
# {"detail":"Request to 'localhost' are not allowed","instance":"/api/preview","status":403,"title":"Destination blocked"}
```

External addresses are allowed:

```bash
curl "http://localhost:8080/api/preview?url=https://start.spring.io/"
```

To see the leak that the filter prevents, remove the `InetAddressFilter` bean in `HttpClientConfig` and repeat the first request.

Call the gRPC server directly. This uses reflection, so no proto file is needed:

```bash
grpcurl -plaintext -d '{"name":"World"}' localhost:9090 Greeter/SayHello
```

## Configuration

The gRPC client channel is configured in `application.properties`:

```properties
spring.grpc.client.channel.greeter.target=static://localhost:9090
```

Note the `spring.` prefix. Without it, Spring ignores the setting and the channel name `greeter` is treated as a hostname.

## Tests

```bash
./mvnw test
```

- `RegistrationServiceTest`: unit test with mocks.
- `RegistrationControllerTest`: `@WebMvcTest` with `MockMvcTester`.
- `GreeterServiceTest` and `GreeterClientRunnerTest`: use in-process gRPC servers, so they need no ports and no Docker.
- `UrlPreviewControllerTest`: runs the preview endpoint on a random port, with and without the `InetAddressFilter`. Needs no Docker, but one test calls `https://start.spring.io/`, so it needs internet access.
- `ApplicationTests`: full context test. It starts Postgres with Docker Compose (`spring.docker.compose.skip.in-tests=false`) and uses `@AutoConfigureTestGrpcTransport`. The gRPC traffic stays in-process, so the test doesn't conflict with a running app on port 9090.
