import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SessionComponent } from './session.component';
import { RouterTestingModule } from '@angular/router/testing';
import { ApprovalModule } from './approval-module.service';

class MockApprovalModule {
  import() {
    return Promise.resolve({ default: () => ({ type: 'Approved' }) });
  }
}

describe('SessionComponent', () => {
  let component: SessionComponent;
  let fixture: ComponentFixture<SessionComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SessionComponent, RouterTestingModule],
      providers: [{ provide: ApprovalModule, useClass: MockApprovalModule }],
    }).compileComponents();

    fixture = TestBed.createComponent(SessionComponent);
    component = fixture.componentInstance;
    fixture.componentRef.setInput('sessionId', 'session-id');
    fixture.componentRef.setInput('playerId', 'player-id');
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render loading state initially', async () => {
    await fixture.whenStable();
    component.sessionState.set({
      type: 'PENDING',
      approval: () => ({ type: 'Approved' }),
    });
    fixture.detectChanges();
    const h2 = fixture.nativeElement.querySelector('h2');
    expect(h2.textContent).toContain('Waiting for players...');
  });

  it('should render opponent and turn information when session is running', async () => {
    await fixture.whenStable();
    component.sessionState.set({
      type: 'RUNNING',
      approval: () => ({ type: 'Approved' }),
      opponentId: 'opponent-id',
      state: { status: 'ACTIVE', markedTiles: [], activePlayerId: 'player-id' },
    });
    fixture.detectChanges();
    const h1 = fixture.nativeElement.querySelector('h1:nth-of-type(3)');
    expect(h1.textContent).toBe('Opponent ID: opponent-id');
    const h2 = fixture.nativeElement.querySelector('h2');
    expect(h2.textContent).toContain('It is your turn');
  });

  it('should render the game board with correct labels', async () => {
    await fixture.whenStable();
    component.sessionState.set({
      type: 'RUNNING',
      approval: () => ({ type: 'Approved' }),
      opponentId: 'opponent-id',
      state: {
        status: 'ACTIVE',
        markedTiles: [{ row: 0, column: 0, playerId: 'player-id' }],
        activePlayerId: 'player-id',
      },
    });
    fixture.detectChanges();
    const buttons = fixture.nativeElement.querySelectorAll('button');
    expect(buttons.length).toBe(9);
    expect(buttons[0].textContent).toContain('X');
    expect(buttons[1].textContent).toContain('_');
  });

  it('should send a command when a button is clicked', async () => {
    await fixture.whenStable();
    spyOn(component as any, 'send');
    component.sessionState.set({
      type: 'RUNNING',
      approval: () => ({ type: 'Approved' }),
      opponentId: 'opponent-id',
      state: { status: 'ACTIVE', markedTiles: [], activePlayerId: 'player-id' },
    });
    fixture.detectChanges();
    const button = fixture.nativeElement.querySelector('button');
    button.click();
    expect((component as any).send).toHaveBeenCalledWith({
      type: 'MarkTileCommand',
      sessionId: 'session-id',
      playerId: 'player-id',
      row: 0,
      column: 0,
    });
  });

  it('should display winner message when session has ended', async () => {
    await fixture.whenStable();
    component.sessionState.set({ type: 'ENDED', winnerId: 'player-id' });
    fixture.detectChanges();
    const h2 = fixture.nativeElement.querySelector('h2');
    expect(h2.textContent).toContain('You won');
  });

  it('should display draw message when session has ended in a draw', async () => {
    await fixture.whenStable();
    component.sessionState.set({ type: 'ENDED', winnerId: undefined });
    fixture.detectChanges();
    const h2 = fixture.nativeElement.querySelector('h2');
    expect(h2.textContent).toContain("It's a draw");
  });

  it('should navigate to queue when back button is clicked', async () => {
    await fixture.whenStable();
    spyOn(component as any, 'navigateToQueue');
    component.sessionState.set({ type: 'ENDED', winnerId: undefined });
    fixture.detectChanges();
    const button = fixture.nativeElement.querySelector('button');
    button.click();
    expect((component as any).navigateToQueue).toHaveBeenCalled();
  });
});
