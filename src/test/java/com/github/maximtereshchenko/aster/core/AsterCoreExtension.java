package com.github.maximtereshchenko.aster.core;

import com.github.maximtereshchenko.aster.core.api.port.Guard;
import com.github.maximtereshchenko.aster.core.domain.AsterCoreFacade;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

import java.util.UUID;

final class AsterCoreExtension implements ParameterResolver {

    private final ExtensionContext.Namespace namespace =
        ExtensionContext.Namespace.create(AsterCoreExtension.class);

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
        var module = new AsterCoreFacade(guard);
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
