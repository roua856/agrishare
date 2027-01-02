import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Frame } from '../layout/frame';

@Component({
  selector: 'app-coming-soon',
  imports: [Frame, RouterLink],
  template: `
    <app-frame>
      <div class="card stack">
        <h1>Coming in the next step</h1>
        <p class="muted">This screen is not built yet.</p>
        <p><a class="btn outline" routerLink="/catalogue">Go to the catalogue</a></p>
      </div>
    </app-frame>
  `,
})
export class ComingSoon {}