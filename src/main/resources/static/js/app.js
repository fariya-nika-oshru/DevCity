/**
 * DevCity Interactive Controller
 * Connects City View -> Neighborhood View -> Apartment View (Dynamic 1..N Rooms) -> Room View ->
 * Organized Section-Wise Project Box, Demo Box, Owner's Notes, Visual Works, Resident Profile &
 * CV + GitHub Auto-Onboarding Workflow.
 */

let engine = null;
let allNeighborhoods = [];
let allDevelopers = [];
let communityHub = { arenas: [], duels: [], events: [], bounties: [] };
let currentUser = null;

const ROOM_OPTIONS = [
  { value: 'LAB', label: '🤖 ML Lab (Machine Learning / AI)' },
  { value: 'RESEARCH_STUDY', label: '🔬 Research Study (Papers / Academic Research)' },
  { value: 'STUDIO', label: '🎨 Artistic Studio (Front-end / Web UI)' },
  { value: 'SERVER_ROOM', label: '🖥️ Server & Database Room (Back-end / APIs / DB)' },
  { value: 'CREATIVE_ROOM', label: '🖼️ Creative Design Room (UI/UX / Graphics / Posters)' },
  { value: 'HARDWARE_BENCH', label: '🦾 Hardware & Robotics Bench (IoT / Embedded / ESP32)' },
  { value: 'DOJO', label: '⚡ Algorithm Dojo (DSA / Competitive Programming)' },
  { value: 'GARAGE', label: '☁️ DevOps & Cloud Garage (Docker / K8s / CI-CD)' },
  { value: 'VAULT', label: '🛡️ Security Vault (Cybersecurity / CTF / Crypto)' },
  { value: 'MOBILE_LOUNGE', label: '📱 Mobile Device Lounge (Android / iOS / Flutter)' },
  { value: 'GAME_WORKSHOP', label: '🎮 Game Engine Workshop (Shaders / Unity / WebGL)' },
  { value: 'COMMONS', label: '🌐 Open Source Commons (Libraries / Tooling)' }
];

document.addEventListener('DOMContentLoaded', async () => {
  const canvas = document.getElementById('world-canvas');
  engine = new IsometricCityEngine(canvas);
  engine.start();

  await refreshCityData();
  restoreSession();
  engine.resetCamera();
  renderCityInspector();
  updateBreadcrumbs();
});

async function refreshCityData() {
  try {
    const [nRes, dRes, hRes] = await Promise.all([
      fetch('/api/neighborhoods'),
      fetch('/api/developers'),
      fetch('/api/community/hub')
    ]);
    allNeighborhoods = await nRes.json();
    allDevelopers = await dRes.json();
    communityHub = await hRes.json();
    engine.neighborhoods = allNeighborhoods;
    engine.arenaSpots = communityHub.arenas || [];

    if (engine.selectedNeighborhood) {
      engine.selectedNeighborhood = allNeighborhoods.find(n => n.id === engine.selectedNeighborhood.id) || engine.selectedNeighborhood;
    }
    if (engine.selectedArena) {
      engine.selectedArena = (communityHub.arenas || []).find(a => a.id === engine.selectedArena.id) || engine.selectedArena;
    }
    if (currentUser) {
      currentUser = allDevelopers.find(d => d.id === currentUser.id) || currentUser;
      updateAuthHud();
    }
  } catch (err) {
    console.error('Failed to load city data:', err);
    showToast('Error loading city data');
  }
}

function restoreSession() {
  const savedId = localStorage.getItem('devcity_user_id');
  if (savedId) {
    currentUser = allDevelopers.find(d => d.id === savedId) || null;
  }
  updateAuthHud();
}

function setLoggedInUser(dev) {
  currentUser = dev;
  if (dev) {
    localStorage.setItem('devcity_user_id', dev.id);
  } else {
    localStorage.removeItem('devcity_user_id');
  }
  updateAuthHud();
}

function updateAuthHud() {
  const badge = document.getElementById('auth-user-badge');
  const myAptBtn = document.getElementById('btn-my-apt');
  const loginBtn = document.getElementById('btn-login');
  const logoutBtn = document.getElementById('btn-logout');

  if (currentUser) {
    badge.textContent = `👤 ${currentUser.displayName}`;
    myAptBtn.style.display = 'inline-flex';
    logoutBtn.style.display = 'inline-flex';
    loginBtn.textContent = '🔄 Switch User';
  } else {
    badge.textContent = '👤 Explorer Mode';
    myAptBtn.style.display = 'none';
    logoutBtn.style.display = 'none';
    loginBtn.textContent = '🔑 Login';
  }
}

window.logoutResident = function() {
  setLoggedInUser(null);
  showToast('Logged out! You are now browsing in Explorer mode.');
};

window.goToMyApartment = function() {
  if (!currentUser) {
    openLoginModal();
    return;
  }
  enterApartmentView(currentUser.id);
};

window.toggleInspector = function() {
  const panel = document.getElementById('side-inspector');
  const btn = document.getElementById('btn-toggle-inspector');
  const collapsed = panel.classList.toggle('collapsed');
  if (btn) btn.textContent = collapsed ? '📋 Show Panel' : '📋 Hide Panel';
  engine.resetCamera();
};

// ==========================================
// CANVAS INTERACTION HANDLERS
// ==========================================
window.updateCanvasTooltip = function(payload, mx, my) {
  const tip = document.getElementById('canvas-tooltip');
  if (!payload) {
    tip.style.display = 'none';
    return;
  }
  tip.style.display = 'block';
  tip.style.left = Math.min(window.innerWidth - 300, mx + 14) + 'px';
  tip.style.top = Math.min(window.innerHeight - 90, my + 14) + 'px';
  tip.innerHTML = `
    <div style="font-weight:700;color:${payload.color || '#38bdf8'};margin-bottom:2px;">${escapeHtml(payload.title)}</div>
    <div style="color:#cbd5e1;font-size:11px;">${escapeHtml(payload.subtitle || '')}</div>
  `;
};

window.onCanvasObjectClick = function(payload) {
  if (!payload) return;
  window.soundEngine.playInteract();

  if (payload.kind === 'NEIGHBORHOOD') {
    enterNeighborhoodView(payload.id);
  } else if (payload.kind === 'ARENA_SPOT') {
    enterArenaView(payload.data);
  } else if (payload.kind === 'EXIT_ARENA') {
    goToCityView();
  } else if (payload.kind === 'ARENA_WATCH' || payload.kind === 'ARENA_JOIN') {
    openArenaPrimaryCompetition(payload.data);
  } else if (payload.kind === 'ARENA_CHEER') {
    cheerArenaFromCanvas(payload.data);
  } else if (payload.kind === 'APARTMENT') {
    enterApartmentView(payload.id);
  } else if (payload.kind === 'ROOM') {
    enterRoomView(payload.data);
  } else if (payload.kind === 'EXIT_ROOM') {
    navigateBack();
  } else if (payload.kind === 'RESIDENT_PROFILE') {
    openResidentProfileModal(payload.data ? payload.data.id : engine.selectedResident.id);
  } else if (payload.kind === 'PROJECT_BOX') {
    openProjectBoxModal(payload.data);
  } else if (payload.kind === 'DEMO_BOX') {
    openDemoBoxModal(payload.data);
  } else if (payload.kind === 'OWNER_NOTES') {
    openOwnerNotesModal(payload.data);
  } else if (payload.kind === 'VISUAL_WORK') {
    openVisualWorkModal(payload.data);
  }
};

// ==========================================
// 4-LEVEL CAMERA & NAVIGATION TRANSITIONS
// ==========================================
window.goToCityView = function() {
  engine.viewMode = 'CITY_VIEW';
  engine.selectedNeighborhood = null;
  engine.selectedApartment = null;
  engine.selectedResident = null;
  engine.selectedRoom = null;
  engine.selectedArena = null;
  engine.resetCamera();
  renderCityInspector();
  updateBreadcrumbs();
};

window.enterArenaView = async function(spotOrId) {
  await refreshCityData();
  const spot = typeof spotOrId === 'string'
    ? (communityHub.arenas || []).find(a => a.id === spotOrId)
    : spotOrId;
  if (!spot) return;

  engine.selectedArena = spot;
  engine.selectedNeighborhood = null;
  engine.selectedApartment = null;
  engine.selectedResident = null;
  engine.selectedRoom = null;
  engine.viewMode = 'ARENA_VIEW';
  engine.resetCamera();
  window.soundEngine.playChime();

  renderArenaInspector(spot);
  updateBreadcrumbs();
};

window.enterNeighborhoodView = async function(districtId) {
  const res = await fetch(`/api/neighborhoods/${districtId}`);
  const detail = await res.json();
  engine.selectedNeighborhood = detail;
  engine.selectedApartment = null;
  engine.selectedResident = null;
  engine.selectedRoom = null;
  engine.viewMode = 'NEIGHBORHOOD_VIEW';
  engine.resetCamera();
  window.soundEngine.playDoor();

  renderNeighborhoodInspector(detail);
  updateBreadcrumbs();
};

window.enterApartmentView = async function(residentId) {
  const [homeRes, devRes] = await Promise.all([
    fetch(`/api/homes/${residentId}`),
    fetch(`/api/developers/${residentId}`)
  ]);
  const home = await homeRes.json();
  const resident = await devRes.json();

  if (!engine.selectedNeighborhood) {
    engine.selectedNeighborhood = allNeighborhoods.find(n => n.id === resident.district) || null;
  }
  engine.selectedApartment = home;
  engine.selectedResident = resident;
  engine.selectedRoom = null;
  engine.activeFloorIndex = 0;
  engine.viewMode = 'APARTMENT_VIEW';
  engine.resetCamera();
  window.soundEngine.playDoor();

  renderApartmentInspector(home, resident);
  updateBreadcrumbs();
};

window.enterRoomView = function(room) {
  engine.selectedRoom = room;
  engine.activeShelfIndex = 0;
  engine.viewMode = 'ROOM_VIEW';
  engine.resetCamera();
  window.soundEngine.playChime();

  renderRoomInspector(room);
  updateBreadcrumbs();
};

window.navigateBack = function() {
  if (engine.viewMode === 'ROOM_VIEW') {
    engine.selectedRoom = null;
    engine.viewMode = 'APARTMENT_VIEW';
    engine.resetCamera();
    renderApartmentInspector(engine.selectedApartment, engine.selectedResident);
  } else if (engine.viewMode === 'APARTMENT_VIEW') {
    engine.selectedApartment = null;
    engine.selectedResident = null;
    engine.viewMode = 'NEIGHBORHOOD_VIEW';
    engine.resetCamera();
    renderNeighborhoodInspector(engine.selectedNeighborhood);
  } else if (engine.viewMode === 'NEIGHBORHOOD_VIEW' || engine.viewMode === 'ARENA_VIEW') {
    goToCityView();
  }
  updateBreadcrumbs();
};

