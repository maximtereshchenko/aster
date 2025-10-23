package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.core.api.command.Connection;
import com.github.maximtereshchenko.aster.core.api.event.AsterEvent;
import io.helidon.common.buffers.BufferData;
import io.helidon.websocket.WsCloseCodes;
import io.helidon.websocket.WsSession;

final class WebsocketConnection implements Connection {

    private final WsSession session;
    private final ProtobufConverter protobufConverter;

    WebsocketConnection(WsSession session, ProtobufConverter protobufConverter) {
        this.session = session;
        this.protobufConverter = protobufConverter;
    }

    @Override
    public void close() {
        session.close(WsCloseCodes.NORMAL_CLOSE, "Session ended");
    }

    @Override
    public void accept(AsterEvent asterEvent) {
        session.send(
            BufferData.create(protobufConverter.eventResponse(asterEvent).toByteArray()),
            true
        );
    }
}
