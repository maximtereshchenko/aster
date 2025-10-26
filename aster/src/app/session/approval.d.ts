declare module 'http://localhost:8080/approval.js' {
  export type Command = {
    type: 'ConnectCommand' | 'MarkTileCommand' | 'SubmitReadinessCommand';
    sessionId: string;
    playerId: string;
    row: number;
    column: number;
  };

  export type MarkedTile = {
    row: number;
    column: number;
    playerId: string;
  };

  export type State = {
    status: 'PENDING' | 'ACTIVE' | 'ENDED';
    activePlayerId?: string;
    markedTiles: MarkedTile[];
  };

  export type Approval =
    | {
        type: 'Approved';
      }
    | {
        type: 'Rejected';
        reason: string;
      };

  export default function approval(command: Command, state: State): Approval;
}