function updateBreadcrumbs() {
  const bar = document.getElementById('breadcrumb-bar');
  const backBtn = document.getElementById('btn-back');
  backBtn.style.display = engine.viewMode === 'CITY_VIEW' ? 'none' : 'inline-flex';

  const parts = [];
  if (engine.viewMode === 'CITY_VIEW') {
    parts.push(`<span class="crumb-current">🏙️ City View (13 Neighborhoods & 4 Arenas)</span>`);
  } else {
    parts.push(`<button class="crumb-btn" onclick="goToCityView()">🏙️ City</button>`);
  }

  if (engine.viewMode === 'ARENA_VIEW' && engine.selectedArena) {
    parts.push(`<span>›</span><span class="crumb-current">${engine.selectedArena.icon} ${escapeHtml(engine.selectedArena.name)}</span>`);
  }

  if (engine.selectedNeighborhood) {
    if (engine.viewMode === 'NEIGHBORHOOD_VIEW') {
      parts.push(`<span>›</span><span class="crumb-current">${engine.selectedNeighborhood.icon} ${escapeHtml(engine.selectedNeighborhood.name)}</span>`);
    } else {
      parts.push(`<span>›</span><button class="crumb-btn" onclick="enterNeighborhoodView('${engine.selectedNeighborhood.id}')">${engine.selectedNeighborhood.icon} ${escapeHtml(engine.selectedNeighborhood.name)}</button>`);
    }
  }

  if (engine.selectedResident) {
    if (engine.viewMode === 'APARTMENT_VIEW') {
      parts.push(`<span>›</span><span class="crumb-current">🏢 ${escapeHtml(engine.selectedResident.displayName)}'s Apartment</span>`);
    } else {
      parts.push(`<span>›</span><button class="crumb-btn" onclick="enterApartmentView('${engine.selectedResident.id}')">🏢 ${escapeHtml(engine.selectedResident.displayName)}</button>`);
    }
  }

  if (engine.selectedRoom && engine.viewMode === 'ROOM_VIEW') {
    parts.push(`<span>›</span><span class="crumb-current">${engine.selectedRoom.roomIcon || '🚪'} ${escapeHtml(engine.selectedRoom.name)}</span>`);
  }

  bar.innerHTML = parts.join(' ');
}

// ==========================================
// SIDE INSPECTOR RENDERERS
// ==========================================
function renderCityInspector() {
  document.getElementById('inspector-title').textContent = `City Neighborhoods (${allNeighborhoods.length})`;
  const totalRes = allNeighborhoods.reduce((acc, n) => acc + n.residentCount, 0);
  document.getElementById('inspector-badge').textContent = `${totalRes} Residents`;

  const body = document.getElementById('inspector-body');
  const featuredIds = ['fariya_oshru', 'maya_ai', 'lucas_design', 'nadia_backend', 'rohan_cp', 'elena_sec'];
  const featuredDevs = featuredIds.map(id => allDevelopers.find(d => d.id === id)).filter(Boolean);

  body.innerHTML = `
    <div class="card" style="border-color:#f59e0b;background:rgba(30,41,59,0.8);">
      <div style="font-size:12px;font-weight:700;color:#fde68a;margin-bottom:6px;">⚔️ City Competition Arenas (Click Spots Between Districts)</div>
      <div style="display:grid;grid-template-columns:1fr 1fr;gap:6px;">
        ${(communityHub.arenas || []).map(a => `
          <button class="hud-btn" style="padding:6px 8px;font-size:11px;border-color:${a.color};justify-content:flex-start;" onclick="enterArenaView('${a.id}')">
            ${a.icon} ${escapeHtml(a.name)}
          </button>
        `).join('')}
      </div>
    </div>

    <div class="card" style="border-color:#fbbf24;background:rgba(30,41,59,0.75);">
      <div style="font-size:12px;font-weight:700;color:#fde68a;margin-bottom:6px;">⭐ Featured Resident Apartments (2 to 7 Rooms)</div>
      <div style="display:flex;flex-wrap:wrap;gap:6px;">
        ${featuredDevs.map(d => `
          <button class="hud-btn" style="padding:5px 8px;font-size:11px;" onclick="enterApartmentView('${d.id}')">
            👤 ${escapeHtml(d.displayName)}
          </button>
        `).join('')}
      </div>
    </div>

    <div style="font-size:12px;color:#94a3b8;margin-top:2px;">
      Click any neighborhood block in the pixel city or pick one below:
    </div>
    ${allNeighborhoods.map(n => `
      <div class="card clickable" onclick="enterNeighborhoodView('${n.id}')" style="border-left:4px solid ${n.color};">
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <strong style="font-size:13px;">${n.icon} ${escapeHtml(n.name)}</strong>
          <span class="pill" style="margin:0;color:${n.residentCount > 0 ? '#4ade80' : '#94a3b8'};">
            ${n.residentCount} ${n.residentCount === 1 ? 'Resident' : 'Residents'}
          </span>
        </div>
        <div style="font-size:11px;color:#94a3b8;margin-top:4px;">${escapeHtml(n.description)}</div>
      </div>
    `).join('')}
  `;
}

function renderNeighborhoodInspector(n) {
  document.getElementById('inspector-title').textContent = `${n.icon} ${n.name}`;
  document.getElementById('inspector-badge').textContent = `${n.residentCount} Resident(s)`;

  const body = document.getElementById('inspector-body');
  const residents = n.residents || [];

  body.innerHTML = `
    <div style="font-size:12px;color:#94a3b8;">
      ${escapeHtml(n.description)}. Click any resident building to enter their skill-shaped apartment:
    </div>
    ${residents.map(r => `
      <div class="card clickable" onclick="enterApartmentView('${r.id}')" style="border-left:4px solid ${n.color};">
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:4px;">
          <strong style="font-size:14px;color:#f8fafc;">🏢 ${escapeHtml(r.name)}</strong>
          <span class="pill" style="margin:0;">${r.roomCount} Rooms</span>
        </div>
        <div style="font-size:12px;color:#38bdf8;margin-bottom:4px;">${escapeHtml(r.role)} • ${r.projectCount} Projects</div>
        <div style="font-size:11px;color:#94a3b8;margin-bottom:8px;">${escapeHtml(r.bio)}</div>
        <div>${(r.rooms || []).map(rm => `<span class="pill">${escapeHtml(rm)}</span>`).join('')}</div>
      </div>
    `).join('')}
  `;
}

function renderApartmentInspector(home, resident) {
  document.getElementById('inspector-title').textContent = `🏢 ${resident.displayName}'s Apartment`;
  document.getElementById('inspector-badge').textContent = `${home.rooms.length} Rooms`;

  const body = document.getElementById('inspector-body');
  body.innerHTML = `
    <div class="card" style="border-color:#38bdf8;">
      <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:6px;">
        <div>
          <strong style="font-size:14px;color:#f8fafc;">${escapeHtml(resident.displayName)}</strong>
          <div style="font-size:11px;color:#38bdf8;">${escapeHtml(resident.primaryRole)}</div>
        </div>
        <button class="hud-btn gold" style="padding:6px 10px;font-size:11px;" onclick="openResidentProfileModal('${resident.id}')">👤 Profile & Add Work</button>
      </div>
      <div style="font-size:11px;color:#94a3b8;margin-bottom:6px;">${escapeHtml(resident.bio)}</div>
      <div style="display:flex;gap:6px;flex-wrap:wrap;">
        ${resident.githubUrl ? `<a href="${escapeHtml(resident.githubUrl)}" target="_blank" class="pill" style="text-decoration:none;color:#7dd3fc;">🔗 GitHub</a>` : ''}
        ${resident.linkedinUrl ? `<a href="${escapeHtml(resident.linkedinUrl)}" target="_blank" class="pill" style="text-decoration:none;color:#a5b4fc;">💼 LinkedIn</a>` : ''}
        ${resident.portfolioUrl ? `<a href="${escapeHtml(resident.portfolioUrl)}" target="_blank" class="pill" style="text-decoration:none;color:#f9a8d4;">🌐 Portfolio</a>` : ''}
      </div>
    </div>

    <div style="font-size:12px;color:#94a3b8;">
      Skill-shaped rooms auto-created from ${escapeHtml(resident.displayName)}'s work (${home.rooms.length} rooms — click any door/room):
    </div>
    ${home.rooms.map((room, idx) => {
      const totalProj = (room.shelves || []).reduce((acc, s) => acc + (s.rows || []).length, 0);
      return `
        <div class="card clickable" onclick="enterRoomByIndex(${idx})" style="border-left:4px solid ${room.themeColor};">
          <div style="display:flex;justify-content:space-between;align-items:center;">
            <strong>${room.roomIcon || '🚪'} ${escapeHtml(room.name)}</strong>
            <span class="pill" style="margin:0;">${totalProj} Proj • ${(room.shelves || []).length} Shelf(s)</span>
          </div>
          <div style="font-size:11px;color:#94a3b8;margin-top:4px;">${escapeHtml(room.roomDescription)}</div>
        </div>
      `;
    }).join('')}
  `;
}

window.enterRoomByIndex = function(idx) {
  if (!engine.selectedApartment || !engine.selectedApartment.rooms[idx]) return;
  enterRoomView(engine.selectedApartment.rooms[idx]);
};

function renderRoomInspector(room) {
  document.getElementById('inspector-title').textContent = `${room.roomIcon || '🚪'} ${room.name}`;
  const shelves = room.shelves || [];
  const totalProj = shelves.reduce((acc, s) => acc + (s.rows || []).length, 0);
  document.getElementById('inspector-badge').textContent = `${shelves.length} Shelf(s) • ${totalProj} Proj`;

  const body = document.getElementById('inspector-body');
  const res = engine.selectedResident;

  const ownerBarHtml = res ? `
    <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:4px;">
      <button class="hud-btn" style="padding:6px 10px;font-size:11px;" onclick="openResidentProfileModal('${res.id}', 'add')">➕ Add Project to Room</button>
      <button class="hud-btn gold" style="padding:6px 10px;font-size:11px;" onclick="openResidentProfileModal('${res.id}')">👤 Resident Profile</button>
    </div>
  ` : '';

  const shelvesHtml = shelves.map((shelf, sIdx) => {
    const rows = shelf.rows || [];
    return `
      <div class="shelf-box">
        <div class="shelf-title">
          <span>📚 ${escapeHtml(shelf.name)}</span>
          <button class="hud-btn" style="padding:2px 8px;font-size:10px;" onclick="engine.activeShelfIndex=${sIdx}">Show on Canvas (${rows.length}/3)</button>
        </div>
        ${rows.length === 0 ? `<div style="font-size:11px;color:#64748b;">Empty shelf</div>` : ''}
        ${rows.map(row => {
          const objs = row.objects || [];
          const demoObj = objs[1];
          const noteObj = objs[2];
          return `
            <div class="shelf-row">
              <div class="shelf-row-header">
                <span>Row ${row.rowIndex}: ${escapeHtml(row.projectTitle)}</span>
                ${row.isFeatured ? `<span class="pill" style="margin:0;color:#fbbf24;">★ Featured</span>` : ''}
              </div>
              <div class="shelf-objects-grid">
                <button class="shelf-obj-btn proj" onclick='openProjectBoxById("${row.projectId}")'>📦 Project Box</button>
                <button class="shelf-obj-btn demo" onclick='openDemoBoxById("${row.projectId}")'>🎬 Demo Box ${demoObj && demoObj.hasVideo ? '●' : ''}</button>
                <button class="shelf-obj-btn notes" onclick='openNotesBoxById("${row.projectId}")'>📝 ${escapeHtml(noteObj ? noteObj.label : "Owner's Notes")}</button>
              </div>
            </div>
          `;
        }).join('')}
      </div>
    `;
  }).join('');

  const visuals = room.visualWorks || [];
  const visualsHtml = visuals.length > 0 ? `
    <div class="card" style="border-color:#f43f5e;">
      <div style="font-weight:700;font-size:12px;color:#fda4af;margin-bottom:8px;">🖼️ Visual Work Gallery (Posters & Postcards)</div>
      <div class="visual-grid">
        ${visuals.map(v => {
          const pal = v.paletteColors || ['#1e293b', '#f43f5e', '#fbbf24'];
          return `
            <div class="visual-card" onclick='openVisualWorkById("${v.id}")'
                 style="background:linear-gradient(135deg, ${pal[0]} 0%, ${pal[1] || pal[0]} 100%);">
              <span style="font-size:10px;font-weight:700;background:rgba(0,0,0,0.55);padding:2px 6px;border-radius:4px;align-self:flex-start;">
                ${escapeHtml(v.medium)}
              </span>
              <div style="font-size:12px;font-weight:700;color:#fff;text-shadow:0 1px 3px #000;">${escapeHtml(v.name)}</div>
            </div>
          `;
        }).join('')}
      </div>
    </div>
  ` : '';

  const furnitureHtml = `
    <div class="card">
      <div style="font-weight:700;font-size:12px;color:#38bdf8;margin-bottom:6px;">🪑 Room Equipment & Furniture</div>
      ${(room.children || []).map(f => `
        <div style="font-size:12px;margin-bottom:4px;">
          <strong>${escapeHtml(f.name)}</strong> — <span style="color:#94a3b8;">${escapeHtml(f.description)}</span>
        </div>
      `).join('')}
    </div>
  `;

  body.innerHTML = ownerBarHtml + shelvesHtml + visualsHtml + furnitureHtml;
}

