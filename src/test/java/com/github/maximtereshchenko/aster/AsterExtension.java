package com.github.maximtereshchenko.aster;

import com.github.maximtereshchenko.aster.api.port.Guard;
import com.github.maximtereshchenko.aster.domain.AsterFacade;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

import java.util.UUID;

final class AsterExtension implements ParameterResolver {

    private final ExtensionContext.Namespace namespace =
        ExtensionContext.Namespace.create(AsterExtension.class);

    @Override
    public boolean supportsParameter(
        ParameterContext parameterContext,
        ExtensionContext extensionContext
    ) {
        var type = parameterContext.getParameter().getType();
        return type == Session.class || type == FakeGuard.class;
    }

    @Override
    public Object resolveParameter(
        ParameterContext parameterContext,
        ExtensionContext extensionContext
    ) {
        var store = extensionContext.getStore(namespace);
        var guard = store.computeIfAbsent(
            FakeGuard.class,
            guardKey -> new FakeGuard(),
            Guard.class
        );
        store.computeIfAbsent(Session.class, sessionKey -> session(guard));
        return store.get(parameterContext.getParameter().getType());
    }

    private Session session(Guard guard) {
        var sessionId = uuid(1);
        var firstPlayerId = uuid(2);
        var secondPlayerId = uuid(3);
        var module = new AsterFacade(guard);
        module.createSession(sessionId, firstPlayerId, secondPlayerId);
        var first = new Player(sessionId, firstPlayerId, module);
        var second = new Player(sessionId, secondPlayerId, module);
        first.connect();
        second.connect();
        return new Session(sessionId, first, second);
    }

    private UUID uuid(int index) {
        return UUID.fromString("00000000-0000-0000-0000-%012d".formatted(index));
    }
}
