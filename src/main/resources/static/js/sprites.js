/**
 * DevCity Procedural 16-Bit Pixel Art Sprite Generator
 * Generates crisp pixel sprites onto offscreen canvases for maximum performance.
 */
class SpriteSheet {
  constructor() {
    this.cache = new Map();
    this.tileSize = 16;
  }

  get(name, variant = 0) {
    // Only animate sprites that depend on tick
    const animated = name.startsWith('char_') || name.startsWith('pedestal_') || name === 'hologram_pod' ||
      name === 'server_rack' || name === 'pipeline_conveyor' || name === 'tile_water' ||
      name === 'trophy_legendary' || name === 'cosmetic_arcade' || name === 'cosmetic_bonsai';
    const key = animated ? `${name}_${variant % 16}` : `${name}_0`;

    if (this.cache.has(key)) {
      return this.cache.get(key);
    }
    const canvas = document.createElement('canvas');
    canvas.width = 16;
    canvas.height = 16;
    const ctx = canvas.getContext('2d');
    ctx.imageSmoothingEnabled = false;

    this.renderProceduralSprite(ctx, name, variant);
    this.cache.set(key, canvas);
    return canvas;
  }

  renderProceduralSprite(ctx, name, variant) {
    const w = 16, h = 16;

    if (name.startsWith('char_')) {
      this.drawCharacter(ctx, name, variant);
      return;
    }

    switch (name) {
      case 'tile_grass':
        ctx.fillStyle = '#2d5a27';
        ctx.fillRect(0, 0, w, h);
        ctx.fillStyle = '#386f31';
        ctx.fillRect(2, 3, 2, 2);
        ctx.fillRect(8, 9, 2, 2);
        ctx.fillRect(12, 4, 1, 1);
        ctx.fillStyle = '#1e3f1a';
        ctx.fillRect(5, 12, 2, 1);
        break;

      case 'tile_road':
        ctx.fillStyle = '#334155';
        ctx.fillRect(0, 0, w, h);
        ctx.fillStyle = '#475569';
        ctx.fillRect(0, 0, w, 1);
        ctx.fillRect(0, 0, 1, h);
        ctx.fillStyle = '#1e293b';
        ctx.fillRect(w - 1, 0, 1, h);
        ctx.fillRect(0, h - 1, w, 1);
        break;

      case 'tile_sidewalk':
        ctx.fillStyle = '#64748b';
        ctx.fillRect(0, 0, w, h);
        ctx.fillStyle = '#94a3b8';
        ctx.fillRect(1, 1, 14, 1);
        ctx.fillStyle = '#475569';
        ctx.fillRect(0, 15, 16, 1);
        break;

      case 'tile_water':
        ctx.fillStyle = '#0284c7';
        ctx.fillRect(0, 0, w, h);
        ctx.fillStyle = '#38bdf8';
        const wave = Math.round(Math.sin(variant * 0.4) * 2);
        ctx.fillRect(2 + wave, 4, 5, 2);
        ctx.fillRect(8 - wave, 10, 6, 2);
        break;

      case 'tile_tree':
        ctx.fillStyle = '#15803d';
        ctx.fillRect(2, 1, 12, 10);
        ctx.fillStyle = '#22c55e';
        ctx.fillRect(4, 2, 8, 4);
        ctx.fillStyle = '#78350f';
        ctx.fillRect(7, 10, 3, 6);
        break;

      case 'tile_lamp':
        ctx.fillStyle = '#334155';
        ctx.fillRect(7, 4, 2, 12);
        ctx.fillStyle = '#fbbf24';
        ctx.fillRect(6, 1, 4, 3);
        break;

      case 'arena_pillar':
        ctx.fillStyle = '#312e81';
        ctx.fillRect(2, 1, 12, 14);
        ctx.fillStyle = '#fbbf24';
        ctx.fillRect(3, 2, 10, 2);
        ctx.fillRect(6, 6, 4, 5);
        break;

      case 'floor_hardwood':
        ctx.fillStyle = '#78350f';
        ctx.fillRect(0, 0, w, h);
        ctx.fillStyle = '#92400e';
        ctx.fillRect(0, 0, w, 1);
        ctx.fillRect(0, 8, w, 1);
        ctx.fillStyle = '#451a03';
        ctx.fillRect(6, 0, 1, 8);
        ctx.fillRect(12, 8, 1, 8);
        break;

      case 'floor_tile_light':
        ctx.fillStyle = '#f1f5f9';
        ctx.fillRect(0, 0, w, h);
        ctx.fillStyle = '#cbd5e1';
        ctx.fillRect(0, 0, w, 1);
        ctx.fillRect(0, 0, 1, h);
        break;

      case 'floor_cyber_grid':
        ctx.fillStyle = '#0f172a';
        ctx.fillRect(0, 0, w, h);
        ctx.fillStyle = '#06b6d4';
        ctx.fillRect(0, 0, w, 1);
        ctx.fillRect(0, 0, 1, h);
        ctx.fillStyle = '#083344';
        ctx.fillRect(2, 2, 12, 12);
        break;

      case 'floor_concrete':
        ctx.fillStyle = '#475569';
        ctx.fillRect(0, 0, w, h);
        ctx.fillStyle = '#64748b';
        ctx.fillRect(3, 4, 2, 1);
        ctx.fillRect(10, 11, 2, 1);
        break;

      case 'floor_marble':
        ctx.fillStyle = '#f8fafc';
        ctx.fillRect(0, 0, w, h);
        ctx.fillStyle = '#e2e8f0';
        ctx.fillRect(1, 1, 7, 7);
        ctx.fillRect(8, 8, 7, 7);
        ctx.fillStyle = '#cbd5e1';
        ctx.fillRect(0, 0, w, 1);
        ctx.fillRect(0, 0, 1, h);
        break;

      case 'wall_stone':
        ctx.fillStyle = '#334155';
        ctx.fillRect(0, 0, w, h);
        ctx.fillStyle = '#475569';
        ctx.fillRect(0, 0, 8, 6);
        ctx.fillRect(8, 8, 8, 6);
        ctx.fillStyle = '#1e293b';
        ctx.fillRect(0, 7, 16, 1);
        ctx.fillRect(0, 15, 16, 1);
        break;

      case 'wall_paint_purple':
        ctx.fillStyle = '#581c87';
        ctx.fillRect(0, 0, w, h);
        ctx.fillStyle = '#7e22ce';
        ctx.fillRect(1, 1, 14, 14);
        break;

      case 'wall_dark_tech':
        ctx.fillStyle = '#020617';
        ctx.fillRect(0, 0, w, h);
        ctx.fillStyle = '#1e1b4b';
        ctx.fillRect(1, 1, 14, 14);
        ctx.fillStyle = '#38bdf8';
        ctx.fillRect(3, 8, 10, 1);
        break;

      case 'wall_corrugated':
        ctx.fillStyle = '#374151';
        ctx.fillRect(0, 0, w, h);
        ctx.fillStyle = '#4b5563';
        for (let x = 0; x < 16; x += 4) ctx.fillRect(x, 0, 2, 16);
        break;

      case 'wall_gold_trim':
        ctx.fillStyle = '#1e293b';
        ctx.fillRect(0, 0, w, h);
        ctx.fillStyle = '#fbbf24';
        ctx.fillRect(0, 0, 16, 2);
        ctx.fillRect(0, 14, 16, 2);
        break;

      case 'server_rack':
        ctx.fillStyle = '#0f172a';
        ctx.fillRect(2, 0, 12, 16);
        ctx.fillStyle = '#334155';
        ctx.fillRect(3, 2, 10, 3);
        ctx.fillRect(3, 7, 10, 3);
        ctx.fillRect(3, 12, 10, 3);
        ctx.fillStyle = (variant % 2 === 0) ? '#22c55e' : '#ef4444';
        ctx.fillRect(4, 3, 2, 1);
        ctx.fillStyle = (variant % 3 === 0) ? '#38bdf8' : '#eab308';
        ctx.fillRect(7, 3, 2, 1);
        break;

      case 'vault_safe':
        ctx.fillStyle = '#1e293b';
        ctx.fillRect(1, 1, 14, 14);
        ctx.fillStyle = '#ef4444';
        ctx.fillRect(3, 3, 10, 10);
        ctx.fillStyle = '#94a3b8';
        ctx.fillRect(6, 6, 4, 4);
        ctx.fillStyle = '#fbbf24';
        ctx.fillRect(7, 7, 2, 2);
        break;

      case 'workbench':
        ctx.fillStyle = '#92400e';
        ctx.fillRect(1, 4, 14, 8);
        ctx.fillStyle = '#b45309';
        ctx.fillRect(2, 5, 12, 6);
        ctx.fillStyle = '#38bdf8';
        ctx.fillRect(4, 6, 4, 3);
        ctx.fillStyle = '#78350f';
        ctx.fillRect(2, 12, 2, 4);
        ctx.fillRect(12, 12, 2, 4);
        break;

      case 'easel':
        ctx.fillStyle = '#b45309';
        ctx.fillRect(7, 1, 2, 15);
        ctx.fillRect(3, 11, 10, 2);
        ctx.fillStyle = '#f8fafc';
        ctx.fillRect(4, 3, 8, 7);
        ctx.fillStyle = '#ec4899';
        ctx.fillRect(6, 5, 4, 3);
        break;

      case 'dual_monitors':
        ctx.fillStyle = '#1e293b';
        ctx.fillRect(2, 8, 12, 7);
        ctx.fillStyle = '#0284c7';
        ctx.fillRect(1, 2, 6, 5);
        ctx.fillRect(9, 2, 6, 5);
        ctx.fillStyle = '#38bdf8';
        ctx.fillRect(2, 3, 4, 3);
        ctx.fillRect(10, 3, 4, 3);
        break;

      case 'hologram_pod':
        ctx.fillStyle = '#0f172a';
        ctx.fillRect(2, 10, 12, 6);
        ctx.fillStyle = '#06b6d4';
        const bob = Math.round(Math.sin(variant * 0.4) * 2);
        ctx.fillRect(5, 3 + bob, 6, 6);
        ctx.fillStyle = '#a5f3fc';
        ctx.fillRect(7, 4 + bob, 2, 2);
        break;

      case 'docker_crate':
        ctx.fillStyle = '#0284c7';
        ctx.fillRect(1, 2, 14, 13);
        ctx.fillStyle = '#0369a1';
        ctx.fillRect(2, 3, 12, 11);
        ctx.fillStyle = '#38bdf8';
        ctx.fillRect(4, 5, 8, 7);
        break;

      case 'pipeline_conveyor':
        ctx.fillStyle = '#334155';
        ctx.fillRect(0, 4, 16, 9);
        ctx.fillStyle = '#64748b';
        const offset = (variant % 4);
        for (let x = -4 + offset; x < 16; x += 4) ctx.fillRect(x, 5, 2, 7);
        break;

      case 'cosmetic_arcade':
        ctx.fillStyle = '#312e81';
        ctx.fillRect(3, 1, 10, 14);
        ctx.fillStyle = (variant % 4 < 2) ? '#ec4899' : '#38bdf8';
        ctx.fillRect(4, 3, 8, 5);
        ctx.fillStyle = '#fbbf24';
        ctx.fillRect(5, 9, 2, 2);
        ctx.fillRect(9, 9, 2, 2);
        break;

      case 'cosmetic_bonsai':
        ctx.fillStyle = '#78350f';
        ctx.fillRect(5, 11, 6, 4);
        ctx.fillStyle = '#92400e';
        ctx.fillRect(7, 6, 2, 5);
        ctx.fillStyle = (variant % 6 < 3) ? '#22c55e' : '#06b6d4';
        ctx.fillRect(3, 3, 10, 5);
        break;

      case 'cosmetic_coffee':
        ctx.fillStyle = '#78350f';
        ctx.fillRect(2, 7, 12, 8);
        ctx.fillStyle = '#94a3b8';
        ctx.fillRect(4, 3, 8, 4);
        ctx.fillStyle = '#fbbf24';
        ctx.fillRect(6, 5, 4, 2);
        break;

      case 'terminal_screen':
      case 'terminal_ai':
      case 'terminal_memento':
        ctx.fillStyle = '#1e293b';
        ctx.fillRect(2, 2, 12, 14);
        ctx.fillStyle = (name === 'terminal_ai') ? '#10b981' : (name === 'terminal_memento' ? '#a855f7' : '#38bdf8');
        ctx.fillRect(4, 4, 8, 6);
        ctx.fillStyle = '#ffffff';
        ctx.fillRect(5, 6, 3, 1);
        break;

      case 'pedestal_blue':
      case 'pedestal_pink':
      case 'pedestal_green':
      case 'pedestal_orange':
      case 'pedestal_red':
      case 'pedestal_cyan':
      case 'pedestal_gold':
        this.drawPedestal(ctx, name, variant);
        break;

      case 'trophy_common':
      case 'trophy_rare':
      case 'trophy_epic':
      case 'trophy_legendary':
        this.drawTrophy(ctx, name, variant);
        break;

      default:
        ctx.fillStyle = '#64748b';
        ctx.fillRect(0, 0, w, h);
    }
  }