// ==========================================
// AUTHENTICATION: REGISTER (CV + GITHUB), LOGIN, LOGOUT & CENTER POPUP
// ==========================================
window.openLoginModal = function() {
  document.getElementById('modal-title').textContent = '🔑 Login or Switch Resident Account';
  const featured = ['fariya_oshru', 'maya_ai', 'lucas_design', 'nadia_backend', 'rohan_cp', 'elena_sec'];
  const featuredDevs = featured.map(id => allDevelopers.find(d => d.id === id)).filter(Boolean);

  document.getElementById('modal-body').innerHTML = `
    <div class="proj-section-card sec-about">
      <div class="proj-section-heading">Sign In By Username</div>
      <div style="display:flex;gap:8px;align-items:center;">
        <input class="dev-input" id="login-username-input" placeholder="e.g. fariya-nika-oshru or maya_lin" style="margin:0;">
        <button class="hud-btn primary" onclick="submitUsernameLogin()">Login</button>
      </div>
    </div>

    <div class="proj-section-card">
      <div class="proj-section-heading">Quick Demo Login — Featured Residents (2 to 7 Rooms)</div>
      <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;">
        ${featuredDevs.map(d => `
          <div class="card clickable" onclick="quickLoginResident('${d.id}')" style="margin:0;">
            <div style="font-weight:700;color:#f8fafc;">👤 ${escapeHtml(d.displayName)}</div>
            <div style="font-size:11px;color:#38bdf8;">${escapeHtml(d.primaryRole)}</div>
            <div style="font-size:10px;color:#fbbf24;margin-top:3px;">${d.projects.length} Projects • Auto-Built Rooms</div>
          </div>
        `).join('')}
      </div>
    </div>
  `;
  openDetailModal();
};

window.submitUsernameLogin = async function() {
  const username = document.getElementById('login-username-input').value.trim();
  if (!username) return;
  const res = await fetch('/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username })
  });
  if (!res.ok) {
    showToast('User not found — try registering a new account!');
    return;
  }
  const data = await res.json();
  setLoggedInUser(data.developer);
  closeDetailModal();
  showToast(`Welcome back, ${data.developer.displayName}!`);
  enterApartmentView(data.developer.id);
};

window.quickLoginResident = function(id) {
  const dev = allDevelopers.find(d => d.id === id);
  if (!dev) return;
  setLoggedInUser(dev);
  closeDetailModal();
  showToast(`Signed in as ${dev.displayName}`);
  enterApartmentView(dev.id);
};

window.openRegisterModal = function() {
  document.getElementById('modal-title').textContent = '✨ Register & Auto-Build Your DevCity Apartment';
  document.getElementById('modal-body').innerHTML = `
    <p style="font-size:12px;color:#cbd5e1;margin-bottom:10px;">
      Provide your <strong>GitHub profile</strong>, <strong>CV / Resume (PDF or text)</strong>, and optional links. DevCity will automatically scan your repositories & CV, recommend the neighborhood that suits you best, and build your apartment rooms & project shelves!
    </p>

    <div class="proj-section-card sec-about">
      <div class="proj-section-heading">
        <span>1. Required Identity & Sources</span>
        <button class="hud-btn" style="padding:3px 8px;font-size:10px;" onclick="fillSampleRegistration()">⚡ Fill Sample Test Data</button>
      </div>
      <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
        <div>
          <label class="proj-subblock-label">Full Name *</label>
          <input class="dev-input" id="reg-name" placeholder="e.g. Ayesha Rahman">
        </div>
        <div>
          <label class="proj-subblock-label">Username *</label>
          <input class="dev-input" id="reg-username" placeholder="e.g. ayesha_dev">
        </div>
      </div>

      <label class="proj-subblock-label">GitHub Profile URL or Username *</label>
      <input class="dev-input" id="reg-github" placeholder="https://github.com/your-handle">

      <label class="proj-subblock-label">Upload CV / Resume (.pdf, .txt, .md) OR Paste CV Text Below *</label>
      <div style="display:flex;gap:8px;align-items:center;margin:6px 0 8px;">
        <input type="file" id="reg-cv-file" accept=".pdf,.txt,.md" onchange="handleCvFileUpload(this, 'reg-cv-text', 'reg-cv-status')" style="font-size:12px;color:#cbd5e1;">
        <span id="reg-cv-status" style="font-size:11px;color:#4ade80;"></span>
      </div>
      <textarea class="dev-textarea" id="reg-cv-text" rows="5" placeholder="Paste your Education, Research & Academic Projects, Technical Projects, Awards, and Technical Skills..."></textarea>
    </div>

    <div class="proj-section-card sec-links">
      <div class="proj-section-heading">2. Optional Links & Context (Helps Personalize Your Apartment)</div>
      <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
        <div>
          <label class="proj-subblock-label">LinkedIn Profile (Optional)</label>
          <input class="dev-input" id="reg-linkedin" placeholder="https://linkedin.com/in/...">
        </div>
        <div>
          <label class="proj-subblock-label">Portfolio / Google Scholar Website (Optional)</label>
          <input class="dev-input" id="reg-portfolio" placeholder="https://your-portfolio.dev">
        </div>
      </div>
      <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
        <div>
          <label class="proj-subblock-label">Current Role / Major (Optional)</label>
          <input class="dev-input" id="reg-role" placeholder="e.g. AI Researcher & Full-Stack Dev">
        </div>
        <div>
          <label class="proj-subblock-label">Key Tech Skills (Comma-Separated, Optional)</label>
          <input class="dev-input" id="reg-skills" placeholder="PyTorch, React, Spring Boot, ESP32, Figma">
        </div>
      </div>
      <label class="proj-subblock-label">Short Bio / Research Focus (Optional)</label>
      <input class="dev-input" id="reg-bio" placeholder="Tell recruiters & peers what you love building...">
    </div>

    <div style="display:flex;justify-content:flex-end;gap:10px;">
      <button class="hud-btn" onclick="closeDetailModal()">Cancel</button>
      <button class="hud-btn gold" id="btn-submit-register" onclick="submitRegistration()">🚀 Analyze & Create My Apartment</button>
    </div>
  `;
  openDetailModal();
};

window.fillSampleRegistration = function() {
  document.getElementById('reg-name').value = 'Tariqul Islam Demo';
  document.getElementById('reg-username').value = 'tariqul_demo';
  document.getElementById('reg-github').value = 'https://github.com/fariya-nika-oshru';
  document.getElementById('reg-linkedin').value = 'https://linkedin.com/in/tariqul-demo';
  document.getElementById('reg-role').value = 'AI & Embedded Systems Builder';
  document.getElementById('reg-skills').value = 'Python, PyTorch, React, ESP32, Spring Boot';
  document.getElementById('reg-cv-text').value =
`PROFESSIONAL SUMMARY
CS undergraduate researching multimodal medical AI and edge robotics.

RESEARCH & ACADEMIC PROJECTS
Clinical RAG Verifier Machine Learning Research
• Built retrieval claim verification pipeline for clinical Q&A benchmarks.
• Tech Stack: Python, PyTorch, RAG

TECHNICAL PROJECTS
SmartTraffic Vision IoT Independent Project
• Idea: Real-time edge camera traffic counter on ESP32 + quantized CNN.
• Tech Stack: ESP32, C++, PyTorch`;
};

window.handleCvFileUpload = async function(inputEl, textareaId, statusId) {
  const file = inputEl.files && inputEl.files[0];
  if (!file) return;
  const statusEl = document.getElementById(statusId);
  statusEl.textContent = 'Parsing CV...';

  const form = new FormData();
  form.append('file', file);
  try {
    const res = await fetch('/api/auth/parse-cv', { method: 'POST', body: form });
    const data = await res.json();
    if (res.ok && data.text) {
      document.getElementById(textareaId).value = data.text;
      statusEl.textContent = `✓ Extracted ${file.name}`;
    } else {
      statusEl.textContent = '⚠ Could not extract file text';
    }
  } catch (e) {
    statusEl.textContent = '⚠ Upload error';
  }
};

window.submitRegistration = async function() {
  const displayName = document.getElementById('reg-name').value.trim();
  const username = document.getElementById('reg-username').value.trim();
  const githubUrl = document.getElementById('reg-github').value.trim();
  const cvText = document.getElementById('reg-cv-text').value.trim();

  if (!displayName || (!githubUrl && !cvText)) {
    showToast('Please provide at least your Name plus GitHub link or CV details!');
    return;
  }

  const btn = document.getElementById('btn-submit-register');
  btn.textContent = '⏳ Analyzing GitHub & CV...';
  btn.disabled = true;

  try {
    const payload = {
      displayName,
      username: username || displayName.toLowerCase().replace(/[^a-z0-9]/g, '_'),
      githubUrl,
      cvText,
      linkedinUrl: document.getElementById('reg-linkedin').value.trim(),
      portfolioUrl: document.getElementById('reg-portfolio').value.trim(),
      primaryRole: document.getElementById('reg-role').value.trim(),
      skillsCsv: document.getElementById('reg-skills').value.trim(),
      bio: document.getElementById('reg-bio').value.trim()
    };

    const res = await fetch('/api/auth/register', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });
    const data = await res.json();

    await refreshCityData();
    setLoggedInUser(data.developer);
    closeDetailModal();

    // Navigate user straight into their recommended best-suited neighborhood!
    await enterNeighborhoodView(data.recommendedDistrict);
    showCenterWelcomePopup(data);
  } catch (err) {
    console.error(err);
    showToast('Registration failed');
    btn.textContent = '🚀 Analyze & Create My Apartment';
    btn.disabled = false;
  }
};

