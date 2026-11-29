# Enterprise Messages – backend

Spring Boot (Java 21), PostgreSQL 17 + PGMQ, Docker Compose, HTTPS/WSS.

## Documentation

- [Database and migrations](DATABASE_README.md)
- [Docker development workflow](DEV_DOCKER.md)
- [Android connection configuration](scripts/CLIENT_CONFIG.md)
- [Development seed data](database/seeds/README.md)

## Start

Install Docker with Compose. Copy `.env.example` to `.env` (`Copy-Item .env.example .env`
on Windows PowerShell, `cp .env.example .env` on Linux) and provide unique,
strong values for `DB_PASSWORD`, `JWT_SECRET`, `SWAGGER_PASSWORD` and
`TLS_KEYSTORE_PASSWORD`. The template leaves these required secrets empty so the
stack cannot start accidentally with shared placeholder credentials.

```sh
docker compose up -d --build
```

Starts PostgreSQL, creates a development TLS certificate on first run,
exports the public Android connection configuration to `client-config/android/res/`
and starts the backend at `https://localhost:8443`. Logs:
`docker compose logs -f backend`.
Swagger UI is at `https://localhost:8443/swagger-ui/index.html`; sign in with
username `swagger` and the `SWAGGER_PASSWORD` value from `.env`.

## Android APK distribution

The `apk-build` service builds a debug APK and generates Android JavaDoc using
the public Android resources exported by `client-config`. The normal Compose
startup runs this one-shot service alongside the backend. No host Android SDK or Android Studio is needed.
By default, the APK is written to `dist/enterprise-messages.apk` and the
Android JavaDoc to `dist/android-javadoc/`. The first build requires internet
access and several gigabytes of free Docker storage.

Set `TLS_HOST` and `HTTPS_PORT` to the address reachable from the Android device.
The client is built from its main branch by default. Set `ANDROID_CLIENT_REF`
in `.env` to select a specific branch, tag or commit.
`APK_OUTPUT_DIR` selects the output directory.
Use separate checkouts or serialize builds and separate output directories for
independent installations. The debug APK is intended for development and testing,
not production distribution. It trusts development certificates and user CAs.

To regenerate the APK and Android JavaDoc using the current installation's configuration:

```sh
docker compose run --rm client-config
docker compose run --rm --build --no-deps apk-build
```

The APK is exported after both Gradle tasks succeed. Check the build exit code
before distributing the APK or using the generated documentation.
The backend does not depend on the APK build.

## Server operation

From the repository root, using the same Compose project and environment file
as during startup:

```sh
# Check service status (cert-init, client-config and apk-build normally exit with code 0)
docker compose ps -a

# View backend logs (Ctrl+C stops following the logs, not the server)
docker compose logs -f backend

# Restart the backend without rebuilding it
docker compose restart backend

# Stop and remove the stack's containers and network
docker compose down
```

`docker compose down` preserves the named PostgreSQL volume. After changing `.env` or rebuilding
an image, use `docker compose up -d --build` instead of `restart` to apply the
changes.

## JavaDoc

JavaDoc documents the code (classes and methods), rather than the REST API.
Generate its browsable HTML pages from the repository root with:

```powershell
.\gradlew.bat javadoc
```

Open `build/docs/javadoc/index.html` in a browser.

The normal Docker build (`bootJar`) also generates and packages JavaDoc.
After starting the server, open `https://localhost:8443/javadoc/index.html`
using the configured HTTPS host and port. Sign in with the same `swagger`
username and `SWAGGER_PASSWORD` as for Swagger UI. This also protects nested
pages and static assets. The hot-reload `bootRun` workflow does not serve the
packaged JavaDoc; use the local HTML output when developing in that mode.

### Android JavaDoc

The `apk-build` service runs `:app:generateJavadocs` after `:app:assembleDebug`
and exports the HTML documentation. Open
`https://localhost:8443/android-javadoc/index.html` using the configured HTTPS
host and port and the same Swagger credentials. All nested pages and assets
require authentication. The APK itself is not served by this resource handler.

