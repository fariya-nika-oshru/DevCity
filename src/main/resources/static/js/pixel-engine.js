/**
 * DevCity Pixel World Engine
 * Supports:
 * - Neighborhoods by Interest (AI Street, Web Street, CP Street, Security Alley, Systems Ave)
 * - Skill-Shaped Apartments with Public / Private Privacy Handling
 * - 60-Second Guided Ghost Tour Mode
 * - Mentor Knocking ([K]) at neighbor doors & Central Arena Interaction
 */
class PixelWorldEngine {
  constructor(canvas) {
    this.canvas = canvas;
    this.ctx = canvas.getContext('2d');
    this.ctx.imageSmoothingEnabled = false;

    this.tileSize = 32;
    this.mode = 'OPEN_WORLD'; // 'OPEN_WORLD' or 'APARTMENT_VIEW'

    this.player = {
      x: 28,
      y: 23,
      pixelX: 28 * 32,
      pixelY: 23 * 32,
      direction: 0,
      isMoving: false,
      stepTick: 0,
      avatar: 'avatar_green',
      speed: 4.0,
      name: 'Alex Rivera (You)',
      level: 'House',
      isGhost: false
    };

    this.camera = { x: 0, y: 0 };

    this.activeApartment = null;
    this.activeApartmentDeveloper = null;

    this.worldBuildings = [];
    this.districts = [];
    this.npcs = [];
    this.interactiveObjects = [];
    this.nearestInteraction = null;

    // 60-Second Guided Ghost Tour State
    this.ghostTour = {
      active: false,
      steps: [],
      currentIndex: 0,
      stepElapsed: 0,
      totalElapsed: 0,
      maxDuration: 60
    };

    this.keys = {};
    this.animFrameId = null;
    this.lastTime = performance.now();
    this.globalTick = 0;

    this.initMap();
    this.bindEvents();
  }

  initMap() {
    this.worldWidth = 64;
    this.worldHeight = 48;
    this.worldTiles = [];

    for (let y = 0; y < this.worldHeight; y++) {
      const row = [];
      for (let x = 0; x < this.worldWidth; x++) {
        // Horizontal avenues (Upper Streets: y=17..19, Lower Streets: y=37..39, Central Boulevard: y=24..26)
        const isMainHoriz = (y >= 17 && y <= 19) || (y >= 37 && y <= 39) || (y >= 24 && y <= 26);
        // Vertical avenues connecting North & South Districts
        const isMainVert = (x >= 11 && x <= 13) || (x >= 28 && x <= 30) || (x >= 47 && x <= 49);
        const isPond = (x >= 20 && x <= 24 && y >= 28 && y <= 33);

        if (isPond) {
          row.push('tile_water');
        } else if (isMainHoriz || isMainVert) {
          row.push('tile_road');
        } else if (y === 16 || y === 20 || y === 36 || y === 40 || x === 10 || x === 14 || x === 27 || x === 31 || x === 46 || x === 50) {
          row.push('tile_sidewalk');
        } else {
          row.push('tile_grass');
        }
      }
      this.worldTiles.push(row);
    }
  }

  bindEvents() {
    window.addEventListener('keydown', (e) => {
      // Ignore movement hotkeys while typing inside inputs/textareas
      const tag = document.activeElement ? document.activeElement.tagName.toLowerCase() : '';
      if (tag === 'input' || tag === 'textarea' || tag === 'select') return;

      const key = e.key.toLowerCase();
      this.keys[key] = true;

      if (key === 'e') {
        this.triggerInteraction();
      } else if (key === 'k') {
        this.triggerKnockInteraction();
      } else if (key === 'z') {
        this.triggerEmote();
      } else if (e.key === 'Escape') {
        if (this.ghostTour.active) {
          this.stopGhostTour();
        } else if (this.mode === 'APARTMENT_VIEW') {
          this.exitApartment();
        }
      } else if (e.key === 'Tab') {
        e.preventDefault();
        window.toggleRecruiterDrawer();
      }
    });

    window.addEventListener('keyup', (e) => {
      this.keys[e.key.toLowerCase()] = false;
    });

    window.addEventListener('resize', () => this.resizeCanvas());
    this.resizeCanvas();
  }

