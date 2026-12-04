package cz.upce.fei.ems.backend.service;

import cz.upce.fei.ems.backend.domain.AppUser;
import cz.upce.fei.ems.backend.domain.Channel;
import cz.upce.fei.ems.backend.dto.ChannelResponseDto;
import cz.upce.fei.ems.backend.dto.CreateChannelRequestDto;
import cz.upce.fei.ems.backend.dto.UpdateChannelRequestDto;
import cz.upce.fei.ems.backend.repository.AppUserRepository;
import cz.upce.fei.ems.backend.repository.ChannelMemberRepository;
import cz.upce.fei.ems.backend.repository.ChannelRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChannelServiceUnitTest {

    @Mock
    private ChannelRepository channelRepository;
    @Mock
    private ChannelMemberRepository channelMemberRepository;
    @Mock
    private AppUserRepository appUserRepository;
    @Mock
    private MessageServerService serverService;
    @Mock
    private ChannelDeletionService channelDeletionService;
    @InjectMocks
    private ChannelService channelService;

    private AppUser user;
    private Channel channel;

    @BeforeEach
    void setUp() {
        user = new AppUser();
        user.setId(1L);
        user.setUsername("testuser");

        channel = new Channel();
        channel.setId(10L);
        channel.setServerId(100L);
        channel.setName("general");
    }

    @Test
    void testGetChannelById() {
        when(channelRepository.findById(10L)).thenReturn(Optional.of(channel));
        when(appUserRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(channelMemberRepository.existsByChannelIdAndUserId(10L, 1L)).thenReturn(true);
        ChannelResponseDto found = channelService.getChannelById(10L, "testuser").orElseThrow();
        assertEquals("general", found.getName());
    }

    @Test
    void testGetChannelByIdForbiddenForNonMember() {
        when(channelRepository.findById(10L)).thenReturn(Optional.of(channel));
        when(appUserRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(channelMemberRepository.existsByChannelIdAndUserId(10L, 1L)).thenReturn(false);

        assertThrows(SecurityException.class, () -> channelService.getChannelById(10L, "testuser"));
    }

    @Test
    void testCreateChannelSuccess() {
        CreateChannelRequestDto request = new CreateChannelRequestDto();
        request.setName("new-channel");

        when(serverService.isUserAdmin(100L, "testuser")).thenReturn(true);
        when(channelRepository.existsByServerIdAndName(100L, "new-channel")).thenReturn(false);
        when(appUserRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(channelRepository.save(any())).thenReturn(channel);

        ChannelResponseDto created = channelService.createChannel(100L, request, "testuser");

        assertNotNull(created);
        verify(channelRepository).save(any());
        verify(channelMemberRepository).save(any());
    }

    @Test
    void testCreateChannelForbidden() {
        CreateChannelRequestDto request = new CreateChannelRequestDto();
        when(serverService.isUserAdmin(100L, "testuser")).thenReturn(false);
        assertThrows(
                SecurityException.class
                , () -> channelService.createChannel(100L, request, "testuser")
        );
    }

    @Test
    void testUpdateChannelSuccess() {
        UpdateChannelRequestDto request = new UpdateChannelRequestDto();
        request.setName("updated-name");

        when(channelRepository.findById(10L)).thenReturn(Optional.of(channel));
        when(serverService.isUserAdmin(100L, "testuser")).thenReturn(true);
        when(channelRepository.save(any())).thenReturn(channel);

        ChannelResponseDto updated = channelService
                .updateChannel(10L, request, "testuser").orElseThrow();

        assertNotNull(updated);
        assertEquals("updated-name", updated.getName());
    }

    @Test
    void testDeleteChannelSuccess() {
        when(channelRepository.findById(10L)).thenReturn(Optional.of(channel));
        when(serverService.isUserAdmin(100L, "testuser")).thenReturn(true);

        channelService.deleteChannel(10L, "testuser");

        verify(channelDeletionService).deleteChannel(channel);
    }
}
