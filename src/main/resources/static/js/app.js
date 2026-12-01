/**
 * DevCity Application Controller
 * Connects PixelWorldEngine to Spring Boot REST APIs:
 * - Neighborhoods & Skill-Shaped Homes
 * - Multimedia Project Dossiers (Source Code, Video, Prototype, Guidelines, Live URL)
 * - 60-Second Guided Ghost Tours
 * - 1v1 Duels, District Battles, Community Bounties, Cosmetic Shop & Mentor Knocks
 */

let engine = null;
let currentDeveloper = null;
let playerProfile = null;
let allDevelopers = [];
let activeArenaTab = 'duels';

document.addEventListener('DOMContentLoaded', () => {
  const canvas = document.getElementById('world-canvas');
  engine = new PixelWorldEngine(canvas);
  engine.start();

  initHUDButtons();
  initChat();
  loadWorldSnapshot();
});

function initHUDButtons() {
  document.getElementById('btn-recruiter').addEventListener('click', () => toggleRecruiterDrawer());
  document.getElementById('btn-close-drawer').addEventListener('click', () => toggleRecruiterDrawer(false));

  document.getElementById('btn-my-apartment').addEventListener('click', () => {
    if (engine.mode === 'OPEN_WORLD') {
      engine.enterApartment('player');
    } else {
      engine.exitApartment();
    }
  });

  const audioBtn = document.getElementById('btn-audio-toggle');
  audioBtn.addEventListener('click', () => {
    const isEnabled = window.soundEngine.toggle();
    audioBtn.textContent = isEnabled ? '🔊' : '🔇';
    showToast(isEnabled ? 'Sound effects enabled' : 'Sound effects muted');
  });
}

function initChat() {
  const form = document.getElementById('chat-form');
  const input = document.getElementById('chat-input');
  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const text = input.value.trim();
    if (!text) return;
    input.value = '';
    try {
      const res = await fetch('/api/world/chat', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ author: engine.player.name, message: text })
      });
      const data = await res.json();
      if (data.chat) renderChatMessages(data.chat);
      window.soundEngine.playInteract();
    } catch (err) {
      console.error('Chat error:', err);
    }
  });
}

async function loadWorldSnapshot() {
  try {
    const [snapRes, devRes] = await Promise.all([
      fetch('/api/world/snapshot'),
      fetch('/api/developers')
    ]);
    const data = await snapRes.json();
    allDevelopers = await devRes.json();

    if (data.buildings) engine.worldBuildings = data.buildings;
    if (data.districts) engine.districts = data.districts;
    if (data.visitors) engine.npcs = data.visitors;
    if (data.chat) renderChatMessages(data.chat);

    playerProfile = allDevelopers.find(d => d.id === 'player') || allDevelopers[0];
    if (!currentDeveloper) currentDeveloper = playerProfile;

    updatePlayerHudStats();
    renderRecruiterDrawer(allDevelopers);
  } catch (err) {
    console.error('Failed to load world snapshot:', err);
  }
}

function updatePlayerHudStats() {
  if (!playerProfile) return;
  document.getElementById('hud-level-badge').textContent = playerProfile.level.toUpperCase();
  document.getElementById('hud-coins').textContent = playerProfile.coins;
  document.getElementById('hud-rep').textContent = playerProfile.reputation;
  document.getElementById('hud-streak').textContent = playerProfile.currentStreakDays;

  const privBtn = document.getElementById('btn-privacy-toggle');
  if (playerProfile.privacy === 'PUBLIC') {
    privBtn.textContent = '🔓 PUBLIC';
  } else if (playerProfile.privacy === 'NEIGHBORS_ONLY') {
    privBtn.textContent = '🏘️ NEIGHBORS';
  } else {
    privBtn.textContent = '🔒 PRIVATE (TOUR)';
  }
}

window.cycleMyPrivacy = async function() {
  if (!playerProfile) return;
  const order = ['PUBLIC', 'NEIGHBORS_ONLY', 'PRIVATE_WITH_GHOST_TOUR'];
  const next = order[(order.indexOf(playerProfile.privacy) + 1) % order.length];
  try {
    const res = await fetch('/api/developers/player/privacy', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ privacy: next })
    });
    playerProfile = await res.json();
    updatePlayerHudStats();
    loadWorldSnapshot();
    const tip = next === 'PUBLIC'
      ? 'Open Door: Anyone can walk in & explore!'
      : next === 'NEIGHBORS_ONLY'
        ? 'Neighbors Only: Restricted to street peers.'
        : 'Private: Locked for casual visits; 60s Ghost Tour active for recruiters!';
    showToast(tip);
  } catch (err) {
    console.error('Privacy update error:', err);
  }
};

function renderChatMessages(chatList) {
  const container = document.getElementById('chat-messages');
  container.innerHTML = '';
  chatList.forEach(item => {
    const el = document.createElement('div');
    el.className = 'chat-entry';
    el.innerHTML = `<span class="chat-author">${escapeHtml(item.author)}:</span> ${escapeHtml(item.text)}`;
    container.appendChild(el);
  });
  container.scrollTop = container.scrollHeight;
}

