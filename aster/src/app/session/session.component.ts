import {
  Component,
  DestroyRef,
  inject,
  input,
  OnInit,
  signal,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { webSocket } from 'rxjs/webSocket';
import { CommandRequest, EventResponse } from '../generated/session';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { tap } from 'rxjs';
import { Router } from '@angular/router';

export type State =
  | { type: 'PENDING' }
  | {
      type: 'RUNNING';
      opponentId: string;
      activePlayerId: string;
      tiles: (string | null)[][];
    }
  | { type: 'ENDED'; winnerId?: string };

@Component({
  selector: 'session',
  imports: [CommonModule],
  templateUrl: './session.component.html',
})
export class SessionComponent implements OnInit {
  sessionId = input.required<string>();
  playerId = input.required<string>();
  state = signal<State>({ type: 'PENDING' });
  private destroyRef = inject(DestroyRef);
  private router = inject(Router);
  private webSocket = webSocket<Uint8Array>({
    url: 'http://localhost:8080/session',
    binaryType: 'arraybuffer',
    serializer: (uint8Array) => uint8Array.buffer as ArrayBuffer,
    deserializer: (messageEvent) => new Uint8Array(messageEvent.data),
  });

  ngOnInit() {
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
  }

  protected sendMarkTileCommand(row: number, column: number) {
    this.webSocket.next(
      CommandRequest.toBinary({
        payload: {
          oneofKind: 'markTileCommand',
          markTileCommand: {
            sessionId: this.sessionId(),
            playerId: this.playerId(),
            row: row,
            column: column,
          },
        },
      }),
    );
  }

  protected navigateToQueue() {
    this.router.navigate(['queue']);
  }

  private onEvent(bytes: Uint8Array) {
    const event = EventResponse.fromBinary(bytes).payload;
    switch (event.oneofKind) {
      case 'sessionStartedEvent': {
        this.state.set({
          type: 'RUNNING',
          opponentId: event.sessionStartedEvent.opponentId,
          activePlayerId: '',
          tiles: [
            [null, null, null],
            [null, null, null],
            [null, null, null],
          ],
        });
        break;
      }
      case 'turnStartedEvent': {
        const state = this.state();
        if (state.type === 'RUNNING') {
          state.activePlayerId = event.turnStartedEvent.playerId;
          this.state.set(state);
        }
        break;
      }
      case 'tileMarkedEvent': {
        const state = this.state();
        if (state.type === 'RUNNING') {
          state.tiles[event.tileMarkedEvent.row][event.tileMarkedEvent.column] =
            event.tileMarkedEvent.playerId;
          this.state.set(state);
        }
        break;
      }
      case 'sessionEndedEvent': {
        this.state.set({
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
