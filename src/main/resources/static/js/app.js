/**
 * DevCity 3D Interactive Controller
 * Connects City View -> Neighborhood View -> Apartment View -> Room View ->
 * Shelf Row Objects (Project Box, Demo Box, Owner's Notes) & Design Visuals (Posters/Postcards)
 */

let engine = null;
let allNeighborhoods = [];

document.addEventListener('DOMContentLoaded', async () => {
  const canvas = document.getElementById('world-canvas');
  engine = new IsometricCityEngine(canvas);
  engine.start();

  await refreshCityData();
  renderCityInspector();
  updateBreadcrumbs();
});

async function refreshCityData() {
  try {
    const res = await fetch('/api/neighborhoods');
    allNeighborhoods = await res.json();
    engine.neighborhoods = allNeighborhoods;

    // Keep selected references fresh after edits
    if (engine.selectedNeighborhood) {
      engine.selectedNeighborhood = allNeighborhoods.find(n => n.id === engine.selectedNeighborhood.id) || engine.selectedNeighborhood;
    }
  } catch (err) {
    console.error('Failed to load neighborhoods:', err);
    showToast('Error loading city data');
  }
}

// ==========================================
// 3D CANVAS INTERACTION HANDLERS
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
  } else if (payload.kind === 'APARTMENT') {
    enterApartmentView(payload.id);
  } else if (payload.kind === 'ROOM') {
    enterRoomView(payload.data);
  } else if (payload.kind === 'EXIT_ROOM') {
    navigateBack();
  } else if (payload.kind === 'PROJECT_BOX') {
    openProjectBoxModal(payload.data);
  } else if (payload.kind === 'DEMO_BOX') {
    openDemoBoxModal(payload.data);
  } else if (payload.kind === 'OWNER_NOTES') {
    openOwnerNotesModal(payload.data);
  } else if (payload.kind === 'VISUAL_WORK') {
    openVisualWorkModal(payload.data);
  } else if (payload.kind === 'FURNITURE') {
    showToast(`${payload.title}: ${payload.subtitle}`);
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
  engine.resetCamera(1.0, -140, 0);
  renderCityInspector();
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
  engine.resetCamera(1.0, -150, 20);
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
  engine.viewMode = 'APARTMENT_VIEW';
  engine.resetCamera(1.0, -150, 20);
  window.soundEngine.playDoor();

  renderApartmentInspector(home, resident);
  updateBreadcrumbs();
};

window.enterRoomView = function(room) {
  engine.selectedRoom = room;
  engine.viewMode = 'ROOM_VIEW';
  engine.resetCamera(1.0, -160, 40);
  window.soundEngine.playChime();

  renderRoomInspector(room);
  updateBreadcrumbs();
};

