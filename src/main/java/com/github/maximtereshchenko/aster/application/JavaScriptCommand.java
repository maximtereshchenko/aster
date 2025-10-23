package com.github.maximtereshchenko.aster.application;

public final class JavaScriptCommand {

    public final String type;
    public final String sessionId;
    public final String playerId;
    public final Integer row;
    public final Integer column;

    JavaScriptCommand(String type, String sessionId, String playerId, Integer row, Integer column) {
        this.type = type;
        this.sessionId = sessionId;
        this.playerId = playerId;
        this.row = row;
        this.column = column;
    }
}
