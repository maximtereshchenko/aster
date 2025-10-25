export default function approval(command, state) {
  function connectCommandApproval(state) {
    if (state.status === "ACTIVE") {
      return { type: "Rejected", reason: "Session is running" };
    }
    if (state.status === "ENDED") {
      return { type: "Rejected", reason: "Session is ended" };
    }
    return { type: "Approved" };
  }
  function markTileCommandApproval(command, state) {
    if (state.status === "PENDING") {
      return { type: "Rejected", reason: "Session is not started" };
    }
    if (state.status === "ENDED") {
      return { type: "Rejected", reason: "Session is ended" };
    }
    if (command.playerId !== state.activePlayerId) {
      return { type: "Rejected", reason: "It is not your turn" };
    }
    if (command.row < 0 || command.row > 2) {
      return { type: "Rejected", reason: "Row should be between 0 and 2" };
    }
    if (command.column < 0 || command.column > 2) {
      return { type: "Rejected", reason: "Column should be between 0 and 2" };
    }
    if (
      state.markedTiles.find(
        (markedTile) =>
          markedTile.row == command.row && markedTile.column == command.column,
      )
    ) {
      return { type: "Rejected", reason: "Tile is marked" };
    }
    return { type: "Approved" };
  }
  function submitReadinessCommandApproval(state) {
    if (state.status === "ACTIVE") {
      return { type: "Rejected", reason: "Session is running" };
    }
    if (state.status === "ENDED") {
      return { type: "Rejected", reason: "Session is ended" };
    }
    return { type: "Approved" };
  }
  switch (command.type) {
    case "ConnectCommand":
      return connectCommandApproval(state);
    case "MarkTileCommand":
      return markTileCommandApproval(command, state);
    case "SubmitReadinessCommand":
      return submitReadinessCommandApproval(state);
  }
}
