import { Component, input } from '@angular/core';

@Component({
  selector: 'app-logo',
  template: `<svg [attr.width]="size()" [attr.height]="size()" viewBox="0 0 48 48" aria-hidden="true">
    <defs><linearGradient id="lg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#43A357"/><stop offset="1" stop-color="#14532D"/></linearGradient></defs>
    <rect width="48" height="48" rx="14" fill="url(#lg)"/>
    <path d="M12 33C12 20 20 12 35 12C35 26 27 34 15 34Z" fill="#fff"/>
    <path d="M14 32L28 18" stroke="#14532D" stroke-width="2" stroke-linecap="round" fill="none"/>
    <path d="M30 37L38 29" stroke="#F2B705" stroke-width="2.4" fill="none"/>
    <circle cx="29" cy="38" r="4" fill="#F2B705"/><circle cx="39" cy="28" r="4" fill="#F2B705"/>
  </svg>`,
  styles: `:host { display: inline-flex; } svg { display: block; }`,
})
export class Logo {
  readonly size = input(34);
}