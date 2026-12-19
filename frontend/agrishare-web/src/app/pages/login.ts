import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { farmArt } from '../shared/farm-art';
import { Logo } from '../shared/logo';

@Component({
  selector: 'app-login',
  imports: [FormsModule, RouterLink, Logo],
  template: `
    <div class="split">
      <div class="art" [style.background-image]="background"></div>
      <div class="side">
        <form class="card form" (ngSubmit)="submit()">
          <a class="brand" routerLink="/"><app-logo [size]="34" /> AgriShare</a>
          <h2>Welcome back!</h2>
          <p class="muted">Sign in to your account</p>
          <label>Email address
            <input class="field" type="email" name="email" [(ngModel)]="email" required autocomplete="email" placeholder="ahmed@mail.tn" />
          </label>
          @if (error()) { <div class="alert error">{{ error() }}</div> }
          <button class="btn" type="submit" [disabled]="loading()">{{ loading() ? 'Checking...' : 'Login' }}</button>
          <p class="hint muted">Demo access: enter the email of an approved account. Password checking will come with Keycloak.</p>
          <p class="center">Don't have an account? <a routerLink="/register"><b>Register</b></a></p>
          <p class="center"><a routerLink="/catalogue">Browse public datasets without an account</a></p>
        </form>
      </div>
    </div>
  `,
  styles: `
    .split { display: flex; min-height: 100vh; }
    .art { flex: 1; background-size: cover; background-position: center; min-height: 260px; }
    .side { flex: 1; display: flex; align-items: center; justify-content: center; padding: 28px; }
    .form { width: 410px; max-width: 100%; display: flex; flex-direction: column; gap: 14px; text-align: center; }
    .form label { text-align: left; color: var(--muted); font-weight: 600; }
    .brand { display: inline-flex; align-self: center; align-items: center; gap: 10px; font-weight: 800; font-size: 22px; text-decoration: none; }
    .form p { margin: 0; }
    .hint { font-size: 12px; }
    .center a { color: #1f6b3a; text-decoration: none; }
    @media (max-width: 820px) { .split { flex-direction: column; } .art { flex: none; height: 180px; } }
  `,
})
export class Login {
  private auth = inject(AuthService);
  private router = inject(Router);

  readonly background = `url(${farmArt('seed')})`;
  readonly loading = signal(false);
  readonly error = signal('');
  email = '';

  submit(): void {
    if (!this.email.trim()) {
      this.error.set('Enter your email address.');
      return;
    }
    this.loading.set(true);
    this.error.set('');
    this.auth.login(this.email).subscribe({
      next: (s) => this.router.navigateByUrl(this.auth.homeFor(s.role)),
      error: (e) => {
        this.loading.set(false);
        this.error.set(e instanceof Error ? e.message : 'The server is not reachable. Check that the Gateway is running.');
      },
    });
  }
}