window.loadApartmentData = async function(developerId, callback) {
  try {
    const [homeRes, devRes] = await Promise.all([
      fetch(`/api/homes/${developerId}`),
      fetch(`/api/developers/${developerId}`)
    ]);
    const homeData = await homeRes.json();
    const devData = await devRes.json();
    currentDeveloper = devData;
    if (callback) callback(homeData, devData);
  } catch (err) {
    console.error('Failed to load apartment:', err);
    showToast('Could not load apartment data');
  }
};

// 60-Second Guided Ghost Tour HUD Banner
window.renderGhostTourBanner = function(tour) {
  const banner = document.getElementById('ghost-tour-banner');
  if (!tour.active || !tour.steps.length) {
    banner.classList.remove('active');
    return;
  }
  banner.classList.add('active');
  const step = tour.steps[tour.currentIndex];
  const remaining = Math.max(0, Math.ceil(tour.maxDuration - tour.totalElapsed));
  const pct = Math.min(100, (tour.totalElapsed / tour.maxDuration) * 100);

  banner.innerHTML = `
    <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:6px;">
      <span style="font-family:var(--font-pixel);font-size:10px;color:#06b6d4;">
        👻 60s GUIDED GHOST TOUR • STOP ${tour.currentIndex + 1}/${tour.steps.length}
      </span>
      <span style="font-family:var(--font-pixel);font-size:10px;color:#fbbf24;">⏱️ ${remaining}s LEFT</span>
    </div>
    <div style="font-size:13px;font-weight:700;color:#fff;margin-bottom:4px;">${escapeHtml(step.headline)}</div>
    <div style="font-size:12px;color:#cbd5e1;margin-bottom:8px;">${escapeHtml(step.narration)}</div>
    <div class="metrics-bar-container" style="height:6px;margin-bottom:10px;">
      <div class="metrics-bar-fill" style="width:${pct}%;background:linear-gradient(90deg,#06b6d4,#a855f7);"></div>
    </div>
    <div style="display:flex;gap:8px;justify-content:flex-end;">
      ${step.projectId ? `<button class="hud-btn green" onclick="openProjectById('${step.projectId}')">📟 INSPECT DOSSIER</button>` : ''}
      <button class="hud-btn" onclick="engine.nextGhostTourStep()">⏭️ NEXT STOP</button>
      <button class="hud-btn gold" onclick="engine.stopGhostTour()">✕ END TOUR</button>
    </div>
  `;
};

window.openProjectById = function(projectId) {
  window.openProjectDossier({ projectId: projectId });
};

// Rich Project Dossier Modal (Source code, Demo video, Prototype, Guidelines, Live Link)
window.openProjectDossier = function(pedestal) {
  window.soundEngine.playInteract();
  const dev = currentDeveloper || playerProfile;
  if (!dev || !dev.projects) return;

  const proj = dev.projects.find(p => p.id === pedestal.projectId) || dev.projects[0];
  if (!proj) return;

  document.getElementById('dossier-terminal-title').textContent = `PORTFOLIO ARTIFACT // ${proj.title.toUpperCase()}`;

  const patternsHtml = proj.designPatternsUsed && proj.designPatternsUsed.length
    ? proj.designPatternsUsed.map(p => `<span class="pattern-pill">🏛️ ${escapeHtml(p)}</span>`).join('')
    : '<span class="tech-pill">Modular OOP</span>';

  const toolsHtml = proj.toolsAndTech
    ? proj.toolsAndTech.map(t => `<span class="tech-pill">${escapeHtml(t)}</span>`).join('')
    : '';

  const html = `
    <div class="dossier-hero">
      <div class="dossier-badge-row">
        <span class="badge badge-active">● ${proj.status || 'ACTIVE'}</span>
        ${proj.featured ? '<span class="badge badge-gold">★ FEATURED</span>' : ''}
        <span class="badge" style="background:#334155;color:#f8fafc">🏠 ROOM: ${proj.roomCategory || 'SERVER_ROOM'}</span>
      </div>
      <div class="dossier-title">${escapeHtml(proj.title)}</div>
      <div style="font-size:12px;color:#94a3b8;">👤 Role: <strong>${escapeHtml(proj.developerRole)}</strong> • Platform: <strong>${escapeHtml(proj.platform)}</strong></div>
    </div>

    <div class="dossier-grid">
      <div class="dossier-card">
        <div class="dossier-card-title"><span>🎯</span> PURPOSE & OVERVIEW</div>
        <p style="margin-bottom:6px;">${escapeHtml(proj.summary)}</p>
        <p style="font-size:12px;color:#94a3b8;">${escapeHtml(proj.purpose)}</p>
      </div>
      <div class="dossier-card">
        <div class="dossier-card-title"><span>📐</span> ARCHITECTURE & PATTERNS</div>
        <p style="font-size:12px;margin-bottom:8px;">${escapeHtml(proj.architectureNotes)}</p>
        <div class="tech-pills">${patternsHtml}</div>
      </div>
    </div>

    <div class="dossier-card">
      <div class="dossier-card-title"><span>💻</span> SOURCE CODE HIGHLIGHT</div>
      <pre class="code-block"><code>${escapeHtml(proj.sourceCodeSnippet || '// Clean modular architecture')}</code></pre>
    </div>

    <div class="dossier-grid">
      <div class="dossier-card">
        <div class="dossier-card-title"><span>🎬</span> VISUALS, PROTOTYPE & GUIDELINES</div>
        <div style="display:flex;flex-wrap:wrap;gap:8px;">
          ${proj.demoVideoUrl ? `<a href="${escapeHtml(proj.demoVideoUrl)}" target="_blank" class="hud-btn purple" style="text-decoration:none;">🎬 DEMO VIDEO</a>` : ''}
          ${proj.prototypeUrl ? `<a href="${escapeHtml(proj.prototypeUrl)}" target="_blank" class="hud-btn" style="text-decoration:none;">🎨 PROTOTYPE</a>` : ''}
          ${proj.guidelinesUrl ? `<a href="${escapeHtml(proj.guidelinesUrl)}" target="_blank" class="hud-btn" style="text-decoration:none;">📖 GUIDELINES</a>` : ''}
          ${proj.demoUrl ? `<a href="${escapeHtml(proj.demoUrl)}" target="_blank" class="hud-btn green" style="text-decoration:none;">🚀 LIVE APP</a>` : ''}
        </div>
      </div>

      <div class="dossier-card">
        <div class="dossier-card-title"><span>🛠️</span> STACK & TEST COVERAGE (${proj.testCoveragePercent}%)</div>
        <div class="tech-pills" style="margin-bottom:8px;">${toolsHtml}</div>
        <div class="metrics-bar-container"><div class="metrics-bar-fill" style="width:${proj.testCoveragePercent}%"></div></div>
      </div>
    </div>

    <div class="dossier-actions">
      <a href="${escapeHtml(proj.repositoryUrl)}" target="_blank" class="hud-btn" style="text-decoration:none;">🔗 SOURCE CODE REPO</a>
      <button class="hud-btn gold" onclick="closeModal('modal-dossier')">✓ CLOSE</button>
    </div>
  `;

  document.getElementById('dossier-content').innerHTML = html;
  openModal('modal-dossier');
};

