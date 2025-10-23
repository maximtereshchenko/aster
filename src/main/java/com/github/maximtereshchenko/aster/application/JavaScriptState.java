package com.github.maximtereshchenko.aster.application;

public final class JavaScriptState {

    public final String status;
    public final String activePlayerId;
    public final JavaScriptMarkedTile[] markedTiles;

    JavaScriptState(
        String status,
        String activePlayerId,
        JavaScriptMarkedTile[] markedTiles
    ) {
        this.status = status;
        this.activePlayerId = activePlayerId;
        this.markedTiles = markedTiles;
    }
}
