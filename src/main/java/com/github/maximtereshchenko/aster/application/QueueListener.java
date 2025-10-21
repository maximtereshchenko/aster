package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.queue.api.AsterQueueModule;
import com.github.maximtereshchenko.aster.queue.generated.QueueRequest;
import com.github.maximtereshchenko.aster.queue.generated.SessionCreatedResponse;
import com.google.protobuf.InvalidProtocolBufferException;
import io.helidon.common.buffers.BufferData;
import io.helidon.websocket.WsCloseCodes;
import io.helidon.websocket.WsListener;
import io.helidon.websocket.WsSession;

import java.io.UncheckedIOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

final class QueueListener implements WsListener {

    private final AsterQueueModule module;
    private final Map<WsSession, UUID> playerIds;

    QueueListener(AsterQueueModule module) {
        this.module = module;
        this.playerIds = new ConcurrentHashMap<>();
    }

    @Override
    public void onMessage(WsSession session, BufferData buffer, boolean last) {
        try {
            var playerId = UUID.fromString(
                QueueRequest.parseFrom(buffer.readBytes())
                    .getPlayerId()
            );
            playerIds.put(session, playerId);
            module.queue(playerId, sessionId -> onSessionCreated(session, sessionId));
        } catch (InvalidProtocolBufferException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void onClose(WsSession session, int status, String reason) {
        module.dequeue(playerIds.get(session));
        playerIds.remove(session);
    }

    private void onSessionCreated(WsSession session, UUID sessionId) {
        session.send(
            BufferData.create(
                SessionCreatedResponse.newBuilder()
                    .setSessionId(sessionId.toString())
                    .build()
                    .toByteArray()
            ),
            true
        );
        session.close(WsCloseCodes.NORMAL_CLOSE, "Sent session ID");
    }
}