  resizeCanvas() {
    this.canvas.width = window.innerWidth;
    this.canvas.height = window.innerHeight;
    this.ctx.imageSmoothingEnabled = false;
  }

  start() {
    const loop = (now) => {
      const dt = Math.min(0.05, (now - this.lastTime) / 1000);
      this.lastTime = now;
      this.globalTick++;

      this.update(dt);
      this.render();

      this.animFrameId = requestAnimationFrame(loop);
    };
    this.animFrameId = requestAnimationFrame(loop);
  }

  update(dt) {
    if (this.ghostTour.active) {
      this.updateGhostTour(dt);
    } else {
      this.handleMovement(dt);
    }
    this.updateNpcs();
    this.findNearestInteraction();
    this.updateCamera();
  }

  handleMovement(dt) {
    let dx = 0;
    let dy = 0;

    if (this.keys['w'] || this.keys['arrowup']) { dy -= 1; this.player.direction = 3; }
    if (this.keys['s'] || this.keys['arrowdown']) { dy += 1; this.player.direction = 0; }
    if (this.keys['a'] || this.keys['arrowleft']) { dx -= 1; this.player.direction = 1; }
    if (this.keys['d'] || this.keys['arrowright']) { dx += 1; this.player.direction = 2; }

    if (dx !== 0 || dy !== 0) {
      this.player.isMoving = true;
      this.player.stepTick += dt * 8;

      if (Math.floor(this.player.stepTick) % 4 === 0 && Math.random() < 0.25) {
        window.soundEngine.playFootstep();
      }

      if (dx !== 0 && dy !== 0) {
        dx *= 0.7071;
        dy *= 0.7071;
      }

      const moveDist = this.player.speed * this.tileSize * dt;
      const nextPixelX = this.player.pixelX + dx * moveDist;
      const nextPixelY = this.player.pixelY + dy * moveDist;

      if (!this.checkCollision(nextPixelX, this.player.pixelY)) {
        this.player.pixelX = nextPixelX;
      }
      if (!this.checkCollision(this.player.pixelX, nextPixelY)) {
        this.player.pixelY = nextPixelY;
      }

      this.player.x = Math.round(this.player.pixelX / this.tileSize);
      this.player.y = Math.round(this.player.pixelY / this.tileSize);
    } else {
      this.player.isMoving = false;
    }
  }

  checkCollision(pixelX, pixelY) {
    const tileX = Math.floor((pixelX + this.tileSize / 2) / this.tileSize);
    const tileY = Math.floor((pixelY + this.tileSize * 0.8) / this.tileSize);

    if (this.mode === 'OPEN_WORLD') {
      if (tileX < 1 || tileX >= this.worldWidth - 1 || tileY < 1 || tileY >= this.worldHeight - 1) return true;
      if (this.worldTiles[tileY] && this.worldTiles[tileY][tileX] === 'tile_water') return true;
      for (const b of this.worldBuildings) {
        if (tileX >= b.x && tileX <= b.x + 4 && tileY >= b.y && tileY <= b.y + 3) {
          // Door mat entrance remains walkable
          if (tileX === b.x + 2 && tileY === b.y + 3) return false;
          return true;
        }
      }
    } else if (this.mode === 'APARTMENT_VIEW') {
      if (tileX < 1 || tileX > 44 || tileY < 1 || tileY > 30) return true;
      for (const obj of this.interactiveObjects) {
        if (obj.solidCollision && tileX === obj.x && tileY === obj.y) return true;
      }
    }
    return false;
  }

  updateNpcs() {
    if (this.mode !== 'OPEN_WORLD') return;
    this.npcs.forEach(npc => {
      if (Math.random() < 0.015) {
        npc.x = Math.max(4, Math.min(this.worldWidth - 4, npc.x + (Math.random() > 0.5 ? 1 : -1)));
        npc.y = Math.max(4, Math.min(this.worldHeight - 4, npc.y + (Math.random() > 0.5 ? 1 : -1)));
      }
    });
  }

