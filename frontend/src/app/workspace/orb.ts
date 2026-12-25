import { Component, ElementRef, afterNextRender, inject, DestroyRef } from '@angular/core';

// Render only while the welcome screen is visible. No network assets or timers during a chat.
@Component({
  selector: 'app-orb',
  host: { 'aria-hidden': 'true' },
  template: '<canvas width="720" height="480"></canvas>',
  styles: `
    :host {
      display: block;
      position: relative;
      aspect-ratio: 1;
    }
    canvas {
      position: absolute;
      width: 187.5%;
      height: 125%;
      top: -12.5%;
      left: -43.75%;
      pointer-events: none;
    }
  `,
})
export class Orb {
  private host = inject(ElementRef<HTMLElement>);
  private destroy = inject(DestroyRef);
  constructor() {
    afterNextRender(() => {
      if (!window.matchMedia || !window.IntersectionObserver) return;
      const canvas = this.host.nativeElement.querySelector('canvas')!;
      const ctx = canvas.getContext('2d');
      if (!ctx) return;
      ctx.translate(360, 240);
      const gradient = ctx.createLinearGradient(-160, -60, 160, 80);
      gradient.addColorStop(0, '#2fdfff');
      gradient.addColorStop(0.42, '#638cff');
      gradient.addColorStop(0.76, '#9260ff');
      gradient.addColorStop(1, '#da7aff');
      ctx.fillStyle = ctx.strokeStyle = gradient;
      ctx.globalCompositeOperation = 'lighter';
      const reduce = window.matchMedia('(prefers-reduced-motion: reduce)');
      let frame = 0,
        last = -100,
        visible = false;
      const tick = (now: number) => {
        if (now - last > 45) {
          last = now;
          this.draw(ctx, now / 2600);
        }
        frame = requestAnimationFrame(tick);
      };
      const refresh = () => {
        cancelAnimationFrame(frame);
        if (!visible) return;
        if (reduce.matches) this.draw(ctx, 0);
        else frame = requestAnimationFrame(tick);
      };
      const observer = new IntersectionObserver(([entry]) => {
        visible = entry.isIntersecting;
        refresh();
      });
      observer.observe(canvas);
      reduce.addEventListener('change', refresh);
      this.destroy.onDestroy(() => {
        cancelAnimationFrame(frame);
        reduce.removeEventListener('change', refresh);
        observer.disconnect();
      });
    });
  }

  private draw(ctx: CanvasRenderingContext2D, t: number) {
    ctx.clearRect(-360, -240, 720, 480);
    const tilt = 0.39 + 0.18 * Math.cos(t);
    const cos = Math.cos(tilt),
      sin = Math.sin(tilt);
    // Each latitude is displaced along the surface, then projected at a slight tilt.
    for (let i = 1; i < 76; i++) {
      const lat = Math.PI * (i / 76 - 0.5);
      const ring = Math.cos(lat);
      const samples = Math.ceil(145 * ring) + 20;
      ctx.beginPath();
      for (let j = 0; j <= samples; j++) {
        const a = (2 * Math.PI * j) / samples;
        const b =
          lat +
          ring * (0.22 * Math.sin(3 * a + 3 * lat + t) + 0.14 * Math.sin(2 * a - 4 * lat - t));
        const radius =
          158 + ring * (9 * Math.cos(a * 4 - 2 * lat + t) + 8 * Math.sin(6 * lat + a - t));
        const x = radius * Math.cos(b) * Math.cos(a);
        const z = radius * Math.cos(b) * Math.sin(a);
        const y = radius * Math.sin(b) * cos - z * sin;
        const px = 0.938 * x + 0.347 * y,
          py = 0.938 * y - 0.347 * x;
        ctx.lineTo(px, py);
        const light = 0.5 + z / 360;
        const d = 1.2 + light * 1.6;
        ctx.globalAlpha = 0.22 + light * 0.61;
        ctx.fillRect(px, py, d, d);
      }
      ctx.globalAlpha = 0.18;
      ctx.lineWidth = 0.9;
      ctx.stroke();
    }
    // A sparse halo of particles, stable across frames.
    for (let i = 1; i < 460; i++) {
      const a = i * 2.39996 + 0.05 * t;
      const r = 168 + Math.pow(i / 460, 2) * 156;
      ctx.globalAlpha = 0.75 * (1 - i / 460);
      const size = i % 7 === 0 ? 3 : 1.55;
      ctx.fillRect(r * Math.cos(a), r * Math.sin(a), size, size);
    }
  }
}
