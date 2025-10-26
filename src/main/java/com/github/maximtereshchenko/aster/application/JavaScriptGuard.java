package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.core.api.command.AsterCommand;
import com.github.maximtereshchenko.aster.core.api.port.*;
import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.HostAccess;
import org.graalvm.polyglot.Source;
import org.graalvm.polyglot.Value;

final class JavaScriptGuard implements Guard {

    private final Value module;
    private final JavaScriptConverter javaScriptConverter;

    private JavaScriptGuard(Value module, JavaScriptConverter javaScriptConverter) {
        this.module = module;
        this.javaScriptConverter = javaScriptConverter;
    }

    static Guard from(Source source, JavaScriptConverter javaScriptConverter) {
        return new JavaScriptGuard(
            Context.newBuilder()
                .allowHostAccess(
                    HostAccess.newBuilder()
                        .allowPublicAccess(true)
                        .allowArrayAccess(true)
                        .build()
                )
                .option("js.esm-eval-returns-exports", "true")
                .build()
                .eval(source),
            javaScriptConverter
        );
    }

    @Override
    public Approval approval(AsterCommand asterCommand, SessionStateProjection state) {
        var value = module.getMember("default")
                        .execute(
                            javaScriptConverter.javaScriptCommand(asterCommand),
                            javaScriptConverter.javaScriptState(state)
                        );
        if (value.getMember("type").asString().equals(Approved.class.getSimpleName())) {
            return new Approved();
        }
        return new Rejected(value.getMember("reason").asString());
    }
}
