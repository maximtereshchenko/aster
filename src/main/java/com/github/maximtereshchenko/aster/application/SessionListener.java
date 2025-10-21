package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.core.api.AsterCoreModule;
import com.github.maximtereshchenko.aster.core.generated.CommandRequest;
import com.google.protobuf.InvalidProtocolBufferException;
import io.helidon.common.buffers.BufferData;
import io.helidon.websocket.WsListener;
import io.helidon.websocket.WsSession;

import java.io.UncheckedIOException;

final class SessionListener implements WsListener {

    private final AsterCoreModule module;
    private final Converter converter;

    SessionListener(AsterCoreModule module, Converter converter) {
        this.module = module;
        this.converter = converter;
    }

    @Override
    public void onMessage(WsSession session, BufferData buffer, boolean last) {
        try {
            module.execute(
                converter.asterCommand(
                    CommandRequest.parseFrom(buffer.readBytes()),
                    new WebsocketConnection(session, converter)
                )
            );
        } catch (InvalidProtocolBufferException e) {
            throw new UncheckedIOException(e);
        }
    }
}
