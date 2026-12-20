/**
 * DevCity HD-2D Pixel Scene Engine
 * Uses the exact HD-2D pixel-art scene assets (City, Neighborhood, Apartment, ML Lab,
 * Server Room, Design Studio) in a unified 1024x576 coordinate space, layered with live
 * interactive hotspots, labeled apartment room doors, animated residents, 28-day streak
 * grids, poster/postcard frames, and 3-row project shelf pedestals.
 */
class IsometricCityEngine {
  constructor(canvas) {
    this.canvas = canvas;
    this.ctx = canvas.getContext('2d');

    this.viewMode = 'CITY_VIEW'; // CITY_VIEW | NEIGHBORHOOD_VIEW | APARTMENT_VIEW | ROOM_VIEW | ARENA_VIEW
    this.neighborhoods = [];
    this.arenaSpots = [];
    this.selectedNeighborhood = null;
    this.selectedApartment = null;
    this.selectedResident = null;
    this.selectedRoom = null;
    this.selectedArena = null;
    this.activeShelfIndex = 0;
    this.activeFloorIndex = 0;

    // 1024x576 virtual scene dimensions centered at (0,0) -> (-512, -288)
    this.sceneW = 1024;
    this.sceneH = 576;

    this.cam = { x: -190, y: 4, zoom: 0.9, targetZoom: 0.9 };
    this.isDragging = false;
    this.dragMoved = false;
    this.dragStart = { x: 0, y: 0 };
    this.mouse = { x: 0, y: 0 };

    this.hitboxes = [];
    this.hoveredHitbox = null;
    this.tick = 0;

    // Slow, grounded strolling citizens walking smoothly along sidewalks without jumping
    this.townsfolk = Array.from({ length: 12 }, (_, i) => ({
      pos: (i * 0.43) % 1,
      dir: i % 2 === 0 ? 1 : -1,
      speed: 0.00014 + (i % 3) * 0.00005,
      lane: i % 3,
      shirt: ['#38bdf8', '#ec4899', '#22c55e', '#fbbf24', '#a855f7'][i % 5]
    }));

    // Preload HD-2D pixel-art scene assets
    this.images = {};
    this.assetSources = {
      city: 'assets/city_view.jpg',
      neighborhood: 'assets/neighborhood_view.jpg',
      apartment: 'assets/apartment_view.jpg',
      room_lab: 'assets/room_lab.jpg',
      room_server: 'assets/room_server.jpg',
      room_design: 'assets/room_design.jpg',
      arena_code_duel: 'assets/arena_code_duel.jpg',
      arena_hackathon_clash: 'assets/arena_hackathon_clash.jpg',
      arena_ctf_duel: 'assets/arena_ctf_duel.jpg',
      arena_plaza_vs: 'assets/arena_plaza_vs.jpg'
    };
    Object.entries(this.assetSources).forEach(([key, src]) => {
      const img = new Image();
      img.src = src;
      this.images[key] = img;
    });

    this.bindEvents();
    this.resize();
  }

  resize() {
    const dpr = window.devicePixelRatio || 1;
    this.canvas.width = window.innerWidth * dpr;
    this.canvas.height = window.innerHeight * dpr;
    this.ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    this.ctx.imageSmoothingEnabled = true;
    this.ctx.imageSmoothingQuality = 'high';
  }

  bindEvents() {
    window.addEventListener('resize', () => this.resize());

    this.canvas.addEventListener('mousedown', (e) => {
      this.isDragging = true;
      this.dragMoved = false;
      this.dragStart = { x: e.clientX - this.cam.x, y: e.clientY - this.cam.y };
    });

    window.addEventListener('mousemove', (e) => {
      this.mouse = { x: e.clientX, y: e.clientY };
      if (this.isDragging) {
        const nx = e.clientX - this.dragStart.x;
        const ny = e.clientY - this.dragStart.y;
        if (Math.hypot(nx - this.cam.x, ny - this.cam.y) > 4) this.dragMoved = true;
        this.cam.x = nx;
        this.cam.y = ny;
      } else {
        this.updateHover();
      }
    });

    window.addEventListener('mouseup', (e) => {
      if (this.isDragging && !this.dragMoved && e.target === this.canvas) {
        this.handleClick(e.clientX, e.clientY);
      }
      this.isDragging = false;
    });

    this.canvas.addEventListener('wheel', (e) => {
      e.preventDefault();
      const factor = e.deltaY < 0 ? 1.08 : 0.92;
      this.cam.targetZoom = Math.max(0.55, Math.min(2.4, this.cam.targetZoom * factor));
    }, { passive: false });

    window.addEventListener('keydown', (e) => {
      const tag = document.activeElement ? document.activeElement.tagName.toLowerCase() : '';
      if (tag === 'input' || tag === 'textarea' || tag === 'select') return;
      if (e.key === 'Escape') window.navigateBack();
    });
  }

  start() {
    const loop = () => {
      this.tick++;
      this.cam.zoom += (this.cam.targetZoom - this.cam.zoom) * 0.16;
      this.townsfolk.forEach(p => {
        p.pos += p.speed * p.dir;
        if (p.pos >= 1) { p.pos = 1; p.dir = -1; }
        else if (p.pos <= 0) { p.pos = 0; p.dir = 1; }
      });
      this.render();
      requestAnimationFrame(loop);
    };
    requestAnimationFrame(loop);
  }

  // Fits the 1024x576 scene cleanly inside the visible area beside the side inspector
  resetCamera() {
    const inspector = document.getElementById('side-inspector');
    const inspectorOpen = inspector && !inspector.classList.contains('collapsed') && window.innerWidth > 900;
    const rightReserve = inspectorOpen ? 404 : 24;
    const usableW = Math.max(360, window.innerWidth - rightReserve);
    const usableH = Math.max(300, window.innerHeight - 138);

    const fitZoom = Math.min((usableW * 0.95) / this.sceneW, (usableH * 0.94) / this.sceneH);
    const clampedZoom = Math.max(0.58, Math.min(1.35, fitZoom));

    this.cam.x = inspectorOpen ? -(rightReserve / 2) + 8 : 0;
    this.cam.y = 6;
    this.cam.zoom = clampedZoom;
    this.cam.targetZoom = clampedZoom;
  }

  registerHitbox(x, y, w, h, payload) {
    this.hitboxes.push({ minX: x, minY: y, maxX: x + w, maxY: y + h, payload });
  }

  updateHover() {
    const mx = this.mouse.x, my = this.mouse.y;
    let found = null;
    for (let i = this.hitboxes.length - 1; i >= 0; i--) {
      const hb = this.hitboxes[i];
      if (mx >= hb.minX && mx <= hb.maxX && my >= hb.minY && my <= hb.maxY) {
        found = hb;
        break;
      }
    }
    this.hoveredHitbox = found;
    this.canvas.style.cursor = found ? 'pointer' : (this.isDragging ? 'grabbing' : 'grab');
    window.updateCanvasTooltip(found ? found.payload : null, mx, my);
  }

