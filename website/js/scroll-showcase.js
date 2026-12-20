import { CLIP_MANIFEST, createClipStage } from '/js/clip-player.js';

const MODULE_CLIPS = [
  { id: 'clip-cipher-otp', label: 'One-Time Pad (mod 26)' },
  { id: 'clip-stego-flow', label: 'LSB with DES Steganography', chapters: [0, 3, 6, 9, 12] },
  { id: 'clip-password-gen', label: 'SecureRandom Password Gen' },
  { id: 'clip-trivia-quiz', label: 'Facts & MCQ Quiz' },
];

const POLARITY_PAIRS = [
  {
    id: 'home',
    kicker: '01 / HOME HUB',
    title: 'Home Hub',
    desc: 'Four core modules anchored in true #000000 and #FFFFFF.',
    dark: '/assets/screens/home-dark.webp',
    light: '/assets/screens/home-light.webp',
  },
  {
    id: 'sub',
    kicker: '02 / SUBSTITUTION',
    title: 'Substitution Ciphers',
    desc: 'Eight classical and block ciphers in one quiet list.',
    dark: '/assets/screens/sub-dark.webp',
    light: '/assets/screens/sub-light.webp',
  },
  {
    id: 'hill',
    kicker: '03 / HILL 2x2',
    title: 'Hill 2x2 Matrix',
    desc: 'Auto-generated invertible matrices and instant round-trip.',
    dark: '/assets/screens/hill-dark.webp',
    light: '/assets/screens/hill-light.webp',
  },
  {
    id: 'rowcol',
    kicker: '04 / TRANSPOSITION',
    title: 'Row-Column Grid',
    desc: 'Column permutation encryption verified in both polarities.',
    dark: '/assets/screens/rowcol-dark.webp',
    light: '/assets/screens/rowcol-light.webp',
  },
];

const SCREEN_SETS = {
  dark: [
    { src: '/assets/screens/home-dark.webp', kicker: '01 / HOME', title: 'OLED Home Hub', desc: 'True #000000 black with crisp hairline cards.', clip: 'clip-home-nav' },
    { src: '/assets/screens/sub-dark.webp', kicker: '02 / CIPHERS', title: 'Substitution & OTP', desc: 'Eight ciphers including fixed mod 26 OTP.', clip: 'clip-cipher-otp' },
    { src: '/assets/clips/clip-stego-flow-dark-poster.webp', kicker: '03 / STEGO', title: 'LSB with DES', desc: 'Hide encrypted text inside photos (83.98 dB).', clip: 'clip-stego-flow' },
    { src: '/assets/screens/password-dark.webp', kicker: '04 / GENERATOR', title: 'Password Generator', desc: '27-char SecureRandom output with copy.', clip: 'clip-password-gen' },
    { src: '/assets/screens/facts-dark.webp', kicker: '05 / TRIVIA', title: 'Facts & MCQ Quiz', desc: 'Swipeable history deck and instant grading.', clip: 'clip-trivia-quiz' },
    { src: '/assets/screens/crypto-menu-dark.webp', kicker: '06 / MENU', title: 'Cryptography Menu', desc: 'Substitution and Transposition categories.' },
  ],
  light: [
    { src: '/assets/screens/home-light.webp', kicker: '01 / HOME', title: 'Clean Day Hub', desc: 'Crisp #FFFFFF and #F0F0F0 pill surfaces.', clip: 'clip-home-nav' },
    { src: '/assets/screens/sub-light.webp', kicker: '02 / CIPHERS', title: 'Substitution & OTP', desc: 'Eight ciphers including fixed mod 26 OTP.', clip: 'clip-cipher-otp' },
    { src: '/assets/screens/lsb-light.webp', kicker: '03 / STEGO', title: 'LSB with DES', desc: 'Hide encrypted text inside photos (83.98 dB).', clip: 'clip-stego-flow' },
    { src: '/assets/clips/clip-password-gen-light-poster.webp', kicker: '04 / GENERATOR', title: 'Password Generator', desc: 'High-entropy passwords with instant strength.', clip: 'clip-password-gen' },
    { src: '/assets/clips/clip-trivia-quiz-light-poster.webp', kicker: '05 / TRIVIA', title: 'Facts & MCQ Quiz', desc: 'Swipeable history deck and instant grading.', clip: 'clip-trivia-quiz' },
    { src: '/assets/screens/stego-menu-light.webp', kicker: '06 / MODES', title: 'Stego Modes', desc: 'Text or files, plain LSB or DES-layered.' },
  ],
};

