# Export a server's public Android connection configuration

Set `TLS_HOST` and `HTTPS_PORT` in `.env` to the address and HTTPS port that
Android devices use to reach the server. For example, `TLS_HOST=192.168.1.100`
and `HTTPS_PORT=8443` produce `https://192.168.1.100:8443`.

For normal installation, Compose exports the resources and builds the Android
APK automatically. The manual export below is useful for client development.

## Automatic export with Docker Compose

```sh
docker compose up -d --build
```

The `client-config` service runs after `cert-init` and exports the public
connection resources into `client-config/android/res/` in the repository root.
No host JDK or Gradle installation is needed for this Docker workflow.
Before export, `cert-init` checks the existing keystore and automatically
replaces invalid or host-incompatible EMS self-signed certificates unless
`TLS_AUTO_REGENERATE_DEV_CERT=false`. The export independently validates the
public certificate's validity and SAN against `TLS_HOST`.
For address or certificate changes, stop and restart the entire installation
using the TLS procedure in the
[root README](../README.md#tls-certificate-management).

To export the resources again using the current installation's certificate,
without starting the backend:

```sh
docker compose run --rm client-config
```

Use the same Compose project and environment file as the installation. Multiple
installations in the same checkout share the output directory. Prefer separate
checkouts, or serialize exports and APK builds and keep their resources separately.

## Manual export with Gradle

After `cert-init` has created `TLS_CERTS_DIR/certificate.pem`, run from the
repository root (Gradle wrapper and JDK 21, no Python or OpenSSL):

```powershell
.\gradlew.bat exportClientConfig
```

On Linux/macOS use `./gradlew exportClientConfig`. For a named installation:

```powershell
.\gradlew.bat exportClientConfig -PclientConfigEnv=.env.firma_a -PclientConfigOutput=client-config/firma_a
```

## Output

Both methods create two Android resource files (relative to the output directory):

- `android/res/values/server_config.xml` – server host, port,
  HTTPS URL and WSS URL.
- `android/res/raw/devserver.crt` – the public PEM certificate,
  never a PKCS#12 keystore or a private key.

These files are intended for the Android client build. The client must consume
the generated server configuration and public certificate without conflicting
resource definitions.

The Compose `apk-build` service imports the public certificate and host/port
into a temporary client checkout before compiling its debug APK and generating
Android JavaDoc. It does not modify a developer's local Android checkout. See the
[root README](../README.md#android-apk-distribution) for build, regeneration and
documentation access. The default APK output is `dist/enterprise-messages.apk`;
it already trusts the embedded public certificate in the debug build. Never
copy the private keystore into the client repository.