// Add New Project Modal
window.openAddProjectModal = function() {
  document.getElementById('dossier-terminal-title').textContent = 'ADD PROJECT TO SKILL-SHAPED APARTMENT';
  const html = `
    <p style="font-size:12px;color:#94a3b8;margin-bottom:12px;">
      Add a project with source code, demo video, prototype & guidelines. Your apartment rooms automatically reshape around your stack!
    </p>
    <form id="add-project-form">
      <input class="dev-input" id="proj-title" placeholder="Project Title (e.g., Quantum Cipher Solver)" required>
      <input class="dev-input" id="proj-summary" placeholder="Short Summary" required>
      <select class="dev-select" id="proj-category">
        <option value="SERVER_ROOM">Backend Server Room</option>
        <option value="STUDIO">Frontend & UX Studio</option>
        <option value="LAB">AI & ML Lab</option>
        <option value="VAULT">Security & CTF Vault</option>
        <option value="DOJO">CP & Algorithm Dojo</option>
        <option value="GARAGE">Systems & DevOps Garage</option>
      </select>
      <input class="dev-input" id="proj-tools" placeholder="Tech Stack (comma separated: Java, Spring Boot, Redis)">
      <input class="dev-input" id="proj-repo" placeholder="Source Code Repo URL (https://github.com/...)">
      <input class="dev-input" id="proj-video" placeholder="Demo Video URL (YouTube / Loom)">
      <input class="dev-input" id="proj-live" placeholder="Live Demo URL">
      <textarea class="dev-textarea" id="proj-snippet" rows="3" placeholder="Paste key source code snippet..."></textarea>
      <div class="dossier-actions">
        <button type="submit" class="hud-btn green">➕ SAVE TO APARTMENT</button>
      </div>
    </form>
  `;
  document.getElementById('dossier-content').innerHTML = html;
  openModal('modal-dossier');

  document.getElementById('add-project-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const payload = {
      title: document.getElementById('proj-title').value,
      summary: document.getElementById('proj-summary').value,
      category: document.getElementById('proj-category').value,
      tools: document.getElementById('proj-tools').value || 'Java, Spring Boot',
      repositoryUrl: document.getElementById('proj-repo').value || 'https://github.com',
      demoVideoUrl: document.getElementById('proj-video').value,
      demoUrl: document.getElementById('proj-live').value,
      sourceCodeSnippet: document.getElementById('proj-snippet').value || '// Clean modular solution'
    };
    const res = await fetch('/api/developers/player/projects', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });
    playerProfile = await res.json();
    updatePlayerHudStats();
    loadWorldSnapshot();
    closeModal('modal-dossier');
    window.soundEngine.playLevelUp();
    showToast(`Added "${payload.title}"! Your skill-shaped apartment updated.`);
    if (engine.mode === 'APARTMENT_VIEW' && currentDeveloper.id === 'player') {
      engine.enterApartment('player');
    }
  });
};

