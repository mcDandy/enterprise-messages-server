package cz.upce.fei.ems.backend.wss;

import cz.upce.fei.ems.backend.domain.AppUser;
import org.junit.jupiter.api.Test;
import org.springframework.web.socket.WebSocketSession;

import java.net.http.HttpResponse;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BannedUserWebSocketIntegrationTest extends BaseWssIntegrationTest {

    @Test
    void banningUserClosesTheirSessionAndBlocksExistingCredentials() throws Exception {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String adminUsername = "ban_ws_admin_" + suffix;
        String targetUsername = "ban_ws_user_" + suffix;
        String adminToken = loginAndGetToken(adminUsername, "Password123!");
        String targetToken = loginAndGetToken(targetUsername, "Password123!");

        AppUser admin = userRepository.findByUsername(adminUsername).orElseThrow();
        admin.setMainAdmin(true);
        userRepository.save(admin);
        Long targetId = userRepository.findByUsername(targetUsername).orElseThrow().getId();

        TestWebSocketClient client = createConnectedClient(targetToken);
        WebSocketSession serverSession = sessionRegistry.getSession(targetUsername);
        assertNotNull(serverSession);
        assertTrue(serverSession.isOpen());

        HttpResponse<String> banResponse = post("/api/admin/users/" + targetId + "/ban", adminToken, null);

        assertEquals(200, banResponse.statusCode(), banResponse.body());
        assertFalse(serverSession.isOpen(), "Banning a user should close their active WebSocket session");
        assertNull(sessionRegistry.getSession(targetUsername));
        assertEquals(401, get("/api/users/me", targetToken).statusCode(),
                "A banned user's existing JWT must not authorize HTTP requests");
        assertThrows(Exception.class, () -> createConnectedClient(targetToken),
                "A banned user must not be able to establish a new WebSocket session");

        if (client.getSession().isOpen()) {
            client.getSession().close();
        }
    }
}
