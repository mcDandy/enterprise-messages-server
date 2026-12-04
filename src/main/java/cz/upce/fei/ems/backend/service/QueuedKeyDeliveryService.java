package cz.upce.fei.ems.backend.service;

import cz.upce.fei.ems.backend.net.protocol.Packet;
import cz.upce.fei.ems.backend.net.protocol.PacketCodec;
import cz.upce.fei.ems.backend.net.protocol.PacketDispatcher;
import cz.upce.fei.ems.backend.net.protocol.PacketType;
import cz.upce.fei.ems.backend.queue.PostgresUserQueue;
import cz.upce.fei.ems.backend.queue.QueuedPacket;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.socket.WebSocketSession;

import java.nio.ByteBuffer;
import java.util.HexFormat;

/**
 * Sends queued packets and commits queue removal only after acknowledgement.
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class QueuedKeyDeliveryService {
    private final PostgresUserQueue userQueue;
    private final PacketCodec packetCodec;
    private final PacketDispatcher dispatcher;
    private final ChannelMemberProgressService channelMemberProgressService;

    /**
     * Sends the current queue head without deleting it; a later client acknowledgement removes it.
     * A failed send leaves the packet available for retry.
     *
     * @param recipientUserId queue owner
     * @param username        recipient name used for diagnostics
     * @param session         active recipient WebSocket session
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void sendNextQueuedPacket(long recipientUserId, String username, WebSocketSession session) {
        if (session == null || !session.isOpen()) {
            return;
        }
        var pendingPackets = userQueue.peekFirstForUser(recipientUserId);
        if (pendingPackets.isEmpty()) {
            return;
        }

        QueuedPacket pending = pendingPackets.getFirst();
        try {
            Packet packet = packetCodec.decode(ByteBuffer.wrap(pending.frame()));
            dispatcher.sendTo(session, packet);
            log.debug(
                    "Packet sent from user queue: userId={}, " +
                            "username={}, quemessageId={}, frameLength={} bytes, frame(hex)={}",
                    recipientUserId, username, pending.messageId(), pending.frame().length,
                    HexFormat.of().formatHex(pending.frame())
            );
        } catch (Exception e) {
            // Leave the row in the queue so a later delivery attempt can retry it.
            log.warn("Could not dispatch queued packet {} to {}", pending.messageId(), username, e);
        }
    }

    /**
     * Removes the acknowledged queue head, advances delivered progress for chat messages, then
     * sends the next queue head after the acknowledgement transaction commits.
     *
     * @param recipientUserId queue owner and message recipient
     * @param username        recipient name used for diagnostics
     * @param session         active recipient session for the next packet
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void acknowledgeAndSendNext(long recipientUserId, String username, WebSocketSession session) {
        var acknowledgedPacket = userQueue.acknowledgeFirstPacketForUser(recipientUserId);
        if (acknowledgedPacket.isEmpty()) {
            log.debug("Ignoring acknowledgment from {} with an empty packet queue", username);
            return;
        }

        QueuedPacket acknowledged = acknowledgedPacket.get();
        Packet packet = packetCodec.decode(ByteBuffer.wrap(acknowledged.frame()));
        if (PacketType.fromCode(packet.getType()) == PacketType.CHAT_MESSAGE_ENC) {
            if (acknowledged.applicationMessageId() == null) {
                log.debug(
                        "Acknowledged legacy chat packet {} without an application message ID",
                        acknowledged.messageId()
                );
            } else {
                boolean updated = channelMemberProgressService.markAsDelivered(
                        acknowledged.applicationMessageId(), recipientUserId);
                if (!updated) {
                    // The member or message may have been deleted while this packet was pending.
                    log.debug("Could not update delivered progress for queued packet {}: message or membership missing",
                            acknowledged.messageId());
                }
            }
        }
        runAfterCommit(() -> sendNextQueuedPacket(recipientUserId, username, session));
    }

    private void runAfterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }
}