// Daily Green Streak & Medals Modal
window.openStreakModal = function(devOverride) {
  const dev = devOverride || currentDeveloper || playerProfile;
  if (!dev) return;

  const grid = (dev.streakGrid && dev.streakGrid.length) ? dev.streakGrid : [1,2,3,4,2,3,4, 2,4,3,1,2,4,3, 4,4,2,3,4,3,2, 3,4,4,4,3,4,4];
  const cellsHtml = grid.map(lvl => `<div class="streak-cell streak-${lvl}" title="Activity level ${lvl}"></div>`).join('');
  const medalsHtml = (dev.medals || []).map(m => `
    <div class="dossier-card" style="margin-bottom:6px;">
      <div style="font-weight:700;color:#fbbf24;">${m.icon} ${escapeHtml(m.title)} <span style="font-size:10px;color:#94a3b8;">(${m.rarity})</span></div>
      <div style="font-size:12px;color:#cbd5e1;">${escapeHtml(m.description)}</div>
    </div>
  `).join('');

  document.getElementById('dossier-terminal-title').textContent = `STREAK & SKILL MEDALS // ${dev.displayName.toUpperCase()}`;
  document.getElementById('dossier-content').innerHTML = `
    <div class="dossier-grid">
      <div class="dossier-card">
        <div class="dossier-card-title">🔥 DAILY STREAK BADGES</div>
        <div style="font-size:22px;font-weight:700;color:#4ade80;">${dev.currentStreakDays} Days Active</div>
        <div style="font-size:12px;color:#94a3b8;">Longest Streak: ${dev.longestStreakDays} days • Problems Solved: ${dev.problemsSolved}</div>
        <div class="streak-grid">${cellsHtml}</div>
      </div>
      <div class="dossier-card">
        <div class="dossier-card-title">🏅 SOCIAL ECONOMY & MENTOR TRUST</div>
        <div style="font-size:15px;margin-bottom:6px;">⭐ Reputation: <strong style="color:#fbbf24;">${dev.reputation}</strong> (Earned by mentoring neighbors)</div>
        <div style="font-size:15px;">🪙 Coins: <strong style="color:#38bdf8;">${dev.coins}</strong> (Cosmetics, 1v1 stakes & bounties only)</div>
      </div>
    </div>
    <div class="dossier-card-title" style="margin-top:6px;">🏆 UNLOCKED SKILL & STREAK MEDALS</div>
    ${medalsHtml}
    <div class="dossier-actions"><button class="hud-btn gold" onclick="closeModal('modal-dossier')">✓ CLOSE</button></div>
  `;
  openModal('modal-dossier');
};

window.openTrophyModal = function(pedestal) {
  window.soundEngine.playChime();
  const dev = currentDeveloper || playerProfile;
  const medal = dev && dev.medals ? (dev.medals.find(m => m.id === pedestal.medalId) || dev.medals[0]) : null;
  if (!medal) return;
  document.getElementById('dossier-terminal-title').textContent = `MEDAL // ${medal.title.toUpperCase()}`;
  document.getElementById('dossier-content').innerHTML = `
    <div style="text-align:center;padding:16px 0;">
      <div style="font-size:48px;">${medal.icon}</div>
      <div style="font-family:var(--font-pixel);font-size:16px;color:#fbbf24;margin:8px 0;">${escapeHtml(medal.title)}</div>
      <span class="badge badge-gold">${medal.rarity} • ${medal.category}</span>
    </div>
    <div class="dossier-card"><p>${escapeHtml(medal.description)}</p><p style="color:#22c55e;font-size:12px;margin-top:6px;">Criteria: ${escapeHtml(medal.criteria)}</p></div>
    <div class="dossier-actions"><button class="hud-btn gold" onclick="closeModal('modal-dossier')">✓ CLOSE</button></div>
  `;
  openModal('modal-dossier');
};

window.openTerminalModal = function(consoleObj) {
  window.soundEngine.playInteract();
  const mode = consoleObj.terminalMode;
  if (mode === 'SCORE_BREAKDOWN') renderScoreModal();
  else if (mode === 'ANTI_CHEAT_AUDIT') renderAntiCheatModal();
  else if (mode === 'MEMENTO_SNAPSHOT') renderMementoModal();
  else if (mode === 'STREAK_AND_MEDALS') openStreakModal(currentDeveloper);
};

// Community Arena Hub: Duels, District Battles, Bounties, Cosmetic Shop, Mentor Knocks
window.openCommunityArena = async function(tab = 'duels') {
  activeArenaTab = tab;
  openModal('modal-arena');
  await refreshArenaContent();
};

