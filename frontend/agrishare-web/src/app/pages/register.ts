import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
import { farmArt } from '../shared/farm-art';
import { Logo } from '../shared/logo';

@Component({
  selector: 'app-register',
  imports: [FormsModule, RouterLink, Logo],
  template: `
    <div class="split">
      <div class="art" [style.background-image]="background"></div>
      <div class="side">
        <form class="card form" (ngSubmit)="submit()">
          <a class="brand" routerLink="/"><app-logo [size]="34" /> AgriShare</a>
          <h2>Create your account</h2>
          <div class="roles">
            <button type="button" class="pill" [class.on]="role === 'PRODUCTEUR'" (click)="role = 'PRODUCTEUR'">Producer</button>
            <button type="button" class="pill" [class.on]="role === 'PARTENAIRE'" (click)="role = 'PARTENAIRE'">Partner</button>
          </div>
          <label>Full name <input class="field" name="nom" [(ngModel)]="nom" required placeholder="Ahmed Ben Salah" /></label>
          <label>Email <input class="field" type="email" name="email" [(ngModel)]="email" required placeholder="ahmed@mail.tn" /></label>
          <label>Region <input class="field" name="region" [(ngModel)]="region" required placeholder="Beja" /></label>
          @if (error()) { <div class="alert error">{{ error() }}</div> }
          @if (done()) {
            <div class="alert ok">Account created. An administrator must approve it before you can log in.</div>
          } @else {
            <button class="btn" type="submit" [disabled]="loading()">{{ loading() ? 'Creating...' : 'Create account' }}</button>
          }
          <p class="center muted">Already registered? <a routerLink="/login"><b>Login</b></a></p>
        </form>
      </div>
    </div>
  `,
  styles: `
    .split { display: flex; min-height: 100vh; }
    .art { flex: 1; background-size: cover; background-position: center; min-height: 260px; }
    .side { flex: 1; display: flex; align-items: center; justify-content: center; padding: 28px; }
    .form { width: 430px; max-width: 100%; display: flex; flex-direction: column; gap: 14px; }
    .form label { color: var(--muted); font-weight: 600; }
    .brand { display: inline-flex; align-self: center; align-items: center; gap: 10px; font-weight: 800; font-size: 22px; text-decoration: none; }
    h2, .center { text-align: center; margin: 0; }
    .roles { display: flex; gap: 8px; justify-content: center; }
    .center a { color: #1f6b3a; text-decoration: none; }
    @media (max-width: 820px) { .split { flex-direction: column; } .art { flex: none; height: 160px; } }
  `,
})
export class Register {
  private api = inject(ApiService);

  readonly background = `url(${farmArt('seed')})`;
  readonly loading = signal(false);
  readonly done = signal(false);
  readonly error = signal('');
  role: 'PRODUCTEUR' | 'PARTENAIRE' = 'PRODUCTEUR';
  nom = '';
  email = '';
  region = '';

  submit(): void {
    if (!this.nom.trim() || !this.email.trim() || !this.region.trim()) {
      this.error.set('Fill in all the fields.');
      return;
    }
    this.loading.set(true);
    this.error.set('');
    this.api.ajouterProducteur({ nom: this.nom.trim(), email: this.email.trim(), region: this.region.trim(), role: this.role }).subscribe({
      next: () => { this.loading.set(false); this.done.set(true); },
      error: (e) => {
        this.loading.set(false);
        this.error.set(e.status === 406 ? 'An account with this email already exists.' : 'The server is not reachable. Check that the Gateway is running.');
      },
    });
  }
}