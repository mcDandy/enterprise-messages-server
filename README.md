# Enterprise Messages – backend

Spring Boot (Java 21), PostgreSQL 17 + PGMQ, Docker Compose, HTTPS/WSS.

## Documentation

- [Database and migrations](DATABASE_README.md)
- [Docker development workflow](DEV_DOCKER.md)
- [Android connection configuration](scripts/CLIENT_CONFIG.md)
- [Development seed data](database/seeds/README.md)

## Quick start

1. Install Docker with Compose. The first build requires internet access and
   several gigabytes of free Docker storage.
2. Copy `.env.example` to `.env` (`Copy-Item .env.example .env` on Windows
   PowerShell, `cp .env.example .env` on Linux/macOS).
3. Set unique, strong values for `DB_PASSWORD`, `JWT_SECRET`, `SWAGGER_PASSWORD`
   and `TLS_KEYSTORE_PASSWORD`. Use a random JWT secret of at least 32 bytes
   and a keystore password of at least six characters.
4. Set `TLS_HOST` to the server's IP address or DNS name reachable from the
   Android devices. Leave the other network settings at their defaults unless
   a different HTTPS port or interface is required.

Example `.env` network settings for a server on a local network:

```dotenv
TLS_HOST=193.168.1.100
HTTPS_PORT=8443
HTTPS_BIND_IP=0.0.0.0
SERVER_PORT=8443
```