  handleClick(mx, my) {
    for (let i = this.hitboxes.length - 1; i >= 0; i--) {
      const hb = this.hitboxes[i];
      if (mx >= hb.minX && mx <= hb.maxX && my >= hb.minY && my <= hb.maxY) {
        if (hb.payload && hb.payload.kind === 'SWITCH_SHELF') {
          this.activeShelfIndex = hb.payload.shelfIndex;
          window.soundEngine.playInteract();
          return;
        }
        if (hb.payload && hb.payload.kind === 'SWITCH_FLOOR') {
          this.activeFloorIndex = hb.payload.floorIndex;
          window.soundEngine.playDoor();
          return;
        }
        window.onCanvasObjectClick(hb.payload);
        return;
      }
    }
  }

  // Converts image-space pixel coords (0..1024, 0..576) to centered canvas local coords
  ix(px) { return px - this.sceneW / 2; }
  iy(py) { return py - this.sceneH / 2; }

  drawSceneBackground(assetKey) {
    const ctx = this.ctx;
    const x = -this.sceneW / 2;
    const y = -this.sceneH / 2;
    const img = this.images[assetKey];

    // Subtle dark outer frame glow
    ctx.fillStyle = 'rgba(0, 0, 0, 0.55)';
    ctx.fillRect(x - 6, y - 6, this.sceneW + 12, this.sceneH + 12);

    if (img && img.complete && img.naturalWidth > 0) {
      ctx.drawImage(img, x, y, this.sceneW, this.sceneH);
    } else {
      ctx.fillStyle = '#111827';
      ctx.fillRect(x, y, this.sceneW, this.sceneH);
      ctx.fillStyle = '#94a3b8';
      ctx.font = '600 14px "Inter", sans-serif';
      ctx.textAlign = 'center';
      ctx.fillText('Loading HD-2D Scene Artwork...', 0, 0);
    }

    ctx.strokeStyle = 'rgba(56, 189, 248, 0.35)';
    ctx.lineWidth = 2;
    ctx.strokeRect(x, y, this.sceneW, this.sceneH);
  }

  drawGlow(x, y, radius, rgbaInner, rgbaOuter = 'rgba(0,0,0,0)') {
    const ctx = this.ctx;
    const g = ctx.createRadialGradient(x, y, 2, x, y, radius);
    g.addColorStop(0, rgbaInner);
    g.addColorStop(1, rgbaOuter);
    ctx.fillStyle = g;
    ctx.beginPath();
    ctx.arc(x, y, radius, 0, Math.PI * 2);
    ctx.fill();
  }

  // ============================================================================
  // RENDER ENTRYPOINT
  // ============================================================================
  render() {
    const ctx = this.ctx;
    const w = window.innerWidth, h = window.innerHeight;

    const bg = ctx.createRadialGradient(w / 2, h / 2, 120, w / 2, h / 2, Math.max(w, h) * 0.75);
    bg.addColorStop(0, '#0f172a');
    bg.addColorStop(1, '#050811');
    ctx.fillStyle = bg;
    ctx.fillRect(0, 0, w, h);

    this.hitboxes = [];

    ctx.save();
    const cx = w / 2 + this.cam.x;
    const cy = h / 2 + this.cam.y;
    ctx.translate(cx, cy);
    ctx.scale(this.cam.zoom, this.cam.zoom);

    this._t = (lx, ly, lw = 0, lh = 0) => ({
      x: cx + lx * this.cam.zoom,
      y: cy + ly * this.cam.zoom,
      w: lw * this.cam.zoom,
      h: lh * this.cam.zoom
    });

    if (this.viewMode === 'CITY_VIEW') {
      this.renderCityView();
    } else if (this.viewMode === 'NEIGHBORHOOD_VIEW') {
      this.renderNeighborhoodView();
    } else if (this.viewMode === 'APARTMENT_VIEW') {
      this.renderApartmentView();
    } else if (this.viewMode === 'ROOM_VIEW') {
      this.renderRoomView();
    } else if (this.viewMode === 'ARENA_VIEW') {
      this.renderArenaView();
    }

    ctx.restore();
  }

