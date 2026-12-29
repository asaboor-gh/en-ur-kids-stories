(function () {
  'use strict';

  const STORAGE_KEY = 'kids_stories_pwa_v1';

  const SVG = {
    volumeUp: '<svg class="ui-icon" viewBox="0 0 24 24" fill="currentColor"><path d="M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM14 3.23v2.06c2.89.86 5 3.54 5 6.71s-2.11 5.85-5 6.71v2.06c4.01-.91 7-4.49 7-8.77s-2.99-7.86-7-8.77z"/></svg>',
    volumeSm: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="currentColor"><path d="M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM14 3.23v2.06c2.89.86 5 3.54 5 6.71s-2.11 5.85-5 6.71v2.06c4.01-.91 7-4.49 7-8.77s-2.99-7.86-7-8.77z"/></svg>',
    volumeOff: '<svg class="ui-icon" viewBox="0 0 24 24" fill="currentColor"><path d="M16.5 12c0-1.77-1.02-3.29-2.5-4.03v2.21l2.45 2.45c.03-.2.05-.41.05-.63zm2.5 0c0 .94-.2 1.82-.54 2.64l1.51 1.51C20.63 14.91 21 13.5 21 12c0-4.28-2.99-7.86-7-8.77v2.06c2.89.86 5 3.54 5 6.71zM4.27 3L3 4.27 7.73 9H3v6h4l5 5v-6.73l4.25 4.25c-.67.52-1.42.93-2.25 1.18v2.06c1.38-.31 2.63-.95 3.69-1.81L19.73 21 21 19.73l-9-9L4.27 3zM12 4L9.91 6.09 12 8.18V4z"/></svg>',
    play: '<svg class="ui-icon" viewBox="0 0 24 24" fill="currentColor"><path d="M8 5.14v14l11-7-11-7z"/></svg>',
    playSm: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="currentColor"><path d="M8 5.14v14l11-7-11-7z"/></svg>',
    pause: '<svg class="ui-icon" viewBox="0 0 24 24" fill="currentColor"><rect x="6" y="4" width="4" height="16" rx="1"/><rect x="14" y="4" width="4" height="16" rx="1"/></svg>',
    stop: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="currentColor"><rect x="6" y="6" width="12" height="12" rx="2"/></svg>',
    arrowBack: '<svg class="ui-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><line x1="19" y1="12" x2="5" y2="12"/><polyline points="12 19 5 12 12 5"/></svg>',
    arrowForward: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><line x1="5" y1="12" x2="19" y2="12"/><polyline points="12 5 19 12 12 19"/></svg>',
    chevronLeft: '<svg class="ui-icon ui-icon-lg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><polyline points="15 18 9 12 15 6"/></svg>',
    chevronRight: '<svg class="ui-icon ui-icon-lg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><polyline points="9 18 15 12 9 6"/></svg>',
    chevronDown: '<svg class="ui-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><polyline points="6 9 12 15 18 9"/></svg>',
    chevronUp: '<svg class="ui-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><polyline points="18 15 12 9 6 15"/></svg>',
    checkCircle: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="currentColor"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>',
    circleOutline: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="9"/></svg>',
    check: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg>',
    starFilled: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="currentColor"><path d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z"/></svg>',
    bookmarkFilled: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="currentColor"><path d="M17 3H7c-1.1 0-2 .9-2 2v16l7-3 7 3V5c0-1.1-.9-2-2-2z"/></svg>',
    bookmarkOutline: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 21l-7-5-7 5V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z"/></svg>',
    close: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>',
    sparkle: '<svg class="ui-icon" viewBox="0 0 24 24" fill="currentColor"><path d="M12 2l2.4 7.2L22 12l-7.6 2.8L12 22l-2.4-7.2L2 12l7.6-2.8L12 2z"/></svg>',
    cloud: '<svg class="ui-icon" viewBox="0 0 24 24" fill="currentColor"><path d="M19.35 10.04A7.49 7.49 0 0 0 12 4C9.11 4 6.6 5.64 5.35 8.04A5.994 5.994 0 0 0 0 14c0 3.31 2.69 6 6 6h13c2.76 0 5-2.24 5-5 0-2.64-2.05-4.78-4.65-4.96z"/></svg>',
    verified: '<svg class="ui-icon" viewBox="0 0 24 24" fill="currentColor"><path d="M12 1L3 5v6c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V5l-9-4zm-2 16l-4-4 1.41-1.41L10 14.17l6.59-6.59L18 9l-8 8z"/></svg>',
    key: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 2l-2 2m-7.61 7.61a5.5 5.5 0 1 1-7.778 7.778 5.5 5.5 0 0 1 7.777-7.777zm0 0L15.5 7.5m0 0l3 3L22 7l-3-3m-3.5 3.5L19 4"/></svg>',
    lock: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>',
    trash: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round"><polyline points="3 6 5 6 21 6"/><path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/><path d="M10 11v6M14 11v6"/><path d="M9 6V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2"/></svg>',
    eye: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>',
    eyeOff: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"/><line x1="1" y1="1" x2="23" y2="23"/></svg>',
    replay: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><polyline points="1 4 1 10 7 10"/><path d="M3.51 15a9 9 0 1 0 2.13-9.36L1 10"/></svg>',
    shuffle: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round"><polyline points="16 3 21 3 21 8"/><line x1="4" y1="20" x2="21" y2="3"/><polyline points="21 16 21 21 16 21"/><line x1="15" y1="15" x2="21" y2="21"/><line x1="4" y1="4" x2="9" y2="9"/></svg>'
  };

  const appEl = document.getElementById('app');
  const brandHomeBtn = document.getElementById('brandHomeBtn');
  const quickAerabBtn = document.getElementById('quickAerabBtn');
  const mobileLangBtn = document.getElementById('mobileLangBtn');
  const quickSpeedBtn = document.getElementById('quickSpeedBtn');
  const quickSpeedEmoji = document.getElementById('quickSpeedEmoji');
  const parentStatusIcon = document.getElementById('parentStatusIcon');
  const muteBtn = document.getElementById('muteBtn');
  const muteIcon = document.getElementById('muteIcon');
  const settingsBtn = document.getElementById('settingsBtn');
  const topbarStarsCount = document.getElementById('topbarStarsCount');
  const topbarLoadingBar = document.getElementById('topbarLoadingBar');
  const settingsBackdrop = document.getElementById('settingsBackdrop');
  const closeSettingsBtn = document.getElementById('closeSettingsBtn');
  const aerabToggle = document.getElementById('aerabToggle');
  const darkToggle = document.getElementById('darkToggle');
  const settingsStats = document.getElementById('settingsStats');
  const voiceOverviewIcon = document.getElementById('voiceOverviewIcon');
  const voiceOverviewTitle = document.getElementById('voiceOverviewTitle');
  const voiceOverviewDesc = document.getElementById('voiceOverviewDesc');
  const parentControlsMount = document.getElementById('parentControlsMount');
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
  let visitedPagesByStory = {};
  let expandedVocabId = null;
  let activeVocabTab = 0; // 0 = Origin, 1 = Letters, 2 = Example
  let activeSparkIdx = null;
  let activeSpeakingKey = null;
  let readToMeStatus = 'idle';
  let touchStartX = null;
  let touchStartY = null;

  // Today's New Story & Parent Controls UI state
  let todaysExpanded = false;
  let todaysCategory = 'GENERAL';
  let todaysTopic = '';
  let isGeneratingStory = false;
  let storyGenNotice = '';
  let storyGenNeedsKey = false;
  let generatedArtUrls = {}; // { [storyId]: { [slot]: objectUrl } }
  let generatingArtSlots = new Set(); // "storyId:slot"
  let artVariationSeeds = {}; // { "storyId:slot": number }

  let parentUnlocked = false;
  let parentShowPinPrompt = false;
  let expandApiKeyInitially = false;
  let parentPinInput = '';
  let parentPinConfirm = '';
  let parentRevealPin = false;
  let parentPinError = '';
  let parentShowKeySection = false;
  let parentRevealKey = false;
  let parentKeyDraft = '';
  let parentVerifyBusy = false;
  let parentVerifyMsg = '';
  let parentVerifyOk = false;
  let parentCacheStats = { count: 0, bytes: 0 };
  let parentConfirmClear = false;
  let parentCacheMsg = '';
  let parentShowChangePin = false;
  let parentCurrentPin = '';
  let parentNewPin = '';
  let parentConfirmNewPin = '';
  let parentPinMsg = '';
  let parentPinMsgOk = false;

  function loadState() {
    const prefersDark = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;
    const defaults = {
      lang: 'both',
      aerab: true,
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

  function getAllStories() {
    const aiStories = window.KidsAiStory ? window.KidsAiStory.loadGeneratedStories() : [];
    const builtIn = (DATA && DATA.stories) ? DATA.stories : [];
    return aiStories.concat(builtIn);
  }

  function findStoryById(id) {
    return getAllStories().find((s) => s.id === id) || null;
  }

  function showToast(msg) {
    toastEl.textContent = msg;
    toastEl.classList.remove('hidden');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toastEl.classList.add('hidden'), 2600);
  }

  function setTopbarLoading(active) {
    if (topbarLoadingBar) {
      topbarLoadingBar.classList.toggle('hidden', !active);
    }
  }

  function escapeHtml(str) {
    return String(str == null ? '' : str)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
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
      addStars(1);
      saveState();
      if (!silent) showToast('Story complete! +1 Star ⭐');
    }
  }

  function getVisitedSet(storyId) {
    if (!visitedPagesByStory[storyId]) {
      visitedPagesByStory[storyId] = new Set([0]);
    }
    return visitedPagesByStory[storyId];
  }

  // ==================== AUDIO ENGINE (BUNDLED M4A + GEMINI TTS + WEB SPEECH FALLBACK) ====================
  const AudioEngine = (function () {
    const audio = new Audio();
    audio.preload = 'auto';
    let token = 0;
    let queue = [];
    let queueIdx = 0;
    let onStepCb = null;
    let onDoneCb = null;
    let isPaused = false;
    let activeBlobUrl = null;

    function clearHandlers() {
      audio.onended = null;
      audio.onerror = null;
    }

    function releaseTempBlob() {
      if (activeBlobUrl) {
        try { URL.revokeObjectURL(activeBlobUrl); } catch (_) {}
        activeBlobUrl = null;
      }
    }

    function stop() {
      token++;
      clearHandlers();
      setTopbarLoading(false);
      try {
        audio.pause();
        audio.currentTime = 0;
      } catch (_) {}
      releaseTempBlob();
      if (window.KidsAiStory) window.KidsAiStory.stopWebSpeech();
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

    function playUrl(src, currentToken, isTempBlob) {
      return new Promise((resolve) => {
        if (!src || state.muted || currentToken !== token) {
          resolve(false);
          return;
        }
        clearHandlers();
        releaseTempBlob();
        if (isTempBlob) activeBlobUrl = src;
        audio.src = src;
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

    async function playItem(item, currentToken) {
      if (!item || state.muted || currentToken !== token) return false;
      if (item.hash) {
        return playUrl(`./audio/${item.hash}.m4a`, currentToken, false);
      }
      if (item.text) {
        if (window.KidsAiStory) {
          const cfg = window.KidsAiStory.getConfigSummary();
          if (cfg.hasKey && cfg.useGeminiTts) {
            setTopbarLoading(true);
            const wavUrl = await window.KidsAiStory.synthesizeGeminiTtsUrl(item.text, item.lang || 'en-US');
            setTopbarLoading(false);
            if (currentToken !== token) {
              if (wavUrl) {
                try { URL.revokeObjectURL(wavUrl); } catch (_) {}
              }
              return false;
            }
            if (wavUrl) {
              return playUrl(wavUrl, currentToken, true);
            }
          }
          return window.KidsAiStory.speakWebSpeech(item.text, item.lang || 'en-US', state.speed || 1);
        }
      }
      return false;
    }

    async function playHash(hash, highlightKey, fallbackText, fallbackLang) {
      if (state.muted) return;
      if (!hash && !fallbackText) return;
      stop();
      const myToken = token;
      if (highlightKey) {
        activeSpeakingKey = highlightKey;
        updateSpeakingHighlights();
      }
      await playItem({ hash, text: fallbackText, lang: fallbackLang }, myToken);
      if (myToken === token && highlightKey) {
        activeSpeakingKey = null;
        updateSpeakingHighlights();
      }
    }

    async function playWord(vocab) {
      if (!vocab || state.muted) return;
      const items = [];
      if (state.lang === 'en') {
        items.push({ hash: vocab.audioEn, text: vocab.english, lang: 'en-US' });
      } else if (state.lang === 'ur') {
        items.push({ hash: vocab.audioUr, text: vocab.urduAerab || vocab.urdu, lang: 'ur-PK' });
      } else {
        items.push({ hash: vocab.audioEn, text: vocab.english, lang: 'en-US' });
        items.push({ hash: vocab.audioUr, text: vocab.urduAerab || vocab.urdu, lang: 'ur-PK' });
      }
      if (!items.length) return;
      stop();
      const myToken = token;
      for (let i = 0; i < items.length; i++) {
        if (myToken !== token) return;
        await playItem(items[i], myToken);
      }
    }

    function playPraise(isComplete) {
      if (!DATA || !DATA.praise || state.muted) return;
      const p = DATA.praise;
      const hash = state.lang === 'en'
        ? (isComplete ? p.greatJobEn : p.correctEn)
        : (isComplete ? p.shabashGreatUr : p.shabashUr);
      if (hash) playHash(hash);
    }

    async function runQueue(myToken) {
      while (queueIdx < queue.length && myToken === token && !isPaused) {
        const item = queue[queueIdx];
        if (onStepCb) onStepCb(item, queueIdx);
        await playItem(item, myToken);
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
      setTopbarLoading(false);
      try { audio.pause(); } catch (_) {}
      if (window.KidsAiStory) window.KidsAiStory.stopWebSpeech();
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

  function speedMeta(rate) {
    if (rate < 0.9) return { emoji: '🐢', label: 'Slow', cls: 'speed-slow', next: 1 };
    if (rate > 1.08) return { emoji: '🐇', label: 'Fast', cls: 'speed-fast', next: 0.82 };
    return { emoji: '🙂', label: 'Normal', cls: '', next: 1.18 };
  }

  function syncHeaderUi() {
    muteIcon.innerHTML = state.muted ? SVG.volumeOff : SVG.volumeUp;
    aerabToggle.checked = !!state.aerab;
    quickAerabBtn.classList.toggle('active', !!state.aerab);
    quickAerabBtn.classList.toggle('hidden', state.lang === 'en');

    if (mobileLangBtn) {
      mobileLangBtn.classList.remove('lang-ur', 'lang-en');
      if (state.lang === 'ur') {
        mobileLangBtn.classList.add('lang-ur');
        mobileLangBtn.textContent = 'اُردو';
      } else if (state.lang === 'en') {
        mobileLangBtn.classList.add('lang-en');
        mobileLangBtn.textContent = 'EN';
      } else {
        mobileLangBtn.textContent = 'EN•اُ';
      }
    }

    const sp = speedMeta(state.speed || 1);
    if (quickSpeedBtn && quickSpeedEmoji) {
      quickSpeedEmoji.textContent = sp.emoji;
      quickSpeedBtn.classList.remove('speed-slow', 'speed-fast');
      if (sp.cls) quickSpeedBtn.classList.add(sp.cls);
      quickSpeedBtn.title = `Reading speed: ${sp.label}. Tap to change.`;
    }

    const aiCfg = window.KidsAiStory ? window.KidsAiStory.getConfigSummary() : { hasKey: false, useGeminiTts: false };
    if (parentStatusIcon && settingsBtn) {
      parentStatusIcon.innerHTML = aiCfg.hasKey ? SVG.cloud : SVG.verified;
      settingsBtn.classList.toggle('cloud-active', aiCfg.hasKey);
      settingsBtn.title = aiCfg.hasKey
        ? 'Parent Settings — Gemini Key Active'
        : 'Parent Settings — Offline Stories Ready';
    }

    if (topbarStarsCount) {
      topbarStarsCount.textContent = String(state.stars || 0);
    }

    document.querySelectorAll('.lang-btn').forEach((btn) => {
      btn.classList.toggle('active', btn.dataset.lang === state.lang);
    });
    document.querySelectorAll('.speed-btn').forEach((btn) => {
      btn.classList.toggle('active', Math.abs(parseFloat(btn.dataset.speed) - state.speed) < 0.02);
    });

    renderSettingsStats();
    syncVoiceOverview();
  }

  function syncVoiceOverview() {
    if (!voiceOverviewTitle || !voiceOverviewDesc || !voiceOverviewIcon) return;
    const aiCfg = window.KidsAiStory ? window.KidsAiStory.getConfigSummary() : { hasKey: false, useGeminiTts: false };
    voiceOverviewIcon.innerHTML = aiCfg.hasKey ? SVG.cloud : SVG.verified;
    if (aiCfg.hasKey && aiCfg.useGeminiTts) {
      voiceOverviewTitle.textContent = 'Bundled Offline Stories + Parent Gemini Voices';
    } else if (aiCfg.hasKey) {
      voiceOverviewTitle.textContent = 'Bundled Offline Stories + Parent Story Key Ready';
    } else {
      voiceOverviewTitle.textContent = '19 Built-in Stories Ready Offline';
    }
  }

  function renderSettingsStats() {
    if (!DATA || !settingsStats) return;
    const all = getAllStories();
    const readCount = state.readStories.filter((id) => all.some((s) => s.id === id)).length;
    settingsStats.innerHTML = `
      <div class="stat-box">
        <div class="stat-val">${readCount}/${all.length}</div>
        <div class="stat-lbl">Stories Read</div>
      </div>
      <div class="stat-box">
        <div class="stat-val">⭐ ${state.stars || 0}</div>
        <div class="stat-lbl">Stars</div>
      </div>
      <div class="stat-box">
        <div class="stat-val">${state.savedVocab.length}</div>
        <div class="stat-lbl">Saved Words</div>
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
    activeVocabTab = 0;
    activeSparkIdx = null;
    getVisitedSet(storyId).add(0);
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
      if (findStoryById(id)) {
        if (currentStoryId !== id) {
          AudioEngine.stop();
          currentStoryId = id;
          currentPageIdx = 0;
          expandedVocabId = null;
          activeVocabTab = 0;
          activeSparkIdx = null;
          getVisitedSet(id).add(0);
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
      const story = findStoryById(currentStoryId);
      if (story) {
        renderReader(story);
        return;
      }
    }
    renderShelf();
  }

  // ==================== AI ART CACHE LOADER ====================
  async function hydrateAiArtForStory(story) {
    if (!story || !story.isAiGenerated || !window.KidsAiStory) return;
    if (!generatedArtUrls[story.id]) generatedArtUrls[story.id] = {};
    let changed = false;
    for (let slot = 0; slot < 4; slot++) {
      if (!generatedArtUrls[story.id][slot]) {
        const url = await window.KidsAiStory.getCachedArtUrl(story.id, slot);
        if (url) {
          generatedArtUrls[story.id][slot] = url;
          changed = true;
        }
      }
    }
    if (changed) {
      renderApp();
    }
  }

  async function paintAiSceneSlot(story, slot, isRedraw) {
    if (!window.KidsAiStory || !story) return;
    const slotKey = `${story.id}:${slot}`;
    if (generatingArtSlots.has(slotKey)) return;
    generatingArtSlots.add(slotKey);
    if (isRedraw) {
      artVariationSeeds[slotKey] = (artVariationSeeds[slotKey] || 0) + 1;
    }
    renderApp();

    const seed = artVariationSeeds[slotKey] || 0;
    const res = await window.KidsAiStory.generateSceneIllustration(story, slot, seed);
    generatingArtSlots.delete(slotKey);

    if (res.ok && res.url) {
      if (!generatedArtUrls[story.id]) generatedArtUrls[story.id] = {};
      generatedArtUrls[story.id][slot] = res.url;
      if (isRedraw) showToast('New watercolor scene painted ✨');
    } else if (isRedraw && res.message) {
      showToast(res.message);
    }
    renderApp();
  }

  async function handleGenerateTodaysStory() {
    if (!window.KidsAiStory || isGeneratingStory) return;
    const aiCfg = window.KidsAiStory.getConfigSummary();
    if (!aiCfg.hasKey) {
      storyGenNeedsKey = true;
      storyGenNotice = '';
      todaysExpanded = true;
      renderShelf();
      return;
    }

    isGeneratingStory = true;
    storyGenNeedsKey = false;
    storyGenNotice = '';
    setTopbarLoading(true);
    renderShelf();

    const allStories = getAllStories();
    const avoidTitles = allStories.map((s) => s.titleEnglish).slice(0, 14);
    const sampleBuiltIn = (DATA && DATA.stories) || [];
    const catBuiltIn = sampleBuiltIn.filter((s) => s.category === todaysCategory);
    const pool = catBuiltIn.length ? catBuiltIn : sampleBuiltIn;
    const fallbackImages = pool.slice(0, 4).map((s) => s.coverImage).filter(Boolean);

    const res = await window.KidsAiStory.generateBilingualStory(
      todaysCategory,
      todaysTopic.trim(),
      avoidTitles,
      fallbackImages
    );

    isGeneratingStory = false;
    setTopbarLoading(false);

    if (res.ok && res.story) {
      todaysTopic = '';
      todaysExpanded = false;
      storyGenNotice = '';
      showToast('Today\'s new story is ready! ✨');
      state.filter = 'all';
      saveState();
      navigateToStory(res.story.id);

      // Paint first scene automatically in background if AI Drawings is enabled
      if (aiCfg.useAiStoryArt) {
        paintAiSceneSlot(res.story, 0, false);
      }
    } else {
      storyGenNeedsKey = !!res.needsKey;
      storyGenNotice = res.message || 'Could not create a story right now. Please try again.';
      renderShelf();
    }
  }

  // ==================== STORY SHELF (1:1 BilingualStoriesScreen) ====================
  function renderShelf() {
    appEl.innerHTML = '';

    const allStories = getAllStories();
    const totalStories = allStories.length;
    const readCount = state.readStories.filter((id) => allStories.some((s) => s.id === id)).length;
    const pct = totalStories ? Math.round((readCount / totalStories) * 100) : 0;
    const nextStory = allStories.find((s) => !state.readStories.includes(s.id)) || allStories[0];
    const showEn = state.lang === 'both' || state.lang === 'en';
    const showUr = state.lang === 'both' || state.lang === 'ur';
    const isUrduOnly = !showEn && showUr;

    // 1. Illustrated Bilingual Storybook Hero Banner
    const hero = document.createElement('section');
    hero.className = 'hero-banner';

    const bg = document.createElement('img');
    bg.className = 'hero-bg';
    bg.src = `./images/${DATA.heroImage}`;
    bg.alt = 'English Urdu Stories for Kids';
    hero.appendChild(bg);

    const scrim = document.createElement('div');
    scrim.className = 'hero-scrim';
    hero.appendChild(scrim);

    const content = document.createElement('div');
    content.className = 'hero-content';

    const topRow = document.createElement('div');
    topRow.className = 'hero-top-row';

    if (deferredInstallPrompt) {
      const shelfInstallBtn = document.createElement('button');
      shelfInstallBtn.type = 'button';
      shelfInstallBtn.className = 'hero-install-pill';
      shelfInstallBtn.textContent = 'Install App';
      shelfInstallBtn.addEventListener('click', triggerInstallPrompt);
      topRow.appendChild(shelfInstallBtn);
    }

    const starsBadge = document.createElement('div');
    starsBadge.className = 'hero-stars-badge';
    starsBadge.innerHTML = `${SVG.starFilled}<span>${state.stars || 0}</span>`;
    topRow.appendChild(starsBadge);
    content.appendChild(topRow);

    const titles = document.createElement('div');
    titles.className = 'hero-titles';
    if (showEn) {
      const h1 = document.createElement('h1');
      h1.className = 'hero-title-en';
      h1.textContent = showUr ? 'English & Urdu Stories' : 'English Stories for Kids';
      titles.appendChild(h1);
    }
    if (showUr) {
      const hUr = document.createElement('p');
      hUr.className = 'hero-title-ur urdu' + (isUrduOnly ? ' urdu-only' : '');
      hUr.textContent = showEn
        ? 'انگریزی اور اُردو کی سبق آموز و اسلامی کہانیاں'
        : 'اُردو کی سبق آموز اور اسلامی کہانیاں';
      titles.appendChild(hUr);
    }
    content.appendChild(titles);

    const footer = document.createElement('div');
    footer.className = 'hero-footer' + (isUrduOnly ? ' rtl-row' : '');

    const prog = document.createElement('div');
    prog.className = 'hero-progress';
    const progLabel = isUrduOnly
      ? (readCount === 0 ? 'آج اپنی پہلی کہانی پڑھیں!' : `${totalStories} میں سے ${readCount} کہانیاں مکمل`)
      : (readCount === 0 ? 'Start your first story today!' : `${readCount} of ${totalStories} stories read`);
    prog.innerHTML = `
      <div class="progress-track"><div class="progress-fill" style="width:${pct}%"></div></div>
      <div class="hero-progress-label${isUrduOnly ? ' urdu' : ''}">${progLabel}</div>
    `;

    footer.appendChild(prog);

    if (nextStory) {
      const readBtn = document.createElement('button');
      readBtn.type = 'button';
      readBtn.className = 'hero-read-btn' + (isUrduOnly ? ' urdu' : '');
      readBtn.innerHTML = `${SVG.playSm}<span>${isUrduOnly ? 'پڑھیں' : 'Read'}</span>`;
      readBtn.addEventListener('click', () => navigateToStory(nextStory.id));
      footer.appendChild(readBtn);
    }

    content.appendChild(footer);
    hero.appendChild(content);
    appEl.appendChild(hero);

    // 2. Bilingual Filter Chips (1:1 Android StoryShelfFilter)
    const filters = [
      { id: 'all', en: 'All', ur: 'سب' },
      { id: 'ISLAMIC', en: 'Islamic', ur: 'اسلامی' },
      { id: 'GENERAL', en: 'General', ur: 'سبق آموز' },
      { id: 'saved', en: `Saved (${state.savedVocab.length})`, ur: `محفوظ (${state.savedVocab.length})`, icon: true }
    ];

    const filterRow = document.createElement('div');
    filterRow.className = 'filter-row' + (isUrduOnly ? ' rtl-row' : '');
    filters.forEach((f) => {
      const chip = document.createElement('button');
      chip.type = 'button';
      chip.className = 'filter-chip' + (state.filter === f.id ? ' active' : '');
      let html = '';
      if (f.icon) html += SVG.bookmarkFilled;
      if (showEn) html += `<span>${f.en}</span>`;
      if (showUr) html += `<span class="chip-ur">${f.ur}</span>`;
      chip.innerHTML = html;
      chip.addEventListener('click', () => {
        state.filter = f.id;
        expandedVocabId = null;
        if (f.id === 'ISLAMIC' || f.id === 'GENERAL') todaysCategory = f.id;
        saveState();
        renderShelf();
      });
      filterRow.appendChild(chip);
    });
    appEl.appendChild(filterRow);

    if (state.filter === 'saved') {
      renderSavedWordsShelf(allStories);
      return;
    }

    // 3. Today's New Story Collapsible Amber Card (1:1 TodaysStoryCard)
    renderTodaysStoryCard();

    // 4. Story Cards Grid
    const filteredStories = allStories.filter((s) =>
      state.filter === 'all' ? true : s.category === state.filter
    );

    const grid = document.createElement('div');
    grid.className = 'story-grid';

    filteredStories.forEach((story) => {
      const isRead = state.readStories.includes(story.id);
      const card = document.createElement('button');
      card.type = 'button';
      card.className = 'story-card';
      if (story.accentHex) {
        card.style.setProperty('--card-accent', story.accentHex);
      }

      const coverWrap = document.createElement('div');
      coverWrap.className = 'story-cover-wrap';

      const img = document.createElement('img');
      img.className = 'story-cover';
      const customCover = story.isAiGenerated && generatedArtUrls[story.id] && generatedArtUrls[story.id][0];
      img.src = customCover || `./images/${story.coverImage}`;
      img.alt = story.titleEnglish;
      img.loading = 'lazy';
      coverWrap.appendChild(img);

      if (story.isAiGenerated && !customCover) {
        hydrateAiArtForStory(story);
      }

      const cScrim = document.createElement('div');
      cScrim.className = 'story-cover-scrim';
      coverWrap.appendChild(cScrim);

      const coverTop = document.createElement('div');
      coverTop.className = 'story-cover-top';

      const badgesLeft = document.createElement('div');
      badgesLeft.className = 'story-badges-left';

      const catPill = document.createElement('span');
      const isIslamic = story.category === 'ISLAMIC';
      catPill.className = `story-cat-pill ${isIslamic ? 'cat-islamic' : 'cat-general'}` + (isUrduOnly ? ' urdu' : '');
      const catEmoji = isIslamic ? '🌙' : '📖';
      catPill.textContent = isUrduOnly
        ? `${catEmoji} ${isIslamic ? 'اسلامی' : 'سبق آموز'}`
        : `${catEmoji} ${isIslamic ? 'Islamic' : 'General'}`;
      badgesLeft.appendChild(catPill);

      if (story.isAiGenerated) {
        const aiPill = document.createElement('span');
        aiPill.className = 'story-cat-pill cat-ai';
        aiPill.textContent = isUrduOnly ? '✨ آج' : '✨ Today';
        badgesLeft.appendChild(aiPill);
      }

      coverTop.appendChild(badgesLeft);

      if (isRead) {
        const badge = document.createElement('span');
        badge.className = 'story-read-badge';
        badge.innerHTML = SVG.check;
        badge.title = 'Story completed';
        coverTop.appendChild(badge);
      }
      coverWrap.appendChild(coverTop);
      card.appendChild(coverWrap);

      const body = document.createElement('div');
      body.className = 'story-card-body';

      const cardTitles = document.createElement('div');
      cardTitles.className = 'story-card-titles';

      if (showEn) {
        const tEn = document.createElement('div');
        tEn.className = 'story-card-title-en';
        tEn.textContent = story.titleEnglish;
        cardTitles.appendChild(tEn);
      }
      if (showUr) {
        const tUr = document.createElement('div');
        tUr.className = 'story-card-title-ur urdu' + (isUrduOnly ? ' urdu-only' : '');
        tUr.textContent = urduText(story.titleUrdu, story.titleUrduAerab);
        cardTitles.appendChild(tUr);
      }
      body.appendChild(cardTitles);

      const foot = document.createElement('div');
      foot.className = 'story-card-foot';
      foot.innerHTML = `<span>${story.lines.length} pages</span><span class="story-card-play">${SVG.playSm}</span>`;
      body.appendChild(foot);

      card.appendChild(body);
      card.addEventListener('click', () => navigateToStory(story.id));
      grid.appendChild(card);
    });

    appEl.appendChild(grid);
  }

  function renderTodaysStoryCard() {
    const aiCfg = window.KidsAiStory ? window.KidsAiStory.getConfigSummary() : { hasKey: false };
    const isOpen = todaysExpanded || isGeneratingStory || storyGenNeedsKey || !!storyGenNotice;
    const showEn = state.lang !== 'ur';
    const showUr = state.lang !== 'en';

    const card = document.createElement('section');
    card.className = 'todays-story-card';

    const headerBtn = document.createElement('button');
    headerBtn.type = 'button';
    headerBtn.className = 'todays-story-header';
    headerBtn.setAttribute('aria-expanded', String(isOpen));
    headerBtn.addEventListener('click', () => {
      if (isGeneratingStory) return;
      todaysExpanded = !isOpen;
      if (!todaysExpanded) {
        storyGenNeedsKey = false;
        storyGenNotice = '';
      }
      renderShelf();
    });

    const iconSpan = document.createElement('span');
    iconSpan.className = 'svg-slot';
    iconSpan.innerHTML = SVG.sparkle;
    headerBtn.appendChild(iconSpan);

    const titles = document.createElement('div');
    titles.className = 'todays-story-titles';
    if (showEn) {
      const t = document.createElement('div');
      t.className = 'todays-story-title';
      t.textContent = isGeneratingStory ? 'Creating Today\'s Story…' : 'Today\'s New Story';
      titles.appendChild(t);
      if (!isOpen) {
        const sub = document.createElement('div');
        sub.className = 'todays-story-sub';
        sub.textContent = 'Tap to create a fresh story with drawings';
        titles.appendChild(sub);
      }
    } else {
      const t = document.createElement('div');
      t.className = 'todays-story-title urdu';
      t.style.textAlign = 'right';
      t.style.fontSize = '1.25rem';
      t.textContent = isGeneratingStory ? 'آج کی کہانی تیار ہو رہی ہے…' : 'آج کی نئی کہانی';
      titles.appendChild(t);
      if (!isOpen) {
        const sub = document.createElement('div');
        sub.className = 'todays-story-sub urdu';
        sub.style.textAlign = 'right';
        sub.textContent = 'نئی کہانی اور تصویریں بنانے کے لیے چھوئیں';
        titles.appendChild(sub);
      }
    }
    headerBtn.appendChild(titles);

    if (showEn && showUr) {
      const urTag = document.createElement('span');
      urTag.className = 'todays-story-ur-tag urdu';
      urTag.textContent = 'آج کی کہانی';
      headerBtn.appendChild(urTag);
    }

    const chev = document.createElement('span');
    chev.className = 'svg-slot';
    chev.innerHTML = isOpen ? SVG.chevronUp : SVG.chevronDown;
    headerBtn.appendChild(chev);
    card.appendChild(headerBtn);

    if (isOpen) {
      const body = document.createElement('div');
      body.className = 'todays-story-body';

      const catRow = document.createElement('div');
      catRow.className = 'todays-cat-row';
      [
        { id: 'ISLAMIC', label: '🌙 Islamic' },
        { id: 'GENERAL', label: '📖 General' }
      ].forEach((c) => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'todays-cat-chip' + (todaysCategory === c.id ? ' active' : '');
        btn.textContent = c.label;
        btn.addEventListener('click', () => {
          todaysCategory = c.id;
          renderShelf();
        });
        catRow.appendChild(btn);
      });
      body.appendChild(catRow);

      const input = document.createElement('input');
      input.type = 'text';
      input.className = 'text-input';
      input.maxLength = 40;
      input.value = todaysTopic;
      input.placeholder = 'Optional topic (e.g. cats, sharing)';
      input.setAttribute('aria-label', 'Optional story topic');
      input.addEventListener('input', (e) => {
        todaysTopic = e.target.value.slice(0, 40);
      });
      body.appendChild(input);

      const genBtn = document.createElement('button');
      genBtn.type = 'button';
      genBtn.className = 'primary-btn full-width';
      genBtn.disabled = isGeneratingStory;
      genBtn.innerHTML = isGeneratingStory
        ? '<span class="btn-spinner"></span><span>Creating Today\'s Story…</span>'
        : `${SVG.sparkle}<span>Get Today's Story</span>`;
      genBtn.addEventListener('click', handleGenerateTodaysStory);
      body.appendChild(genBtn);

      if (storyGenNeedsKey && !aiCfg.hasKey) {
        const alertBox = document.createElement('div');
        alertBox.className = 'todays-alert-box';
        alertBox.innerHTML = `<span style="color:var(--error);display:inline-flex;">${SVG.key}</span><span class="todays-alert-msg">Add your Gemini key in Parent Controls.</span>`;

        const addKeyBtn = document.createElement('button');
        addKeyBtn.type = 'button';
        addKeyBtn.className = 'mini-pill-btn';
        addKeyBtn.textContent = 'Add Key';
        addKeyBtn.addEventListener('click', () => {
          storyGenNeedsKey = false;
          openParentSettings(true);
        });
        alertBox.appendChild(addKeyBtn);

        const dismissBtn = document.createElement('button');
        dismissBtn.type = 'button';
        dismissBtn.className = 'icon-btn';
        dismissBtn.style.width = '30px';
        dismissBtn.style.height = '30px';
        dismissBtn.innerHTML = SVG.close;
        dismissBtn.setAttribute('aria-label', 'Dismiss alert');
        dismissBtn.addEventListener('click', () => {
          storyGenNeedsKey = false;
          renderShelf();
        });
        alertBox.appendChild(dismissBtn);
        body.appendChild(alertBox);
      } else if (storyGenNotice) {
        const alertBox = document.createElement('div');
        alertBox.className = 'todays-alert-box info-alert';
        alertBox.innerHTML = `<span class="todays-alert-msg">${escapeHtml(storyGenNotice)}</span>`;
        const dismissBtn = document.createElement('button');
        dismissBtn.type = 'button';
        dismissBtn.className = 'icon-btn';
        dismissBtn.style.width = '30px';
        dismissBtn.style.height = '30px';
        dismissBtn.innerHTML = SVG.close;
        dismissBtn.addEventListener('click', () => {
          storyGenNotice = '';
          renderShelf();
        });
        alertBox.appendChild(dismissBtn);
        body.appendChild(alertBox);
      }

      card.appendChild(body);
    }

    appEl.appendChild(card);
  }

  function renderSavedWordsShelf(allStories) {
    const savedItems = [];
    allStories.forEach((story) => {
      (story.vocabulary || []).forEach((v) => {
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
      h.textContent = `My Saved Words (${savedItems.length})`;
      titleGroup.appendChild(h);
    }
    if (state.lang !== 'en') {
      const u = document.createElement('span');
      u.className = 'section-title-ur urdu';
      u.textContent = 'میرے محفوظ الفاظ';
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
      const empty = document.createElement('div');
      empty.style.textAlign = 'center';
      empty.style.padding = '18px 10px';
      empty.innerHTML = `
        <div style="font-size:2.2rem;margin-bottom:6px;">🔖</div>
        <div style="font-weight:800;margin-bottom:4px;">${state.lang === 'ur' ? '<span class="urdu">ابھی کوئی لفظ محفوظ نہیں!</span>' : 'No saved words yet!'}</div>
        <div style="font-size:0.86rem;color:var(--muted);">${state.lang === 'ur'
          ? '<span class="urdu">کسی بھی کہانی کے نیچے نئے الفاظ پر بُک مارک کو چھو کر انہیں یہاں محفوظ کریں۔</span>'
          : 'Open any story and tap the bookmark icon on new words below the story to save them here.'}</div>
      `;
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

  // ==================== STORYBOOK READER (1:1 BilingualStoryReader) ====================
  function renderReader(story) {
    appEl.innerHTML = '';

    if (story.isAiGenerated) {
      hydrateAiArtForStory(story);
    }

    const readerWrap = document.createElement('div');
    readerWrap.className = 'reader-shell';

    // 1. Sleek Storybook Header Bar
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
      if (state.lang !== 'ur') items.push({ hash: story.titleAudioEn, text: story.titleEnglish, lang: 'en-US' });
      if (state.lang !== 'en') items.push({ hash: story.titleAudioUr, text: story.titleUrduAerab || story.titleUrdu, lang: 'ur-PK' });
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

    // 2. Classic Printed Children's Picture Book Card
    const bookCard = document.createElement('section');
    bookCard.className = 'book-card';
    bookCard.id = 'bookCard';
    renderBookSpread(bookCard, story);
    readerWrap.appendChild(bookCard);

    // 2b. Parent-only Watercolor Redraw Bar for AI-generated stories
    if (story.isAiGenerated && window.KidsAiStory) {
      const aiCfg = window.KidsAiStory.getConfigSummary();
      const isMoral = currentPageIdx >= story.lines.length;
      const slot = window.KidsAiStory.storySceneSlot(story, currentPageIdx, isMoral);
      const slotKey = `${story.id}:${slot}`;
      const isPainting = generatingArtSlots.has(slotKey);

      const artBar = document.createElement('div');
      artBar.className = 'ai-art-toolbar';
      artBar.innerHTML = `<div class="ai-art-toolbar-info"><span>✨ Today's New Story · Scene ${slot + 1} of 4</span></div>`;

      const barBtns = document.createElement('div');
      barBtns.style.display = 'flex';
      barBtns.style.gap = '6px';

      const redrawBtn = document.createElement('button');
      redrawBtn.type = 'button';
      redrawBtn.className = 'secondary-btn';
      redrawBtn.disabled = isPainting;
      redrawBtn.innerHTML = isPainting
        ? '<span class="btn-spinner"></span><span>Painting…</span>'
        : `${SVG.shuffle}<span>Redraw Scene</span>`;
      redrawBtn.addEventListener('click', () => {
        if (!aiCfg.hasKey) {
          openParentSettings(true);
          return;
        }
        paintAiSceneSlot(story, slot, true);
      });
      barBtns.appendChild(redrawBtn);

      artBar.appendChild(barBtns);
      readerWrap.appendChild(artBar);
    }

    // 3. New Picture Words (with 3-tab Origin / Letters / Example expandable card)
    if (story.vocabulary && story.vocabulary.length) {
      const vocabCard = document.createElement('section');
      vocabCard.className = 'section-card';
      vocabCard.id = 'vocabSection';
      renderStoryVocabSection(vocabCard, story);
      readerWrap.appendChild(vocabCard);
    }

    // 4. Play & Learn Games Hub
    if (story.vocabulary && story.vocabulary.length >= 3 && window.KidsGames) {
      const gamesCard = document.createElement('section');
      gamesCard.className = 'section-card';
      mountGamesHub(gamesCard, `story:${story.id}`, story.vocabulary);
      readerWrap.appendChild(gamesCard);
    }

    // 5. Comprehension Quiz
    if (story.quiz) {
      const quizCard = document.createElement('section');
      quizCard.className = 'section-card';
      renderQuizSection(quizCard, story);
      readerWrap.appendChild(quizCard);
    }

    // 6. Talk Together ("What Would You Pick?" Amber Card — 1:1 PostStoryActivities.kt)
    if (story.spark) {
      const sparkCard = document.createElement('section');
      sparkCard.className = 'section-card amber-section';
      renderSparkSection(sparkCard, story);
      readerWrap.appendChild(sparkCard);
    }

    // 7. Rich Story Completion Card (1:1 PostStoryActivities.kt)
    const compCard = document.createElement('section');
    compCard.id = 'storyCompletionCard';
    renderCompletionCard(compCard, story);
    readerWrap.appendChild(compCard);

    appEl.appendChild(readerWrap);
    updateReadToMeButton();
    updateSpeakingHighlights();
  }

  function renderBookSpread(bookCard, story) {
    bookCard.innerHTML = '';
    const totalPages = story.lines.length + 1;
    currentPageIdx = Math.max(0, Math.min(currentPageIdx, totalPages - 1));
    const visited = getVisitedSet(story.id);
    visited.add(currentPageIdx);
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
          renderReader(story);
        } else if (dx > 0 && currentPageIdx > 0) {
          currentPageIdx--;
          renderReader(story);
        }
      }
    }, { passive: true });

    const pageData = isMoral ? story.moral : story.lines[currentPageIdx];
    const keyPrefix = isMoral ? 'moral' : `line-${currentPageIdx}`;
    const artOnTop = isMoral || (currentPageIdx % 2 === 1);

    const artWrap = document.createElement('div');
    artWrap.className = 'book-art-wrap';
    artWrap.title = 'Tap picture to hear this page';

    let artSrc = `./images/${pageData.image}`;
    let isPaintingSlot = false;
    if (story.isAiGenerated && window.KidsAiStory) {
      const slot = window.KidsAiStory.storySceneSlot(story, currentPageIdx, isMoral);
      const cachedUrl = generatedArtUrls[story.id] && generatedArtUrls[story.id][slot];
      if (cachedUrl) artSrc = cachedUrl;
      isPaintingSlot = generatingArtSlots.has(`${story.id}:${slot}`);
    }

    const img = document.createElement('img');
    img.className = 'book-art';
    img.src = artSrc;
    img.alt = pageData.english;
    artWrap.appendChild(img);

    if (isPaintingSlot) {
      const ov = document.createElement('div');
      ov.className = 'art-painting-overlay';
      ov.innerHTML = '<div class="loading-spinner"></div><span>Painting watercolor scene…</span>';
      artWrap.appendChild(ov);
    }

    artWrap.addEventListener('click', () => narrateSinglePage(pageData, keyPrefix));

    const textBlock = document.createElement('div');
    textBlock.className = 'book-text-block' + (artOnTop ? ' art-top' : '');

    if (state.lang !== 'ur' && pageData.english) {
      const enBtn = document.createElement('button');
      enBtn.type = 'button';
      enBtn.className = 'sentence-btn';
      enBtn.dataset.speakKey = `${keyPrefix}-en`;

      const enSpan = document.createElement('span');
      enSpan.className = 'sentence-en';
      enSpan.textContent = isMoral ? `Lesson: ${pageData.english}` : pageData.english;
      enBtn.appendChild(enSpan);

      const spk = document.createElement('span');
      spk.className = 'speaker-dot';
      spk.innerHTML = SVG.volumeSm;
      enBtn.appendChild(spk);

      enBtn.addEventListener('click', () => AudioEngine.playHash(pageData.audioEn, `${keyPrefix}-en`, pageData.english, 'en-US'));
      textBlock.appendChild(enBtn);
    }

    if (state.lang === 'both' && pageData.english) {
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
      const displayUr = urduText(pageData.urdu, pageData.urduAerab);
      urSpan.textContent = isMoral ? `سبق: ${displayUr}` : displayUr;
      urBtn.appendChild(urSpan);

      urBtn.addEventListener('click', () => AudioEngine.playHash(pageData.audioUr, `${keyPrefix}-ur`, pageData.urduAerab || pageData.urdu, 'ur-PK'));
      textBlock.appendChild(urBtn);
    }

    if (isMoral) {
      const badge = document.createElement('div');
      badge.className = 'moral-star-badge';
      badge.textContent = '🌟';
      pageEl.appendChild(badge);
      pageEl.appendChild(artWrap);
      pageEl.appendChild(textBlock);
    } else if (artOnTop) {
      pageEl.appendChild(artWrap);
      pageEl.appendChild(textBlock);
    } else {
      pageEl.appendChild(textBlock);
      pageEl.appendChild(artWrap);
    }

    bookCard.appendChild(pageEl);

    const hairline = document.createElement('div');
    hairline.className = 'book-divider-line';
    bookCard.appendChild(hairline);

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
        renderReader(story);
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
      else if (visited.has(i)) dot.classList.add('visited');
      dot.setAttribute('aria-label', i === totalPages - 1 ? 'Lesson page' : `Page ${i + 1}`);
      dot.addEventListener('click', () => {
        currentPageIdx = i;
        renderReader(story);
      });
      dots.appendChild(dot);
    }

    const counter = document.createElement('div');
    counter.className = 'page-counter' + (state.lang === 'ur' ? ' urdu' : '');
    counter.textContent = isMoral
      ? (state.lang === 'ur' ? 'سبق' : 'Lesson')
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
        renderReader(story);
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
    if (state.lang !== 'ur' && pageData.english) {
      items.push({ hash: pageData.audioEn, text: pageData.english, lang: 'en-US', key: `${keyPrefix}-en` });
    }
    if (state.lang !== 'en') {
      items.push({ hash: pageData.audioUr, text: pageData.urduAerab || pageData.urdu, lang: 'ur-PK', key: `${keyPrefix}-ur` });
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
      if (state.lang !== 'ur' && line.english) {
        items.push({ hash: line.audioEn, text: line.english, lang: 'en-US', pageIdx: i, key: `line-${i}-en` });
      }
      if (state.lang !== 'en') {
        items.push({ hash: line.audioUr, text: line.urduAerab || line.urdu, lang: 'ur-PK', pageIdx: i, key: `line-${i}-ur` });
      }
    }
    const moralIdx = story.lines.length;
    if (state.lang !== 'ur' && story.moral && story.moral.english) {
      items.push({ hash: story.moral.audioEn, text: story.moral.english, lang: 'en-US', pageIdx: moralIdx, key: 'moral-en' });
    }
    if (state.lang !== 'en' && story.moral) {
      items.push({ hash: story.moral.audioUr, text: story.moral.urduAerab || story.moral.urdu, lang: 'ur-PK', pageIdx: moralIdx, key: 'moral-ur' });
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
          const compCard = document.getElementById('storyCompletionCard');
          if (compCard) renderCompletionCard(compCard, story);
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
        const compCard = document.getElementById('storyCompletionCard');
        if (compCard) renderCompletionCard(compCard, story);
      }
    );
  }

  // ==================== NEW WORDS + 3-TAB DETAIL CARD (1:1 StoryVocabCard.kt) ====================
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
      if (state.lang !== 'ur') items.push({ hash: v.audioEn, text: v.english, lang: 'en-US' });
      if (state.lang !== 'en') items.push({ hash: v.audioUr, text: v.urduAerab || v.urdu, lang: 'ur-PK' });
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
      em.className = 'vocab-emoji-badge';
      em.textContent = vocab.emoji || '✨';

      const saveBtn = document.createElement('button');
      saveBtn.type = 'button';
      saveBtn.className = 'bookmark-btn' + (isSaved ? ' saved' : '');
      saveBtn.setAttribute('aria-label', isSaved ? 'Remove saved word' : 'Save word');
      saveBtn.innerHTML = isSaved ? SVG.bookmarkFilled : SVG.bookmarkOutline;
      saveBtn.addEventListener('click', (e) => {
        e.stopPropagation();
        toggleSaveVocab(story.id, vocab.id);
        rerender();
      });

      top.appendChild(em);
      top.appendChild(saveBtn);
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
          activeVocabTab = 0;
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
        }, rerender);
        grid.appendChild(detail);
      }
    });
  }

  function buildVocabDetailCard(vocab, onClose, rerender) {
    const isUrduOnly = state.lang === 'ur';
    const detail = document.createElement('div');
    detail.className = 'vocab-detail-card';

    const head = document.createElement('div');
    head.className = 'vocab-detail-head';

    const words = document.createElement('div');
    words.className = 'vocab-detail-words';

    const em = document.createElement('span');
    em.className = 'vocab-emoji-badge';
    em.style.width = '44px';
    em.style.height = '44px';
    em.style.fontSize = '1.5rem';
    em.textContent = vocab.emoji || '✨';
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

    const headBtns = document.createElement('div');
    headBtns.style.display = 'flex';
    headBtns.style.gap = '6px';

    const playBtn = document.createElement('button');
    playBtn.type = 'button';
    playBtn.className = 'icon-btn';
    playBtn.setAttribute('aria-label', `Read word ${vocab.english}`);
    playBtn.innerHTML = SVG.volumeSm;
    playBtn.addEventListener('click', () => AudioEngine.playWord(vocab));

    const closeBtn = document.createElement('button');
    closeBtn.type = 'button';
    closeBtn.className = 'icon-btn';
    closeBtn.setAttribute('aria-label', 'Close word details');
    closeBtn.innerHTML = SVG.chevronUp;
    closeBtn.addEventListener('click', onClose);

    headBtns.appendChild(playBtn);
    headBtns.appendChild(closeBtn);
    head.appendChild(words);
    head.appendChild(headBtns);
    detail.appendChild(head);

    // 3-Tab Body (Origin | Letters | Example — matching Android StoryVocabCard.kt)
    const body = document.createElement('div');
    body.className = 'vocab-detail-body';

    const tabLabels = isUrduOnly ? ['اصل', 'حروف', 'مثال'] : ['Origin', 'Letters', 'Example'];
    const tabBar = document.createElement('div');
    tabBar.className = 'vocab-tab-bar';
    tabLabels.forEach((label, idx) => {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'vocab-tab-btn' + (isUrduOnly ? ' urdu' : '') + (activeVocabTab === idx ? ' active' : '');
      btn.textContent = label;
      btn.addEventListener('click', () => {
        activeVocabTab = idx;
        rerender();
      });
      tabBar.appendChild(btn);
    });
    body.appendChild(tabBar);

    const pane = document.createElement('div');
    pane.style.display = 'flex';
    pane.style.flexDirection = 'column';
    pane.style.gap = '8px';

    if (activeVocabTab === 0) {
      // Origin & Meaning Tab
      const meaningEn = vocab.meaningEnglish || `A key word from this story (${vocab.english}).`;
      const originEn = vocab.originEnglish || `In Urdu, "${vocab.english}" is "${vocab.urdu}".`;
      const meaningUr = vocab.meaningUrdu || `کہانی کا اہم لفظ: ${vocab.urdu}`;
      const originUr = vocab.originUrdu || `اُردو میں ${vocab.urdu} روزمرہ بول چال کا خوبصورت لفظ ہے۔`;

      if (state.lang !== 'ur') {
        const b = document.createElement('button');
        b.type = 'button';
        b.className = 'sentence-btn';
        b.innerHTML = `<span style="font-weight:700;font-size:0.92rem;">Meaning: ${escapeHtml(meaningEn)}</span><span class="speaker-dot">${SVG.volumeSm}</span>`;
        b.addEventListener('click', () => AudioEngine.playHash(vocab.originAudioEn, null, `${vocab.english}. ${meaningEn} ${originEn}`, 'en-US'));
        pane.appendChild(b);

        const o = document.createElement('div');
        o.style.fontSize = '0.84rem';
        o.style.color = 'var(--muted)';
        o.style.padding = '0 8px';
        o.textContent = `Word Story: ${originEn}`;
        pane.appendChild(o);
      }
      if (state.lang === 'both') {
        const div = document.createElement('div');
        div.className = 'settings-divider';
        pane.appendChild(div);
      }
      if (state.lang !== 'en') {
        const b = document.createElement('button');
        b.type = 'button';
        b.className = 'sentence-btn urdu-btn';
        b.innerHTML = `<span class="speaker-dot">${SVG.volumeSm}</span><span class="urdu" style="font-size:1.3rem;flex:1;">${escapeHtml(meaningUr)}</span>`;
        b.addEventListener('click', () => AudioEngine.playHash(vocab.originAudioUr, null, `${meaningUr} ${originUr}`, 'ur-PK'));
        pane.appendChild(b);

        const o = document.createElement('div');
        o.className = 'urdu';
        o.style.fontSize = '1.22rem';
        o.style.color = 'var(--muted)';
        o.style.textAlign = 'right';
        o.style.padding = '0 8px';
        o.textContent = originUr;
        pane.appendChild(o);
      }
    } else if (activeVocabTab === 1) {
      // Letters Tab
      const hint = document.createElement('div');
      hint.className = 'letters-block-label' + (isUrduOnly ? ' urdu' : '');
      hint.textContent = isUrduOnly ? 'حرف سننے کے لیے چھوئیں!' : 'Tap a letter to hear it!';
      pane.appendChild(hint);

      if (state.lang !== 'ur' && Array.isArray(vocab.englishLetters) && vocab.englishLetters.length) {
        const row = document.createElement('div');
        row.className = 'letters-row';
        vocab.englishLetters.forEach((ch) => {
          const hash = ENGLISH_LETTER_MAP[String(ch).toUpperCase()];
          const tile = document.createElement('button');
          tile.type = 'button';
          tile.className = 'letter-tile';
          tile.innerHTML = `<span class="letter-glyph-en">${escapeHtml(ch)}</span>`;
          tile.addEventListener('click', () => {
            tile.classList.add('active-tile');
            setTimeout(() => tile.classList.remove('active-tile'), 480);
            AudioEngine.playHash(hash, null, ch, 'en-US');
          });
          row.appendChild(tile);
        });
        pane.appendChild(row);
      }

      if (state.lang !== 'en' && Array.isArray(vocab.urduLetters) && vocab.urduLetters.length) {
        const row = document.createElement('div');
        row.className = 'letters-row rtl-letters';
        vocab.urduLetters.forEach((glyph) => {
          const meta = URDU_LETTER_MAP.get(glyph);
          const tile = document.createElement('button');
          tile.type = 'button';
          tile.className = 'letter-tile ur-tile';
          let inner = `<span class="letter-glyph-ur">${escapeHtml(glyph)}</span>`;
          if (meta && meta.romanName && state.lang !== 'ur') {
            inner += `<span class="letter-sub">${escapeHtml(meta.romanName)}</span>`;
          }
          tile.innerHTML = inner;
          tile.addEventListener('click', () => {
            tile.classList.add('active-tile');
            setTimeout(() => tile.classList.remove('active-tile'), 480);
            AudioEngine.playHash(meta && meta.audio, null, (meta && meta.spokenName) || glyph, 'ur-PK');
          });
          row.appendChild(tile);
        });
        pane.appendChild(row);
      }
    } else {
      // Example Tab
      if (state.lang !== 'ur' && vocab.exampleEnglish) {
        const b = document.createElement('button');
        b.type = 'button';
        b.className = 'sentence-btn';
        b.innerHTML = `<span style="font-weight:700;font-size:0.96rem;">${escapeHtml(vocab.exampleEnglish)}</span><span class="speaker-dot">${SVG.volumeSm}</span>`;
        b.addEventListener('click', () => AudioEngine.playHash(vocab.exampleAudioEn, null, vocab.exampleEnglish, 'en-US'));
        pane.appendChild(b);
      }
      if (state.lang !== 'en' && vocab.exampleUrdu) {
        const b = document.createElement('button');
        b.type = 'button';
        b.className = 'sentence-btn urdu-btn';
        b.innerHTML = `<span class="speaker-dot">${SVG.volumeSm}</span><span class="urdu" style="font-size:1.45rem;flex:1;">${escapeHtml(urduText(vocab.exampleUrdu, vocab.exampleUrduAerab))}</span>`;
        b.addEventListener('click', () => AudioEngine.playHash(vocab.exampleAudioUr, null, vocab.exampleUrduAerab || vocab.exampleUrdu, 'ur-PK'));
        pane.appendChild(b);
      }
      if (state.lang === 'both' && vocab.romanHint) {
        const p = document.createElement('div');
        p.className = 'roman-hint';
        p.style.padding = '0 8px';
        p.textContent = `Pronunciation: ${vocab.romanHint}`;
        pane.appendChild(p);
      }
    }

    body.appendChild(pane);

    const dots = document.createElement('div');
    dots.className = 'vocab-pager-dots';
    for (let i = 0; i < 3; i++) {
      const d = document.createElement('span');
      d.className = 'vocab-pager-dot' + (activeVocabTab === i ? ' active' : '');
      dots.appendChild(d);
    }
    body.appendChild(dots);

    detail.appendChild(body);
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
          showToast('+1 Star earned ⭐');
        }
        saveState();
        const compCard = document.getElementById('storyCompletionCard');
        const activeStory = currentStoryId ? findStoryById(currentStoryId) : null;
        if (compCard && activeStory) renderCompletionCard(compCard, activeStory);
      },
      playWord: (v) => AudioEngine.playWord(v),
      playHash: (h, text, lang) => AudioEngine.playHash(h, null, text, lang),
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

    if (state.lang !== 'ur' && quiz.promptEnglish) {
      const pEn = document.createElement('button');
      pEn.type = 'button';
      pEn.className = 'sentence-btn';
      pEn.innerHTML = `<span style="font-weight:800;">${escapeHtml(quiz.promptEnglish)}</span><span class="speaker-dot">${SVG.volumeSm}</span>`;
      pEn.addEventListener('click', () => AudioEngine.playHash(quiz.promptAudioEn, null, quiz.promptEnglish, 'en-US'));
      card.appendChild(pEn);
    }
    if (state.lang !== 'en' && quiz.promptUrdu) {
      const pUr = document.createElement('button');
      pUr.type = 'button';
      pUr.className = 'sentence-btn urdu-btn';
      pUr.innerHTML = `<span class="speaker-dot">${SVG.volumeSm}</span><span class="urdu" style="font-size:1.48rem;flex:1;">${escapeHtml(urduText(quiz.promptUrdu, quiz.promptUrduAerab))}</span>`;
      pUr.addEventListener('click', () => AudioEngine.playHash(quiz.promptAudioUr, null, quiz.promptUrduAerab || quiz.promptUrdu, 'ur-PK'));
      card.appendChild(pUr);
    }

    const optsWrap = document.createElement('div');
    optsWrap.className = 'quiz-options';

    const count = Math.max((quiz.optionsEnglish || []).length, (quiz.optionsUrdu || []).length);
    for (let i = 0; i < count; i++) {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'quiz-option';
      if (savedAns === i) {
        btn.classList.add(i === quiz.correctIndex ? 'correct' : 'wrong');
      }

      const textCol = document.createElement('div');
      textCol.className = 'quiz-option-text';
      if (state.lang !== 'ur' && quiz.optionsEnglish && quiz.optionsEnglish[i]) {
        const en = document.createElement('span');
        en.style.fontWeight = '800';
        en.textContent = quiz.optionsEnglish[i];
        textCol.appendChild(en);
      }
      if (state.lang !== 'en' && quiz.optionsUrdu && quiz.optionsUrdu[i]) {
        const ur = document.createElement('span');
        ur.className = 'urdu';
        ur.style.fontSize = '1.38rem';
        ur.style.textAlign = 'right';
        ur.textContent = urduText(quiz.optionsUrdu[i], quiz.optionsUrduAerab && quiz.optionsUrduAerab[i]);
        textCol.appendChild(ur);
      }
      btn.appendChild(textCol);

      if (savedAns === i && i === quiz.correctIndex) {
        const ic = document.createElement('span');
        ic.style.color = 'var(--success)';
        ic.innerHTML = SVG.checkCircle;
        btn.appendChild(ic);
      }

      btn.addEventListener('click', () => {
        const prevCorrect = state.quizAnswers[story.id] === quiz.correctIndex;
        state.quizAnswers[story.id] = i;
        saveState();
        if (i === quiz.correctIndex) {
          if (!prevCorrect) {
            addStars(1);
            showToast('Correct! +1 Star ⭐');
          }
          const h = state.lang === 'en' ? DATA.praise.correctEn : DATA.praise.shabashCorrectUr;
          AudioEngine.playHash(h);
        } else {
          showToast('Almost! Try another answer.');
        }
        renderQuizSection(card, story);
        const compCard = document.getElementById('storyCompletionCard');
        if (compCard) renderCompletionCard(compCard, story);
      });
      optsWrap.appendChild(btn);
    }
    card.appendChild(optsWrap);
  }

  // ==================== TALK TOGETHER ("What Would You Pick?" — 1:1 PostStoryActivities.kt) ====================
  function renderSparkSection(card, story) {
    card.innerHTML = '';
    const spark = story.spark;

    const head = document.createElement('div');
    head.className = 'section-head' + (state.lang === 'ur' ? ' rtl-head' : '');
    const titleGroup = document.createElement('div');
    titleGroup.className = 'section-title-group';
    titleGroup.innerHTML = `<span style="color:var(--amber-title);display:inline-flex;">${SVG.sparkle}</span>`;
    if (state.lang !== 'ur') {
      const h = document.createElement('h3');
      h.className = 'section-title-en';
      h.textContent = 'What Would You Pick?';
      titleGroup.appendChild(h);
    }
    if (state.lang !== 'en') {
      const u = document.createElement('span');
      u.className = 'section-title-ur urdu';
      u.textContent = 'آپ کیا چُنیں گے؟';
      titleGroup.appendChild(u);
    }
    head.appendChild(titleGroup);

    const speakQBtn = document.createElement('button');
    speakQBtn.type = 'button';
    speakQBtn.className = 'icon-btn';
    speakQBtn.setAttribute('aria-label', 'Read question aloud');
    speakQBtn.innerHTML = SVG.volumeSm;
    speakQBtn.addEventListener('click', () => {
      const seq = [];
      if (state.lang !== 'ur') seq.push({ hash: spark.questionAudioEn, text: spark.questionEn, lang: 'en-US' });
      if (state.lang !== 'en') seq.push({ hash: spark.questionAudioUr, text: spark.questionUrAerab || spark.questionUr, lang: 'ur-PK' });
      AudioEngine.startSequence(seq);
    });
    head.appendChild(speakQBtn);
    card.appendChild(head);

    if (state.lang !== 'ur' && spark.questionEn) {
      const qEn = document.createElement('div');
      qEn.style.fontWeight = '800';
      qEn.style.fontSize = '0.96rem';
      qEn.textContent = spark.questionEn;
      card.appendChild(qEn);
    }
    if (state.lang !== 'en' && spark.questionUr) {
      const qUr = document.createElement('div');
      qUr.className = 'urdu';
      qUr.style.fontSize = '1.42rem';
      qUr.style.textAlign = 'right';
      qUr.style.color = state.lang === 'both' ? 'var(--muted)' : 'var(--ink)';
      qUr.textContent = urduText(spark.questionUr, spark.questionUrAerab);
      card.appendChild(qUr);
    }

    const choicesWrap = document.createElement('div');
    choicesWrap.className = 'spark-choices';

    (spark.choices || []).forEach((choice, idx) => {
      const isSelected = activeSparkIdx === idx;
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'quiz-option' + (isSelected ? ' correct' : '');

      const em = document.createElement('span');
      em.style.fontSize = '1.5rem';
      em.textContent = choice.emoji || '✨';
      btn.appendChild(em);

      const textCol = document.createElement('div');
      textCol.className = 'quiz-option-text';
      if (state.lang !== 'ur') {
        const en = document.createElement('span');
        en.style.fontWeight = isSelected ? '800' : '700';
        en.textContent = choice.labelEn;
        textCol.appendChild(en);
      }
      if (state.lang !== 'en') {
        const ur = document.createElement('span');
        ur.className = 'urdu';
        ur.style.fontSize = '1.34rem';
        ur.style.textAlign = 'right';
        ur.textContent = urduText(choice.labelUr, choice.labelUrAerab);
        textCol.appendChild(ur);
      }
      btn.appendChild(textCol);

      if (isSelected) {
        const ic = document.createElement('span');
        ic.style.color = 'var(--success)';
        ic.innerHTML = SVG.checkCircle;
        btn.appendChild(ic);
      }

      btn.addEventListener('click', () => {
        activeSparkIdx = idx;
        renderSparkSection(card, story);
        const seq = [];
        if (state.lang !== 'ur') seq.push({ hash: choice.reactionAudioEn, text: choice.reactionEn, lang: 'en-US' });
        if (state.lang !== 'en') seq.push({ hash: choice.reactionAudioUr, text: choice.reactionUrAerab || choice.reactionUr, lang: 'ur-PK' });
        AudioEngine.startSequence(seq);
      });
      choicesWrap.appendChild(btn);
    });
    card.appendChild(choicesWrap);

    if (activeSparkIdx !== null && spark.choices && spark.choices[activeSparkIdx]) {
      const chosen = spark.choices[activeSparkIdx];
      const box = document.createElement('div');
      box.className = 'spark-reaction';

      const icon = document.createElement('span');
      icon.style.fontSize = '1.4rem';
      icon.textContent = '💬';
      box.appendChild(icon);

      const body = document.createElement('div');
      body.className = 'spark-reaction-body';
      if (state.lang !== 'ur') {
        const en = document.createElement('div');
        en.style.fontWeight = '700';
        en.style.fontSize = '0.92rem';
        en.textContent = chosen.reactionEn;
        body.appendChild(en);
      }
      if (state.lang !== 'en') {
        const ur = document.createElement('div');
        ur.className = 'urdu';
        ur.style.fontSize = '1.38rem';
        ur.style.textAlign = 'right';
        ur.textContent = urduText(chosen.reactionUr, chosen.reactionUrAerab);
        body.appendChild(ur);
      }
      box.appendChild(body);

      const spk = document.createElement('button');
      spk.type = 'button';
      spk.className = 'icon-btn';
      spk.setAttribute('aria-label', 'Read response aloud');
      spk.innerHTML = SVG.volumeSm;
      spk.addEventListener('click', () => {
        const seq = [];
        if (state.lang !== 'ur') seq.push({ hash: chosen.reactionAudioEn, text: chosen.reactionEn, lang: 'en-US' });
        if (state.lang !== 'en') seq.push({ hash: chosen.reactionAudioUr, text: chosen.reactionUrAerab || chosen.reactionUr, lang: 'ur-PK' });
        AudioEngine.startSequence(seq);
      });
      box.appendChild(spk);
      card.appendChild(box);
    }
  }

  // ==================== STORY COMPLETION CARD (1:1 PostStoryActivities.kt) ====================
  function renderCompletionCard(card, story) {
    card.innerHTML = '';
    const isRead = state.readStories.includes(story.id);
    const totalPages = story.lines.length + 1;
    const visitedCount = Math.min(totalPages, getVisitedSet(story.id).size);
    const allPagesDone = visitedCount >= totalPages;
    const quizSolved = story.quiz && state.quizAnswers[story.id] === story.quiz.correctIndex;
    const solvedGames = (state.solvedGames[`story:${story.id}`] || []).length;
    const isUrduOnly = state.lang === 'ur';

    card.className = 'completion-card' + (isRead ? ' is-complete' : '');

    const pills = document.createElement('div');
    pills.className = 'completion-pills';

    const mkPill = (label, done) => {
      const el = document.createElement('span');
      el.className = 'mini-check-pill' + (done ? ' done' : '') + (isUrduOnly ? ' urdu' : '');
      el.innerHTML = `${done ? SVG.checkCircle : SVG.circleOutline}<span>${label}</span>`;
      return el;
    };

    pills.appendChild(mkPill(
      isUrduOnly ? `صفحات ${visitedCount}/${totalPages}` : `Pages ${visitedCount}/${totalPages}`,
      allPagesDone
    ));
    if (story.quiz) {
      pills.appendChild(mkPill(isUrduOnly ? 'سوال' : 'Quiz', !!quizSolved));
    }
    if (story.vocabulary && story.vocabulary.length >= 3) {
      const gLbl = isUrduOnly
        ? (solvedGames > 0 ? `کھیل ${solvedGames}/4` : 'کھیل')
        : (solvedGames > 0 ? `Games ${solvedGames}/4` : 'Games');
      pills.appendChild(mkPill(gLbl, solvedGames > 0));
    }
    card.appendChild(pills);

    const allStories = getAllStories();
    const curIdx = allStories.findIndex((s) => s.id === story.id);
    const afterCurrent = curIdx >= 0 ? allStories.slice(curIdx + 1) : [];
    const nextStory = afterCurrent.find((s) => !state.readStories.includes(s.id))
      || allStories.find((s) => s.id !== story.id && !state.readStories.includes(s.id))
      || afterCurrent[0]
      || allStories.find((s) => s.id !== story.id);

    if (!isRead) {
      const markBtn = document.createElement('button');
      markBtn.type = 'button';
      markBtn.className = 'primary-btn full-width' + (isUrduOnly ? ' urdu' : '');
      markBtn.innerHTML = `<span style="color:#F59E0B;display:inline-flex;">${SVG.starFilled}</span><span>${
        isUrduOnly ? 'میں نے یہ کہانی پڑھ لی! (+1 ستارہ)' : 'I Read This Story! (+1 Star)'
      }</span>`;
      markBtn.addEventListener('click', () => {
        markStoryRead(story.id, false);
        AudioEngine.playPraise(true);
        renderReader(story);
      });
      card.appendChild(markBtn);
    } else {
      const heading = document.createElement('div');
      heading.className = 'completion-heading';
      if (state.lang !== 'ur') {
        const en = document.createElement('div');
        en.style.fontWeight = '900';
        en.style.fontSize = '1.02rem';
        en.textContent = 'Story Complete! Great Job! ⭐';
        heading.appendChild(en);
      }
      if (state.lang !== 'en') {
        const ur = document.createElement('div');
        ur.className = 'urdu';
        ur.style.fontSize = state.lang === 'both' ? '1.28rem' : '1.46rem';
        ur.textContent = 'شاباش! آپ نے پوری کہانی مکمل کر لی۔';
        heading.appendChild(ur);
      }
      card.appendChild(heading);

      const actRow = document.createElement('div');
      actRow.className = 'completion-actions';

      const againBtn = document.createElement('button');
      againBtn.type = 'button';
      againBtn.className = 'secondary-btn' + (isUrduOnly ? ' urdu' : '');
      againBtn.style.borderRadius = '14px';
      againBtn.innerHTML = `${SVG.replay}<span>${isUrduOnly ? 'دوبارہ پڑھیں' : 'Read Again'}</span>`;
      againBtn.addEventListener('click', () => {
        currentPageIdx = 0;
        renderReader(story);
        window.scrollTo({ top: 0, behavior: 'smooth' });
      });
      actRow.appendChild(againBtn);

      if (nextStory) {
        const nextBtn = document.createElement('button');
        nextBtn.type = 'button';
        nextBtn.className = 'primary-btn success-btn' + (isUrduOnly ? ' urdu' : '');
        nextBtn.innerHTML = `<span>${isUrduOnly ? 'اگلی کہانی' : 'Next Story'}</span>${SVG.arrowForward}`;
        nextBtn.addEventListener('click', () => navigateToStory(nextStory.id));
        actRow.appendChild(nextBtn);
      }
      card.appendChild(actRow);
    }
  }

  // ==================== PARENT CONTROLS (1:1 ParentApiKeyDialog) ====================
  function closeParentSettings() {
    parentUnlocked = false;
    parentShowPinPrompt = false;
    expandApiKeyInitially = false;
    parentPinInput = '';
    parentPinConfirm = '';
    parentRevealPin = false;
    parentPinError = '';
    parentKeyDraft = '';
    parentRevealKey = false;
    parentVerifyMsg = '';
    parentConfirmClear = false;
    parentShowChangePin = false;
    parentCurrentPin = '';
    parentNewPin = '';
    parentConfirmNewPin = '';
    parentPinMsg = '';
    settingsBackdrop.classList.add('hidden');
  }

  async function openParentSettings(expandKey) {
    expandApiKeyInitially = !!expandKey;
    const aiCfg = window.KidsAiStory ? window.KidsAiStory.getConfigSummary() : { hasKey: false, hasParentPin: false };
    // Always require Parent PIN unlock every time Parent Settings opens (matches Android ParentLockGate)
    parentUnlocked = false;
    parentShowPinPrompt = !!expandKey;
    parentShowKeySection = aiCfg.hasKey || expandApiKeyInitially;
    parentPinInput = '';
    parentPinConfirm = '';
    parentRevealPin = false;
    parentPinError = '';
    parentKeyDraft = '';
    parentRevealKey = false;
    parentVerifyMsg = '';
    parentCacheMsg = '';
    parentShowChangePin = false;
    parentCurrentPin = '';
    parentNewPin = '';
    parentConfirmNewPin = '';
    parentPinMsg = '';
    renderSettingsStats();
    syncVoiceOverview();
    if (window.KidsAiStory) {
      parentCacheStats = await window.KidsAiStory.getCacheStats();
    }
    renderParentControlsPanel();
    settingsBackdrop.classList.remove('hidden');
  }

  function buildPinInputWithToggle(placeholder, value, onInput) {
    const wrap = document.createElement('div');
    wrap.className = 'input-with-toggle';
    const input = document.createElement('input');
    input.type = parentRevealPin ? 'text' : 'password';
    input.inputMode = 'numeric';
    input.autocomplete = 'off';
    input.maxLength = 8;
    input.className = 'text-input';
    input.placeholder = placeholder;
    input.value = value;
    input.addEventListener('input', (e) => {
      const digits = e.target.value.replace(/\D/g, '').slice(0, 8);
      e.target.value = digits;
      onInput(digits);
    });
    wrap.appendChild(input);

    const eyeBtn = document.createElement('button');
    eyeBtn.type = 'button';
    eyeBtn.className = 'input-eye-btn';
    eyeBtn.innerHTML = parentRevealPin ? SVG.eyeOff : SVG.eye;
    eyeBtn.setAttribute('aria-label', parentRevealPin ? 'Hide PIN' : 'Show PIN');
    eyeBtn.addEventListener('click', () => {
      parentRevealPin = !parentRevealPin;
      renderParentControlsPanel();
    });
    wrap.appendChild(eyeBtn);
    return wrap;
  }

  function renderParentControlsPanel() {
    if (!parentControlsMount || !window.KidsAiStory) return;
    const ai = window.KidsAiStory;
    const cfg = ai.getConfigSummary();
    parentControlsMount.innerHTML = '';

    // Mandatory Parent Lock Gate (1:1 Android ParentApiKeyDialog.kt — kids cannot view or touch API key/storage)
    if (!parentUnlocked) {
      const gate = document.createElement('div');
      gate.className = 'parent-panel-card';

      if (!parentShowPinPrompt) {
        const unlockBtn = document.createElement('button');
        unlockBtn.type = 'button';
        unlockBtn.className = 'primary-btn full-width';
        unlockBtn.innerHTML = `${SVG.lock}<span>${cfg.hasParentPin ? 'Unlock Parent Controls' : 'Set Parent PIN & Unlock Controls'}</span>`;
        unlockBtn.addEventListener('click', () => {
          parentShowPinPrompt = true;
          parentPinInput = '';
          parentPinConfirm = '';
          parentPinError = '';
          renderParentControlsPanel();
        });
        gate.appendChild(unlockBtn);

        const desc = document.createElement('div');
        desc.className = 'setting-desc';
        desc.textContent = cfg.hasParentPin
          ? 'Locked behind your Parent PIN to protect your Gemini API key, AI drawings, and cached media.'
          : 'Create a 4–8 digit Parent PIN first to protect your Gemini API key, AI drawings, and media cache from kids.';
        gate.appendChild(desc);

        parentControlsMount.appendChild(gate);
        return;
      }

      if (!cfg.hasParentPin) {
        // First-time mandatory PIN creation (matches Android ParentLockGate)
        gate.innerHTML = `
          <div class="parent-section-title">${SVG.lock}<span>Create Parent PIN (4–8 digits)</span></div>
          <div class="setting-desc">Set a Parent PIN before adding or managing your Gemini API key.</div>
        `;

        gate.appendChild(buildPinInputWithToggle('New PIN (4–8 digits)', parentPinInput, (v) => {
          parentPinInput = v;
          parentPinError = '';
        }));

        const confirmInput = document.createElement('input');
        confirmInput.type = parentRevealPin ? 'text' : 'password';
        confirmInput.inputMode = 'numeric';
        confirmInput.autocomplete = 'off';
        confirmInput.maxLength = 8;
        confirmInput.className = 'text-input';
        confirmInput.placeholder = 'Confirm PIN';
        confirmInput.value = parentPinConfirm;
        confirmInput.addEventListener('input', (e) => {
          parentPinConfirm = e.target.value.replace(/\D/g, '').slice(0, 8);
          e.target.value = parentPinConfirm;
          parentPinError = '';
        });
        gate.appendChild(confirmInput);

        if (parentPinError) {
          const err = document.createElement('p');
          err.className = 'feedback-msg err';
          err.textContent = parentPinError;
          gate.appendChild(err);
        }

        const createBtn = document.createElement('button');
        createBtn.type = 'button';
        createBtn.className = 'primary-btn full-width';
        createBtn.textContent = 'Save PIN & Continue';
        createBtn.addEventListener('click', async () => {
          if (!ai.isValidPinFormat(parentPinInput)) {
            parentPinError = 'PIN must be 4 to 8 digits.';
            renderParentControlsPanel();
            return;
          }
          if (parentPinInput !== parentPinConfirm) {
            parentPinError = 'PINs do not match. Please try again.';
            renderParentControlsPanel();
            return;
          }
          const ok = await ai.setParentPin(parentPinInput);
          if (ok) {
            parentPinInput = '';
            parentPinConfirm = '';
            parentPinError = '';
            parentUnlocked = true;
            showToast('Parent PIN saved');
            renderParentControlsPanel();
          } else {
            parentPinError = 'Could not save PIN. Please try again.';
            renderParentControlsPanel();
          }
        });
        gate.appendChild(createBtn);
        parentControlsMount.appendChild(gate);
        return;
      }

      // Existing Parent PIN verification (with 5-attempt lockout matching Android)
      gate.innerHTML = `
        <div class="parent-section-title">${SVG.lock}<span>Enter Parent PIN</span></div>
        <div class="setting-desc">Enter your 4–8 digit Parent PIN to manage the Gemini API key, AI drawings, and cached media.</div>
      `;

      const pinWrap = buildPinInputWithToggle('Parent PIN', parentPinInput, (v) => {
        parentPinInput = v;
        parentPinError = '';
      });
      gate.appendChild(pinWrap);

      if (parentPinError) {
        const err = document.createElement('p');
        err.className = 'feedback-msg err';
        err.textContent = parentPinError;
        gate.appendChild(err);
      }

      const verifyAndUnlock = async () => {
        const res = await ai.verifyParentPin(parentPinInput);
        if (res.status === 'ok') {
          parentUnlocked = true;
          parentPinInput = '';
          parentPinError = '';
          renderParentControlsPanel();
        } else if (res.status === 'locked') {
          parentPinError = `Too many wrong attempts. Try again in ${res.remainingSeconds}s.`;
          parentPinInput = '';
          renderParentControlsPanel();
        } else {
          parentPinError = `Incorrect PIN (${res.remainingAttempts} attempts left).`;
          parentPinInput = '';
          renderParentControlsPanel();
        }
      };

      const pinField = pinWrap.querySelector('input');
      if (pinField) {
        pinField.addEventListener('keydown', (e) => {
          if (e.key === 'Enter') verifyAndUnlock();
        });
      }

      const unlockBtn = document.createElement('button');
      unlockBtn.type = 'button';
      unlockBtn.className = 'primary-btn full-width';
      unlockBtn.textContent = 'Unlock';
      unlockBtn.addEventListener('click', verifyAndUnlock);
      gate.appendChild(unlockBtn);
      parentControlsMount.appendChild(gate);
      return;
    }

    // 1. Parent Gemini API Key (BYOK) Card (Unlocked by Parent PIN)
    const keyCard = document.createElement('div');
    keyCard.className = 'parent-panel-card';

    const keyHead = document.createElement('div');
    keyHead.className = 'parent-section-head';
    keyHead.innerHTML = `<div class="parent-section-title">${SVG.key}<span>Parent Gemini API Key</span></div>`;
    const toggleBtn = document.createElement('button');
    toggleBtn.type = 'button';
    toggleBtn.className = 'icon-btn';
    toggleBtn.style.width = '32px';
    toggleBtn.style.height = '32px';
    toggleBtn.innerHTML = parentShowKeySection ? SVG.chevronUp : SVG.chevronDown;
    toggleBtn.setAttribute('aria-label', parentShowKeySection ? 'Hide API key section' : 'Show API key section');
    toggleBtn.addEventListener('click', () => {
      parentShowKeySection = !parentShowKeySection;
      renderParentControlsPanel();
    });
    keyHead.appendChild(toggleBtn);
    keyCard.appendChild(keyHead);

    if (parentShowKeySection) {
      const desc = document.createElement('div');
      desc.className = 'setting-desc';
      desc.textContent = 'Used strictly for Today\'s New Story (story text, optional Gemini voice & kid-safe watercolor drawings) using your own key saved locally in this browser. All 19 built-in stories work 100% offline without a key.';
      keyCard.appendChild(desc);

      if (cfg.hasKey) {
        const savedRow = document.createElement('div');
        savedRow.className = 'saved-key-pill';
        savedRow.innerHTML = `<span>Saved: ${escapeHtml(cfg.maskedKey)}</span>`;
        const delBtn = document.createElement('button');
        delBtn.type = 'button';
        delBtn.className = 'icon-btn';
        delBtn.style.width = '30px';
        delBtn.style.height = '30px';
        delBtn.style.color = 'var(--error)';
        delBtn.innerHTML = SVG.trash;
        delBtn.setAttribute('aria-label', 'Remove API key');
        delBtn.addEventListener('click', () => {
          ai.removeApiKey();
          parentVerifyMsg = 'Custom key removed.';
          parentVerifyOk = true;
          syncHeaderUi();
          renderParentControlsPanel();
        });
        savedRow.appendChild(delBtn);
        keyCard.appendChild(savedRow);

        // Voice Mode Chips (Device Voice vs Gemini Voice)
        const voiceRow = document.createElement('div');
        voiceRow.className = 'mode-chip-row';
        [
          { label: 'Device Voice', val: false },
          { label: 'Gemini Voice', val: true }
        ].forEach((opt) => {
          const btn = document.createElement('button');
          btn.type = 'button';
          btn.className = 'mode-chip' + (cfg.useGeminiTts === opt.val ? ' active' : '');
          btn.textContent = opt.label;
          btn.addEventListener('click', () => {
            ai.updateConfig({ useGeminiTts: opt.val });
            syncHeaderUi();
            renderParentControlsPanel();
          });
          voiceRow.appendChild(btn);
        });
        keyCard.appendChild(voiceRow);

        // Art Mode Chips (Scenic Art vs AI Drawings)
        const artRow = document.createElement('div');
        artRow.className = 'mode-chip-row';
        [
          { label: 'Scenic Art', val: false },
          { label: 'AI Drawings', val: true }
        ].forEach((opt) => {
          const btn = document.createElement('button');
          btn.type = 'button';
          btn.className = 'mode-chip' + (cfg.useAiStoryArt === opt.val ? ' active' : '');
          btn.textContent = opt.label;
          btn.addEventListener('click', () => {
            ai.updateConfig({ useAiStoryArt: opt.val });
            renderParentControlsPanel();
          });
          artRow.appendChild(btn);
        });
        keyCard.appendChild(artRow);

        const artNote = document.createElement('div');
        artNote.className = 'setting-desc';
        artNote.textContent = 'AI drawings paint modest, kid-safe watercolor scenes for Today\'s New Story and never depict Prophets or God.';
        keyCard.appendChild(artNote);
      }

      const inputWrap = document.createElement('div');
      inputWrap.className = 'input-with-toggle';
      const keyInput = document.createElement('input');
      keyInput.type = parentRevealKey ? 'text' : 'password';
      keyInput.className = 'text-input';
      keyInput.autocomplete = 'off';
      keyInput.spellcheck = false;
      keyInput.placeholder = 'Paste AIza... Gemini API key';
      keyInput.value = parentKeyDraft;
      keyInput.addEventListener('input', (e) => {
        parentKeyDraft = ai.sanitizeApiKeyInput(e.target.value);
        parentVerifyMsg = '';
      });
      inputWrap.appendChild(keyInput);

      const eyeBtn = document.createElement('button');
      eyeBtn.type = 'button';
      eyeBtn.className = 'input-eye-btn';
      eyeBtn.innerHTML = parentRevealKey ? SVG.eyeOff : SVG.eye;
      eyeBtn.setAttribute('aria-label', parentRevealKey ? 'Hide API key' : 'Show API key');
      eyeBtn.addEventListener('click', () => {
        parentRevealKey = !parentRevealKey;
        renderParentControlsPanel();
      });
      inputWrap.appendChild(eyeBtn);
      keyCard.appendChild(inputWrap);

      if (parentVerifyMsg) {
        const msg = document.createElement('p');
        msg.className = 'feedback-msg ' + (parentVerifyOk ? 'ok' : 'err');
        msg.textContent = parentVerifyMsg;
        keyCard.appendChild(msg);
      }

      const saveBtn = document.createElement('button');
      saveBtn.type = 'button';
      saveBtn.className = 'primary-btn full-width';
      saveBtn.disabled = parentVerifyBusy;
      saveBtn.innerHTML = parentVerifyBusy
        ? '<span class="btn-spinner"></span><span>Verifying…</span>'
        : '<span>Save &amp; Verify Key</span>';
      saveBtn.addEventListener('click', async () => {
        const candidate = ai.sanitizeApiKeyInput(parentKeyDraft);
        if (!candidate) {
          parentVerifyOk = false;
          parentVerifyMsg = 'Please paste your Gemini API key first.';
          renderParentControlsPanel();
          return;
        }
        parentVerifyBusy = true;
        parentVerifyMsg = '';
        renderParentControlsPanel();
        const res = await ai.validateApiKey(candidate);
        parentVerifyBusy = false;
        parentVerifyOk = !!res.ok;
        parentVerifyMsg = res.message;
        if (res.ok) {
          parentKeyDraft = '';
          storyGenNeedsKey = false;
          syncHeaderUi();
          if (!currentStoryId) renderShelf();
        }
        renderParentControlsPanel();
      });
      keyCard.appendChild(saveBtn);
    }

    parentControlsMount.appendChild(keyCard);

    // 2. New Story Media Cache Card
    const cacheCard = document.createElement('div');
    cacheCard.className = 'parent-panel-card';
    cacheCard.style.marginTop = '10px';
    cacheCard.innerHTML = `
      <div class="parent-section-head">
        <div class="parent-section-title">${SVG.cloud}<span>New Story Media Cache</span></div>
        <span style="font-weight:900;font-size:0.84rem;color:var(--primary);">${ai.formatBytes(parentCacheStats.bytes)}</span>
      </div>
      <div class="setting-desc">Voice clips and watercolor drawings generated for Today's New Stories are cached here — clearing this keeps your reading progress and saved words.</div>
    `;

    if (!parentConfirmClear) {
      const clearBtn = document.createElement('button');
      clearBtn.type = 'button';
      clearBtn.className = 'secondary-btn';
      clearBtn.style.borderRadius = '12px';
      clearBtn.disabled = parentCacheStats.bytes <= 0;
      clearBtn.innerHTML = `${SVG.trash}<span>Clear Saved Voice &amp; Drawings</span>`;
      clearBtn.addEventListener('click', () => {
        parentConfirmClear = true;
        parentCacheMsg = '';
        renderParentControlsPanel();
      });
      cacheCard.appendChild(clearBtn);
    } else {
      const row = document.createElement('div');
      row.className = 'mode-chip-row';
      const cancelBtn = document.createElement('button');
      cancelBtn.type = 'button';
      cancelBtn.className = 'secondary-btn';
      cancelBtn.style.borderRadius = '12px';
      cancelBtn.textContent = 'Cancel';
      cancelBtn.addEventListener('click', () => {
        parentConfirmClear = false;
        renderParentControlsPanel();
      });
      const confirmBtn = document.createElement('button');
      confirmBtn.type = 'button';
      confirmBtn.className = 'primary-btn danger-btn';
      confirmBtn.textContent = 'Clear';
      confirmBtn.addEventListener('click', async () => {
        const count = await ai.clearMediaCache();
        generatedArtUrls = {};
        parentConfirmClear = false;
        parentCacheStats = await ai.getCacheStats();
        parentCacheMsg = count > 0 ? `Cleared ${count} cached media files.` : 'Media cache is already empty.';
        renderParentControlsPanel();
        renderApp();
      });
      row.appendChild(cancelBtn);
      row.appendChild(confirmBtn);
      cacheCard.appendChild(row);
    }

    if (parentCacheMsg) {
      const m = document.createElement('p');
      m.className = 'feedback-msg ok';
      m.textContent = parentCacheMsg;
      cacheCard.appendChild(m);
    }

    // Saved Today's Stories list (with remove option)
    const aiStories = ai.loadGeneratedStories();
    if (aiStories.length) {
      const div = document.createElement('div');
      div.className = 'settings-divider';
      cacheCard.appendChild(div);

      const lbl = document.createElement('div');
      lbl.className = 'setting-label';
      lbl.textContent = `Today's Saved Stories (${aiStories.length})`;
      cacheCard.appendChild(lbl);

      aiStories.forEach((s) => {
        const row = document.createElement('div');
        row.className = 'ai-story-manage-row';
        const title = document.createElement('span');
        title.textContent = `${s.emoji || '✨'} ${s.titleEnglish}`;
        row.appendChild(title);
        const del = document.createElement('button');
        del.type = 'button';
        del.className = 'icon-btn';
        del.style.width = '30px';
        del.style.height = '30px';
        del.style.color = 'var(--error)';
        del.innerHTML = SVG.trash;
        del.setAttribute('aria-label', `Delete ${s.titleEnglish}`);
        del.addEventListener('click', () => {
          ai.deleteGeneratedStory(s.id);
          if (currentStoryId === s.id) currentStoryId = null;
          renderSettingsStats();
          renderParentControlsPanel();
          renderApp();
        });
        row.appendChild(del);
        cacheCard.appendChild(row);
      });
    }

    parentControlsMount.appendChild(cacheCard);

    // 3. Change Parent PIN & Lock Now Card (matches Android ParentApiKeyDialog.kt — never allows leaving key unguarded)
    const pinCard = document.createElement('div');
    pinCard.className = 'parent-panel-card';
    pinCard.style.marginTop = '10px';
    const pinHead = document.createElement('div');
    pinHead.className = 'parent-section-head';
    pinHead.innerHTML = `<div class="parent-section-title">${SVG.lock}<span>Parent PIN Active</span></div>`;

    const pinHeadActions = document.createElement('div');
    pinHeadActions.style.display = 'flex';
    pinHeadActions.style.gap = '6px';

    const changeToggle = document.createElement('button');
    changeToggle.type = 'button';
    changeToggle.className = 'secondary-btn';
    changeToggle.style.minHeight = '34px';
    changeToggle.textContent = parentShowChangePin ? 'Close' : 'Change PIN';
    changeToggle.addEventListener('click', () => {
      parentShowChangePin = !parentShowChangePin;
      parentCurrentPin = '';
      parentNewPin = '';
      parentConfirmNewPin = '';
      parentPinMsg = '';
      renderParentControlsPanel();
    });
    pinHeadActions.appendChild(changeToggle);

    const lockNowBtn = document.createElement('button');
    lockNowBtn.type = 'button';
    lockNowBtn.className = 'secondary-btn';
    lockNowBtn.style.minHeight = '34px';
    lockNowBtn.textContent = 'Lock';
    lockNowBtn.addEventListener('click', () => {
      parentUnlocked = false;
      parentShowPinPrompt = false;
      parentKeyDraft = '';
      parentRevealKey = false;
      renderParentControlsPanel();
    });
    pinHeadActions.appendChild(lockNowBtn);

    pinHead.appendChild(pinHeadActions);
    pinCard.appendChild(pinHead);

    if (parentShowChangePin) {
      const curInput = document.createElement('input');
      curInput.type = 'password';
      curInput.inputMode = 'numeric';
      curInput.autocomplete = 'off';
      curInput.maxLength = 8;
      curInput.className = 'text-input';
      curInput.placeholder = 'Current PIN';
      curInput.value = parentCurrentPin;
      curInput.addEventListener('input', (e) => {
        parentCurrentPin = e.target.value.replace(/\D/g, '').slice(0, 8);
        e.target.value = parentCurrentPin;
      });

      const p1 = document.createElement('input');
      p1.type = 'password';
      p1.inputMode = 'numeric';
      p1.autocomplete = 'off';
      p1.maxLength = 8;
      p1.className = 'text-input';
      p1.placeholder = 'New PIN (4 to 8 digits)';
      p1.value = parentNewPin;
      p1.addEventListener('input', (e) => {
        parentNewPin = e.target.value.replace(/\D/g, '').slice(0, 8);
        e.target.value = parentNewPin;
      });

      const p2 = document.createElement('input');
      p2.type = 'password';
      p2.inputMode = 'numeric';
      p2.autocomplete = 'off';
      p2.maxLength = 8;
      p2.className = 'text-input';
      p2.placeholder = 'Confirm New PIN';
      p2.value = parentConfirmNewPin;
      p2.addEventListener('input', (e) => {
        parentConfirmNewPin = e.target.value.replace(/\D/g, '').slice(0, 8);
        e.target.value = parentConfirmNewPin;
      });

      pinCard.appendChild(curInput);
      pinCard.appendChild(p1);
      pinCard.appendChild(p2);

      if (parentPinMsg) {
        const msg = document.createElement('p');
        msg.className = 'feedback-msg ' + (parentPinMsgOk ? 'ok' : 'err');
        msg.textContent = parentPinMsg;
        pinCard.appendChild(msg);
      }

      const savePinBtn = document.createElement('button');
      savePinBtn.type = 'button';
      savePinBtn.className = 'primary-btn full-width';
      savePinBtn.textContent = 'Update Parent PIN';
      savePinBtn.addEventListener('click', async () => {
        if (!ai.isValidPinFormat(parentNewPin)) {
          parentPinMsgOk = false;
          parentPinMsg = 'New PIN must be 4 to 8 digits.';
          renderParentControlsPanel();
          return;
        }
        if (parentNewPin !== parentConfirmNewPin) {
          parentPinMsgOk = false;
          parentPinMsg = 'New PINs do not match.';
          renderParentControlsPanel();
          return;
        }
        const res = await ai.changeParentPin(parentCurrentPin, parentNewPin);
        parentPinMsgOk = !!res.ok;
        parentPinMsg = res.message;
        if (res.ok) {
          parentCurrentPin = '';
          parentNewPin = '';
          parentConfirmNewPin = '';
          parentShowChangePin = false;
          showToast('Parent PIN updated');
        }
        renderParentControlsPanel();
      });
      pinCard.appendChild(savePinBtn);
    }

    parentControlsMount.appendChild(pinCard);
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
      const order = ['both', 'ur', 'en'];
      const next = order[(order.indexOf(state.lang) + 1) % order.length];
      state.lang = next;
      AudioEngine.stop();
      saveState();
      syncHeaderUi();
      renderApp();
    });
  }

  if (quickSpeedBtn) {
    quickSpeedBtn.addEventListener('click', () => {
      const sp = speedMeta(state.speed || 1);
      state.speed = sp.next;
      AudioEngine.setSpeed(state.speed);
      saveState();
      syncHeaderUi();
      const nextSp = speedMeta(state.speed);
      showToast(`Speed: ${nextSp.emoji} ${nextSp.label}`);
    });
  }

  document.querySelectorAll('.lang-btn').forEach((btn) => {
    btn.addEventListener('click', () => {
      state.lang = btn.dataset.lang;
      AudioEngine.stop();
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

  settingsBtn.addEventListener('click', () => openParentSettings(false));

  closeSettingsBtn.addEventListener('click', closeParentSettings);
  settingsBackdrop.addEventListener('click', (e) => {
    if (e.target === settingsBackdrop) closeParentSettings();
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
      closeParentSettings();
      return;
    }
    if (!currentStoryId || !DATA) return;
    const story = findStoryById(currentStoryId);
    if (!story) return;
    const totalPages = story.lines.length + 1;
    if (e.key === 'ArrowRight' && currentPageIdx < totalPages - 1) {
      currentPageIdx++;
      renderReader(story);
    } else if (e.key === 'ArrowLeft' && currentPageIdx > 0) {
      currentPageIdx--;
      renderReader(story);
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