window.showCenterWelcomePopup = function(data) {
  const overlay = document.getElementById('center-welcome-popup');
  const card = document.getElementById('center-welcome-card');
  const dev = data.developer;

  card.innerHTML = `
    <div style="font-size:38px;margin-bottom:8px;">${escapeHtml(data.recommendedDistrictIcon || '🏙️')} 🎉</div>
    <h2 style="font-size:20px;color:#fef08a;margin-bottom:8px;">Welcome to ${escapeHtml(data.recommendedDistrictName)}!</h2>
    <p style="font-size:13px;color:#e2e8f0;line-height:1.5;margin-bottom:14px;">
      ${escapeHtml(data.recommendationReason)}
    </p>

    <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:8px;margin-bottom:16px;">
      <div class="card" style="text-align:center;">
        <div style="font-size:20px;font-weight:700;color:#38bdf8;">${data.roomsCreated}</div>
        <div style="font-size:11px;color:#94a3b8;">Skill Rooms Built</div>
      </div>
      <div class="card" style="text-align:center;">
        <div style="font-size:20px;font-weight:700;color:#4ade80;">${data.projectsCreated}</div>
        <div style="font-size:11px;color:#94a3b8;">Projects Categorized</div>
      </div>
      <div class="card" style="text-align:center;">
        <div style="font-size:20px;font-weight:700;color:#f9a8d4;">${data.githubReposDetected}</div>
        <div style="font-size:11px;color:#94a3b8;">GitHub Repos Scanned</div>
      </div>
    </div>

    <div style="font-size:11px;color:#cbd5e1;margin-bottom:16px;">
      💡 Next: Enter your apartment to inspect auto-organized shelves, then click your avatar or any Project Box to add your <strong>Live Links & Demo Videos</strong>!
    </div>

    <div style="display:flex;justify-content:center;gap:10px;flex-wrap:wrap;">
      <button class="hud-btn green" onclick="closeCenterPopup(); enterApartmentView('${dev.id}')">🏠 Enter My New Apartment</button>
      <button class="hud-btn primary" onclick="closeCenterPopup()">🏘️ Explore ${escapeHtml(data.recommendedDistrictName)}</button>
    </div>
  `;
  overlay.classList.add('active');
};

window.closeCenterPopup = () => document.getElementById('center-welcome-popup').classList.remove('active');

// ==========================================
// RESIDENT PROFILE, MANUAL ADD PROJECT & GITHUB/CV SYNC
// ==========================================
window.openResidentProfileModal = async function(residentId, initialTab = 'overview') {
  const [devRes, homeRes] = await Promise.all([
    fetch(`/api/developers/${residentId}`),
    fetch(`/api/homes/${residentId}`)
  ]);
  const dev = await devRes.json();
  const home = await homeRes.json();

  document.getElementById('modal-title').textContent = `👤 Resident Profile — ${dev.displayName}`;

  const missingLinksProjects = (dev.projects || []).filter(p => !p.demoUrl && !p.demoVideoUrl && !p.paperUrl);

  document.getElementById('modal-body').innerHTML = `
    <div class="tab-row">
      <button class="hud-btn primary" onclick="switchProfileTab('prof-tab-overview')">👤 Profile & Rooms (${home.rooms.length})</button>
      <button class="hud-btn green" onclick="switchProfileTab('prof-tab-add')">➕ Add Project Manually</button>
      <button class="hud-btn gold" onclick="switchProfileTab('prof-tab-sync')">🔄 Sync GitHub / CV</button>
    </div>

    <!-- TAB 1: OVERVIEW -->
    <div id="prof-tab-overview" class="prof-tab">
      <div class="proj-section-card sec-about">
        <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:10px;flex-wrap:wrap;">
          <div>
            <h3 style="font-size:18px;color:#f8fafc;">${escapeHtml(dev.displayName)}</h3>
            <div style="font-size:12px;color:#38bdf8;margin-top:2px;">${escapeHtml(dev.primaryRole)} • ${escapeHtml(dev.homeAddress || '')}</div>
          </div>
          <span class="pill" style="color:#4ade80;border-color:#22c55e;">${escapeHtml(dev.district)} District</span>
        </div>
        <p style="font-size:12px;color:#cbd5e1;margin-top:8px;">${escapeHtml(dev.bio)}</p>
        ${dev.cvSummary ? `<div class="proj-subblock"><div class="proj-subblock-label">CV Highlights</div><div style="font-size:12px;color:#e2e8f0;">${escapeHtml(dev.cvSummary)}</div></div>` : ''}
        <div style="display:flex;gap:8px;flex-wrap:wrap;margin-top:10px;">
          ${dev.githubUrl ? `<a href="${escapeHtml(dev.githubUrl)}" target="_blank" class="hud-btn primary" style="text-decoration:none;padding:5px 10px;">🔗 GitHub</a>` : ''}
          ${dev.linkedinUrl ? `<a href="${escapeHtml(dev.linkedinUrl)}" target="_blank" class="hud-btn" style="text-decoration:none;padding:5px 10px;">💼 LinkedIn</a>` : ''}
          ${dev.portfolioUrl ? `<a href="${escapeHtml(dev.portfolioUrl)}" target="_blank" class="hud-btn gold" style="text-decoration:none;padding:5px 10px;">🌐 Portfolio</a>` : ''}
        </div>
      </div>

      ${(dev.awards && dev.awards.length > 0) ? `
        <div class="proj-section-card">
          <div class="proj-section-heading">🏆 Awards, Scholarships & Leadership</div>
          <ul style="padding-left:18px;font-size:12px;color:#e2e8f0;line-height:1.6;">
            ${dev.awards.map(a => `<li>${escapeHtml(a)}</li>`).join('')}
          </ul>
        </div>
      ` : ''}

      ${(dev.skills && dev.skills.length > 0) ? `
        <div class="proj-section-card">
          <div class="proj-section-heading">🛠️ Technical Skills</div>
          <div>${dev.skills.map(s => `<span class="pill">${escapeHtml(s)}</span>`).join('')}</div>
        </div>
      ` : ''}

      <div class="proj-section-card sec-links">
        <div class="proj-section-heading">🏠 Auto-Categorized Skill Rooms (${home.rooms.length})</div>
        <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;">
          ${home.rooms.map((rm, idx) => {
            const pCount = (rm.shelves || []).reduce((a, s) => a + (s.rows || []).length, 0);
            return `
              <div class="card clickable" style="margin:0;border-left:4px solid ${rm.themeColor};" onclick="closeDetailModal(); enterRoomByIndex(${idx})">
                <div style="font-weight:700;font-size:12px;">${rm.roomIcon || '🚪'} ${escapeHtml(rm.name)}</div>
                <div style="font-size:11px;color:#94a3b8;">${pCount} Project(s) • ${(rm.shelves || []).length} Shelf(s)</div>
              </div>
            `;
          }).join('')}
        </div>
      </div>

      ${missingLinksProjects.length > 0 ? `
        <div class="proj-section-card sec-demo">
          <div class="proj-section-heading">🔗 Projects Awaiting Manual Live Link or Demo Video (${missingLinksProjects.length})</div>
          <div style="font-size:11px;color:#cbd5e1;margin-bottom:8px;">
            After onboarding auto-builds your rooms & shelves, click any item below to attach its Live URL, Paper Link, or Demo Video:
          </div>
          <div style="display:flex;flex-wrap:wrap;gap:6px;">
            ${missingLinksProjects.slice(0, 8).map(p => `
              <button class="hud-btn" style="padding:4px 9px;font-size:11px;" onclick="closeDetailModal(); openProjectByAnyRoom('${dev.id}', '${p.id}')">✏️ ${escapeHtml(p.title)}</button>
            `).join('')}
          </div>
        </div>
      ` : ''}
    </div>

    <!-- TAB 2: ADD PROJECT MANUALLY -->
    <div id="prof-tab-add" class="prof-tab" style="display:none;">
      <div class="proj-section-card sec-about">
        <div class="proj-section-heading">➕ Add New Project to ${escapeHtml(dev.displayName)}'s Apartment</div>
        <label class="proj-subblock-label">Project / Paper Title *</label>
        <input class="dev-input" id="add-proj-title" placeholder="e.g. BanglaMed RAG Evaluator">

        <label class="proj-subblock-label">Target Skill Room (Auto-creates room or adds Shelf #2/#3 if >3 projects)</label>
        <select class="dev-select" id="add-proj-category">
          ${ROOM_OPTIONS.map(o => `<option value="${o.value}">${o.label}</option>`).join('')}
        </select>

        <label class="proj-subblock-label">Project Details / README Overview *</label>
        <textarea class="dev-textarea" id="add-proj-summary" rows="3" placeholder="Explain what the project solves, methodology, and findings..."></textarea>

        <label class="proj-subblock-label">Your Specific Contribution</label>
        <textarea class="dev-textarea" id="add-proj-contrib" rows="2" placeholder="What modules, models, UI, or experiments did you build?"></textarea>

        <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
          <div>
            <label class="proj-subblock-label">GitHub Repository URL</label>
            <input class="dev-input" id="add-proj-repo" value="${escapeHtml(dev.githubUrl || 'https://github.com')}">
          </div>
          <div>
            <label class="proj-subblock-label">Tech Stack (Comma-Separated)</label>
            <input class="dev-input" id="add-proj-tools" placeholder="Python, PyTorch, React, PostgreSQL">
          </div>
        </div>

        <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
          <div>
            <label class="proj-subblock-label">Live App Link OR Research Paper URL (Optional)</label>
            <input class="dev-input" id="add-proj-live" placeholder="https://your-app.vercel.app or arxiv link">
          </div>
          <div>
            <label class="proj-subblock-label">Demo Video URL (YouTube / Google Drive, Optional)</label>
            <input class="dev-input" id="add-proj-video" placeholder="https://www.youtube.com/embed/...">
          </div>
        </div>

        <label class="proj-subblock-label">Setup / Usage Guidelines (Optional)</label>
        <textarea class="dev-textarea" id="add-proj-guide" rows="2" placeholder="1. Clone repo... 2. Install packages..."></textarea>

        <button class="hud-btn green" onclick="submitManualProject('${dev.id}')">🚀 Add Project & Rebuild Shelves</button>
      </div>
    </div>

    <!-- TAB 3: SYNC GITHUB & CV -->
    <div id="prof-tab-sync" class="prof-tab" style="display:none;">
      <div class="proj-section-card sec-demo">
        <div class="proj-section-heading">🔄 Re-Scan GitHub / Portfolio / CV & Auto-Create Rooms</div>
        <label class="proj-subblock-label">GitHub Profile URL</label>
        <input class="dev-input" id="sync-github" value="${escapeHtml(dev.githubUrl || '')}">

        <label class="proj-subblock-label">Portfolio URL</label>
        <input class="dev-input" id="sync-portfolio" value="${escapeHtml(dev.portfolioUrl || '')}">

        <label class="proj-subblock-label">Upload Updated CV (.pdf/.txt) or Paste CV Text</label>
        <div style="display:flex;gap:8px;align-items:center;margin:6px 0 8px;">
          <input type="file" accept=".pdf,.txt,.md" onchange="handleCvFileUpload(this, 'sync-cv-text', 'sync-cv-status')" style="font-size:12px;color:#cbd5e1;">
          <span id="sync-cv-status" style="font-size:11px;color:#4ade80;"></span>
        </div>
        <textarea class="dev-textarea" id="sync-cv-text" rows="5" placeholder="Paste CV sections to detect new projects, papers, awards, and rooms..."></textarea>

        <button class="hud-btn gold" onclick="submitProfileSync('${dev.id}')">⚡ Sync & Auto-Build Missing Rooms</button>
      </div>
    </div>
  `;

  openDetailModal();
  if (initialTab === 'add') switchProfileTab('prof-tab-add');
  else if (initialTab === 'sync') switchProfileTab('prof-tab-sync');
};