The backend reads the documentation from the configured output directory
(`APK_OUTPUT_DIR`, default `./dist`) through a read-only mount. It can start
before documentation generation completes; the documentation URL returns 404
until the files are available to an authenticated user and may be temporarily
unavailable during regeneration. No backend restart is needed after regenerating
the documentation. The local HTML file can also be opened directly without HTTP
authentication. Outside Compose, set `DOCS_ANDROID_DIRECTORY` to the generated
JavaDoc directory if it differs from `./dist/android-javadoc`.

## Development mode: hot reload and demo data

Use the same `.env` as for normal Docker startup. To enable Java live reload
and automatic demo data, run this from the repository root:

```powershell
docker compose -f compose.yaml -f compose.dev.yaml --profile dev up --build --watch
```

The development override keeps the same backend, HTTPS/WSS and PostgreSQL
configuration. It runs `bootRun`, automatically recompiles changed Java files
using `dev-compiler`, and restarts Spring Boot through DevTools without rebuilding
the Docker image. Keep the terminal open while editing code.

The one-shot `dev-seed` service automatically creates `demo_alice`, `demo_bob`
and `demo_carol` (password `DevTest123!`), one server and three channels with
memberships. It is safe to rerun without duplicates, but it does not create
E2EE keys; clients register their own keys. **Never use this dev override for
production.** Normal `docker compose up` does not insert demo accounts.

Without `-p`, development and normal Compose in the same checkout share the
same persistent database volume. Do not point this at a database you need to
keep free of demo data. For a second isolated installation with its own DB,
container names, HTTPS port and certificates, see [DEV_DOCKER.md](DEV_DOCKER.md).

Automated tests continue to use the isolated `db-test` service and do not
require the dev override.

## Tests

### Run functional tests from IntelliJ with Docker PostgreSQL

Start the isolated test database and its migration service explicitly;
ordinary `docker compose up` does not enable the `test` profile:

```powershell
docker compose --profile test up -d db-test migrate-test
docker compose --profile test ps -a
```

Confirm that `migrate-test` completed successfully before running tests.
In IntelliJ, run tests with the Gradle test runner; test configuration defaults
to `jdbc:postgresql://localhost:55432/nnpro_test`, user `nnpro`, password
`nnpro_local_test`. Override these with `TEST_DB_URL`, `TEST_DB_USERNAME`, and
`TEST_DB_PASSWORD` if needed. The test database is separate from the backend's
`nnpro` database and must only contain disposable test data.
The migration-006 regression tests also create and delete randomly named databases
in this disposable PostgreSQL test cluster; the test role must have `CREATEDB`.
They refuse to run unless the connection targets `nnpro_test`.

The test database uses PostgreSQL 17 + PGMQ. The test migration runner brings
older schemas up to migration 007; the Gradle suite includes
`PostgresUserQueueIntegrationTest`, which uses the real database to verify
per-recipient queues, opaque frames, visibility timeouts, and acknowledgments. The test
refuses to run against database names other than `nnpro_test`.

Channel membership and key rotation are covered by REST integration tests
and service unit tests. To run these tests separately:

```powershell
.\gradlew.bat test --tests "*ChannelMembershipRestApiIntegrationTest"
.\gradlew.bat test --tests "*KeyRotationServiceUnitTest"
```

### Run tests with Docker Compose

```sh
docker compose --profile test run --rm --build tests
```

Docker Compose starts `db-test`, applies required migrations through
`migrate-test`, and then runs the Gradle suite. Tests insert database fixtures;
reusing the same test volume across full suite runs can cause unique-constraint
failures. For an isolated test project, use `-p nnpro-gradle-check`, optionally
set a free `TEST_DB_HOST_PORT`, and remove that project's containers and volumes
after testing:

```powershell
$env:TEST_DB_HOST_PORT = "55434"
docker compose -p nnpro-gradle-check --profile test run --build --rm tests
docker compose -p nnpro-gradle-check --profile test down --volumes
```