  // ============================================================================
  // 1. CITY VIEW — 1024x576 Dense 13-Neighborhood Pixel City
  // ============================================================================
  renderCityView() {
    this.drawSceneBackground('city');
    const ctx = this.ctx;

    // Map all 13 CityDistrict enum IDs onto the exact matching city blocks in city_view.jpg
    const blockCoords = {
      AI_ML:                   { px: 14,  py: 6,   w: 170, h: 176 },
      RESEARCH:                { px: 208, py: 6,   w: 180, h: 176 },
      COMPETITIVE_PROGRAMMING: { px: 414, py: 6,   w: 200, h: 176 },
      DESIGN:                  { px: 640, py: 6,   w: 168, h: 176 },
      FRONTEND:                { px: 832, py: 6,   w: 178, h: 176 },

      CYBERSECURITY:           { px: 14,  py: 204, w: 170, h: 170 },
      DATA_DB:                 { px: 208, py: 204, w: 180, h: 170 },
      OPEN_SOURCE:             { px: 414, py: 204, w: 200, h: 170 },
      DEVOPS_CLOUD:            { px: 640, py: 204, w: 168, h: 170 },
      MOBILE:                  { px: 832, py: 204, w: 178, h: 170 },

      EMBEDDED_IOT:            { px: 14,  py: 392, w: 254, h: 118 },
      GAME_DEV:                { px: 548, py: 392, w: 196, h: 118 },
      BACKEND:                 { px: 768, py: 392, w: 242, h: 118 }
    };

    // Animated strolling townsfolk along avenues
    const lanes = [this.iy(192), this.iy(380), this.iy(516)];
    this.townsfolk.slice(0, 9).forEach((p, idx) => {
      const tx = this.ix(24 + p.pos * 976);
      const ty = lanes[idx % lanes.length];
      this.drawTinyWalker(tx, ty, p.shirt);
    });

    // Subtle fountain ripple pulse in central plaza
    const pulse = 8 + Math.sin(this.tick * 0.12) * 3;
    this.drawGlow(this.ix(514), this.iy(288), 32 + pulse, 'rgba(56, 189, 248, 0.25)');

    this.neighborhoods.forEach((n) => {
      const box = blockCoords[n.id];
      if (!box) return;
      const lx = this.ix(box.px);
      const ly = this.iy(box.py);
      const isHovered = this.hoveredHitbox && this.hoveredHitbox.payload.id === n.id;

      if (isHovered) {
        ctx.fillStyle = this.hexToRgba(n.color, 0.16);
        ctx.beginPath();
        ctx.roundRect(lx, ly, box.w, box.h, 8);
        ctx.fill();
        ctx.strokeStyle = '#ffffff';
        ctx.lineWidth = 2.5;
        ctx.stroke();
      } else {
        ctx.strokeStyle = this.hexToRgba(n.color, 0.5);
        ctx.lineWidth = 1.25;
        ctx.beginPath();
        ctx.roundRect(lx, ly, box.w, box.h, 8);
        ctx.stroke();
      }

      // Crisp floating RPG district pill plaque
      const shortName = n.name.length > 18 ? n.name.slice(0, 17) + '…' : n.name;
      const tag = `${n.icon} ${shortName} (${n.residentCount})`;
      ctx.font = '600 10px "Inter", sans-serif';
      const pillW = Math.min(box.w - 8, ctx.measureText(tag).width + 14);
      const pillX = lx + (box.w - pillW) / 2;
      const pillY = ly + box.h - 21;

      ctx.fillStyle = isHovered ? 'rgba(15, 23, 42, 0.96)' : 'rgba(9, 13, 24, 0.86)';
      ctx.beginPath();
      ctx.roundRect(pillX, pillY, pillW, 18, 5);
      ctx.fill();
      ctx.strokeStyle = isHovered ? '#ffffff' : n.color;
      ctx.lineWidth = 1.2;
      ctx.stroke();

      ctx.fillStyle = '#f8fafc';
      ctx.textAlign = 'center';
      ctx.fillText(tag, lx + box.w / 2, pillY + 12);

      const sb = this._t(lx, ly, box.w, box.h);
      this.registerHitbox(sb.x, sb.y, sb.w, sb.h, {
        kind: 'NEIGHBORHOOD',
        id: n.id,
        title: `${n.icon} ${n.name}`,
        subtitle: `${n.residentCount} Resident(s) • Click to enter Neighborhood View`,
        color: n.color,
        data: n
      });
    });

    // Render Competition Spots positioned between city neighborhoods!
    (this.arenaSpots || []).forEach((spot) => {
      const lx = this.ix(spot.px);
      const ly = this.iy(spot.py);
      const cx = lx + spot.w / 2;
      const cy = ly + spot.h / 2;
      const isHovered = this.hoveredHitbox && this.hoveredHitbox.payload.id === `arena-${spot.id}`;
      const pulseR = 26 + Math.sin(this.tick * 0.1) * 4;

      this.drawGlow(cx, cy, pulseR + (isHovered ? 12 : 0), this.hexToRgba(spot.color, isHovered ? 0.55 : 0.32));

      if (spot.id === 'PLAZA_VS') {
        // Large Park VS Plaza Spot between neighborhoods
        ctx.strokeStyle = isHovered ? '#ffffff' : spot.color;
        ctx.lineWidth = isHovered ? 2.5 : 1.6;
        ctx.beginPath();
        ctx.roundRect(lx, ly, spot.w, spot.h, 10);
        ctx.stroke();

        const tag = `${spot.icon} ${spot.name} (${spot.activeCount} Live)`;
        ctx.font = '700 10px "Inter", sans-serif';
        const pw = Math.min(spot.w - 10, ctx.measureText(tag).width + 16);
        ctx.fillStyle = isHovered ? 'rgba(15, 23, 42, 0.98)' : 'rgba(9, 13, 24, 0.92)';
        ctx.beginPath();
        ctx.roundRect(cx - pw / 2, ly + spot.h - 24, pw, 20, 6);
        ctx.fill();
        ctx.strokeStyle = isHovered ? '#ffffff' : spot.color;
        ctx.lineWidth = 1.4;
        ctx.stroke();
        ctx.fillStyle = '#fef08a';
        ctx.textAlign = 'center';
        ctx.fillText(tag, cx, ly + spot.h - 10);
      } else {
        // Glowing Intersection Competition Beacon between 4 surrounding neighborhoods
        ctx.fillStyle = isHovered ? '#1e293b' : 'rgba(9, 13, 24, 0.92)';
        ctx.beginPath();
        ctx.arc(cx, cy, 17, 0, Math.PI * 2);
        ctx.fill();
        ctx.strokeStyle = isHovered ? '#ffffff' : spot.color;
        ctx.lineWidth = isHovered ? 2.6 : 2;
        ctx.stroke();

        ctx.textAlign = 'center';
        ctx.font = '14px sans-serif';
        ctx.fillText(spot.icon, cx, cy + 5);

        // Compact floating pill label
        ctx.font = '700 9px "Inter", sans-serif';
        const lbl = spot.id === 'CODE_DUEL' ? 'CODE DUEL' : (spot.id === 'HACKATHON_CLASH' ? 'HACKATHON' : 'CTF ARENA');
        const lw = ctx.measureText(lbl).width + 10;
        ctx.fillStyle = 'rgba(9, 13, 24, 0.94)';
        ctx.beginPath();
        ctx.roundRect(cx - lw / 2, cy + 16, lw, 14, 4);
        ctx.fill();
        ctx.strokeStyle = spot.color;
        ctx.lineWidth = 1;
        ctx.stroke();
        ctx.fillStyle = '#fef08a';
        ctx.fillText(lbl, cx, cy + 26);
      }

      const ahb = this._t(lx, ly, spot.w, spot.h);
      this.registerHitbox(ahb.x, ahb.y, ahb.w, ahb.h, {
        kind: 'ARENA_SPOT',
        id: `arena-${spot.id}`,
        title: `${spot.icon} ${spot.name}`,
        subtitle: `${spot.subtitle} • Click to Enter & Compete`,
        color: spot.color,
        data: spot
      });
    });
  }