async function refreshArenaContent() {
  const container = document.getElementById('arena-content');
  container.innerHTML = '<span style="color:#38bdf8;">Loading DevCity Community Hub...</span>';
  try {
    const [hubRes, devRes] = await Promise.all([
      fetch('/api/community/hub'),
      fetch('/api/developers/player')
    ]);
    const hub = await hubRes.json();
    playerProfile = await devRes.json();
    updatePlayerHudStats();

    const tabsHtml = `
      <div class="tab-bar">
        <button class="tab-btn ${activeArenaTab === 'duels' ? 'active' : ''}" onclick="switchArenaTab('duels')">⚔️ 1v1 DUELS</button>
        <button class="tab-btn ${activeArenaTab === 'events' ? 'active' : ''}" onclick="switchArenaTab('events')">🏙️ DISTRICT BATTLES</button>
        <button class="tab-btn ${activeArenaTab === 'bounties' ? 'active' : ''}" onclick="switchArenaTab('bounties')">📜 BOUNTIES</button>
        <button class="tab-btn ${activeArenaTab === 'shop' ? 'active' : ''}" onclick="switchArenaTab('shop')">🛋️ COSMETIC SHOP</button>
        <button class="tab-btn ${activeArenaTab === 'mentor' ? 'active' : ''}" onclick="switchArenaTab('mentor')">🚪 MENTOR KNOCKS</button>
      </div>
    `;

    let bodyHtml = '';
    if (activeArenaTab === 'duels') {
      bodyHtml = `
        <p style="font-size:12px;color:#94a3b8;margin-bottom:12px;">Stake Coins to enter 1v1 coding, CTF, or system design duels. Winner takes the pot + Reputation!</p>
        ${hub.duels.map(d => `
          <div class="dossier-card">
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:6px;">
              <strong style="color:#38bdf8;">${escapeHtml(d.title)}</strong>
              <span class="badge badge-gold">🪙 Stake: ${d.entryFeeCoins} • Pot: ${d.prizePotCoins}</span>
            </div>
            <div style="font-size:12px;color:#cbd5e1;margin-bottom:8px;">${escapeHtml(d.prompt)}</div>
            <div style="font-size:11px;color:#94a3b8;margin-bottom:8px;">Challenger: ${escapeHtml(d.challengerName)} • Status: <strong>${d.status}</strong></div>
            ${d.status === 'OPEN' ? `
              <div style="display:flex;gap:8px;">
                <input class="dev-input" id="duel-ans-${d.id}" style="margin:0;" placeholder="Write your algorithm / fix approach (min 8 chars)...">
                <button class="hud-btn gold" onclick="submitDuelSolution('${d.id}')">⚔️ DUEL (-${d.entryFeeCoins}🪙)</button>
              </div>
            ` : `<span style="color:#22c55e;font-size:12px;">🏆 Winner: ${escapeHtml(d.opponentName || d.winnerId)}</span>`}
          </div>
        `).join('')}
      `;
    } else if (activeArenaTab === 'events') {
      bodyHtml = `
        <p style="font-size:12px;color:#94a3b8;margin-bottom:12px;">Street-vs-Street Hackathons & CTF Clashes! Spend 35 Coins to unlock district banners & live test perks.</p>
        ${hub.events.map(ev => `
          <div class="dossier-card">
            <div style="display:flex;justify-content:space-between;margin-bottom:8px;">
              <strong style="color:#fbbf24;">${escapeHtml(ev.title)}</strong>
              <span class="badge badge-active">${ev.eventType} • ${ev.status}</span>
            </div>
            <div style="display:flex;justify-content:space-between;font-size:14px;margin-bottom:8px;">
              <span>📍 ${escapeHtml(ev.teamAName)}: <strong style="color:#22c55e;">${ev.scoreA}</strong></span>
              <span>VS</span>
              <span>📍 ${escapeHtml(ev.teamBName)}: <strong style="color:#ec4899;">${ev.scoreB}</strong></span>
            </div>
            <div style="font-size:11px;color:#94a3b8;margin-bottom:8px;">Perks unlocked: ${ev.unlockedPerks.length ? ev.unlockedPerks.join(', ') : 'None yet'}</div>
            <button class="hud-btn purple" onclick="boostCommunityEvent('${ev.id}')">✨ UNLOCK TEAM PERK & BOOST (-35🪙)</button>
          </div>
        `).join('')}
      `;
    } else if (activeArenaTab === 'bounties') {
      bodyHtml = `
        <div class="dossier-card" style="border-color:#fbbf24;">
          <div class="dossier-card-title">📌 SPEND COINS TO POST A COMMUNITY BOUNTY</div>
          <div style="display:grid;grid-template-columns:2fr 1fr 1fr;gap:8px;">
            <input class="dev-input" id="bounty-title" placeholder="Problem title...">
            <input class="dev-input" id="bounty-tag" placeholder="Tag (AI/Backend/CTF)" value="Backend">
            <input class="dev-input" id="bounty-coins" type="number" value="25" min="10">
          </div>
          <input class="dev-input" id="bounty-desc" placeholder="Describe what you're stuck on...">
          <button class="hud-btn gold" onclick="createNewBounty()">POST BOUNTY</button>
        </div>
        ${hub.bounties.map(b => `
          <div class="dossier-card">
            <div style="display:flex;justify-content:space-between;margin-bottom:6px;">
              <strong style="color:#38bdf8;">[${escapeHtml(b.domainTag)}] ${escapeHtml(b.title)}</strong>
              <span class="badge badge-gold">🪙 +${b.coinReward} • ⭐ +${b.reputationReward} Rep</span>
            </div>
            <p style="font-size:12px;color:#cbd5e1;margin-bottom:8px;">${escapeHtml(b.description)}</p>
            <div style="font-size:11px;color:#94a3b8;margin-bottom:6px;">Posted by: ${escapeHtml(b.authorName)} • Status: <strong>${b.status}</strong></div>
            ${b.status === 'OPEN' ? `
              <div style="display:flex;gap:8px;">
                <input class="dev-input" id="bounty-sol-${b.id}" style="margin:0;" placeholder="Submit solution to claim reward...">
                <button class="hud-btn green" onclick="claimBounty('${b.id}')">✓ SOLVE</button>
              </div>
            ` : `<span style="color:#22c55e;font-size:12px;">✓ Solved by ${escapeHtml(b.solvedByName)}</span>`}
          </div>
        `).join('')}
      `;
    } else if (activeArenaTab === 'shop') {
      bodyHtml = `
        <p style="font-size:12px;color:#94a3b8;margin-bottom:12px;">Coins are purely <strong>cosmetic & social</strong> — customize your apartment interior with pixel furniture!</p>
        <div class="dossier-grid">
          ${hub.cosmetics.map(c => {
            const owned = playerProfile.ownedCosmetics && playerProfile.ownedCosmetics.includes(c.id);
            return `
              <div class="dossier-card">
                <div class="dossier-card-title">${escapeHtml(c.name)}</div>
                <p style="font-size:12px;color:#cbd5e1;margin-bottom:10px;">${escapeHtml(c.description)}</p>
                ${owned
                  ? `<span class="badge badge-production">✓ OWNED & PLACED IN HOME</span>`
                  : `<button class="hud-btn gold" onclick="buyCosmeticItem('${c.id}')">🪙 BUY (${c.costCoins} COINS)</button>`}
              </div>
            `;
          }).join('')}
        </div>
      `;
    } else if (activeArenaTab === 'mentor') {
      bodyHtml = `
        <p style="font-size:12px;color:#94a3b8;margin-bottom:12px;">Neighbors knocking for help! Answering a neighbor's question earns <strong>Mentor Reputation ⭐</strong>.</p>
        ${hub.helpRequests.map(r => `
          <div class="dossier-card">
            <div style="display:flex;justify-content:space-between;margin-bottom:6px;">
              <strong style="color:#a855f7;">🚪 ${escapeHtml(r.menteeName)} knocked on ${escapeHtml(r.mentorName)}'s door</strong>
              <span class="badge badge-gold">⭐ +${r.reputationEarned} Rep</span>
            </div>
            <div style="font-size:12px;font-weight:700;margin-bottom:4px;">Topic: ${escapeHtml(r.topic)}</div>
            <p style="font-size:12px;color:#cbd5e1;margin-bottom:8px;">"${escapeHtml(r.question)}"</p>
            ${r.status === 'KNOCKING' ? `
              <div style="display:flex;gap:8px;">
                <input class="dev-input" id="mentor-reply-${r.id}" style="margin:0;" placeholder="Share your mentoring guidance...">
                <button class="hud-btn purple" onclick="answerMentorKnock('${r.id}')">🤝 HELP (+${r.reputationEarned}⭐)</button>
              </div>
            ` : `<div style="font-size:12px;color:#22c55e;">💬 Mentor Reply: "${escapeHtml(r.mentorReply)}"</div>`}
          </div>
        `).join('')}
      `;
    }

    container.innerHTML = tabsHtml + bodyHtml;
  } catch (err) {
    container.innerHTML = `<span style="color:#ef4444;">Error loading hub: ${err.message}</span>`;
  }
}