Do not run `down --volumes` on your ordinary development Compose project:
that could also delete its persistent application database.

## Existing database upgrade

Fresh databases initialize automatically from `database/schema.sql`. Existing
PostgreSQL volumes need migrations when backend/database versions change.
**Back up PostgreSQL and stop the backend first** (also when using dev mode):

```sh
docker compose stop backend
docker compose up -d db
docker compose --profile migrate run --rm migrate
docker compose up -d --build backend
```

The migration runner recognizes the legacy table layout and applies any
required migrations **001 → 002 → 003 → 004 → 005 → 006 → 007** in order. It skips migrations
already reflected in the schema, including on a fresh database. Unknown or
partially upgraded schema states cause an error rather than destructive guesses.
Migration 005 requires the PostgreSQL 17 PGMQ image to be running and refuses
to delete pending tables that still contain unprocessed entries. Before the
upgrade, check and resolve any old `channel_key_pending` or
`channel_rotation_pending` rows; the old ciphertext-only
rows cannot be reconstructed into complete WebSocket packets automatically.

## Configuration

Set `HTTPS_PORT`, `TLS_HOST` and `TLS_CERTS_DIR` in `.env` if needed. For a
physical Android device, set `TLS_HOST` to the PC's reachable IP **before the
first start**; changing it later does not regenerate an existing certificate.
The self-signed `certificate.pem` must be trusted by Android. Use a trusted
certificate outside development.

By default the containers are named `ems-server`, `ems-db` and `cert-init`. Set
`BACKEND_CONTAINER_NAME`, `DB_CONTAINER_NAME` and `CERT_INIT_CONTAINER_NAME`
in `.env` to rename them.
Docker container names must be unique across all Compose projects on the same
host. The Compose project name can also be set using `COMPOSE_PROJECT_NAME`.
Do not change the project name on an existing installation without accounting
for its PostgreSQL volume.

For independent installations on one host, use separate Compose project names,
HTTPS ports, all three container names, certificate directories and credentials.
For example, set `BACKEND_CONTAINER_NAME=company_a-ems-server`,
`DB_CONTAINER_NAME=company_a-db`, `CERT_INIT_CONTAINER_NAME=company_a-cert-init`,
`HTTPS_PORT=18443` and `TLS_CERTS_DIR=./certs/company_a` in `.env.company_a`.
Use different values in `.env.company_b`:

```sh
docker compose -p company_a --env-file .env.company_a up -d --build
docker compose -p company_b --env-file .env.company_b up -d --build
```

Each installation has its own PostgreSQL volume and Docker network.
The generated Android resources use the same `client-config/` directory within
a checkout; keep a separate copy of the output for each installation.
The optional `compose.dev.yaml` provides a Gradle `bootRun` development setup.

The Compose commands are cross-platform. On Linux with SELinux (e.g. Fedora),
bind-mount permissions may require additional configuration.

## Request and traffic limits

HTTP request bodies are limited to 1 MiB by default. Set
`API_MAX_REQUEST_BODY_BYTES` to change the limit when deploying the backend.
Request URLs are limited to 4 KiB, request lines plus headers to 16 KiB, and
requests to 100 headers and 100 parsed parameters. Requests with repeated query
parameters or duplicate singleton/security headers are rejected. Bodies must
use `application/json` (or an `application/*+json` type) encoded as UTF-8;
compressed request bodies are rejected.
Traffic protection allows a burst of up to 240 HTTP requests per client address
and refills at 20 requests per second; the application also caps concurrent HTTP
work at 128. WebSocket connections are capped at 2,000, with a 240-packet burst
and 20 packets per second per client address. WebSocket packet processing is
limited to 32 simultaneous operations, and idle connections close after 30
minutes. These limits can be adjusted with `API_MAX_CONCURRENT_REQUESTS`,
`WS_MAX_CONCURRENT_MESSAGES` and `WS_MAX_CONNECTIONS`. Tomcat and the database
pool also have fixed upper bounds to prevent unbounded thread or connection
growth.