  // ============================================================================
  // 2. NEIGHBORHOOD VIEW — 1024x576 Closer Waterfront District View
  // ============================================================================
  renderNeighborhoodView() {
    const n = this.selectedNeighborhood;
    if (!n) return;

    this.drawSceneBackground('neighborhood');
    const ctx = this.ctx;

    // Animated ambient fountain glow & promenade walkers
    const pulse = Math.sin(this.tick * 0.14) * 4;
    this.drawGlow(this.ix(512), this.iy(302), 54 + pulse, 'rgba(56, 189, 248, 0.3)');

    this.townsfolk.slice(0, 6).forEach((p, idx) => {
      const tx = this.ix(30 + p.pos * 964);
      const ty = this.iy(idx % 2 === 0 ? 208 : 472);
      this.drawTinyWalker(tx, ty, p.shirt);
    });

    // District header sign at top edge
    const headerText = `${n.icon} ${n.name}  •  ${n.residentCount} Resident(s)`;
    ctx.font = '700 12px "Inter", sans-serif';
    const hw = Math.max(240, ctx.measureText(headerText).width + 28);
    ctx.fillStyle = 'rgba(9, 13, 24, 0.92)';
    ctx.beginPath(); ctx.roundRect(-hw / 2, this.iy(8), hw, 24, 6); ctx.fill();
    ctx.strokeStyle = n.color; ctx.lineWidth = 1.5; ctx.stroke();
    ctx.fillStyle = '#f8fafc'; ctx.textAlign = 'center';
    ctx.fillText(headerText, 0, this.iy(24));

    // Building slots mapped directly onto the buildings in neighborhood_view.jpg
    const slots = [
      { px: 28,  py: 12,  w: 288, h: 192, labelPos: 'bottom' }, // Top-left AI/Plaza tower cluster
      { px: 700, py: 12,  w: 298, h: 192, labelPos: 'bottom' }, // Top-right studio cluster
      { px: 356, py: 12,  w: 298, h: 192, labelPos: 'bottom' }, // Top-center hall
      { px: 28,  py: 238, w: 288, h: 222, labelPos: 'top' },    // Bottom-left vault buildings
      { px: 700, py: 242, w: 298, h: 218, labelPos: 'top' }     // Bottom-right server loft
    ];

    const residents = n.residents || [];
    slots.forEach((slot, idx) => {
      const res = residents[idx];
      if (!res) return;

      const lx = this.ix(slot.px);
      const ly = this.iy(slot.py);
      const isHovered = this.hoveredHitbox && this.hoveredHitbox.payload.id === res.id;

      // Subtle architectural highlight around the resident's building
      if (isHovered) {
        ctx.fillStyle = this.hexToRgba(n.color, 0.16);
        ctx.beginPath(); ctx.roundRect(lx, ly, slot.w, slot.h, 8); ctx.fill();
        ctx.strokeStyle = '#ffffff';
        ctx.lineWidth = 2.5;
        ctx.stroke();
      } else {
        ctx.strokeStyle = this.hexToRgba(n.color, 0.55);
        ctx.lineWidth = 1.5;
        ctx.beginPath(); ctx.roundRect(lx, ly, slot.w, slot.h, 8); ctx.stroke();
      }

      // Floating resident nameplate
      const badgeY = slot.labelPos === 'bottom' ? ly + slot.h - 32 : ly + 8;
      const bw = Math.min(220, slot.w - 16);
      const bx = lx + (slot.w - bw) / 2;

      ctx.fillStyle = 'rgba(9, 13, 24, 0.92)';
      ctx.beginPath(); ctx.roundRect(bx, badgeY, bw, 28, 6); ctx.fill();
      ctx.strokeStyle = isHovered ? '#ffffff' : n.color;
      ctx.lineWidth = 1.4; ctx.stroke();

      ctx.textAlign = 'center';
      ctx.fillStyle = '#f8fafc';
      ctx.font = '700 11px "Inter", sans-serif';
      ctx.fillText(`🏢 ${res.name}`, bx + bw / 2, badgeY + 12);
      ctx.fillStyle = '#fde68a';
      ctx.font = '9px "Fira Code", monospace';
      ctx.fillText(`${res.roomCount} Rooms • ${res.projectCount} Proj`, bx + bw / 2, badgeY + 23);

      const hb = this._t(lx, ly, slot.w, slot.h);
      this.registerHitbox(hb.x, hb.y, hb.w, hb.h, {
        kind: 'APARTMENT',
        id: res.id,
        title: `🏢 ${res.name}'s Apartment`,
        subtitle: `${res.role} • ${res.roomCount} Rooms • Click to enter`,
        color: n.color,
        data: res
      });
    });
  }

  // ============================================================================
  // 3. APARTMENT VIEW — 1024x576 Dollhouse Cross-Section + Dynamic Floors & Doors
  // ============================================================================
  renderApartmentView() {
    const apt = this.selectedApartment;
    const res = this.selectedResident;
    if (!apt || !apt.rooms) return;

    this.drawSceneBackground('apartment');
    const ctx = this.ctx;
    const allRooms = apt.rooms;
    const totalFloors = Math.max(1, Math.ceil(allRooms.length / 4));
    if (this.activeFloorIndex >= totalFloors) this.activeFloorIndex = 0;

    const floorStart = this.activeFloorIndex * 4;
    const visibleRooms = allRooms.slice(floorStart, floorStart + 4);

    // 4 wing layouts directly matching the 4 rooms in apartment_view.jpg
    const wings = [
      { wingPx: 72,  wingPy: 22,  wingW: 342, wingH: 226, doorPx: 392, doorPy: 170, plaqueSide: 'left'  },
      { wingPx: 604, wingPy: 22,  wingW: 336, wingH: 226, doorPx: 594, doorPy: 150, plaqueSide: 'right' },
      { wingPx: 62,  wingPy: 266, wingW: 352, wingH: 228, doorPx: 392, doorPy: 274, plaqueSide: 'left'  },
      { wingPx: 604, wingPy: 266, wingW: 348, wingH: 228, doorPx: 594, doorPy: 274, plaqueSide: 'right' }
    ];

    visibleRooms.forEach((room, idx) => {
      const color = room.themeColor || '#38bdf8';
      const isHovered = this.hoveredHitbox && this.hoveredHitbox.payload.id === room.id;
      const projCount = (room.shelves || []).reduce((a, s) => a + (s.rows || []).length, 0);
      const wSpec = wings[idx];
      const rx = this.ix(wSpec.wingPx);
      const ry = this.iy(wSpec.wingPy);

      if (isHovered) {
        ctx.fillStyle = this.hexToRgba(color, 0.16);
        ctx.beginPath(); ctx.roundRect(rx, ry, wSpec.wingW, wSpec.wingH, 8); ctx.fill();
        ctx.strokeStyle = '#ffffff';
        ctx.lineWidth = 2.5;
        ctx.stroke();
      }

      // Labeled Door Frame on the central hallway wall!
      const dx = this.ix(wSpec.doorPx);
      const dy = this.iy(wSpec.doorPy);
      this.drawGlow(dx + 18, dy + 28, 34, this.hexToRgba(color, isHovered ? 0.6 : 0.32));

      ctx.fillStyle = 'rgba(120, 53, 15, 0.9)';
      ctx.beginPath(); ctx.roundRect(dx, dy, 36, 56, 4); ctx.fill();
      ctx.strokeStyle = isHovered ? '#ffffff' : '#fbbf24';
      ctx.lineWidth = 2;
      ctx.stroke();
      ctx.fillStyle = '#fef08a';
      ctx.beginPath(); ctx.arc(wSpec.plaqueSide === 'left' ? dx + 8 : dx + 28, dy + 30, 3, 0, Math.PI * 2); ctx.fill();

      // Door Nameplate directly beside the Door with Room's Name Written Clearly!
      const plaqueW = 158, plaqueH = 36;
      const px = wSpec.plaqueSide === 'left' ? (dx - plaqueW - 6) : (dx + 42);
      const py = dy + 10;

      ctx.fillStyle = isHovered ? 'rgba(15, 23, 42, 0.98)' : 'rgba(9, 13, 24, 0.94)';
      ctx.beginPath(); ctx.roundRect(px, py, plaqueW, plaqueH, 6); ctx.fill();
      ctx.strokeStyle = isHovered ? '#ffffff' : color;
      ctx.lineWidth = 1.6;
      ctx.stroke();

      ctx.textAlign = 'center';
      ctx.fillStyle = '#f8fafc';
      ctx.font = '700 10px "Inter", sans-serif';
      const shortName = room.name.length > 20 ? room.name.slice(0, 19) + '…' : room.name;
      ctx.fillText(`🚪 ${shortName}`, px + plaqueW / 2, py + 15);
      ctx.fillStyle = color;
      ctx.font = '9px "Fira Code", monospace';
      ctx.fillText(`${projCount} Proj • Enter Room`, px + plaqueW / 2, py + 28);

      const wingHb = this._t(rx, ry, wSpec.wingW, wSpec.wingH);
      this.registerHitbox(wingHb.x, wingHb.y, wingHb.w, wingHb.h, {
        kind: 'ROOM', id: room.id, title: `🚪 ${room.name}`,
        subtitle: `${room.roomDescription} • Click door or room to enter`, color, data: room
      });
      const doorHb = this._t(Math.min(dx, px), Math.min(dy, py), plaqueW + 44, 58);
      this.registerHitbox(doorHb.x, doorHb.y, doorHb.w, doorHb.h, {
        kind: 'ROOM', id: room.id, title: `🚪 ${room.name}`,
        subtitle: `${room.roomDescription} • Click door to enter`, color, data: room
      });
    });

    // Clickable Resident Avatar in central oak hallway -> Opens Full Profile & Project Manager!
    if (res) {
      const rx = this.ix(506);
      const ry = this.iy(218) + Math.sin(this.tick * 0.08) * 2;
      const charHovered = this.hoveredHitbox && this.hoveredHitbox.payload.id === 'resident-avatar-hall';
      if (charHovered) {
        this.drawGlow(this.ix(506), this.iy(266), 34, 'rgba(56, 189, 248, 0.55)');
      }
      this.drawSpeechBubble(rx, ry, `👤 ${res.displayName} (Click for Profile & Add Projects)`, charHovered ? '#ffffff' : '#38bdf8');

      const resHb = this._t(this.ix(468), this.iy(215), 76, 86);
      this.registerHitbox(resHb.x, resHb.y, resHb.w, resHb.h, {
        kind: 'RESIDENT_PROFILE',
        id: 'resident-avatar-hall',
        title: `👤 ${res.displayName}'s Profile`,
        subtitle: 'Click person to view CV/GitHub profile, sync repos & add projects',
        color: '#38bdf8',
        data: res
      });
    }

    // Floor Switcher Pills when Resident owns > 4 skill rooms (not bounded to 4!)
    if (totalFloors > 1) {
      const pillY = this.iy(518);
      const totalBarW = totalFloors * 150 + (totalFloors - 1) * 10;
      const startX = -totalBarW / 2;
      for (let f = 0; f < totalFloors; f++) {
        const fx = startX + f * 160;
        const active = f === this.activeFloorIndex;
        const startNum = f * 4 + 1;
        const endNum = Math.min(allRooms.length, (f + 1) * 4);
        const hbId = `switch-floor-${f}`;
        const isHovered = this.hoveredHitbox && this.hoveredHitbox.payload.id === hbId;

        ctx.fillStyle = active ? 'rgba(14, 116, 144, 0.96)' : 'rgba(9, 13, 24, 0.93)';
        ctx.beginPath(); ctx.roundRect(fx, pillY, 150, 26, 6); ctx.fill();
        ctx.strokeStyle = active ? '#fbbf24' : (isHovered ? '#ffffff' : '#38bdf8');
        ctx.lineWidth = active ? 2 : 1.4; ctx.stroke();
        ctx.textAlign = 'center';
        ctx.fillStyle = active ? '#fef08a' : '#e2e8f0';
        ctx.font = '700 10px "Inter", sans-serif';
        ctx.fillText(`🏢 Floor ${f + 1} (Rooms ${startNum}–${endNum})`, fx + 75, pillY + 17);

        const fHb = this._t(fx, pillY, 150, 26);
        this.registerHitbox(fHb.x, fHb.y, fHb.w, fHb.h, {
          kind: 'SWITCH_FLOOR',
          floorIndex: f,
          id: hbId,
          title: `🏢 Switch to Floor ${f + 1}`,
          subtitle: `${allRooms.length} total skill rooms in this apartment`,
          color: '#fbbf24'
        });
      }
    }

    // Apartment header banner
    const title = `🏠 ${apt.name} (${allRooms.length} Skill Rooms) — Click Any Door or Click Resident`;
    ctx.font = '700 11px "Inter", sans-serif';
    const tw = Math.max(340, ctx.measureText(title).width + 28);
    ctx.fillStyle = 'rgba(9, 13, 24, 0.92)';
    ctx.beginPath(); ctx.roundRect(-tw / 2, this.iy(6), tw, 22, 6); ctx.fill();
    ctx.strokeStyle = '#fbbf24'; ctx.lineWidth = 1.4; ctx.stroke();
    ctx.textAlign = 'center'; ctx.fillStyle = '#fef08a';
    ctx.fillText(title, 0, this.iy(21));
  }

