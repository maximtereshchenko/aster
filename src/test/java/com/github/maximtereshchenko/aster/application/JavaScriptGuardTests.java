package com.github.maximtereshchenko.aster.application;

import com.github.maximtereshchenko.aster.Identifiers;
import com.github.maximtereshchenko.aster.core.api.command.MarkTileCommand;
import com.github.maximtereshchenko.aster.core.api.port.MarkedTileProjection;
import com.github.maximtereshchenko.aster.core.api.port.Rejected;
import com.github.maximtereshchenko.aster.core.api.port.SessionStateProjection;
import com.github.maximtereshchenko.aster.core.api.port.SessionStatus;
import org.graalvm.polyglot.Source;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

final class JavaScriptGuardTests {

    @Test
    void givenJavaScript_thenFunctionExecuted() {
        var identifiers = new Identifiers();
        var playerId = identifiers.next();
        var markTileCommand = new MarkTileCommand(identifiers.next(), playerId, 1, 2);
        var sessionStateProjection = new SessionStateProjection(
            SessionStatus.ACTIVE,
            Optional.empty(),
            Set.of(new MarkedTileProjection(1, 2, playerId))
        );
        var guard = JavaScriptGuard.from(
            Source.newBuilder(
                    "js",
                    """
                    export default function approval(command, state) {
                      if (
                        command.type === 'MarkTileCommand' &&
                        command.sessionId === '%s' &&
                        command.playerId === '%s' &&
                        command.row === 1 &&
                        command.column === 2 &&
                        state.status === 'ACTIVE' &&
                        state.activePlayerId === null &&
                        state.markedTiles.length === 1 &&
                        state.markedTiles[0].row === 1 &&
                        state.markedTiles[0].column === 2 &&
                        state.markedTiles[0].playerId === '%s'
                      ) {
                        return { type: 'Rejected', reason: 'expected reason'}
                      }
                      return { type: 'Approved'}
                    }
                    """
                        .formatted(markTileCommand.sessionId(), playerId, playerId),
                    "test.mjs"
                )
                .buildLiteral(),
            new JavaScriptConverterImpl()
        );
        assertThat(guard.approval(markTileCommand, sessionStateProjection))
            .isEqualTo(new Rejected("expected reason"));
    }
}
