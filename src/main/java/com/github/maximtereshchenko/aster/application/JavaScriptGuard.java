package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.core.api.command.AsterCommand;
import com.github.maximtereshchenko.aster.core.api.port.*;
import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.HostAccess;
import org.graalvm.polyglot.Source;
import org.graalvm.polyglot.io.IOAccess;

final class JavaScriptGuard implements Guard {

    private final Context context;
    private final JavaScriptConverter javaScriptConverter;

    private JavaScriptGuard(Context context, JavaScriptConverter javaScriptConverter) {
        this.context = context;
        this.javaScriptConverter = javaScriptConverter;
    }

    static Guard from(Source source, JavaScriptConverter javaScriptConverter) {
        var context = Context.newBuilder()
                          .allowHostAccess(
                              HostAccess.newBuilder()
                                  .allowPublicAccess(true)
                                  .allowArrayAccess(true)
                                  .build()
                          )
                          .allowIO(IOAccess.ALL)
                          .build();
        context.eval(source);
        return new JavaScriptGuard(context, javaScriptConverter);
    }

    @Override
    public Approval approval(AsterCommand asterCommand, SessionStateProjection state) {
        var value = context.getBindings("js")
                        .getMember("approval")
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