  findNearestInteraction() {
    if (this.ghostTour.active) {
      this.updatePromptUI(null);
      return;
    }

    let nearest = null;
    let minDistance = 2.4;
    const pX = this.player.pixelX / this.tileSize;
    const pY = this.player.pixelY / this.tileSize;

    if (this.mode === 'OPEN_WORLD') {
      // Check Central Arena Pillar (29, 25)
      if (Math.hypot(pX - 29, pY - 25) < 2.5) {
        nearest = {
          type: 'OPEN_ARENA',
          prompt: '[E] Open Competition Arena, Duels & Bounties'
        };
      }

      // Check Developer Apartment Doors
      for (const b of this.worldBuildings) {
        const doorX = b.x + 2;
        const doorY = b.y + 3.5;
        const dist = Math.hypot(pX - doorX, pY - doorY);
        if (dist < minDistance) {
          minDistance = dist;
          const isPrivate = b.privacy === 'PRIVATE_WITH_GHOST_TOUR' && b.id !== 'player';
          nearest = {
            type: 'ENTER_BUILDING',
            target: b,
            isPrivate: isPrivate,
            prompt: isPrivate
              ? `[E] Launch 60s Ghost Tour (${b.name}) • [K] Knock for Help`
              : `[E] Enter ${b.name}'s Home • [K] Knock for Mentor Help`
          };
        }
      }
    } else if (this.mode === 'APARTMENT_VIEW') {
      if (Math.hypot(pX - 1, pY - 7) < 2.2) {
        nearest = { type: 'EXIT_APARTMENT', prompt: '[E] Exit to DevCity Streets' };
      }

      for (const obj of this.interactiveObjects) {
        const dist = Math.hypot(pX - obj.x, pY - obj.y);
        if (dist < minDistance) {
          minDistance = dist;
          nearest = {
            type: obj.type,
            target: obj,
            prompt: obj.interactionPrompt || `[E] Inspect ${obj.name}`
          };
        }
      }
    }

    this.nearestInteraction = nearest;
    this.updatePromptUI(nearest);
  }

  updatePromptUI(nearest) {
    const promptContainer = document.getElementById('interaction-prompt');
    const promptText = document.getElementById('prompt-action-text');
    if (nearest && promptContainer && promptText) {
      promptText.textContent = nearest.prompt;
      promptContainer.classList.add('active');
    } else if (promptContainer) {
      promptContainer.classList.remove('active');
    }
  }

  triggerInteraction() {
    if (!this.nearestInteraction) return;
    window.soundEngine.playInteract();

    const item = this.nearestInteraction;
    if (item.type === 'OPEN_ARENA') {
      window.openCommunityArena('duels');
    } else if (item.type === 'ENTER_BUILDING') {
      if (item.isPrivate) {
        this.startGhostTour(item.target.id);
      } else {
        this.enterApartment(item.target.id);
      }
    } else if (item.type === 'EXIT_APARTMENT') {
      this.exitApartment();
    } else if (item.type === 'PROJECT_PEDESTAL') {
      window.openProjectDossier(item.target);
    } else if (item.type === 'TROPHY_PEDESTAL') {
      window.openTrophyModal(item.target);
    } else if (item.type === 'TERMINAL_CONSOLE') {
      window.openTerminalModal(item.target);
    }
  }

  triggerKnockInteraction() {
    if (this.mode === 'OPEN_WORLD' && this.nearestInteraction && this.nearestInteraction.type === 'ENTER_BUILDING') {
      const targetDev = this.nearestInteraction.target;
      window.openKnockOnDoorModal(targetDev);
    }
  }

  triggerEmote() {
    window.soundEngine.playChime();
    this.player.emoting = 40;
    window.showToast(`✨ ${this.player.name} waved to DevCity!`);
  }

