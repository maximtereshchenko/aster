package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.core.generated.CommandRequest;
import com.github.maximtereshchenko.aster.core.generated.ConnectCommandRequest;
import com.github.maximtereshchenko.aster.core.generated.EventResponse;
import com.google.protobuf.InvalidProtocolBufferException;
import io.helidon.common.buffers.BufferData;
import io.helidon.websocket.WsListener;
import io.helidon.websocket.WsSession;

import java.io.UncheckedIOException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

final class SessionPlayer implements WsListener {

    private final UUID id;
    private final AtomicReference<WsSession> session;
    private final AtomicReference<EventResponse> event;

    SessionPlayer(UUID id) {
        this.id = id;
        this.session = new AtomicReference<>();
        this.event = new AtomicReference<>();
    }

    @Override
    public void onMessage(WsSession session, BufferData buffer, boolean last) {
        try {
            event.set(EventResponse.parseFrom(buffer.readBytes()));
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

    boolean isConnected() {
        return session.get() != null;
    }

    EventResponse event() {
        return event.get();
    }

    void sendConnectCommand(UUID sessionId) {
        session.get()
            .send(
                BufferData.create(
                    CommandRequest.newBuilder()
                        .setConnectCommand(
                            ConnectCommandRequest.newBuilder()
                                .setSessionId(sessionId.toString())
                                .setPlayerId(id.toString())
                                .build()
                        )
                        .build()
                        .toByteArray()
                ),
                true
            );
    }
}
