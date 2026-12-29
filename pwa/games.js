(function () {
  'use strict';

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
      { id: 'match', icon: '🔗', en: 'Match', ur: 'ملائیں' },
      { id: 'listen', icon: '🎧', en: 'Listen', ur: 'سنیں' },
      { id: 'build', icon: '🔤', en: 'Build', ur: 'بنائیں' },
      { id: 'flip', icon: '🃏', en: 'Flip', ur: 'کارڈز' }
    ];

    // Per-game runtime state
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
        if (entry && entry.audio) {
          opts.playHash(entry.audio);
        }
      } else {
        const hash = opts.englishLetterMap[String(glyph).toUpperCase()];
        if (hash) {
          opts.playHash(hash);
        }
      }
    }

    resetMatch();
    resetListen();
    resetBuild();
    resetFlip();

    function render() {
      container.innerHTML = '';

      const head = document.createElement('div');
      head.className = 'section-head';

      const titleGroup = document.createElement('div');
      titleGroup.className = 'section-title-group';
      if (opts.lang !== 'ur') {
        const h = document.createElement('h3');
        h.className = 'section-title-en';
        h.textContent = '🎮 Play & Learn';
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
      badge.textContent = `${solvedSet.size} / 4 ⭐`;

      head.appendChild(titleGroup);
      head.appendChild(badge);
      container.appendChild(head);

      // Tabs
      const tabs = document.createElement('div');
      tabs.className = 'game-tabs';
      GAMES.forEach((g) => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'game-tab';
        if (g.id === activeGame) btn.classList.add('active');
        if (solvedSet.has(g.id)) btn.classList.add('done');

        const topSpan = document.createElement('span');
        topSpan.textContent = solvedSet.has(g.id) ? `${g.icon} ✓` : g.icon;
        btn.appendChild(topSpan);

        const lbl = document.createElement('span');
        if (opts.lang === 'ur') {
          lbl.className = 'urdu-ui';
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
      if (opts.lang === 'ur') {
        msg.className = 'urdu';
        msg.textContent = 'شاباش! بہت خوب ⭐';
      } else if (opts.lang === 'en') {
        msg.textContent = 'Great job! You solved it! ⭐';
      } else {
        msg.innerHTML = 'Great job! ⭐ <span class="urdu" style="margin-left:8px;">شاباش!</span>';
      }

      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'secondary-btn';
      btn.textContent = opts.lang === 'ur' ? '🔄 دوبارہ' : '🔄 Play Again';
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
      prompt.className = 'game-prompt-box';
      const txt = document.createElement('div');
      if (opts.lang === 'ur') {
        txt.className = 'urdu';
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
        em.textContent = w.emoji;
        btn.appendChild(em);

        const lbl = document.createElement('span');
        lbl.textContent = opts.lang === 'ur' ? (w.romanHint || w.english) : w.english;
        btn.appendChild(lbl);

        btn.disabled = isMatched;
        btn.addEventListener('click', () => {
          if (isMatched) return;
          if (opts.lang === 'ur') opts.playHash(w.audioUr);
          else opts.playHash(w.audioEn);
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
        ur.style.fontSize = '1.35rem';
        ur.textContent = urduText(w, opts.aerab);
        btn.appendChild(ur);

        btn.disabled = isMatched;
        btn.addEventListener('click', () => {
          if (isMatched) return;
          opts.playHash(w.audioUr);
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
      prompt.className = 'game-prompt-box';

      const info = document.createElement('div');
      info.innerHTML = opts.lang === 'ur'
        ? `<div class="urdu">سنیں اور درست لفظ چُنیں (${listenState.roundIdx + 1}/${listenState.rounds.length})</div>`
        : `<strong>Listen & tap the right word (${listenState.roundIdx + 1}/${listenState.rounds.length})</strong>`;

      const listenBtn = document.createElement('button');
      listenBtn.type = 'button';
      listenBtn.className = 'primary-btn';
      listenBtn.textContent = opts.lang === 'ur' ? '🔊 دوبارہ سنیں' : '🔊 Hear Word';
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
        btn.style.minHeight = '84px';
        if (listenState.correctId === opt.id) btn.classList.add('correct');
        if (listenState.wrongId === opt.id) btn.classList.add('wrong');

        const em = document.createElement('span');
        em.style.fontSize = '1.7rem';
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
          ur.style.fontSize = '1.3rem';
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
      prompt.className = 'game-prompt-box';

      const left = document.createElement('div');
      left.style.display = 'flex';
      left.style.alignItems = 'center';
      left.style.gap = '10px';

      const em = document.createElement('span');
      em.style.fontSize = '2rem';
      em.textContent = target.emoji;
      left.appendChild(em);

      const hintWrap = document.createElement('div');
      const titleLine = document.createElement('div');
      titleLine.style.fontWeight = '900';
      titleLine.textContent = opts.lang === 'ur'
        ? `${buildState.roundIdx + 1}/${buildState.rounds.length}`
        : `${target.english} (${buildState.roundIdx + 1}/${buildState.rounds.length})`;
      hintWrap.appendChild(titleLine);

      const subLine = document.createElement('div');
      subLine.className = 'roman-hint';
      subLine.textContent = buildState.isRtl
        ? 'Tap the Urdu letters in order (right to left)'
        : 'Tap the English letters in order';
      hintWrap.appendChild(subLine);
      left.appendChild(hintWrap);

      const hearBtn = document.createElement('button');
      hearBtn.type = 'button';
      hearBtn.className = 'secondary-btn';
      hearBtn.textContent = '🔊 Hear';
      hearBtn.addEventListener('click', () => {
        opts.playHash(buildState.isRtl ? target.audioUr : target.audioEn);
      });

      prompt.appendChild(left);
      prompt.appendChild(hearBtn);
      parent.appendChild(prompt);

      // Slots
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

      // Scrambled tiles
      const tileRow = document.createElement('div');
      tileRow.className = 'letters-row' + (buildState.isRtl ? ' rtl-letters' : '');
      tileRow.style.justifyContent = 'center';

      buildState.tiles.forEach((tile, idx) => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'letter-tile';
        if (tile.used) {
          btn.style.opacity = '0.25';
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
                opts.playHash(buildState.isRtl ? target.audioUr : target.audioEn);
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
      prompt.className = 'game-prompt-box';
      const txt = document.createElement('div');
      if (opts.lang === 'ur') {
        txt.className = 'urdu';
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
          btn.textContent = '⭐';
          btn.setAttribute('aria-label', 'Hidden card');
        } else if (card.side === 'en') {
          const em = document.createElement('span');
          em.style.fontSize = '1.5rem';
          em.textContent = card.word.emoji;
          btn.appendChild(em);

          if (opts.lang !== 'ur') {
            const en = document.createElement('span');
            en.style.fontSize = '0.85rem';
            en.textContent = card.word.english;
            btn.appendChild(en);
          }
        } else {
          const ur = document.createElement('span');
          ur.className = 'urdu';
          ur.style.fontSize = '1.35rem';
          ur.textContent = urduText(card.word, opts.aerab);
          btn.appendChild(ur);
        }

        btn.disabled = isMatched;
        btn.addEventListener('click', () => {
          if (flipState.locked || isFlipped || isMatched) return;
          if (card.side === 'ur') opts.playHash(card.word.audioUr);
          else opts.playHash(opts.lang === 'ur' ? card.word.audioUr : card.word.audioEn);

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