  enterApartment(developerId, asGhost = false) {
    window.soundEngine.playDoor();
    window.loadApartmentData(developerId, (apartmentData, devData) => {
      this.mode = 'APARTMENT_VIEW';
      this.activeApartment = apartmentData;
      this.activeApartmentDeveloper = devData;
      this.player.isGhost = asGhost;

      this.player.pixelX = 3 * this.tileSize;
      this.player.pixelY = 7 * this.tileSize;
      this.player.direction = 2;

      this.interactiveObjects = [];
      if (apartmentData && apartmentData.rooms) {
        apartmentData.rooms.forEach(room => {
          if (room.children) {
            room.children.forEach(child => this.interactiveObjects.push(child));
          }
        });
      }

      const locText = `${devData.displayName}'s ${devData.level} (${devData.districtName || 'DevCity'})`;
      document.getElementById('hud-location-text').textContent = asGhost ? `👻 GHOST TOUR: ${locText}` : locText;
      if (!asGhost) {
        window.showToast(`Entered ${devData.displayName}'s Skill-Shaped Home`);
      }
    });
  }

  exitApartment() {
    window.soundEngine.playDoor();
    this.stopGhostTour(false);
    this.mode = 'OPEN_WORLD';
    this.player.isGhost = false;
    this.activeApartment = null;
    this.activeApartmentDeveloper = null;
    this.interactiveObjects = [];

    this.player.pixelX = 29 * this.tileSize;
    this.player.pixelY = 22 * this.tileSize;
    this.player.direction = 0;

    document.getElementById('hud-location-text').textContent = 'DevCity Central Crossroads';
    window.showToast('Returned to DevCity Neighborhoods');
  }

  // 60-Second Guided Ghost Tour
  async startGhostTour(developerId) {
    try {
      const res = await fetch(`/api/homes/${developerId}/tour`);
      const steps = await res.json();
      if (!steps || steps.length === 0) {
        window.showToast('No tour stops available.');
        return;
      }

      this.enterApartment(developerId, true);
      this.ghostTour = {
        active: true,
        steps: steps,
        currentIndex: 0,
        stepElapsed: 0,
        totalElapsed: 0,
        maxDuration: 60
      };
      window.renderGhostTourBanner(this.ghostTour);
      window.showToast('👻 60-Second Guided Ghost Tour Started!');
    } catch (err) {
      console.error('Ghost tour error:', err);
    }
  }

  updateGhostTour(dt) {
    const tour = this.ghostTour;
    const step = tour.steps[tour.currentIndex];
    if (!step) {
      this.stopGhostTour();
      return;
    }

    tour.stepElapsed += dt;
    tour.totalElapsed += dt;

    // Smoothly auto-walk Ghost avatar toward current tour waypoint
    const targetPx = step.targetX * this.tileSize;
    const targetPy = step.targetY * this.tileSize;
    const dx = targetPx - this.player.pixelX;
    const dy = targetPy - this.player.pixelY;
    const dist = Math.hypot(dx, dy);

    if (dist > 4) {
      this.player.isMoving = true;
      this.player.stepTick += dt * 7;
      const move = Math.min(dist, 5.5 * this.tileSize * dt);
      this.player.pixelX += (dx / dist) * move;
      this.player.pixelY += (dy / dist) * move;
      this.player.direction = Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? 2 : 1) : (dy > 0 ? 0 : 3);
    } else {
      this.player.isMoving = false;
    }

    if (tour.stepElapsed >= step.durationSeconds) {
      this.nextGhostTourStep();
    } else if (tour.totalElapsed >= tour.maxDuration) {
      this.stopGhostTour();
    }

