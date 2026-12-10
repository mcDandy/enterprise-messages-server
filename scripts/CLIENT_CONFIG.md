# Export a server's public Android connection configuration

Set `EMS_PROFILE`, `TLS_HOST` and `HTTPS_PORT` in `.env` according to the
installation. For example, `EMS_PROFILE=development`, `TLS_HOST=192.168.1.100`
and `HTTPS_PORT=8443` configure a local test server.

The default `production` profile requires a managed TLS keystore and exports
only the address and port, not the TLS certificate. Development also exports
its public certificate. Compose automatically builds the corresponding APK.

## Automatic export with Docker Compose

```sh
docker compose up -d --build
```

The `client-config` service runs after `cert-init` and exports the resources
into `client-config/android/res/` in the repository root. No host JDK or Gradle
installation is needed. The export validates the current public certificate's
validity and SAN against `TLS_HOST`. In production, it rejects a self-issued
leaf and removes any previous development certificate from the export directory.

To export again without starting the backend:

```sh
docker compose run --rm client-config
```

Use the same Compose project and environment file as the installation. For
profile, address or certificate changes, follow the full stop/start procedure
in the [root README](../README.md#tls-certificate-management). Multiple
installations in the same checkout share the export directory. Prefer separate
checkouts, or serialize exports and builds.

## Manual export with Gradle

After `cert-init` has created `TLS_CERTS_DIR/certificate.pem`, run from the
repository root (Gradle wrapper and JDK 21):

```powershell
.\gradlew.bat exportClientConfig
```

On Linux/macOS use `./gradlew exportClientConfig`. For a named installation:

```powershell
.\gradlew.bat exportClientConfig -PclientConfigEnv=.env.firma_a -PclientConfigOutput=client-config/firma_a
```

## Output

- `android/res/values/server_config.xml` – deployment profile, server host,
  port, HTTPS URL and WSS URL.
- `android/res/raw/devserver.crt` – public PEM certificate, **development only**.

The `apk-build` service imports the address and port into a temporary client
checkout and copies development certificates into `app/src/debug/res/raw/`,
not `src/main`. The production release uses the system trust store only and is
exported unsigned for separate signing. See the [root README](../README.md#android-apk-distribution).
Never copy the private TLS keystore or private signing key into client resources.