  drawPedestal(ctx, name, variant) {
    let mainColor = '#3b82f6';
    if (name.includes('pink')) mainColor = '#ec4899';
    if (name.includes('green')) mainColor = '#10b981';
    if (name.includes('orange')) mainColor = '#f59e0b';
    if (name.includes('red')) mainColor = '#ef4444';
    if (name.includes('cyan')) mainColor = '#06b6d4';
    if (name.includes('gold')) mainColor = '#fbbf24';

    ctx.fillStyle = '#1e293b';
    ctx.fillRect(3, 9, 10, 7);
    ctx.fillStyle = '#334155';
    ctx.fillRect(2, 8, 12, 2);

    const floatY = Math.round(Math.sin(variant * 0.4) * 2);
    ctx.fillStyle = mainColor;
    ctx.fillRect(5, 2 + floatY, 6, 6);
    ctx.fillStyle = '#ffffff';
    ctx.fillRect(7, 4 + floatY, 2, 2);

    if (name.includes('gold')) {
      ctx.strokeStyle = '#fef08a';
      ctx.strokeRect(4, 1 + floatY, 8, 8);
    }
  }

  drawTrophy(ctx, name, variant) {
    let cupColor = '#94a3b8';
    if (name.includes('rare')) cupColor = '#38bdf8';
    if (name.includes('epic')) cupColor = '#c084fc';
    if (name.includes('legendary')) cupColor = '#fbbf24';

    ctx.fillStyle = '#1e293b';
    ctx.fillRect(4, 12, 8, 4);
    ctx.fillStyle = cupColor;
    ctx.fillRect(7, 9, 2, 3);
    ctx.fillRect(5, 4, 6, 5);
    ctx.fillRect(3, 5, 2, 3);
    ctx.fillRect(11, 5, 2, 3);

    if (name.includes('legendary') && (variant % 2 === 0)) {
      ctx.fillStyle = '#ffffff';
      ctx.fillRect(8, 2, 2, 2);
    }
  }

