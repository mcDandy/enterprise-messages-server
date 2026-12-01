package cz.upce.fei.ems.backend.integration;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.util.FileSystemUtils;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SwaggerSecurityIntegrationTest extends BaseRestApiIntegrationTest {

    private static final Path ANDROID_OUTPUT = createAndroidOutput();
    private static final Path ANDROID_DOCS = ANDROID_OUTPUT.resolve("android-javadoc");

    @DynamicPropertySource
    static void androidDocumentationDirectory(DynamicPropertyRegistry registry) {
        registry.add("docs.android.directory", ANDROID_DOCS::toString);
    }

    private static Path createAndroidOutput() {
        try {
            return Files.createTempDirectory("ems-android-output-");
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot create Android documentation test directory", exception);
        }
    }

    @AfterAll
    static void removeAndroidOutput() throws IOException {
        FileSystemUtils.deleteRecursively(ANDROID_OUTPUT);
    }

    @Test
    void swaggerUiAndOpenApiRequireConfiguredBasicAuthentication() throws Exception {
        HttpResponse<String> unauthenticatedUi = get("/swagger-ui/index.html", null);
        assertEquals(401, unauthenticatedUi.statusCode());
        assertEquals(401, get("/v3/api-docs", null).statusCode());

        assertEquals(200, getWithSwaggerCredentials("/swagger-ui/index.html").statusCode());
        assertEquals(200, getWithSwaggerCredentials("/v3/api-docs").statusCode());
    }

    @Test
    void errorEndpointIsNotPublishedInOpenApi() throws Exception {
        HttpResponse<String> openApi = getWithSwaggerCredentials("/v3/api-docs");
        assertEquals(200, openApi.statusCode());
        assertTrue(!openApi.body().contains("/error"));
    }

    @Test
    void javadocPagesAndAssetsRequireConfiguredBasicAuthentication() throws Exception {
        for (String path : new String[]{"/javadoc/index.html", "/javadoc/stylesheet.css",
                "/javadoc/cz/upce/fei/ems/backend/config/SecurityConfig.html"}) {
            assertEquals(401, get(path, null).statusCode());
            assertEquals(401, getWithBasicCredentials(path, "swagger:wrong-password").statusCode());
            HttpResponse<String> response = getWithSwaggerCredentials(path);
            assertEquals(200, response.statusCode());
            assertTrue(response.headers().firstValue("Content-Type").orElse("")
                    .startsWith(path.endsWith(".css") ? "text/css" : "text/html"));
            assertTrue(!response.body().isBlank());
        }
    }

    @Test
    void androidJavadocRequiresBasicAuthenticationAndSupportsLatePublication() throws Exception {
        assertEquals(401, get("/android-javadoc/index.html", null).statusCode());
        assertEquals(404, getWithSwaggerCredentials("/android-javadoc/index.html").statusCode());

        Files.createDirectories(ANDROID_DOCS.resolve("example"));
        Files.writeString(ANDROID_DOCS.resolve("index.html"), "<html>Android documentation</html>");
        Files.writeString(ANDROID_DOCS.resolve("stylesheet.css"), "body { color: black; }");
        Files.writeString(ANDROID_DOCS.resolve("example/Client.html"), "<html>Client class</html>");
        Files.writeString(ANDROID_OUTPUT.resolve("enterprise-messages.apk"), "not documentation");

        for (String path : new String[]{"/android-javadoc/index.html", "/android-javadoc/stylesheet.css",
                "/android-javadoc/example/Client.html"}) {
            HttpResponse<String> unauthenticated = get(path, null);
            assertEquals(401, unauthenticated.statusCode());
            assertEquals("Basic realm=\"Swagger\"", unauthenticated.headers()
                    .firstValue("WWW-Authenticate").orElse(""));
            assertEquals(401, getWithBasicCredentials(path, "swagger:wrong-password").statusCode());
            HttpResponse<String> response = getWithSwaggerCredentials(path);
            assertEquals(200, response.statusCode());
            assertTrue(response.headers().firstValue("Content-Type").orElse("")
                    .startsWith(path.endsWith(".css") ? "text/css" : "text/html"));
            assertTrue(!response.body().isBlank());
        }
        assertEquals(404, getWithSwaggerCredentials("/android-javadoc/enterprise-messages.apk").statusCode());

        FileSystemUtils.deleteRecursively(ANDROID_DOCS);
        Files.createDirectories(ANDROID_DOCS);
        Files.writeString(ANDROID_DOCS.resolve("index.html"), "<html>Updated Android documentation</html>");
        HttpResponse<String> updated = getWithSwaggerCredentials("/android-javadoc/index.html");
        assertEquals(200, updated.statusCode());
        assertEquals("<html>Updated Android documentation</html>", updated.body());
    }

    private HttpResponse<String> getWithSwaggerCredentials(String path) throws Exception {
        return getWithBasicCredentials(path, "swagger:test-swagger-password");
    }

    private HttpResponse<String> getWithBasicCredentials(String path, String usernameAndPassword)
            throws Exception {
        String credentials = Base64.getEncoder()
                .encodeToString(usernameAndPassword.getBytes(StandardCharsets.UTF_8));
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(getBaseUrl() + path))
                .header("Authorization", "Basic " + credentials)
                .GET()
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