  // ============================================================================
  // 4. ROOM VIEW — 1024x576 Exact Lab / Server / Design Room + Interactive Shelves!
  // ============================================================================
  renderRoomView() {
    const room = this.selectedRoom;
    const res = this.selectedResident;
    if (!room) return;

    const ctx = this.ctx;
    const theme = room.themeColor || '#a855f7';

    // Select matching room illustration
    let assetKey = 'room_lab';
    if (room.roomType === 'SERVER_ROOM' || room.roomType === 'GARAGE' || room.roomType === 'HARDWARE_BENCH') {
      assetKey = 'room_server';
    } else if (room.roomType === 'DESIGN' || room.roomType === 'CREATIVE_ROOM' || room.roomType === 'STUDIO'
            || room.roomType === 'GAME_WORKSHOP' || room.roomType === 'MOBILE_LOUNGE'
            || room.roomType === 'COMMONS' || room.roomType === 'RESEARCH_STUDY') {
      assetKey = 'room_design';
    }
    this.drawSceneBackground(assetKey);

    // 1) Left Wall Portal Exit Door (aligned to the exact neon left doorway of all 3 room scenes)
    const ex = this.ix(32), ey = this.iy(174), ew = 56, eh = 196;
    const exitHovered = this.hoveredHitbox && this.hoveredHitbox.payload.id === 'exit-room';
    if (exitHovered) {
      ctx.fillStyle = this.hexToRgba('#fbbf24', 0.18);
      ctx.beginPath(); ctx.roundRect(ex, ey, ew, eh, 6); ctx.fill();
      ctx.strokeStyle = '#fbbf24'; ctx.lineWidth = 2; ctx.stroke();
    }
    ctx.fillStyle = 'rgba(9, 13, 24, 0.92)';
    ctx.beginPath(); ctx.roundRect(ex - 2, ey - 24, 72, 20, 5); ctx.fill();
    ctx.strokeStyle = exitHovered ? '#ffffff' : '#fbbf24'; ctx.lineWidth = 1.4; ctx.stroke();
    ctx.textAlign = 'center'; ctx.fillStyle = '#fef08a'; ctx.font = '700 10px "Inter", sans-serif';
    ctx.fillText('← EXIT', ex + 34, ey - 10);

    const exitHb = this._t(ex - 4, ey - 26, ew + 18, eh + 28);
    this.registerHitbox(exitHb.x, exitHb.y, exitHb.w, exitHb.h, {
      kind: 'EXIT_ROOM', id: 'exit-room',
      title: '🚪 Exit to Apartment Hallway',
      subtitle: 'Return to labeled apartment doors (ESC)',
      color: '#fbbf24'
    });

    // 2) Live 28-Day Streak Wall Frame (in Lab & Server scenes) OR Clickable Posters/Postcards (in Design scene)
    if (assetKey !== 'room_design') {
      this.drawStreakWallOverlay(this.ix(682), this.iy(66), 92, 70, res ? res.streakGrid : null);
    } else {
      const visuals = room.visualWorks || [];
      const wallSlots = [
        { px: 416, py: 66, w: 108, h: 78 },  // Swatch/palette board
        { px: 540, py: 48, w: 140, h: 104 }, // Left posters/postcards cluster
        { px: 704, py: 48, w: 124, h: 104 }, // Right posters/postcards cluster
        { px: 534, py: 152, w: 136, h: 66 }  // Shelf postcards & miniatures
      ];
      visuals.forEach((vis, idx) => {
        const sl = wallSlots[idx % wallSlots.length];
        const vx = this.ix(sl.px), vy = this.iy(sl.py);
        const pal = vis.paletteColors || ['#0f172a', '#f43f5e', '#fbbf24'];
        const isHovered = this.hoveredHitbox && this.hoveredHitbox.payload.id === vis.id;

        ctx.strokeStyle = isHovered ? '#ffffff' : (pal[1] || '#fbbf24');
        ctx.lineWidth = isHovered ? 2.5 : 1.4;
        ctx.beginPath(); ctx.roundRect(vx, vy, sl.w, sl.h, 4); ctx.stroke();

        // Compact bottom label for each poster/postcard
        ctx.fillStyle = 'rgba(9, 13, 24, 0.9)';
        ctx.beginPath(); ctx.roundRect(vx + 4, vy + sl.h - 17, sl.w - 8, 15, 3); ctx.fill();
        ctx.textAlign = 'center'; ctx.fillStyle = '#fdf2f8'; ctx.font = '700 8px "Inter", sans-serif';
        const lbl = `${vis.medium}: ${vis.name}`.slice(0, 20);
        ctx.fillText(lbl, vx + sl.w / 2, vy + sl.h - 7);

        const vhb = this._t(vx, vy, sl.w, sl.h);
        this.registerHitbox(vhb.x, vhb.y, vhb.w, vhb.h, {
          kind: 'VISUAL_WORK',
          id: vis.id,
          title: `🖼️ ${vis.medium}: ${vis.name}`,
          subtitle: `Tool: ${vis.toolUsed} • Click to inspect design artwork`,
          color: pal[1] || theme,
          data: vis
        });
      });
    }

    // 3) Busy Animated Resident working at the room workstation desk (clickable for Profile!)
    const deskCharX = this.ix(264);
    const deskCharY = this.iy(140);
    this.drawBusyChibiAtDesk(
      deskCharX, deskCharY,
      res ? res.avatarSprite : 'avatar_cyan',
      res ? res.displayName : 'Resident',
      res ? res.statusMessage : `Working in ${room.name}`
    );
    if (res) {
      const resHb = this._t(deskCharX - 40, deskCharY - 28, 120, 64);
      this.registerHitbox(resHb.x, resHb.y, resHb.w, resHb.h, {
        kind: 'RESIDENT_PROFILE',
        id: 'resident-avatar-room',
        title: `👤 ${res.displayName}'s Profile`,
        subtitle: 'Click person to view CV/GitHub profile, sync repos & add projects',
        color: '#38bdf8',
        data: res
      });
    }

    // 4) 3-Row Project Shelf mapped cleanly onto the 3 Hexagonal Pedestals!
    const shelves = room.shelves || [];
    if (this.activeShelfIndex >= shelves.length) this.activeShelfIndex = 0;
    const currentShelf = shelves[this.activeShelfIndex];
    const rows = currentShelf ? (currentShelf.rows || []) : [];

    // Three hexagonal pedestal centers in the 1024x576 room artwork
    const pedestalXs = [310, 510, 706];
    const pedestalY = 330;

    pedestalXs.forEach((pedPx, rIdx) => {
      const cx = this.ix(pedPx);
      const cy = this.iy(pedestalY);
      const rowData = rows[rIdx];

      if (!rowData) {
        ctx.fillStyle = 'rgba(15, 23, 42, 0.72)';
        ctx.beginPath(); ctx.roundRect(cx - 56, cy + 46, 112, 20, 5); ctx.fill();
        ctx.textAlign = 'center'; ctx.fillStyle = '#64748b'; ctx.font = '600 9px "Inter", sans-serif';
        ctx.fillText(`Row ${rIdx + 1}: Empty Slot`, cx, cy + 59);
        return;
      }

      const objs = rowData.objects || [];
      const projObj = objs[0];
      const demoObj = objs[1];
      const noteObj = objs[2];

      // Subtle glowing halo above pedestal
      this.drawGlow(cx, cy - 28, 36, this.hexToRgba(theme, 0.28));

      // PROJECT TITLE ALWAYS DISPLAYED ON TOP OF THE PROJECT BOX (before clicking!)
      const topTitleW = 186;
      const topY = cy - 92;
      const hasLive = projObj && ((projObj.liveUrl && projObj.liveUrl.length > 0) || (projObj.paperUrl && projObj.paperUrl.length > 0));
      const pTitle = rowData.projectTitle.length > 22 ? rowData.projectTitle.slice(0, 21) + '…' : rowData.projectTitle;

      ctx.fillStyle = 'rgba(9, 13, 24, 0.95)';
      ctx.beginPath(); ctx.roundRect(cx - topTitleW / 2, topY, topTitleW, 24, 6); ctx.fill();
      ctx.strokeStyle = theme; ctx.lineWidth = 1.5; ctx.stroke();
      ctx.textAlign = 'center'; ctx.fillStyle = '#f8fafc'; ctx.font = '700 10px "Inter", sans-serif';
      ctx.fillText(`📦 ${pTitle}`, cx, topY + 15);

      // Click on the pedestal / top title opens Project Box!
      if (projObj) {
        const pedHb = this._t(cx - topTitleW / 2, topY, topTitleW, 134);
        this.registerHitbox(pedHb.x, pedHb.y, pedHb.w, pedHb.h, {
          kind: 'PROJECT_BOX',
          id: `${rowData.id}-ped`,
          title: `📦 ${rowData.projectTitle}`,
          subtitle: `Shelf Row ${rowData.rowIndex} • Click to open organized Project Box`,
          color: '#38bdf8',
          data: projObj
        });
      }

      // Status subtitle below pedestal
      ctx.fillStyle = 'rgba(9, 13, 24, 0.88)';
      ctx.beginPath(); ctx.roundRect(cx - 72, cy + 44, 144, 18, 4); ctx.fill();
      ctx.textAlign = 'center'; ctx.fillStyle = hasLive ? '#4ade80' : '#94a3b8';
      ctx.font = '600 9px "Fira Code", monospace';
      ctx.fillText(
        (projObj && projObj.paperUrl ? '📄 Paper Ready' : (projObj && projObj.liveUrl ? '🌐 Live Ready' : `Row ${rowData.rowIndex} Showcase`)),
        cx, cy + 56
      );

      // 3 Interactive Slot Objects below each pedestal: [📦 Project] [🎬 Demo] [📝 Notes]
      const slotsSpec = [
        { obj: projObj, icon: '📦', label: 'Details', color: '#38bdf8', fill: 'rgba(12, 74, 110, 0.92)' },
        { obj: demoObj, icon: '🎬', label: 'Demo',    color: (demoObj && demoObj.hasVideo) ? '#ec4899' : '#64748b', fill: (demoObj && demoObj.hasVideo) ? 'rgba(131, 24, 67, 0.92)' : 'rgba(30, 41, 59, 0.9)' },
        { obj: noteObj, icon: '📝', label: 'Notes',   color: '#fbbf24', fill: 'rgba(120, 53, 15, 0.92)' }
      ];

      slotsSpec.forEach((sp, sIdx) => {
        if (!sp.obj) return;
        const bx = cx - 87 + sIdx * 60;
        const by = cy + 68;
        const bw = 54, bh = 36;
        const hbId = `${rowData.id}-${sp.obj.objectType}`;
        const isHovered = this.hoveredHitbox && this.hoveredHitbox.payload.id === hbId;

        ctx.fillStyle = sp.fill;
        ctx.beginPath(); ctx.roundRect(bx, by, bw, bh, 5); ctx.fill();
        ctx.strokeStyle = isHovered ? '#ffffff' : sp.color;
        ctx.lineWidth = isHovered ? 2.2 : 1.4;
        ctx.stroke();

        ctx.textAlign = 'center';
        ctx.fillStyle = '#ffffff';
        ctx.font = '12px sans-serif';
        ctx.fillText(sp.icon, bx + bw / 2, by + 15);
        ctx.font = '700 9px "Inter", sans-serif';
        ctx.fillText(sp.label, bx + bw / 2, by + 29);

        const ohb = this._t(bx, by, bw, bh);
        this.registerHitbox(ohb.x, ohb.y, ohb.w, ohb.h, {
          kind: sp.obj.objectType,
          id: hbId,
          title: `${sp.icon} ${sp.obj.label}: ${rowData.projectTitle}`,
          subtitle: `${currentShelf.name} • Row ${rowData.rowIndex} • Click to inspect`,
          color: sp.color,
          data: sp.obj
        });
      });
    });

    // 5) Shelf Switcher Pill Bar when room has >1 shelf (>3 projects!)
    if (shelves.length > 0) {
      const pillY = this.iy(494);
      const totalBarW = shelves.length * 108 + (shelves.length - 1) * 10;
      const startX = -totalBarW / 2;

      shelves.forEach((sh, idx) => {
        const px = startX + idx * 118;
        const active = idx === this.activeShelfIndex;
        const hbId = `switch-shelf-${idx}`;
        const isHovered = this.hoveredHitbox && this.hoveredHitbox.payload.id === hbId;

        ctx.fillStyle = active ? 'rgba(14, 116, 144, 0.94)' : 'rgba(9, 13, 24, 0.92)';
        ctx.beginPath(); ctx.roundRect(px, pillY, 108, 24, 6); ctx.fill();
        ctx.strokeStyle = active ? '#fbbf24' : (isHovered ? '#ffffff' : theme);
        ctx.lineWidth = active ? 2 : 1.3;
        ctx.stroke();

        ctx.textAlign = 'center';
        ctx.fillStyle = active ? '#fef08a' : '#e2e8f0';
        ctx.font = '700 10px "Inter", sans-serif';
        ctx.fillText(`📚 Shelf ${idx + 1} (${(sh.rows || []).length}/3)`, px + 54, pillY + 16);

        const shHb = this._t(px, pillY, 108, 24);
        this.registerHitbox(shHb.x, shHb.y, shHb.w, shHb.h, {
          kind: 'SWITCH_SHELF',
          shelfIndex: idx,
          id: hbId,
          title: `📚 View ${sh.name}`,
          subtitle: `${(sh.rows || []).length} project(s) on this shelf`,
          color: theme
        });
      });
    }

    // Room Header Sign
    const title = `${room.roomIcon || '🚪'} ${room.name}`;
    ctx.font = '700 12px "Inter", sans-serif';
    const tw = Math.max(200, ctx.measureText(title).width + 28);
    ctx.fillStyle = 'rgba(9, 13, 24, 0.92)';
    ctx.beginPath(); ctx.roundRect(-tw / 2, this.iy(6), tw, 22, 6); ctx.fill();
    ctx.strokeStyle = theme; ctx.lineWidth = 1.4; ctx.stroke();
    ctx.textAlign = 'center'; ctx.fillStyle = '#f8fafc';
    ctx.fillText(title, 0, this.iy(21));
  }

