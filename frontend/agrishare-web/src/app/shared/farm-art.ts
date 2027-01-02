// Vector farm illustrations drawn in code: sharp at any size, no image files needed.
export type ArtKind = 'hero' | 'field' | 'tractor' | 'wheat' | 'seed' | 'drone';

interface ArtOptions {
  sky: [string, string];
  hills: [string, string, string];
  rows?: [string, string];
  sunX?: number;
  sunY?: number;
  wheat?: boolean;
  tractor?: boolean;
  farm?: boolean;
  trees?: boolean;
  sensors?: boolean;
  drone?: boolean;
  droneX?: number;
  sprout?: boolean;
  network?: boolean;
  noRows?: boolean;
}

const GREEN: [string, string, string] = ['#8CC96B', '#5BAE55', '#3A8B3F'];
const SKY: [string, string] = ['#7EC3EE', '#E6F4F8'];

const PRESETS: Record<ArtKind, ArtOptions> = {
  hero: { sky: SKY, hills: GREEN, drone: true, network: true, farm: true, sensors: true, sunX: 670, droneX: 380 },
  field: { sky: SKY, hills: GREEN, sensors: true, trees: true, sunX: 250 },
  tractor: { sky: ['#9AD0F2', '#EAF5FA'], hills: ['#8CC56B', '#5AA84F', '#3A8B3F'], tractor: true, farm: true, sunX: 200 },
  wheat: { sky: ['#F6B96B', '#FCE8BE'], hills: ['#E0B25A', '#CF9833', '#B87E22'], rows: ['#E3B04A', '#D29A32'], wheat: true, sunX: 560, sunY: 130 },
  seed: { sky: ['#BFE3A8', '#F2F7D6'], hills: ['#9ED384', '#6DBB5E', '#4A9B45'], sprout: true, noRows: true, sunX: 610 },
  drone: { sky: SKY, hills: GREEN, drone: true, sensors: true, droneX: 400, sunX: 190 },
};

const cache = new Map<ArtKind, string>();

export function farmArt(kind: ArtKind): string {
  const hit = cache.get(kind);
  if (hit) { return hit; }
  const uri = 'data:image/svg+xml;base64,' + btoa(build(PRESETS[kind]));
  cache.set(kind, uri);
  return uri;
}

function cloud(x: number, y: number, k: number): string {
  return `<g fill="#fff" opacity=".9"><ellipse cx="${x}" cy="${y}" rx="${60 * k}" ry="${17 * k}"/><ellipse cx="${x + 32 * k}" cy="${y - 12 * k}" rx="${38 * k}" ry="${19 * k}"/><ellipse cx="${x - 30 * k}" cy="${y - 7 * k}" rx="${32 * k}" ry="${15 * k}"/></g>`;
}

function tree(x: number, y: number, k: number): string {
  return `<rect x="${x - 3 * k}" y="${y}" width="${6 * k}" height="${18 * k}" fill="#6B4A2B"/><circle cx="${x}" cy="${y - 6 * k}" r="${20 * k}" fill="#2F7D3C"/><circle cx="${x + 8 * k}" cy="${y - 14 * k}" r="${14 * k}" fill="#43A357"/>`;
}

function sensor(x: number): string {
  return `<g><path d="M${x} 326 V366" stroke="#7a5a3a" stroke-width="5"/><rect x="${x - 10}" y="312" width="20" height="16" rx="4" fill="#F2B705"/><path d="M${x - 14} 303 a20 20 0 0 1 28 0M${x - 22} 294 a32 32 0 0 1 44 0" stroke="#fff" stroke-width="3" fill="none" stroke-linecap="round"/></g>`;
}

