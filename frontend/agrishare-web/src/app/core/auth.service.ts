import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, map } from 'rxjs';
import { ApiService } from './api.service';
import { SESSION_KEY } from './config';
import { Role, Session } from './models';

// DEMO AUTHENTICATION: the account is found by its email and its status must be ACTIF.
// No password is checked. Real authentication (Keycloak, OAuth2/JWT) is the planned bonus.
@Injectable({ providedIn: 'root' })
export class AuthService {
  private api = inject(ApiService);
  private router = inject(Router);

  readonly session = signal<Session | null>(this.load());
  readonly isLoggedIn = computed(() => this.session() !== null);
  readonly role = computed<Role | null>(() => this.session()?.role ?? null);

  login(email: string): Observable<Session> {
    return this.api.producteurs().pipe(
      map((liste) => {
        const p = liste.find((x) => x.email.toLowerCase() === email.trim().toLowerCase());
        if (!p) {
          throw new Error('No account with this email. Create an account first.');
        }
        if (p.statut === 'EN_ATTENTE') {
          throw new Error('Your account is waiting for approval by an administrator.');
        }
        if (p.statut === 'SUSPENDU') {
          throw new Error('This account is suspended.');
        }
        const s: Session = { id: p.id, nom: p.nom, email: p.email, role: p.role };
        this.save(s);
        this.session.set(s);
        return s;
      }),
    );
  }

  logout(): void {
    try { localStorage.removeItem(SESSION_KEY); } catch { /* storage unavailable */ }
    this.session.set(null);
    this.router.navigateByUrl('/');
  }

  homeFor(role: Role): string {
    if (role === 'PRODUCTEUR') { return '/producer'; }
    if (role === 'ADMIN') { return '/admin'; }
    return '/catalogue';
  }

  private load(): Session | null {
    try {
      const raw = localStorage.getItem(SESSION_KEY);
      return raw ? (JSON.parse(raw) as Session) : null;
    } catch {
      return null;
    }
  }

  private save(s: Session): void {
    try { localStorage.setItem(SESSION_KEY, JSON.stringify(s)); } catch { /* storage unavailable */ }
  }
}