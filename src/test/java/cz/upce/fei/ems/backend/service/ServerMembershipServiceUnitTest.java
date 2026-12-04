package cz.upce.fei.ems.backend.service;

import cz.upce.fei.ems.backend.domain.AppUser;
import cz.upce.fei.ems.backend.domain.Channel;
import cz.upce.fei.ems.backend.domain.MessageServerMember;
import cz.upce.fei.ems.backend.domain.MessageServerRole;
import cz.upce.fei.ems.backend.repository.AppUserRepository;
import cz.upce.fei.ems.backend.repository.ChannelMemberRepository;
import cz.upce.fei.ems.backend.repository.ChannelRepository;
import cz.upce.fei.ems.backend.repository.MessageServerRepository;
import cz.upce.fei.ems.backend.repository.ServerMemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServerMembershipServiceUnitTest {

    @Mock
    private ServerMemberRepository serverMemberRepository;
    @Mock
    private AppUserRepository appUserRepository;
    @Mock
    private MessageServerRepository messageServerRepository;
    @Mock
    private ChannelRepository channelRepository;
    @Mock
    private ChannelMemberRepository channelMemberRepository;
    @Mock
    private MessageServerService serverService;

    @InjectMocks
    private ServerMembershipService serverMembershipService;

    @Test
    void testAddMemberSuccess() {
        when(serverService.isUserAdmin(10L, "admin")).thenReturn(true);
        when(appUserRepository.existsById(2L)).thenReturn(true);
        when(serverMemberRepository.findByServerIdAndUserId(10L, 2L)).thenReturn(Optional.empty());

        serverMembershipService.addMemberToServer(10L, 2L, MessageServerRole.MEMBER, "admin");

        verify(serverMemberRepository).save(any());
    }

    @Test
    void testUpdateRoleSuccess() {
        AppUser admin = new AppUser();
        admin.setId(1L);
        when(appUserRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        MessageServerMember adminMember = new MessageServerMember();
        adminMember.setRole(MessageServerRole.ADMINISTRATOR);
        when(serverMemberRepository.findByServerIdAndUserId(10L, 1L)).thenReturn(Optional.of(adminMember));

        MessageServerMember targetMember = new MessageServerMember();
        when(serverMemberRepository.findByServerIdAndUserId(10L, 2L)).thenReturn(Optional.of(targetMember));

        serverMembershipService.updateMemberRole(10L, 2L, MessageServerRole.ADMINISTRATOR, "admin");

        assertEquals(MessageServerRole.ADMINISTRATOR, targetMember.getRole());
        verify(serverMemberRepository).save(targetMember);
    }

    @Test
    void getServerMembersRejectsNonMemberBeforeListingMemberships() {
        AppUser outsider = new AppUser();
        outsider.setId(8L);
        when(appUserRepository.findByUsername("outsider")).thenReturn(Optional.of(outsider));
        when(serverMemberRepository.existsByServerIdAndUserId(10L, 8L)).thenReturn(false);

        assertThrows(SecurityException.class, () -> serverMembershipService.getServerMembers(10L, "outsider"));

        verify(serverMemberRepository, never()).findByServerId(10L);
    }

    @Test
    void removingServerMemberAlsoRemovesTheirMembershipFromEveryChannel() {
        MessageServerMember target = new MessageServerMember();
        target.setServerId(10L);
        target.setUserId(2L);
        when(messageServerRepository.existsById(10L)).thenReturn(true);
        when(serverMemberRepository.findByServerIdAndUserId(10L, 2L)).thenReturn(Optional.of(target));
        when(serverService.isUserAdmin(10L, "admin")).thenReturn(true);
        Channel firstChannel = new Channel();
        firstChannel.setId(100L);
        Channel secondChannel = new Channel();
        secondChannel.setId(101L);
        when(channelRepository.findByServerIdOrderByNameAsc(10L)).thenReturn(List.of(firstChannel, secondChannel));

        serverMembershipService.removeMemberFromServer(10L, 2L, "admin");

        InOrder removalOrder = inOrder(channelMemberRepository, serverMemberRepository);
        removalOrder.verify(channelMemberRepository).deleteByChannelIdAndUserId(100L, 2L);
        removalOrder.verify(channelMemberRepository).deleteByChannelIdAndUserId(101L, 2L);
        removalOrder.verify(serverMemberRepository).delete(target);
    }
}