window.navigateBack = function() {
  if (engine.viewMode === 'ROOM_VIEW') {
    engine.selectedRoom = null;
    engine.viewMode = 'APARTMENT_VIEW';
    engine.resetCamera(1.0, -150, 20);
    renderApartmentInspector(engine.selectedApartment, engine.selectedResident);
  } else if (engine.viewMode === 'APARTMENT_VIEW') {
    engine.selectedApartment = null;
    engine.selectedResident = null;
    engine.viewMode = 'NEIGHBORHOOD_VIEW';
    engine.resetCamera(1.0, -150, 20);
    renderNeighborhoodInspector(engine.selectedNeighborhood);
  } else if (engine.viewMode === 'NEIGHBORHOOD_VIEW') {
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
    parts.push(`<span class="crumb-current">🏙️ City View (13 Neighborhoods)</span>`);
  } else {
    parts.push(`<button class="crumb-btn" onclick="goToCityView()">🏙️ City</button>`);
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
  document.getElementById('inspector-badge').textContent = `${totalRes} Sample Residents`;

  const body = document.getElementById('inspector-body');
  body.innerHTML = `
    <div style="font-size:12px;color:#94a3b8;margin-bottom:4px;">
      Click any neighborhood block in the 3D city or select one below to zoom into Neighborhood View:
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

  if (residents.length === 0) {
    body.innerHTML = `
      <div class="card">
        <div style="font-weight:700;margin-bottom:4px;">No sample residents in this neighborhood yet</div>
        <div style="font-size:12px;color:#94a3b8;margin-bottom:10px;">
          ${escapeHtml(n.description)}. Residents are placed into neighborhoods matching their skill profile in Phase 2 onboarding.
        </div>
        <button class="hud-btn primary" onclick="goToCityView()">← Back to City View</button>
      </div>
    `;
    return;
  }

  body.innerHTML = `
    <div style="font-size:12px;color:#94a3b8;">
      ${escapeHtml(n.description)}. Click any resident building to step inside their skill-shaped apartment:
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
      <div style="font-size:12px;color:#94a3b8;margin-bottom:4px;">${escapeHtml(resident.primaryRole)} • ${escapeHtml(resident.homeAddress)}</div>
      <div style="font-size:12px;color:#e2e8f0;">${escapeHtml(resident.bio)}</div>
    </div>
    <div style="font-size:12px;color:#94a3b8;">
      One room for each kind of work ${escapeHtml(resident.displayName)} has done. Click a room to inspect its furniture & shelves:
    </div>
    ${home.rooms.map((room, idx) => {
      const totalProj = (room.shelves || []).reduce((acc, s) => acc + (s.rows || []).length, 0);
      return `
        <div class="card clickable" onclick="enterRoomByIndex(${idx})" style="border-left:4px solid ${room.themeColor};">
          <div style="display:flex;justify-content:space-between;align-items:center;">
            <strong>${room.roomIcon || '🚪'} ${escapeHtml(room.name)}</strong>
            <span class="pill" style="margin:0;">${totalProj} Project(s) • ${(room.shelves || []).length} Shelf(s)</span>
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

  // Shelves HTML (each shelf has up to 3 rows, each row has 3 clickable objects)
  const shelvesHtml = shelves.map(shelf => {
    const rows = shelf.rows || [];
    return `
      <div class="shelf-box">
        <div class="shelf-title">
          <span>📚 ${escapeHtml(shelf.name)}</span>
          <span style="color:#94a3b8;">${rows.length} / 3 rows used</span>
        </div>
        ${rows.length === 0 ? `<div style="font-size:11px;color:#64748b;">Empty shelf</div>` : ''}
        ${rows.map(row => {
          const objs = row.objects || [];
          const projObj = objs[0];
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

  // Visual Works (Posters & Postcards) for Design Rooms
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

  body.innerHTML = shelvesHtml + visualsHtml + furnitureHtml;
}

// Lookup helpers by ID inside current room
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

// ==========================================
// 3 CLICKABLE SHELF OBJECT MODALS + DESIGN VISUALS
// ==========================================
window.openProjectBoxModal = function(obj) {
  document.getElementById('modal-title').textContent = `📦 Project Box — ${obj.title}`;
  const toolsHtml = (obj.tools || []).map(t => `<span class="pill">${escapeHtml(t)}</span>`).join('');

  document.getElementById('modal-body').innerHTML = `
    <div style="margin-bottom:12px;">
      <div style="font-size:11px;color:#94a3b8;text-transform:uppercase;margin-bottom:4px;">Platform Description (Editable by Owner)</div>
      <textarea class="dev-textarea" id="edit-proj-summary" rows="3">${escapeHtml(obj.summary)}</textarea>

      <div style="font-size:11px;color:#94a3b8;text-transform:uppercase;margin-bottom:4px;">What the Owner Contributed (Editable)</div>
      <textarea class="dev-textarea" id="edit-proj-contrib" rows="2">${escapeHtml(obj.ownerContribution)}</textarea>

      <button class="hud-btn green" onclick="saveProjectDescription('${obj.projectId}')">💾 Save Description & Contribution</button>
    </div>

    <div style="margin-bottom:14px;">
      <div style="font-size:11px;color:#94a3b8;text-transform:uppercase;margin-bottom:6px;">Tools & Technologies</div>
      <div>${toolsHtml}</div>
    </div>

    <div style="display:flex;gap:10px;flex-wrap:wrap;border-top:1px solid #334155;padding-top:12px;">
      <a href="${escapeHtml(obj.githubUrl)}" target="_blank" class="hud-btn primary" style="text-decoration:none;">🔗 GitHub Repository</a>
      ${obj.liveUrl ? `<a href="${escapeHtml(obj.liveUrl)}" target="_blank" class="hud-btn green" style="text-decoration:none;">🌐 Live Website</a>` : `<span style="font-size:12px;color:#64748b;align-self:center;">No live website link provided</span>`}
    </div>
  `;
  openDetailModal();
};

window.saveProjectDescription = async function(projectId) {
  const summary = document.getElementById('edit-proj-summary').value;
  const ownerContribution = document.getElementById('edit-proj-contrib').value;
  const res = await fetch(`/api/projects/${projectId}/description`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ summary, ownerContribution })
  });
  if (res.ok) {
    showToast('Project description updated!');
    await reloadCurrentRoomAfterEdit();
    closeDetailModal();
  }
};

window.openDemoBoxModal = function(obj) {
  document.getElementById('modal-title').textContent = `🎬 Demo Box — ${obj.title}`;
  const hasVideo = obj.hasVideo && obj.demoVideoUrl;

  document.getElementById('modal-body').innerHTML = hasVideo ? `
    <p style="margin-bottom:10px;color:#cbd5e1;">Video explanation showing how <strong>${escapeHtml(obj.title)}</strong> works:</p>
    <div style="background:#020617;border:1px solid #334155;border-radius:8px;padding:12px;margin-bottom:12px;">
      <iframe width="100%" height="280" src="${escapeHtml(obj.demoVideoUrl)}" frameborder="0" allowfullscreen style="border-radius:6px;background:#000;"></iframe>
    </div>
    <a href="${escapeHtml(obj.demoVideoUrl)}" target="_blank" class="hud-btn primary" style="text-decoration:none;">🔗 Open Demo Video in New Tab</a>
  ` : `
    <div class="card" style="text-align:center;padding:28px;">
      <div style="font-size:32px;margin-bottom:8px;">🎬</div>
      <div style="font-weight:700;margin-bottom:6px;">No Demo Video Uploaded Yet</div>
      <div style="font-size:12px;color:#94a3b8;">The resident hasn't attached a YouTube or Google Drive walkthrough video for this project yet.</div>
    </div>
  `;
  openDetailModal();
};

window.openOwnerNotesModal = function(obj) {
  document.getElementById('modal-title').textContent = `📝 ${obj.label} — ${obj.title}`;
  document.getElementById('modal-body').innerHTML = `
    <p style="font-size:12px;color:#94a3b8;margin-bottom:10px;">
      This 3rd shelf slot holds the owner's own explanation and can be repurposed to another slot type anytime.
    </p>
    <label style="font-size:11px;color:#94a3b8;text-transform:uppercase;">Slot Purpose (Changeable)</label>
    <select class="dev-select" id="edit-note-slot-type">
      <option value="OWNER_NOTES" ${obj.slotType === 'OWNER_NOTES' ? 'selected' : ''}>Owner's Notes (Personal Explanation)</option>
      <option value="ARCHITECTURE_DECISIONS" ${obj.slotType === 'ARCHITECTURE_DECISIONS' ? 'selected' : ''}>Architecture Notes</option>
      <option value="BENCHMARKS" ${obj.slotType === 'BENCHMARKS' ? 'selected' : ''}>Benchmarks & Metrics</option>
      <option value="LESSONS_LEARNED" ${obj.slotType === 'LESSONS_LEARNED' ? 'selected' : ''}>Lessons Learned</option>
    </select>

    <label style="font-size:11px;color:#94a3b8;text-transform:uppercase;">Notes Content</label>
    <textarea class="dev-textarea" id="edit-owner-notes" rows="4">${escapeHtml(obj.notes)}</textarea>

    <button class="hud-btn gold" onclick="saveOwnerNotes('${obj.projectId}')">💾 Save Slot & Notes</button>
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
