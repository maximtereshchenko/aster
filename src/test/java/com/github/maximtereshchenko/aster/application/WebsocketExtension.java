package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.Identifiers;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

final class WebsocketExtension implements ParameterResolver {

    private final ExtensionContext.Namespace namespace =
        ExtensionContext.Namespace.create(WebsocketExtension.class);

    @Override
    public boolean supportsParameter(
        ParameterContext parameterContext,
        ExtensionContext extensionContext
    ) {
        var type = parameterContext.getParameter().getType();
        return type == Player.class || type == Identifiers.class;
    }

    @Override
    public Object resolveParameter(
        ParameterContext parameterContext,
        ExtensionContext extensionContext
    ) {
        var store = extensionContext.getStore(namespace);
        var identifiers = store.getOrComputeIfAbsent(
            Identifiers.class,
            guardKey -> new Identifiers(),
            Identifiers.class
        );
        if (parameterContext.getParameter().getType() == Identifiers.class) {
            return identifiers;
        }
        return new Player(identifiers.next());
    }
}