window.switchArenaTab = function(tab) {
  activeArenaTab = tab;
  refreshArenaContent();
};

window.submitDuelSolution = async function(duelId) {
  const ans = document.getElementById(`duel-ans-${duelId}`).value;
  const res = await fetch(`/api/community/duels/${duelId}/solve`, {
    method: 'POST', headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ playerId: 'player', solution: ans })
  });
  const data = await res.json();
  showToast(data.message);
  if (data.success) window.soundEngine.playLevelUp();
  await loadWorldSnapshot();
  refreshArenaContent();
};

window.boostCommunityEvent = async function(eventId) {
  const res = await fetch(`/api/community/events/${eventId}/boost`, {
    method: 'POST', headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ developerId: 'player', perkName: 'District Neon Banner & Extra Runner' })
  });
  const data = await res.json();
  showToast(data.message);
  if (data.success) window.soundEngine.playChime();
  await loadWorldSnapshot();
  refreshArenaContent();
};

window.createNewBounty = async function() {
  const title = document.getElementById('bounty-title').value;
  const domainTag = document.getElementById('bounty-tag').value;
  const rewardCoins = parseInt(document.getElementById('bounty-coins').value || '25', 10);
  const description = document.getElementById('bounty-desc').value;
  const res = await fetch('/api/community/bounties', {
    method: 'POST', headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ authorId: 'player', title, description, domainTag, rewardCoins })
  });
  const data = await res.json();
  showToast(data.message);
  await loadWorldSnapshot();
  refreshArenaContent();
};

window.claimBounty = async function(bountyId) {
  const sol = document.getElementById(`bounty-sol-${bountyId}`).value;
  const res = await fetch(`/api/community/bounties/${bountyId}/solve`, {
    method: 'POST', headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ solverId: 'player', solution: sol })
  });
  const data = await res.json();
  showToast(data.message);
  if (data.success) window.soundEngine.playLevelUp();
  await loadWorldSnapshot();
  refreshArenaContent();
};

window.buyCosmeticItem = async function(cosmeticId) {
  const res = await fetch('/api/community/cosmetics/buy', {
    method: 'POST', headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ developerId: 'player', cosmeticId })
  });
  const data = await res.json();
  showToast(data.message);
  if (data.success) window.soundEngine.playLevelUp();
  await loadWorldSnapshot();
  refreshArenaContent();
};

