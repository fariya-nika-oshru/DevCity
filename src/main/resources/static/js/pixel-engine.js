/**
 * DevCity Realistic 3D & Pixel-Art Interior Engine
 *
 * 4 Interactive Views:
 * 1. CITY_VIEW: Dense 3D metropolis with river, bridges, moving traffic, parks, and all 13 neighborhoods.
 * 2. NEIGHBORHOOD_VIEW: Large detailed neighborhood block with realistic multi-story buildings, awnings,
 *    balconies, streetlights, trees, parked cars, and walking pixel pedestrians.
 * 3. APARTMENT_VIEW: Cozy pixel-art apartment living hallway with skyline windows, rugs, sofa,
 *    and labeled pixel-art DOORS with each room's name written on the door!
 * 4. ROOM_VIEW: Distinct pixel-art room vibe per field (ML Lab, Artistic Studio, Server & DB Room,
 *    Creative Design Room w/ Posters, Security Vault, etc.), animated busy resident working,
 *    labeled Exit Door, and 3-row Project Shelves with 3 clickable objects per row.
 */
class IsometricCityEngine {
  constructor(canvas) {
    this.canvas = canvas;
    this.ctx = canvas.getContext('2d');

    this.viewMode = 'CITY_VIEW'; // CITY_VIEW | NEIGHBORHOOD_VIEW | APARTMENT_VIEW | ROOM_VIEW
    this.neighborhoods = [];
    this.selectedNeighborhood = null;
    this.selectedApartment = null;
    this.selectedResident = null;
    this.selectedRoom = null;

    this.cam = { x: -140, y: 0, zoom: 1.0, targetZoom: 1.0 };
    this.isDragging = false;
    this.dragMoved = false;
    this.dragStart = { x: 0, y: 0 };
    this.mouse = { x: 0, y: 0 };

    this.hitboxes = [];
    this.hoveredHitbox = null;
    this.tick = 0;

    // Ambient pedestrians & traffic for lively city/neighborhoods
    this.pedestrians = Array.from({ length: 14 }, (_, i) => ({
      pos: (i * 0.73) % 1,
      speed: 0.0012 + (i % 4) * 0.0004,
      lane: i % 4,
      color: ['#38bdf8', '#ec4899', '#22c55e', '#fbbf24', '#a855f7'][i % 5]
    }));

    this.bindEvents();
    this.resize();
  }

