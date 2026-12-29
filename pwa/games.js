(function () {
  'use strict';

  const ICONS = {
    match: '<svg class="ui-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71"/><path d="M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71"/></svg>',
    listen: '<svg class="ui-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 18v-6a9 9 0 0 1 18 0v6"/><path d="M21 19a2 2 0 0 1-2 2h-1a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2h3zM3 19a2 2 0 0 0 2 2h1a2 2 0 0 0 2-2v-3a2 2 0 0 0-2-2H3z"/></svg>',
    build: '<svg class="ui-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/></svg>',
    flip: '<svg class="ui-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="4" y="4" width="12" height="16" rx="2"/><path d="M16 8h2a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2h-8a2 2 0 0 1-2-2v-2"/></svg>',
    volume: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="currentColor"><path d="M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM14 3.23v2.06c2.89.86 5 3.54 5 6.71s-2.11 5.85-5 6.71v2.06c4.01-.91 7-4.49 7-8.77s-2.99-7.86-7-8.77z"/></svg>',
    star: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="currentColor"><path d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z"/></svg>',
    check: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg>',
    refresh: '<svg class="ui-icon ui-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><polyline points="23 4 23 10 17 10"/><path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"/></svg>'
  };

  function shuffle(arr) {
    const copy = arr.slice();
    for (let i = copy.length - 1; i > 0; i--) {
      const j = Math.floor(Math.random() * (i + 1));
      const tmp = copy[i];
      copy[i] = copy[j];
      copy[j] = tmp;
    }
    return copy;
  }

  function urduText(word, aerab) {
    return (aerab && word.urduAerab) ? word.urduAerab : word.urdu;
  }

  function renderHub(container, opts) {
    const words = Array.isArray(opts.words) ? opts.words : [];
    if (words.length < 3) {
      container.innerHTML = '';
      return;
    }

    const solvedSet = new Set(opts.solvedGames || []);
    let activeGame = 'match';

    const GAMES = [
      { id: 'match', icon: ICONS.match, en: 'Match', ur: 'ملائیں' },
      { id: 'listen', icon: ICONS.listen, en: 'Listen', ur: 'سنیں' },
      { id: 'build', icon: ICONS.build, en: 'Build', ur: 'بنائیں' },
      { id: 'flip', icon: ICONS.flip, en: 'Flip', ur: 'کارڈز' }
    ];

    let matchState = null;
    let listenState = null;
    let buildState = null;
    let flipState = null;

    function resetMatch() {
      const pool = shuffle(words).slice(0, Math.min(4, words.length));
      matchState = {
        left: shuffle(pool),
        right: shuffle(pool),
        selectedLeft: null,
        selectedRight: null,
        matchedIds: new Set(),
        wrongPair: null,
        completed: false
      };
    }

    function resetListen() {
      const rounds = shuffle(words).slice(0, Math.min(4, words.length));
      listenState = {
        rounds,
        roundIdx: 0,
        options: [],
        wrongId: null,
        correctId: null,
        completed: false
      };
      prepareListenOptions();
    }

    function prepareListenOptions() {
      if (!listenState || listenState.roundIdx >= listenState.rounds.length) return;
      const target = listenState.rounds[listenState.roundIdx];
      const others = shuffle(words.filter((w) => w.id !== target.id)).slice(0, 3);
      listenState.options = shuffle([target].concat(others));
      listenState.wrongId = null;
      listenState.correctId = null;
    }

    function getLettersForWord(word) {
      const useEnglish = opts.lang === 'en';
      const raw = useEnglish ? word.englishLetters : word.urduLetters;
      const list = Array.isArray(raw) && raw.length > 0
        ? raw
        : (useEnglish ? word.urduLetters : word.englishLetters) || [];
      return {
        isRtl: !useEnglish && Array.isArray(word.urduLetters) && word.urduLetters.length > 0,
        letters: list
      };
    }

    function resetBuild() {
      const buildable = words.filter((w) => getLettersForWord(w).letters.length >= 2);
      const pool = shuffle(buildable.length ? buildable : words).slice(0, Math.min(3, words.length));
      buildState = {
        rounds: pool,
        roundIdx: 0,
        filled: 0,
        tiles: [],
        wrongTileIdx: null,
        wordCompleted: false,
        completed: false
      };
      prepareBuildRound();
    }

    function prepareBuildRound() {
      if (!buildState || buildState.roundIdx >= buildState.rounds.length) return;
      const target = buildState.rounds[buildState.roundIdx];
      const info = getLettersForWord(target);
      buildState.isRtl = info.isRtl;
      buildState.letters = info.letters;
      buildState.filled = 0;
      buildState.wrongTileIdx = null;
      buildState.wordCompleted = false;
      buildState.tiles = shuffle(
        info.letters.map((glyph, idx) => ({ key: idx, glyph, used: false }))
      );
    }

    function resetFlip() {
      const pairCount = words.length >= 4 ? 4 : 3;
      const pool = shuffle(words).slice(0, pairCount);
      const cards = [];
      pool.forEach((w) => {
        cards.push({ uid: w.id + '_a', word: w, side: 'en' });
        cards.push({ uid: w.id + '_b', word: w, side: 'ur' });
      });
      flipState = {
        cards: shuffle(cards),
        flipped: [],
        matchedWordIds: new Set(),
        locked: false,
        completed: false
      };
    }

    function markSolved(gameId) {
      const wasSolved = solvedSet.has(gameId);
      solvedSet.add(gameId);
      if (!wasSolved && typeof opts.onGameSolved === 'function') {
        opts.onGameSolved(opts.hubKey, gameId);
      }
      opts.playPraise(true);
    }

    function playLetter(glyph, isRtl) {
      if (isRtl) {
        const entry = opts.urduLetterMap.get(glyph);
        opts.playHash(entry && entry.audio, (entry && entry.spokenName) || glyph, 'ur-PK');
      } else {
        const hash = opts.englishLetterMap[String(glyph).toUpperCase()];
        opts.playHash(hash, String(glyph), 'en-US');
      }
    }

    resetMatch();
    resetListen();
    resetBuild();
    resetFlip();

    function render() {
      container.innerHTML = '';

      const head = document.createElement('div');
      head.className = 'section-head' + (opts.lang === 'ur' ? ' rtl-head' : '');

      const titleGroup = document.createElement('div');
      titleGroup.className = 'section-title-group';
      if (opts.lang !== 'ur') {
        const h = document.createElement('h3');
        h.className = 'section-title-en';
        h.textContent = 'Play & Learn';
        titleGroup.appendChild(h);
      }
      if (opts.lang !== 'en') {
        const u = document.createElement('span');
        u.className = 'section-title-ur urdu';
        u.textContent = 'کھیلیں اور سیکھیں';
        titleGroup.appendChild(u);
      }

      const badge = document.createElement('div');
      badge.className = 'stars-pill';
      badge.innerHTML = `${ICONS.star}<span>${solvedSet.size} / 4</span>`;

      head.appendChild(titleGroup);
      head.appendChild(badge);
      container.appendChild(head);

      // Tabs with crisp vector icons and proper Nastaliq sizing
      const tabs = document.createElement('div');
      tabs.className = 'game-tabs';
      GAMES.forEach((g) => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'game-tab';
        if (g.id === activeGame) btn.classList.add('active');
        if (solvedSet.has(g.id)) btn.classList.add('done');

        const iconWrap = document.createElement('span');
        iconWrap.className = 'svg-slot';
        iconWrap.innerHTML = solvedSet.has(g.id) ? ICONS.check : g.icon;
        btn.appendChild(iconWrap);

        const lbl = document.createElement('span');
        if (opts.lang === 'ur') {
          lbl.className = 'tab-label-ur';
          lbl.textContent = g.ur;
        } else {
          lbl.textContent = g.en;
        }
        btn.appendChild(lbl);

        btn.addEventListener('click', () => {
          activeGame = g.id;
          render();
          if (activeGame === 'listen' && listenState && !listenState.completed) {
            const target = listenState.rounds[listenState.roundIdx];
            if (target) opts.playWord(target);
          }
        });
        tabs.appendChild(btn);
      });
      container.appendChild(tabs);

      const body = document.createElement('div');
      if (activeGame === 'match') renderMatch(body);
      else if (activeGame === 'listen') renderListen(body);
      else if (activeGame === 'build') renderBuild(body);
      else if (activeGame === 'flip') renderFlip(body);
      container.appendChild(body);
    }

    function renderCelebration(parent, onReplay) {
      const box = document.createElement('div');
      box.className = 'celebration-banner';

      const msg = document.createElement('div');
      msg.style.display = 'inline-flex';
      msg.style.alignItems = 'center';
      msg.style.gap = '8px';
      if (opts.lang === 'ur') {
        msg.innerHTML = `${ICONS.star}<span class="urdu" style="font-size:1.4rem;">شاباش! بہت خوب</span>`;
      } else if (opts.lang === 'en') {
        msg.innerHTML = `${ICONS.star}<span>Great job! You solved it!</span>`;
      } else {
        msg.innerHTML = `${ICONS.star}<span>Great job!</span><span class="urdu" style="font-size:1.35rem;margin-left:6px;">شاباش!</span>`;
      }

      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'secondary-btn' + (opts.lang === 'ur' ? ' urdu' : '');
      btn.innerHTML = `${ICONS.refresh}<span>${opts.lang === 'ur' ? 'دوبارہ کھیلیں' : 'Play Again'}</span>`;
      btn.addEventListener('click', () => {
        onReplay();
        render();
      });

      box.appendChild(msg);
      box.appendChild(btn);
      parent.appendChild(box);
    }

    function renderMatch(parent) {
      const prompt = document.createElement('div');
      prompt.className = 'game-prompt-box' + (opts.lang === 'ur' ? ' rtl-prompt' : '');
      const txt = document.createElement('div');
      if (opts.lang === 'ur') {
        txt.className = 'urdu game-prompt-ur';
        txt.textContent = 'تصویر اور لفظ کو آپس میں ملائیں';
      } else {
        txt.innerHTML = '<strong>Match each picture with its Urdu word</strong>';
      }
      prompt.appendChild(txt);
      parent.appendChild(prompt);

      const cols = document.createElement('div');
      cols.className = 'match-columns';

      const leftCol = document.createElement('div');
      leftCol.className = 'match-col';
      matchState.left.forEach((w) => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'game-card-btn';
        const isMatched = matchState.matchedIds.has(w.id);
        if (isMatched) btn.classList.add('correct');
        else if (matchState.wrongPair && matchState.wrongPair[0] === w.id) btn.classList.add('wrong');
        else if (matchState.selectedLeft === w.id) btn.classList.add('selected');

        const em = document.createElement('span');
        em.style.fontSize = opts.lang === 'ur' ? '1.65rem' : '1.3rem';
        em.textContent = w.emoji;
        btn.appendChild(em);

        if (opts.lang !== 'ur') {
          const lbl = document.createElement('span');
          lbl.textContent = w.english;
          btn.appendChild(lbl);
        } else {
          // In Urdu-only mode, pair picture + speaker cue cleanly without mixing Latin text
          const spk = document.createElement('span');
          spk.className = 'speaker-dot';
          spk.innerHTML = ICONS.volume;
          btn.appendChild(spk);
        }

        btn.disabled = isMatched;
        btn.addEventListener('click', () => {
          if (isMatched) return;
          if (opts.lang === 'ur') opts.playHash(w.audioUr, w.urduAerab || w.urdu, 'ur-PK');
          else opts.playHash(w.audioEn, w.english, 'en-US');
          matchState.selectedLeft = w.id;
          matchState.wrongPair = null;
          checkMatchPair();
        });
        leftCol.appendChild(btn);
      });

      const rightCol = document.createElement('div');
      rightCol.className = 'match-col';
      matchState.right.forEach((w) => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'game-card-btn';
        const isMatched = matchState.matchedIds.has(w.id);
        if (isMatched) btn.classList.add('correct');
        else if (matchState.wrongPair && matchState.wrongPair[1] === w.id) btn.classList.add('wrong');
        else if (matchState.selectedRight === w.id) btn.classList.add('selected');

        const ur = document.createElement('span');
        ur.className = 'urdu';
        ur.style.fontSize = '1.65rem';
        ur.style.lineHeight = '1.75';
        ur.textContent = urduText(w, opts.aerab);
        btn.appendChild(ur);

        btn.disabled = isMatched;
        btn.addEventListener('click', () => {
          if (isMatched) return;
          opts.playHash(w.audioUr, w.urduAerab || w.urdu, 'ur-PK');
          matchState.selectedRight = w.id;
          matchState.wrongPair = null;
          checkMatchPair();
        });
        rightCol.appendChild(btn);
      });

      cols.appendChild(leftCol);
      cols.appendChild(rightCol);
      parent.appendChild(cols);

      if (matchState.completed) {
        renderCelebration(parent, () => resetMatch());
      }
    }

    function checkMatchPair() {
      if (matchState.selectedLeft && matchState.selectedRight) {
        if (matchState.selectedLeft === matchState.selectedRight) {
          matchState.matchedIds.add(matchState.selectedLeft);
          matchState.selectedLeft = null;
          matchState.selectedRight = null;
          if (matchState.matchedIds.size === matchState.left.length) {
            matchState.completed = true;
            markSolved('match');
          } else {
            opts.playPraise(false);
          }
          render();
        } else {
          matchState.wrongPair = [matchState.selectedLeft, matchState.selectedRight];
          matchState.selectedLeft = null;
          matchState.selectedRight = null;
          render();
          setTimeout(() => {
            if (matchState) {
              matchState.wrongPair = null;
              render();
            }
          }, 550);
        }
      } else {
        render();
      }
    }

    function renderListen(parent) {
      if (listenState.completed) {
        renderCelebration(parent, () => {
          resetListen();
          const t = listenState.rounds[0];
          if (t) opts.playWord(t);
        });
        return;
      }

      const target = listenState.rounds[listenState.roundIdx];
      const prompt = document.createElement('div');
      prompt.className = 'game-prompt-box' + (opts.lang === 'ur' ? ' rtl-prompt' : '');

      const info = document.createElement('div');
      if (opts.lang === 'ur') {
        info.className = 'urdu game-prompt-ur';
        info.textContent = `سنیں اور درست لفظ چُنیں (${listenState.roundIdx + 1}/${listenState.rounds.length})`;
      } else {
        info.innerHTML = `<strong>Listen &amp; tap the right word (${listenState.roundIdx + 1}/${listenState.rounds.length})</strong>`;
      }

      const listenBtn = document.createElement('button');
      listenBtn.type = 'button';
      listenBtn.className = 'primary-btn' + (opts.lang === 'ur' ? ' urdu' : '');
      listenBtn.innerHTML = `${ICONS.volume}<span>${opts.lang === 'ur' ? 'دوبارہ سنیں' : 'Hear Word'}</span>`;
      listenBtn.addEventListener('click', () => opts.playWord(target));

      prompt.appendChild(info);
      prompt.appendChild(listenBtn);
      parent.appendChild(prompt);

      const grid = document.createElement('div');
      grid.className = 'catch-grid';

      listenState.options.forEach((opt) => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'game-card-btn';
        btn.style.flexDirection = 'column';
        btn.style.minHeight = '92px';
        if (listenState.correctId === opt.id) btn.classList.add('correct');
        if (listenState.wrongId === opt.id) btn.classList.add('wrong');

        const em = document.createElement('span');
        em.style.fontSize = '1.75rem';
        em.textContent = opt.emoji;
        btn.appendChild(em);

        if (opts.lang !== 'ur') {
          const en = document.createElement('span');
          en.textContent = opt.english;
          btn.appendChild(en);
        }
        if (opts.lang !== 'en') {
          const ur = document.createElement('span');
          ur.className = 'urdu';
          ur.style.fontSize = '1.55rem';
          ur.style.lineHeight = '1.75';
          ur.textContent = urduText(opt, opts.aerab);
          btn.appendChild(ur);
        }

        btn.addEventListener('click', () => {
          if (listenState.correctId) return;
          if (opt.id === target.id) {
            listenState.correctId = opt.id;
            listenState.wrongId = null;
            render();
            const isLast = listenState.roundIdx + 1 >= listenState.rounds.length;
            if (isLast) {
              listenState.completed = true;
              markSolved('listen');
              setTimeout(() => render(), 650);
            } else {
              opts.playPraise(false);
              setTimeout(() => {
                listenState.roundIdx++;
                prepareListenOptions();
                render();
                const nextTarget = listenState.rounds[listenState.roundIdx];
                if (nextTarget) opts.playWord(nextTarget);
              }, 850);
            }
          } else {
            listenState.wrongId = opt.id;
            render();
            opts.playWord(target);
            setTimeout(() => {
              if (listenState) {
                listenState.wrongId = null;
                render();
              }
            }, 550);
          }
        });
        grid.appendChild(btn);
      });
      parent.appendChild(grid);
    }

    function renderBuild(parent) {
      if (buildState.completed) {
        renderCelebration(parent, () => resetBuild());
        return;
      }

      const target = buildState.rounds[buildState.roundIdx];
      const prompt = document.createElement('div');
      prompt.className = 'game-prompt-box' + (opts.lang === 'ur' ? ' rtl-prompt' : '');

      const left = document.createElement('div');
      left.style.display = 'flex';
      left.style.alignItems = 'center';
      left.style.gap = '10px';

      const em = document.createElement('span');
      em.style.fontSize = '2rem';
      em.textContent = target.emoji;
      left.appendChild(em);

      const hintWrap = document.createElement('div');
      if (opts.lang === 'ur') {
        const subLine = document.createElement('div');
        subLine.className = 'urdu game-prompt-ur';
        subLine.textContent = 'حروف کو ترتیب سے جوڑیں';
        hintWrap.appendChild(subLine);
      } else {
        const titleLine = document.createElement('div');
        titleLine.style.fontWeight = '800';
        titleLine.textContent = `${target.english} (${buildState.roundIdx + 1}/${buildState.rounds.length})`;
        hintWrap.appendChild(titleLine);

        const subLine = document.createElement('div');
        subLine.className = 'roman-hint';
        subLine.textContent = buildState.isRtl
          ? 'Tap the Urdu letters in order (right to left)'
          : 'Tap the English letters in order';
        hintWrap.appendChild(subLine);
      }
      left.appendChild(hintWrap);

      const hearBtn = document.createElement('button');
      hearBtn.type = 'button';
      hearBtn.className = 'secondary-btn' + (opts.lang === 'ur' ? ' urdu' : '');
      hearBtn.innerHTML = `${ICONS.volume}<span>${opts.lang === 'ur' ? 'سنیں' : 'Hear'}</span>`;
      hearBtn.addEventListener('click', () => {
        if (buildState.isRtl) opts.playHash(target.audioUr, target.urduAerab || target.urdu, 'ur-PK');
        else opts.playHash(target.audioEn, target.english, 'en-US');
      });

      prompt.appendChild(left);
      prompt.appendChild(hearBtn);
      parent.appendChild(prompt);

      const slots = document.createElement('div');
      slots.className = 'builder-slots' + (buildState.isRtl ? ' rtl-letters' : '');
      buildState.letters.forEach((glyph, idx) => {
        const slot = document.createElement('div');
        slot.className = 'builder-slot';
        if (idx < buildState.filled) {
          slot.classList.add('filled');
          if (buildState.isRtl) slot.classList.add('urdu');
          slot.textContent = glyph;
        } else {
          slot.textContent = '•';
        }
        slots.appendChild(slot);
      });
      parent.appendChild(slots);

      const tileRow = document.createElement('div');
      tileRow.className = 'letters-row' + (buildState.isRtl ? ' rtl-letters' : '');
      tileRow.style.justifyContent = 'center';

      buildState.tiles.forEach((tile, idx) => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'letter-tile';
        if (tile.used) {
          btn.style.opacity = '0.22';
          btn.disabled = true;
        }
        if (buildState.wrongTileIdx === idx) {
          btn.style.borderColor = 'var(--error)';
          btn.style.background = 'var(--error-bg)';
        }

        const gSpan = document.createElement('span');
        gSpan.className = buildState.isRtl ? 'letter-glyph-ur' : 'letter-glyph-en';
        gSpan.textContent = tile.glyph;
        btn.appendChild(gSpan);

        btn.addEventListener('click', () => {
          if (tile.used || buildState.wordCompleted) return;
          const expected = buildState.letters[buildState.filled];
          if (tile.glyph === expected) {
            tile.used = true;
            buildState.filled++;
            buildState.wrongTileIdx = null;
            playLetter(tile.glyph, buildState.isRtl);

            if (buildState.filled >= buildState.letters.length) {
              buildState.wordCompleted = true;
              render();
              setTimeout(() => {
                if (buildState.isRtl) opts.playHash(target.audioUr, target.urduAerab || target.urdu, 'ur-PK');
                else opts.playHash(target.audioEn, target.english, 'en-US');
              }, 450);

              const isLast = buildState.roundIdx + 1 >= buildState.rounds.length;
              setTimeout(() => {
                if (isLast) {
                  buildState.completed = true;
                  markSolved('build');
                } else {
                  buildState.roundIdx++;
                  prepareBuildRound();
                }
                render();
              }, 1400);
            } else {
              render();
            }
          } else {
            buildState.wrongTileIdx = idx;
            render();
            setTimeout(() => {
              if (buildState) {
                buildState.wrongTileIdx = null;
                render();
              }
            }, 450);
          }
        });

        tileRow.appendChild(btn);
      });

      parent.appendChild(tileRow);
    }

    function renderFlip(parent) {
      const prompt = document.createElement('div');
      prompt.className = 'game-prompt-box' + (opts.lang === 'ur' ? ' rtl-prompt' : '');
      const txt = document.createElement('div');
      if (opts.lang === 'ur') {
        txt.className = 'urdu game-prompt-ur';
        txt.textContent = 'ایک جیسے جوڑے تلاش کریں';
      } else {
        txt.innerHTML = '<strong>Flip two cards to match English &amp; Urdu pairs</strong>';
      }
      prompt.appendChild(txt);
      parent.appendChild(prompt);

      const grid = document.createElement('div');
      grid.className = 'memory-grid';

      flipState.cards.forEach((card, idx) => {
        const isMatched = flipState.matchedWordIds.has(card.word.id);
        const isFlipped = isMatched || flipState.flipped.includes(idx);

        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'memory-tile';
        if (isMatched) btn.classList.add('matched');
        else if (isFlipped) btn.classList.add('flipped');

        if (!isFlipped) {
          btn.innerHTML = ICONS.star;
          btn.setAttribute('aria-label', 'Hidden card');
        } else if (card.side === 'en') {
          const em = document.createElement('span');
          em.style.fontSize = '1.65rem';
          em.textContent = card.word.emoji;
          btn.appendChild(em);

          if (opts.lang !== 'ur') {
            const en = document.createElement('span');
            en.style.fontSize = '0.84rem';
            en.style.fontWeight = '800';
            en.textContent = card.word.english;
            btn.appendChild(en);
          }
        } else {
          const ur = document.createElement('span');
          ur.className = 'urdu';
          ur.style.fontSize = '1.55rem';
          ur.style.lineHeight = '1.7';
          ur.textContent = urduText(card.word, opts.aerab);
          btn.appendChild(ur);
        }

        btn.disabled = isMatched;
        btn.addEventListener('click', () => {
          if (flipState.locked || isFlipped || isMatched) return;
          if (card.side === 'ur' || opts.lang === 'ur') {
            opts.playHash(card.word.audioUr, card.word.urduAerab || card.word.urdu, 'ur-PK');
          } else {
            opts.playHash(card.word.audioEn, card.word.english, 'en-US');
          }

          flipState.flipped.push(idx);
          render();

          if (flipState.flipped.length === 2) {
            const [i1, i2] = flipState.flipped;
            const c1 = flipState.cards[i1];
            const c2 = flipState.cards[i2];
            if (c1.word.id === c2.word.id) {
              flipState.matchedWordIds.add(c1.word.id);
              flipState.flipped = [];
              const totalPairs = flipState.cards.length / 2;
              if (flipState.matchedWordIds.size === totalPairs) {
                flipState.completed = true;
                markSolved('flip');
              } else {
                opts.playPraise(false);
              }
              render();
            } else {
              flipState.locked = true;
              setTimeout(() => {
                flipState.flipped = [];
                flipState.locked = false;
                render();
              }, 750);
            }
          }
        });

        grid.appendChild(btn);
      });

      parent.appendChild(grid);

      if (flipState.completed) {
        renderCelebration(parent, () => resetFlip());
      }
    }

    render();
  }

  window.KidsGames = { renderHub };
})();
