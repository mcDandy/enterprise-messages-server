package cz.upce.fei.ems.backend.integration;

import cz.upce.fei.ems.backend.domain.MessageServerRole;
import cz.upce.fei.ems.backend.domain.MessageServerType;
import cz.upce.fei.ems.backend.dto.AddMemberRequestDto;
import cz.upce.fei.ems.backend.dto.CreateChannelRequestDto;
import cz.upce.fei.ems.backend.dto.CreateServerRequestDto;
import org.junit.jupiter.api.Test;

import java.net.http.HttpResponse;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResourceReadAuthorizationRestApiIntegrationTest extends BaseRestApiIntegrationTest {

    @Test
    void protectsServerAndChannelReadEndpointsByMembership() throws Exception {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String adminToken = loginAndGetToken("resource_admin_" + suffix, "Password123!");
        String serverMemberToken = loginAndGetToken("resource_server_member_" + suffix, "Password123!");
        String outsiderToken = loginAndGetToken("resource_outsider_" + suffix, "Password123!");
        Long serverMemberId = userRepository.findByUsername("resource_server_member_" + suffix)
                .orElseThrow().getId();

        CreateServerRequestDto serverRequest = new CreateServerRequestDto();
        serverRequest.setName("Resource authorization " + suffix);
        serverRequest.setType(MessageServerType.ORGANIZATION);
        HttpResponse<String> serverResponse = post("/api/servers", adminToken, serverRequest);
        Long serverId = objectMapper.readTree(serverResponse.body()).get("id").asLong();

        AddMemberRequestDto addServerMember = new AddMemberRequestDto();
        addServerMember.setUserId(serverMemberId);
        addServerMember.setRole(MessageServerRole.MEMBER);
        assertEquals(200, post("/api/servers/" + serverId + "/members", adminToken, addServerMember)
                .statusCode());

        CreateChannelRequestDto channelRequest = new CreateChannelRequestDto();
        channelRequest.setName("resource-channel-" + suffix);
        HttpResponse<String> channelResponse = post(
                "/api/servers/" + serverId + "/channels", adminToken, channelRequest);
        Long channelId = objectMapper.readTree(channelResponse.body()).get("id").asLong();

        assertEquals(200, get("/api/servers/" + serverId + "/channels", adminToken).statusCode());
        assertEquals(200, get("/api/servers/" + serverId + "/channels", serverMemberToken).statusCode());
        assertEquals(403, get("/api/servers/" + serverId + "/channels", outsiderToken).statusCode());

        assertEquals(200, get("/api/channels/" + channelId, adminToken).statusCode());
        assertEquals(403, get("/api/channels/" + channelId, serverMemberToken).statusCode());
        assertEquals(403, get("/api/channels/" + channelId, outsiderToken).statusCode());

        assertEquals(200, get("/api/channels/" + channelId + "/keys", adminToken).statusCode());
        assertEquals(403, get("/api/channels/" + channelId + "/keys", serverMemberToken).statusCode());
        assertEquals(403, get("/api/channels/" + channelId + "/keys", outsiderToken).statusCode());

        assertEquals(200, get("/api/servers/" + serverId, adminToken).statusCode());
        assertEquals(200, get("/api/servers/" + serverId, serverMemberToken).statusCode());
        assertEquals(403, get("/api/servers/" + serverId, outsiderToken).statusCode());
    }
}