Replace the example IP with the actual server address. The remaining settings
in `.env.example` can normally be left unchanged. See
[Network configuration](#network-configuration) for details.

Start the installation from the repository root:

```sh
docker compose up -d --build
docker compose logs -f apk-build
```

Compose starts PostgreSQL, checks and provisions the TLS certificate, exports
public Android connection resources, starts the backend and builds the Android
APK and JavaDoc. The APK build runs independently of the backend and may take
longer. Wait for `apk-build` to finish successfully before distributing its files.

For the example above, the server URL is `https://192.168.1.100:8443` and Swagger
UI is at `https://192.168.1.100:8443/swagger-ui/index.html`. Sign in with username
`swagger` and `SWAGGER_PASSWORD` from `.env`. With the default local settings,
use `https://localhost:8443` instead. A browser may warn about a self-signed
certificate; verify its identity before trusting it.

## Android APK distribution

The `apk-build` service fetches the Android client, embeds the server address,
HTTPS port and public certificate exported by `client-config`, and builds a
debug APK and Android JavaDoc. No host Android SDK or Android Studio is needed.
The client repository's `main` branch is used by default; set `ANDROID_CLIENT_REF`
to a branch, tag or commit to select another revision. Pin a commit for a
reproducible client build.

Default output paths (relative to the server repository root):

- `dist/enterprise-messages.apk` – Android installation package.
- `dist/android-javadoc/index.html` – Android JavaDoc entry page.

`APK_OUTPUT_DIR` changes the output directory. Both outputs are exported only
after the APK and JavaDoc Gradle tasks succeed. An empty `dist/` directory can
therefore be normal while the build is running. Existing files may belong to a
previous successful build.

Check the build status and logs:

```sh
docker compose ps -a
docker compose logs -f apk-build
```

`cert-init`, `client-config` and `apk-build` should finish with exit code 0.
If the APK build has not started, inspect `docker compose logs cert-init client-config`.

Transfer the newly generated APK to the Android device and open it to install.
Allow installation from the selected file source if Android requests permission.
The device must be able to reach the configured server (including VPN access if
required). The generated debug APK already trusts the embedded public certificate;
no manual system certificate installation is required. Check the client revision's
`minSdk` if Android rejects the package. Updating an app signed with a different
key may require uninstalling the old version, which removes its local data and keys.

The generated APK is a debug build for development, demonstrations and testing.
It also trusts user-installed CAs. For production distribution, use a properly
signed release build and a certificate trusted by that build.

To regenerate the APK and Android JavaDoc for the same running installation,
using its current certificate and network settings:

```sh
docker compose run --rm client-config
docker compose run --rm --build --no-deps apk-build
```

Run the second command only if the first succeeds. For changes to the server
address, port or certificate, follow [TLS certificate management](#tls-certificate-management)
and restart the installation before distributing the new APK.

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

`docker compose down` preserves the named PostgreSQL volume. Do not add `-v`
or `--volumes` unless the database is disposable. After changing `.env`, use
`docker compose up -d --build` instead of `restart` to apply configuration
changes. For TLS or network changes, use the full stop/start procedure below.

## JavaDoc

JavaDoc documents the code (classes and methods), rather than the REST API.
Generate its browsable HTML pages from the repository root with:

```powershell
.\gradlew.bat javadoc
```

Open `build/docs/javadoc/index.html` in a browser.

The normal Docker build (`bootJar`) also generates and packages JavaDoc.
After starting the server, open `/javadoc/index.html` on the configured HTTPS
server URL (for example `https://localhost:8443/javadoc/index.html`). Sign in with the same `swagger`
username and `SWAGGER_PASSWORD` as for Swagger UI. This also protects nested
pages and static assets. The hot-reload `bootRun` workflow does not serve the
packaged JavaDoc; use the local HTML output when developing in that mode.

### Android JavaDoc

The `apk-build` service runs `:app:generateJavadocs` after `:app:assembleDebug`
and exports the HTML documentation. Open
`/android-javadoc/index.html` on the configured HTTPS server URL and use the
same Swagger credentials. All nested pages and assets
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

Use a `.env` configured for a disposable local development database. To enable
Java live reload and automatic demo data, run this from the repository root:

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
Remove-Item Env:TEST_DB_HOST_PORT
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

## Network configuration

| Setting | Default | Purpose |
| --- | --- | --- |
| `TLS_HOST` | `localhost` | DNS name or IPv4 address that Android clients use. Use a reachable server address for physical devices. |
| `HTTPS_PORT` | `8443` | HTTPS port published on the host and used by Android clients. |
| `HTTPS_BIND_IP` | `0.0.0.0` | Host interface on which Docker publishes HTTPS. Leave at the default to listen on all interfaces. |
| `SERVER_PORT` | `8443` | Internal HTTPS port of the backend container. Normally leave unchanged. |
| `TLS_CERTS_DIR` | `./certs` | Directory containing the private keystore and public certificate. |
| `TLS_AUTO_REGENERATE_DEV_CERT` | `true` | Automatically replace recognized EMS self-signed certificates when invalid or incompatible with `TLS_HOST`. |

`TLS_HOST` must be a hostname or IPv4 address, without `https://`, a port or a
path. Do not use `0.0.0.0` as the client address. `localhost` on a physical
Android device refers to the device itself, not the server. Prefer a stable DNS
name or address to avoid unnecessary certificate and APK changes.

For example, with `TLS_HOST=192.168.1.100`, `HTTPS_PORT=8447` and
`SERVER_PORT=8443`, Android connects to `https://192.168.1.100:8447` and Docker
forwards the connection to port 8443 in the backend container.

Ensure the selected address is reachable from client devices and that firewall
and routing rules permit access to the published HTTPS port. Compose does not
create DNS records, configure VPN access or open the host firewall.
PostgreSQL remains on the internal Docker network; `db` is not a client address.

## Multiple installations

Each organization can deploy its own backend and PostgreSQL database. For
independent installations on one host, use unique Compose project names, all
three explicit container names, HTTPS ports, TLS directories, APK output
directories and credentials. Prefer separate repository checkouts, because
`client-config/` is shared by builds in the same checkout.

For example, `.env.company_a` can contain the following installation-specific
settings in addition to its own required secrets and other configuration:

```dotenv
COMPOSE_PROJECT_NAME=company_a
BACKEND_CONTAINER_NAME=company_a-ems-server
DB_CONTAINER_NAME=company_a-db
CERT_INIT_CONTAINER_NAME=company_a-cert-init
TLS_HOST=192.168.1.100
HTTPS_PORT=18443
TLS_CERTS_DIR=./certs/company_a
APK_OUTPUT_DIR=./dist/company_a
```

Use a different project, container names, port, TLS directory and output directory
in `.env.company_b`. From the corresponding checkout for each installation:

```sh
docker compose -p company_a --env-file .env.company_a up -d --build
docker compose -p company_b --env-file .env.company_b up -d --build
```

Use the same project and environment file for subsequent commands. Each project
has its own PostgreSQL volume and Docker network. Changing the project name on
an existing installation selects a different named volume; it does not migrate
existing data. If sharing one checkout, run only one export/build at a time and
wait for `apk-build` to finish before starting another installation's build.
Keep exported resources separately if needed for manual client builds.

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

## TLS certificate management

### Automatically generated certificate

On first startup, `cert-init` creates a self-signed TLS certificate valid for
90 days if no keystore exists. It includes `TLS_HOST` in the certificate's
Subject Alternative Name (SAN). The public certificate is exported automatically
and embedded in the generated Android debug APK; the private key stays in
`TLS_CERTS_DIR/keystore.p12`.

On each execution of `cert-init`, the service checks the existing certificate's
validity period and SAN against `TLS_HOST`:

- A valid certificate covering the configured address is reused. The public PEM
  is exported from the keystore if missing or out of date.
- An EMS-generated self-signed certificate that has expired, is not yet valid,
  or does not cover the configured address is automatically replaced with a new
  certificate and private key.
- Other certificates are not automatically replaced. An unreadable keystore,
  incorrect password or a public PEM without its keystore causes an error rather
  than automatic deletion.

Automatic replacement is enabled by default. Set
`TLS_AUTO_REGENERATE_DEV_CERT=false` in `.env` to disable it; first-time
certificate generation remains enabled. Certificate checks run when the
`cert-init` service executes, not continuously while the backend is running.

### Changing the server address or renewing the certificate

Update `TLS_HOST` in `.env` (and `HTTPS_PORT` if needed), then run:

```sh
docker compose down
docker compose up -d --build
docker compose logs -f apk-build
```

The full stop/start ensures that the backend loads the current keystore and the
Android build uses the corresponding public certificate and network settings.
With automatic replacement enabled, no manual deletion of EMS-generated TLS
files is required. A change to the HTTPS port alone does not require a new
certificate if the current one is valid and covers the configured host.
Use the same procedure to renew an expired automatically generated certificate.
For uninterrupted service, schedule maintenance before expiry and arrange
certificate renewal and client distribution in advance; there is no background
renewal service.

Use the original Compose project name so its PostgreSQL volume is preserved.
Do not use `down -v` or `down --volumes`. After changing the server address,
port or embedded certificate, distribute the newly generated APK after its build
succeeds. Rebuilding the server does not update applications already installed
on Android devices. Clients that trust only the previous certificate may no
longer connect after replacement.

### Managed certificates

For production use, provision a trusted certificate for the chosen hostname in
a PKCS#12 keystore named `keystore.p12` within `TLS_CERTS_DIR`. The keystore must
use alias `ems-backend` and the password configured in `TLS_KEYSTORE_PASSWORD`.
Set `TLS_AUTO_REGENERATE_DEV_CERT=false` for managed installations to prevent
automatic replacement. The service validates the certificate's validity period
and SAN and exports the matching public `certificate.pem` from the keystore.
A certificate that does not pass these checks must be replaced by the
administrator. Verify the full trust chain separately and arrange renewal before
expiry. After replacing a managed keystore, follow the full stop/start procedure
above to reload the backend and regenerate the Android outputs.

Protect the private key, `.env` file and PostgreSQL backups. Do not distribute
one shared private key or JWT signing secret to multiple organizations. Only
public connection resources and the generated APK are intended for clients.

The binary WebSocket endpoint uses `/wss` on the configured HTTPS host and port
(for example `wss://ems.example.org/wss` on the standard HTTPS port). A reverse
proxy must forward both HTTPS requests and WebSocket upgrades. The client must
be configured with the externally reachable address and port; ensure that any
proxy configuration matches those settings.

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