  drawCharacter(ctx, name, variant) {
    let shirtColor = '#22c55e';
    if (name.includes('blue')) shirtColor = '#3b82f6';
    if (name.includes('purple')) shirtColor = '#a855f7';
    if (name.includes('cyan')) shirtColor = '#06b6d4';
    if (name.includes('orange')) shirtColor = '#f97316';
    if (name.includes('yellow')) shirtColor = '#eab308';
    if (name.includes('pink')) shirtColor = '#ec4899';
    if (name.includes('red')) shirtColor = '#ef4444';

    const dir = variant % 4;
    const walkStep = Math.floor(variant / 4) % 2;

    ctx.fillStyle = '#451a03';
    ctx.fillRect(4, 1, 8, 4);

    ctx.fillStyle = '#fbcfe8';
    ctx.fillRect(5, 3, 6, 4);

    if (dir !== 3) {
      ctx.fillStyle = '#0f172a';
      if (dir === 0) {
        ctx.fillRect(6, 4, 1, 1);
        ctx.fillRect(9, 4, 1, 1);
      } else if (dir === 1) {
        ctx.fillRect(5, 4, 1, 1);
      } else if (dir === 2) {
        ctx.fillRect(10, 4, 1, 1);
      }
    }

    ctx.fillStyle = shirtColor;
    ctx.fillRect(4, 7, 8, 5);

    ctx.fillStyle = '#1e293b';
    if (walkStep === 0) {
      ctx.fillRect(5, 12, 2, 4);
      ctx.fillRect(9, 12, 2, 3);
    } else {
      ctx.fillRect(5, 12, 2, 3);
      ctx.fillRect(9, 12, 2, 4);
    }
  }
}

window.spriteSheet = new SpriteSheet();