    window.renderGhostTourBanner(tour);
  }

  nextGhostTourStep() {
    if (!this.ghostTour.active) return;
    if (this.ghostTour.currentIndex + 1 < this.ghostTour.steps.length) {
      this.ghostTour.currentIndex++;
      this.ghostTour.stepElapsed = 0;
      window.soundEngine.playChime();
      window.renderGhostTourBanner(this.ghostTour);
    } else {
      this.stopGhostTour();
    }
  }

  stopGhostTour(showMsg = true) {
    this.ghostTour.active = false;
    this.player.isGhost = false;
    const banner = document.getElementById('ghost-tour-banner');
    if (banner) banner.classList.remove('active');
    if (showMsg) window.showToast('👻 60-Second Ghost Tour Complete!');
  }

  updateCamera() {
    const targetCamX = this.player.pixelX - this.canvas.width / 2;
    const targetCamY = this.player.pixelY - this.canvas.height / 2;
    this.camera.x += (targetCamX - this.camera.x) * 0.15;
    this.camera.y += (targetCamY - this.camera.y) * 0.15;
  }

  render() {
    this.ctx.clearRect(0, 0, this.canvas.width, this.canvas.height);
    this.ctx.save();
    this.ctx.translate(-Math.round(this.camera.x), -Math.round(this.camera.y));

    if (this.mode === 'OPEN_WORLD') {
      this.renderOpenWorld();
    } else if (this.mode === 'APARTMENT_VIEW') {
      this.renderApartmentInterior();
    }

    this.renderPlayer();
    this.ctx.restore();
  }

  renderOpenWorld() {
    const ts = this.tileSize;
    const startCol = Math.max(0, Math.floor(this.camera.x / ts));
    const endCol = Math.min(this.worldWidth, Math.ceil((this.camera.x + this.canvas.width) / ts));
    const startRow = Math.max(0, Math.floor(this.camera.y / ts));
    const endRow = Math.min(this.worldHeight, Math.ceil((this.camera.y + this.canvas.height) / ts));

    for (let y = startRow; y < endRow; y++) {
      for (let x = startCol; x < endCol; x++) {
        const sprite = window.spriteSheet.get(this.worldTiles[y][x], this.globalTick);
        this.ctx.drawImage(sprite, x * ts, y * ts, ts, ts);
      }
    }

    // Neighborhood Street Banners
    for (const d of this.districts) {
      this.ctx.fillStyle = 'rgba(15, 23, 42, 0.9)';
      this.ctx.strokeStyle = d.color || '#38bdf8';
      this.ctx.lineWidth = 2;
      const sx = d.x * ts;
      const sy = (d.y - 3) * ts;
      this.ctx.fillRect(sx - 40, sy, 220, 22);
      this.ctx.strokeRect(sx - 40, sy, 220, 22);

      this.ctx.font = '8px "Press Start 2P", monospace';
      this.ctx.fillStyle = d.color || '#38bdf8';
      this.ctx.textAlign = 'center';
      this.ctx.fillText(`📍 ${d.name.toUpperCase()}`, sx + 70, sy + 14);
    }

    // Central Competition Arena Pillar (29, 25)
    const arenaSprite = window.spriteSheet.get('arena_pillar', 0);
    this.ctx.drawImage(arenaSprite, 28.5 * ts, 24.5 * ts, ts * 1.5, ts * 1.5);
    this.ctx.font = '8px "Press Start 2P", monospace';
    this.ctx.fillStyle = '#fbbf24';
    this.ctx.textAlign = 'center';
    this.ctx.fillText('⚔️ DUEL & BOUNTY ARENA', 29.2 * ts, 24.2 * ts);

    // Decorative Trees
    const trees = [[4, 10], [18, 12], [38, 12], [54, 12], [4, 30], [36, 30], [54, 30]];
    for (const [tx, ty] of trees) {
      this.ctx.drawImage(window.spriteSheet.get('tile_tree', 0), tx * ts, ty * ts, ts * 1.5, ts * 2);
    }

    // Developer Apartments
    for (const b of this.worldBuildings) {
      this.renderBuilding(b);
    }

    // NPCs
    for (const npc of this.npcs) {
      const npcSprite = window.spriteSheet.get(`char_${npc.sprite || 'avatar_yellow'}`, (this.globalTick % 12 > 6 ? 4 : 0));
      this.ctx.drawImage(npcSprite, npc.x * ts, npc.y * ts, ts, ts);

      this.ctx.font = '7px "Press Start 2P", monospace';
      this.ctx.fillStyle = '#f8fafc';
      this.ctx.textAlign = 'center';
      this.ctx.fillText(npc.name, npc.x * ts + ts / 2, npc.y * ts - 8);

      if (npc.speech && Math.hypot(this.player.pixelX - npc.x * ts, this.player.pixelY - npc.y * ts) < ts * 4.5) {
        this.renderSpeechBubble(npc.speech, npc.x * ts + ts / 2, npc.y * ts - 20);
      }
    }
  }

  renderBuilding(b) {
    const ts = this.tileSize;
    const bx = b.x * ts;
    const by = b.y * ts;
    const bw = 5 * ts;
    const bh = 4 * ts;

    this.ctx.fillStyle = 'rgba(0, 0, 0, 0.45)';
    this.ctx.fillRect(bx + 4, by + bh - 4, bw, 8);

    // District-colored facade
    let wallColor = '#1e293b';
    if (b.id === 'player') wallColor = '#1e3a8a';
    else if (b.district === 'AI_STREET') wallColor = '#064e3b';
    else if (b.district === 'CP_STREET') wallColor = '#164e63';
    else if (b.district === 'SECURITY_ALLEY') wallColor = '#7f1d1d';
    else if (b.district === 'WEB_STREET') wallColor = '#581c87';
    else if (b.district === 'SYSTEMS_AVE') wallColor = '#78350f';

    this.ctx.fillStyle = wallColor;
    this.ctx.fillRect(bx, by, bw, bh);

    this.ctx.fillStyle = b.privacy === 'PRIVATE_WITH_GHOST_TOUR' ? '#ef4444' : '#38bdf8';
    this.ctx.fillRect(bx, by, bw, 6);

    // Windows
    this.ctx.fillStyle = '#fef08a';
    this.ctx.fillRect(bx + 12, by + 18, 22, 22);
    this.ctx.fillRect(bx + bw - 34, by + 18, 22, 22);

    // Door
    this.ctx.fillStyle = b.privacy === 'PRIVATE_WITH_GHOST_TOUR' ? '#475569' : '#92400e';
    this.ctx.fillRect(bx + 2 * ts, by + 2 * ts + 10, ts, ts * 1.5);
    this.ctx.fillStyle = '#fbbf24';
    this.ctx.fillRect(bx + 2 * ts + 4, by + 2 * ts + 24, 4, 4);

    // Welcome mat
    this.ctx.fillStyle = b.privacy === 'PRIVATE_WITH_GHOST_TOUR' ? '#dc2626' : '#059669';
    this.ctx.fillRect(bx + 2 * ts - 4, by + bh - 4, ts + 8, 6);

    // Signboard
    this.ctx.fillStyle = 'rgba(15, 23, 42, 0.92)';
    this.ctx.strokeStyle = '#38bdf8';
    this.ctx.lineWidth = 1;
    this.ctx.fillRect(bx - 4, by - 20, bw + 8, 16);
    this.ctx.strokeRect(bx - 4, by - 20, bw + 8, 16);

    this.ctx.font = '7px "Press Start 2P", monospace';
    this.ctx.fillStyle = '#f8fafc';
    this.ctx.textAlign = 'center';
    const lockTag = b.privacy === 'PRIVATE_WITH_GHOST_TOUR' ? '🔒 ' : '';
    this.ctx.fillText(lockTag + b.name, bx + bw / 2, by - 9);

    this.ctx.font = '6px "Press Start 2P", monospace';
    this.ctx.fillStyle = '#fbbf24';
    this.ctx.fillText(`★ ${b.level.toUpperCase()} • REP ${b.reputation || 0} ★`, bx + bw / 2, by + 12);
  }

  renderApartmentInterior() {
    const ts = this.tileSize;
    if (!this.activeApartment) return;

    if (this.activeApartment.rooms) {
      for (const room of this.activeApartment.rooms) {
        const rx = room.x * ts;
        const ry = room.y * ts;

        for (let y = 0; y < room.height; y++) {
          for (let x = 0; x < room.width; x++) {
            const floorSprite = window.spriteSheet.get(room.floorTexture, 0);
            this.ctx.drawImage(floorSprite, rx + x * ts, ry + y * ts, ts, ts);
          }
        }

        for (let x = 0; x < room.width; x++) {
          const wallSprite = window.spriteSheet.get(room.wallTexture, 0);
          this.ctx.drawImage(wallSprite, rx + x * ts, ry, ts, ts);
        }

        this.ctx.font = '8px "Press Start 2P", monospace';
        this.ctx.fillStyle = room.themeColor || '#38bdf8';
        this.ctx.textAlign = 'left';
        this.ctx.fillText(`[ ${room.name.toUpperCase()} ]`, rx + 14, ry + 22);

        if (room.children) {
          for (const item of room.children) {
            const itemSprite = window.spriteSheet.get(item.spriteKey, this.globalTick);
            this.ctx.drawImage(itemSprite, item.x * ts, item.y * ts, ts * 1.2, ts * 1.2);

            if (item.type === 'PROJECT_PEDESTAL' || item.type === 'TROPHY_PEDESTAL' || item.type === 'TERMINAL_CONSOLE') {
              this.ctx.font = '6px "Press Start 2P", monospace';
              this.ctx.fillStyle = '#f8fafc';
              this.ctx.textAlign = 'center';
              this.ctx.fillText(item.name, item.x * ts + ts * 0.6, item.y * ts - 6);
            }
          }
        }
      }
    }

    // Exit Door
    this.ctx.drawImage(window.spriteSheet.get('tile_sidewalk', 0), 1 * ts, 7 * ts, ts, ts);
    this.ctx.font = '7px "Press Start 2P", monospace';
    this.ctx.fillStyle = '#fbbf24';
    this.ctx.textAlign = 'center';
    this.ctx.fillText('DOOR TO CITY', 2 * ts, 6.5 * ts);
  }

  renderPlayer() {
    const ts = this.tileSize;
    const walkFrame = this.player.isMoving ? (Math.floor(this.player.stepTick) % 2) * 4 : 0;
    const variant = this.player.direction + walkFrame;

    this.ctx.save();
    if (this.player.isGhost) {
      this.ctx.globalAlpha = 0.65;
    }

    this.ctx.fillStyle = 'rgba(0, 0, 0, 0.35)';
    this.ctx.beginPath();
    this.ctx.ellipse(this.player.pixelX + ts / 2, this.player.pixelY + ts - 2, ts * 0.35, ts * 0.18, 0, 0, Math.PI * 2);
    this.ctx.fill();

    const playerSprite = window.spriteSheet.get(`char_${this.player.avatar}`, variant);
    this.ctx.drawImage(playerSprite, this.player.pixelX, this.player.pixelY, ts, ts);

    this.ctx.font = '8px "Press Start 2P", monospace';
    this.ctx.fillStyle = this.player.isGhost ? '#7dd3fc' : '#f8fafc';
    this.ctx.textAlign = 'center';
    const tag = this.player.isGhost ? '👻 GHOST VISITOR' : this.player.name;
    this.ctx.fillText(tag, this.player.pixelX + ts / 2, this.player.pixelY - 8);

    if (this.player.emoting > 0) {
      this.player.emoting--;
      this.ctx.font = '14px monospace';
      this.ctx.fillText('✨', this.player.pixelX + ts / 2, this.player.pixelY - 22);
    }

    this.ctx.restore();
  }

  renderSpeechBubble(text, x, y) {
    this.ctx.font = '12px "VT323", monospace';
    const textWidth = this.ctx.measureText(text).width;
    const padding = 8;
    const bx = x - textWidth / 2 - padding;
    const by = y - 18;
    const bw = textWidth + padding * 2;

    this.ctx.fillStyle = 'rgba(15, 23, 42, 0.95)';
    this.ctx.strokeStyle = '#38bdf8';
    this.ctx.lineWidth = 1;
    this.ctx.fillRect(bx, by, bw, 18);
    this.ctx.strokeRect(bx, by, bw, 18);

    this.ctx.fillStyle = '#f8fafc';
    this.ctx.textAlign = 'center';
    this.ctx.fillText(text, x, y - 5);
  }
}

window.PixelWorldEngine = PixelWorldEngine;
