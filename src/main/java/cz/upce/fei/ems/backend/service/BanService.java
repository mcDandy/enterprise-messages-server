package cz.upce.fei.ems.backend.service;

import cz.upce.fei.ems.backend.domain.AppUser;
import cz.upce.fei.ems.backend.net.session.SessionRegistry;
import cz.upce.fei.ems.backend.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Applies global bans and disconnects active sessions belonging to banned users.
 */

@Service
@RequiredArgsConstructor
public class BanService {

    private final AppUserRepository appUserRepository;
    private final SessionRegistry sessionRegistry;

    /**
     * Globally bans a non-admin account and closes its active WebSocket session.
     *
     * @param adminUserId  account ID of the acting main administrator
     * @param targetUserId account ID to ban
     * @throws SecurityException     when the actor is not a main administrator
     * @throws IllegalStateException when the actor targets themself or another main administrator
     */
    @Transactional
    public void banUserGlobally(Long adminUserId, Long targetUserId) {
        AppUser admin = appUserRepository.findById(adminUserId)
                .orElseThrow(() -> new IllegalArgumentException("Admin user not found"));

        if (!admin.isMainAdmin()) {
            throw new SecurityException("Only main admin can ban users globally.");
        }

        if (admin.getId().equals(targetUserId)) {
            throw new IllegalStateException("You cannot ban yourself.");
        }

        AppUser targetUser = appUserRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("Target user not found"));

        if (targetUser.isMainAdmin()) {
            throw new IllegalStateException("Cannot ban another main admin.");
        }

        targetUser.setBanned(true);
        appUserRepository.save(targetUser);

        sessionRegistry.removeAndCloseSession(targetUser.getUsername());
    }

    /**
     * Clears a global ban after verifying the actor is a main administrator.
     *
     * @param adminUserId  account ID of the acting main administrator
     * @param targetUserId account ID to unban
     * @throws SecurityException when the actor is not a main administrator
     */
    @Transactional
    public void unbanUserGlobally(Long adminUserId, Long targetUserId) {
        AppUser admin = appUserRepository.findById(adminUserId)
                .orElseThrow(() -> new IllegalArgumentException("Admin user not found"));

        if (!admin.isMainAdmin()) {
            throw new SecurityException("Only main admin can unban users globally.");
        }

        AppUser targetUser = appUserRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("Target user not found"));

        targetUser.setBanned(false);
        appUserRepository.save(targetUser);
    }
}