  // ============================================================================
  // 5. ARENA VIEW — 1024x576 HD-2D Competition Arena (Code Duel / Hackathon / CTF / Plaza VS)
  // ============================================================================
  renderArenaView() {
    const spot = this.selectedArena;
    if (!spot) return;

    this.drawSceneBackground(spot.assetKey || 'arena_plaza_vs');
    const ctx = this.ctx;
    const color = spot.color || '#f59e0b';

    // Top-left Exit to City button
    const ex = this.ix(18), ey = this.iy(16);
    const exitHovered = this.hoveredHitbox && this.hoveredHitbox.payload.id === 'exit-arena';
    ctx.fillStyle = 'rgba(9, 13, 24, 0.94)';
    ctx.beginPath(); ctx.roundRect(ex, ey, 128, 28, 6); ctx.fill();
    ctx.strokeStyle = exitHovered ? '#ffffff' : '#fbbf24'; ctx.lineWidth = 1.6; ctx.stroke();
    ctx.textAlign = 'center'; ctx.fillStyle = '#fef08a'; ctx.font = '700 11px "Inter", sans-serif';
    ctx.fillText('← Back to City', ex + 64, ey + 18);

    const exitHb = this._t(ex, ey, 128, 28);
    this.registerHitbox(exitHb.x, exitHb.y, exitHb.w, exitHb.h, {
      kind: 'EXIT_ARENA', id: 'exit-arena',
      title: '🏙️ Return to City View',
      subtitle: 'Go back to the 13 neighborhoods & arena spots (ESC)',
      color: '#fbbf24'
    });

    // Clickable interactive hotspots aligned over the Arena HUD buttons in the pixel artwork!
    if (spot.id === 'HACKATHON_CLASH') {
      // JOIN TEAM (left bottom card button) & WATCH (right bottom card button)
      this.registerArenaButton(338, 466, 166, 36, 'ARENA_JOIN', '⚡ Join Hackathon Team', 'Pick AI Street or Web Street & submit sprint logic', '#a855f7', spot);
      this.registerArenaButton(520, 466, 166, 36, 'ARENA_WATCH', '👁️ Watch Live Clash', 'Inspect live team scores & sprint feed', '#38bdf8', spot);
    } else if (spot.id === 'PLAZA_VS') {
      // Center VS Ring hotspot
      this.registerArenaButton(366, 164, 290, 180, 'ARENA_JOIN', '🥊 Enter City Plaza Competitions', 'Join Code Duels, CTF Challenges, or Hackathon Clashes', '#38bdf8', spot);
    } else {
      // CODE_DUEL and CTF_DUEL: WATCH (left) + CHEER (right) + Ring (JOIN / SOLVE)
      this.registerArenaButton(348, 474, 152, 34, 'ARENA_WATCH', '👁️ Watch & Inspect Logic', 'View problem statement & current duelists', '#38bdf8', spot);
      this.registerArenaButton(522, 474, 152, 34, 'ARENA_CHEER', '📣 Cheer Contestants', 'Boost crowd energy for the active duelists', '#f59e0b', spot);
      this.registerArenaButton(312, 162, 400, 160, 'ARENA_JOIN', `${spot.icon} Join / Submit Logic Solution`, 'Click the ring to compete, submit logic, or start a new duel', color, spot);
    }

    // Top-center Arena Title Pill
    const header = `${spot.icon} ${spot.name} — Click Ring to Compete or Use Side Panel`;
    ctx.font = '700 11px "Inter", sans-serif';
    const hw = Math.max(300, ctx.measureText(header).width + 26);
    ctx.fillStyle = 'rgba(9, 13, 24, 0.92)';
    ctx.beginPath(); ctx.roundRect(-hw / 2, this.iy(14), hw, 24, 6); ctx.fill();
    ctx.strokeStyle = color; ctx.lineWidth = 1.4; ctx.stroke();
    ctx.textAlign = 'center'; ctx.fillStyle = '#f8fafc';
    ctx.fillText(header, 0, this.iy(30));
  }