window.answerMentorKnock = async function(requestId) {
  const reply = document.getElementById(`mentor-reply-${requestId}`).value;
  const res = await fetch(`/api/community/mentor/${requestId}/answer`, {
    method: 'POST', headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ mentorId: 'player', reply })
  });
  const data = await res.json();
  showToast(data.message);
  if (data.success) window.soundEngine.playChime();
  await loadWorldSnapshot();
  refreshArenaContent();
};

// Knock on Neighbor's Door Modal ([K])
window.openKnockOnDoorModal = function(targetDev) {
  document.getElementById('dossier-terminal-title').textContent = `KNOCK ON DOOR // ${targetDev.name.toUpperCase()}`;
  document.getElementById('dossier-content').innerHTML = `
    <p style="font-size:13px;color:#cbd5e1;margin-bottom:12px;">
      Stuck on a bug or architecture trade-off? Knock on <strong>${escapeHtml(targetDev.name)}</strong>'s door (${escapeHtml(targetDev.districtName || 'DevCity')})! Helping earns Mentor Reputation ⭐.
    </p>
    <form id="knock-form">
      <input class="dev-input" id="knock-topic" placeholder="Topic (e.g., Spring Boot Strategy Pattern / PyTorch Loss)" required>
      <textarea class="dev-textarea" id="knock-question" rows="3" placeholder="Explain where you're stuck..." required></textarea>
      <div class="dossier-actions">
        <button type="submit" class="hud-btn purple">🚪 KNOCK & ASK FOR HELP</button>
      </div>
    </form>
  `;
  openModal('modal-dossier');

  document.getElementById('knock-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const res = await fetch('/api/community/mentor/knock', {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        menteeId: 'player',
        mentorId: targetDev.id,
        topic: document.getElementById('knock-topic').value,
        question: document.getElementById('knock-question').value
      })
    });
    const data = await res.json();
    closeModal('modal-dossier');
    window.soundEngine.playDoor();
    showToast(data.message);
  });
};

// Score, Anti-Cheat, Memento Modals
function renderScoreModal() {
  const dev = currentDeveloper || playerProfile;
  if (!dev || !dev.scoreBreakdown) return;
  const score = dev.scoreBreakdown;
  document.getElementById('score-content').innerHTML = `
    <div style="margin-bottom:14px;">
      <div style="font-family:var(--font-pixel);font-size:13px;color:#38bdf8;">${escapeHtml(dev.displayName)} • ${score.compositeScore.toFixed(1)}/100 (${dev.level})</div>
    </div>
    <div class="dossier-grid">
      <div class="dossier-card"><div class="dossier-card-title">⏱️ CONSISTENCY (${score.consistencyScore.toFixed(0)}/100)</div><div class="metrics-bar-container"><div class="metrics-bar-fill" style="width:${score.consistencyScore}%"></div></div></div>
      <div class="dossier-card"><div class="dossier-card-title">🌐 BREADTH (${score.breadthScore.toFixed(0)}/100)</div><div class="metrics-bar-container"><div class="metrics-bar-fill" style="width:${score.breadthScore}%"></div></div></div>
      <div class="dossier-card"><div class="dossier-card-title">🔬 DEPTH (${score.depthScore.toFixed(0)}/100)</div><div class="metrics-bar-container"><div class="metrics-bar-fill" style="width:${score.depthScore}%"></div></div></div>
      <div class="dossier-card"><div class="dossier-card-title">🤝 TEAMWORK (${score.teamworkScore.toFixed(0)}/100)</div><div class="metrics-bar-container"><div class="metrics-bar-fill" style="width:${score.teamworkScore}%"></div></div></div>
    </div>
    <div class="dossier-card"><pre style="font-family:var(--font-code);font-size:12px;white-space:pre-wrap;">${escapeHtml(score.explanation)}</pre></div>
    <div class="dossier-actions"><button class="hud-btn gold" onclick="closeModal('modal-score')">✓ CLOSE</button></div>
  `;
  openModal('modal-score');
}

function renderAntiCheatModal() {
  document.getElementById('anticheat-content').innerHTML = `
    <p style="color:#94a3b8;font-size:13px;margin-bottom:12px;">Chain-of-Responsibility filters block bot bursts, deflate vendor lockfiles, and enforce daily credit caps.</p>
    <button class="hud-btn gold" onclick="runAntiCheatAuditSimulation()">🚀 EXECUTE ANTI-CHEAT AUDIT</button>
    <div id="anticheat-logs-container" class="dossier-card" style="margin-top:12px;background:#020617;min-height:180px;"><em>Ready to run...</em></div>
    <div class="dossier-actions"><button class="hud-btn gold" onclick="closeModal('modal-anticheat')">✓ CLOSE</button></div>
  `;
  openModal('modal-anticheat');
}

window.runAntiCheatAuditSimulation = async function() {
  const res = await fetch('/api/anti-cheat/simulate');
  const data = await res.json();
  window.soundEngine.playChime();
  document.getElementById('anticheat-logs-container').innerHTML = (data.auditLogs || [])
    .map(log => `<div style="color:${log.includes('Blocked') ? '#ef4444' : log.includes('Deflated') ? '#f59e0b' : '#22c55e'};margin-bottom:4px;">${escapeHtml(log)}</div>`).join('');
};

