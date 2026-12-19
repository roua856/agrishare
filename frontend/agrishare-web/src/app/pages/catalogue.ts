import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { JeuPublic, Visibilite } from '../core/models';
import { Frame } from '../layout/frame';
import { ArtKind, farmArt } from '../shared/farm-art';
import { VisibilityBadge } from '../shared/visibility-badge';

@Component({
  selector: 'app-catalogue',
  imports: [Frame, FormsModule, RouterLink, VisibilityBadge],
  template: `
    <app-frame>
      <div class="stack">
        <div>
          <h1>Dataset Catalogue</h1>
          <p class="muted">{{ partnerMode() ? 'Public datasets and datasets shared with partners.' : 'Public datasets. Log in as a partner to see more.' }}</p>
        </div>

        <div class="filters">
          <button type="button" class="pill" [class.on]="level() === 'ALL'" (click)="level.set('ALL')">All</button>
          <button type="button" class="pill" [class.on]="level() === 'PUBLIC'" (click)="level.set('PUBLIC')">Public</button>
          @if (partnerMode()) {
            <button type="button" class="pill" [class.on]="level() === 'PARTENAIRES'" (click)="level.set('PARTENAIRES')">Partners</button>
          }
        </div>

        <div class="filters">
          <input class="field search" [(ngModel)]="query" placeholder="Search a dataset..." aria-label="Search a dataset" />
          <select class="field" [(ngModel)]="format" aria-label="Format">
            <option value="">All formats</option>
            @for (f of formats(); track f) { <option [value]="f">{{ f }}</option> }
          </select>
          <select class="field" [(ngModel)]="sort" aria-label="Sort">
            <option value="recent">Most recent</option>
            <option value="old">Oldest</option>
            <option value="title">Title A-Z</option>
          </select>
        </div>

        @if (loading()) {
          <p class="muted">Loading...</p>
        } @else if (error()) {
          <div class="alert info">The datasets are not available right now. Check that the Gateway is running.</div>
        } @else if (visible().length === 0) {
          <div class="card"><p class="muted">No dataset matches your search.</p></div>
        } @else {
          <div class="row">
            @for (d of visible(); track d.id) {
              <a class="card dataset-card" [routerLink]="['/catalogue', d.id]">
                <img [src]="art(d.id)" alt="" />
                <span class="body">
                  <b>{{ d.titre }}</b>
                  <span class="muted">{{ d.description || 'No description' }}</span>
                  <span><app-visibility-badge [level]="d.visibiliteEffective" /> <span class="muted">{{ d.format }}</span></span>
                  <span class="more">View details →</span>
                </span>
              </a>
            }
          </div>
        }
      </div>
    </app-frame>
  `,
  styles: `
    .filters { display: flex; gap: 12px; flex-wrap: wrap; align-items: center; }
    .filters .field { margin: 0; width: auto; min-width: 170px; }
    .filters .search { flex: 1; min-width: 220px; }
  `,
})
export class Catalogue {
  private api = inject(ApiService);
  private auth = inject(AuthService);

  readonly datasets = signal<JeuPublic[]>([]);
  readonly loading = signal(true);
  readonly error = signal(false);
  readonly level = signal<'ALL' | Visibilite>('ALL');
  readonly partnerMode = computed(() => this.auth.role() === 'PARTENAIRE' || this.auth.role() === 'ADMIN');
  readonly formats = computed(() => [...new Set(this.datasets().map((d) => d.format).filter((f): f is string => !!f))].sort());

  private queryText = signal('');
  private formatText = signal('');
  private sortKey = signal('recent');
  readonly visible = computed(() => {
    const q = this.queryText().toLowerCase();
    const list = this.datasets().filter((d) =>
      (this.level() === 'ALL' || d.visibiliteEffective === this.level()) &&
      (!this.formatText() || d.format === this.formatText()) &&
      (!q || d.titre.toLowerCase().includes(q) || (d.description ?? '').toLowerCase().includes(q)));
    const key = this.sortKey();
    return [...list].sort((a, b) =>
      key === 'title' ? a.titre.localeCompare(b.titre)
        : key === 'old' ? a.datePublication.localeCompare(b.datePublication) || a.id - b.id
          : b.datePublication.localeCompare(a.datePublication) || b.id - a.id);
  });

  constructor() {
    this.queryText.set(inject(ActivatedRoute).snapshot.queryParamMap.get('q') ?? '');
    const request = this.partnerMode() ? this.api.partnerDatasets() : this.api.publicDatasets();
    request.subscribe({
      next: (list) => { this.datasets.set(list); this.loading.set(false); },
      error: () => { this.error.set(true); this.loading.set(false); },
    });
  }

  get query() { return this.queryText(); }
  set query(v: string) { this.queryText.set(v); }
  get format() { return this.formatText(); }
  set format(v: string) { this.formatText.set(v); }
  get sort() { return this.sortKey(); }
  set sort(v: string) { this.sortKey.set(v); }

  art(id: number): string {
    const kinds: ArtKind[] = ['field', 'wheat', 'tractor', 'drone'];
    return farmArt(kinds[id % kinds.length]);
  }
}