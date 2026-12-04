package cz.upce.fei.ems.backend.integration;

import cz.upce.fei.ems.backend.domain.ChannelMember;
import cz.upce.fei.ems.backend.domain.MessageServerRole;
import cz.upce.fei.ems.backend.domain.MessageServerType;
import cz.upce.fei.ems.backend.dto.AddMemberRequestDto;
import cz.upce.fei.ems.backend.dto.CreateChannelRequestDto;
import cz.upce.fei.ems.backend.dto.CreateServerRequestDto;
import cz.upce.fei.ems.backend.dto.UpdateMemberRoleRequestDto;
import cz.upce.fei.ems.backend.repository.ChannelMemberRepository;
import cz.upce.fei.ems.backend.repository.ServerMemberRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.JsonNode;

import java.net.http.HttpResponse;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class ServerMembershipRestApiIntegrationTest extends BaseRestApiIntegrationTest {

    @Autowired
    private ChannelMemberRepository channelMemberRepository;

    @Autowired
    private ServerMemberRepository serverMemberRepository;

    @Test
    void shouldAddAndRemoveMember() throws Exception {
        String adminToken = loginAndGetToken("srv_admin", "Password123!");
        loginAndGetToken("srv_user", "Password123!");
        Long userId = userRepository.findByUsername("srv_user").orElseThrow().getId();

        // Create server
        CreateServerRequestDto serverReq = new CreateServerRequestDto();
        serverReq.setName("Srv Membership Server");
        serverReq.setType(MessageServerType.ORGANIZATION);
        HttpResponse<String> serverResp = post("/api/servers", adminToken, serverReq);
        Long serverId = objectMapper.readTree(serverResp.body()).get("id").asLong();

        // Add member
        AddMemberRequestDto addReq = new AddMemberRequestDto();
        addReq.setUserId(userId);
        addReq.setRole(MessageServerRole.MEMBER);
        HttpResponse<String> addResp = post("/api/servers/" + serverId + "/members", adminToken, addReq);
        assertEquals(200, addResp.statusCode());

        // Check members
        HttpResponse<String> getResp = get("/api/servers/" + serverId + "/members", adminToken);
        JsonNode node = objectMapper.readTree(getResp.body());
        assertTrue(node.isArray());
        boolean found = false;
        for (JsonNode member : node) {
            if (member.get("userId").asLong() == userId) {
                found = true;
                assertEquals(MessageServerRole.MEMBER.toString(), member.get("role").asText());
                break;
            }
        }
        assertTrue(found);

        // Update role
        UpdateMemberRoleRequestDto updateReq = new UpdateMemberRoleRequestDto();
        updateReq.setRole(MessageServerRole.ADMINISTRATOR);
        HttpResponse<String> updateResp = put("/api/servers/" + serverId + "/members/" + userId + "/role", adminToken, updateReq);
        assertEquals(200, updateResp.statusCode());

        // Check members again
        HttpResponse<String> getResp2 = get("/api/servers/" + serverId + "/members", adminToken);
        JsonNode node2 = objectMapper.readTree(getResp2.body());
        for (JsonNode member : node2) {
            if (member.get("userId").asLong() == userId) {
                assertEquals(MessageServerRole.ADMINISTRATOR.toString(), member.get("role").asText());
                break;
            }
        }

        // Remove member
        HttpResponse<String> removeResp = delete("/api/servers/" + serverId + "/members/" + userId, adminToken);
        assertNoContent(removeResp);
        assertNoContent(delete("/api/servers/" + serverId + "/members/" + userId, adminToken));
    }

    @Test
    void shouldForbidNonMemberFromListingServerMembers() throws Exception {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String adminToken = loginAndGetToken("srv_list_admin_" + suffix, "Password123!");
        String outsiderToken = loginAndGetToken("srv_list_outsider_" + suffix, "Password123!");

        CreateServerRequestDto serverRequest = new CreateServerRequestDto();
        serverRequest.setName("Server member list " + suffix);
        serverRequest.setType(MessageServerType.ORGANIZATION);
        HttpResponse<String> serverResponse = post("/api/servers", adminToken, serverRequest);
        Long serverId = objectMapper.readTree(serverResponse.body()).get("id").asLong();

        HttpResponse<String> response = get("/api/servers/" + serverId + "/members", outsiderToken);

        assertEquals(403, response.statusCode(), response.body());
    }

    @Test
    void removingMissingServerMemberReturnsNoContent() throws Exception {
        String adminToken = loginAndGetToken("srv_missing_admin", "Password123!");
        CreateServerRequestDto serverRequest = new CreateServerRequestDto();
        serverRequest.setName("Missing Member Server");
        serverRequest.setType(MessageServerType.ORGANIZATION);
        HttpResponse<String> serverResponse = post("/api/servers", adminToken, serverRequest);
        Long serverId = objectMapper.readTree(serverResponse.body()).get("id").asLong();

        HttpResponse<String> response = delete(
                "/api/servers/" + serverId + "/members/999999", adminToken);

        assertNoContent(response);
    }

    @Test
    void deletingOwnServerMembershipRemainsIdempotentAfterAdminAccessIsRemoved() throws Exception {
        String adminToken = loginAndGetToken("srv_self_remove_admin", "Password123!");
        Long adminUserId = userRepository.findByUsername("srv_self_remove_admin").orElseThrow().getId();
        CreateServerRequestDto serverRequest = new CreateServerRequestDto();
        serverRequest.setName("Self Remove Server");
        serverRequest.setType(MessageServerType.ORGANIZATION);
        HttpResponse<String> serverResponse = post("/api/servers", adminToken, serverRequest);
        Long serverId = objectMapper.readTree(serverResponse.body()).get("id").asLong();

        String deletePath = "/api/servers/" + serverId + "/members/" + adminUserId;
        assertNoContent(delete(deletePath, adminToken));
        assertNoContent(delete(deletePath, adminToken));
    }

    @Test
    void removingServerMemberAlsoRemovesTheirChannelMemberships() throws Exception {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String adminUsername = "srv_cleanup_admin_" + suffix;
        String memberUsername = "srv_cleanup_member_" + suffix;
        String adminToken = loginAndGetToken(adminUsername, "Password123!");
        loginAndGetToken(memberUsername, "Password123!");
        Long memberId = userRepository.findByUsername(memberUsername).orElseThrow().getId();

        CreateServerRequestDto serverRequest = new CreateServerRequestDto();
        serverRequest.setName("Server membership cleanup " + suffix);
        serverRequest.setType(MessageServerType.ORGANIZATION);
        HttpResponse<String> serverResponse = post("/api/servers", adminToken, serverRequest);
        Long serverId = objectMapper.readTree(serverResponse.body()).get("id").asLong();

        AddMemberRequestDto addMemberRequest = new AddMemberRequestDto();
        addMemberRequest.setUserId(memberId);
        addMemberRequest.setRole(MessageServerRole.MEMBER);
        assertEquals(200, post("/api/servers/" + serverId + "/members", adminToken, addMemberRequest).statusCode());

        Long firstChannelId = createChannel(serverId, adminToken, "cleanup-first-" + suffix);
        Long secondChannelId = createChannel(serverId, adminToken, "cleanup-second-" + suffix);
        channelMemberRepository.saveAndFlush(channelMember(firstChannelId, memberId));
        channelMemberRepository.saveAndFlush(channelMember(secondChannelId, memberId));

        assertNoContent(delete("/api/servers/" + serverId + "/members/" + memberId, adminToken));

        assertFalse(channelMemberRepository.existsByChannelIdAndUserId(firstChannelId, memberId));
        assertFalse(channelMemberRepository.existsByChannelIdAndUserId(secondChannelId, memberId));
        assertTrue(serverMemberRepository.findByServerIdAndUserId(serverId, memberId).isEmpty());
    }

    private Long createChannel(Long serverId, String adminToken, String name) throws Exception {
        CreateChannelRequestDto request = new CreateChannelRequestDto();
        request.setName(name);
        HttpResponse<String> response = post("/api/servers/" + serverId + "/channels", adminToken, request);
        assertEquals(201, response.statusCode(), response.body());
        return objectMapper.readTree(response.body()).get("id").asLong();
    }

    private static ChannelMember channelMember(Long channelId, Long userId) {
        ChannelMember member = new ChannelMember();
        member.setChannelId(channelId);
        member.setUserId(userId);
        return member;
    }
}
