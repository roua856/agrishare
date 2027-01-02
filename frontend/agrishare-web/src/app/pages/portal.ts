import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
import { JeuPublic } from '../core/models';
import { Frame } from '../layout/frame';
import { farmArt } from '../shared/farm-art';
import { Icon } from '../shared/icon';
import { VisibilityBadge } from '../shared/visibility-badge';

@Component({
  selector: 'app-portal',
  imports: [Frame, FormsModule, RouterLink, Icon, VisibilityBadge],
  template: `
    <app-frame [forcePublic]="true">
      <section class="hero" [style.background-image]="heroBackground">
        <div class="hero-text">
          <h1>Open Agricultural Data for a Smarter Future</h1>
          <p>Explore public datasets and contribute to a data-driven agriculture.</p>
          <form class="search" (ngSubmit)="search()">
            <app-icon name="search" [size]="18" />
            <input name="q" [(ngModel)]="query" placeholder="Search datasets..." aria-label="Search datasets" />
            <button class="btn gold" type="submit">Search</button>
          </form>
        </div>
      </section>

      <section class="section stats">
        <div class="card stat"><span class="ic"><app-icon name="db" /></span><div><b>{{ datasets().length }}</b><span class="muted">Public datasets</span></div></div>
        <div class="card stat"><span class="ic"><app-icon name="list" /></span><div><b>{{ formats() }}</b><span class="muted">Data formats</span></div></div>
        <div class="card stat"><span class="ic"><app-icon name="shield" /></span><div><b>Read-only</b><span class="muted">Open API, farmer consent</span></div></div>
      </section>

      <section class="section stack">
        <h2>How it works</h2>
        <div class="row">
          <div class="card"><span class="ic"><app-icon name="farm" /></span><h3>1. Farmers publish</h3><p class="muted">Producers add their farms and datasets.</p></div>
          <div class="card"><span class="ic"><app-icon name="shield" /></span><h3>2. Consent decides</h3><p class="muted">Each farmer chooses who can see the data.</p></div>
          <div class="card"><span class="ic"><app-icon name="search" /></span><h3>3. Others explore</h3><p class="muted">Partners and the public access what is allowed.</p></div>
        </div>
      </section>

      <section class="section stack">
        <h2>Three visibility levels</h2>
        <div class="row">
          <div class="card"><app-visibility-badge level="PRIVE" /><p>Only the farmer sees it.</p></div>
          <div class="card"><app-visibility-badge level="PARTENAIRES" /><p>Approved partners with an API key.</p></div>
          <div class="card"><app-visibility-badge level="PUBLIC" /><p>Everyone, read-only, through the public API.</p></div>
        </div>
      </section>

      <section class="section stack">
        <h2>Featured public datasets</h2>
        @if (error()) {
          <div class="alert info">The datasets are not available right now. Check that the Gateway is running.</div>
        } @else if (featured().length === 0) {
          <p class="muted">No public dataset yet.</p>
        } @else {
          <div class="row">
            @for (d of featured(); track d.id; let i = $index) {
              <a class="card dataset-card" [routerLink]="['/catalogue', d.id]">
                <img [src]="art(i)" alt="" />
                <span class="body">
                  <b>{{ d.titre }}</b>
                  <span class="muted">{{ d.description || 'No description' }}</span>
                  <span><app-visibility-badge [level]="d.visibiliteEffective" /></span>
                  <span class="more">View details →</span>
                </span>
              </a>
            }
          </div>
        }
      </section>

      <section class="section">
        <div class="cta">
          <div><h2>Join the AgriShare community</h2><p>Publish your data or request partner access.</p></div>
          <a class="btn gold" routerLink="/register">Create an account</a>
        </div>
      </section>
    </app-frame>
  `,
  styles: `
    .hero { min-height: 440px; display: flex; align-items: center; padding: 56px 48px; background-size: cover; background-position: center; position: relative; }
    .hero::before { content: ''; position: absolute; inset: 0; background: linear-gradient(90deg, rgba(10, 50, 30, 0.82), rgba(10, 50, 30, 0.05) 70%); }
    .hero-text { position: relative; max-width: 560px; display: flex; flex-direction: column; gap: 18px; color: #fff; }
    .hero-text h1 { font-size: 46px; line-height: 1.08; }
    .hero-text p { margin: 0; font-size: 17px; color: #e6f0e6; }
    .search { display: flex; align-items: center; gap: 10px; background: #fff; color: var(--muted); border-radius: 16px; padding: 8px 8px 8px 18px; }
    .search input { flex: 1; border: 0; outline: 0; font: 500 15px Manrope, sans-serif; color: var(--ink); min-width: 0; }
    .section { padding: 12px 48px; }
    .stats { display: flex; gap: 18px; flex-wrap: wrap; margin-top: -36px; position: relative; padding-bottom: 28px; }
    .stat { flex: 1; min-width: 220px; display: flex; gap: 14px; align-items: center; }
    .stat b { display: block; font-size: 26px; line-height: 1.1; }
    .ic { width: 46px; height: 46px; border-radius: 14px; background: #e4f1e6; color: #1f6b3a; display: inline-flex; align-items: center; justify-content: center; margin-bottom: 4px; }
    .stat .ic { margin: 0; }
    .cta { background: linear-gradient(120deg, #1f6b3a, #0b2e1b); color: #fff; border-radius: 24px; padding: 28px 32px; display: flex; justify-content: space-between; align-items: center; gap: 16px; flex-wrap: wrap; margin-bottom: 36px; }
    .cta p { margin: 6px 0 0; color: #cde3d2; }
    @media (max-width: 820px) { .hero { padding: 40px 18px; } .hero-text h1 { font-size: 32px; } .section { padding: 12px 18px; } }
  `,
})
export class Portal {
  private api = inject(ApiService);
  private router = inject(Router);

  readonly datasets = signal<JeuPublic[]>([]);
  readonly error = signal(false);
  readonly featured = computed(() => this.datasets().slice(0, 3));
  readonly formats = computed(() => new Set(this.datasets().map((d) => d.format).filter(Boolean)).size);
  readonly heroBackground = `url(${farmArt('hero')})`;
  query = '';

  constructor() {
    this.api.publicDatasets().subscribe({
      next: (list) => this.datasets.set(list),
      error: () => this.error.set(true),
    });
  }

  art(i: number): string {
    return farmArt((['field', 'wheat', 'tractor'] as const)[i % 3]);
  }

  search(): void {
    this.router.navigate(['/catalogue'], { queryParams: this.query.trim() ? { q: this.query.trim() } : {} });
  }
}