  registerArenaButton(px, py, w, h, kind, title, subtitle, color, spot) {
    const ctx = this.ctx;
    const lx = this.ix(px), ly = this.iy(py);
    const id = `${spot.id}-${kind}`;
    const isHovered = this.hoveredHitbox && this.hoveredHitbox.payload.id === id;
    if (isHovered) {
      ctx.fillStyle = this.hexToRgba(color, 0.16);
      ctx.beginPath(); ctx.roundRect(lx, ly, w, h, 8); ctx.fill();
      ctx.strokeStyle = '#ffffff'; ctx.lineWidth = 2; ctx.stroke();
    }
    const hb = this._t(lx, ly, w, h);
    this.registerHitbox(hb.x, hb.y, hb.w, hb.h, {
      kind, id, title, subtitle, color, data: spot
    });
  }

  // ============================================================================
  // OVERLAY HELPERS (Live Streaks, Busy Resident, Walkers, Speech Bubbles)
  // ============================================================================
  drawStreakWallOverlay(x, y, w, h, streakGrid) {
    const ctx = this.ctx;
    ctx.fillStyle = '#070b14';
    ctx.fillRect(x, y, w, h);
    const grid = (streakGrid && streakGrid.length) ? streakGrid : [2,3,4,2,3,4,3, 3,4,4,2,3,4,4, 4,3,2,4,4,3,4, 2,4,4,3,4,4,4];
    const greens = ['#1e293b', '#14532d', '#15803d', '#22c55e', '#4ade80'];
    const cw = (w - 12) / 7;
    const ch = (h - 12) / 4;
    for (let i = 0; i < 28; i++) {
      const col = i % 7, row = Math.floor(i / 7);
      ctx.fillStyle = greens[grid[i] % 5];
      ctx.fillRect(x + 6 + col * cw + 1, y + 6 + row * ch + 1, cw - 2, ch - 2);
    }
  }

