package com.github.maximtereshchenko.aster.core;

import com.github.maximtereshchenko.aster.Identifiers;
import com.github.maximtereshchenko.aster.core.api.port.Guard;
import com.github.maximtereshchenko.aster.core.domain.AsterCoreFacade;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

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
        var guard = store.getOrComputeIfAbsent(
            FakeGuard.class,
            guardKey -> new FakeGuard(),
            Guard.class
        );
        store.getOrComputeIfAbsent(Session.class, sessionKey -> session(guard));
        return store.get(parameterContext.getParameter().getType());
    }

    private Session session(Guard guard) {
        var identifiers = new Identifiers();
        var sessionId = identifiers.next();
        var firstPlayerId = identifiers.next();
        var secondPlayerId = identifiers.next();
        var module = new AsterCoreFacade(guard, throwable -> {});
        module.createSession(sessionId, firstPlayerId, secondPlayerId);
        var first = new Player(sessionId, firstPlayerId, module);
        var second = new Player(sessionId, secondPlayerId, module);
        first.connect();
        second.connect();
        return new Session(sessionId, first, second);
    }
}
