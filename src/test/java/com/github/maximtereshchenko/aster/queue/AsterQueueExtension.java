package com.github.maximtereshchenko.aster.queue;

import com.github.maximtereshchenko.aster.FakeAsterCoreModule;
import com.github.maximtereshchenko.aster.Identifiers;
import com.github.maximtereshchenko.aster.core.api.AsterCoreModule;
import com.github.maximtereshchenko.aster.queue.api.AsterQueueModule;
import com.github.maximtereshchenko.aster.queue.domain.AsterQueueFacade;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;

final class AsterQueueExtension implements ParameterResolver {

    private final ExtensionContext.Namespace namespace =
        ExtensionContext.Namespace.create(AsterQueueExtension.class);

    @Override
    public boolean supportsParameter(
        ParameterContext parameterContext,
        ExtensionContext extensionContext
    ) throws ParameterResolutionException {
        var type = parameterContext.getParameter().getType();
        return type == AsterQueueModule.class ||
                   type == Player.class ||
                   type == FakeAsterCoreModule.class;
    }

    @Override
    public Object resolveParameter(
        ParameterContext parameterContext,
        ExtensionContext extensionContext
    ) throws ParameterResolutionException {
        var store = extensionContext.getStore(namespace);
        var type = parameterContext.getParameter().getType();
        if (type == Player.class) {
            return new Player(
                store.getOrComputeIfAbsent(
                        Identifiers.class,
                        key -> new Identifiers(),
                        Identifiers.class
                    )
                    .next()
            );
        }
        var asterCoreModule = store.getOrComputeIfAbsent(
            FakeAsterCoreModule.class,
            key -> new FakeAsterCoreModule(),
            AsterCoreModule.class
        );
        store.getOrComputeIfAbsent(
            AsterQueueModule.class,
            key -> new AsterQueueFacade(asterCoreModule)
        );
        return store.get(type);
    }
}
