package com.github.maximtereshchenko.aster;

import com.github.maximtereshchenko.aster.domain.AsterFacade;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

import java.util.UUID;

final class AsterExtension implements ParameterResolver {

    @Override
    public boolean supportsParameter(
        ParameterContext parameterContext,
        ExtensionContext extensionContext
    ) {
        return parameterContext.getParameter().getType() == Session.class;
    }

    @Override
    public Object resolveParameter(
        ParameterContext parameterContext,
        ExtensionContext extensionContext
    ) {
        var sessionId = uuid(1);
        var firstPlayerId = uuid(2);
        var secondPlayerId = uuid(3);
        var module = new AsterFacade();
        module.createSession(sessionId, firstPlayerId, secondPlayerId);
        var first = new Player(sessionId, firstPlayerId, module);
        var second = new Player(sessionId, secondPlayerId, module);
        first.subscribe();
        second.subscribe();
        return new Session(sessionId, first, second);
    }

    private UUID uuid(int index) {
        return UUID.fromString("00000000-0000-0000-0000-%012d".formatted(index));
    }
}
