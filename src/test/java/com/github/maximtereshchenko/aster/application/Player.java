package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.queue.generated.QueueRequest;
import com.github.maximtereshchenko.aster.queue.generated.SessionCreatedResponse;
import com.google.protobuf.InvalidProtocolBufferException;
import io.helidon.common.buffers.BufferData;
import io.helidon.webclient.websocket.WsClient;
import io.helidon.websocket.WsCloseCodes;
import io.helidon.websocket.WsListener;
import io.helidon.websocket.WsSession;

import java.io.UncheckedIOException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

final class Player {

    private final UUID id;
    private final WsSession session;
    private final AtomicReference<UUID> sessionId;

    private Player(UUID id, WsSession session, AtomicReference<UUID> sessionId) {
        this.id = id;
        this.session = session;
        this.sessionId = sessionId;
    }

    static Player connect(UUID id, WsClient client) {
        var sessionReference = new AtomicReference<WsSession>();
        var sessionId = new AtomicReference<UUID>();
        client.connect(
            "/queue", new WsListener() {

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
                public void onOpen(WsSession session) {
                    sessionReference.set(session);
                }
            }
        );
        await().untilAtomic(sessionReference, session -> assertThat(session).isNotNull());
        return new Player(id, sessionReference.get(), sessionId);
    }

    UUID id() {
        return id;
    }

    void queue() {
        session.send(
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
        session.close(WsCloseCodes.NORMAL_CLOSE, "");
    }

    UUID sessionId() {
        return sessionId.get();
    }
}
