import { Component, DestroyRef, inject } from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';
import { webSocket, WebSocketSubject } from 'rxjs/webSocket';
import { QueueRequest, SessionCreatedResponse } from '../generated/queue';
import { v4 as uuidv4 } from 'uuid';
import { map, tap } from 'rxjs';

@Component({
  selector: 'queue',
  templateUrl: './queue.component.html',
})
export class QueueComponent {
  playerId = uuidv4();
  state: 'STANDBY' | 'QUEUED' = 'STANDBY';
  private router = inject(Router);
  private destroyRef = inject(DestroyRef);
  private webSocket: WebSocketSubject<Uint8Array> | undefined = undefined;

  protected queue() {
    this.state = 'QUEUED';
    this.webSocket = webSocket<Uint8Array>({
      url: 'http://localhost:8080/queue',
      binaryType: 'arraybuffer',
      serializer: (uint8Array) => uint8Array.buffer as ArrayBuffer,
      deserializer: (messageEvent) => new Uint8Array(messageEvent.data),
    });
    this.webSocket
      .pipe(
        tap((bytes) => this.onSessionCreated(bytes)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe();
    this.webSocket.next(QueueRequest.toBinary({ playerId: this.playerId }));
  }

  protected dequeue() {
    this.webSocket?.complete();
    this.webSocket = undefined;
    this.state = 'STANDBY';
  }

  private onSessionCreated(bytes: Uint8Array) {
    this.webSocket?.complete();
    this.router.navigate(
      ['session', SessionCreatedResponse.fromBinary(bytes).sessionId],
      {
        queryParams: {
          playerId: this.playerId,
        },
      },
    );
  }
}