  drawBusyChibiAtDesk(x, y, avatarSprite, name, speech) {
    const ctx = this.ctx;
    let shirt = '#1d4ed8';
    if (avatarSprite && avatarSprite.includes('pink')) shirt = '#db2777';
    if (avatarSprite && avatarSprite.includes('cyan')) shirt = '#0284c7';
    if (avatarSprite && avatarSprite.includes('yellow')) shirt = '#ca8a04';
    if (avatarSprite && avatarSprite.includes('red')) shirt = '#dc2626';
    if (avatarSprite && avatarSprite.includes('green')) shirt = '#16a34a';
    if (avatarSprite && avatarSprite.includes('purple')) shirt = '#7e22ce';

    const bob = Math.sin(this.tick * 0.2) * 1.4;
    // Crisp chibi seated in desk chair typing
    ctx.fillStyle = '#090d17'; ctx.fillRect(x, y + bob, 20, 26);
    ctx.fillStyle = '#3b2314'; ctx.fillRect(x + 2, y + 1 + bob, 16, 8);
    ctx.fillStyle = '#fde68a'; ctx.fillRect(x + 4, y + 7 + bob, 12, 7);
    ctx.fillStyle = shirt; ctx.fillRect(x + 2, y + 14 + bob, 16, 11);

    // Subtle typing sparks on desk monitors
    if (this.tick % 20 < 10) {
      ctx.fillStyle = '#fef08a';
      ctx.fillRect(x - 6, y + 8, 3, 3);
      ctx.fillRect(x + 23, y + 6, 3, 3);
    }

    if (speech) {
      this.drawSpeechBubble(x + 10, y - 24, `${name}: "${speech}"`, '#38bdf8');
    }
  }

  drawSpeechBubble(cx, y, text, borderColor) {
    const ctx = this.ctx;
    ctx.font = '600 10px "Inter", sans-serif';
    const trimmed = text.length > 36 ? text.slice(0, 35) + '…' : text;
    const tw = ctx.measureText(trimmed).width + 16;
    const bx = cx - tw / 2;

    ctx.fillStyle = 'rgba(9, 13, 24, 0.93)';
    ctx.beginPath(); ctx.roundRect(bx, y, tw, 22, 6); ctx.fill();
    ctx.strokeStyle = borderColor; ctx.lineWidth = 1.2; ctx.stroke();

    ctx.textAlign = 'center';
    ctx.fillStyle = '#f8fafc';
    ctx.fillText(trimmed, cx, y + 14);
  }

  drawTinyWalker(x, y, shirt) {
    const ctx = this.ctx;
    // Flat, grounded slow walk cycle (left/right foot shift, no vertical jump/bounce)
    const phase = Math.floor(this.tick / 18) % 2;
    ctx.fillStyle = 'rgba(0, 0, 0, 0.35)';
    ctx.fillRect(x - 1, y + 11, 9, 2);
    ctx.fillStyle = '#090d17';
    ctx.fillRect(x - 1, y - 1, 9, 12);
    ctx.fillStyle = '#fde68a';
    ctx.fillRect(x + 1, y, 5, 4);
    ctx.fillStyle = shirt;
    ctx.fillRect(x, y + 4, 7, 5);
    ctx.fillStyle = '#1e293b';
    ctx.fillRect(x + (phase === 0 ? 1 : 2), y + 9, 2, 2);
    ctx.fillRect(x + (phase === 0 ? 4 : 3), y + 9, 2, 2);
  }

  hexToRgba(hex, alpha) {
    if (!hex || !hex.startsWith('#')) return `rgba(56, 189, 248, ${alpha})`;
    const num = parseInt(hex.slice(1), 16);
    return `rgba(${num >> 16}, ${(num >> 8) & 0xFF}, ${num & 0xFF}, ${alpha})`;
  }
}

window.IsometricCityEngine = IsometricCityEngine;
