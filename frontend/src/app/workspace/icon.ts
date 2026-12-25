import { Component, input } from '@angular/core';

const paths = {
  chat: 'M21 12a9 9 0 0 1-13 8l-5 1 1-5a9 9 0 1 1 17-4ZM8 10h8m-8 4h5',
  split: 'M4 4h16q1 0 1 1v14q0 1-1 1H4q-1 0-1-1V5q0-1 1-1ZM13 4v16',
  inspect: 'M2 12h5l3-9 4 18 3-9h5',
  float: 'M15 8V3H3v12h5m1-6h12v12H9z',
  add: 'M5 12h14M12 5v14',
  copy: 'M9 9h12v12H9zM5 15H3V3h12v2',
  check: 'm4 12 5 5L20 6',
  arrow: 'M12 20V4m-7 7 7-7 7 7',
  chevron: 'm6 9 6 6 6-6',
  server: 'M3 4h18v6H3zM3 14h18v6H3zM7 7h1m-1 10h1',
  cloud: 'M6 18a4.5 4.5 0 0 1-.7-9 7 7 0 0 1 13.4.8A4.2 4.2 0 0 1 18 18z',
  cube: 'm12 2 9 5v10l-9 5-9-5V7zM3 7l9 5 9-5m-9 5v10M7.5 4.5l9 5',
  sliders:
    'M3 7h4m4 0h10M3 17h10m4 0h4M7 7a2 2 0 1 0 4 0 2 2 0 1 0-4 0m6 10a2 2 0 1 0 4 0 2 2 0 1 0-4 0',
  code: 'm7 7-5 5 5 5m10-10 5 5-5 5M14 4l-4 16',
  globe: 'M21 12a9 9 0 1 1-18 0 9 9 0 1 1 18 0ZM3 12h18M12 3q8 9 0 18-8-9 0-18Z',
  math: 'M5 2h14v20H5zM8 6h8m-8 4h.3m3.6 0h.3m3.6 0h.3M8 14h.3m3.6 0h.3m3.6 0h.3M8 18h.3m3.6 0h.3m3.6 0h.3',
  download: 'M4 16v4h16v-4M12 3v12m-5-5 5 5 5-5',
  timer: 'M20 14a8 8 0 1 1-16 0 8 8 0 1 1 16 0ZM10 2h4m-2 12 3-4m3-2 2-2',
  repeat: 'M20 7h-13a4 4 0 0 0-4 4m13-8 4 4-4 4M4 17h13a4 4 0 0 0 4-4m-13 8-4-4 4-4',
  tools: 'M21 8a6 6 0 0 1-8 6l-7 7a2.1 2.1 0 0 1-3-3l7-7a6 6 0 0 1 7-8l-4 4 4 4 4-4Z',
  monitor: 'M3 4h18v13H3zM12 17v4m-4 0h8',
  cpu: 'M5 5h14v14H5zM9 9h6v6H9zM9 2v3m6-3v3M9 19v3m6-3v3M2 9h3m-3 6h3m14-6h3m-3 6h3',
  terminal: 'm4 6 6 6-6 6m9 0h7',
  pulse: 'M12 3a9 9 0 1 0 9 9M12 7a5 5 0 1 0 5 5M12 12l8-8',
  token: 'm3 8 9-5 9 5-9 5zM3 12l9 5 9-5M3 16l9 5 9-5',
  text: 'M4 4h16M4 9h12M4 14h16M4 19h8',
};

@Component({
  selector: 'app-icon',
  host: { 'aria-hidden': 'true' },
  template: `<svg
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    stroke-width="1.75"
    stroke-linecap="round"
    stroke-linejoin="round"
  >
    <path [attr.d]="path[name()]" />
  </svg>`,
  styles: `
    :host {
      display: inline-flex;
      flex: none;
      width: var(--icon, 17px);
      height: var(--icon, 17px);
    }
    svg {
      width: 100%;
      height: 100%;
    }
  `,
})
export class Icon {
  readonly name = input.required<keyof typeof paths>();
  readonly path = paths;
}
