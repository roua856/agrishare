import { Component, computed, input } from '@angular/core';
import { Visibilite } from '../core/models';

@Component({
  selector: 'app-visibility-badge',
  template: `<span class="badge" [class]="css()">{{ label() }}</span>`,
})
export class VisibilityBadge {
  readonly level = input.required<Visibilite>();
  readonly label = computed(() => ({ PRIVE: 'Private', PARTENAIRES: 'Partners', PUBLIC: 'Public' })[this.level()]);
  readonly css = computed(() => ({ PRIVE: 'private', PARTENAIRES: 'partners', PUBLIC: 'public' })[this.level()]);
}