window.switchProfileTab = function(tabId) {
  document.querySelectorAll('.prof-tab').forEach(el => { el.style.display = 'none'; });
  const target = document.getElementById(tabId);
  if (target) target.style.display = 'block';
};

window.submitManualProject = async function(developerId) {
  const title = document.getElementById('add-proj-title').value.trim();
  const category = document.getElementById('add-proj-category').value;
  if (!title) {
    showToast('Please enter a Project Title');
    return;
  }
  const linkVal = document.getElementById('add-proj-live').value.trim();
  const isPaper = category === 'RESEARCH_STUDY';

  const res = await fetch(`/api/developers/${developerId}/projects`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      title,
      category,
      summary: document.getElementById('add-proj-summary').value.trim() || 'Added manually by resident.',
      readmeDetails: document.getElementById('add-proj-summary').value.trim() || 'Added manually by resident.',
      ownerContribution: document.getElementById('add-proj-contrib').value.trim(),
      repositoryUrl: document.getElementById('add-proj-repo').value.trim(),
      tools: document.getElementById('add-proj-tools').value.trim() || 'Git, GitHub',
      demoUrl: isPaper ? '' : linkVal,
      paperUrl: isPaper ? linkVal : '',
      demoVideoUrl: document.getElementById('add-proj-video').value.trim(),
      setupGuidelines: document.getElementById('add-proj-guide').value.trim()
    })
  });

  if (res.ok) {
    showToast(`Added "${title}" and rebuilt apartment shelves!`);
    await refreshCityData();
    await enterApartmentView(developerId);
    const matchingRoom = (engine.selectedApartment.rooms || []).find(r => r.roomType === category);
    closeDetailModal();
    if (matchingRoom) enterRoomView(matchingRoom);
  }
};

window.submitProfileSync = async function(developerId) {
  const res = await fetch(`/api/developers/${developerId}/sync`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      githubUrl: document.getElementById('sync-github').value.trim(),
      portfolioUrl: document.getElementById('sync-portfolio').value.trim(),
      cvText: document.getElementById('sync-cv-text').value.trim()
    })
  });
  if (res.ok) {
    const data = await res.json();
    await refreshCityData();
    await enterApartmentView(developerId);
    closeDetailModal();
    showToast(data.recommendationReason || 'Synced GitHub & CV into apartment rooms!');
  }
};

window.openProjectByAnyRoom = async function(developerId, projectId) {
  await enterApartmentView(developerId);
  for (const rm of (engine.selectedApartment.rooms || [])) {
    for (const sh of (rm.shelves || [])) {
      for (const rw of (sh.rows || [])) {
        if (rw.projectId === projectId) {
          enterRoomView(rm);
          const pObj = (rw.objects || []).find(o => o.objectType === 'PROJECT_BOX');
          if (pObj) openProjectBoxModal(pObj);
          return;
        }
      }
    }
  }
};

// ==========================================
// 3 CLICKABLE SHELF OBJECT MODALS (SECTION-WISE ORGANIZED VIEW)
// ==========================================
function findRowObject(projectId, objectType) {
  if (!engine.selectedRoom) return null;
  for (const shelf of (engine.selectedRoom.shelves || [])) {
    for (const row of (shelf.rows || [])) {
      if (row.projectId === projectId) {
        return (row.objects || []).find(o => o.objectType === objectType) || null;
      }
    }
  }
  return null;
}

window.openProjectBoxById = (id) => { const o = findRowObject(id, 'PROJECT_BOX'); if (o) openProjectBoxModal(o); };
window.openDemoBoxById = (id) => { const o = findRowObject(id, 'DEMO_BOX'); if (o) openDemoBoxModal(o); };
window.openNotesBoxById = (id) => { const o = findRowObject(id, 'OWNER_NOTES'); if (o) openOwnerNotesModal(o); };
window.openVisualWorkById = (id) => {
  const v = (engine.selectedRoom.visualWorks || []).find(item => item.id === id);
  if (v) openVisualWorkModal(v);
};

function getBannerGradient(roomCat) {
  const map = {
    LAB: 'linear-gradient(135deg, #1e1b4b 0%, #6d28d9 60%, #0ea5e9 100%)',
    RESEARCH_STUDY: 'linear-gradient(135deg, #1e1b4b 0%, #4338ca 65%, #38bdf8 100%)',
    STUDIO: 'linear-gradient(135deg, #500724 0%, #db2777 65%, #f43f5e 100%)',
    CREATIVE_ROOM: 'linear-gradient(135deg, #4c0519 0%, #e11d48 60%, #fbbf24 100%)',
    HARDWARE_BENCH: 'linear-gradient(135deg, #14532d 0%, #15803d 60%, #84cc16 100%)',
    SERVER_ROOM: 'linear-gradient(135deg, #0c4a6e 0%, #0284c7 65%, #14b8a6 100%)',
    DOJO: 'linear-gradient(135deg, #164e63 0%, #0891b2 65%, #fbbf24 100%)'
  };
  return map[roomCat] || 'linear-gradient(135deg, #0f172a 0%, #1d4ed8 65%, #38bdf8 100%)';
}

window.openProjectBoxModal = function(obj) {
  document.getElementById('modal-title').textContent = `📦 Project Box — ${obj.title}`;
  const toolsHtml = (obj.tools || []).map(t => `<span class="pill">${escapeHtml(t)}</span>`).join('');
  const highlights = obj.keyHighlights || [];
  const isResearch = obj.roomCategory === 'RESEARCH_STUDY' || (obj.paperUrl && obj.paperUrl.length > 0);
  const videoEmbed = obj.demoVideoUrl ? normalizeVideoEmbed(obj.demoVideoUrl) : '';

  document.getElementById('modal-body').innerHTML = `
    <!-- SECTION 1: ABOUT THE PROJECT -->
    <div class="proj-section-card sec-about">
      <div class="proj-section-heading">
        <span>Section 1 • About the Project</span>
        <button class="hud-btn gold" style="padding:4px 9px;font-size:11px;" onclick="toggleProjectEditDrawer()">✏️ Customize Details & Links</button>
      </div>

      <!-- 1.1 Title First -->
      <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap;">
        <h2 style="font-size:20px;color:#f8fafc;margin:0;">${escapeHtml(obj.title)}</h2>
        <div style="display:flex;gap:6px;">
          <span class="pill" style="margin:0;">${escapeHtml(obj.roomCategoryLabel || obj.roomCategory || 'Project')}</span>
          <span class="pill" style="margin:0;color:#4ade80;">${escapeHtml(obj.status || 'ACTIVE')}</span>
        </div>
      </div>

      <!-- 1.2 Project Demo Banner Matching the Project Title -->
      <div class="proj-demo-banner" style="background:${getBannerGradient(obj.roomCategory)};">
        <div>
          <div style="font-size:10px;letter-spacing:1.4px;text-transform:uppercase;color:rgba(255,255,255,0.85);">
            ${escapeHtml(obj.roomCategoryLabel || 'DevCity Showcase')} • ${escapeHtml(obj.developerRole || 'Lead Builder')}
          </div>
          <div style="font-size:19px;font-weight:700;color:#ffffff;text-shadow:0 2px 8px rgba(0,0,0,0.45);margin-top:4px;">
            ${escapeHtml(obj.title)}
          </div>
          <div style="font-size:11px;color:#e2e8f0;margin-top:4px;">
            ${(obj.tools || []).slice(0, 4).map(escapeHtml).join(' • ')}
          </div>
        </div>
        <div style="text-align:right;font-size:11px;color:#fef08a;">
          <div>⭐ ${obj.stars || 0} Stars</div>
          <div>🍴 ${obj.forks || 0} Forks</div>
          <div>🧪 ${obj.coverage || 85}% Tests</div>
        </div>
      </div>

      <!-- 1.3 Live Website Link / Research Paper right under Banner -->
      <div class="proj-subblock" style="display:flex;justify-content:space-between;align-items:center;gap:10px;flex-wrap:wrap;">
        <div>
          <div class="proj-subblock-label">${isResearch ? 'Published Paper / Live Artifact Link' : 'Live Website / Deployed Task Link'}</div>
          ${obj.paperUrl ? `<a href="${escapeHtml(obj.paperUrl)}" target="_blank" style="color:#a5b4fc;font-weight:600;">📄 ${escapeHtml(obj.paperUrl)}</a>` : ''}
          ${obj.liveUrl ? `<a href="${escapeHtml(obj.liveUrl)}" target="_blank" style="color:#4ade80;font-weight:600;display:block;">🌐 ${escapeHtml(obj.liveUrl)}</a>` : ''}
          ${(!obj.liveUrl && !obj.paperUrl) ? `<span style="font-size:12px;color:#94a3b8;">Not attached yet — owner can add their live link or paper URL anytime.</span>` : ''}
        </div>
        <a href="${escapeHtml(obj.githubUrl || 'https://github.com')}" target="_blank" class="hud-btn primary" style="text-decoration:none;padding:6px 11px;">🔗 GitHub Repo</a>
      </div>

      <!-- 1.4 Project Details / README (Customizable) -->
      <div class="proj-subblock">
        <div class="proj-subblock-label">Project Details & Overview (README by Default — Customizable)</div>
        <div style="font-size:13px;color:#e2e8f0;white-space:pre-line;">${escapeHtml(obj.readmeDetails || obj.summary)}</div>
      </div>

      <!-- 1.5 Owner's Contribution & Purpose -->
      <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
        <div class="proj-subblock">
          <div class="proj-subblock-label">What the Owner Contributed</div>
          <div style="font-size:12px;color:#cbd5e1;">${escapeHtml(obj.ownerContribution)}</div>
        </div>
        <div class="proj-subblock">
          <div class="proj-subblock-label">Problem & Purpose</div>
          <div style="font-size:12px;color:#cbd5e1;">${escapeHtml(obj.purpose || obj.summary)}</div>
        </div>
      </div>

      <!-- 1.6 Tech Stack Used -->
      <div class="proj-subblock">
        <div class="proj-subblock-label">Technologies & Tools Used</div>
        <div style="margin-top:4px;">${toolsHtml}</div>
      </div>

      <!-- 1.7 System Architecture & Highlights -->
      <div class="proj-subblock">
        <div class="proj-subblock-label">Architecture & Key Highlights</div>
        <div style="font-size:12px;color:#cbd5e1;margin-bottom:${highlights.length ? '6px' : '0'};">${escapeHtml(obj.architectureNotes || 'Modular clean architecture')}</div>
        ${highlights.length ? `<ul style="padding-left:18px;font-size:12px;color:#7dd3fc;margin:0;">${highlights.map(h => `<li>${escapeHtml(h)}</li>`).join('')}</ul>` : ''}
      </div>
    </div>

    <!-- SECTION 2: DEMO VIDEO & USAGE GUIDELINES -->
    <div class="proj-section-card sec-demo">
      <div class="proj-section-heading">Section 2 • Demo Video & Usage Guidelines</div>
      ${videoEmbed ? `
        <div style="background:#020617;border:1px solid #334155;border-radius:8px;padding:10px;margin-bottom:10px;">
          <iframe width="100%" height="240" src="${escapeHtml(videoEmbed)}" frameborder="0" allowfullscreen style="border-radius:6px;background:#000;"></iframe>
        </div>
      ` : `
        <div class="proj-subblock" style="text-align:center;color:#94a3b8;">
          🎬 No demo walkthrough video uploaded yet — click <strong>Customize Details & Links</strong> above to attach a YouTube or Google Drive demo link.
        </div>
      `}
      <div class="proj-subblock">
        <div class="proj-subblock-label">Setup, Execution & Usage Guidelines</div>
        <div style="font-size:12px;color:#e2e8f0;white-space:pre-line;">${escapeHtml(obj.setupGuidelines || '1. Clone repository from GitHub.\n2. Install dependencies.\n3. Run or explore live website.')}</div>
      </div>
    </div>

    <!-- SECTION 3: LIVE TASK LINK / RESEARCH PAPER & ACTIONS -->
    <div class="proj-section-card sec-links">
      <div class="proj-section-heading">Section 3 • ${isResearch ? 'Research Paper & Live Links' : 'Live Task Link & Repository Actions'}</div>
      <div style="display:flex;gap:10px;flex-wrap:wrap;align-items:center;">
        <a href="${escapeHtml(obj.githubUrl || 'https://github.com')}" target="_blank" class="hud-btn primary" style="text-decoration:none;">🔗 Source Code (GitHub)</a>
        ${obj.liveUrl ? `<a href="${escapeHtml(obj.liveUrl)}" target="_blank" class="hud-btn green" style="text-decoration:none;">🌐 Open Live Website</a>` : ''}
        ${obj.paperUrl ? `<a href="${escapeHtml(obj.paperUrl)}" target="_blank" class="hud-btn gold" style="text-decoration:none;">📄 Read Research Paper</a>` : ''}
        ${obj.demoVideoUrl ? `<a href="${escapeHtml(obj.demoVideoUrl)}" target="_blank" class="hud-btn" style="text-decoration:none;">🎬 Open Video Link</a>` : ''}
      </div>
    </div>

    <!-- INLINE CUSTOMIZATION DRAWER (OWNER EDITABLE) -->
    <div class="proj-section-card" id="project-edit-drawer" style="display:none;border-color:#fbbf24;">
      <div class="proj-section-heading" style="color:#fde68a;">✏️ Edit All Project Box Sections</div>
      <label class="proj-subblock-label">Project Title</label>
      <input class="dev-input" id="edit-full-title" value="${escapeHtml(obj.title)}">

      <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
        <div>
          <label class="proj-subblock-label">Live Website URL</label>
          <input class="dev-input" id="edit-full-live" value="${escapeHtml(obj.liveUrl || '')}" placeholder="https://...">
        </div>
        <div>
          <label class="proj-subblock-label">Research Paper / Manuscript URL</label>
          <input class="dev-input" id="edit-full-paper" value="${escapeHtml(obj.paperUrl || '')}" placeholder="https://arxiv.org/...">
        </div>
      </div>

      <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
        <div>
          <label class="proj-subblock-label">Demo Video URL (YouTube / Google Drive)</label>
          <input class="dev-input" id="edit-full-video" value="${escapeHtml(obj.demoVideoUrl || '')}" placeholder="https://www.youtube.com/...">
        </div>
        <div>
          <label class="proj-subblock-label">Tech Used (Comma-Separated)</label>
          <input class="dev-input" id="edit-full-tools" value="${escapeHtml((obj.tools || []).join(', '))}">
        </div>
      </div>

      <label class="proj-subblock-label">Project Details / Custom README</label>
      <textarea class="dev-textarea" id="edit-full-readme" rows="3">${escapeHtml(obj.readmeDetails || obj.summary)}</textarea>

      <label class="proj-subblock-label">What the Owner Contributed</label>
      <textarea class="dev-textarea" id="edit-full-contrib" rows="2">${escapeHtml(obj.ownerContribution)}</textarea>

      <label class="proj-subblock-label">Architecture & Implementation Notes</label>
      <textarea class="dev-textarea" id="edit-full-arch" rows="2">${escapeHtml(obj.architectureNotes || '')}</textarea>

      <label class="proj-subblock-label">Usage / Setup Guidelines</label>
      <textarea class="dev-textarea" id="edit-full-guide" rows="2">${escapeHtml(obj.setupGuidelines || '')}</textarea>

      <button class="hud-btn green" onclick="saveFullProject('${obj.projectId}')">💾 Save All Project Updates</button>
    </div>
  `;
  openDetailModal();
};

