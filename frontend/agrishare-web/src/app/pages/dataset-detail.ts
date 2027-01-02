import { Component, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { JeuPublic, Metadonnee } from '../core/models';
import { Frame } from '../layout/frame';
import { farmArt } from '../shared/farm-art';
import { Icon } from '../shared/icon';
import { VisibilityBadge } from '../shared/visibility-badge';

@Component({
  selector: 'app-dataset-detail',
  imports: [Frame, RouterLink, Icon, VisibilityBadge],
  template: `
    <app-frame>
      <div class="stack">
        <div class="banner" [style.background-image]="background">
          <a class="btn outline" routerLink="/catalogue"><app-icon name="back" [size]="16" /> Back</a>
        </div>

        @if (error()) {
          <div class="alert info">This dataset was not found, or it is not visible for your access level.</div>
        } @else if (dataset(); as d) {
          <div class="row">
            <div class="card stack grow">
              <div class="title">
                <h1>{{ d.titre }}</h1>
                <app-visibility-badge [level]="d.visibiliteEffective" />
              </div>
              <p class="muted">{{ d.description || 'No description.' }}</p>
              <div class="chips">
                <span class="chip">Format <b>{{ d.format || 'n/a' }}</b></span>
                <span class="chip">Published <b>{{ d.datePublication }}</b></span>
              </div>
              <div class="actions">
                <button type="button" class="btn" (click)="copy()"><app-icon name="copy" [size]="16" /> {{ copied() ? 'Copied' : 'Copy API call' }}</button>
                <button type="button" class="btn outline" (click)="download()"><app-icon name="download" [size]="16" /> Download metadata (JSON)</button>
              </div>
            </div>
            <div class="card stack">
              <h2>API access</h2>
              <div class="code">{{ apiCall() }}</div>
              <p class="muted small">{{ partner() ? 'Partner access uses your API key.' : 'Public, read-only, limited to 60 requests per minute.' }}</p>
            </div>
          </div>

          <div class="card">
            <h2>Metadata</h2>
            @if (metadata().length === 0) {
              <p class="muted">No metadata for this dataset.</p>
            } @else {
              <table>
                <tr><th>Key</th><th>Value</th></tr>
                @for (m of metadata(); track m.id) { <tr><td>{{ m.cle }}</td><td>{{ m.valeur }}</td></tr> }
              </table>
            }
          </div>
        } @else {
          <p class="muted">Loading...</p>
        }
      </div>
    </app-frame>
  `,
  styles: `
    .banner { min-height: 200px; border-radius: 24px; background-size: cover; background-position: center; padding: 20px; }
    .grow { flex: 2; }
    .title { display: flex; gap: 12px; align-items: center; flex-wrap: wrap; }
    .chips, .actions { display: flex; gap: 12px; flex-wrap: wrap; }
    .chip { background: var(--card); border: 1px solid var(--line); border-radius: 12px; padding: 8px 14px; }
    .small { font-size: 12px; margin: 0; }
  `,
})
export class DatasetDetail {
  private api = inject(ApiService);
  private auth = inject(AuthService);

  private id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));
  readonly dataset = signal<JeuPublic | null>(null);
  readonly metadata = signal<Metadonnee[]>([]);
  readonly error = signal(false);
  readonly copied = signal(false);
  readonly background = `url(${farmArt('field')})`;
  readonly partner = computed(() => this.auth.role() === 'PARTENAIRE' || this.auth.role() === 'ADMIN');
  readonly apiCall = computed(() => this.partner()
    ? `curl -H "X-API-KEY: <your key>" ${location.origin}/partner/datasets/${this.id}`
    : `curl ${location.origin}/public/datasets/${this.id}`);

  constructor() {
    const detail = this.partner() ? this.api.partnerDataset(this.id) : this.api.publicDataset(this.id);
    const meta = this.partner() ? this.api.partnerMetadata(this.id) : this.api.publicMetadata(this.id);
    detail.subscribe({ next: (d) => this.dataset.set(d), error: () => this.error.set(true) });
    meta.subscribe({ next: (m) => this.metadata.set(m), error: () => this.metadata.set([]) });
  }

  copy(): void {
    navigator.clipboard?.writeText(this.apiCall()).then(() => {
      this.copied.set(true);
      setTimeout(() => this.copied.set(false), 1500);
    });
  }

  download(): void {
    const blob = new Blob([JSON.stringify({ dataset: this.dataset(), metadata: this.metadata() }, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `dataset-${this.id}.json`;
    a.click();
    URL.revokeObjectURL(url);
  }
}