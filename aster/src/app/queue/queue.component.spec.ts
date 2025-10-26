import { ComponentFixture, TestBed } from '@angular/core/testing';
import { QueueComponent } from './queue.component';
import { RouterTestingModule } from '@angular/router/testing';

describe('QueueComponent', () => {
  let component: QueueComponent;
  let fixture: ComponentFixture<QueueComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [QueueComponent, RouterTestingModule],
    }).compileComponents();

    fixture = TestBed.createComponent(QueueComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should switch to QUEUED state on play button click', () => {
    const button = fixture.nativeElement.querySelector('button');
    button.click();
    fixture.detectChanges();
    expect(component.state).toBe('QUEUED');
    const cancelButton = fixture.nativeElement.querySelector('button');
    expect(cancelButton.textContent).toBe('Cancel');
  });

  it('should switch to STANDBY state on cancel button click', () => {
    component.state = 'QUEUED';
    fixture.detectChanges();
    const button = fixture.nativeElement.querySelector('button');
    button.click();
    fixture.detectChanges();
    expect(component.state).toBe('STANDBY');
    const playButton = fixture.nativeElement.querySelector('button');
    expect(playButton.textContent).toBe('Play');
  });
});
