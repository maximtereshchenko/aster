package com.github.maximtereshchenko.aster.application;

public final class JavaScriptMarkedTile {

    public final int row;
    public final int column;
    public final String playerId;

    JavaScriptMarkedTile(int row, int column, String playerId) {
        this.row = row;
        this.column = column;
        this.playerId = playerId;
    }
}
