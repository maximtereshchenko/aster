package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.queue.generated.QueueRequest;
import com.github.maximtereshchenko.aster.queue.generated.SessionCreatedResponse;
import com.google.protobuf.InvalidProtocolBufferException;
import io.helidon.common.buffers.BufferData;
import io.helidon.websocket.WsCloseCodes;
import io.helidon.websocket.WsListener;
import io.helidon.websocket.WsSession;

import java.io.UncheckedIOException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

final class QueuingPlayer implements WsListener {

    private final UUID id;
    private final AtomicReference<WsSession> session;
    private final AtomicReference<UUID> sessionId;

    QueuingPlayer(UUID id) {
        this.id = id;
        this.session = new AtomicReference<>();
        this.sessionId = new AtomicReference<>();
    }

    @Override
    public void onMessage(WsSession session, BufferData buffer, boolean last) {
        try {
            sessionId.set(
                UUID.fromString(
                    SessionCreatedResponse.parseFrom(buffer.readBytes())
                        .getSessionId()
                )
            );
        } catch (InvalidProtocolBufferException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void onClose(WsSession session, int status, String reason) {
        this.session.set(null);
    }

    @Override
    public void onOpen(WsSession session) {
        this.session.set(session);
    }

    UUID id() {
        return id;
    }

    void queue() {
        session.get()
            .send(
                BufferData.create(
                    QueueRequest.newBuilder()
                        .setPlayerId(id.toString())
                        .build()
                        .toByteArray()
                ),
                true
            );
    }

    void dequeue() {
        session.get()
            .close(WsCloseCodes.NORMAL_CLOSE, "");
    }

    boolean isConnected() {
        return session.get() != null;
    }

    UUID sessionId() {
        return sessionId.get();
    }
}
