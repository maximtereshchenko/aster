import approval from "../approval.js";

describe("approval", () => {
  describe("ConnectCommand", () => {
    it("should approve when session is PENDING", () => {
      const command = { type: "ConnectCommand" };
      const state = { status: "PENDING" };
      expect(approval(command, state)).toEqual({ type: "Approved" });
    });

    it("should reject when session is ACTIVE", () => {
      const command = { type: "ConnectCommand" };
      const state = { status: "ACTIVE" };
      expect(approval(command, state)).toEqual({
        type: "Rejected",
        reason: "Session is running",
      });
    });

    it("should reject when session is ENDED", () => {
      const command = { type: "ConnectCommand" };
      const state = { status: "ENDED" };
      expect(approval(command, state)).toEqual({
        type: "Rejected",
        reason: "Session is ended",
      });
    });
  });

  describe("MarkTileCommand", () => {
    const baseState = {
      status: "ACTIVE",
      activePlayerId: "player1",
      markedTiles: [{ row: 0, column: 0, playerId: "player2" }],
    };

    it("should approve a valid move", () => {
      const command = {
        type: "MarkTileCommand",
        playerId: "player1",
        row: 1,
        column: 1,
      };
      expect(approval(command, baseState)).toEqual({ type: "Approved" });
    });

    it("should reject when session is PENDING", () => {
      const command = { type: "MarkTileCommand" };
      const state = { ...baseState, status: "PENDING" };
      expect(approval(command, state)).toEqual({
        type: "Rejected",
        reason: "Session is not started",
      });
    });

    it("should reject when session is ENDED", () => {
      const command = { type: "MarkTileCommand" };
      const state = { ...baseState, status: "ENDED" };
      expect(approval(command, state)).toEqual({
        type: "Rejected",
        reason: "Session is ended",
      });
    });

    it("should reject if it is not the player's turn", () => {
      const command = { type: "MarkTileCommand", playerId: "player2" };
      expect(approval(command, baseState)).toEqual({
        type: "Rejected",
        reason: "It is not your turn",
      });
    });

    it("should reject MarkTileCommand with negative row index", () => {
      const command = {
        type: "MarkTileCommand",
        playerId: "player1",
        row: -1,
        column: 0,
      };
      expect(approval(command, baseState)).toEqual({
        type: "Rejected",
        reason: "Row should be between 0 and 2",
      });
    });

    it("should reject MarkTileCommand with excessive row index", () => {
      const command = {
        type: "MarkTileCommand",
        playerId: "player1",
        row: 3,
        column: 0,
      };
      expect(approval(command, baseState)).toEqual({
        type: "Rejected",
        reason: "Row should be between 0 and 2",
      });
    });

    it("should reject MarkTileCommand with negative column index", () => {
      const command = {
        type: "MarkTileCommand",
        playerId: "player1",
        row: 0,
        column: -1,
      };
      expect(approval(command, baseState)).toEqual({
        type: "Rejected",
        reason: "Column should be between 0 and 2",
      });
    });

    it("should reject MarkTileCommand with excessive column index", () => {
      const command = {
        type: "MarkTileCommand",
        playerId: "player1",
        row: 0,
        column: 3,
      };
      expect(approval(command, baseState)).toEqual({
        type: "Rejected",
        reason: "Column should be between 0 and 2",
      });
    });

    it("should reject if tile is already marked", () => {
      const command = {
        type: "MarkTileCommand",
        playerId: "player1",
        row: 0,
        column: 0,
      };
      expect(approval(command, baseState)).toEqual({
        type: "Rejected",
        reason: "Tile is marked",
      });
    });
  });

  describe("SubmitReadinessCommand", () => {
    it("should approve when session is PENDING", () => {
      const command = { type: "SubmitReadinessCommand" };
      const state = { status: "PENDING" };
      expect(approval(command, state)).toEqual({ type: "Approved" });
    });

    it("should reject when session is ACTIVE", () => {
      const command = { type: "SubmitReadinessCommand" };
      const state = { status: "ACTIVE" };
      expect(approval(command, state)).toEqual({
        type: "Rejected",
        reason: "Session is running",
      });
    });

    it("should reject when session is ENDED", () => {
      const command = { type: "SubmitReadinessCommand" };
      const state = { status: "ENDED" };
      expect(approval(command, state)).toEqual({
        type: "Rejected",
        reason: "Session is ended",
      });
    });
  });
});
