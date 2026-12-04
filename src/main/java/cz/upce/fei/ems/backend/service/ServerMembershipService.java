package cz.upce.fei.ems.backend.service;

import cz.upce.fei.ems.backend.domain.AppUser;
import cz.upce.fei.ems.backend.domain.Channel;
import cz.upce.fei.ems.backend.domain.MessageServerMember;
import cz.upce.fei.ems.backend.domain.MessageServerRole;
import cz.upce.fei.ems.backend.dto.ServerMemberResponseDto;
import cz.upce.fei.ems.backend.repository.AppUserRepository;
import cz.upce.fei.ems.backend.repository.ChannelMemberRepository;
import cz.upce.fei.ems.backend.repository.ChannelRepository;
import cz.upce.fei.ems.backend.repository.MessageServerRepository;
import cz.upce.fei.ems.backend.repository.ServerMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implements server membership changes and role authorization.
 */

@Service
@RequiredArgsConstructor
public class ServerMembershipService {

    private final ServerMemberRepository serverMemberRepository;
    private final AppUserRepository appUserRepository;
    private final MessageServerRepository messageServerRepository;
    private final ChannelRepository channelRepository;
    private final ChannelMemberRepository channelMemberRepository;
    private final MessageServerService serverService;

    /**
     * Lists server members after confirming that the requester belongs to the server.
     *
     * @throws SecurityException when the requester is not a member of the server
     */
    public List<ServerMemberResponseDto> getServerMembers(Long serverId, String username) {
        Long requesterId = appUserRepository.findByUsername(username)
                .map(AppUser::getId)
                .orElseThrow(() -> new SecurityException("You are not a member of this server."));
        if (!serverMemberRepository.existsByServerIdAndUserId(serverId, requesterId)) {
            throw new SecurityException("You are not a member of this server.");
        }

        return serverMemberRepository.findByServerId(serverId).stream()
                .map(ServerMemberResponseDto::fromEntity)
                .toList();
    }

    /**
     * Adds an existing account to a server after checking administrator authority.
     * A missing role defaults to {@link MessageServerRole#MEMBER}.
     *
     * @throws SecurityException when the actor is not an administrator
     * @throws IllegalArgumentException when the target account does not exist
     * @throws IllegalStateException when the target is already a member
     */
    @Transactional
    public void addMemberToServer(Long serverId, Long targetUserId, MessageServerRole role, String adminUsername) {
        if (!serverService.isUserAdmin(serverId, adminUsername)) {
            throw new SecurityException("Only server administrators can add members.");
        }

        if (!appUserRepository.existsById(targetUserId)) {
            throw new IllegalArgumentException("Target user with ID " + targetUserId + " not found");
        }

        if (serverMemberRepository.findByServerIdAndUserId(serverId, targetUserId).isPresent()) {
            throw new IllegalStateException("User is already a member of this server.");
        }

        MessageServerMember member = new MessageServerMember();
        member.setServerId(serverId);
        member.setUserId(targetUserId);
        member.setRole(role != null ? role : MessageServerRole.MEMBER);

        serverMemberRepository.save(member);
    }

    /**
     * Removes an existing member and their channel memberships after checking administrator authority;
     * missing rows are a no-op.
     *
     * @throws SecurityException when the actor is not an administrator
     */
    @Transactional
    public void removeMemberFromServer(Long serverId, Long targetUserId, String adminUsername) {
        if (!messageServerRepository.existsById(serverId)) {
            return;
        }

        MessageServerMember member = serverMemberRepository.findByServerIdAndUserId(serverId, targetUserId)
                .orElse(null);
        if (member == null) {
            return;
        }

        if (!serverService.isUserAdmin(serverId, adminUsername)) {
            throw new SecurityException("Only server administrators can remove members.");
        }

        for (Channel channel : channelRepository.findByServerIdOrderByNameAsc(serverId)) {
            channelMemberRepository.deleteByChannelIdAndUserId(channel.getId(), targetUserId);
        }
        serverMemberRepository.delete(member);
    }

    /**
     * Changes a member role after checking administrator authority.
     *
     * @throws SecurityException when the actor is not an administrator
     * @throws IllegalArgumentException when the target has no membership in the server
     */
    @Transactional
    public void updateMemberRole(Long serverId, Long targetUserId, MessageServerRole newRole, String adminUsername) {
        if (!isUserAdmin(serverId, adminUsername)) {
            throw new SecurityException("Only server administrators can change member roles.");
        }

        MessageServerMember member = serverMemberRepository.findByServerIdAndUserId(serverId, targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("User is not a member of this server."));

        member.setRole(newRole);
        serverMemberRepository.save(member);
    }

    /** @return whether the named user has administrator membership in the given server */
    public boolean isUserAdmin(Long serverId, String username) {
        AppUser user = appUserRepository.findByUsername(username).orElse(null);
        if (user == null) {
            return false;
        }

        return serverMemberRepository.findByServerIdAndUserId(serverId, user.getId())
                .map(member -> member.getRole() == MessageServerRole.ADMINISTRATOR)
                .orElse(false);
    }
}
