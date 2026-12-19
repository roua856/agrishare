import { Component, computed, inject, input } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { Role } from '../core/models';
import { Icon } from '../shared/icon';
import { Logo } from '../shared/logo';

interface NavItem { label: string; icon: string; link: string; exact?: boolean; }

const NAV: Record<Role, NavItem[]> = {
  PRODUCTEUR: [
    { label: 'Dashboard', icon: 'home', link: '/producer', exact: true },
    { label: 'My Farms', icon: 'farm', link: '/producer/farms' },
    { label: 'My Datasets', icon: 'db', link: '/producer/datasets' },
    { label: 'Consent', icon: 'shield', link: '/producer/consent' },
    { label: 'Audit Log', icon: 'list', link: '/producer/audit' },
  ],
  PARTENAIRE: [
    { label: 'Catalogue', icon: 'db', link: '/catalogue' },
    { label: 'My Access', icon: 'key', link: '/partner/access' },
    { label: 'API', icon: 'server', link: '/partner/api' },
  ],
  ADMIN: [
    { label: 'Dashboard', icon: 'home', link: '/admin', exact: true },
    { label: 'Producers', icon: 'users', link: '/admin/producers' },
    { label: 'Partners', icon: 'building', link: '/admin/partners' },
    { label: 'Audit Log', icon: 'list', link: '/admin/audit' },
    { label: 'Services', icon: 'server', link: '/admin/services' },
  ],
};

const ROLE_LABEL: Record<Role, string> = { PRODUCTEUR: 'Producer', PARTENAIRE: 'Partner', ADMIN: 'Administrator' };

// Page frame: a sidebar for logged-in users, a top navigation bar and a footer for visitors.
@Component({
  selector: 'app-frame',
  imports: [RouterLink, RouterLinkActive, Icon, Logo],
  template: `
    <div class="frame" [class.shell]="shell()">
      @if (shell()) {
        <aside class="side">
          <a class="brand" routerLink="/"><app-logo [size]="32" /> AgriShare</a>
          @for (item of nav(); track item.link) {
            <a class="nav" [routerLink]="item.link" routerLinkActive="on" [routerLinkActiveOptions]="{ exact: !!item.exact }">
              <app-icon [name]="item.icon" [size]="19" /> {{ item.label }}
            </a>
          }
          <div class="grow"></div>
          <div class="profile">
            <span class="avatar">{{ initial() }}</span>
            <div><b>{{ auth.session()?.nom }}</b><br /><small>{{ roleLabel() }}</small></div>
          </div>
          <button type="button" class="nav logout" (click)="auth.logout()"><app-icon name="logout" [size]="19" /> Log out</button>
        </aside>
      } @else {
        <header class="top-nav">
          <a class="brand dark" routerLink="/"><app-logo [size]="32" /> AgriShare</a>
          <div class="grow"></div>
          <a routerLink="/">Home</a>
          <a routerLink="/catalogue">Datasets</a>
          @if (auth.session(); as s) {
            <a class="btn" [routerLink]="auth.homeFor(s.role)">My space</a>
          } @else {
            <a class="btn" routerLink="/login">Login</a>
          }
        </header>
      }
      <main [class]="shell() ? 'main' : 'public-main'"><ng-content /></main>
      @if (!shell()) {
        <footer class="footer">
          <span class="brand"><app-logo [size]="30" /> AgriShare</span>
          <span>Open agricultural data, shared with consent.</span>
          <span>Read-only API · Rate limited · Farmer controlled</span>
        </footer>
      }
    </div>
  `,
  styles: `
    .frame { min-height: 100vh; display: flex; flex-direction: column; }
    .frame.shell { flex-direction: row; }
    .grow { flex: 1; }
    .brand { display: flex; align-items: center; gap: 10px; font-weight: 800; font-size: 20px; color: #fff; text-decoration: none; margin: 0 8px 22px; }
    .brand.dark { color: var(--ink); margin: 0; }
    .side { width: 230px; flex: none; background: linear-gradient(180deg, #14532d, #0b2e1b); color: #e6f0e6; padding: 22px 14px; display: flex; flex-direction: column; gap: 6px; position: sticky; top: 0; height: 100vh; }
    .nav { display: flex; align-items: center; gap: 12px; padding: 12px 14px; border-radius: 12px; color: #d4e4d6; text-decoration: none; font: 600 14px Manrope, sans-serif; background: none; border: 0; cursor: pointer; text-align: left; }
    .nav:hover { background: rgba(255, 255, 255, 0.08); }
    .nav.on { background: rgba(255, 255, 255, 0.16); color: #fff; }
    .profile { display: flex; gap: 12px; align-items: center; padding: 12px; background: rgba(255, 255, 255, 0.08); border-radius: 16px; color: #fff; font-size: 13px; margin-bottom: 6px; }
    .profile small { color: #a9c4b3; }
    .avatar { width: 38px; height: 38px; border-radius: 50%; background: var(--gold); color: var(--ink); font-weight: 800; display: flex; align-items: center; justify-content: center; flex: none; }
    .main { flex: 1; min-width: 0; padding: 28px 32px; display: flex; flex-direction: column; gap: 22px; }
    .top-nav { display: flex; align-items: center; gap: 26px; padding: 16px 48px; background: var(--card); border-bottom: 1px solid var(--line); }
    .top-nav a:not(.btn):not(.brand) { text-decoration: none; font-weight: 700; }
    .public-main { flex: 1; }
    .footer { background: var(--forest-dark); color: #cde3d2; padding: 32px 48px; display: flex; justify-content: space-between; gap: 20px; flex-wrap: wrap; align-items: center; }
    .footer .brand { margin: 0; }
    @media (max-width: 820px) {
      .frame.shell { flex-direction: column; }
      .side { width: 100%; height: auto; position: static; flex-direction: row; flex-wrap: wrap; align-items: center; }
      .brand { margin: 0 8px 0 0; }
      .profile { display: none; }
      .main { padding: 18px; }
      .top-nav { padding: 14px 18px; gap: 14px; }
      .footer { padding: 24px 18px; }
    }
  `,
})
export class Frame {
  readonly auth = inject(AuthService);
  readonly forcePublic = input(false);
  readonly shell = computed(() => this.auth.isLoggedIn() && !this.forcePublic());
  readonly nav = computed(() => NAV[this.auth.role() ?? 'PARTENAIRE']);
  readonly roleLabel = computed(() => ROLE_LABEL[this.auth.role() ?? 'PARTENAIRE']);
  readonly initial = computed(() => (this.auth.session()?.nom ?? '?').charAt(0).toUpperCase());
}