  resize() {
    const dpr = window.devicePixelRatio || 1;
    this.canvas.width = window.innerWidth * dpr;
    this.canvas.height = window.innerHeight * dpr;
    this.ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    this.ctx.imageSmoothingEnabled = false;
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
      this.cam.targetZoom = Math.max(0.55, Math.min(2.2, this.cam.targetZoom * factor));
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
      this.cam.zoom += (this.cam.targetZoom - this.cam.zoom) * 0.14;
      this.pedestrians.forEach(p => { p.pos = (p.pos + p.speed) % 1; });
      this.render();
      requestAnimationFrame(loop);
    };
    requestAnimationFrame(loop);
  }

  resetCamera(zoom = 1.0, offsetX = -140, offsetY = 0) {
    this.cam.x = offsetX;
    this.cam.y = offsetY;
    this.cam.zoom = zoom;
    this.cam.targetZoom = zoom;
  }

  iso(wx, wy, wz = 0, scale = 28) {
    const cx = window.innerWidth / 2 + this.cam.x;
    const cy = window.innerHeight / 2 + this.cam.y;
    const z = this.cam.zoom;
    return {
      x: cx + (wx - wy) * scale * 0.866 * z,
      y: cy + (wx + wy) * scale * 0.5 * z - wz * scale * z
    };
  }

  drawIsoBox(x, y, z, w, d, h, topColor, leftColor, rightColor, strokeColor = null, scale = 24) {
    const p001 = this.iso(x, y, z + h, scale);
    const p101 = this.iso(x + w, y, z + h, scale);
    const p111 = this.iso(x + w, y + d, z + h, scale);
    const p011 = this.iso(x, y + d, z + h, scale);
    const p100 = this.iso(x + w, y, z, scale);
    const p110 = this.iso(x + w, y + d, z, scale);
    const p010 = this.iso(x, y + d, z, scale);

    const ctx = this.ctx;

    ctx.beginPath();
    ctx.moveTo(p011.x, p011.y); ctx.lineTo(p111.x, p111.y);
    ctx.lineTo(p110.x, p110.y); ctx.lineTo(p010.x, p010.y);
    ctx.closePath();
    ctx.fillStyle = leftColor;
    ctx.fill();
    if (strokeColor) { ctx.strokeStyle = strokeColor; ctx.lineWidth = 1; ctx.stroke(); }

    ctx.beginPath();
    ctx.moveTo(p101.x, p101.y); ctx.lineTo(p111.x, p111.y);
    ctx.lineTo(p110.x, p110.y); ctx.lineTo(p100.x, p100.y);
    ctx.closePath();
    ctx.fillStyle = rightColor;
    ctx.fill();
    if (strokeColor) { ctx.strokeStyle = strokeColor; ctx.lineWidth = 1; ctx.stroke(); }

    ctx.beginPath();
    ctx.moveTo(p001.x, p001.y); ctx.lineTo(p101.x, p101.y);
    ctx.lineTo(p111.x, p111.y); ctx.lineTo(p011.x, p011.y);
    ctx.closePath();
    ctx.fillStyle = topColor;
    ctx.fill();
    if (strokeColor) { ctx.strokeStyle = strokeColor; ctx.lineWidth = 1.1; ctx.stroke(); }

    return {
      bounds: [p001, p101, p111, p011, p110, p010, p100],
      faces: { p001, p101, p111, p011, p100, p110, p010 }
    };
  }

  // Draw a realistic multi-tier architectural skyscraper/apartment (not just a plain box!)
  drawRealisticBuilding(x, y, z, w, d, floors, accentHex, seed, scale, isHovered = false, isResident = true) {
    const ctx = this.ctx;
    const hBase = 0.55 + floors * 0.52;
    const wallLight = isResident ? '#334155' : '#1e293b';
    const wallDark = isResident ? '#1e293b' : '#0f172a';
    const roofCol = isHovered ? '#fef08a' : (isResident ? '#475569' : '#334155');
    const trimCol = isHovered ? '#ffffff' : (isResident ? accentHex : '#475569');

    // Ground concrete plinth & sidewalk step
    this.drawIsoBox(x - 0.08, y - 0.08, z, w + 0.16, d + 0.16, 0.14, '#64748b', '#475569', '#334155', null, scale);

    // Main architectural body
    const main = this.drawIsoBox(x, y, z + 0.14, w, d, hBase, roofCol, wallLight, wallDark, trimCol, scale);

    // Rooftop parapet trim + stepped penthouse tier
    this.drawIsoBox(x + 0.06, y + 0.06, z + 0.14 + hBase, w - 0.12, d - 0.12, 0.12, accentHex, this.shadeHex(accentHex, -30), this.shadeHex(accentHex, -50), null, scale);
    const pentW = w * 0.58;
    const pentD = d * 0.58;
    const pentH = 0.45 + (seed % 2) * 0.25;
    this.drawIsoBox(x + (w - pentW) / 2, y + (d - pentD) / 2, z + 0.26 + hBase, pentW, pentD, pentH,
      '#475569', wallLight, wallDark, trimCol, scale);

    // Rooftop details: AC unit, water tower, or spire antenna
    if (seed % 2 === 0) {
      // Glowing spire antenna
      const antBase = this.iso(x + w / 2, y + d / 2, z + 0.26 + hBase + pentH, scale);
      const antTip = this.iso(x + w / 2, y + d / 2, z + 0.95 + hBase + pentH, scale);
      ctx.strokeStyle = '#94a3b8';
      ctx.lineWidth = 2;
      ctx.beginPath(); ctx.moveTo(antBase.x, antBase.y); ctx.lineTo(antTip.x, antTip.y); ctx.stroke();
      ctx.fillStyle = (this.tick % 40 < 20) ? '#ef4444' : accentHex;
      ctx.beginPath(); ctx.arc(antTip.x, antTip.y, 3, 0, Math.PI * 2); ctx.fill();
    } else {
      // Rooftop HVAC / Skylight box
      this.drawIsoBox(x + w * 0.22, y + d * 0.22, z + 0.26 + hBase + pentH, 0.35, 0.35, 0.22, '#94a3b8', '#64748b', '#475569', null, scale);
    }

    // Lit architectural window rows on both visible facades
    const winCols = w > 1.5 ? 3 : 2;
    for (let f = 0; f < floors; f++) {
      const wz = z + 0.45 + f * 0.5;
      for (let c = 0; c < winCols; c++) {
        const lit = ((f + c + seed) % 4 !== 0);
        ctx.fillStyle = lit ? ((f + seed) % 3 === 0 ? '#7dd3fc' : '#fde68a') : '#0f172a';
        const u = x + (w / (winCols + 1)) * (c + 1);
        const pL = this.iso(u, y + d, wz, scale);
        ctx.fillRect(pL.x - 3.5, pL.y - 3, 7, 5);

        const v = y + (d / (winCols + 1)) * (c + 1);
        const pR = this.iso(x + w, v, wz, scale);
        ctx.fillRect(pR.x - 3.5, pR.y - 3, 7, 5);
      }
    }

    // Ground-floor awning canopy + glowing glass entrance door on front-left face
    if (w >= 1.2) {
      this.drawIsoBox(x + w * 0.28, y + d - 0.05, z + 0.14, w * 0.44, 0.28, 0.34, '#fbbf24', '#d97706', '#92400e', null, scale);
      const doorPt = this.iso(x + w * 0.5, y + d + 0.02, z + 0.28, scale);
      ctx.fillStyle = '#38bdf8';
      ctx.fillRect(doorPt.x - 4, doorPt.y - 5, 8, 10);
    }

    return { bounds: main.bounds, topZ: z + 0.26 + hBase + pentH };
  }

  drawIsoTree(x, y, z, scale) {
    this.drawIsoBox(x - 0.12, y - 0.12, z, 0.24, 0.24, 0.45, '#78350f', '#451a03', '#451a03', null, scale);
    this.drawIsoBox(x - 0.38, y - 0.38, z + 0.45, 0.76, 0.76, 0.65, '#22c55e', '#16a34a', '#15803d', null, scale);
    this.drawIsoBox(x - 0.24, y - 0.24, z + 1.1, 0.48, 0.48, 0.35, '#4ade80', '#22c55e', '#16a34a', null, scale);
  }

  registerHitbox(bounds, payload) {
    let minX = Infinity, minY = Infinity, maxX = -Infinity, maxY = -Infinity;
    for (const pt of bounds) {
      if (pt.x < minX) minX = pt.x;
      if (pt.y < minY) minY = pt.y;
      if (pt.x > maxX) maxX = pt.x;
      if (pt.y > maxY) maxY = pt.y;
    }
    this.hitboxes.push({ minX, minY, maxX, maxY, payload });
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
        window.onCanvasObjectClick(hb.payload);
        return;
      }
    }
  }

  render() {
    const ctx = this.ctx;
    const w = window.innerWidth, h = window.innerHeight;

    // Deep twilight city sky with subtle stars
    const grad = ctx.createLinearGradient(0, 0, 0, h);
    grad.addColorStop(0, '#050814');
    grad.addColorStop(0.55, '#0b1326');
    grad.addColorStop(1, '#161b33');
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, w, h);

    this.hitboxes = [];

    if (this.viewMode === 'CITY_VIEW') {
      this.renderCityView();
    } else if (this.viewMode === 'NEIGHBORHOOD_VIEW') {
      this.renderNeighborhoodView();
    } else if (this.viewMode === 'APARTMENT_VIEW') {
      this.renderApartmentView();
    } else if (this.viewMode === 'ROOM_VIEW') {
      this.renderRoomView();
    }
  }

  // ============================================================================
  // 1. CITY VIEW — Dense 3D Metropolis showing all 13 Neighborhoods
  // ============================================================================
  renderCityView() {
    const scale = 20;
    const ox = -11, oy = -7;

    // City bedrock & water canal along the bottom edge
    this.drawIsoBox(ox - 1.5, oy - 1.5, -0.5, 25.5, 16.5, 0.5, '#0f172a', '#070b14', '#0b1120', '#1e293b', scale);
    this.drawIsoBox(ox - 1.5, oy + 13.3, -0.45, 25.5, 1.7, 0.48, '#0284c7', '#0369a1', '#075985', null, scale);

    // Avenue grid roads between district blocks
    for (let r = 0; r <= 3; r++) {
      this.drawIsoBox(ox - 0.8, oy + r * 4.4 - 0.5, 0.01, 23.5, 0.7, 0.03, '#1e293b', '#0f172a', '#0f172a', null, scale);
    }
    for (let c = 0; c <= 5; c++) {
      this.drawIsoBox(ox + c * 4.5 - 0.5, oy - 0.8, 0.01, 0.7, 13.8, 0.03, '#1e293b', '#0f172a', '#0f172a', null, scale);
    }

    // Moving glowing vehicles along main avenue
    this.pedestrians.slice(0, 6).forEach((car, idx) => {
      const roadY = oy + (idx % 3) * 4.4 - 0.25;
      const carX = ox + car.pos * 22;
      this.drawIsoBox(carX, roadY, 0.05, 0.35, 0.2, 0.16, car.color, '#1e293b', '#0f172a', null, scale);
    });

    const sorted = [...this.neighborhoods].sort((a, b) => (a.blockCol + a.blockRow) - (b.blockCol + b.blockRow));
    for (const n of sorted) {
      const bx = ox + n.blockCol * 4.5 + 0.3;
      const by = oy + n.blockRow * 4.4 + 0.3;
      const isHovered = this.hoveredHitbox && this.hoveredHitbox.payload.id === n.id;

      // District city block base
      const block = this.drawIsoBox(bx, by, 0, 3.8, 3.6, 0.16, isHovered ? '#334155' : '#1e293b', '#0f172a', '#162032', n.color, scale);

      // 6 dense realistic buildings per neighborhood block (resident skyscrapers + neighborhood towers)
      const residents = n.residents || [];
      const slots = [
        [0.25, 0.25, 1.35, 1.35],
        [2.05, 0.25, 1.35, 1.35],
        [0.25, 1.95, 1.35, 1.35],
        [2.05, 1.95, 1.15, 1.15]
      ];
      slots.forEach(([sx, sy, sw, sd], idx) => {
        const res = residents[idx];
        const floors = res ? Math.max(3, (res.roomCount || 2) + 1) : (2 + ((n.blockCol + idx) % 2));
        this.drawRealisticBuilding(bx + sx, by + sy, 0.16, sw, sd, floors, n.color, n.blockCol * 7 + idx, scale, isHovered, Boolean(res));
      });

      // Tiny park corner tree
      this.drawIsoTree(bx + 3.45, by + 3.2, 0.16, scale);

      this.registerHitbox(block.bounds, {
        kind: 'NEIGHBORHOOD',
        id: n.id,
        title: `${n.icon} ${n.name}`,
        subtitle: `${n.residentCount} Resident(s) • Click to enter Neighborhood`,
        color: n.color,
        data: n
      });

      const labelPt = this.iso(bx + 1.9, by + 1.8, 3.6, scale);
      this.drawFloatingTag(labelPt.x, labelPt.y, `${n.icon} ${n.name}`, `${n.residentCount} Residents`, n.color, isHovered);
    }
  }

  // ============================================================================
  // 2. NEIGHBORHOOD VIEW — Detailed District Block w/ Realistic Buildings & Pedestrians
  // ============================================================================
  renderNeighborhoodView() {
    const n = this.selectedNeighborhood;
    if (!n) return;
    const scale = 36;

    // Large district terrain slab + paved sidewalks + avenues
    this.drawIsoBox(-7.5, -7.5, -0.4, 15, 15, 0.4, '#111827', '#070b14', '#0b1120', n.color, scale);
    // Horizontal & vertical asphalt roads
    this.drawIsoBox(-7.5, -0.9, 0.01, 15, 1.8, 0.04, '#1e293b', '#0f172a', '#0f172a', null, scale);
    this.drawIsoBox(-0.9, -7.5, 0.01, 1.8, 15, 0.04, '#1e293b', '#0f172a', '#0f172a', null, scale);

    // White crosswalk stripes
    for (let s = -0.6; s <= 0.6; s += 0.35) {
      this.drawIsoBox(-1.4, s, 0.05, 0.4, 0.18, 0.01, '#cbd5e1', '#94a3b8', '#94a3b8', null, scale);
      this.drawIsoBox(1.0, s, 0.05, 0.4, 0.18, 0.01, '#cbd5e1', '#94a3b8', '#94a3b8', null, scale);
    }

    // Central park fountain plaza
    this.drawIsoBox(-0.6, -0.6, 0.05, 1.2, 1.2, 0.18, '#0284c7', '#0369a1', '#075985', '#38bdf8', scale);

    // Streetlights & trees around the neighborhood quadrants
    const trees = [[-6.5, -6.5], [6.2, -6.5], [-6.5, 6.2], [6.2, 6.2], [-1.5, -5.5], [1.6, 5.5]];
    trees.forEach(([tx, ty]) => this.drawIsoTree(tx, ty, 0.01, scale));

    // Animated pedestrians walking along sidewalks
    this.pedestrians.slice(0, 8).forEach((ped, idx) => {
      const px = idx % 2 === 0 ? (-6 + ped.pos * 12) : (idx % 4 === 1 ? -1.15 : 1.15);
      const py = idx % 2 === 0 ? (idx % 4 === 0 ? -1.15 : 1.15) : (-6 + ped.pos * 12);
      this.drawIsoBox(px, py, 0.05, 0.22, 0.22, 0.42, '#fde68a', ped.color, ped.color, null, scale);
    });

    // Parked pixel cars
    this.drawIsoBox(-3.5, -0.65, 0.05, 0.75, 0.4, 0.28, '#38bdf8', '#0284c7', '#0369a1', null, scale);
    this.drawIsoBox(2.8, 0.3, 0.05, 0.75, 0.4, 0.28, '#ec4899', '#be185d', '#9d174d', null, scale);

    // Resident Apartment Buildings + Surrounding Neighborhood Tech Hubs (8 building plots!)
    const residents = n.residents || [];
    const plots = [
      [-5.6, -5.6], [2.2, -5.6], [-5.6, 2.2], [2.2, 2.2],
      [-5.6, -2.9], [2.2, -2.9], [-2.9, 2.2], [4.9, 2.2]
    ];

    plots.forEach(([px, py], idx) => {
      const res = residents[idx];
      if (res) {
        const isHovered = this.hoveredHitbox && this.hoveredHitbox.payload.id === res.id;
        const floors = Math.max(3, (res.roomCount || 2) + 1);
        const b = this.drawRealisticBuilding(px, py, 0.02, 2.2, 2.2, floors, n.color, idx + 1, scale, isHovered, true);

        this.registerHitbox(b.bounds, {
          kind: 'APARTMENT',
          id: res.id,
          title: `🏢 ${res.name}'s Apartment`,
          subtitle: `${res.role} • ${res.roomCount} Rooms • Click to Step Inside`,
          color: n.color,
          data: res
        });

        const pt = this.iso(px + 1.1, py + 1.1, b.topZ + 0.55, scale);
        this.drawFloatingTag(pt.x, pt.y, res.name, `${res.roomCount} Rooms • ${res.projectCount} Projects`, n.color, isHovered);
      } else {
        // Surrounding realistic neighborhood buildings (Coffee Roastery, Co-Working Loft, Studio Annex)
        const b = this.drawRealisticBuilding(px, py, 0.02, 1.9, 1.9, 2 + (idx % 2), '#64748b', idx + 5, scale, false, false);
        const hubNames = ['☕ Dev Cafe', '📚 Tech Library', '🛠️ Maker Hub', '🌿 Rooftop Garden'];
        const pt = this.iso(px + 0.95, py + 0.95, b.topZ + 0.35, scale);
        this.drawFloatingTag(pt.x, pt.y, hubNames[idx % hubNames.length], n.name, '#64748b', false);
      }
    });
  }

  // ============================================================================
  // 3. APARTMENT VIEW — Realistic Pixel-Art Apartment w/ Labeled Room Doors!
  // ============================================================================
  renderApartmentView() {
    const apt = this.selectedApartment;
    const res = this.selectedResident;
    if (!apt || !apt.rooms) return;

    const ctx = this.ctx;
    const cw = window.innerWidth - 400; // Center inside open space left of side inspector
    const ch = window.innerHeight;
    const rooms = apt.rooms;

    // Apartment room dimensions in crisp pixel-art coordinates
    const aptW = Math.min(820, Math.max(580, cw - 60));
    const aptH = Math.min(540, ch - 160);
    const ox = Math.max(30, (cw - aptW) / 2 + this.cam.x * 0.25);
    const oy = Math.max(90, (ch - aptH) / 2 + this.cam.y * 0.25);

    // Outer Apartment Drop Shadow & Structural Border
    ctx.fillStyle = 'rgba(0,0,0,0.6)';
    ctx.fillRect(ox + 10, oy + 12, aptW, aptH);

    // Back Wall (Warm Architectural Plaster + Baseboard + City Skyline Windows!)
    const wallH = Math.round(aptH * 0.42);
    ctx.fillStyle = '#1e293b';
    ctx.fillRect(ox, oy, aptW, wallH);
    // Subtle vertical wallpaper stripes
    ctx.fillStyle = '#253349';
    for (let x = ox + 12; x < ox + aptW; x += 28) ctx.fillRect(x, oy, 4, wallH);
    // Baseboard molding
    ctx.fillStyle = '#475569';
    ctx.fillRect(ox, oy + wallH - 10, aptW, 10);

    // City Skyline Windows along top-right & top-left
    this.drawPixelWindow(ox + 28, oy + 26, 95, 72);
    this.drawPixelWindow(ox + aptW - 123, oy + 26, 95, 72);

    // Apartment Hardwood Floor with crisp pixel planks
    const floorY = oy + wallH;
    const floorH = aptH - wallH;
    ctx.fillStyle = '#78350f';
    ctx.fillRect(ox, floorY, aptW, floorH);
    ctx.fillStyle = '#92400e';
    for (let y = floorY; y < oy + aptH; y += 20) {
      ctx.fillRect(ox, y, aptW, 2);
      for (let x = ox + ((y % 40 === 0) ? 0 : 28); x < ox + aptW; x += 56) {
        ctx.fillRect(x, y, 2, 20);
      }
    }

    // Cozy Living Area Rug in center of hallway
    const rugW = aptW * 0.62, rugH = floorH * 0.56;
    const rugX = ox + (aptW - rugW) / 2, rugY = floorY + (floorH - rugH) / 2 + 10;
    ctx.fillStyle = '#312e81';
    ctx.fillRect(rugX, rugY, rugW, rugH);
    ctx.strokeStyle = '#fbbf24';
    ctx.lineWidth = 3;
    ctx.strokeRect(rugX + 6, rugY + 6, rugW - 12, rugH - 12);

    // Cozy Pixel Sofa & Coffee Table + Potted Plant in Living Lounge
    this.drawPixelSofa(rugX + 26, rugY + rugH - 64);
    this.drawPixelCoffeeTable(rugX + 145, rugY + rugH - 52);
    this.drawPixelPlant(ox + 34, floorY + 28);
    this.drawPixelPlant(ox + aptW - 64, floorY + 28);

    // LABELED ROOM DOORS along the back hallway wall!
    // Each door has the Room's Name written clearly on a plaque on the door!
    const doorCount = rooms.length;
    const doorAreaStart = ox + 145;
    const doorAreaW = aptW - 290;
    const spacing = doorAreaW / doorCount;
    const doorW = Math.min(104, spacing - 16);
    const doorH = Math.min(138, wallH - 36);

    rooms.forEach((room, idx) => {
      const dx = doorAreaStart + idx * spacing + (spacing - doorW) / 2;
      const dy = oy + wallH - doorH - 4;
      const isHovered = this.hoveredHitbox && this.hoveredHitbox.payload.id === room.id;
      const color = room.themeColor || '#38bdf8';

      // Door frame
      ctx.fillStyle = isHovered ? '#ffffff' : '#64748b';
      ctx.fillRect(dx - 4, dy - 4, doorW + 8, doorH + 4);

      // Door wood/metal panels
      ctx.fillStyle = isHovered ? this.shadeHex(color, 15) : '#334155';
      ctx.fillRect(dx, dy, doorW, doorH);
      ctx.fillStyle = '#1e293b';
      ctx.fillRect(dx + 10, dy + 56, doorW - 20, doorH - 72);

      // Glowing room accent light strip at top of door
      ctx.fillStyle = color;
      ctx.fillRect(dx + 6, dy + 6, doorW - 12, 6);

      // Brass doorknob
      ctx.fillStyle = '#fbbf24';
      ctx.fillRect(dx + doorW - 16, dy + doorH * 0.56, 7, 7);

      // Welcome mat below door
      ctx.fillStyle = color;
      ctx.fillRect(dx + 8, oy + wallH + 4, doorW - 16, 12);

      // PLAQUE WRITTEN ON THE DOOR WITH THE ROOM'S NAME!
      ctx.fillStyle = '#0f172a';
      ctx.strokeStyle = isHovered ? '#fef08a' : color;
      ctx.lineWidth = 2;
      ctx.fillRect(dx + 5, dy + 16, doorW - 10, 34);
      ctx.strokeRect(dx + 5, dy + 16, doorW - 10, 34);

      ctx.textAlign = 'center';
      ctx.fillStyle = '#f8fafc';
      ctx.font = 'bold 10px "Inter", sans-serif';
      const shortName = room.name.length > 14 ? room.name.slice(0, 13) + '…' : room.name;
      ctx.fillText(`${room.roomIcon || ''} ${shortName}`, dx + doorW / 2, dy + 31);
      ctx.fillStyle = color;
      ctx.font = '9px "Fira Code", monospace';
      const totalProj = (room.shelves || []).reduce((a, s) => a + (s.rows || []).length, 0);
      ctx.fillText(`${totalProj} Proj • Click Door`, dx + doorW / 2, dy + 44);

      this.registerHitbox(
        [{ x: dx - 4, y: dy - 4 }, { x: dx + doorW + 4, y: dy + doorH + 16 }],
        {
          kind: 'ROOM',
          id: room.id,
          title: `🚪 Enter ${room.name}`,
          subtitle: `${room.roomDescription} (Click door to open room)`,
          color: color,
          data: room
        }
      );
    });

    // Busy Animated Resident in the Apartment Hallway (heading toward their work!)
    const resX = rugX + rugW * 0.65 + Math.sin(this.tick * 0.03) * 28;
    const resY = rugY + 26;
    this.drawPixelResident(resX, resY, res ? res.avatarSprite : 'avatar_cyan', true, res ? res.displayName : 'Resident', res ? res.statusMessage : 'Working in my rooms!');

    // Outer architectural frame
    ctx.strokeStyle = '#38bdf8';
    ctx.lineWidth = 3;
    ctx.strokeRect(ox, oy, aptW, aptH);

    // Apartment Address Sign at top
    ctx.fillStyle = '#0f172a';
    ctx.fillRect(ox + aptW / 2 - 170, oy - 16, 340, 26);
    ctx.strokeStyle = '#fbbf24';
    ctx.lineWidth = 1.5;
    ctx.strokeRect(ox + aptW / 2 - 170, oy - 16, 340, 26);
    ctx.textAlign = 'center';
    ctx.fillStyle = '#fef08a';
    ctx.font = 'bold 12px "Inter", sans-serif';
    ctx.fillText(`🏠 ${apt.name} — Hallway & Room Doors`, ox + aptW / 2, oy + 1);
  }

  // ============================================================================
  // 4. ROOM VIEW — Distinct Vibe Pixel Interior, Busy Resident, Exit Door & 3-Row Shelves!
  // ============================================================================
  renderRoomView() {
    const room = this.selectedRoom;
    const res = this.selectedResident;
    if (!room) return;

    const ctx = this.ctx;
    const cw = window.innerWidth - 400;
    const ch = window.innerHeight;
    const rw = Math.min(840, Math.max(600, cw - 60));
    const rh = Math.min(550, ch - 150);
    const ox = Math.max(30, (cw - rw) / 2 + this.cam.x * 0.25);
    const oy = Math.max(90, (ch - rh) / 2 + this.cam.y * 0.25);
    const wallH = Math.round(rh * 0.44);
    const floorY = oy + wallH;
    const floorH = rh - wallH;
    const theme = room.themeColor || '#38bdf8';

    // Room Vibe Palette per RoomType
    const rt = room.roomType;
    let wallBg = '#1e293b', floorBg = '#334155', floorAccent = '#475569';
    if (rt === 'LAB') {
      wallBg = '#0c192c'; floorBg = '#1e293b'; floorAccent = '#10b981'; // Sci-fi ML lab
    } else if (rt === 'STUDIO' || rt === 'CREATIVE_ROOM') {
      wallBg = '#2e1065'; floorBg = '#92400e'; floorAccent = '#b45309'; // Warm artistic loft
    } else if (rt === 'SERVER_ROOM') {
      wallBg = '#090d16'; floorBg = '#0f172a'; floorAccent = '#0284c7'; // Cold-aisle server room
    } else if (rt === 'VAULT') {
      wallBg = '#2a0a0a'; floorBg = '#1c1917'; floorAccent = '#ef4444'; // Security vault
    } else if (rt === 'GARAGE') {
      wallBg = '#1f2937'; floorBg = '#374151'; floorAccent = '#f59e0b'; // DevOps garage
    }

    ctx.fillStyle = 'rgba(0,0,0,0.65)';
    ctx.fillRect(ox + 10, oy + 12, rw, rh);

    // Wall & Vibe Pattern
    ctx.fillStyle = wallBg;
    ctx.fillRect(ox, oy, rw, wallH);
    ctx.fillStyle = floorAccent;
    ctx.fillRect(ox, oy + wallH - 6, rw, 6);

    // Floor & Vibe Tile Grid
    ctx.fillStyle = floorBg;
    ctx.fillRect(ox, floorY, rw, floorH);
    ctx.strokeStyle = rt === 'SERVER_ROOM' || rt === 'LAB' ? 'rgba(56, 189, 248, 0.22)' : 'rgba(255,255,255,0.08)';
    ctx.lineWidth = 1;
    for (let x = ox; x < ox + rw; x += 36) {
      ctx.beginPath(); ctx.moveTo(x, floorY); ctx.lineTo(x, oy + rh); ctx.stroke();
    }
    for (let y = floorY; y < oy + rh; y += 28) {
      ctx.beginPath(); ctx.moveTo(ox, y); ctx.lineTo(ox + rw, y); ctx.stroke();
    }

    // 1) EXIT DOOR ON LEFT WALL (labeled clearly!)
    const exitDx = ox + 22, exitDy = oy + wallH - 122;
    ctx.fillStyle = '#475569';
    ctx.fillRect(exitDx - 4, exitDy - 4, 82, 122);
    ctx.fillStyle = '#334155';
    ctx.fillRect(exitDx, exitDy, 74, 118);
    ctx.fillStyle = '#0f172a';
    ctx.strokeStyle = '#fbbf24';
    ctx.lineWidth = 1.5;
    ctx.fillRect(exitDx + 4, exitDy + 14, 66, 30);
    ctx.strokeRect(exitDx + 4, exitDy + 14, 66, 30);
    ctx.fillStyle = '#fbbf24';
    ctx.textAlign = 'center';
    ctx.font = 'bold 9px "Inter", sans-serif';
    ctx.fillText('← EXIT TO', exitDx + 37, exitDy + 26);
    ctx.fillText('APARTMENT', exitDx + 37, exitDy + 38);
    ctx.fillStyle = '#fbbf24';
    ctx.fillRect(exitDx + 58, exitDy + 66, 6, 6);
    this.registerHitbox(
      [{ x: exitDx, y: exitDy }, { x: exitDx + 74, y: exitDy + 118 }],
      { kind: 'EXIT_ROOM', id: 'exit-room', title: '🚪 Exit to Apartment Hallway', subtitle: 'Return to room doors', color: '#fbbf24' }
    );

    // 2) BESPOKE ROOM-SPECIFIC PIXEL ART PROPS & VIBE!
    this.drawRoomVibeProps(rt, ox, oy, rw, wallH, floorY, theme);

    // 3) DESIGN ROOM POSTERS & POSTCARDS ON GALLERY WALL
    const visuals = room.visualWorks || [];
    visuals.forEach((vis, i) => {
      const px = ox + 130 + i * 94;
      const py = oy + 26;
      const pw = vis.medium === 'POSTCARD' ? 68 : 62;
      const ph = vis.medium === 'POSTCARD' ? 48 : 78;
      const pal = vis.paletteColors || ['#0f172a', '#f43f5e', '#fbbf24'];
      const isHovered = this.hoveredHitbox && this.hoveredHitbox.payload.id === vis.id;

      ctx.fillStyle = isHovered ? '#ffffff' : '#fbbf24';
      ctx.fillRect(px - 3, py - 3, pw + 6, ph + 6);
      const g = ctx.createLinearGradient(px, py, px + pw, py + ph);
      g.addColorStop(0, pal[0]);
      g.addColorStop(1, pal[1] || pal[0]);
      ctx.fillStyle = g;
      ctx.fillRect(px, py, pw, ph);
      // Geometric motif inside frame
      ctx.fillStyle = pal[2] || '#ffffff';
      ctx.fillRect(px + 10, py + 14, pw - 20, 8);
      ctx.fillRect(px + 16, py + 30, 14, 14);

      this.registerHitbox(
        [{ x: px - 3, y: py - 3 }, { x: px + pw + 3, y: py + ph + 3 }],
        { kind: 'VISUAL_WORK', id: vis.id, title: `🖼️ ${vis.medium}: ${vis.name}`, subtitle: `Tool: ${vis.toolUsed} • Click to inspect`, color: pal[1] || theme, data: vis }
      );
    });

    // 4) BUSY ANIMATED RESIDENT WORKING IN THIS ROOM!
    const workerX = ox + 185;
    const workerY = floorY + 86;
    const workMsg = res ? (res.statusMessage || `Building in ${room.name}...`) : 'Coding...';
    this.drawPixelResident(workerX, workerY, res ? res.avatarSprite : 'avatar_cyan', true, res ? res.displayName : 'Resident', workMsg, true);

    // 5) PIXEL-ART 3-ROW PROJECT SHELVES ON RIGHT HALF OF ROOM!
    const shelves = room.shelves || [];
    const shelfW = 195;
    const shelfH = 198;
    const shelfStartX = ox + rw - (shelves.length * (shelfW + 18)) - 22;
    const shelfY = oy + wallH - 72;

    shelves.forEach((shelf, sIdx) => {
      const sx = shelfStartX + sIdx * (shelfW + 18);
      // Wooden/Steel Shelf Frame
      ctx.fillStyle = '#451a03';
      ctx.fillRect(sx, shelfY, shelfW, shelfH);
      ctx.strokeStyle = '#d97706';
      ctx.lineWidth = 2;
      ctx.strokeRect(sx, shelfY, shelfW, shelfH);

      // Shelf Header Plaque
      ctx.fillStyle = '#0f172a';
      ctx.fillRect(sx + 8, shelfY - 20, shelfW - 16, 18);
      ctx.fillStyle = '#fbbf24';
      ctx.textAlign = 'center';
      ctx.font = 'bold 10px "Fira Code", monospace';
      ctx.fillText(`📚 ${shelf.name}`, sx + shelfW / 2, shelfY - 7);

      // 3 Rows inside shelf
      const rows = shelf.rows || [];
      for (let r = 0; r < 3; r++) {
        const ry = shelfY + 10 + r * 62;
        // Shelf wooden plank
        ctx.fillStyle = '#78350f';
        ctx.fillRect(sx + 6, ry + 48, shelfW - 12, 8);
        ctx.fillStyle = '#111827';
        ctx.fillRect(sx + 8, ry, shelfW - 16, 48);

        const rowData = rows[r];
        if (!rowData) {
          ctx.fillStyle = '#475569';
          ctx.font = '10px "Inter", sans-serif';
          ctx.textAlign = 'center';
          ctx.fillText(`Row ${r + 1}: Empty Slot`, sx + shelfW / 2, ry + 28);
          continue;
        }

        // Project label across top of row
        ctx.fillStyle = '#e2e8f0';
        ctx.font = 'bold 9px "Inter", sans-serif';
        ctx.textAlign = 'left';
        const pName = rowData.projectTitle.length > 22 ? rowData.projectTitle.slice(0, 21) + '…' : rowData.projectTitle;
        ctx.fillText(`${r + 1}. ${pName}`, sx + 12, ry + 12);

        // 3 Clickable Pixel Objects on the shelf row!
        const objs = rowData.objects || [];
        const objSpecs = [
          { icon: '📦', label: 'Project', color: '#0284c7', border: '#38bdf8' },
          { icon: '🎬', label: 'Demo', color: (objs[1] && objs[1].hasVideo) ? '#be185d' : '#334155', border: '#f472b6' },
          { icon: '📝', label: 'Notes', color: '#b45309', border: '#fbbf24' }
        ];

        objs.forEach((obj, oIdx) => {
          const bx = sx + 14 + oIdx * 57;
          const by = ry + 17;
          const bw = 50, bh = 28;
          const spec = objSpecs[oIdx];
          const hbId = `${rowData.id}-${obj.objectType}`;
          const isHovered = this.hoveredHitbox && this.hoveredHitbox.payload.id === hbId;

          ctx.fillStyle = spec.color;
          ctx.fillRect(bx, by, bw, bh);
          ctx.strokeStyle = isHovered ? '#ffffff' : spec.border;
          ctx.lineWidth = isHovered ? 2 : 1;
          ctx.strokeRect(bx, by, bw, bh);

          ctx.textAlign = 'center';
          ctx.fillStyle = '#ffffff';
          ctx.font = '11px sans-serif';
          ctx.fillText(spec.icon, bx + bw / 2, by + 13);
          ctx.font = 'bold 8px "Inter", sans-serif';
          ctx.fillText(spec.label, bx + bw / 2, by + 24);

          this.registerHitbox(
            [{ x: bx, y: by }, { x: bx + bw, y: by + bh }],
            {
              kind: obj.objectType,
              id: hbId,
              title: `${spec.icon} ${obj.label}: ${rowData.projectTitle}`,
              subtitle: `${shelf.name} • Row ${rowData.rowIndex} • Click to inspect`,
              color: spec.border,
              data: obj
            }
          );
        });
      }
    });

    // Room frame & Banner
    ctx.strokeStyle = theme;
    ctx.lineWidth = 3;
    ctx.strokeRect(ox, oy, rw, rh);

    ctx.fillStyle = '#0f172a';
    ctx.fillRect(ox + rw / 2 - 160, oy - 16, 320, 26);
    ctx.strokeStyle = theme;
    ctx.lineWidth = 1.5;
    ctx.strokeRect(ox + rw / 2 - 160, oy - 16, 320, 26);
    ctx.textAlign = 'center';
    ctx.fillStyle = '#f8fafc';
    ctx.font = 'bold 12px "Inter", sans-serif';
    ctx.fillText(`${room.roomIcon || '🚪'} ${room.name}`, ox + rw / 2, oy + 1);
  }

  // Bespoke room furniture & atmosphere!
  drawRoomVibeProps(rt, ox, oy, rw, wallH, floorY, theme) {
    const ctx = this.ctx;

    if (rt === 'LAB') {
      // Glowing ML Containment Pod with animated bubbles + Whiteboard + Workstation
      const podX = ox + 125, podY = oy + 26;
      ctx.fillStyle = '#0f172a'; ctx.fillRect(podX, podY, 64, 118);
      ctx.fillStyle = '#064e3b'; ctx.fillRect(podX + 8, podY + 14, 48, 86);
      ctx.strokeStyle = '#34d399'; ctx.lineWidth = 2; ctx.strokeRect(podX + 8, podY + 14, 48, 86);
      // Animated rising tensor bubbles
      for (let b = 0; b < 4; b++) {
        const by = podY + 90 - ((this.tick * 1.2 + b * 22) % 70);
        ctx.fillStyle = '#6ee7b7';
        ctx.beginPath(); ctx.arc(podX + 18 + b * 9, by, 3, 0, Math.PI * 2); ctx.fill();
      }
      // Neural Network Whiteboard
      ctx.fillStyle = '#f8fafc'; ctx.fillRect(ox + 215, oy + 28, 128, 74);
      ctx.strokeStyle = '#10b981'; ctx.strokeRect(ox + 215, oy + 28, 128, 74);
      ctx.fillStyle = '#0f172a'; ctx.font = 'bold 9px "Fira Code", monospace'; ctx.textAlign = 'left';
      ctx.fillText('Loss: 0.014 ↓', ox + 225, oy + 48);
      ctx.fillText('y = σ(W·x + b)', ox + 225, oy + 64);
      // Mini neural nodes
      ctx.fillStyle = '#10b981';
      for (let i = 0; i < 3; i++) ctx.fillRect(ox + 230 + i * 28, oy + 78, 8, 8);
      // Lab Desk
      this.drawPixelDesk(ox + 135, floorY + 75, '#10b981', 'EPOCH 42');
    } else if (rt === 'SERVER_ROOM') {
      // Tall 42U Blinking Server Racks + Database Cylinders
      for (let r = 0; r < 3; r++) {
        const rx = ox + 120 + r * 54, ry = oy + 22;
        ctx.fillStyle = '#020617'; ctx.fillRect(rx, ry, 44, 122);
        ctx.strokeStyle = '#0284c7'; ctx.lineWidth = 1.5; ctx.strokeRect(rx, ry, 44, 122);
        for (let u = 0; u < 6; u++) {
          ctx.fillStyle = '#1e293b'; ctx.fillRect(rx + 4, ry + 8 + u * 18, 36, 12);
          ctx.fillStyle = ((this.tick + r * 7 + u * 3) % 24 < 12) ? '#22c55e' : '#38bdf8';
          ctx.fillRect(rx + 7, ry + 12 + u * 18, 5, 4);
          ctx.fillStyle = ((this.tick + u * 5) % 30 < 8) ? '#ef4444' : '#fbbf24';
          ctx.fillRect(rx + 15, ry + 12 + u * 18, 5, 4);
        }
      }
      // Database Status Wall Monitor
      ctx.fillStyle = '#020617'; ctx.fillRect(ox + 295, oy + 28, 105, 62);
      ctx.strokeStyle = '#38bdf8'; ctx.strokeRect(ox + 295, oy + 28, 105, 62);
      ctx.fillStyle = '#22c55e'; ctx.font = 'bold 9px "Fira Code", monospace'; ctx.textAlign = 'left';
      ctx.fillText('PGSQL: PRIMARY', ox + 303, oy + 48);
      ctx.fillText('200 OK • 4.2ms', ox + 303, oy + 66);
      this.drawPixelDesk(ox + 135, floorY + 75, '#38bdf8', 'SELECT *');
    } else if (rt === 'STUDIO' || rt === 'CREATIVE_ROOM') {
      // Painter's Easel + Color Swatch Wall + Neon Sign
      if (rt === 'STUDIO') {
        ctx.fillStyle = '#0f172a'; ctx.fillRect(ox + 130, oy + 26, 95, 34);
        ctx.strokeStyle = '#ec4899'; ctx.strokeRect(ox + 130, oy + 26, 95, 34);
        ctx.fillStyle = '#f472b6'; ctx.font = 'bold 14px "Fira Code", monospace'; ctx.textAlign = 'center';
        ctx.fillText('<UI / UX>', ox + 177, oy + 48);
        // Color swatch strip
        ['#ec4899', '#8b5cf6', '#38bdf8', '#fbbf24', '#22c55e'].forEach((c, i) => {
          ctx.fillStyle = c; ctx.fillRect(ox + 245 + i * 24, oy + 32, 18, 28);
        });
      }
      // Artist Easel on floor
      const ex = ox + 110, ey = floorY + 30;
      ctx.fillStyle = '#b45309'; ctx.fillRect(ex + 18, ey, 6, 62); ctx.fillRect(ex + 4, ey + 42, 34, 5);
      ctx.fillStyle = '#f8fafc'; ctx.fillRect(ex + 6, ey + 6, 30, 32);
      ctx.fillStyle = '#ec4899'; ctx.fillRect(ex + 11, ey + 12, 12, 10);
      ctx.fillStyle = '#38bdf8'; ctx.fillRect(ex + 18, ey + 20, 12, 10);
      this.drawPixelDesk(ox + 155, floorY + 75, '#ec4899', 'FIGMA/CSS');
    } else {
      // Generic specialized tech bench & wall screen tailored to room's accent color
      ctx.fillStyle = '#0f172a'; ctx.fillRect(ox + 130, oy + 28, 145, 72);
      ctx.strokeStyle = theme; ctx.lineWidth = 2; ctx.strokeRect(ox + 130, oy + 28, 145, 72);
      ctx.fillStyle = theme; ctx.font = 'bold 10px "Fira Code", monospace'; ctx.textAlign = 'left';
      ctx.fillText(`${room.roomIcon || '⚙️'} ${room.name.slice(0, 16)}`, ox + 140, oy + 52);
      ctx.fillStyle = '#94a3b8'; ctx.font = '9px "Fira Code", monospace';
      ctx.fillText('STATUS: ACTIVE WORK', ox + 140, oy + 72);
      this.drawPixelDesk(ox + 135, floorY + 75, theme, 'TERMINAL');
    }
  }

  drawPixelDesk(x, y, glowColor, screenLabel) {
    const ctx = this.ctx;
    // Desk surface
    ctx.fillStyle = '#92400e'; ctx.fillRect(x, y + 18, 96, 18);
    ctx.fillStyle = '#78350f'; ctx.fillRect(x + 6, y + 36, 8, 22); ctx.fillRect(x + 82, y + 36, 8, 22);
    // Dual Monitors
    ctx.fillStyle = '#0f172a'; ctx.fillRect(x + 12, y - 14, 34, 26); ctx.fillRect(x + 50, y - 14, 34, 26);
    ctx.fillStyle = glowColor; ctx.fillRect(x + 15, y - 11, 28, 20); ctx.fillRect(x + 53, y - 11, 28, 20);
    ctx.fillStyle = '#0f172a'; ctx.font = 'bold 6px "Fira Code", monospace'; ctx.textAlign = 'center';
    ctx.fillText(screenLabel, x + 29, y + 2);
  }

  drawPixelWindow(x, y, w, h) {
    const ctx = this.ctx;
    ctx.fillStyle = '#475569'; ctx.fillRect(x - 4, y - 4, w + 8, h + 8);
    ctx.fillStyle = '#090d16'; ctx.fillRect(x, y, w, h);
    // Distant skyline silhouettes inside window
    ctx.fillStyle = '#1e293b';
    ctx.fillRect(x + 8, y + 28, 16, h - 28);
    ctx.fillRect(x + 30, y + 18, 22, h - 18);
    ctx.fillRect(x + 58, y + 34, 24, h - 34);
    ctx.fillStyle = '#fde68a';
    ctx.fillRect(x + 36, y + 26, 4, 4); ctx.fillRect(x + 44, y + 36, 4, 4);
    ctx.fillRect(x + 64, y + 42, 4, 4);
    ctx.fillStyle = '#475569'; ctx.fillRect(x + w / 2 - 2, y, 4, h);
  }

  drawPixelSofa(x, y) {
    const ctx = this.ctx;
    ctx.fillStyle = '#be185d'; ctx.fillRect(x, y, 96, 36);
    ctx.fillStyle = '#db2777'; ctx.fillRect(x + 8, y + 12, 80, 22);
    ctx.fillStyle = '#9d174d'; ctx.fillRect(x, y + 8, 10, 28); ctx.fillRect(x + 86, y + 8, 10, 28);
  }

  drawPixelCoffeeTable(x, y) {
    const ctx = this.ctx;
    ctx.fillStyle = '#b45309'; ctx.fillRect(x, y + 6, 64, 24);
    ctx.fillStyle = '#78350f'; ctx.fillRect(x + 6, y + 30, 6, 10); ctx.fillRect(x + 52, y + 30, 6, 10);
    ctx.fillStyle = '#f8fafc'; ctx.fillRect(x + 14, y + 10, 10, 10); // coffee mug
    ctx.fillStyle = '#38bdf8'; ctx.fillRect(x + 34, y + 9, 18, 12); // laptop
  }

  drawPixelPlant(x, y) {
    const ctx = this.ctx;
    ctx.fillStyle = '#b45309'; ctx.fillRect(x + 6, y + 24, 18, 16);
    ctx.fillStyle = '#15803d'; ctx.fillRect(x, y + 8, 30, 18);
    ctx.fillStyle = '#22c55e'; ctx.fillRect(x + 6, y, 18, 14);
  }

  drawPixelResident(x, y, avatarSprite, busy, name, speech, typingSparks = false) {
    const ctx = this.ctx;
    let shirt = '#06b6d4';
    if (avatarSprite && avatarSprite.includes('pink')) shirt = '#ec4899';
    if (avatarSprite && avatarSprite.includes('blue')) shirt = '#3b82f6';
    if (avatarSprite && avatarSprite.includes('yellow')) shirt = '#eab308';
    if (avatarSprite && avatarSprite.includes('red')) shirt = '#ef4444';
    if (avatarSprite && avatarSprite.includes('green')) shirt = '#22c55e';
    if (avatarSprite && avatarSprite.includes('purple')) shirt = '#a855f7';

    const bob = busy ? Math.sin(this.tick * 0.16) * 2 : 0;

    // Shadow
    ctx.fillStyle = 'rgba(0,0,0,0.4)';
    ctx.beginPath(); ctx.ellipse(x + 14, y + 46, 14, 6, 0, 0, Math.PI * 2); ctx.fill();
    // Hair & Head
    ctx.fillStyle = '#1e293b'; ctx.fillRect(x + 4, y + bob, 20, 10);
    ctx.fillStyle = '#fde68a'; ctx.fillRect(x + 6, y + 6 + bob, 16, 12);
    // Eyes
    ctx.fillStyle = '#0f172a'; ctx.fillRect(x + 9, y + 11 + bob, 3, 3); ctx.fillRect(x + 16, y + 11 + bob, 3, 3);
    // Torso
    ctx.fillStyle = shirt; ctx.fillRect(x + 3, y + 18 + bob, 22, 16);
    // Animated typing arms
    const armOffset = busy && (this.tick % 16 < 8) ? -2 : 0;
    ctx.fillStyle = '#fde68a'; ctx.fillRect(x - 1, y + 20 + armOffset, 5, 10); ctx.fillRect(x + 24, y + 20 - armOffset, 5, 10);
    // Legs
    ctx.fillStyle = '#0f172a'; ctx.fillRect(x + 6, y + 34, 7, 11); ctx.fillRect(x + 15, y + 34, 7, 11);

    // Coding sparks if busy at desk
    if (typingSparks && this.tick % 24 < 12) {
      ctx.fillStyle = '#fef08a';
      ctx.fillRect(x - 8, y + 10, 3, 3);
      ctx.fillRect(x + 32, y + 6, 3, 3);
    }

    // Speech bubble showing resident is busy!
    if (speech) {
      ctx.font = '11px "Inter", sans-serif';
      const label = `${name}: "${speech}"`;
      const tw = Math.min(260, ctx.measureText(label).width + 18);
      const bx = x + 14 - tw / 2;
      const by = y - 34;
      ctx.fillStyle = 'rgba(15, 23, 42, 0.94)';
      ctx.strokeStyle = '#38bdf8';
      ctx.lineWidth = 1;
      ctx.beginPath(); ctx.roundRect(bx, by, tw, 24, 6); ctx.fill(); ctx.stroke();
      ctx.textAlign = 'center';
      ctx.fillStyle = '#e2e8f0';
      ctx.fillText(label.length > 38 ? label.slice(0, 37) + '…' : label, x + 14, by + 16);
    }
  }

  drawFloatingTag(x, y, title, subtitle, accentColor, highlighted) {
    const ctx = this.ctx;
    ctx.font = '600 11px "Fira Code", monospace';
    const w1 = ctx.measureText(title).width;
    ctx.font = '10px "Fira Code", monospace';
    const w2 = subtitle ? ctx.measureText(subtitle).width : 0;
    const bw = Math.max(w1, w2) + 16;
    const bh = subtitle ? 34 : 22;

    ctx.fillStyle = highlighted ? 'rgba(15, 23, 42, 0.98)' : 'rgba(10, 15, 28, 0.88)';
    ctx.strokeStyle = highlighted ? '#ffffff' : accentColor;
    ctx.lineWidth = highlighted ? 2 : 1.2;
    ctx.beginPath();
    ctx.roundRect(x - bw / 2, y - bh, bw, bh, 5);
    ctx.fill();
    ctx.stroke();

    ctx.textAlign = 'center';
    ctx.fillStyle = '#f8fafc';
    ctx.font = '600 11px "Fira Code", monospace';
    ctx.fillText(title, x, y - bh + 14);

    if (subtitle) {
      ctx.fillStyle = accentColor;
      ctx.font = '10px "Fira Code", monospace';
      ctx.fillText(subtitle, x, y - bh + 27);
    }
  }

  shadeHex(hex, percent) {
    if (!hex || !hex.startsWith('#')) return '#334155';
    let num = parseInt(hex.slice(1), 16);
    let r = Math.min(255, Math.max(0, (num >> 16) + percent));
    let g = Math.min(255, Math.max(0, ((num >> 8) & 0x00FF) + percent));
    let b = Math.min(255, Math.max(0, (num & 0x0000FF) + percent));
    return `#${((1 << 24) + (r << 16) + (g << 8) + b).toString(16).slice(1)}`;
  }
}

window.IsometricCityEngine = IsometricCityEngine;
