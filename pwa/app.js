(function () {
  'use strict';

  const STORAGE_KEY = 'kids_stories_pwa_v1';

  const SVG = {
    volumeUp: '<svg class="ui-icon" viewBox="0 0 24 24" fill="currentColor"><path d="M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM14 3.23v2.06c2.89.86 5 3.54 5 6.71s-2.11 5.85-5 6.71v2.06c4.01-.91 7-4.49 7-8.77s-2.99-7.86-7-8.77z"/></svg>',
    volumeSm: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="currentColor"><path d="M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM14 3.23v2.06c2.89.86 5 3.54 5 6.71s-2.11 5.85-5 6.71v2.06c4.01-.91 7-4.49 7-8.77s-2.99-7.86-7-8.77z"/></svg>',
    volumeOff: '<svg class="ui-icon" viewBox="0 0 24 24" fill="currentColor"><path d="M16.5 12c0-1.77-1.02-3.29-2.5-4.03v2.21l2.45 2.45c.03-.2.05-.41.05-.63zm2.5 0c0 .94-.2 1.82-.54 2.64l1.51 1.51C20.63 14.91 21 13.5 21 12c0-4.28-2.99-7.86-7-8.77v2.06c2.89.86 5 3.54 5 6.71zM4.27 3L3 4.27 7.73 9H3v6h4l5 5v-6.73l4.25 4.25c-.67.52-1.42.93-2.25 1.18v2.06c1.38-.31 2.63-.95 3.69-1.81L19.73 21 21 19.73l-9-9L4.27 3zM12 4L9.91 6.09 12 8.18V4z"/></svg>',
    play: '<svg class="ui-icon" viewBox="0 0 24 24" fill="currentColor"><path d="M8 5.14v14l11-7-11-7z"/></svg>',
    pause: '<svg class="ui-icon" viewBox="0 0 24 24" fill="currentColor"><rect x="6" y="4" width="4" height="16" rx="1"/><rect x="14" y="4" width="4" height="16" rx="1"/></svg>',
    stop: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="currentColor"><rect x="6" y="6" width="12" height="12" rx="2"/></svg>',
    arrowBack: '<svg class="ui-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><line x1="19" y1="12" x2="5" y2="12"/><polyline points="12 19 5 12 12 5"/></svg>',
    chevronLeft: '<svg class="ui-icon ui-icon-lg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><polyline points="15 18 9 12 15 6"/></svg>',
    chevronRight: '<svg class="ui-icon ui-icon-lg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><polyline points="9 18 15 12 9 6"/></svg>',
    checkCircle: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="currentColor"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>',
    check: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg>',
    starFilled: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="currentColor"><path d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z"/></svg>',
    starOutline: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>',
    close: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>',
    book: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"/><path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"/></svg>',
    sparkle: '<svg class="ui-icon" viewBox="0 0 24 24" fill="currentColor"><path d="M12 2l2.4 7.2L22 12l-7.6 2.8L12 22l-2.4-7.2L2 12l7.6-2.8L12 2z"/></svg>'
  };

  const appEl = document.getElementById('app');
  const brandHomeBtn = document.getElementById('brandHomeBtn');
  const quickAerabBtn = document.getElementById('quickAerabBtn');
  const mobileLangBtn = document.getElementById('mobileLangBtn');
  const muteBtn = document.getElementById('muteBtn');
  const muteIcon = document.getElementById('muteIcon');
  const settingsBtn = document.getElementById('settingsBtn');
  const settingsBackdrop = document.getElementById('settingsBackdrop');
  const closeSettingsBtn = document.getElementById('closeSettingsBtn');
  const aerabToggle = document.getElementById('aerabToggle');
  const darkToggle = document.getElementById('darkToggle');
  const settingsStats = document.getElementById('settingsStats');
  const downloadOfflineBtn = document.getElementById('downloadOfflineBtn');
  const offlineProgressWrap = document.getElementById('offlineProgressWrap');
  const offlineProgressFill = document.getElementById('offlineProgressFill');
  const offlineProgressLabel = document.getElementById('offlineProgressLabel');
  const offlineStatusText = document.getElementById('offlineStatusText');
  const installPwaBtn = document.getElementById('installPwaBtn');
  const iosInstallHint = document.getElementById('iosInstallHint');
  const androidInstallHint = document.getElementById('androidInstallHint');
  const toastEl = document.getElementById('toast');

  let DATA = null;
  let URDU_LETTER_MAP = new Map();
  let ENGLISH_LETTER_MAP = {};
  let deferredInstallPrompt = null;
  let toastTimer = null;

  let currentStoryId = null;
  let currentPageIdx = 0;
  let expandedVocabId = null;
  let activeSparkIdx = null;
  let activeSpeakingKey = null;
  let readToMeStatus = 'idle';
  let touchStartX = null;
  let touchStartY = null;

  function loadState() {
    const prefersDark = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;
    const defaults = {
      lang: 'both',
      aerab: false,
      speed: 1,
      muted: false,
      darkMode: prefersDark,
      filter: 'all',
      readStories: [],
      savedVocab: [],
      quizAnswers: {},
      solvedGames: {},
      stars: 0
    };
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return defaults;
      const parsed = JSON.parse(raw);
      return Object.assign({}, defaults, parsed);
    } catch (_) {
      return defaults;
    }
  }

  const state = loadState();

  function saveState() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch (_) {}
  }

  function showToast(msg) {
    toastEl.textContent = msg;
    toastEl.classList.remove('hidden');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toastEl.classList.add('hidden'), 2600);
  }

  function urduText(plain, withAerab) {
    return (state.aerab && withAerab) ? withAerab : plain;
  }

  function vocabKey(storyId, vocabId) {
    return `${storyId}::${vocabId}`;
  }

  function isVocabSaved(storyId, vocabId) {
    return state.savedVocab.includes(vocabKey(storyId, vocabId));
  }

  function toggleSaveVocab(storyId, vocabId) {
    const key = vocabKey(storyId, vocabId);
    const idx = state.savedVocab.indexOf(key);
    if (idx >= 0) {
      state.savedVocab.splice(idx, 1);
      showToast('Removed from Saved Words');
    } else {
      state.savedVocab.push(key);
      showToast('Word saved for review');
    }
    saveState();
  }

  function addStars(count) {
    state.stars = (state.stars || 0) + count;
    saveState();
    syncHeaderUi();
  }

  function markStoryRead(storyId, silent) {
    if (!state.readStories.includes(storyId)) {
      state.readStories.push(storyId);
      addStars(2);
      saveState();
      if (!silent) showToast('Story completed · +2 Stars');
    }
  }

  // Audio Engine
  const AudioEngine = (function () {
    const audio = new Audio();
    audio.preload = 'auto';
    let token = 0;
    let queue = [];
    let queueIdx = 0;
    let onStepCb = null;
    let onDoneCb = null;
    let isPaused = false;

    function clearHandlers() {
      audio.onended = null;
      audio.onerror = null;
    }

    function stop() {
      token++;
      clearHandlers();
      try {
        audio.pause();
        audio.currentTime = 0;
      } catch (_) {}
      queue = [];
      queueIdx = 0;
      isPaused = false;
      onStepCb = null;
      onDoneCb = null;
      if (readToMeStatus !== 'idle') {
        readToMeStatus = 'idle';
        activeSpeakingKey = null;
        updateSpeakingHighlights();
        updateReadToMeButton();
      } else if (activeSpeakingKey) {
        activeSpeakingKey = null;
        updateSpeakingHighlights();
      }
    }

    function playClip(hash, currentToken) {
      return new Promise((resolve) => {
        if (!hash || state.muted || currentToken !== token) {
          resolve(false);
          return;
        }
        clearHandlers();
        audio.src = `./audio/${hash}.m4a`;
        audio.playbackRate = state.speed || 1;
        let settled = false;
        const finish = (ok) => {
          if (settled) return;
          settled = true;
          clearHandlers();
          resolve(ok);
        };
        audio.onended = () => finish(true);
        audio.onerror = () => finish(false);
        const p = audio.play();
        if (p && typeof p.catch === 'function') {
          p.catch(() => finish(false));
        }
      });
    }

    async function playHash(hash, highlightKey) {
      if (!hash || state.muted) return;
      stop();
      const myToken = token;
      if (highlightKey) {
        activeSpeakingKey = highlightKey;
        updateSpeakingHighlights();
      }
      await playClip(hash, myToken);
      if (myToken === token && highlightKey) {
        activeSpeakingKey = null;
        updateSpeakingHighlights();
      }
    }

    async function playWord(vocab) {
      if (!vocab || state.muted) return;
      const hashes = [];
      if (state.lang === 'en') {
        if (vocab.audioEn) hashes.push(vocab.audioEn);
      } else if (state.lang === 'ur') {
        if (vocab.audioUr) hashes.push(vocab.audioUr);
      } else {
        if (vocab.audioEn) hashes.push(vocab.audioEn);
        if (vocab.audioUr) hashes.push(vocab.audioUr);
      }
      if (!hashes.length) return;
      stop();
      const myToken = token;
      for (let i = 0; i < hashes.length; i++) {
        if (myToken !== token) return;
        await playClip(hashes[i], myToken);
      }
    }

    function playPraise(isComplete) {
      if (!DATA || !DATA.praise || state.muted) return;
      const p = DATA.praise;
      let hash;
      if (state.lang === 'en') {
        hash = isComplete ? p.greatJobEn : p.correctEn;
      } else {
        hash = isComplete ? p.shabashGreatUr : p.shabashUr;
      }
      if (hash) playHash(hash);
    }

    async function runQueue(myToken) {
      while (queueIdx < queue.length && myToken === token && !isPaused) {
        const item = queue[queueIdx];
        if (onStepCb) onStepCb(item, queueIdx);
        await playClip(item.hash, myToken);
        if (myToken !== token || isPaused) return;
        queueIdx++;
      }
      if (myToken === token && !isPaused) {
        const done = onDoneCb;
        queue = [];
        onStepCb = null;
        onDoneCb = null;
        if (done) done();
      }
    }

    function startSequence(items, onStep, onDone) {
      stop();
      if (!items.length || state.muted) {
        if (state.muted) showToast('Sound is muted');
        return;
      }
      const myToken = token;
      queue = items;
      queueIdx = 0;
      isPaused = false;
      onStepCb = onStep;
      onDoneCb = onDone;
      runQueue(myToken);
    }

    function pauseSequence() {
      if (!queue.length || isPaused) return;
      isPaused = true;
      token++;
      clearHandlers();
      try { audio.pause(); } catch (_) {}
      readToMeStatus = 'paused';
      updateReadToMeButton();
    }

    function resumeSequence() {
      if (!queue.length || !isPaused) return;
      isPaused = false;
      readToMeStatus = 'playing';
      updateReadToMeButton();
      const myToken = ++token;
      runQueue(myToken);
    }

    function setSpeed(rate) {
      try { audio.playbackRate = rate; } catch (_) {}
    }

    return {
      stop,
      playHash,
      playWord,
      playPraise,
      startSequence,
      pauseSequence,
      resumeSequence,
      setSpeed
    };
  })();

  function updateSpeakingHighlights() {
    document.querySelectorAll('.sentence-btn[data-speak-key]').forEach((el) => {
      el.classList.toggle('speaking', el.dataset.speakKey === activeSpeakingKey);
    });
  }

  function updateReadToMeButton() {
    const playBtn = document.getElementById('readToMeBtn');
    const stopBtn = document.getElementById('stopReadBtn');
    if (!playBtn) return;
    if (readToMeStatus === 'playing') {
      playBtn.innerHTML = SVG.pause;
      playBtn.setAttribute('aria-label', 'Pause narration');
      if (stopBtn) stopBtn.classList.remove('hidden');
    } else if (readToMeStatus === 'paused') {
      playBtn.innerHTML = SVG.play;
      playBtn.setAttribute('aria-label', 'Resume narration');
      if (stopBtn) stopBtn.classList.remove('hidden');
    } else {
      playBtn.innerHTML = SVG.play;
      playBtn.setAttribute('aria-label', 'Read story aloud');
      if (stopBtn) stopBtn.classList.add('hidden');
    }
  }

  function applyTheme() {
    document.documentElement.setAttribute('data-theme', state.darkMode ? 'dark' : 'light');
    darkToggle.checked = !!state.darkMode;
    const color = state.darkMode ? '#1D2C2E' : '#FFF9F0';
    document.querySelectorAll('meta[name="theme-color"]').forEach((m) => {
      m.setAttribute('content', color);
    });
  }

  function syncHeaderUi() {
    muteIcon.innerHTML = state.muted ? SVG.volumeOff : SVG.volumeUp;
    aerabToggle.checked = !!state.aerab;
    quickAerabBtn.classList.toggle('active', !!state.aerab);
    quickAerabBtn.classList.toggle('hidden', state.lang === 'en');

    if (mobileLangBtn) {
      mobileLangBtn.classList.toggle('urdu-mode', state.lang === 'ur');
      mobileLangBtn.textContent = state.lang === 'both' ? 'EN•اُ' : (state.lang === 'en' ? 'EN' : 'اُردو');
    }

    document.querySelectorAll('.lang-btn').forEach((btn) => {
      btn.classList.toggle('active', btn.dataset.lang === state.lang);
    });
    document.querySelectorAll('.speed-btn').forEach((btn) => {
      btn.classList.toggle('active', Math.abs(parseFloat(btn.dataset.speed) - state.speed) < 0.02);
    });
    renderSettingsStats();
  }

  function renderSettingsStats() {
    if (!DATA) return;
    const total = DATA.stories.length;
    settingsStats.innerHTML = `
      <div class="stat-box">
        <div class="stat-val">${state.readStories.length}/${total}</div>
        <div class="stat-lbl">Stories Read</div>
      </div>
      <div class="stat-box">
        <div class="stat-val">${state.savedVocab.length}</div>
        <div class="stat-lbl">Saved Words</div>
      </div>
      <div class="stat-box">
        <div class="stat-val">${state.stars || 0}</div>
        <div class="stat-lbl">Stars Earned</div>
      </div>
    `;
  }

  function navigateToShelf() {
    AudioEngine.stop();
    currentStoryId = null;
    expandedVocabId = null;
    if (window.location.hash !== '#/' && window.location.hash !== '') {
      window.location.hash = '#/';
    } else {
      renderApp();
    }
  }

  function navigateToStory(storyId) {
    AudioEngine.stop();
    currentStoryId = storyId;
    currentPageIdx = 0;
    expandedVocabId = null;
    activeSparkIdx = null;
    const targetHash = `#/story/${encodeURIComponent(storyId)}`;
    if (window.location.hash !== targetHash) {
      window.location.hash = targetHash;
    } else {
      renderApp();
    }
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  function parseRoute() {
    const hash = window.location.hash || '#/';
    const m = hash.match(/^#\/story\/(.+)$/);
    if (m && DATA) {
      const id = decodeURIComponent(m[1]);
      if (DATA.stories.some((s) => s.id === id)) {
        if (currentStoryId !== id) {
          AudioEngine.stop();
          currentStoryId = id;
          currentPageIdx = 0;
          expandedVocabId = null;
          activeSparkIdx = null;
        }
        return;
      }
    }
    if (currentStoryId !== null) {
      AudioEngine.stop();
      currentStoryId = null;
      expandedVocabId = null;
    }
  }

  function renderApp() {
    if (!DATA) return;
    if (currentStoryId) {
      const story = DATA.stories.find((s) => s.id === currentStoryId);
      if (story) {
        renderReader(story);
        return;
      }
    }
    renderShelf();
  }

  // ==================== STORY SHELF ====================
  function renderShelf() {
    appEl.innerHTML = '';

    const totalStories = DATA.stories.length;
    const readCount = state.readStories.length;
    const pct = totalStories ? Math.round((readCount / totalStories) * 100) : 0;
    const nextStory = DATA.stories.find((s) => !state.readStories.includes(s.id)) || DATA.stories[0];

    const hero = document.createElement('section');
    hero.className = 'hero-banner';

    const bg = document.createElement('img');
    bg.className = 'hero-bg';
    bg.src = `./images/${DATA.heroImage}`;
    bg.alt = '';
    hero.appendChild(bg);

    const scrim = document.createElement('div');
    scrim.className = 'hero-scrim';
    hero.appendChild(scrim);

    const content = document.createElement('div');
    content.className = 'hero-content';

    if (state.lang !== 'ur') {
      const h1 = document.createElement('h1');
      h1.className = 'hero-title-en';
      h1.textContent = 'English & Urdu Stories for Kids';
      content.appendChild(h1);
    }
    if (state.lang !== 'en') {
      const hUr = document.createElement('p');
      hUr.className = 'hero-title-ur urdu';
      hUr.textContent = 'بچوں کی انگریزی اور اُردو کہانیاں';
      content.appendChild(hUr);
    }

    const footer = document.createElement('div');
    footer.className = 'hero-footer';

    const prog = document.createElement('div');
    prog.className = 'hero-progress';
    prog.innerHTML = `
      <div class="progress-track"><div class="progress-fill" style="width:${pct}%"></div></div>
      <div class="hero-progress-label">${readCount} of ${totalStories} stories read · ${state.savedVocab.length} saved words</div>
    `;

    const readBtn = document.createElement('button');
    readBtn.type = 'button';
    readBtn.className = 'hero-read-btn' + (state.lang === 'ur' ? ' urdu' : '');
    readBtn.innerHTML = `${SVG.book}<span>${state.lang === 'ur' ? 'کہانی پڑھیں' : (readCount > 0 ? 'Continue Reading' : 'Start Reading')}</span>`;
    readBtn.addEventListener('click', () => navigateToStory(nextStory.id));

    footer.appendChild(prog);
    if (deferredInstallPrompt) {
      const shelfInstallBtn = document.createElement('button');
      shelfInstallBtn.type = 'button';
      shelfInstallBtn.className = 'secondary-btn';
      shelfInstallBtn.style.background = 'rgba(255,255,255,0.16)';
      shelfInstallBtn.style.borderColor = 'rgba(255,255,255,0.35)';
      shelfInstallBtn.style.color = '#FFFFFF';
      shelfInstallBtn.textContent = 'Install App';
      shelfInstallBtn.addEventListener('click', triggerInstallPrompt);
      footer.appendChild(shelfInstallBtn);
    }
    footer.appendChild(readBtn);
    content.appendChild(footer);
    hero.appendChild(content);
    appEl.appendChild(hero);

    const filters = [
      { id: 'all', en: `All (${totalStories})`, ur: 'سب' },
      { id: 'ISLAMIC', en: 'Islamic', ur: 'اسلامی' },
      { id: 'GENERAL', en: 'Moral Tales', ur: 'سبق آموز' },
      { id: 'saved', en: `Saved Words (${state.savedVocab.length})`, ur: `محفوظ الفاظ (${state.savedVocab.length})` }
    ];

    const filterRow = document.createElement('div');
    filterRow.className = 'filter-row' + (state.lang === 'ur' ? ' rtl-row' : '');
    filters.forEach((f) => {
      const chip = document.createElement('button');
      chip.type = 'button';
      chip.className = 'filter-chip' + (state.filter === f.id ? ' active' : '');
      if (state.lang === 'ur') {
        chip.classList.add('urdu');
        chip.textContent = f.ur;
      } else {
        chip.textContent = f.en;
      }
      chip.addEventListener('click', () => {
        state.filter = f.id;
        expandedVocabId = null;
        saveState();
        renderShelf();
      });
      filterRow.appendChild(chip);
    });
    appEl.appendChild(filterRow);

    if (state.filter === 'saved') {
      renderSavedWordsShelf();
      return;
    }

    const filteredStories = DATA.stories.filter((s) =>
      state.filter === 'all' ? true : s.category === state.filter
    );

    const grid = document.createElement('div');
    grid.className = 'story-grid';

    filteredStories.forEach((story) => {
      const isRead = state.readStories.includes(story.id);
      const card = document.createElement('button');
      card.type = 'button';
      card.className = 'story-card';

      const coverWrap = document.createElement('div');
      coverWrap.className = 'story-cover-wrap';

      const img = document.createElement('img');
      img.className = 'story-cover';
      img.src = `./images/${story.coverImage}`;
      img.alt = story.titleEnglish;
      img.loading = 'lazy';
      coverWrap.appendChild(img);

      const catPill = document.createElement('span');
      catPill.className = 'story-cat-pill' + (state.lang === 'ur' ? ' urdu' : '');
      catPill.textContent = state.lang === 'ur' ? story.categoryUr : story.categoryEn;
      coverWrap.appendChild(catPill);

      if (isRead) {
        const badge = document.createElement('span');
        badge.className = 'story-read-badge';
        badge.innerHTML = SVG.check;
        badge.title = 'Completed';
        coverWrap.appendChild(badge);
      }
      card.appendChild(coverWrap);

      const body = document.createElement('div');
      body.className = 'story-card-body';

      if (state.lang !== 'ur') {
        const tEn = document.createElement('div');
        tEn.className = 'story-card-title-en';
        tEn.textContent = story.titleEnglish;
        body.appendChild(tEn);
      }
      if (state.lang !== 'en') {
        const tUr = document.createElement('div');
        tUr.className = 'story-card-title-ur urdu';
        tUr.textContent = urduText(story.titleUrdu, story.titleUrduAerab);
        body.appendChild(tUr);
      }

      const sub = document.createElement('div');
      sub.className = 'story-card-sub' + (state.lang === 'ur' ? ' urdu' : '');
      sub.textContent = state.lang === 'ur'
        ? `${story.lines.length} صفحات · ${story.vocabulary.length} الفاظ`
        : `${story.lines.length} pages · ${story.vocabulary.length} words`;
      body.appendChild(sub);

      card.appendChild(body);
      card.addEventListener('click', () => navigateToStory(story.id));
      grid.appendChild(card);
    });

    appEl.appendChild(grid);
  }

  function renderSavedWordsShelf() {
    const savedItems = [];
    DATA.stories.forEach((story) => {
      story.vocabulary.forEach((v) => {
        if (isVocabSaved(story.id, v.id)) {
          savedItems.push({ story, vocab: v });
        }
      });
    });

    const wrap = document.createElement('div');
    wrap.className = 'reader-shell';

    const card = document.createElement('section');
    card.className = 'section-card';

    const head = document.createElement('div');
    head.className = 'section-head' + (state.lang === 'ur' ? ' rtl-head' : '');

    const titleGroup = document.createElement('div');
    titleGroup.className = 'section-title-group';
    if (state.lang !== 'ur') {
      const h = document.createElement('h2');
      h.className = 'section-title-en';
      h.textContent = `Saved Words (${savedItems.length})`;
      titleGroup.appendChild(h);
    }
    if (state.lang !== 'en') {
      const u = document.createElement('span');
      u.className = 'section-title-ur urdu';
      u.textContent = 'محفوظ الفاظ';
      titleGroup.appendChild(u);
    }
    head.appendChild(titleGroup);

    if (savedItems.length > 0) {
      const readAllBtn = document.createElement('button');
      readAllBtn.type = 'button';
      readAllBtn.className = 'secondary-btn' + (state.lang === 'ur' ? ' urdu' : '');
      readAllBtn.innerHTML = `${SVG.volumeSm}<span>${state.lang === 'ur' ? 'سب سنیں' : 'Read All'}</span>`;
      readAllBtn.addEventListener('click', () => playVocabList(savedItems.map((i) => i.vocab)));
      head.appendChild(readAllBtn);
    }
    card.appendChild(head);

    if (savedItems.length === 0) {
      const empty = document.createElement('p');
      empty.style.color = 'var(--muted)';
      empty.style.margin = '8px 0';
      empty.textContent = 'Tap the star icon on any word inside a story to save it here for review and games.';
      card.appendChild(empty);
      wrap.appendChild(card);
      appEl.appendChild(wrap);
      return;
    }

    const grid = document.createElement('div');
    grid.className = 'vocab-grid';
    renderVocabItemsIntoGrid(grid, savedItems, () => renderShelf());
    card.appendChild(grid);
    wrap.appendChild(card);

    if (savedItems.length >= 3 && window.KidsGames) {
      const gamesCard = document.createElement('section');
      gamesCard.className = 'section-card';
      mountGamesHub(gamesCard, 'saved', savedItems.map((i) => i.vocab));
      wrap.appendChild(gamesCard);
    }
    appEl.appendChild(wrap);
  }

  // ==================== STORYBOOK READER ====================
  function renderReader(story) {
    appEl.innerHTML = '';

    const readerWrap = document.createElement('div');
    readerWrap.className = 'reader-shell';

    // Header Bar matching Android's exact Back + Title + Golden Play Circle
    const header = document.createElement('div');
    header.className = 'reader-header';

    const backBtn = document.createElement('button');
    backBtn.type = 'button';
    backBtn.className = 'reader-back-btn';
    backBtn.setAttribute('aria-label', 'Back to stories');
    backBtn.innerHTML = SVG.arrowBack;
    backBtn.addEventListener('click', navigateToShelf);

    const titleWrap = document.createElement('div');
    titleWrap.className = 'reader-title-wrap';
    titleWrap.title = 'Tap to hear title';
    titleWrap.addEventListener('click', () => {
      const items = [];
      if (state.lang !== 'ur' && story.titleAudioEn) items.push({ hash: story.titleAudioEn });
      if (state.lang !== 'en' && story.titleAudioUr) items.push({ hash: story.titleAudioUr });
      AudioEngine.startSequence(items);
    });

    const isRead = state.readStories.includes(story.id);
    if (state.lang !== 'ur') {
      const left = document.createElement('div');
      left.className = 'reader-title-left';
      const tEn = document.createElement('div');
      tEn.className = 'reader-title-en';
      tEn.textContent = story.titleEnglish;
      left.appendChild(tEn);
      if (isRead) {
        const chk = document.createElement('span');
        chk.className = 'read-check-icon';
        chk.innerHTML = SVG.checkCircle;
        left.appendChild(chk);
      }
      titleWrap.appendChild(left);
    }
    if (state.lang !== 'en') {
      const tUr = document.createElement('div');
      tUr.className = 'reader-title-ur urdu' + (state.lang === 'ur' ? ' urdu-solo' : '');
      tUr.textContent = urduText(story.titleUrdu, story.titleUrduAerab);
      titleWrap.appendChild(tUr);
    }

    const actions = document.createElement('div');
    actions.className = 'read-me-actions';

    const stopBtn = document.createElement('button');
    stopBtn.type = 'button';
    stopBtn.id = 'stopReadBtn';
    stopBtn.className = 'icon-btn hidden';
    stopBtn.setAttribute('aria-label', 'Stop narration');
    stopBtn.innerHTML = SVG.stop;
    stopBtn.addEventListener('click', () => AudioEngine.stop());

    const readBtn = document.createElement('button');
    readBtn.type = 'button';
    readBtn.id = 'readToMeBtn';
    readBtn.className = 'play-fab';
    readBtn.innerHTML = SVG.play;
    readBtn.addEventListener('click', () => {
      if (readToMeStatus === 'playing') {
        AudioEngine.pauseSequence();
      } else if (readToMeStatus === 'paused') {
        AudioEngine.resumeSequence();
      } else {
        startReadToMe(story);
      }
    });

    actions.appendChild(stopBtn);
    actions.appendChild(readBtn);

    header.appendChild(backBtn);
    header.appendChild(titleWrap);
    header.appendChild(actions);
    readerWrap.appendChild(header);

    // Book Card
    const bookCard = document.createElement('section');
    bookCard.className = 'book-card';
    bookCard.id = 'bookCard';
    renderBookSpread(bookCard, story);
    readerWrap.appendChild(bookCard);

    // New Words
    const vocabCard = document.createElement('section');
    vocabCard.className = 'section-card';
    vocabCard.id = 'vocabSection';
    renderStoryVocabSection(vocabCard, story);
    readerWrap.appendChild(vocabCard);

    // Play & Learn Games Hub
    if (story.vocabulary.length >= 3 && window.KidsGames) {
      const gamesCard = document.createElement('section');
      gamesCard.className = 'section-card';
      mountGamesHub(gamesCard, `story:${story.id}`, story.vocabulary);
      readerWrap.appendChild(gamesCard);
    }

    // Comprehension Quiz
    if (story.quiz) {
      const quizCard = document.createElement('section');
      quizCard.className = 'section-card';
      renderQuizSection(quizCard, story);
      readerWrap.appendChild(quizCard);
    }

    // Talk Together
    if (story.spark) {
      const sparkCard = document.createElement('section');
      sparkCard.className = 'section-card';
      renderSparkSection(sparkCard, story);
      readerWrap.appendChild(sparkCard);
    }

    // Footer Bar
    const footerBar = document.createElement('div');
    footerBar.className = 'story-footer-bar';

    const markBtn = document.createElement('button');
    markBtn.type = 'button';
    markBtn.className = (isRead ? 'secondary-btn' : 'primary-btn') + (state.lang === 'ur' ? ' urdu' : '');
    markBtn.innerHTML = `${SVG.check}<span>${isRead
      ? (state.lang === 'ur' ? 'مکمل ہو گئی' : 'Marked as Read')
      : (state.lang === 'ur' ? 'کہانی مکمل کریں' : 'Mark Story Complete')}</span>`;
    markBtn.addEventListener('click', () => {
      if (!state.readStories.includes(story.id)) {
        markStoryRead(story.id, false);
        AudioEngine.playPraise(true);
        renderReader(story);
      }
    });

    const nextIdx = (DATA.stories.findIndex((s) => s.id === story.id) + 1) % DATA.stories.length;
    const nextStory = DATA.stories[nextIdx];
    const nextBtn = document.createElement('button');
    nextBtn.type = 'button';
    nextBtn.className = 'secondary-btn' + (state.lang === 'ur' ? ' urdu' : '');
    nextBtn.innerHTML = state.lang === 'ur'
      ? `<span>اگلی کہانی: ${urduText(nextStory.titleUrdu, nextStory.titleUrduAerab)}</span>`
      : `<span>Next: ${nextStory.titleEnglish}</span>${SVG.chevronRight}`;
    nextBtn.addEventListener('click', () => navigateToStory(nextStory.id));

    footerBar.appendChild(markBtn);
    footerBar.appendChild(nextBtn);
    readerWrap.appendChild(footerBar);

    appEl.appendChild(readerWrap);
    updateReadToMeButton();
    updateSpeakingHighlights();
  }

  function renderBookSpread(bookCard, story) {
    bookCard.innerHTML = '';
    const totalPages = story.lines.length + 1;
    currentPageIdx = Math.max(0, Math.min(currentPageIdx, totalPages - 1));
    const isMoral = currentPageIdx === story.lines.length;

    const pageEl = document.createElement('div');
    pageEl.className = 'book-page';

    pageEl.addEventListener('touchstart', (e) => {
      if (e.touches.length === 1) {
        touchStartX = e.touches[0].clientX;
        touchStartY = e.touches[0].clientY;
      }
    }, { passive: true });
    pageEl.addEventListener('touchend', (e) => {
      if (touchStartX === null) return;
      const dx = e.changedTouches[0].clientX - touchStartX;
      const dy = e.changedTouches[0].clientY - touchStartY;
      touchStartX = null;
      touchStartY = null;
      if (Math.abs(dx) > 48 && Math.abs(dx) > Math.abs(dy) * 1.2) {
        if (dx < 0 && currentPageIdx < totalPages - 1) {
          currentPageIdx++;
          renderBookSpread(bookCard, story);
        } else if (dx > 0 && currentPageIdx > 0) {
          currentPageIdx--;
          renderBookSpread(bookCard, story);
        }
      }
    }, { passive: true });

    const pageData = isMoral ? story.moral : story.lines[currentPageIdx];
    const keyPrefix = isMoral ? 'moral' : `line-${currentPageIdx}`;
    // Match Android screenshot: Page 1 has text on top & feathered watercolor below, alternating!
    const artOnTop = isMoral || (currentPageIdx % 2 === 1);

    const artWrap = document.createElement('div');
    artWrap.className = 'book-art-wrap';
    artWrap.title = 'Tap picture to hear this page';
    const img = document.createElement('img');
    img.className = 'book-art';
    img.src = `./images/${pageData.image}`;
    img.alt = pageData.english;
    artWrap.appendChild(img);
    artWrap.addEventListener('click', () => narrateSinglePage(pageData, keyPrefix));

    const textBlock = document.createElement('div');
    textBlock.className = 'book-text-block' + (artOnTop ? ' art-top' : '');

    if (isMoral) {
      const badge = document.createElement('div');
      badge.className = 'moral-star-badge';
      badge.innerHTML = SVG.sparkle;
      textBlock.appendChild(badge);

      const lbl = document.createElement('div');
      lbl.style.textAlign = 'center';
      lbl.style.fontWeight = '800';
      lbl.style.color = 'var(--gold)';
      if (state.lang === 'ur') {
        lbl.className = 'urdu';
        lbl.style.fontSize = '1.45rem';
        lbl.textContent = 'کہانی کا سبق';
      } else {
        lbl.style.fontSize = '0.92rem';
        lbl.textContent = 'Story Lesson';
      }
      textBlock.appendChild(lbl);
    }

    if (state.lang !== 'ur') {
      const enBtn = document.createElement('button');
      enBtn.type = 'button';
      enBtn.className = 'sentence-btn';
      enBtn.dataset.speakKey = `${keyPrefix}-en`;

      const enSpan = document.createElement('span');
      enSpan.className = 'sentence-en';
      enSpan.textContent = pageData.english;
      enBtn.appendChild(enSpan);

      const spk = document.createElement('span');
      spk.className = 'speaker-dot';
      spk.innerHTML = SVG.volumeSm;
      enBtn.appendChild(spk);

      enBtn.addEventListener('click', () => AudioEngine.playHash(pageData.audioEn, `${keyPrefix}-en`));
      textBlock.appendChild(enBtn);
    }

    if (state.lang === 'both') {
      const divider = document.createElement('div');
      divider.className = 'book-ornament-divider';
      divider.innerHTML = '<span class="book-ornament-diamond">✦</span>';
      textBlock.appendChild(divider);
    }

    if (state.lang !== 'en') {
      const urBtn = document.createElement('button');
      urBtn.type = 'button';
      urBtn.className = 'sentence-btn urdu-btn';
      urBtn.dataset.speakKey = `${keyPrefix}-ur`;

      const spk = document.createElement('span');
      spk.className = 'speaker-dot';
      spk.innerHTML = SVG.volumeSm;
      urBtn.appendChild(spk);

      const urSpan = document.createElement('span');
      urSpan.className = 'sentence-ur urdu';
      urSpan.textContent = urduText(pageData.urdu, pageData.urduAerab);
      urBtn.appendChild(urSpan);

      urBtn.addEventListener('click', () => AudioEngine.playHash(pageData.audioUr, `${keyPrefix}-ur`));
      textBlock.appendChild(urBtn);
    }

    if (artOnTop) {
      pageEl.appendChild(artWrap);
      pageEl.appendChild(textBlock);
    } else {
      pageEl.appendChild(textBlock);
      pageEl.appendChild(artWrap);
    }

    bookCard.appendChild(pageEl);

    // Controls matching Android's sleek bottom bar
    const controls = document.createElement('div');
    controls.className = 'book-controls';

    const prevBtn = document.createElement('button');
    prevBtn.type = 'button';
    prevBtn.className = 'page-nav-btn';
    prevBtn.setAttribute('aria-label', 'Previous page');
    prevBtn.innerHTML = SVG.chevronLeft;
    prevBtn.disabled = currentPageIdx === 0;
    prevBtn.addEventListener('click', () => {
      if (currentPageIdx > 0) {
        currentPageIdx--;
        renderBookSpread(bookCard, story);
      }
    });

    const dotsWrap = document.createElement('div');
    dotsWrap.className = 'page-dots-wrap';

    const dots = document.createElement('div');
    dots.className = 'page-dots';
    for (let i = 0; i < totalPages; i++) {
      const dot = document.createElement('button');
      dot.type = 'button';
      dot.className = 'page-dot';
      if (i === currentPageIdx) dot.classList.add('active');
      else if (i === totalPages - 1) dot.classList.add('moral');
      else if (i < currentPageIdx) dot.classList.add('visited');
      dot.setAttribute('aria-label', i === totalPages - 1 ? 'Lesson page' : `Page ${i + 1}`);
      dot.addEventListener('click', () => {
        currentPageIdx = i;
        renderBookSpread(bookCard, story);
      });
      dots.appendChild(dot);
    }

    const counter = document.createElement('div');
    counter.className = 'page-counter' + (state.lang === 'ur' ? ' urdu' : '');
    counter.textContent = isMoral
      ? (state.lang === 'ur' ? 'کہانی کا سبق' : 'Story Lesson')
      : (state.lang === 'ur' ? `صفحہ ${currentPageIdx + 1} از ${totalPages}` : `Page ${currentPageIdx + 1} of ${totalPages}`);

    dotsWrap.appendChild(dots);
    dotsWrap.appendChild(counter);

    const nextBtn = document.createElement('button');
    nextBtn.type = 'button';
    nextBtn.className = 'page-nav-btn primary-nav';
    nextBtn.setAttribute('aria-label', 'Next page');
    nextBtn.innerHTML = SVG.chevronRight;
    nextBtn.disabled = currentPageIdx === totalPages - 1;
    nextBtn.addEventListener('click', () => {
      if (currentPageIdx < totalPages - 1) {
        currentPageIdx++;
        renderBookSpread(bookCard, story);
        if (currentPageIdx === totalPages - 1) {
          markStoryRead(story.id, true);
        }
      }
    });

    controls.appendChild(prevBtn);
    controls.appendChild(dotsWrap);
    controls.appendChild(nextBtn);
    bookCard.appendChild(controls);

    updateSpeakingHighlights();
  }

  function narrateSinglePage(pageData, keyPrefix) {
    const items = [];
    if (state.lang !== 'ur' && pageData.audioEn) {
      items.push({ hash: pageData.audioEn, key: `${keyPrefix}-en` });
    }
    if (state.lang !== 'en' && pageData.audioUr) {
      items.push({ hash: pageData.audioUr, key: `${keyPrefix}-ur` });
    }
    AudioEngine.startSequence(
      items,
      (item) => {
        activeSpeakingKey = item.key;
        updateSpeakingHighlights();
      },
      () => {
        activeSpeakingKey = null;
        updateSpeakingHighlights();
      }
    );
  }

  function startReadToMe(story) {
    const items = [];
    for (let i = currentPageIdx; i < story.lines.length; i++) {
      const line = story.lines[i];
      if (state.lang !== 'ur' && line.audioEn) {
        items.push({ hash: line.audioEn, pageIdx: i, key: `line-${i}-en` });
      }
      if (state.lang !== 'en' && line.audioUr) {
        items.push({ hash: line.audioUr, pageIdx: i, key: `line-${i}-ur` });
      }
    }
    const moralIdx = story.lines.length;
    if (state.lang !== 'ur' && story.moral.audioEn) {
      items.push({ hash: story.moral.audioEn, pageIdx: moralIdx, key: 'moral-en' });
    }
    if (state.lang !== 'en' && story.moral.audioUr) {
      items.push({ hash: story.moral.audioUr, pageIdx: moralIdx, key: 'moral-ur' });
    }

    if (!items.length) return;
    readToMeStatus = 'playing';
    updateReadToMeButton();

    AudioEngine.startSequence(
      items,
      (item) => {
        activeSpeakingKey = item.key;
        if (currentPageIdx !== item.pageIdx) {
          currentPageIdx = item.pageIdx;
          const bookCard = document.getElementById('bookCard');
          if (bookCard) renderBookSpread(bookCard, story);
        } else {
          updateSpeakingHighlights();
        }
      },
      () => {
        readToMeStatus = 'idle';
        activeSpeakingKey = null;
        updateReadToMeButton();
        updateSpeakingHighlights();
        markStoryRead(story.id, false);
        AudioEngine.playPraise(true);
      }
    );
  }

  // ==================== NEW WORDS & INLINE DETAIL ====================
  function renderStoryVocabSection(card, story) {
    card.innerHTML = '';

    const head = document.createElement('div');
    head.className = 'section-head' + (state.lang === 'ur' ? ' rtl-head' : '');

    const titleGroup = document.createElement('div');
    titleGroup.className = 'section-title-group';
    if (state.lang !== 'ur') {
      const h = document.createElement('h2');
      h.className = 'section-title-en';
      h.textContent = 'New Words';
      titleGroup.appendChild(h);
    }
    if (state.lang !== 'en') {
      const u = document.createElement('span');
      u.className = 'section-title-ur urdu';
      u.textContent = 'نئے الفاظ';
      titleGroup.appendChild(u);
    }

    const readAllBtn = document.createElement('button');
    readAllBtn.type = 'button';
    readAllBtn.className = 'secondary-btn' + (state.lang === 'ur' ? ' urdu' : '');
    readAllBtn.innerHTML = `${SVG.volumeSm}<span>${state.lang === 'ur' ? 'سب سنیں' : 'Read All'}</span>`;
    readAllBtn.addEventListener('click', () => playVocabList(story.vocabulary));

    head.appendChild(titleGroup);
    head.appendChild(readAllBtn);
    card.appendChild(head);

    const grid = document.createElement('div');
    grid.className = 'vocab-grid';
    const items = story.vocabulary.map((v) => ({ story, vocab: v }));
    renderVocabItemsIntoGrid(grid, items, () => renderStoryVocabSection(card, story));
    card.appendChild(grid);
  }

  function playVocabList(vocabs) {
    const items = [];
    vocabs.forEach((v) => {
      if (state.lang !== 'ur' && v.audioEn) items.push({ hash: v.audioEn });
      if (state.lang !== 'en' && v.audioUr) items.push({ hash: v.audioUr });
    });
    AudioEngine.startSequence(items);
  }

  function renderVocabItemsIntoGrid(grid, items, rerender) {
    grid.innerHTML = '';

    items.forEach(({ story, vocab }) => {
      const fullId = vocabKey(story.id, vocab.id);
      const isSelected = expandedVocabId === fullId;
      const isSaved = isVocabSaved(story.id, vocab.id);

      const chip = document.createElement('div');
      chip.className = 'vocab-chip' + (isSelected ? ' selected' : '') + (state.lang === 'ur' ? ' urdu-only-chip' : '');
      chip.setAttribute('role', 'button');
      chip.setAttribute('tabindex', '0');

      const top = document.createElement('div');
      top.className = 'vocab-chip-top';

      const em = document.createElement('span');
      em.className = 'vocab-emoji';
      em.textContent = vocab.emoji;

      const starBtn = document.createElement('button');
      starBtn.type = 'button';
      starBtn.className = 'bookmark-btn' + (isSaved ? ' saved' : '');
      starBtn.setAttribute('aria-label', isSaved ? 'Remove saved word' : 'Save word');
      starBtn.innerHTML = isSaved ? SVG.starFilled : SVG.starOutline;
      starBtn.addEventListener('click', (e) => {
        e.stopPropagation();
        toggleSaveVocab(story.id, vocab.id);
        rerender();
      });

      top.appendChild(em);
      top.appendChild(starBtn);
      chip.appendChild(top);

      if (state.lang !== 'ur') {
        const en = document.createElement('div');
        en.className = 'vocab-en';
        en.textContent = vocab.english;
        chip.appendChild(en);
      }
      if (state.lang !== 'en') {
        const ur = document.createElement('div');
        ur.className = 'vocab-ur urdu';
        ur.textContent = urduText(vocab.urdu, vocab.urduAerab);
        chip.appendChild(ur);
      }

      const openWord = () => {
        if (expandedVocabId === fullId) {
          expandedVocabId = null;
          rerender();
        } else {
          expandedVocabId = fullId;
          AudioEngine.playWord(vocab);
          rerender();
          requestAnimationFrame(() => {
            const detailEl = grid.querySelector('.vocab-detail-card');
            if (detailEl) {
              detailEl.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
            }
          });
        }
      };

      chip.addEventListener('click', openWord);
      chip.addEventListener('keydown', (e) => {
        if (e.key === 'Enter' || e.key === ' ') {
          e.preventDefault();
          openWord();
        }
      });

      grid.appendChild(chip);

      if (isSelected) {
        const detail = buildVocabDetailCard(vocab, () => {
          expandedVocabId = null;
          rerender();
        });
        grid.appendChild(detail);
      }
    });
  }

  function buildVocabDetailCard(vocab, onClose) {
    const detail = document.createElement('div');
    detail.className = 'vocab-detail-card';

    const head = document.createElement('div');
    head.className = 'vocab-detail-head';

    const words = document.createElement('div');
    words.className = 'vocab-detail-words';

    const em = document.createElement('span');
    em.style.fontSize = '2rem';
    em.textContent = vocab.emoji;
    words.appendChild(em);

    if (state.lang !== 'ur') {
      const en = document.createElement('span');
      en.className = 'vocab-detail-en';
      en.textContent = vocab.english;
      words.appendChild(en);
    }
    if (state.lang !== 'en') {
      const ur = document.createElement('span');
      ur.className = 'vocab-detail-ur urdu';
      ur.textContent = urduText(vocab.urdu, vocab.urduAerab);
      words.appendChild(ur);
    }
    if (vocab.romanHint && state.lang !== 'ur') {
      const hint = document.createElement('span');
      hint.className = 'roman-hint';
      hint.textContent = `(${vocab.romanHint})`;
      words.appendChild(hint);
    }

    const headBtns = document.createElement('div');
    headBtns.style.display = 'flex';
    headBtns.style.gap = '6px';

    const playBtn = document.createElement('button');
    playBtn.type = 'button';
    playBtn.className = 'primary-btn' + (state.lang === 'ur' ? ' urdu' : '');
    playBtn.innerHTML = `${SVG.volumeSm}<span>${state.lang === 'ur' ? 'سنیں' : 'Hear'}</span>`;
    playBtn.addEventListener('click', () => AudioEngine.playWord(vocab));

    const closeBtn = document.createElement('button');
    closeBtn.type = 'button';
    closeBtn.className = 'icon-btn';
    closeBtn.setAttribute('aria-label', 'Close word details');
    closeBtn.innerHTML = SVG.close;
    closeBtn.addEventListener('click', onClose);

    headBtns.appendChild(playBtn);
    headBtns.appendChild(closeBtn);
    head.appendChild(words);
    head.appendChild(headBtns);
    detail.appendChild(head);

    // Urdu Letters (RTL)
    if (state.lang !== 'en' && Array.isArray(vocab.urduLetters) && vocab.urduLetters.length > 0) {
      const urWrap = document.createElement('div');
      const lbl = document.createElement('div');
      lbl.className = 'letters-block-label' + (state.lang === 'ur' ? ' urdu' : '');
      lbl.textContent = state.lang === 'ur' ? 'حروف کی آوازیں (ہر حرف پر ٹیپ کریں)' : 'Urdu Letters (tap each letter)';
      urWrap.appendChild(lbl);

      const row = document.createElement('div');
      row.className = 'letters-row rtl-letters';
      vocab.urduLetters.forEach((glyph) => {
        const meta = URDU_LETTER_MAP.get(glyph);
        const tile = document.createElement('button');
        tile.type = 'button';
        tile.className = 'letter-tile';

        const g = document.createElement('span');
        g.className = 'letter-glyph-ur';
        g.textContent = glyph;
        tile.appendChild(g);

        if (meta && meta.romanName && state.lang !== 'ur') {
          const sub = document.createElement('span');
          sub.className = 'letter-sub';
          sub.textContent = meta.romanName;
          tile.appendChild(sub);
        }

        tile.addEventListener('click', () => {
          tile.classList.add('active-tile');
          setTimeout(() => tile.classList.remove('active-tile'), 520);
          if (meta && meta.audio) AudioEngine.playHash(meta.audio);
        });
        row.appendChild(tile);
      });
      urWrap.appendChild(row);
      detail.appendChild(urWrap);
    }

    // English Letters (LTR)
    if (state.lang !== 'ur' && Array.isArray(vocab.englishLetters) && vocab.englishLetters.length > 0) {
      const enWrap = document.createElement('div');
      const lbl = document.createElement('div');
      lbl.className = 'letters-block-label';
      lbl.textContent = 'English Spelling (tap each letter)';
      enWrap.appendChild(lbl);

      const row = document.createElement('div');
      row.className = 'letters-row';
      vocab.englishLetters.forEach((ch) => {
        const hash = ENGLISH_LETTER_MAP[String(ch).toUpperCase()];
        const tile = document.createElement('button');
        tile.type = 'button';
        tile.className = 'letter-tile';

        const g = document.createElement('span');
        g.className = 'letter-glyph-en';
        g.textContent = ch;
        tile.appendChild(g);

        tile.addEventListener('click', () => {
          tile.classList.add('active-tile');
          setTimeout(() => tile.classList.remove('active-tile'), 520);
          if (hash) AudioEngine.playHash(hash);
        });
        row.appendChild(tile);
      });
      enWrap.appendChild(row);
      detail.appendChild(enWrap);
    }

    // Example Sentence
    if (vocab.exampleEnglish || vocab.exampleUrdu) {
      const ex = document.createElement('div');
      ex.className = 'detail-callout';
      const lbl = document.createElement('div');
      lbl.className = 'letters-block-label' + (state.lang === 'ur' ? ' urdu' : '');
      lbl.textContent = state.lang === 'ur' ? 'مثال' : 'Example Sentence';
      ex.appendChild(lbl);

      if (state.lang !== 'ur' && vocab.exampleEnglish) {
        const b = document.createElement('button');
        b.type = 'button';
        b.className = 'sentence-btn';
        const t = document.createElement('span');
        t.style.fontWeight = '700';
        t.textContent = vocab.exampleEnglish;
        b.appendChild(t);
        const s = document.createElement('span');
        s.className = 'speaker-dot';
        s.innerHTML = SVG.volumeSm;
        b.appendChild(s);
        b.addEventListener('click', () => AudioEngine.playHash(vocab.exampleAudioEn));
        ex.appendChild(b);
      }
      if (state.lang !== 'en' && vocab.exampleUrdu) {
        const b = document.createElement('button');
        b.type = 'button';
        b.className = 'sentence-btn urdu-btn';
        const s = document.createElement('span');
        s.className = 'speaker-dot';
        s.innerHTML = SVG.volumeSm;
        b.appendChild(s);
        const t = document.createElement('span');
        t.className = 'urdu';
        t.style.fontSize = '1.5rem';
        t.textContent = urduText(vocab.exampleUrdu, vocab.exampleUrduAerab);
        b.appendChild(t);
        b.addEventListener('click', () => AudioEngine.playHash(vocab.exampleAudioUr));
        ex.appendChild(b);
      }
      detail.appendChild(ex);
    }

    // Word Origin
    if (vocab.originEnglish || vocab.originUrdu) {
      const org = document.createElement('div');
      org.className = 'detail-callout';
      const lbl = document.createElement('div');
      lbl.className = 'letters-block-label' + (state.lang === 'ur' ? ' urdu' : '');
      lbl.textContent = state.lang === 'ur' ? 'لفظ کی کہانی' : 'Word Story & Meaning';
      org.appendChild(lbl);

      if (state.lang !== 'ur' && vocab.originEnglish) {
        const b = document.createElement('button');
        b.type = 'button';
        b.className = 'sentence-btn';
        const t = document.createElement('span');
        t.style.fontSize = '0.92rem';
        t.textContent = vocab.meaningEnglish
          ? `${vocab.meaningEnglish} — ${vocab.originEnglish}`
          : vocab.originEnglish;
        b.appendChild(t);
        const s = document.createElement('span');
        s.className = 'speaker-dot';
        s.innerHTML = SVG.volumeSm;
        b.appendChild(s);
        b.addEventListener('click', () => AudioEngine.playHash(vocab.originAudioEn));
        org.appendChild(b);
      }
      if (state.lang !== 'en' && vocab.originUrdu) {
        const b = document.createElement('button');
        b.type = 'button';
        b.className = 'sentence-btn urdu-btn';
        const s = document.createElement('span');
        s.className = 'speaker-dot';
        s.innerHTML = SVG.volumeSm;
        b.appendChild(s);
        const t = document.createElement('span');
        t.className = 'urdu';
        t.style.fontSize = '1.4rem';
        t.textContent = vocab.meaningUrdu
          ? `${vocab.meaningUrdu} — ${vocab.originUrdu}`
          : vocab.originUrdu;
        b.appendChild(t);
        b.addEventListener('click', () => AudioEngine.playHash(vocab.originAudioUr));
        org.appendChild(b);
      }
      detail.appendChild(org);
    }

    return detail;
  }

  function mountGamesHub(container, hubKey, words) {
    const solved = state.solvedGames[hubKey] || [];
    window.KidsGames.renderHub(container, {
      hubKey,
      words,
      lang: state.lang,
      aerab: state.aerab,
      urduLetterMap: URDU_LETTER_MAP,
      englishLetterMap: ENGLISH_LETTER_MAP,
      praise: DATA.praise,
      solvedGames: solved,
      onGameSolved: (key, gameId) => {
        if (!Array.isArray(state.solvedGames[key])) {
          state.solvedGames[key] = [];
        }
        if (!state.solvedGames[key].includes(gameId)) {
          state.solvedGames[key].push(gameId);
          addStars(1);
          showToast('+1 Star earned');
        }
        saveState();
      },
      playWord: (v) => AudioEngine.playWord(v),
      playHash: (h) => AudioEngine.playHash(h),
      playPraise: (isComplete) => AudioEngine.playPraise(isComplete)
    });
  }

  // ==================== QUIZ ====================
  function renderQuizSection(card, story) {
    card.innerHTML = '';
    const quiz = story.quiz;
    const savedAns = state.quizAnswers[story.id];

    const head = document.createElement('div');
    head.className = 'section-head' + (state.lang === 'ur' ? ' rtl-head' : '');
    const titleGroup = document.createElement('div');
    titleGroup.className = 'section-title-group';
    if (state.lang !== 'ur') {
      const h = document.createElement('h3');
      h.className = 'section-title-en';
      h.textContent = 'Quick Quiz';
      titleGroup.appendChild(h);
    }
    if (state.lang !== 'en') {
      const u = document.createElement('span');
      u.className = 'section-title-ur urdu';
      u.textContent = 'چھوٹا سوال';
      titleGroup.appendChild(u);
    }
    head.appendChild(titleGroup);
    card.appendChild(head);

    if (state.lang !== 'ur') {
      const pEn = document.createElement('button');
      pEn.type = 'button';
      pEn.className = 'sentence-btn';
      const sp = document.createElement('span');
      sp.style.fontWeight = '800';
      sp.textContent = quiz.promptEnglish;
      pEn.appendChild(sp);
      const s = document.createElement('span');
      s.className = 'speaker-dot';
      s.innerHTML = SVG.volumeSm;
      pEn.appendChild(s);
      pEn.addEventListener('click', () => AudioEngine.playHash(quiz.promptAudioEn));
      card.appendChild(pEn);
    }
    if (state.lang !== 'en') {
      const pUr = document.createElement('button');
      pUr.type = 'button';
      pUr.className = 'sentence-btn urdu-btn';
      const s = document.createElement('span');
      s.className = 'speaker-dot';
      s.innerHTML = SVG.volumeSm;
      pUr.appendChild(s);
      const sp = document.createElement('span');
      sp.className = 'urdu';
      sp.style.fontSize = '1.55rem';
      sp.style.flex = '1';
      sp.textContent = urduText(quiz.promptUrdu, quiz.promptUrduAerab);
      pUr.appendChild(sp);
      pUr.addEventListener('click', () => AudioEngine.playHash(quiz.promptAudioUr));
      card.appendChild(pUr);
    }

    const optsWrap = document.createElement('div');
    optsWrap.className = 'quiz-options';

    const count = Math.max(quiz.optionsEnglish.length, quiz.optionsUrdu.length);
    for (let i = 0; i < count; i++) {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'quiz-option';
      if (savedAns === i) {
        btn.classList.add(i === quiz.correctIndex ? 'correct' : 'wrong');
      }

      if (state.lang !== 'ur' && quiz.optionsEnglish[i]) {
        const en = document.createElement('span');
        en.style.fontWeight = '800';
        en.textContent = quiz.optionsEnglish[i];
        btn.appendChild(en);
      }
      if (state.lang !== 'en' && quiz.optionsUrdu[i]) {
        const ur = document.createElement('span');
        ur.className = 'urdu';
        ur.style.fontSize = '1.45rem';
        ur.style.textAlign = 'right';
        ur.textContent = urduText(quiz.optionsUrdu[i], quiz.optionsUrduAerab && quiz.optionsUrduAerab[i]);
        btn.appendChild(ur);
      }

      btn.addEventListener('click', () => {
        const prevCorrect = state.quizAnswers[story.id] === quiz.correctIndex;
        state.quizAnswers[story.id] = i;
        saveState();
        if (i === quiz.correctIndex) {
          if (!prevCorrect) {
            addStars(1);
            showToast('Correct · +1 Star');
          }
          const h = state.lang === 'en' ? DATA.praise.correctEn : DATA.praise.shabashCorrectUr;
          AudioEngine.playHash(h);
        } else {
          showToast('Almost! Try another answer.');
        }
        renderQuizSection(card, story);
      });
      optsWrap.appendChild(btn);
    }
    card.appendChild(optsWrap);
  }

  // ==================== TALK TOGETHER ====================
  function renderSparkSection(card, story) {
    card.innerHTML = '';
    const spark = story.spark;

    const head = document.createElement('div');
    head.className = 'section-head' + (state.lang === 'ur' ? ' rtl-head' : '');
    const titleGroup = document.createElement('div');
    titleGroup.className = 'section-title-group';
    if (state.lang !== 'ur') {
      const h = document.createElement('h3');
      h.className = 'section-title-en';
      h.textContent = 'Talk Together';
      titleGroup.appendChild(h);
    }
    if (state.lang !== 'en') {
      const u = document.createElement('span');
      u.className = 'section-title-ur urdu';
      u.textContent = 'مل کر بات کریں';
      titleGroup.appendChild(u);
    }
    head.appendChild(titleGroup);
    card.appendChild(head);

    if (state.lang !== 'ur') {
      const qEn = document.createElement('button');
      qEn.type = 'button';
      qEn.className = 'sentence-btn';
      const sp = document.createElement('span');
      sp.style.fontWeight = '800';
      sp.textContent = spark.questionEn;
      qEn.appendChild(sp);
      const s = document.createElement('span');
      s.className = 'speaker-dot';
      s.innerHTML = SVG.volumeSm;
      qEn.appendChild(s);
      qEn.addEventListener('click', () => AudioEngine.playHash(spark.questionAudioEn));
      card.appendChild(qEn);
    }
    if (state.lang !== 'en') {
      const qUr = document.createElement('button');
      qUr.type = 'button';
      qUr.className = 'sentence-btn urdu-btn';
      const s = document.createElement('span');
      s.className = 'speaker-dot';
      s.innerHTML = SVG.volumeSm;
      qUr.appendChild(s);
      const sp = document.createElement('span');
      sp.className = 'urdu';
      sp.style.fontSize = '1.55rem';
      sp.style.flex = '1';
      sp.textContent = urduText(spark.questionUr, spark.questionUrAerab);
      qUr.appendChild(sp);
      qUr.addEventListener('click', () => AudioEngine.playHash(spark.questionAudioUr));
      card.appendChild(qUr);
    }

    const choicesWrap = document.createElement('div');
    choicesWrap.className = 'spark-choices';

    spark.choices.forEach((choice, idx) => {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'quiz-option';
      if (activeSparkIdx === idx) btn.classList.add('correct');

      if (state.lang !== 'ur') {
        const en = document.createElement('span');
        en.style.fontWeight = '800';
        en.textContent = `${choice.emoji} ${choice.labelEn}`;
        btn.appendChild(en);
      }
      if (state.lang !== 'en') {
        const ur = document.createElement('span');
        ur.className = 'urdu';
        ur.style.fontSize = '1.45rem';
        ur.style.textAlign = 'right';
        ur.textContent = urduText(choice.labelUr, choice.labelUrAerab);
        btn.appendChild(ur);
      }

      btn.addEventListener('click', () => {
        activeSparkIdx = idx;
        renderSparkSection(card, story);
        const seq = [];
        if (state.lang !== 'ur' && choice.reactionAudioEn) seq.push({ hash: choice.reactionAudioEn });
        if (state.lang !== 'en' && choice.reactionAudioUr) seq.push({ hash: choice.reactionAudioUr });
        AudioEngine.startSequence(seq);
      });
      choicesWrap.appendChild(btn);
    });
    card.appendChild(choicesWrap);

    if (activeSparkIdx !== null && spark.choices[activeSparkIdx]) {
      const chosen = spark.choices[activeSparkIdx];
      const box = document.createElement('div');
      box.className = 'spark-reaction';
      if (state.lang !== 'ur') {
        const en = document.createElement('div');
        en.style.fontWeight = '800';
        en.textContent = `${chosen.emoji} ${chosen.reactionEn}`;
        box.appendChild(en);
      }
      if (state.lang !== 'en') {
        const ur = document.createElement('div');
        ur.className = 'urdu';
        ur.style.fontSize = '1.5rem';
        ur.style.textAlign = 'right';
        ur.textContent = urduText(chosen.reactionUr, chosen.reactionUrAerab);
        box.appendChild(ur);
      }
      card.appendChild(box);
    }
  }

  // ==================== OFFLINE PRE-CACHE & INSTALL ====================
  function collectAllMediaUrls() {
    if (!DATA) return [];
    const urls = new Set();
    if (DATA.heroImage) urls.add(`./images/${DATA.heroImage}`);
    if (DATA.praise) Object.values(DATA.praise).forEach((h) => h && urls.add(`./audio/${h}.m4a`));
    Object.values(DATA.englishLetters || {}).forEach((h) => h && urls.add(`./audio/${h}.m4a`));
    (DATA.urduLetters || []).forEach((l) => l.audio && urls.add(`./audio/${l.audio}.m4a`));

    DATA.stories.forEach((s) => {
      if (s.coverImage) urls.add(`./images/${s.coverImage}`);
      if (s.titleAudioEn) urls.add(`./audio/${s.titleAudioEn}.m4a`);
      if (s.titleAudioUr) urls.add(`./audio/${s.titleAudioUr}.m4a`);
      s.lines.forEach((l) => {
        if (l.image) urls.add(`./images/${l.image}`);
        if (l.audioEn) urls.add(`./audio/${l.audioEn}.m4a`);
        if (l.audioUr) urls.add(`./audio/${l.audioUr}.m4a`);
      });
      if (s.moral) {
        if (s.moral.image) urls.add(`./images/${s.moral.image}`);
        if (s.moral.audioEn) urls.add(`./audio/${s.moral.audioEn}.m4a`);
        if (s.moral.audioUr) urls.add(`./audio/${s.moral.audioUr}.m4a`);
      }
      s.vocabulary.forEach((v) => {
        ['audioEn', 'audioUr', 'exampleAudioEn', 'exampleAudioUr', 'originAudioEn', 'originAudioUr'].forEach((k) => {
          if (v[k]) urls.add(`./audio/${v[k]}.m4a`);
        });
      });
      if (s.quiz) {
        if (s.quiz.promptAudioEn) urls.add(`./audio/${s.quiz.promptAudioEn}.m4a`);
        if (s.quiz.promptAudioUr) urls.add(`./audio/${s.quiz.promptAudioUr}.m4a`);
      }
      if (s.spark) {
        if (s.spark.questionAudioEn) urls.add(`./audio/${s.spark.questionAudioEn}.m4a`);
        if (s.spark.questionAudioUr) urls.add(`./audio/${s.spark.questionAudioUr}.m4a`);
        s.spark.choices.forEach((c) => {
          if (c.reactionAudioEn) urls.add(`./audio/${c.reactionAudioEn}.m4a`);
          if (c.reactionAudioUr) urls.add(`./audio/${c.reactionAudioUr}.m4a`);
        });
      }
    });
    return Array.from(urls);
  }

  async function startOfflineDownload() {
    const urls = collectAllMediaUrls();
    if (!urls.length) return;

    downloadOfflineBtn.disabled = true;
    offlineProgressWrap.classList.remove('hidden');
    offlineProgressFill.style.width = '2%';
    offlineProgressLabel.textContent = '0%';
    offlineStatusText.textContent = `Saving ${urls.length} illustrations & voices for offline reading…`;

    if (navigator.serviceWorker && navigator.serviceWorker.controller) {
      navigator.serviceWorker.controller.postMessage({ type: 'PRECACHE_ALL', urls });
      return;
    }

    if ('caches' in window) {
      try {
        const cache = await caches.open('kids-stories-media-v1');
        let done = 0;
        const batchSize = 6;
        for (let i = 0; i < urls.length; i += batchSize) {
          const chunk = urls.slice(i, i + batchSize);
          await Promise.all(chunk.map(async (u) => {
            try {
              const existing = await cache.match(u);
              if (!existing) {
                const resp = await fetch(u);
                if (resp.ok) await cache.put(u, resp);
              }
            } catch (_) {}
            done++;
          }));
          const pct = Math.round((done / urls.length) * 100);
          offlineProgressFill.style.width = `${pct}%`;
          offlineProgressLabel.textContent = `${pct}%`;
        }
        offlineStatusText.textContent = 'All 19 stories & voices are saved for offline reading.';
        downloadOfflineBtn.innerHTML = `${SVG.check}<span>Saved Offline</span>`;
      } catch (_) {
        offlineStatusText.textContent = 'Could not cache all files. Try again when online.';
      } finally {
        downloadOfflineBtn.disabled = false;
      }
    } else {
      offlineStatusText.textContent = 'Offline caching is not supported in this browser.';
      downloadOfflineBtn.disabled = false;
    }
  }

  function initServiceWorkerAndInstall() {
    if ('serviceWorker' in navigator) {
      navigator.serviceWorker.register('./sw.js').catch(() => {});
      navigator.serviceWorker.addEventListener('message', (event) => {
        const msg = event.data || {};
        if (msg.type === 'PRECACHE_PROGRESS') {
          const pct = msg.total ? Math.round((msg.done / msg.total) * 100) : 100;
          offlineProgressWrap.classList.remove('hidden');
          offlineProgressFill.style.width = `${pct}%`;
          offlineProgressLabel.textContent = `${pct}%`;
          if (msg.finished) {
            downloadOfflineBtn.disabled = false;
            downloadOfflineBtn.innerHTML = `${SVG.check}<span>Saved Offline</span>`;
            offlineStatusText.textContent = msg.failed
              ? `Saved offline (${msg.total - msg.failed}/${msg.total} files cached).`
              : 'All 19 stories & voices are saved for offline reading.';
            showToast('Stories ready offline');
          }
        }
      });
    }

    window.addEventListener('beforeinstallprompt', (e) => {
      e.preventDefault();
      deferredInstallPrompt = e;
      installPwaBtn.classList.remove('hidden');
      if (androidInstallHint) androidInstallHint.classList.add('hidden');
      if (!currentStoryId && DATA) renderShelf();
    });

    window.addEventListener('appinstalled', () => {
      deferredInstallPrompt = null;
      installPwaBtn.classList.add('hidden');
      if (androidInstallHint) androidInstallHint.classList.add('hidden');
      if (iosInstallHint) iosInstallHint.classList.add('hidden');
      showToast('App installed to Home Screen');
      if (!currentStoryId && DATA) renderShelf();
    });

    installPwaBtn.addEventListener('click', triggerInstallPrompt);

    const isIos = /iPad|iPhone|iPod/.test(navigator.userAgent) && !window.MSStream;
    const isStandalone = window.matchMedia('(display-mode: standalone)').matches || window.navigator.standalone === true;
    if (!isStandalone) {
      if (isIos) {
        iosInstallHint.classList.remove('hidden');
      } else if (androidInstallHint) {
        androidInstallHint.classList.remove('hidden');
      }
    }
  }

  async function triggerInstallPrompt() {
    if (!deferredInstallPrompt) return;
    deferredInstallPrompt.prompt();
    try { await deferredInstallPrompt.userChoice; } catch (_) {}
    deferredInstallPrompt = null;
    installPwaBtn.classList.add('hidden');
    if (!currentStoryId && DATA) renderShelf();
  }

  // ==================== GLOBAL EVENTS ====================
  brandHomeBtn.addEventListener('click', navigateToShelf);

  quickAerabBtn.addEventListener('click', () => {
    state.aerab = !state.aerab;
    saveState();
    syncHeaderUi();
    renderApp();
  });

  if (mobileLangBtn) {
    mobileLangBtn.addEventListener('click', () => {
      const order = ['both', 'en', 'ur'];
      const next = order[(order.indexOf(state.lang) + 1) % order.length];
      state.lang = next;
      saveState();
      syncHeaderUi();
      renderApp();
    });
  }

  document.querySelectorAll('.lang-btn').forEach((btn) => {
    btn.addEventListener('click', () => {
      state.lang = btn.dataset.lang;
      saveState();
      syncHeaderUi();
      renderApp();
    });
  });

  muteBtn.addEventListener('click', () => {
    state.muted = !state.muted;
    if (state.muted) AudioEngine.stop();
    saveState();
    syncHeaderUi();
    showToast(state.muted ? 'Sound muted' : 'Sound on');
  });

  settingsBtn.addEventListener('click', () => {
    renderSettingsStats();
    settingsBackdrop.classList.remove('hidden');
  });

  closeSettingsBtn.addEventListener('click', () => settingsBackdrop.classList.add('hidden'));
  settingsBackdrop.addEventListener('click', (e) => {
    if (e.target === settingsBackdrop) settingsBackdrop.classList.add('hidden');
  });

  aerabToggle.addEventListener('change', () => {
    state.aerab = aerabToggle.checked;
    saveState();
    syncHeaderUi();
    renderApp();
  });

  darkToggle.addEventListener('change', () => {
    state.darkMode = darkToggle.checked;
    saveState();
    applyTheme();
  });

  document.querySelectorAll('.speed-btn').forEach((btn) => {
    btn.addEventListener('click', () => {
      state.speed = parseFloat(btn.dataset.speed) || 1;
      AudioEngine.setSpeed(state.speed);
      saveState();
      syncHeaderUi();
    });
  });

  downloadOfflineBtn.addEventListener('click', startOfflineDownload);

  window.addEventListener('hashchange', () => {
    parseRoute();
    renderApp();
  });

  window.addEventListener('keydown', (e) => {
    if (e.key === 'Escape' && !settingsBackdrop.classList.contains('hidden')) {
      settingsBackdrop.classList.add('hidden');
      return;
    }
    if (!currentStoryId || !DATA) return;
    const story = DATA.stories.find((s) => s.id === currentStoryId);
    if (!story) return;
    const totalPages = story.lines.length + 1;
    if (e.key === 'ArrowRight' && currentPageIdx < totalPages - 1) {
      currentPageIdx++;
      const bookCard = document.getElementById('bookCard');
      if (bookCard) renderBookSpread(bookCard, story);
    } else if (e.key === 'ArrowLeft' && currentPageIdx > 0) {
      currentPageIdx--;
      const bookCard = document.getElementById('bookCard');
      if (bookCard) renderBookSpread(bookCard, story);
    }
  });

  function checkDesktopSiteOnPhone() {
    const banner = document.getElementById('desktopModeHint');
    const dismissBtn = document.getElementById('dismissDesktopHintBtn');
    if (!banner) return;
    if (dismissBtn) {
      dismissBtn.addEventListener('click', () => banner.classList.add('hidden'));
    }
    const isTouch = window.matchMedia && window.matchMedia('(pointer: coarse)').matches;
    const minScreen = Math.min(window.screen.width || 9999, window.screen.height || 9999);
    const forcedDesktop = isTouch && minScreen <= 540 && window.innerWidth >= 800;
    banner.classList.toggle('hidden', !forcedDesktop);
  }

  async function init() {
    applyTheme();
    syncHeaderUi();
    checkDesktopSiteOnPhone();
    window.addEventListener('resize', checkDesktopSiteOnPhone);
    initServiceWorkerAndInstall();

    try {
      const resp = await fetch('./data/stories.json');
      if (!resp.ok) throw new Error(`HTTP ${resp.status}`);
      DATA = await resp.json();

      URDU_LETTER_MAP = new Map();
      (DATA.urduLetters || []).forEach((item) => {
        URDU_LETTER_MAP.set(item.glyph, item);
      });
      ENGLISH_LETTER_MAP = DATA.englishLetters || {};

      syncHeaderUi();
      parseRoute();
      renderApp();
    } catch (_) {
      appEl.innerHTML = `
        <div class="loading-screen">
          <p style="font-weight:800;">Could not load storybook data.</p>
          <p style="font-size:0.88rem;">Please check your connection and reload.</p>
        </div>
      `;
    }
  }

  init();
})();