window.toggleProjectEditDrawer = function() {
  const el = document.getElementById('project-edit-drawer');
  if (el) {
    el.style.display = el.style.display === 'none' ? 'block' : 'none';
    if (el.style.display === 'block') el.scrollIntoView({ behavior: 'smooth' });
  }
};

window.saveFullProject = async function(projectId) {
  const readmeVal = document.getElementById('edit-full-readme').value;
  const res = await fetch(`/api/projects/${projectId}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      title: document.getElementById('edit-full-title').value,
      summary: readmeVal,
      readmeDetails: readmeVal,
      ownerContribution: document.getElementById('edit-full-contrib').value,
      architectureNotes: document.getElementById('edit-full-arch').value,
      setupGuidelines: document.getElementById('edit-full-guide').value,
      tools: document.getElementById('edit-full-tools').value,
      demoUrl: document.getElementById('edit-full-live').value,
      paperUrl: document.getElementById('edit-full-paper').value,
      demoVideoUrl: document.getElementById('edit-full-video').value
    })
  });
  if (res.ok) {
    showToast('Project Box updated across all sections!');
    await reloadCurrentRoomAfterEdit();
    const updatedObj = findRowObject(projectId, 'PROJECT_BOX');
    if (updatedObj) openProjectBoxModal(updatedObj);
    else closeDetailModal();
  }
};

function normalizeVideoEmbed(url) {
  if (!url) return '';
  if (url.includes('youtube.com/watch?v=')) {
    const id = url.split('v=')[1].split('&')[0];
    return `https://www.youtube.com/embed/${id}`;
  }
  if (url.includes('youtu.be/')) {
    const id = url.split('youtu.be/')[1].split('?')[0];
    return `https://www.youtube.com/embed/${id}`;
  }
  return url;
}

window.openDemoBoxModal = function(obj) {
  document.getElementById('modal-title').textContent = `🎬 Demo & Guidelines — ${obj.title}`;
  const videoEmbed = obj.hasVideo && obj.demoVideoUrl ? normalizeVideoEmbed(obj.demoVideoUrl) : '';

  document.getElementById('modal-body').innerHTML = `
    <div class="proj-section-card sec-demo">
      <div class="proj-section-heading">Walkthrough Video</div>
      ${videoEmbed ? `
        <div style="background:#020617;border:1px solid #334155;border-radius:8px;padding:10px;margin-bottom:10px;">
          <iframe width="100%" height="260" src="${escapeHtml(videoEmbed)}" frameborder="0" allowfullscreen style="border-radius:6px;background:#000;"></iframe>
        </div>
        <a href="${escapeHtml(obj.demoVideoUrl)}" target="_blank" class="hud-btn primary" style="text-decoration:none;">🔗 Open Demo Video in New Tab</a>
      ` : `
        <div style="text-align:center;padding:18px;color:#cbd5e1;">
          <div style="font-size:30px;margin-bottom:6px;">🎬</div>
          <div style="font-weight:700;margin-bottom:4px;">No Demo Video Attached Yet</div>
          <div style="font-size:12px;color:#94a3b8;">Attach a YouTube or Google Drive demo URL below after inspecting the apartment!</div>
        </div>
      `}
      <div class="proj-subblock" style="margin-top:12px;">
        <div class="proj-subblock-label">Attach or Update Demo Video URL</div>
        <div style="display:flex;gap:8px;align-items:center;">
          <input class="dev-input" id="quick-demo-video" value="${escapeHtml(obj.demoVideoUrl || '')}" placeholder="https://www.youtube.com/watch?v=... or Google Drive preview link" style="margin:0;">
          <button class="hud-btn green" onclick="saveQuickDemoVideo('${obj.projectId}')">💾 Save Video</button>
        </div>
      </div>
    </div>

    <div class="proj-section-card sec-about">
      <div class="proj-section-heading">Usage & Setup Guidelines</div>
      <div style="font-size:12px;color:#e2e8f0;white-space:pre-line;">${escapeHtml(obj.setupGuidelines || '1. Clone repository\n2. Follow README setup\n3. Run project locally.')}</div>
    </div>
  `;
  openDetailModal();
};