function build(o: ArtOptions): string {
  const [skyTop, skyBottom] = o.sky;
  const [h0, h1, h2] = o.hills;
  const [r1, r2] = o.rows ?? ['#62B255', '#4E9C47'];
  const sx = o.sunX ?? 620;
  const sy = o.sunY ?? 105;

  let rows = '';
  if (!o.noRows) {
    for (let i = -9; i < 9; i++) {
      rows += `<path d="M400 262 L${400 + i * 110} 410 L${400 + (i + 1) * 110} 410Z" fill="${i % 2 ? r1 : r2}"/>`;
    }
  }
  let wheat = '';
  if (o.wheat) {
    for (let i = 0; i < 130; i++) {
      const x = (i * 37) % 800;
      const y = 296 + ((i * 53) % 100);
      wheat += `<path d="M${x} ${y} l3 -30" stroke="#A06A14" stroke-width="4" stroke-linecap="round"/><path d="M${x + 3} ${y - 30} l5 -13" stroke="#F2B705" stroke-width="5" stroke-linecap="round"/>`;
    }
  }
  const drone = o.drone
    ? `<g transform="translate(${o.droneX ?? 360} 92)"><path d="M0 24 L-90 230 L90 230Z" fill="#FFF8C8" opacity=".2"/><path d="M-30 8 L-54 0M30 8 L54 0" stroke="#26352D" stroke-width="5"/><ellipse cx="-58" cy="-3" rx="24" ry="4" fill="#26352D" opacity=".7"/><ellipse cx="58" cy="-3" rx="24" ry="4" fill="#26352D" opacity=".7"/><ellipse cx="0" cy="12" rx="32" ry="13" fill="#26352D"/><rect x="-9" y="22" width="18" height="10" rx="4" fill="#111"/><circle cx="0" cy="12" r="4" fill="#F2B705"/></g>`
    : '';
  const farm = o.farm
    ? `<g transform="translate(60 188)"><rect width="74" height="52" fill="#B5472E"/><path d="M-6 0 L37 -28 L80 0Z" fill="#7C2D1E"/><rect x="27" y="22" width="20" height="30" fill="#F4E3C8"/><rect x="88" y="-16" width="24" height="68" rx="3" fill="#D9DDD6"/><path d="M88 -16 a12 12 0 0 1 24 0Z" fill="#9AA39A"/></g>`
    : '';
  const tractor = o.tractor
    ? `<g transform="translate(480 236)"><rect x="0" y="30" width="116" height="34" rx="8" fill="#2E8B3F"/><rect x="64" y="0" width="46" height="40" rx="6" fill="#256F33"/><rect x="70" y="7" width="32" height="22" rx="3" fill="#CFE9F5"/><rect x="14" y="14" width="6" height="18" fill="#555"/><circle cx="26" cy="68" r="26" fill="#1c2b21"/><circle cx="26" cy="68" r="11" fill="#F2B705"/><circle cx="98" cy="76" r="17" fill="#1c2b21"/><circle cx="98" cy="76" r="7" fill="#F2B705"/></g>`
    : '';
  const sprout = o.sprout
    ? `<ellipse cx="400" cy="415" rx="200" ry="62" fill="#5A3E2B"/><path d="M170 420 C165 350 250 322 330 352 L400 392 L400 420Z" fill="#B67A4A"/><path d="M630 420 C635 350 550 322 470 352 L400 392 L400 420Z" fill="#C58B58"/><path d="M400 400 C400 340 392 290 400 220" stroke="#2E8B3F" stroke-width="11" fill="none"/><path d="M400 282 C335 282 298 235 312 188 C370 188 400 225 400 282Z" fill="#43A357"/><path d="M400 250 C467 250 504 204 490 158 C432 158 400 198 400 250Z" fill="#6CC070"/>`
    : '';
  const points: [number, number][] = [[120, 60], [230, 115], [340, 52], [480, 95], [570, 42], [700, 104]];
  const network = o.network
    ? points.map((p, i) => (i ? `<path d="M${points[i - 1][0]} ${points[i - 1][1]} L${p[0]} ${p[1]}" stroke="#fff" stroke-opacity=".55" stroke-width="2"/>` : '') + `<circle cx="${p[0]}" cy="${p[1]}" r="5" fill="#fff" fill-opacity=".85"/>`).join('')
    : '';
  const trees = o.farm || o.trees ? tree(290, 208, 1) + tree(335, 216, 0.75) + tree(700, 196, 1.1) : '';
  const sensors = o.sensors ? sensor(150) + sensor(655) : '';

  return `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 800 400" preserveAspectRatio="xMidYMid slice"><defs><linearGradient id="s" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="${skyTop}"/><stop offset="1" stop-color="${skyBottom}"/></linearGradient><clipPath id="c"><rect y="292" width="800" height="110"/></clipPath></defs><rect width="800" height="400" fill="url(#s)"/><circle cx="${sx}" cy="${sy}" r="100" fill="#FFF6D0" opacity=".3"/><circle cx="${sx}" cy="${sy}" r="46" fill="#FFF3C4"/>${cloud(150, 70, 1)}${cloud(450, 45, 0.7)}${cloud(690, 150, 0.8)}<path d="M0 215 L90 170 L170 205 L270 150 L380 200 L480 160 L600 205 L720 165 L800 200 V260H0Z" fill="${h0}" opacity=".45"/><path d="M0 235 C150 195 300 225 450 205 S700 185 800 215 V400H0Z" fill="${h0}"/>${farm}${trees}<path d="M0 285 C200 245 380 295 560 258 S740 255 800 275 V400H0Z" fill="${h1}"/><path d="M0 330 V400H800 V300 C600 320 400 290 0 330Z" fill="${h2}"/><g clip-path="url(#c)">${rows}</g>${wheat}${sensors}${tractor}${sprout}${network}${drone}</svg>`;
}