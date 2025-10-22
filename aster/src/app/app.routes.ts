import { Routes } from '@angular/router';
import { QueueComponent } from './queue/queue.component';
import { SessionComponent } from './session/session.component';

export const routes: Routes = [
  { path: 'queue', component: QueueComponent },
  { path: 'session/:sessionId', component: SessionComponent },
  { path: '', redirectTo: 'queue', pathMatch: 'full' },
];