## On-premise server address and TLS

Each organization deploys its own backend and PostgreSQL database. The Android
client connects to the **address of that organization's server**, for example
`https://ems.example.org`; it must not rely on a developer's fixed address.
The binary WebSocket endpoint is `wss://ems.example.org/wss` when HTTPS is
exposed at the standard port. A deployment behind a reverse proxy must forward
both HTTPS requests and WebSocket upgrades. Docker's service name `db` is only
used internally by containers, not by Android clients.

For an installation reachable on an internal network or over VPN, administrators
must provide a DNS name (preferred) or reachable IPv4 address and ensure that
firewall and routing rules allow clients to reach the configured HTTPS port.
`HTTPS_BIND_IP` selects the host interface on which Docker publishes that port.
`HTTPS_PORT` selects the published host port.
`SERVER_PORT` selects the internal backend port inside the container.
These settings do not automatically create a DNS name or configure a firewall.

The `cert-init` service generates a **development-only**, 90-day self-signed
certificate if no keystore exists. `TLS_HOST` adds the selected DNS name or IPv4
address to the Subject Alternative Name when a new development certificate is
created. Changing `TLS_HOST` does **not** replace an existing certificate.
Android devices must explicitly trust a development certificate before using it.

For a managed installation, provision a trusted certificate for the chosen
hostname in a PKCS#12 keystore named `keystore.p12` within `TLS_CERTS_DIR`.
The keystore must use the alias `ems-backend` and the password configured in
`TLS_KEYSTORE_PASSWORD`. The existing-keystore path in `cert-init` checks these
values and reuses the certificate. Verify the certificate chain and SAN, and
arrange renewal and a backend restart before expiry. Protect the private key,
`.env` file and PostgreSQL backups. Do not distribute one shared private key or
JWT signing secret to multiple organizations.

The server provides the address and TLS endpoint, but configuring the Android
client's server URL and certificate trust is a separate client-side requirement.

## Messaging API

### Message history REST API

`GET /api/channels/{channelId}/messages/recent` returns the latest 50 messages
as a JSON array. For incremental history loading, use
`GET /api/channels/{channelId}/messages?page=0&size=50`. `page` is zero-based
(default `0`); `size` defaults to `50` and must be between `1` and `100`.
Results are always ordered by message `id` descending, so the newest message
comes first. Custom sorting is not supported. Invalid page or size values
return HTTP `400`.

The paginated endpoint returns a Spring Data `Slice`, not a `Page`: its JSON
includes `content`, `number`, `size`, `numberOfElements`, `first`, and `last`
(among other slice metadata), but does not calculate or include a total message
count. Continue requesting pages while `last` is `false`.

### Chat message packet

Each binary WebSocket frame starts with a 1-byte packet type. For
`CHAT_MESSAGE_ENC` (`0x01`), the remaining payload is a 4-byte unsigned
big-endian channel ID followed by the encrypted message bytes. The channel ID
must identify a channel the authenticated sender belongs to. The server stores
only the encrypted message bytes and enqueues the complete packet for each
other member of that channel, using each member's user queue.

## Persistent user packet queues (PGMQ)

The database image is `ghcr.io/pgmq/pg17-pgmq:v1.10.0` (PostgreSQL 17).
One queue is allocated per user, named `ems_user_<id>`. The database trigger
creates a queue when a user is registered; migration 006 provisions queues for
existing users and transfers frames from the legacy shared delivery queue.
It refuses to drop legacy rotation triggers or archived messages if any remain;
resolve them before upgrading.

`PostgresUserQueue` stores each complete WebSocket frame as Base64 in JSONB,
with no channel-scope metadata. The frame's multiplex byte is opaque to
PGMQ. Reads are isolated by queue, not JSON filtering. Message IDs are local to
each user's queue, so acknowledgments require both user ID and message ID.

The queue provides durable transport. Application services control which
packets are enqueued, dispatched, retried, and acknowledged. A successful
WebSocket write alone is not a client-level delivery receipt.