function currentTheme() {
  return document.documentElement.dataset.theme === 'light' ? 'light' : 'dark';
}

export function initScrollShowcase() {
  const mqDesktop = window.matchMedia('(min-width: 1024px)');
  const mqReduced = window.matchMedia('(prefers-reduced-motion: reduce)');

  const runway = document.getElementById('toolkitRunway');
  const sticky = document.getElementById('toolkitSticky');
  const rows = Array.from(document.querySelectorAll('.toolkit-row'));
  const desktopStageEl = document.getElementById('toolkitClipStage');
  const captionSlot = document.getElementById('toolkitCaptionSlot');
  const capEl = document.getElementById('toolkitTheaterCap');
  const replayBtn = document.getElementById('toolkitReplayBtn');
  const storyboardBar = document.getElementById('storyboardBar');
  const stepBtns = Array.from(document.querySelectorAll('.story-step-btn'));
  const nextBtn = document.getElementById('storyNextBtn');
  const liveAnnounce = document.getElementById('toolkitLiveRegion');

  const splitSection = document.getElementById('screens-split');
  const splitStage = document.getElementById('polarityStage');
  const splitDarkImg = document.getElementById('polarityDarkImg');
  const splitLightImg = document.getElementById('polarityLightImg');
  const splitHandle = document.getElementById('polarityHandle');
  const splitRange = document.getElementById('polarityRange');
  const splitTelemetry = document.getElementById('polarityTelemetry');
  const splitResetBtn = document.getElementById('polarityResetBtn');
  const pairBtns = Array.from(document.querySelectorAll('.pair-btn'));

  const stripTrack = document.getElementById('galleryTrack');
  const stripPrev = document.getElementById('galleryPrev');
  const stripNext = document.getElementById('galleryNext');
  const stripThumb = document.getElementById('carouselThumb');
  const stripDarkBtn = document.getElementById('stripModeDark');
  const stripLightBtn = document.getElementById('stripModeLight');

  const toolkitStage = createClipStage(desktopStageEl, { mode: 'oneshot', initialClip: MODULE_CLIPS[0].id });

  const state = {
    isDesktop: mqDesktop.matches,
    reduced: mqReduced.matches,
    toolkitVisible: false,
    activeIndex: 0,
    activeChapter: 0,
    committedClip: null,
    debounceId: null,
    mobileCtrl: null,
    mobileWrap: null,
    mobileOpenIdx: -1,
    splitVisible: false,
    manualSplitLocked: false,
    splitPct: 50,
    stripTheme: currentTheme(),
    stripActiveCard: null,
    stripCtrl: null,
    stripStageEl: null,
    rafPending: false,
  };

  const headerOffset = () =>
    parseFloat(getComputedStyle(document.documentElement).getPropertyValue('--header-h')) || 60;

  /* ---------------- 1. TOOLKIT RUNWAY & ACCORDION ---------------- */
  function syncStoryboardUI(show, chapterIdx = 0) {
    if (captionSlot) captionSlot.style.display = show ? 'none' : 'flex';
    if (storyboardBar) storyboardBar.classList.toggle('visible', show);
    if (!show) return;
    stepBtns.forEach((b, i) => {
      const act = i === chapterIdx;
      b.classList.toggle('active', act);
      b.setAttribute('aria-pressed', String(act));
    });
    if (nextBtn) nextBtn.textContent = chapterIdx >= 3 ? 'Replay Flow' : 'Next Step';
  }

  function attachStageListeners(el) {
    el.addEventListener('cryptox:chapterend', (e) => {
      state.activeChapter = e.detail.chapterIdx;
      syncStoryboardUI(true, state.activeChapter);
    });
    el.addEventListener('cryptox:timeupdate', (e) => {
      if (e.detail.clipId !== 'clip-stego-flow') return;
      const ch = Math.min(3, Math.floor(e.detail.currentTime / 3.0));
      if (ch !== state.activeChapter) {
        state.activeChapter = ch;
        syncStoryboardUI(true, ch);
      }
    });
    el.addEventListener('cryptox:clipchange', (e) => {
      const meta = CLIP_MANIFEST[e.detail.clipId];
      if (capEl && meta) capEl.textContent = meta.label;
    });
  }
  if (desktopStageEl) attachStageListeners(desktopStageEl);

  function restoreStoryboardToDesktop() {
    const footerSlot = document.getElementById('toolkitFooterSlot');
    if (storyboardBar && footerSlot && storyboardBar.parentElement !== footerSlot) {
      footerSlot.appendChild(storyboardBar);
    }
  }

  function applyDesktopToolkit(nextIndex, segProgress, announce = false) {
    rows.forEach((row, i) => {
      const active = i === nextIndex;
      row.classList.toggle('is-active', active);
      row.querySelector('.toolkit-row-btn')?.setAttribute('aria-expanded', String(active));
      const railVal = i < nextIndex ? 1 : active ? segProgress : 0;
      row.style.setProperty('--seg-progress', railVal.toFixed(4));
    });

    if (nextIndex === state.activeIndex && state.committedClip) return;
    state.activeIndex = nextIndex;
    state.activeChapter = 0;

    const mod = MODULE_CLIPS[nextIndex];
    if (capEl) capEl.textContent = mod.label;
    restoreStoryboardToDesktop();
    syncStoryboardUI(mod.id === 'clip-stego-flow', 0);

    if (announce && liveAnnounce) {
      liveAnnounce.textContent = `Showing ${mod.label}`;
    }

    // Tier 1 (0ms): instant lightweight poster swap (zero decoder thrash)
    if (state.committedClip !== mod.id) {
      toolkitStage?.setPoster(mod.id);
    }
    if (state.reduced) return;

    // Tier 2 (140ms): commit video decoder only once scroll settles
    clearTimeout(state.debounceId);
    state.debounceId = setTimeout(() => {
      if (!state.toolkitVisible || !state.isDesktop || state.activeIndex !== nextIndex) return;
      if (state.committedClip !== mod.id) {
        state.committedClip = mod.id;
        toolkitStage?.loadClip(mod.id, { startTime: 0, autoplay: true });
      }
    }, 140);
  }

  function closeMobileAccordion() {
    if (state.mobileCtrl) {
      state.mobileCtrl.teardown();
      state.mobileCtrl = null;
    }
    if (state.mobileWrap) {
      state.mobileWrap.remove();
      state.mobileWrap = null;
    }
    restoreStoryboardToDesktop();
    state.mobileOpenIdx = -1;
    rows.forEach((r) => {
      r.classList.remove('is-open');
      r.querySelector('.toolkit-row-btn')?.setAttribute('aria-expanded', 'false');
    });
  }

  function toggleMobileAccordion(idx) {
    if (state.mobileOpenIdx === idx) {
      closeMobileAccordion();
      return;
    }
    closeMobileAccordion();
    const row = rows[idx];
    const slot = row?.querySelector('.toolkit-accordion-slot');
    const mod = MODULE_CLIPS[idx];
    if (!row || !slot || !mod) return;

    state.mobileOpenIdx = idx;
    state.activeIndex = idx;
    state.activeChapter = 0;
    row.classList.add('is-open');
    row.querySelector('.toolkit-row-btn')?.setAttribute('aria-expanded', 'true');

    const theme = currentTheme();
    const wrap = document.createElement('div');
    wrap.className = 'theater-device';
    wrap.innerHTML = `
      <div class="clip-stage" data-mode="oneshot">
        <img class="clip-poster" src="/assets/clips/${mod.id}-${theme}-poster.webp" width="540" height="1200" alt="${mod.label}" />
        <video class="clip-video" data-slot="a" muted playsinline preload="none"></video>
        <video class="clip-video" data-slot="b" muted playsinline preload="none"></video>
        <button class="clip-replay-btn" type="button">Replay</button>
      </div>
    `;
    slot.innerHTML = '';
    slot.appendChild(wrap);
    state.mobileWrap = wrap;

    const mStage = wrap.querySelector('.clip-stage');
    attachStageListeners(mStage);
    const ctrl = createClipStage(mStage, { mode: 'oneshot', initialClip: mod.id });
    state.mobileCtrl = ctrl;

    mStage.querySelector('.clip-replay-btn')?.addEventListener('click', (e) => {
      e.stopPropagation();
      ctrl?.replay();
    });
    mStage.addEventListener('click', (e) => {
      if (e.target.closest('button')) return;
      ctrl?.togglePlay();
    });

    if (mod.id === 'clip-stego-flow' && storyboardBar) {
      slot.appendChild(storyboardBar);
      syncStoryboardUI(true, 0);
      ctrl?.playChapter(mod.id, 0);
    } else {
      syncStoryboardUI(false, 0);
      ctrl?.loadClip(mod.id, { startTime: 0, autoplay: true, userInitiated: true });
    }
  }

  function scrollToModule(idx) {
    if (!state.isDesktop) {
      toggleMobileAccordion(idx);
      return;
    }
    if (!runway || !sticky) return;
    const travel = Math.max(1, runway.offsetHeight - sticky.offsetHeight);
    const runwayTop = runway.getBoundingClientRect().top + window.scrollY;
    const targetY = runwayTop + ((idx + 0.12) / MODULE_CLIPS.length) * travel - headerOffset();
    window.scrollTo({ top: targetY, behavior: state.reduced ? 'auto' : 'smooth' });
    if (liveAnnounce) liveAnnounce.textContent = `Jumped to ${MODULE_CLIPS[idx].label}`;
  }

  rows.forEach((row, i) => {
    const btn = row.querySelector('.toolkit-row-btn');
    btn?.addEventListener('click', () => scrollToModule(i));
    btn?.addEventListener('focus', () => {
      if (state.isDesktop && state.activeIndex !== i) {
        scrollToModule(i);
      }
    });
  });

  const activeToolkitCtrl = () => (state.isDesktop ? toolkitStage : state.mobileCtrl);
  replayBtn?.addEventListener('click', () => activeToolkitCtrl()?.replay());
  desktopStageEl?.querySelector('.clip-replay-btn')?.addEventListener('click', (e) => {
    e.stopPropagation();
    toolkitStage?.replay();
  });
  desktopStageEl?.addEventListener('click', (e) => {
    if (e.target.closest('button')) return;
    toolkitStage?.togglePlay();
  });

  stepBtns.forEach((btn, i) => {
    btn.addEventListener('click', () => {
      state.activeChapter = i;
      syncStoryboardUI(true, i);
      activeToolkitCtrl()?.playChapter('clip-stego-flow', i);
    });
  });
  nextBtn?.addEventListener('click', () => {
    const nextIdx = state.activeChapter >= 3 ? 0 : state.activeChapter + 1;
    state.activeChapter = nextIdx;
    syncStoryboardUI(true, nextIdx);
    activeToolkitCtrl()?.playChapter('clip-stego-flow', nextIdx);
  });

  // Mobile center highlight (passive, zero layout change)
  if ('IntersectionObserver' in window) {
    const mobileIo = new IntersectionObserver((entries) => {
      if (state.isDesktop) return;
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          rows.forEach((r) => r.classList.toggle('is-centered', r === entry.target));
        }
      });
    }, { rootMargin: '-35% 0px -35% 0px' });
    rows.forEach((r) => mobileIo.observe(r));
  }

  /* ---------------- 2. DUAL-POLARITY SPLIT STAGE ---------------- */
  function setSplitPercent(pct) {
    const clamped = Math.min(95, Math.max(5, pct));
    state.splitPct = clamped;
    splitStage?.style.setProperty('--split', `${clamped.toFixed(2)}%`);
    if (splitRange) splitRange.value = String(Math.round(clamped));
    if (splitTelemetry) {
      const darkPct = Math.round(clamped);
      splitTelemetry.textContent = `OLED DARK ${darkPct}% / LIGHT ${100 - darkPct}%`;
    }
  }

  function selectPair(pairId) {
    const pair = POLARITY_PAIRS.find((p) => p.id === pairId) || POLARITY_PAIRS[0];
    pairBtns.forEach((b) => {
      const act = b.dataset.pair === pair.id;
      b.classList.toggle('active', act);
      b.setAttribute('aria-pressed', String(act));
    });
    if (splitDarkImg && splitLightImg) {
      splitDarkImg.style.opacity = '0.25';
      splitLightImg.style.opacity = '0.25';
      setTimeout(() => {
        splitDarkImg.src = pair.dark;
        splitDarkImg.alt = `${pair.title} in OLED Dark mode`;
        splitLightImg.src = pair.light;
        splitLightImg.alt = `${pair.title} in Light mode`;
        splitDarkImg.style.opacity = '1';
        splitLightImg.style.opacity = '1';
      }, 110);
    }
  }

  pairBtns.forEach((btn) => {
    btn.addEventListener('click', () => selectPair(btn.dataset.pair));
  });

  splitResetBtn?.addEventListener('click', () => {
    state.manualSplitLocked = true;
    setSplitPercent(50);
  });

  splitRange?.addEventListener('input', (e) => {
    state.manualSplitLocked = true;
    setSplitPercent(Number(e.target.value));
  });

  // Pointer drag on split phone (touch-action: pan-y prevents vertical snagging on mobile)
  if (splitStage) {
    let dragging = false;
    const moveSplit = (clientX) => {
      const rect = splitStage.getBoundingClientRect();
      const pct = ((clientX - rect.left) / rect.width) * 100;
      state.manualSplitLocked = true;
      setSplitPercent(pct);
    };
    splitStage.addEventListener('pointerdown', (e) => {
      if (e.target === splitRange) return;
      dragging = true;
      splitStage.setPointerCapture(e.pointerId);
      moveSplit(e.clientX);
    });
    splitStage.addEventListener('pointermove', (e) => {
      if (!dragging) return;
      requestAnimationFrame(() => moveSplit(e.clientX));
    });
    splitStage.addEventListener('pointerup', () => { dragging = false; });
    splitStage.addEventListener('pointercancel', () => { dragging = false; });
  }
  if (splitHandle) splitHandle.style.pointerEvents = 'none';

  /* ---------------- 3. THEME-SORTED SCREEN STRIP ---------------- */
  function teardownStripClip() {
    if (state.stripCtrl) {
      state.stripCtrl.teardown();
      state.stripCtrl = null;
    }
    if (state.stripStageEl) {
      state.stripStageEl.remove();
      state.stripStageEl = null;
    }
    if (state.stripActiveCard) {
      state.stripActiveCard.classList.remove('is-playing-clip');
      state.stripActiveCard = null;
    }
  }

  function syncCarousel() {
    if (!stripTrack) return;
    const maxScroll = Math.max(1, stripTrack.scrollWidth - stripTrack.clientWidth);
    const ratio = stripTrack.scrollLeft / maxScroll;
    if (stripPrev) stripPrev.disabled = stripTrack.scrollLeft <= 2;
    if (stripNext) stripNext.disabled = stripTrack.scrollLeft >= maxScroll - 2;
    if (stripThumb) {
      const thumbPct = Math.max(18, (stripTrack.clientWidth / stripTrack.scrollWidth) * 100);
      stripThumb.style.width = `${thumbPct}%`;
      const maxShift = (100 / thumbPct - 1) * 100;
      stripThumb.style.transform = `translateX(${(ratio * maxShift).toFixed(2)}%)`;
    }
  }

  function renderStrip(theme) {
    if (!stripTrack) return;
    teardownStripClip();
    state.stripTheme = theme;
    stripDarkBtn?.classList.toggle('active', theme === 'dark');
    stripDarkBtn?.setAttribute('aria-pressed', String(theme === 'dark'));
    stripLightBtn?.classList.toggle('active', theme === 'light');
    stripLightBtn?.setAttribute('aria-pressed', String(theme === 'light'));

    const cards = SCREEN_SETS[theme] || SCREEN_SETS.dark;
    stripTrack.innerHTML = cards.map((c) => `
      <figure class="shot-card" style="margin:0;" ${c.clip ? `data-clip="${c.clip}"` : ''}>
        <div class="shot-device">
          <div class="shot-media">
            <img src="${c.src}" alt="${c.title} in ${theme} mode" class="zoomable" loading="lazy" width="540" height="1200" />
            ${c.clip ? `
              <button class="shot-play-pill" type="button" aria-label="Play ${c.title} animation">
                <svg viewBox="0 0 24 24" fill="currentColor" width="10" height="10" aria-hidden="true" style="flex-shrink:0;"><path d="M7 4.5v15l12.5-7.5L7 4.5z"/></svg>
                <span>Play</span>
              </button>
            ` : ''}
          </div>
        </div>
        <figcaption class="shot-meta">
          <span class="kicker">${c.kicker} (${theme.toUpperCase()})</span>
          <h3>${c.title}</h3>
          <p>${c.desc}</p>
        </figcaption>
      </figure>
    `).join('');

    stripTrack.querySelectorAll('.zoomable').forEach((img) => {
      img.addEventListener('click', () => {
        const lb = document.getElementById('lightbox');
        const lbImg = document.getElementById('lightboxImg');
        if (!lb || !lbImg) return;
        lbImg.src = img.getAttribute('src');
        lbImg.alt = img.getAttribute('alt') || 'Enlarged screenshot';
        lb.classList.add('open');
        lb.setAttribute('aria-hidden', 'false');
      });
    });

    stripTrack.querySelectorAll('.shot-card[data-clip]').forEach((card) => {
      const btn = card.querySelector('.shot-play-pill');
      btn?.addEventListener('click', (e) => {
        e.stopPropagation();
        const clipId = card.dataset.clip;
        teardownStripClip();
        card.scrollIntoView({ behavior: 'smooth', inline: 'center', block: 'nearest' });

        const mediaWrap = card.querySelector('.shot-media');
        if (!mediaWrap) return;
        const stage = document.createElement('div');
        stage.className = 'clip-stage';
        stage.dataset.mode = 'oneshot';
        stage.innerHTML = `
          <img class="clip-poster" src="/assets/clips/${clipId}-${state.stripTheme}-poster.webp" width="540" height="1200" alt="${CLIP_MANIFEST[clipId].label}" />
          <video class="clip-video" data-slot="a" muted playsinline preload="none"></video>
          <video class="clip-video" data-slot="b" muted playsinline preload="none"></video>
          <button class="clip-replay-btn" type="button">Replay</button>
        `;
        mediaWrap.appendChild(stage);
        card.classList.add('is-playing-clip');

        const ctrl = createClipStage(stage, { mode: 'oneshot', initialClip: clipId });
        state.stripActiveCard = card;
        state.stripStageEl = stage;
        state.stripCtrl = ctrl;

        stage.querySelector('.clip-replay-btn')?.addEventListener('click', (ev) => {
          ev.stopPropagation();
          ctrl?.replay();
        });
        stage.addEventListener('click', (ev) => {
          if (ev.target.closest('button')) return;
          teardownStripClip();
        });
        ctrl?.loadClip(clipId, { startTime: 0, autoplay: true, theme: state.stripTheme, userInitiated: true });
      });
    });

    stripTrack.scrollLeft = 0;
    syncCarousel();
  }

  stripDarkBtn?.addEventListener('click', () => renderStrip('dark'));
  stripLightBtn?.addEventListener('click', () => renderStrip('light'));
  stripPrev?.addEventListener('click', () => stripTrack?.scrollBy({ left: -290, behavior: 'smooth' }));
  stripNext?.addEventListener('click', () => stripTrack?.scrollBy({ left: 290, behavior: 'smooth' }));
  stripTrack?.addEventListener('scroll', syncCarousel, { passive: true });
  window.addEventListener('resize', syncCarousel);

  // Desktop drag on strip
  if (stripTrack) {
    let isDown = false;
    let startX = 0;
    let scrollStart = 0;
    let moved = false;
    stripTrack.addEventListener('pointerdown', (e) => {
      if (e.pointerType !== 'mouse' || e.target.closest('button')) return;
      isDown = true;
      moved = false;
      startX = e.pageX;
      scrollStart = stripTrack.scrollLeft;
      stripTrack.classList.add('dragging');
    });
    window.addEventListener('pointermove', (e) => {
      if (!isDown) return;
      const walk = e.pageX - startX;
      if (Math.abs(walk) > 4) moved = true;
      stripTrack.scrollLeft = scrollStart - walk;
    });
    window.addEventListener('pointerup', () => {
      if (!isDown) return;
      isDown = false;
      stripTrack.classList.remove('dragging');
    });
    stripTrack.addEventListener('click', (e) => {
      if (moved) {
        e.preventDefault();
        e.stopPropagation();
        moved = false;
      }
    }, true);
  }

  // Sync strip automatically when the global site theme toggles
  document.addEventListener('cryptox:themechange', (e) => {
    const nextTheme = e.detail?.theme || currentTheme();
    renderStrip(nextTheme);
  });

  /* ---------------- 4. SHARED rAF SCROLL LOOP ---------------- */
  function updateOnScroll() {
    state.rafPending = false;

    if (state.isDesktop && state.toolkitVisible && runway && sticky) {
      const rect = runway.getBoundingClientRect();
      const travel = Math.max(1, runway.offsetHeight - sticky.offsetHeight);
      const progress = Math.min(1, Math.max(0, (headerOffset() - rect.top) / travel));
      const scaled = progress * MODULE_CLIPS.length;
      const idx = Math.min(MODULE_CLIPS.length - 1, Math.floor(scaled));
      const seg = idx === MODULE_CLIPS.length - 1 && progress >= 1 ? 1 : Math.min(1, Math.max(0, scaled - idx));
      applyDesktopToolkit(idx, seg, false);
    }

    if (state.splitVisible && !state.manualSplitLocked && !state.reduced && splitSection) {
      const rect = splitSection.getBoundingClientRect();
      const vh = window.innerHeight;
      const p = Math.min(1, Math.max(0, (vh * 0.8 - rect.top) / (vh * 0.65)));
      setSplitPercent(78 - p * 56);
    }
  }

  function requestTick() {
    if (state.rafPending) return;
    state.rafPending = true;
    requestAnimationFrame(updateOnScroll);
  }

  if ('IntersectionObserver' in window) {
    const io = new IntersectionObserver((entries) => {
      for (const entry of entries) {
        if (entry.target === runway) {
          state.toolkitVisible = entry.isIntersecting;
          if (!entry.isIntersecting) {
            clearTimeout(state.debounceId);
            toolkitStage?.pause(false);
          } else if (state.isDesktop) {
            requestTick();
          }
        }
        if (entry.target === splitSection) {
          state.splitVisible = entry.isIntersecting;
          if (!entry.isIntersecting) {
            state.manualSplitLocked = false;
          } else {
            requestTick();
          }
        }
      }
    }, { rootMargin: '120px 0px' });

    if (runway) io.observe(runway);
    if (splitSection) io.observe(splitSection);
  }

  window.addEventListener('scroll', requestTick, { passive: true });
  window.addEventListener('resize', requestTick, { passive: true });
  mqDesktop.addEventListener('change', (e) => {
    state.isDesktop = e.matches;
    if (state.isDesktop) {
      closeMobileAccordion();
      state.committedClip = null;
      requestTick();
    } else {
      clearTimeout(state.debounceId);
      toolkitStage?.pause(true);
    }
  });
  mqReduced.addEventListener('change', (e) => { state.reduced = e.matches; });

  // Initial state
  setSplitPercent(50);
  renderStrip(currentTheme());
  if (state.isDesktop) {
    applyDesktopToolkit(0, 0.08, false);
  }
  requestTick();
}
