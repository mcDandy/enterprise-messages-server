import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.cert.CertificateExpiredException;
import java.security.cert.CertificateNotYetValidException;
import java.security.cert.X509Certificate;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import javax.security.auth.x500.X500Principal;

/** Validates the server TLS identity and permits renewal only in development. */
public class CheckDevelopmentCertificate {
    private static final X500Principal DEVELOPMENT_SUBJECT =
            new X500Principal("CN=localhost, OU=EMS, O=UPCE, C=CZ");
    private static final int RENEW = 10;

    public static void main(String[] args) throws Exception {
        String host = args[0];
        boolean ipv4 = host.matches("[0-9.]+");
        if (ipv4) {
            String[] parts = host.split("\\.", -1);
            if (parts.length != 4) throw new IllegalArgumentException("Invalid TLS_HOST: " + host);
            for (String part : parts) {
                if (!part.matches("[0-9]{1,3}") || Integer.parseInt(part) > 255
                        || !Integer.toString(Integer.parseInt(part)).equals(part)) {
                    throw new IllegalArgumentException("Invalid TLS_HOST: " + host);
                }
            }
        } else {
            if (host.length() > 253) throw new IllegalArgumentException("Invalid TLS_HOST: " + host);
            for (String label : host.split("\\.", -1)) {
                if (!label.matches("[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?")) {
                    throw new IllegalArgumentException("Invalid TLS_HOST: " + host);
                }
            }
        }
        if (args.length == 1) return;

        char[] password = System.getenv("TLS_KEYSTORE_PASSWORD").toCharArray();
        KeyStore store = KeyStore.getInstance("PKCS12");
        try (var input = Files.newInputStream(Path.of(args[1]))) {
            store.load(input, password);
        }
        if (!store.isKeyEntry("ems-backend")
                || !(store.getCertificate("ems-backend") instanceof X509Certificate cert)) {
            throw new IllegalStateException("Missing TLS key/certificate for alias ems-backend");
        }
        store.getKey("ems-backend", password);
        boolean valid = true;
        try {
            cert.checkValidity();
        } catch (CertificateExpiredException | CertificateNotYetValidException ex) {
            valid = false;
        }
        String profile = System.getenv().getOrDefault("EMS_PROFILE", "production");
        if (!profile.equals("development") && !profile.equals("production")) {
            throw new IllegalArgumentException("Invalid EMS_PROFILE");
        }
        if (profile.equals("production")) {
            if (cert.getSubjectX500Principal().equals(cert.getIssuerX500Principal())) {
                throw new IllegalStateException("Production requires a CA-issued TLS server certificate");
            }
            if (!valid || !matchesHost(cert, host, ipv4)) {
                throw new IllegalStateException("Production TLS certificate is expired, not yet valid or does not match TLS_HOST=" + host);
            }
            return;
        }
        if (valid && matchesHost(cert, host, ipv4)) return;

        boolean development = DEVELOPMENT_SUBJECT.equals(cert.getSubjectX500Principal())
                && DEVELOPMENT_SUBJECT.equals(cert.getIssuerX500Principal());
        if (development) {
            try {
                cert.verify(cert.getPublicKey());
            } catch (java.security.GeneralSecurityException ex) {
                development = false;
            }
        }
        if (!development || !Boolean.parseBoolean(System.getenv("TLS_AUTO_REGENERATE_DEV_CERT"))) {
            throw new IllegalStateException("Existing certificate is expired, not yet valid or does not match TLS_HOST="
                    + host + "; automatic replacement is disabled or this is not an EMS development certificate.");
        }
        System.exit(RENEW);
    }

    private static boolean matchesHost(X509Certificate cert, String host, boolean ipv4) throws Exception {
        Collection<List<?>> names = cert.getSubjectAlternativeNames();
        if (names == null) return false;
        for (List<?> entry : names) {
            int type = (Integer) entry.get(0);
            String name = entry.get(1).toString();
            if (ipv4 && type == 7 && name.equals(host)) return true;
            if (ipv4 || type != 2) continue;
            if (name.equalsIgnoreCase(host)) return true;
            if (name.startsWith("*.")) {
                String suffix = name.substring(1).toLowerCase(Locale.ROOT);
                String actual = host.toLowerCase(Locale.ROOT);
                if (actual.endsWith(suffix) && actual.length() > suffix.length()
                        && actual.substring(0, actual.length() - suffix.length()).indexOf('.') < 0) return true;
            }
        }
        return false;
    }
}
