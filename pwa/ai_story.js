(function () {
  'use strict';

  const AI_CONFIG_KEY = 'kids_stories_parent_config_v1';
  const AI_STORIES_KEY = 'kids_stories_ai_stories_v1';
  const IDB_NAME = 'kids_stories_ai_media_v1';
  const IDB_STORE = 'media_blobs';
  const KEYSTORE_DB_NAME = 'kids_stories_keystore_v1';
  const KEYSTORE_STORE = 'keys';
  const MASTER_KEY_ID = 'parent_api_master_key_v1';
  const MAX_PIN_ATTEMPTS = 5;
  const PIN_LOCKOUT_MS = 30000;

  const CHAT_MODELS = [
    'gemini-2.5-flash',
    'gemini-2.5-flash-lite',
    'gemini-2.0-flash',
    'gemini-2.0-flash-lite'
  ];

  const TTS_MODELS = [
    'gemini-2.5-flash-preview-tts',
    'gemini-2.5-pro-preview-tts'
  ];

  const IMAGE_MODELS = [
    'gemini-2.5-flash-image',
    'gemini-3.1-flash-image-preview',
    'gemini-2.0-flash-exp-image-generation'
  ];

  const SAFETY_CATEGORIES = [
    'HARM_CATEGORY_HARASSMENT',
    'HARM_CATEGORY_HATE_SPEECH',
    'HARM_CATEGORY_SEXUALLY_EXPLICIT',
    'HARM_CATEGORY_DANGEROUS_CONTENT'
  ];

  const SACRED_FIGURE_REGEX = /\b(allah|god|lord|almighty|creator|prophet|prophets|nabi|rasool|rasul|messenger|muhammad|mohammad|mohammed|nuh|noah|yunus|jonah|ibrahim|abraham|musa|moses|isa|jesus|yusuf|joseph|adam|ismail|ishmael|sulaiman|solomon|dawud|david|ayyub|job|yaqub|jacob|angel|angels|jibreel|gabriel|mikail|sahaba|companion|companions)\b|(اللہ|خدا|رب|نبی|رسول|پیغمبر|محمد|نوح|یونس|ابراہیم|موسیٰ|عیسیٰ|یوسف|آدم|اسماعیل|فرشتہ|فرشتے|صحابہ)/i;

  const UNSAFE_WORDS = [
    'kill', 'murder', 'blood', 'weapon', 'gun', 'knife', 'bomb', 'suicide', 'self-harm',
    'hurt myself', 'drug', 'alcohol', 'beer', 'wine', 'sex', 'nude', 'porn', 'hate',
    'stupid', 'idiot', 'swear', 'curse', 'horror', 'ghost', 'devil',
    'قتل', 'مار دو', 'خون', 'بندوق', 'چاقو', 'بم', 'خودکشی', 'نشہ', 'شراب',
    'گالی', 'بے وقوف', 'خوفناک', 'بھوت', 'چڑیل', 'شیطان', 'مارنا', 'پاس ورڈ'
  ];

  const VARIATION_MOODS = [
    'warm golden morning sunlight, inviting wide storybook framing',
    'soft glowing afternoon light, gentle close-up picture-book composition',
    'dreamy pastel watercolor sky, airy panoramic children\'s book angle',
    'cozy warm lantern-lit twilight glow, charming storybook perspective',
    'fresh dewy spring palette, joyful bright children\'s watercolor vista'
  ];

  let discoveredChatModels = [];
  let preferredImageModel = null;
  let preferredTtsModel = null;

  // ==================== INDEXEDDB MEDIA CACHE (IMAGES & GEMINI TTS WAV) ====================
  let dbPromise = null;

  function openMediaDb() {
    if (dbPromise) return dbPromise;
    dbPromise = new Promise((resolve) => {
      if (typeof indexedDB === 'undefined') {
        resolve(null);
        return;
      }
      try {
        const req = indexedDB.open(IDB_NAME, 1);
        req.onupgradeneeded = () => {
          const db = req.result;
          if (!db.objectStoreNames.contains(IDB_STORE)) {
            db.createObjectStore(IDB_STORE, { keyPath: 'key' });
          }
        };
        req.onsuccess = () => resolve(req.result);
        req.onerror = () => resolve(null);
      } catch (_) {
        resolve(null);
      }
    });
    return dbPromise;
  }

  async function idbGet(key) {
    const db = await openMediaDb();
    if (!db) return null;
    return new Promise((resolve) => {
      try {
        const tx = db.transaction(IDB_STORE, 'readonly');
        const req = tx.objectStore(IDB_STORE).get(key);
        req.onsuccess = () => resolve(req.result || null);
        req.onerror = () => resolve(null);
      } catch (_) {
        resolve(null);
      }
    });
  }

  async function idbPut(entry) {
    const db = await openMediaDb();
    if (!db) return false;
    return new Promise((resolve) => {
      try {
        const tx = db.transaction(IDB_STORE, 'readwrite');
        tx.objectStore(IDB_STORE).put(entry);
        tx.oncomplete = () => resolve(true);
        tx.onerror = () => resolve(false);
      } catch (_) {
        resolve(false);
      }
    });
  }

  async function getCacheStats() {
    const db = await openMediaDb();
    if (!db) return { count: 0, bytes: 0 };
    return new Promise((resolve) => {
      try {
        const tx = db.transaction(IDB_STORE, 'readonly');
        const req = tx.objectStore(IDB_STORE).getAll();
        req.onsuccess = () => {
          const list = req.result || [];
          let bytes = 0;
          list.forEach((item) => {
            bytes += Number(item.size || (item.blob && item.blob.size) || 0);
          });
          resolve({ count: list.length, bytes });
        };
        req.onerror = () => resolve({ count: 0, bytes: 0 });
      } catch (_) {
        resolve({ count: 0, bytes: 0 });
      }
    });
  }

  async function clearMediaCache() {
    const db = await openMediaDb();
    if (!db) return 0;
    const stats = await getCacheStats();
    return new Promise((resolve) => {
      try {
        const tx = db.transaction(IDB_STORE, 'readwrite');
        tx.objectStore(IDB_STORE).clear();
        tx.oncomplete = () => {
          objectUrlCache.forEach((url) => {
            try { URL.revokeObjectURL(url); } catch (_) {}
          });
          objectUrlCache.clear();
          resolve(stats.count);
        };
        tx.onerror = () => resolve(0);
      } catch (_) {
        resolve(0);
      }
    });
  }

  const objectUrlCache = new Map();

  async function getCachedArtUrl(storyId, slot) {
    const key = `art:${storyId}:${slot}`;
    if (objectUrlCache.has(key)) return objectUrlCache.get(key);
    const entry = await idbGet(key);
    if (!entry || !entry.blob) return null;
    const url = URL.createObjectURL(entry.blob);
    objectUrlCache.set(key, url);
    return url;
  }

  async function saveCachedArtBlob(storyId, slot, blob) {
    const key = `art:${storyId}:${slot}`;
    const prev = objectUrlCache.get(key);
    if (prev) {
      try { URL.revokeObjectURL(prev); } catch (_) {}
    }
    await idbPut({
      key,
      kind: 'art',
      storyId,
      slot,
      blob,
      size: blob.size,
      updatedAt: Date.now()
    });
    const url = URL.createObjectURL(blob);
    objectUrlCache.set(key, url);
    return url;
  }

  async function getCachedTtsBlob(cacheKey) {
    const entry = await idbGet(`tts:${cacheKey}`);
    return entry && entry.blob ? entry.blob : null;
  }

  async function saveCachedTtsBlob(cacheKey, blob) {
    await idbPut({
      key: `tts:${cacheKey}`,
      kind: 'tts',
      blob,
      size: blob.size,
      updatedAt: Date.now()
    });
  }

  // ==================== ENCRYPTED KEYSTORE (NON-EXTRACTABLE AES-GCM KEY IN IDB) ====================
  let keystoreDbPromise = null;
  function openKeystoreDb() {
    if (keystoreDbPromise) return keystoreDbPromise;
    keystoreDbPromise = new Promise((resolve) => {
      if (typeof indexedDB === 'undefined') {
        resolve(null);
        return;
      }
      try {
        const req = indexedDB.open(KEYSTORE_DB_NAME, 1);
        req.onupgradeneeded = (e) => {
          const db = e.target.result;
          if (!db.objectStoreNames.contains(KEYSTORE_STORE)) {
            db.createObjectStore(KEYSTORE_STORE, { keyPath: 'id' });
          }
        };
        req.onsuccess = () => resolve(req.result);
        req.onerror = () => resolve(null);
      } catch (_) {
        resolve(null);
      }
    });
    return keystoreDbPromise;
  }

  async function getOrCreateMasterKey() {
    if (!window.crypto || !window.crypto.subtle) return null;
    const db = await openKeystoreDb();
    if (!db) return null;

    const existing = await new Promise((resolve) => {
      try {
        const tx = db.transaction(KEYSTORE_STORE, 'readonly');
        const req = tx.objectStore(KEYSTORE_STORE).get(MASTER_KEY_ID);
        req.onsuccess = () => resolve(req.result ? req.result.key : null);
        req.onerror = () => resolve(null);
      } catch (_) {
        resolve(null);
      }
    });
    if (existing) return existing;

    try {
      const key = await window.crypto.subtle.generateKey(
        { name: 'AES-GCM', length: 256 },
        false, // Non-extractable: mirrors Android Keystore MasterKey
        ['encrypt', 'decrypt']
      );
      await new Promise((resolve) => {
        try {
          const tx = db.transaction(KEYSTORE_STORE, 'readwrite');
          tx.objectStore(KEYSTORE_STORE).put({ id: MASTER_KEY_ID, key });
          tx.oncomplete = () => resolve(true);
          tx.onerror = () => resolve(false);
        } catch (_) {
          resolve(false);
        }
      });
      return key;
    } catch (_) {
      return null;
    }
  }

  function bytesToBase64(bytes) {
    let bin = '';
    for (let i = 0; i < bytes.length; i++) bin += String.fromCharCode(bytes[i]);
    return btoa(bin);
  }

  function base64ToBytes(b64) {
    const bin = atob(b64);
    const out = new Uint8Array(bin.length);
    for (let i = 0; i < bin.length; i++) out[i] = bin.charCodeAt(i);
    return out;
  }

  // ==================== PARENT CONFIG & PIN (LOCAL STORAGE + ENCRYPTED KEY) ====================
  function loadConfig() {
    const defaults = {
      apiKey: '', // Legacy plaintext field (auto-migrated & cleared on first read/save)
      apiKeyEnc: '',
      apiKeyIv: '',
      maskedKey: '',
      hasKey: false,
      useGeminiTts: true,
      useAiStoryArt: true,
      pinHash: '',
      pinSalt: '',
      pinFailedAttempts: 0,
      pinLockoutUntil: 0
    };
    try {
      const raw = localStorage.getItem(AI_CONFIG_KEY);
      if (!raw) return defaults;
      return Object.assign({}, defaults, JSON.parse(raw));
    } catch (_) {
      return defaults;
    }
  }

  function saveConfig(cfg) {
    try {
      localStorage.setItem(AI_CONFIG_KEY, JSON.stringify(cfg));
    } catch (_) {}
  }

  function sanitizeApiKeyInput(raw) {
    return String(raw || '').replace(/[\s\r\n\t]+/g, '').trim();
  }

  function maskApiKey(key) {
    const clean = sanitizeApiKeyInput(key);
    if (!clean) return '';
    if (clean.length <= 10) return clean.slice(0, 3) + '••••';
    return `${clean.slice(0, 6)}••••${clean.slice(-4)}`;
  }

  async function saveEncryptedApiKey(rawKey) {
    const clean = sanitizeApiKeyInput(rawKey);
    if (!clean) {
      return removeApiKey();
    }
    const masterKey = await getOrCreateMasterKey();
    if (masterKey && window.crypto && window.crypto.subtle) {
      try {
        const iv = window.crypto.getRandomValues(new Uint8Array(12));
        const encoded = new TextEncoder().encode(clean);
        const cipherBuf = await window.crypto.subtle.encrypt({ name: 'AES-GCM', iv }, masterKey, encoded);
        return updateConfig({
          apiKey: '',
          apiKeyEnc: bytesToBase64(new Uint8Array(cipherBuf)),
          apiKeyIv: bytesToBase64(iv),
          maskedKey: maskApiKey(clean),
          hasKey: true
        });
      } catch (_) {}
    }
    // Fallback on environments without Web Crypto subtle (e.g. non-HTTPS localhost IP)
    return updateConfig({
      apiKey: clean,
      apiKeyEnc: '',
      apiKeyIv: '',
      maskedKey: maskApiKey(clean),
      hasKey: true
    });
  }

  async function getDecryptedApiKey() {
    const cfg = loadConfig();
    if (cfg.apiKeyEnc && cfg.apiKeyIv && window.crypto && window.crypto.subtle) {
      try {
        const masterKey = await getOrCreateMasterKey();
        if (masterKey) {
          const plainBuf = await window.crypto.subtle.decrypt(
            { name: 'AES-GCM', iv: base64ToBytes(cfg.apiKeyIv) },
            masterKey,
            base64ToBytes(cfg.apiKeyEnc)
          );
          return sanitizeApiKeyInput(new TextDecoder().decode(plainBuf));
        }
      } catch (_) {
        return '';
      }
    }
    const legacy = sanitizeApiKeyInput(cfg.apiKey);
    if (legacy) {
      // Automatically migrate legacy plaintext key into AES-GCM encrypted form
      await saveEncryptedApiKey(legacy);
      return legacy;
    }
    return '';
  }

  function getConfigSummary() {
    const cfg = loadConfig();
    const hasEnc = !!(cfg.apiKeyEnc && cfg.apiKeyIv);
    const legacyKey = sanitizeApiKeyInput(cfg.apiKey);
    const hasKey = hasEnc || legacyKey.length > 0;
    const maskedKey = cfg.maskedKey || maskApiKey(legacyKey);
    return {
      hasKey,
      maskedKey: hasKey ? maskedKey : '',
      useGeminiTts: !!cfg.useGeminiTts,
      useAiStoryArt: !!cfg.useAiStoryArt,
      hasParentPin: !!(cfg.pinHash && cfg.pinSalt)
    };
  }

  function updateConfig(patch) {
    const cfg = Object.assign({}, loadConfig(), patch);
    saveConfig(cfg);
    return getConfigSummary();
  }

  function removeApiKey() {
    return updateConfig({
      apiKey: '',
      apiKeyEnc: '',
      apiKeyIv: '',
      maskedKey: '',
      hasKey: false
    });
  }

  async function sha256Hex(text) {
    if (window.crypto && window.crypto.subtle) {
      const buf = new TextEncoder().encode(text);
      const digest = await window.crypto.subtle.digest('SHA-256', buf);
      return Array.from(new Uint8Array(digest)).map((b) => b.toString(16).padStart(2, '0')).join('');
    }
    let hash = 2166136261;
    for (let i = 0; i < text.length; i++) {
      hash ^= text.charCodeAt(i);
      hash = Math.imul(hash, 16777619);
    }
    return (hash >>> 0).toString(16).padStart(8, '0');
  }

  function isValidPinFormat(pin) {
    return /^\d{4,8}$/.test(String(pin || ''));
  }

  async function setParentPin(pin) {
    if (!isValidPinFormat(pin)) return false;
    const saltBytes = (window.crypto && window.crypto.getRandomValues)
      ? window.crypto.getRandomValues(new Uint8Array(16))
      : null;
    const salt = saltBytes
      ? Array.from(saltBytes).map((b) => b.toString(16).padStart(2, '0')).join('')
      : (Math.random().toString(36).slice(2) + Date.now().toString(36));
    const hash = await sha256Hex(`${salt}:${pin}`);
    updateConfig({
      pinSalt: salt,
      pinHash: hash,
      pinFailedAttempts: 0,
      pinLockoutUntil: 0
    });
    return true;
  }

  async function verifyParentPin(pin) {
    const cfg = loadConfig();
    if (!cfg.pinHash || !cfg.pinSalt) {
      return { status: 'invalid', remainingAttempts: MAX_PIN_ATTEMPTS };
    }
    const now = Date.now();
    if (cfg.pinLockoutUntil && now < cfg.pinLockoutUntil) {
      const remainingSeconds = Math.max(1, Math.ceil((cfg.pinLockoutUntil - now) / 1000));
      return { status: 'locked', remainingSeconds };
    }

    const hash = await sha256Hex(`${cfg.pinSalt}:${String(pin || '')}`);
    if (hash === cfg.pinHash) {
      updateConfig({ pinFailedAttempts: 0, pinLockoutUntil: 0 });
      return { status: 'ok' };
    }

    const fails = (cfg.pinFailedAttempts || 0) + 1;
    if (fails >= MAX_PIN_ATTEMPTS) {
      const until = now + PIN_LOCKOUT_MS;
      updateConfig({ pinFailedAttempts: 0, pinLockoutUntil: until });
      return { status: 'locked', remainingSeconds: Math.ceil(PIN_LOCKOUT_MS / 1000) };
    }
    updateConfig({ pinFailedAttempts: fails, pinLockoutUntil: 0 });
    return { status: 'invalid', remainingAttempts: MAX_PIN_ATTEMPTS - fails };
  }

  async function changeParentPin(currentPin, newPin) {
    const check = await verifyParentPin(currentPin);
    if (check.status === 'locked') {
      return { ok: false, message: `Too many wrong attempts. Try again in ${check.remainingSeconds}s.` };
    }
    if (check.status !== 'ok') {
      return { ok: false, message: `Current PIN is incorrect (${check.remainingAttempts} attempts left).` };
    }
    if (!isValidPinFormat(newPin)) {
      return { ok: false, message: 'New PIN must be 4 to 8 digits.' };
    }
    const saved = await setParentPin(newPin);
    return saved
      ? { ok: true, message: 'Parent PIN updated.' }
      : { ok: false, message: 'Could not update PIN. Please try again.' };
  }

  // ==================== GENERATED STORIES PERSISTENCE ====================
  function loadGeneratedStories() {
    try {
      const raw = localStorage.getItem(AI_STORIES_KEY);
      if (!raw) return [];
      const arr = JSON.parse(raw);
      return Array.isArray(arr) ? arr : [];
    } catch (_) {
      return [];
    }
  }

  function saveGeneratedStories(list) {
    try {
      localStorage.setItem(AI_STORIES_KEY, JSON.stringify(list.slice(0, 20)));
    } catch (_) {}
  }

  function addGeneratedStory(story) {
    const current = loadGeneratedStories().filter((s) => s.id !== story.id);
    current.unshift(story);
    saveGeneratedStories(current);
    return current;
  }

  function deleteGeneratedStory(storyId) {
    const updated = loadGeneratedStories().filter((s) => s.id !== storyId);
    saveGeneratedStories(updated);
    return updated;
  }

  // ==================== KID-SAFETY & SCRIPT HELPERS ====================
  function containsForeignIndicScript(text) {
    const str = String(text || '');
    for (let i = 0; i < str.length; i++) {
      const code = str.charCodeAt(i);
      if (
        (code >= 0x0900 && code <= 0x0DFF) ||
        (code >= 0x1CD0 && code <= 0x1CFF) ||
        (code >= 0xA8E0 && code <= 0xA8FF)
      ) {
        return true;
      }
    }
    return false;
  }

  function hasPureUrduText(text) {
    const str = String(text || '').trim();
    if (!str || containsForeignIndicScript(str)) return false;
    for (let i = 0; i < str.length; i++) {
      const c = str.charCodeAt(i);
      if (c >= 0x0600 && c <= 0x06FF) return true;
    }
    return false;
  }

  function checkLocalSafety(text) {
    const str = String(text || '').trim();
    if (!str) return true;
    if (/[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}/.test(str)) return false;
    if (/(\+?\d[\d\s\-()]{6,}\d)/.test(str)) return false;
    const lower = str.toLowerCase();
    for (let i = 0; i < UNSAFE_WORDS.length; i++) {
      const term = UNSAFE_WORDS[i];
      const escaped = term.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
      const re = new RegExp(`(?:^|[^\\p{L}\\p{N}])${escaped}(?:$|[^\\p{L}\\p{N}])`, 'iu');
      if (re.test(lower)) return false;
    }
    return true;
  }

  function sanitizeText(raw) {
    return String(raw || '')
      .replace(/https?:\/\/\S+|www\.\S+/gi, '')
      .replace(/[*_`#]+/g, '')
      .replace(/\s+/g, ' ')
      .trim();
  }

  function stripUrduAerab(text) {
    return String(text || '').replace(/[\u064B-\u065F\u0670]/g, '');
  }

  function extractUrduLetters(word) {
    const plain = stripUrduAerab(word);
    const out = [];
    for (let i = 0; i < plain.length; i++) {
      const ch = plain[i];
      const c = ch.charCodeAt(0);
      if (c >= 0x0621 && c <= 0x06D3 && ch !== '\u0640') {
        out.push(ch);
      }
    }
    return out;
  }

  function extractEnglishLetters(word) {
    return String(word || '')
      .toUpperCase()
      .split('')
      .filter((ch) => ch >= 'A' && ch <= 'Z');
  }

  function buildSafetySettings() {
    return SAFETY_CATEGORIES.map((category) => ({
      category,
      threshold: 'BLOCK_LOW_AND_ABOVE'
    }));
  }

  function extractApiError(rawBody, apiKey) {
    let msg = '';
    try {
      const obj = JSON.parse(rawBody);
      msg = obj && obj.error && obj.error.message ? obj.error.message : '';
    } catch (_) {
      msg = String(rawBody || '');
    }
    if (apiKey) {
      msg = msg.split(apiKey).join('[redacted]');
    }
    return msg.replace(/\s+/g, ' ').trim().slice(0, 180);
  }

  function parseAvailableChatModels(rawJson) {
    try {
      const root = JSON.parse(rawJson);
      const models = Array.isArray(root.models) ? root.models : [];
      const excluded = ['tts', 'image', 'imagen', 'veo', 'embedding', 'aqa', 'audio', 'robotics', 'computer-use', 'live', 'whisper', 'transcribe'];
      const eligible = [];
      models.forEach((m) => {
        const methods = Array.isArray(m.supportedGenerationMethods) ? m.supportedGenerationMethods : [];
        if (!methods.includes('generateContent')) return;
        const id = String(m.name || '').replace(/^models\//, '').trim();
        const lower = id.toLowerCase();
        if (!lower.startsWith('gemini-')) return;
        if (excluded.some((tok) => lower.includes(tok))) return;
        eligible.push(id);
      });
      eligible.sort((a, b) => {
        const score = (id) => {
          const l = id.toLowerCase();
          if (l.includes('flash-lite') && !l.includes('preview')) return 0;
          if (l.includes('flash') && !l.includes('preview')) return 1;
          if (l.includes('flash-lite')) return 2;
          if (l.includes('flash')) return 3;
          return 4;
        };
        const sa = score(a);
        const sb = score(b);
        if (sa !== sb) return sa - sb;
        const va = parseFloat((a.match(/gemini-(\d+(?:\.\d+)?)/i) || [0, '0'])[1]) || 0;
        const vb = parseFloat((b.match(/gemini-(\d+(?:\.\d+)?)/i) || [0, '0'])[1]) || 0;
        return vb - va;
      });
      return eligible;
    } catch (_) {
      return [];
    }
  }

  function activeChatModels() {
    const merged = discoveredChatModels.concat(CHAT_MODELS);
    return Array.from(new Set(merged));
  }

  // ==================== GEMINI API CALLS (BYOK HEADER ONLY) ====================
  async function validateApiKey(rawKey) {
    const apiKey = sanitizeApiKeyInput(rawKey);
    if (!apiKey) {
      return { ok: false, message: 'Please paste your Gemini API key first.' };
    }

    let candidates = CHAT_MODELS.slice();
    try {
      const listResp = await fetch('https://generativelanguage.googleapis.com/v1beta/models?pageSize=100', {
        method: 'GET',
        headers: { 'x-goog-api-key': apiKey }
      });
      const listText = await listResp.text();
      if (listResp.ok) {
        const found = parseAvailableChatModels(listText);
        if (found.length) {
          discoveredChatModels = found;
          candidates = Array.from(new Set(found.concat(CHAT_MODELS)));
        }
      } else if (listResp.status === 400 || listResp.status === 401 || listResp.status === 403) {
        const detail = extractApiError(listText, apiKey);
        return {
          ok: false,
          message: detail || 'This Gemini API key was rejected. Please double-check it.'
        };
      }
    } catch (_) {
      return { ok: false, message: 'No internet connection. Please connect and try again.' };
    }

    const testBody = {
      contents: [{ role: 'user', parts: [{ text: 'Say Salam in one word.' }] }],
      safetySettings: buildSafetySettings(),
      generationConfig: { maxOutputTokens: 16, temperature: 0.2 }
    };

    let lastMsg = 'Could not verify your Gemini API key. Please try again.';
    for (const model of candidates.slice(0, 5)) {
      try {
        const resp = await fetch(`https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json; charset=UTF-8',
            'x-goog-api-key': apiKey
          },
          body: JSON.stringify(testBody)
        });
        const text = await resp.text();
        if (resp.ok) {
          discoveredChatModels = Array.from(new Set([model].concat(discoveredChatModels)));
          await saveEncryptedApiKey(apiKey);
          return {
            ok: true,
            model,
            message: `Verified and encrypted on this browser (${model}).`
          };
        }
        const detail = extractApiError(text, apiKey);
        if (resp.status === 400 || resp.status === 401 || resp.status === 403) {
          return {
            ok: false,
            message: detail || 'Your Gemini API key was rejected. Please check it.'
          };
        }
        if (resp.status === 429) {
          lastMsg = 'Your Gemini API key quota is temporarily full. Please wait and try again.';
        } else if (detail) {
          lastMsg = detail;
        }
      } catch (_) {
        return { ok: false, message: 'Network error while verifying key. Please try again.' };
      }
    }
    return { ok: false, message: lastMsg };
  }

  function buildBilingualStoryPrompt(category, topicHint, avoidTitles) {
    const avoidText = (avoidTitles || []).slice(-12).join(', ');
    let p = 'Write ONE delightful, heartwarming, strictly child-safe short story for a 6-year-old child learning to read BOTH English and Urdu. ';
    if (category === 'ISLAMIC') {
      p += 'Category: ISLAMIC STORY (teach Islamic manners/values like Bismillah, Alhamdulillah, kindness to animals, honesty, sharing/sadaqah, respecting parents, helping others, or a gentle kid-friendly lesson from Islamic tradition). Be deeply respectful and accurate. ';
    } else {
      p += 'Category: GENERAL MORAL STORY (everyday kindness, curiosity, friendship, sharing, nature, animals, or teamwork). ';
    }
    if (topicHint && topicHint.trim()) {
      p += `Topic idea: ${topicHint.trim()}. `;
    }
    if (avoidText) {
      p += `Avoid repeating these titles: ${avoidText}. `;
    }
    p += 'Write 5 to 6 very short, easy-to-read sentences (6 to 10 words per line) in BOTH natural English and simple Urdu Nastaliq. ';
    p += 'For every Urdu line, provide exact `ttsUrdu` with short-vowel diacritics (zabar, zer, pesh, tashdeed; NO sukun) matching the plain Urdu words exactly. ';
    p += 'Use ONLY familiar Pakistani/Muslim names (e.g., Ali, Bilal, Umar, Saad, Zain, Yusuf, Ayesha, Sara, Hina, Maryam). ';
    p += 'STRICT SCRIPT RULE: EVERY Urdu field (`titleUrdu`, `subtitleUrdu`, `urdu`, `ttsUrdu`, `moralUrdu`, `moralTtsUrdu`, `exampleUrdu`, `meaningUrdu`, `originUrdu`, `promptUrdu`, `optionsUrdu`) MUST use 100% pure Urdu Arabic-Persian script (Unicode U+0600-U+06FF) and standard punctuation ONLY. NEVER emit a single Hindi/Devanagari character anywhere in the JSON. ';
    p += 'Use pure, authentic, Faseeh (فصیح) yet simple standard Pakistani/literary Urdu suitable for young children — avoid regional/Dakhni colloquialisms and Hindi/Sanskrit-leaning words. ';
    p += 'Include 4 to 5 useful new vocabulary words that actually appear in the story (single concrete words great for a 6-year-old to learn letters and sounds). ';
    p += 'Include one simple bilingual comprehension question with 3 COMPLETELY DISTINCT options in both Urdu and English and `correctIndex` (0, 1, or 2). ';
    p += 'Also include `scenePrompts`: an array of 4 short, modest, kid-safe English watercolor illustration descriptions (beginning, middle 1, middle 2, moral/ending) matching the story. ';
    p += 'CRITICAL ILLUSTRATION RULE: `scenePrompts` must NEVER depict God/Allah, any Prophet, Messenger, Companion, or Angel in any form—for Islamic or prophetic stories, describe ONLY peaceful symbolic scenery, nature, architecture, animals, or everyday objects—and every scene must be 100% modest, wholesome, and decent for young kids. ';
    p += 'Return ONLY valid JSON matching this exact structure (no markdown fences): ' +
      '{"titleUrdu":"...","englishTitle":"...","subtitleUrdu":"...","englishSubtitle":"...","emoji":"...",' +
      '"lines":[{"urdu":"...","ttsUrdu":"...","roman":"...","english":"..."}],' +
      '"moralUrdu":"...","moralTtsUrdu":"...","moralRoman":"...","englishMoral":"...",' +
      '"vocabulary":[{"urdu":"...","ttsUrdu":"...","english":"...","roman":"...","exampleUrdu":"...","exampleEnglish":"...","meaningEnglish":"...","meaningUrdu":"...","originEnglish":"...","originUrdu":"...","emoji":"..."}],' +
      '"question":{"promptUrdu":"...","promptEnglish":"...","optionsUrdu":["...","...","..."],"optionsEnglish":["...","...","..."],"correctIndex":0},' +
      '"scenePrompts":["...","...","...","..."]}';
    return p;
  }

  function buildDefaultSparkForAiStory(titleEn, titleUr, category) {
    if (category === 'ISLAMIC') {
      return {
        questionEn: `What kind habit from "${titleEn}" would you love to try today?`,
        questionUr: `کہانی "${titleUr}" کی کون سی پیاری عادت آپ آج اپنانا چاہیں گے؟`,
        questionUrAerab: `کہانی "${titleUr}" کی کون سی پیاری عادت آپ آج اپنانا چاہیں گے؟`,
        choices: [
          {
            emoji: '🤲',
            labelEn: 'Say Bismillah & Alhamdulillah',
            labelUr: 'بسم اللہ اور الحمدللہ کہنا',
            labelUrAerab: 'بِسمِ اللہ اَور اَلحَمدُ لِلّٰہ کَہنا',
            reactionEn: 'MashAllah! Remembering Allah brings barakah to everything we do!',
            reactionUr: 'ماشاء اللہ! اللہ کو یاد کرنے سے ہر کام میں برکت ہوتی ہے۔',
            reactionUrAerab: 'ماشاء اللہ! اللہ کو یاد کَرنے سے ہر کام میں بَرکَت ہوتی ہے۔'
          },
          {
            emoji: '🤝',
            labelEn: 'Share kindly with someone',
            labelUr: 'کسی کے ساتھ محبت سے بانٹنا',
            labelUrAerab: 'کِسی کے ساتھ مُحَبَّت سے بانٹنا',
            reactionEn: 'What a generous heart! Sharing makes everyone smile!',
            reactionUr: 'کتنا پیارا دل ہے! بانٹنے سے سب کے چہرے کھِل اٹھتے ہیں۔',
            reactionUrAerab: 'کِتنا پیارا دِل ہے! بانٹنے سے سَب کے چِہرے کھِل اُٹھتے ہیں۔'
          },
          {
            emoji: '🌟',
            labelEn: 'Help my family happily',
            labelUr: 'اپنے گھر والوں کی خوشی سے مدد کرنا',
            labelUrAerab: 'اَپنے گھَر والوں کی خُوشی سے مَدَد کَرنا',
            reactionEn: 'Wonderful choice! Helping parents earns huge rewards and big hugs!',
            reactionUr: 'بہت خوب! والدین کی مدد کرنے سے بہت ثواب اور پیار ملتا ہے۔',
            reactionUrAerab: 'بَہُت خُوب! والِدَین کی مَدَد کَرنے سے بَہُت ثَواب اَور پیار مِلتا ہے۔'
          }
        ]
      };
    }
    return {
      questionEn: `If you stepped into "${titleEn}", what would you do first?`,
      questionUr: `اگر آپ کہانی "${titleUr}" میں ہوتے تو سب سے پہلے کیا کرتے؟`,
      questionUrAerab: `اَگَر آپ کہانی "${titleUr}" میں ہوتے تو سَب سے پَہلے کیا کَرتے؟`,
      choices: [
        {
          emoji: '💛',
          labelEn: 'Help a friend right away',
          labelUr: 'فوراً کسی دوست کی مدد کرنا',
          labelUrAerab: 'فَوراً کِسی دوست کی مَدَد کَرنا',
          reactionEn: 'You have such a kind and helpful heart! Great choice!',
          reactionUr: 'آپ کا دل بہت اچھا اور مددگار ہے! شاباش!',
          reactionUrAerab: 'آپ کا دِل بَہُت اَچھا اَور مَدَدگار ہے! شاباش!'
        },
        {
          emoji: '🔍',
          labelEn: 'Explore and ask curious questions',
          labelUr: 'نئی چیزیں دیکھنا اور سوال پوچھنا',
          labelUrAerab: 'نَئی چیزیں دیکھنا اَور سَوال پوچھنا',
          reactionEn: 'Curiosity helps us discover wonderful things every single day!',
          reactionUr: 'تجسس ہمیں روز نئی اور حیرت انگیز باتیں سکھاتا ہے!',
          reactionUrAerab: 'تَجَسُّس ہَمیں روز نَئی اَور حَیرَت اَنگیز باتیں سِکھاتا ہے!'
        },
        {
          emoji: '😊',
          labelEn: 'Share a warm smile and kind words',
          labelUr: 'پیاری مسکراہٹ اور میٹھے بول بانٹنا',
          labelUrAerab: 'پیاری مُسکراہَٹ اَور میٹھے بول بانٹنا',
          reactionEn: 'A gentle smile can brighten the whole day for everyone!',
          reactionUr: 'ایک پیاری سی مسکراہٹ سب کا دن روشن کر دیتی ہے!',
          reactionUrAerab: 'ایک پیاری سی مُسکراہَٹ سَب کا دِن روشَن کَر دیتی ہے!'
        }
      ]
    };
  }

  function parseGeneratedStoryJson(rawText, category, fallbackImages) {
    try {
      const cleaned = String(rawText || '')
        .trim()
        .replace(/^```json/i, '')
        .replace(/^```/, '')
        .replace(/```$/, '')
        .trim();
      const start = cleaned.indexOf('{');
      const end = cleaned.lastIndexOf('}');
      if (start < 0 || end <= start) return null;
      const obj = JSON.parse(cleaned.slice(start, end + 1));

      const titleUrdu = sanitizeText(obj.titleUrdu);
      const titleEnglish = sanitizeText(obj.englishTitle);
      const subtitleUrdu = sanitizeText(obj.subtitleUrdu) || (category === 'ISLAMIC' ? 'اسلامی کہانی' : 'سبق آموز کہانی');
      const subtitleEnglish = sanitizeText(obj.englishSubtitle) || (category === 'ISLAMIC' ? 'Islamic Story' : 'Moral Story');
      const emoji = String(obj.emoji || '').trim().slice(0, 4) || (category === 'ISLAMIC' ? '🌙' : '📖');
      const moralUrdu = sanitizeText(obj.moralUrdu);
      const moralTts = sanitizeText(obj.moralTtsUrdu) || moralUrdu;
      const englishMoral = sanitizeText(obj.englishMoral);

      if (!hasPureUrduText(titleUrdu) || !titleEnglish || !hasPureUrduText(moralUrdu)) return null;
      if (containsForeignIndicScript(subtitleUrdu) || containsForeignIndicScript(moralTts)) return null;
      if (!checkLocalSafety(titleUrdu) || !checkLocalSafety(titleEnglish)) return null;

      const imgs = Array.isArray(fallbackImages) && fallbackImages.length ? fallbackImages : ['img_qaida_hero_1797532212397.jpg'];
      const rawLines = Array.isArray(obj.lines) ? obj.lines : [];
      const lines = [];
      for (let i = 0; i < rawLines.length; i++) {
        const l = rawLines[i] || {};
        const u = sanitizeText(l.urdu);
        const e = sanitizeText(l.english);
        const t = sanitizeText(l.ttsUrdu) || u;
        if (containsForeignIndicScript(u) || containsForeignIndicScript(t)) return null;
        if (hasPureUrduText(u) && e && checkLocalSafety(u) && checkLocalSafety(e)) {
          lines.push({
            index: lines.length,
            english: e,
            urdu: stripUrduAerab(u),
            urduAerab: t,
            image: imgs[lines.length % imgs.length],
            audioEn: null,
            audioUr: null
          });
        }
      }
      if (lines.length < 3) return null;

      const storyId = `ai_story_${Date.now()}`;
      const rawVocab = Array.isArray(obj.vocabulary) ? obj.vocabulary : [];
      const vocabulary = [];
      for (let i = 0; i < rawVocab.length; i++) {
        const v = rawVocab[i] || {};
        const vu = sanitizeText(v.urdu);
        const ve = sanitizeText(v.english);
        const vt = sanitizeText(v.ttsUrdu) || vu;
        const exU = sanitizeText(v.exampleUrdu);
        const exE = sanitizeText(v.exampleEnglish);
        const meanE = sanitizeText(v.meaningEnglish);
        const meanU = sanitizeText(v.meaningUrdu);
        const origE = sanitizeText(v.originEnglish);
        const origU = sanitizeText(v.originUrdu);
        if (!hasPureUrduText(vu) || !ve) continue;
        if (
          containsForeignIndicScript(vt) ||
          containsForeignIndicScript(exU) ||
          containsForeignIndicScript(meanU) ||
          containsForeignIndicScript(origU)
        ) {
          return null;
        }
        if (!checkLocalSafety(vu) || !checkLocalSafety(ve)) continue;
        vocabulary.push({
          id: `${storyId}_v${i}`,
          emoji: String(v.emoji || '').trim().slice(0, 4) || '✨',
          english: ve,
          urdu: stripUrduAerab(vu),
          urduAerab: vt,
          romanHint: sanitizeText(v.roman),
          englishLetters: extractEnglishLetters(ve),
          urduLetters: extractUrduLetters(vu),
          exampleEnglish: exE,
          exampleUrdu: stripUrduAerab(exU),
          exampleUrduAerab: exU,
          meaningEnglish: meanE,
          meaningUrdu: meanU,
          originEnglish: origE,
          originUrdu: origU
        });
      }

      let quiz = null;
      if (obj.question && typeof obj.question === 'object') {
        const q = obj.question;
        const promptU = sanitizeText(q.promptUrdu);
        const promptE = sanitizeText(q.promptEnglish);
        const rawOptU = Array.isArray(q.optionsUrdu) ? q.optionsUrdu.map((x) => sanitizeText(x)).filter(Boolean) : [];
        const rawOptE = Array.isArray(q.optionsEnglish) ? q.optionsEnglish.map((x) => sanitizeText(x)).filter(Boolean) : [];
        if (containsForeignIndicScript(promptU) || rawOptU.some(containsForeignIndicScript)) {
          return null;
        }
        const seen = new Set();
        const dedupU = [];
        const dedupE = [];
        let mappedCorrect = 0;
        const rawCorrect = Math.max(0, Math.min(Number(q.correctIndex || 0), Math.max(0, rawOptU.length - 1)));
        rawOptU.forEach((optU, idx) => {
          const norm = stripUrduAerab(optU).replace(/\s+/g, '');
          if (hasPureUrduText(optU) && !seen.has(norm)) {
            if (idx === rawCorrect) mappedCorrect = dedupU.length;
            seen.add(norm);
            dedupU.push(optU);
            dedupE.push(rawOptE[idx] || '');
          }
        });
        if (hasPureUrduText(promptU) && dedupU.length >= 2) {
          quiz = {
            promptEnglish: promptE,
            promptUrdu: stripUrduAerab(promptU),
            promptUrduAerab: promptU,
            optionsEnglish: dedupE,
            optionsUrdu: dedupU.map(stripUrduAerab),
            optionsUrduAerab: dedupU,
            correctIndex: Math.min(mappedCorrect, dedupU.length - 1)
          };
        }
      }

      const scenePrompts = (Array.isArray(obj.scenePrompts) ? obj.scenePrompts : [])
        .map((s) => sanitizeText(s).slice(0, 220))
        .filter((s) => s && checkLocalSafety(s))
        .slice(0, 4);

      const cleanTitleUr = stripUrduAerab(titleUrdu);
      return {
        id: storyId,
        isAiGenerated: true,
        createdAt: Date.now(),
        category,
        categoryEn: category === 'ISLAMIC' ? 'Islamic' : 'General',
        categoryUr: category === 'ISLAMIC' ? 'اسلامی' : 'سبق آموز',
        emoji,
        accentHex: category === 'ISLAMIC' ? '#0F766E' : '#2563EB',
        coverImage: imgs[0],
        titleEnglish,
        subtitleEnglish,
        titleUrdu: cleanTitleUr,
        titleUrduAerab: titleUrdu,
        subtitleUrdu,
        lines,
        moral: {
          english: englishMoral,
          urdu: stripUrduAerab(moralUrdu),
          urduAerab: moralTts,
          image: imgs[imgs.length - 1]
        },
        vocabulary,
        quiz,
        spark: buildDefaultSparkForAiStory(titleEnglish, cleanTitleUr, category),
        scenePrompts
      };
    } catch (_) {
      return null;
    }
  }

  async function generateBilingualStory(category, topicHint, avoidTitles, fallbackImages) {
    const apiKey = await getDecryptedApiKey();
    if (!apiKey) {
      return {
        ok: false,
        needsKey: true,
        message: 'Add your Gemini key in Parent Controls.'
      };
    }
    if (topicHint && !checkLocalSafety(topicHint)) {
      return {
        ok: false,
        needsKey: false,
        message: 'Please choose a kid-friendly topic like sharing, animals, or kindness.'
      };
    }

    const basePrompt = buildBilingualStoryPrompt(category, topicHint, avoidTitles);
    const models = activeChatModels().slice(0, 4);
    let lastError = 'Could not create a story right now. Please try again.';

    for (const model of models) {
      let extraReminder = '';
      for (let attempt = 0; attempt < 2; attempt++) {
        const promptText = extraReminder ? `${basePrompt} ${extraReminder}` : basePrompt;
        const body = {
          contents: [{ role: 'user', parts: [{ text: promptText }] }],
          safetySettings: buildSafetySettings(),
          generationConfig: {
            temperature: extraReminder ? 0.45 : 0.7,
            maxOutputTokens: 4096,
            responseMimeType: 'application/json'
          }
        };

        try {
          const resp = await fetch(`https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`, {
            method: 'POST',
            headers: {
              'Content-Type': 'application/json; charset=UTF-8',
              'x-goog-api-key': apiKey
            },
            body: JSON.stringify(body)
          });
          const text = await resp.text();
          if (!resp.ok) {
            const detail = extractApiError(text, apiKey);
            if (resp.status === 400 || resp.status === 401 || resp.status === 403) {
              return {
                ok: false,
                needsKey: false,
                message: 'Your Gemini API key was rejected. Please check it in Parent Controls.'
              };
            }
            if (resp.status === 429) {
              lastError = 'Your Gemini API key quota is temporarily full. Please wait and try again.';
            } else {
              lastError = detail || lastError;
            }
            break;
          }

          const root = JSON.parse(text);
          const candidate = root && root.candidates && root.candidates[0];
          const finishReason = candidate && candidate.finishReason;
          if (finishReason === 'SAFETY' || finishReason === 'RECITATION') {
            return {
              ok: false,
              needsKey: false,
              message: 'Please try a different kid-friendly story topic.'
            };
          }
          const parts = candidate && candidate.content && candidate.content.parts ? candidate.content.parts : [];
          const outText = parts.map((p) => p.text || '').join('').trim();
          if (!outText) {
            lastError = 'No story came back from Gemini. Please try again.';
            break;
          }
          const story = parseGeneratedStoryJson(outText, category, fallbackImages);
          if (story) {
            addGeneratedStory(story);
            return { ok: true, story };
          }
          if (attempt === 0 && containsForeignIndicScript(outText)) {
            extraReminder = 'CRITICAL CORRECTION: Your previous JSON contained Hindi/Devanagari letters. Rewrite EVERY Urdu field using 100% pure Urdu Arabic-Persian script (U+0600-U+06FF) ONLY, with zero Devanagari characters and 3 distinct Urdu quiz options.';
            continue;
          }
          lastError = 'The generated story had invalid script or formatting. Please try again.';
          break;
        } catch (_) {
          return {
            ok: false,
            needsKey: false,
            message: 'No internet connection. Please connect and try again.'
          };
        }
      }
    }

    return { ok: false, needsKey: false, message: lastError };
  }

  // ==================== AI WATERCOLOR SCENE ILLUSTRATIONS ====================
  function storySceneSlot(story, pageIdx, isMoral) {
    if (isMoral) return 3;
    const total = Math.max(1, (story.lines || []).length);
    if (pageIdx <= 0) return 0;
    if (pageIdx < Math.ceil(total / 2)) return 1;
    return 2;
  }

  function buildSafeIllustrationPrompt(story, sceneSlot, variationSeed) {
    const prompts = Array.isArray(story.scenePrompts) ? story.scenePrompts : [];
    const lines = Array.isArray(story.lines) ? story.lines : [];
    let rawScene = (prompts[sceneSlot] || '').trim();
    if (!rawScene) {
      if (sceneSlot === 0 && lines[0]) rawScene = `${story.titleEnglish}. ${lines[0].english}`;
      else if (sceneSlot === 1 && lines.length) rawScene = lines[Math.floor(lines.length / 3)].english;
      else if (sceneSlot === 2 && lines.length) rawScene = lines[Math.floor((lines.length * 2) / 3)].english;
      else rawScene = (story.moral && story.moral.english) || story.titleEnglish;
    }

    const fullText = `${story.titleEnglish} ${story.titleUrdu} ${(story.moral && story.moral.english) || ''} ${rawScene}`;
    const involvesSacred = SACRED_FIGURE_REGEX.test(fullText);
    const cleaned = sanitizeText(rawScene).replace(new RegExp(SACRED_FIGURE_REGEX.source, 'gi'), '').replace(/\s+/g, ' ').trim().slice(0, 260);

    let sanitizedScene;
    if (involvesSacred) {
      sanitizedScene = `Peaceful symbolic nature landscape inspired by the setting (pure scenery with NO people or figures): ${cleaned || 'a peaceful sunlit valley with flowing water, palm trees, and gentle birds'}`;
    } else if (!cleaned && story.category === 'ISLAMIC') {
      sanitizedScene = 'A peaceful lantern-lit courtyard garden with blooming roses, crescent moon, date palms, and warm hospitality';
    } else if (!cleaned) {
      sanitizedScene = 'A cheerful sunlit meadow with gentle animals, wildflowers, and warm pastel clouds';
    } else {
      sanitizedScene = cleaned;
    }

    const mood = VARIATION_MOODS[Math.abs((variationSeed || 0) + sceneSlot) % VARIATION_MOODS.length];
    let p = 'Create a gentle, heartwarming children\'s picture-book watercolor illustration for ages 4 to 8. ';
    p += `Scene to illustrate: ${sanitizedScene}. `;
    p += `Lighting & composition: ${mood}. `;
    p += 'MANDATORY RESPECT & DECENCY RULES: ';
    p += '1) NEVER depict God/Allah, any Prophet, Messenger, Companion, or Angel in any form—no human figure, face, hand, silhouette, glowing person, or divine figure whatsoever. ';
    if (involvesSacred || story.category === 'ISLAMIC') {
      p += '2) For this Islamic or sacred theme, illustrate ONLY peaceful symbolic scenery, nature, architecture, friendly animals, lanterns, crescent moon, water, flowers, or everyday modest household items—do NOT draw any sacred figures or human faces for religious scenes. ';
    } else {
      p += '2) Keep all characters (animals or modestly dressed children) cheerful, wholesome, and completely modest and decent. ';
    }
    p += '3) Strictly G-rated and child-friendly: NO scary elements, NO violence, NO weapons, NO immodest clothing, NO romance, NO alcohol, NO text, NO letters, NO captions, and NO watermarks. ';
    p += '4) Visual style: soft hand-painted watercolor on warm cream cotton paper, delicate pastel palette, gentle soft edges that blend cleanly into warm paper, 4:3 horizontal storybook illustration.';
    return p;
  }

  function base64ToBlob(b64, mimeType) {
    const bin = atob(b64);
    const bytes = new Uint8Array(bin.length);
    for (let i = 0; i < bin.length; i++) {
      bytes[i] = bin.charCodeAt(i);
    }
    return new Blob([bytes], { type: mimeType || 'image/png' });
  }

  async function generateSceneIllustration(story, sceneSlot, variationSeed) {
    const apiKey = await getDecryptedApiKey();
    if (!apiKey) {
      return { ok: false, message: 'Add your Gemini API key in Parent Controls to paint custom story drawings.' };
    }

    const prompt = buildSafeIllustrationPrompt(story, sceneSlot, variationSeed || 0);
    const body = {
      contents: [{ role: 'user', parts: [{ text: prompt }] }],
      safetySettings: buildSafetySettings(),
      generationConfig: {
        responseModalities: ['TEXT', 'IMAGE']
      }
    };

    const models = preferredImageModel
      ? Array.from(new Set([preferredImageModel].concat(IMAGE_MODELS)))
      : IMAGE_MODELS;

    let lastMsg = 'Could not paint a new drawing right now.';
    for (const model of models) {
      try {
        const resp = await fetch(`https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json; charset=UTF-8',
            'x-goog-api-key': apiKey
          },
          body: JSON.stringify(body)
        });
        const text = await resp.text();
        if (!resp.ok) {
          const detail = extractApiError(text, apiKey);
          if (resp.status === 401 || resp.status === 403) {
            return { ok: false, message: 'Your Gemini API key was rejected. Please check it in Parent Controls.' };
          }
          if (resp.status === 429) {
            lastMsg = 'Gemini image quota is temporarily full. Showing scenic storybook art.';
          } else if (detail) {
            lastMsg = detail;
          }
          continue;
        }

        const root = JSON.parse(text);
        const candidates = root.candidates || [];
        for (const cand of candidates) {
          const parts = (cand.content && cand.content.parts) || [];
          for (const part of parts) {
            const inline = part.inlineData || part.inline_data;
            if (inline && inline.data) {
              const mime = inline.mimeType || inline.mime_type || 'image/png';
              if (!mime || mime.startsWith('image/')) {
                const blob = base64ToBlob(inline.data, mime);
                const url = await saveCachedArtBlob(story.id, sceneSlot, blob);
                preferredImageModel = model;
                return { ok: true, url, model };
              }
            }
          }
        }
        lastMsg = 'Gemini did not return an image for this scene.';
      } catch (_) {
        return { ok: false, message: 'No internet connection for painting artwork.' };
      }
    }
    return { ok: false, message: lastMsg };
  }

  // ==================== GEMINI TTS (PCM -> WAV) + WEB SPEECH FALLBACK ====================
  function pcm16ToWavBlob(pcmBytes, sampleRate) {
    const numChannels = 1;
    const bitsPerSample = 16;
    const byteRate = sampleRate * numChannels * (bitsPerSample / 8);
    const blockAlign = numChannels * (bitsPerSample / 8);
    const dataSize = pcmBytes.length & ~1;
    const buffer = new ArrayBuffer(44 + dataSize);
    const view = new DataView(buffer);

    function writeStr(offset, str) {
      for (let i = 0; i < str.length; i++) view.setUint8(offset + i, str.charCodeAt(i));
    }
    writeStr(0, 'RIFF');
    view.setUint32(4, 36 + dataSize, true);
    writeStr(8, 'WAVE');
    writeStr(12, 'fmt ');
    view.setUint32(16, 16, true);
    view.setUint16(20, 1, true);
    view.setUint16(22, numChannels, true);
    view.setUint32(24, sampleRate, true);
    view.setUint32(28, byteRate, true);
    view.setUint16(32, blockAlign, true);
    view.setUint16(34, bitsPerSample, true);
    writeStr(36, 'data');
    view.setUint32(40, dataSize, true);

    const out = new Uint8Array(buffer, 44, dataSize);
    out.set(pcmBytes.subarray(0, dataSize));
    return new Blob([buffer], { type: 'audio/wav' });
  }

  async function synthesizeGeminiTtsUrl(text, langCode) {
    const cleanText = String(text || '').trim();
    if (!cleanText) return null;
    const cfg = loadConfig();
    if (!cfg.useGeminiTts) return null;
    const apiKey = await getDecryptedApiKey();
    if (!apiKey) return null;

    const cacheKey = await sha256Hex(`${langCode}:${cleanText}`);
    const cachedBlob = await getCachedTtsBlob(cacheKey);
    if (cachedBlob) {
      return URL.createObjectURL(cachedBlob);
    }

    const models = preferredTtsModel
      ? Array.from(new Set([preferredTtsModel].concat(TTS_MODELS)))
      : TTS_MODELS;

    const body = {
      contents: [{ parts: [{ text: cleanText }] }],
      generationConfig: {
        responseModalities: ['AUDIO'],
        speechConfig: {
          voiceConfig: {
            prebuiltVoiceConfig: { voiceName: 'Sulafat' }
          }
        }
      }
    };

    for (const model of models) {
      try {
        const resp = await fetch(`https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json; charset=UTF-8',
            'x-goog-api-key': apiKey
          },
          body: JSON.stringify(body)
        });
        if (!resp.ok) {
          if (resp.status === 401 || resp.status === 403) return null;
          continue;
        }
        const root = await resp.json();
        const cand = root && root.candidates && root.candidates[0];
        const parts = (cand && cand.content && cand.content.parts) || [];
        for (const part of parts) {
          const inline = part.inlineData || part.inline_data;
          if (inline && inline.data) {
            const mime = String(inline.mimeType || inline.mime_type || '');
            const rateMatch = mime.match(/rate=(\d+)/i);
            const rate = rateMatch ? parseInt(rateMatch[1], 10) : 24000;
            const bin = atob(inline.data);
            const bytes = new Uint8Array(bin.length);
            for (let i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
            const wavBlob = mime.includes('wav') || mime.includes('mpeg') || mime.includes('mp4')
              ? new Blob([bytes], { type: mime })
              : pcm16ToWavBlob(bytes, rate);
            await saveCachedTtsBlob(cacheKey, wavBlob);
            preferredTtsModel = model;
            return URL.createObjectURL(wavBlob);
          }
        }
      } catch (_) {
        return null;
      }
    }
    return null;
  }

  function speakWebSpeech(text, langCode, rate) {
    return new Promise((resolve) => {
      if (!text || typeof window === 'undefined' || !('speechSynthesis' in window)) {
        resolve(false);
        return;
      }
      try {
        window.speechSynthesis.cancel();
        const utter = new SpeechSynthesisUtterance(text);
        utter.lang = langCode || 'en-US';
        utter.rate = Math.max(0.7, Math.min(1.4, rate || 1));
        const voices = window.speechSynthesis.getVoices ? window.speechSynthesis.getVoices() : [];
        const prefix = (langCode || 'en').slice(0, 2).toLowerCase();
        const match = voices.find((v) => v.lang && v.lang.toLowerCase().startsWith(prefix));
        if (match) utter.voice = match;
        utter.onend = () => resolve(true);
        utter.onerror = () => resolve(false);
        window.speechSynthesis.speak(utter);
      } catch (_) {
        resolve(false);
      }
    });
  }

  function stopWebSpeech() {
    try {
      if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
        window.speechSynthesis.cancel();
      }
    } catch (_) {}
  }

  function formatBytes(bytes) {
    if (!bytes || bytes <= 0) return '0 MB';
    const mb = bytes / (1024 * 1024);
    if (mb < 0.1) return `${Math.max(1, Math.round(bytes / 1024))} KB`;
    return `${mb.toFixed(1)} MB`;
  }

  window.KidsAiStory = {
    getConfigSummary,
    updateConfig,
    removeApiKey,
    sanitizeApiKeyInput,
    isValidPinFormat,
    setParentPin,
    verifyParentPin,
    changeParentPin,
    validateApiKey,
    loadGeneratedStories,
    deleteGeneratedStory,
    generateBilingualStory,
    storySceneSlot,
    getCachedArtUrl,
    generateSceneIllustration,
    synthesizeGeminiTtsUrl,
    speakWebSpeech,
    stopWebSpeech,
    getCacheStats,
    clearMediaCache,
    formatBytes
  };
})();