function renderMementoModal() {
  document.getElementById('memento-content').innerHTML = `
    <p style="color:#94a3b8;font-size:13px;margin-bottom:14px;">Save or restore your skill-shaped apartment layout snapshot via Memento Pattern.</p>
    <div style="display:flex;gap:10px;margin-bottom:14px;">
      <button class="hud-btn gold" onclick="saveLayoutSnapshot()">💾 SAVE SNAPSHOT</button>
      <button class="hud-btn" onclick="restoreLayoutSnapshot()">⏪ RESTORE LATEST</button>
    </div>
    <div id="memento-status-box" class="dossier-card">Ready.</div>
    <div class="dossier-actions"><button class="hud-btn gold" onclick="closeModal('modal-memento')">✓ CLOSE</button></div>
  `;
  openModal('modal-memento');
}

window.saveLayoutSnapshot = async function() {
  const positions = {};
  (engine.interactiveObjects || []).forEach(obj => { positions[obj.id] = [obj.x, obj.y]; });
  const res = await fetch(`/api/memento/${(currentDeveloper || playerProfile).id}/save`, {
    method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(positions)
  });
  const snap = await res.json();
  document.getElementById('memento-status-box').innerHTML = `<span style="color:#22c55e;">✓ Saved ${snap.snapshotId}</span>`;
  showToast('Layout snapshot saved!');
};

window.restoreLayoutSnapshot = async function() {
  const res = await fetch(`/api/memento/${(currentDeveloper || playerProfile).id}/latest`);
  if (res.status === 204) { showToast('No saved snapshot yet'); return; }
  const snap = await res.json();
  showToast(`Restored snapshot ${snap.snapshotId}`);
};

// Recruiter Drawer with Neighborhoods, Privacy Status & 60s Ghost Tour Launch
window.toggleRecruiterDrawer = function(forceState) {
  const drawer = document.getElementById('recruiter-drawer');
  const isOpen = forceState !== undefined ? forceState : !drawer.classList.contains('open');
  if (isOpen) {
    drawer.classList.add('open');
    window.soundEngine.playInteract();
  } else {
    drawer.classList.remove('open');
  }
};

function renderRecruiterDrawer(developers) {
  const container = document.getElementById('drawer-content');
  container.innerHTML = '';

  developers.forEach(dev => {
    const score = dev.scoreBreakdown ? dev.scoreBreakdown.compositeScore.toFixed(1) : '75.0';
    const isPrivate = dev.privacy === 'PRIVATE_WITH_GHOST_TOUR';
    const card = document.createElement('div');
    card.className = 'dossier-card';
    card.innerHTML = `
      <div style="display:flex;justify-content:space-between;align-items:flex-start;margin-bottom:6px;">
        <div>
          <div style="font-family:var(--font-pixel);font-size:11px;color:#38bdf8;">${isPrivate ? '🔒 ' : ''}${escapeHtml(dev.displayName)}</div>
          <div style="font-size:11px;color:#94a3b8;">📍 ${escapeHtml(dev.district)} • ${escapeHtml(dev.primaryRole)}</div>
          <div style="font-size:11px;color:#fbbf24;">${dev.level} • ⭐ ${dev.reputation} Rep • 🔥 ${dev.currentStreakDays}d Streak</div>
        </div>
        <div class="badge badge-gold">${score}/100</div>
      </div>
      <p style="font-size:12px;color:#cbd5e1;margin-bottom:8px;">${escapeHtml(dev.bio)}</p>
      <div style="display:flex;gap:8px;flex-wrap:wrap;">
        <button class="hud-btn gold" style="flex:1;" onclick="launchGhostTour('${dev.id}')">👻 60s GHOST TOUR</button>
        ${!isPrivate || dev.id === 'player'
          ? `<button class="hud-btn" style="flex:1;" onclick="visitDeveloper('${dev.id}')">🏠 WALK INSIDE</button>`
          : `<span class="badge" style="background:#7f1d1d;color:#fecaca;">PRIVATE (TOUR ONLY)</span>`}
      </div>
    `;
    container.appendChild(card);
  });
}

window.visitDeveloper = function(devId) {
  toggleRecruiterDrawer(false);
  engine.enterApartment(devId, false);
};

window.launchGhostTour = function(devId) {
  toggleRecruiterDrawer(false);
  engine.startGhostTour(devId);
};

window.openModal = function(id) {
  const el = document.getElementById(id);
  if (el) el.classList.add('active');
};

window.closeModal = function(id) {
  const el = document.getElementById(id);
  if (el) el.classList.remove('active');
};

window.showToast = function(message) {
  const container = document.getElementById('toast-container');
  if (!container) return;
  const toast = document.createElement('div');
  toast.className = 'toast';
  toast.innerHTML = `<span>⚡</span> <span>${escapeHtml(message)}</span>`;
  container.appendChild(toast);
  setTimeout(() => { toast.remove(); }, 3500);
};

function escapeHtml(str) {
  if (!str) return '';
  return String(str).replace(/[&<>"']/g, m => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  })[m]);
}
