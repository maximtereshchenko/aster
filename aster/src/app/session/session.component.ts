import {
  Component,
  DestroyRef,
  effect,
  inject,
  input,
  signal,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { webSocket } from 'rxjs/webSocket';
import { CommandRequest, EventResponse } from '../generated/session';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { tap } from 'rxjs';
import { Router } from '@angular/router';
import { Approval, Command, State } from 'http://localhost:8080/approval.js';
import { ApprovalModule } from './approval-module.service';

type ApprovalFunction = (command: Command, state: State) => Approval;

type SessionState =
  | { type: 'LOADING' }
  | { type: 'PENDING'; approval: ApprovalFunction }
  | {
      type: 'RUNNING';
      approval: ApprovalFunction;
      opponentId: string;
      state: State;
    }
  | { type: 'ENDED'; winnerId?: string };

@Component({
  selector: 'session',
  imports: [CommonModule],
  providers: [ApprovalModule],
  templateUrl: './session.component.html',
})
export class SessionComponent {
  sessionId = input.required<string>();
  playerId = input.required<string>();
  sessionState = signal<SessionState>({ type: 'LOADING' });
  private destroyRef = inject(DestroyRef);
  private router = inject(Router);
  private approvalModuleLoader = inject(ApprovalModule);
  private webSocket = webSocket<Uint8Array>({
    url: 'http://localhost:8080/session',
    binaryType: 'arraybuffer',
    serializer: (uint8Array) => uint8Array.buffer as ArrayBuffer,
    deserializer: (messageEvent) => new Uint8Array(messageEvent.data),
  });

  constructor() {
    effect(() => {
      const sessionState = this.sessionState();
      switch (sessionState.type) {
        case 'LOADING': {
          this.approvalModuleLoader.import().then((module) =>
            this.sessionState.set({
              type: 'PENDING',
              approval: module.default,
            }),
          );
          break;
        }
        case 'PENDING': {
          this.webSocket
            .pipe(
              tap((bytes) => this.onEvent(bytes)),
              takeUntilDestroyed(this.destroyRef),
            )
            .subscribe();
          this.webSocket.next(
            CommandRequest.toBinary({
              payload: {
                oneofKind: 'connectCommand',
                connectCommand: {
                  sessionId: this.sessionId(),
                  playerId: this.playerId(),
                },
              },
            }),
          );
          this.webSocket.next(
            CommandRequest.toBinary({
              payload: {
                oneofKind: 'submitReadinessCommand',
                submitReadinessCommand: {
                  sessionId: this.sessionId(),
                  playerId: this.playerId(),
                },
              },
            }),
          );
          break;
        }
      }
    });
  }

  protected isApproved(command: Command): boolean {
    const sessionState = this.sessionState();
    if (sessionState.type !== 'RUNNING') {
      return false;
    }
    return (
      sessionState.approval(command, sessionState.state).type === 'Approved'
    );
  }

  protected markTileCommand(row: number, column: number): Command {
    return {
      type: 'MarkTileCommand',
      sessionId: this.sessionId(),
      playerId: this.playerId(),
      row: row,
      column: column,
    };
  }

  protected send(command: Command) {
    this.webSocket.next(
      CommandRequest.toBinary({
        payload: {
          oneofKind: 'markTileCommand',
          markTileCommand: command,
        },
      }),
    );
  }

  protected navigateToQueue() {
    this.router.navigate(['queue']);
  }

  protected label(row: number, column: number): string {
    const sessionState = this.sessionState();
    if (sessionState.type !== 'RUNNING') {
      return '';
    }
    const markedTile = sessionState.state.markedTiles.find(
      (tile) => tile.row === row && tile.column === column,
    );
    if (markedTile === undefined) {
      return '_';
    }
    if (markedTile.playerId === this.playerId()) {
      return 'X';
    }
    return 'O';
  }

  private onEvent(bytes: Uint8Array) {
    const event = EventResponse.fromBinary(bytes).payload;
    switch (event.oneofKind) {
      case 'sessionStartedEvent': {
        const sessionState = this.sessionState();
        if (sessionState.type === 'PENDING') {
          this.sessionState.set({
            type: 'RUNNING',
            approval: sessionState.approval,
            opponentId: event.sessionStartedEvent.opponentId,
            state: {
              status: 'ACTIVE',
              markedTiles: [],
            },
          });
        }
        break;
      }
      case 'turnStartedEvent': {
        const sessionState = this.sessionState();
        if (sessionState.type === 'RUNNING') {
          sessionState.state.activePlayerId = event.turnStartedEvent.playerId;
          this.sessionState.set(sessionState);
        }
        break;
      }
      case 'tileMarkedEvent': {
        const sessionState = this.sessionState();
        if (sessionState.type === 'RUNNING') {
          sessionState.state.markedTiles.push({
            row: event.tileMarkedEvent.row,
            column: event.tileMarkedEvent.column,
            playerId: event.tileMarkedEvent.playerId,
          });
          this.sessionState.set(sessionState);
        }
        break;
      }
      case 'sessionEndedEvent': {
        this.sessionState.set({
          type: 'ENDED',
          winnerId: event.sessionEndedEvent.winnerId,
        });
        break;
      }
      case 'commandRejectedEvent': {
        console.log(event.commandRejectedEvent.commandRequest);
        console.log(event.commandRejectedEvent.reason);
      }
    }
  }
}
