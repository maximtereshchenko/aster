package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.core.api.AsterCoreModule;
import com.github.maximtereshchenko.aster.core.generated.CommandRequest;
import com.google.protobuf.InvalidProtocolBufferException;
import io.helidon.common.buffers.BufferData;
import io.helidon.websocket.WsListener;
import io.helidon.websocket.WsSession;

import java.io.UncheckedIOException;

final class SessionListener implements WsListener {

    private final AsterCoreModule asterCoreModule;
    private final ProtobufConverter protobufConverter;

    SessionListener(AsterCoreModule asterCoreModule, ProtobufConverter protobufConverter) {
        this.asterCoreModule = asterCoreModule;
        this.protobufConverter = protobufConverter;
    }

    @Override
    public void onMessage(WsSession session, BufferData buffer, boolean last) {
        try {
            asterCoreModule.execute(
                protobufConverter.asterCommand(
                    CommandRequest.parseFrom(buffer.readBytes()),
                    new WebsocketConnection(session, protobufConverter)
                )
            );
        } catch (InvalidProtocolBufferException e) {
            throw new UncheckedIOException(e);
        }
    }
}