window.saveQuickDemoVideo = async function(projectId) {
  const demoVideoUrl = document.getElementById('quick-demo-video').value.trim();
  const res = await fetch(`/api/projects/${projectId}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ demoVideoUrl })
  });
  if (res.ok) {
    showToast('Demo video link saved!');
    await reloadCurrentRoomAfterEdit();
    const updatedObj = findRowObject(projectId, 'DEMO_BOX');
    if (updatedObj) openDemoBoxModal(updatedObj);
  }
};

window.openOwnerNotesModal = function(obj) {
  document.getElementById('modal-title').textContent = `📝 ${obj.label} — ${obj.title}`;
  document.getElementById('modal-body').innerHTML = `
    <div class="proj-section-card">
      <p style="font-size:12px;color:#94a3b8;margin-bottom:10px;">
        This 3rd shelf slot holds the owner's own explanation and can be repurposed to another slot type anytime.
      </p>
      <label class="proj-subblock-label">Slot Purpose (Changeable)</label>
      <select class="dev-select" id="edit-note-slot-type">
        <option value="OWNER_NOTES" ${obj.slotType === 'OWNER_NOTES' ? 'selected' : ''}>Owner's Notes (Personal Explanation)</option>
        <option value="ARCHITECTURE_DECISIONS" ${obj.slotType === 'ARCHITECTURE_DECISIONS' ? 'selected' : ''}>Architecture Notes</option>
        <option value="BENCHMARKS" ${obj.slotType === 'BENCHMARKS' ? 'selected' : ''}>Benchmarks & Metrics</option>
        <option value="LESSONS_LEARNED" ${obj.slotType === 'LESSONS_LEARNED' ? 'selected' : ''}>Lessons Learned</option>
      </select>

      <label class="proj-subblock-label">Notes Content</label>
      <textarea class="dev-textarea" id="edit-owner-notes" rows="4">${escapeHtml(obj.notes)}</textarea>

      <button class="hud-btn gold" onclick="saveOwnerNotes('${obj.projectId}')">💾 Save Slot & Notes</button>
    </div>
  `;
  openDetailModal();
};

window.saveOwnerNotes = async function(projectId) {
  const ownerNotes = document.getElementById('edit-owner-notes').value;
  const noteSlotType = document.getElementById('edit-note-slot-type').value;
  const res = await fetch(`/api/projects/${projectId}/notes`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ ownerNotes, noteSlotType })
  });
  if (res.ok) {
    showToast('Owner notes slot updated!');
    await reloadCurrentRoomAfterEdit();
    closeDetailModal();
  }
};

window.openVisualWorkModal = function(vis) {
  document.getElementById('modal-title').textContent = `🖼️ ${vis.medium}: ${vis.name}`;
  const pal = vis.paletteColors || ['#0f172a', '#f43f5e', '#fbbf24'];
  document.getElementById('modal-body').innerHTML = `
    <div style="border-radius:10px;padding:28px;margin-bottom:14px;background:linear-gradient(135deg, ${pal[0]} 0%, ${pal[1] || pal[0]} 55%, ${pal[2] || pal[0]} 100%);border:2px solid #fbbf24;text-align:center;">
      <div style="font-size:11px;letter-spacing:2px;text-transform:uppercase;color:rgba(255,255,255,0.85);margin-bottom:8px;">
        ${escapeHtml(vis.medium)} • ${escapeHtml(vis.motif || 'GRAPHIC DESIGN')}
      </div>
      <div style="font-size:24px;font-weight:700;color:#fff;text-shadow:0 2px 10px rgba(0,0,0,0.6);">
        ${escapeHtml(vis.name)}
      </div>
    </div>
    <div style="margin-bottom:10px;"><strong>Tool Used:</strong> <span class="pill">${escapeHtml(vis.toolUsed)}</span></div>
    <p style="color:#cbd5e1;margin-bottom:12px;">${escapeHtml(vis.description)}</p>
    <div>
      <strong style="font-size:12px;color:#94a3b8;">Color Palette:</strong>
      <div style="display:flex;gap:8px;margin-top:6px;">
        ${pal.map(c => `<div style="display:flex;align-items:center;gap:5px;"><span style="width:18px;height:18px;border-radius:4px;background:${c};border:1px solid #fff;display:inline-block;"></span><code style="font-size:11px;">${c}</code></div>`).join('')}
      </div>
    </div>
  `;
  openDetailModal();
};

async function reloadCurrentRoomAfterEdit() {
  await refreshCityData();
  if (engine.selectedResident && engine.selectedRoom) {
    const homeRes = await fetch(`/api/homes/${engine.selectedResident.id}`);
    const home = await homeRes.json();
    engine.selectedApartment = home;
    const roomId = engine.selectedRoom.id;
    engine.selectedRoom = home.rooms.find(r => r.id === roomId) || home.rooms[0];
    renderRoomInspector(engine.selectedRoom);
  }
}

window.openDetailModal = () => document.getElementById('modal-detail').classList.add('active');
window.closeDetailModal = () => document.getElementById('modal-detail').classList.remove('active');

// ==========================================
// COMPETITION ARENAS & LOGIC-BUILDING MODALS
// ==========================================
function getActivePlayerId() {
  return currentUser ? currentUser.id : 'fariya_oshru';
}

function renderArenaInspector(spot) {
  document.getElementById('inspector-title').textContent = `${spot.icon} ${spot.name}`;
  const duels = (communityHub.duels || []).filter(d => spot.category === 'ALL' || d.category === spot.category);
  const events = (communityHub.events || []).filter(e => spot.category === 'ALL' || spot.category === 'HACKATHON');
  document.getElementById('inspector-badge').textContent = `${duels.length + events.length} Active`;

  const body = document.getElementById('inspector-body');
  const createBtnHtml = spot.category !== 'HACKATHON' ? `
    <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:4px;">
      <span style="font-size:11px;color:#94a3b8;">Compete as <strong style="color:#fde68a;">${escapeHtml(currentUser ? currentUser.displayName : 'Fariya Nika Oshru')}</strong></span>
      <button class="hud-btn gold" style="padding:5px 9px;font-size:11px;" onclick="openCreateDuelModal('${spot.category === 'ALL' ? 'CP_ALGORITHM' : spot.category}')">⚔️ + Host New Duel</button>
    </div>
  ` : '';

  const duelsHtml = duels.map(d => `
    <div class="card" style="border-left:4px solid ${d.category === 'CTF_SECURITY' ? '#22c55e' : '#f59e0b'};">
      <div style="display:flex;justify-content:space-between;align-items:center;gap:6px;">
        <strong style="font-size:13px;color:#f8fafc;">${escapeHtml(d.title)}</strong>
        <span class="pill" style="margin:0;color:${d.status === 'OPEN' ? '#4ade80' : '#94a3b8'};">${escapeHtml(d.status)}</span>
      </div>
      <div style="font-size:11px;color:#cbd5e1;margin:5px 0;">${escapeHtml(d.prompt)}</div>
      <div style="font-size:11px;color:#fde68a;margin-bottom:8px;">
        🥊 ${escapeHtml(d.challengerName)} (${d.challengerCheers}📣) vs ${escapeHtml(d.opponentName || 'Open Challenger Slot')} (${d.opponentCheers}📣) • 🏆 Pot: ${d.prizePotCoins} coins
      </div>
      <div style="display:flex;gap:6px;flex-wrap:wrap;">
        <button class="hud-btn primary" style="padding:5px 9px;font-size:11px;" onclick="openDuelSolverModal('${d.id}')">
          ${d.status === 'OPEN' ? '🧠 Join & Solve Logic' : '👁️ View Result'}
        </button>
        <button class="hud-btn" style="padding:5px 8px;font-size:11px;" onclick="cheerDuelSide('${d.id}', 'CHALLENGER')">📣 Cheer Left</button>
        <button class="hud-btn" style="padding:5px 8px;font-size:11px;" onclick="cheerDuelSide('${d.id}', 'OPPONENT')">📣 Cheer Right</button>
      </div>
    </div>
  `).join('');

  const eventsHtml = events.map(ev => {
    const teams = (ev.teams && ev.teams.length) ? [...ev.teams].sort((a, b) => b.score - a.score) : [];
    const probCount = (ev.problems || []).length;
    return `
      <div class="card" style="border-left:4px solid ${ev.eventType === 'PROBLEM_CONTEST' ? '#38bdf8' : '#a855f7'};">
        <div style="display:flex;justify-content:space-between;align-items:center;gap:6px;">
          <strong style="font-size:13px;color:#f8fafc;">${ev.eventType === 'PROBLEM_CONTEST' ? '🏆' : '⚡'} ${escapeHtml(ev.title)}</strong>
          <span class="pill" style="margin:0;color:#4ade80;">${teams.length} Teams • ${probCount} Problems</span>
        </div>
        <div style="font-size:11px;color:#cbd5e1;margin:5px 0;">${escapeHtml(ev.themePrompt || 'Multi-team problem-solving competition')}</div>
        <div style="display:flex;flex-direction:column;gap:4px;margin-bottom:8px;">
          ${teams.map((t, idx) => `
            <div style="display:flex;justify-content:space-between;font-size:11px;background:#070d1b;padding:4px 8px;border-radius:4px;">
              <span>#${idx + 1} <strong>${escapeHtml(t.name)}</strong> (${t.members.length} members)</span>
              <span style="color:#fde68a;font-weight:700;">${t.score} pts</span>
            </div>
          `).join('')}
        </div>
        <div style="display:flex;gap:6px;flex-wrap:wrap;">
          <button class="hud-btn primary" style="padding:5px 9px;font-size:11px;" onclick="openHackathonModal('${ev.id}')">🧠 Solve Problems & Manage Teams</button>
        </div>
      </div>
    `;
  }).join('');

  body.innerHTML = createBtnHtml + duelsHtml + eventsHtml;
}

window.openArenaPrimaryCompetition = function(spot) {
  if (!spot) return;
  if (spot.id === 'HACKATHON_CLASH') {
    const ev = (communityHub.events || []).find(e => e.id === 'event-1') || (communityHub.events || [])[0];
    if (ev) openHackathonModal(ev.id);
    return;
  }
  if (spot.id === 'PLAZA_VS') {
    const demoEv = (communityHub.events || []).find(e => e.id === 'event-demo') || (communityHub.events || [])[0];
    if (demoEv) openHackathonModal(demoEv.id);
    return;
  }
  const matching = (communityHub.duels || []).filter(d => spot.category === 'ALL' || d.category === spot.category);
  const openDuel = matching.find(d => d.status === 'OPEN') || matching[0];
  if (openDuel) openDuelSolverModal(openDuel.id);
  else openCreateDuelModal(spot.category === 'ALL' ? 'CP_ALGORITHM' : spot.category);
};

window.cheerArenaFromCanvas = async function(spot) {
  const matching = (communityHub.duels || []).filter(d => spot.category === 'ALL' || d.category === spot.category);
  if (matching.length > 0) {
    await cheerDuelSide(matching[0].id, 'CHALLENGER');
  }
};

window.cheerDuelSide = async function(duelId, side) {
  const res = await fetch(`/api/community/duels/${duelId}/cheer`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ side })
  });
  const data = await res.json();
  if (data.success) {
    window.soundEngine.playChime();
    showToast(`Cheered! Scoreboard cheers: ${data.challengerCheers} vs ${data.opponentCheers}`);
    await refreshCityData();
    if (engine.selectedArena) renderArenaInspector(engine.selectedArena);
  }
};

window.openDuelSolverModal = function(duelId) {
  const d = (communityHub.duels || []).find(x => x.id === duelId);
  if (!d) return;
  const player = allDevelopers.find(x => x.id === getActivePlayerId());

  document.getElementById('modal-title').textContent = `⚔️ Logic Duel — ${d.title}`;
  document.getElementById('modal-body').innerHTML = `
    <div class="proj-section-card sec-about">
      <div class="proj-section-heading">
        <span>${escapeHtml(d.category)} • Entry: ${d.entryFeeCoins} Coins • Winner Pot: ${d.prizePotCoins} Coins</span>
        <span class="pill" style="margin:0;color:${d.status === 'OPEN' ? '#4ade80' : '#94a3b8'};">${escapeHtml(d.status)}</span>
      </div>
      <div style="display:flex;justify-content:space-between;align-items:center;gap:12px;margin-bottom:10px;background:#070d1b;padding:10px 14px;border-radius:8px;border:1px solid #334155;">
        <div><strong>${escapeHtml(d.challengerName)}</strong><div style="font-size:11px;color:#fbbf24;">📣 ${d.challengerCheers} Cheers</div></div>
        <div style="font-size:18px;font-weight:700;color:#f43f5e;">VS</div>
        <div style="text-align:right;"><strong>${escapeHtml(d.opponentName || (player ? player.displayName : 'Open Slot'))}</strong><div style="font-size:11px;color:#38bdf8;">📣 ${d.opponentCheers} Cheers</div></div>
      </div>
      <div class="proj-subblock">
        <div class="proj-subblock-label">Challenge Problem Statement</div>
        <div style="font-size:13px;color:#f8fafc;">${escapeHtml(d.prompt)}</div>
      </div>
      ${d.sampleInputOutput ? `
        <div class="proj-subblock">
          <div class="proj-subblock-label">Sample / Reference Specification</div>
          <div style="font-size:12px;color:#7dd3fc;font-family:var(--font-code);">${escapeHtml(d.sampleInputOutput)}</div>
        </div>
      ` : ''}
    </div>

    ${d.status === 'OPEN' ? `
      <div class="proj-section-card sec-links">
        <div class="proj-section-heading">🧠 Compete as ${escapeHtml(player ? player.displayName : 'Resident')}</div>
        <label class="proj-subblock-label">Your Algorithmic / Security Logic & Pseudocode</label>
        <textarea class="dev-textarea" id="duel-logic-input" rows="4" placeholder="Write your step-by-step algorithm, time complexity, or security fix..."></textarea>
        <div style="display:flex;justify-content:space-between;align-items:center;gap:10px;flex-wrap:wrap;">
          <span style="font-size:11px;color:#94a3b8;">💡 Automated judge checks core algorithmic & security logic.</span>
          <button class="hud-btn green" onclick="submitDuelLogic('${d.id}')">🚀 Submit Logic & Claim Pot</button>
        </div>
      </div>
    ` : `
      <div class="proj-section-card sec-links">
        <div class="proj-section-heading">🏆 Match Completed</div>
        <div style="font-size:13px;color:#4ade80;">Winner: <strong>${escapeHtml(d.opponentName || d.winnerId)}</strong> earned ${d.prizePotCoins} coins!</div>
      </div>
    `}
  `;
  openDetailModal();
};

window.submitDuelLogic = async function(duelId) {
  const solution = document.getElementById('duel-logic-input').value;
  const res = await fetch(`/api/community/duels/${duelId}/solve`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ playerId: getActivePlayerId(), solution })
  });
  const data = await res.json();
  if (data.success) {
    window.soundEngine.playChime();
    showToast(data.message);
    await refreshCityData();
    closeDetailModal();
    if (engine.selectedArena) renderArenaInspector(engine.selectedArena);
  } else {
    showToast(data.message || 'Logic submission rejected');
  }
};

window.openCreateDuelModal = function(defaultCat = 'CP_ALGORITHM') {
  document.getElementById('modal-title').textContent = '⚔️ Host a New Logic Duel';
  document.getElementById('modal-body').innerHTML = `
    <div class="proj-section-card sec-about">
      <label class="proj-subblock-label">Duel Title</label>
      <input class="dev-input" id="new-duel-title" placeholder="e.g. Dynamic Programming Grid Paths">
      <label class="proj-subblock-label">Category</label>
      <select class="dev-select" id="new-duel-cat">
        <option value="CP_ALGORITHM" ${defaultCat === 'CP_ALGORITHM' ? 'selected' : ''}>CP Algorithm Duel</option>
        <option value="CTF_SECURITY" ${defaultCat === 'CTF_SECURITY' ? 'selected' : ''}>CTF Security Duel</option>
        <option value="SYSTEM_DESIGN">System Design Duel</option>
      </select>
      <label class="proj-subblock-label">Problem Prompt & Constraints</label>
      <textarea class="dev-textarea" id="new-duel-prompt" rows="3" placeholder="Describe input/output and complexity target..."></textarea>
      <label class="proj-subblock-label">Entry Stake (Coins)</label>
      <input class="dev-input" id="new-duel-fee" type="number" value="25" min="10" max="200">
      <button class="hud-btn gold" onclick="submitNewDuel()">⚔️ Launch Duel in Arena</button>
    </div>
  `;
  openDetailModal();
};

window.submitNewDuel = async function() {
  const res = await fetch('/api/community/duels', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      challengerId: getActivePlayerId(),
      title: document.getElementById('new-duel-title').value,
      category: document.getElementById('new-duel-cat').value,
      prompt: document.getElementById('new-duel-prompt').value,
      entryFeeCoins: Number(document.getElementById('new-duel-fee').value || 25)
    })
  });
  const data = await res.json();
  if (data.success) {
    showToast(data.message);
    await refreshCityData();
    closeDetailModal();
    if (engine.selectedArena) renderArenaInspector(engine.selectedArena);
  } else {
    showToast(data.message || 'Could not create duel');
  }
};

window.openHackathonModal = function(eventId) {
  const ev = (communityHub.events || []).find(x => x.id === eventId);
  if (!ev) return;

  const activePlayer = allDevelopers.find(d => d.id === getActivePlayerId());
  const activeName = activePlayer ? activePlayer.displayName : 'Fariya Nika Oshru';
  const activeId = getActivePlayerId();
  const teams = [...(ev.teams || [])].sort((a, b) => b.score - a.score);
  const problems = ev.problems || [];

  document.getElementById('modal-title').textContent = `${ev.eventType === 'PROBLEM_CONTEST' ? '🏆' : '⚡'} ${ev.title}`;
  document.getElementById('modal-body').innerHTML = `
    <!-- SECTION 1: MULTI-TEAM LEADERBOARD & ADD TEAM -->
    <div class="proj-section-card sec-about">
      <div class="proj-section-heading">
        <span>Participating Teams (${teams.length}) — Competing as ${escapeHtml(activeName)}</span>
      </div>
      <div style="font-size:12px;color:#cbd5e1;margin-bottom:10px;">${escapeHtml(ev.themePrompt || 'Join any team or create a new team!')}</div>

      <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-bottom:12px;">
        ${teams.map((t, idx) => {
          const isMember = (t.members || []).includes(activeName);
          return `
            <div class="card" style="margin:0;border-color:${isMember ? '#22c55e' : '#334155'};">
              <div style="display:flex;justify-content:space-between;align-items:center;">
                <strong style="color:#f8fafc;">#${idx + 1} ${escapeHtml(t.name)}</strong>
                <span class="pill" style="margin:0;color:#fde68a;">${t.score} pts</span>
              </div>
              <div style="font-size:10px;color:#38bdf8;margin-top:2px;">${escapeHtml(t.districtTag || 'Open Team')} • ${t.problemsSolved || 0} solved</div>
              <div style="font-size:11px;color:#94a3b8;margin:6px 0;">Members: ${escapeHtml((t.members || []).join(', '))}</div>
              ${isMember
                ? `<span class="pill" style="color:#4ade80;border-color:#22c55e;margin:0;">✓ Your Current Team</span>`
                : `<button class="hud-btn primary" style="padding:5px 9px;font-size:11px;" onclick="joinHackathonTeam('${ev.id}', '${t.id}')">⚡ Join Team</button>`}
            </div>
          `;
        }).join('')}
      </div>

      <div class="proj-subblock">
        <div class="proj-subblock-label">➕ Create & Add a New Team to This Competition</div>
        <div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap;">
          <input class="dev-input" id="new-comp-team-name" placeholder="e.g. Neural Knights" style="margin:0;flex:1;min-width:180px;">
          <button class="hud-btn gold" onclick="createCompetitionTeam('${ev.id}')">➕ Add & Join Team</button>
        </div>
      </div>
    </div>

    <!-- SECTION 2: PROBLEM-BASED PARTICIPATION -->
    <div class="proj-section-card sec-links">
      <div class="proj-section-heading">🧩 Problem-Based Competition Tasks (${problems.length} Problems)</div>
      ${problems.length === 0 ? `<div style="font-size:12px;color:#94a3b8;">No problems seeded for this competition yet.</div>` : ''}
      ${problems.map(p => {
        const solved = (p.solvedByUsers || []).includes(activeId);
        return `
          <div class="card" style="margin-bottom:10px;border-left:4px solid ${solved ? '#22c55e' : '#38bdf8'};">
            <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap;">
              <strong style="font-size:14px;color:#f8fafc;">${escapeHtml(p.code)}: ${escapeHtml(p.title)}</strong>
              <div style="display:flex;gap:6px;">
                <span class="pill" style="margin:0;">${escapeHtml(p.difficulty)}</span>
                <span class="pill" style="margin:0;color:#fde68a;">+${p.points} pts</span>
                ${solved ? `<span class="pill" style="margin:0;color:#4ade80;border-color:#22c55e;">✓ Solved</span>` : ''}
              </div>
            </div>
            <p style="font-size:12px;color:#cbd5e1;margin:6px 0;">${escapeHtml(p.statement)}</p>
            <div style="font-size:11px;color:#7dd3fc;background:#020617;padding:6px 10px;border-radius:5px;font-family:var(--font-code);margin-bottom:8px;">
              ${escapeHtml(p.sampleIO)}
            </div>
            ${solved ? '' : `
              <div style="display:grid;grid-template-columns:1fr 1.6fr;gap:8px;align-items:start;">
                <input class="dev-input" id="prob-ans-${p.id}" placeholder="Exact Answer / Output" style="margin:0;">
                <input class="dev-input" id="prob-exp-${p.id}" placeholder="Brief logic / complexity explanation" style="margin:0;">
              </div>
              <button class="hud-btn green" style="margin-top:8px;padding:6px 10px;font-size:11px;" onclick="submitProblemAnswer('${ev.id}', '${p.id}')">🚀 Submit ${escapeHtml(p.code)} Solution</button>
            `}
          </div>
        `;
      }).join('')}
    </div>
  `;
  openDetailModal();
};

window.createCompetitionTeam = async function(eventId) {
  const teamName = document.getElementById('new-comp-team-name').value.trim();
  if (!teamName) {
    showToast('Enter a team name first');
    return;
  }
  const res = await fetch(`/api/community/events/${eventId}/teams`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ creatorId: getActivePlayerId(), teamName })
  });
  const data = await res.json();
  if (data.success) {
    window.soundEngine.playChime();
    showToast(data.message);
    await refreshCityData();
    if (engine.selectedArena) renderArenaInspector(engine.selectedArena);
    openHackathonModal(eventId);
  } else {
    showToast(data.message || 'Could not create team');
  }
};

window.joinHackathonTeam = async function(eventId, teamId) {
  const res = await fetch(`/api/community/events/${eventId}/join`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ developerId: getActivePlayerId(), teamId })
  });
  const data = await res.json();
  if (data.success) {
    window.soundEngine.playChime();
    showToast(data.message);
    await refreshCityData();
    if (engine.selectedArena) renderArenaInspector(engine.selectedArena);
    openHackathonModal(eventId);
  } else {
    showToast(data.message || 'Could not join team');
  }
};

window.submitProblemAnswer = async function(eventId, problemId) {
  const answer = document.getElementById(`prob-ans-${problemId}`).value;
  const explanation = document.getElementById(`prob-exp-${problemId}`).value;
  const res = await fetch(`/api/community/events/${eventId}/problems/${problemId}/solve`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ developerId: getActivePlayerId(), answer, explanation })
  });
  const data = await res.json();
  if (data.success) {
    window.soundEngine.playChime();
    showToast(data.message);
    await refreshCityData();
    if (engine.selectedArena) renderArenaInspector(engine.selectedArena);
    openHackathonModal(eventId);
  } else {
    showToast(data.message || 'Incorrect or incomplete solution');
  }
};

window.showToast = function(msg) {
  const c = document.getElementById('toast-container');
  const el = document.createElement('div');
  el.className = 'toast';
  el.textContent = `✓ ${msg}`;
  c.appendChild(el);
  setTimeout(() => el.remove(), 3200);
};

function escapeHtml(str) {
  if (str === null || str === undefined) return '';
  return String(str).replace(/[&<>"']/g, m => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  })[m]);
}
