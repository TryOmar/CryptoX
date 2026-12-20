import { CLIP_MANIFEST, HERO_SEQUENCE, createClipStage } from '/js/clip-player.js';

const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
const ALPHABET = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!@#$%&*';

export function spinRefresh(btn) {
  const svg = btn?.querySelector('svg');
  if (!svg || reducedMotion) return;
  svg.classList.remove('spin-once');
  void svg.offsetWidth;
  svg.classList.add('spin-once');
}

export function copyWithFeedback(text, btn) {
  if (!text) return;
  navigator.clipboard?.writeText(text).then(() => {
    const use = btn.querySelector('use');
    const label = btn.querySelector('.copy-label');
    const prevUse = use ? use.getAttribute('href') : null;
    const prevLabel = label ? label.textContent : null;
    btn.classList.remove('btn-pulse');
    void btn.offsetWidth;
    btn.classList.add('btn-pulse');
    if (use) use.setAttribute('href', '/assets/icons.svg#ic-check');
    if (label) label.textContent = 'Copied';
    setTimeout(() => {
      if (use && prevUse) use.setAttribute('href', prevUse);
      if (label && prevLabel) label.textContent = prevLabel;
    }, 1500);
  }).catch(() => {});
}

export function scrambleText(el, targetText, duration = 260) {
  const target = targetText !== undefined ? targetText : (el.dataset.finalText || el.textContent);
  el.dataset.finalText = target;
  if (reducedMotion) {
    el.textContent = target;
    return;
  }
  el.setAttribute('aria-label', target);
  const start = performance.now();
  let lastStep = 0;

  function tick(now) {
    const elapsed = now - start;
    if (elapsed >= duration) {
      el.textContent = target;
      return;
    }
    if (now - lastStep >= 28) {
      lastStep = now;
      const resolved = Math.floor((elapsed / duration) * target.length);
      let out = '';
      for (let i = 0; i < target.length; i++) {
        const ch = target[i];
        if (i < resolved || ch === ' ' || ch === '/' || ch === '.') {
          out += ch;
        } else {
          out += ALPHABET[Math.floor(Math.random() * ALPHABET.length)];
        }
      }
      el.textContent = out;
    }
    requestAnimationFrame(tick);
  }
  requestAnimationFrame(tick);
}

function openLightbox(src, alt) {
  const lightbox = document.getElementById('lightbox');
  const lightboxImg = document.getElementById('lightboxImg');
  if (!lightbox || !lightboxImg) return;
  lightboxImg.src = src;
  lightboxImg.alt = alt || 'Enlarged screenshot';
  lightbox.classList.add('open');
  lightbox.setAttribute('aria-hidden', 'false');
}

export function initThemeToggle() {
  const btn = document.getElementById('themeToggle');
  const applyTheme = (theme, emitChange = false) => {
    if (btn) {
      btn.setAttribute('aria-pressed', theme === 'dark' ? 'true' : 'false');
      btn.setAttribute('aria-label', theme === 'dark' ? 'Switch to light mode' : 'Switch to dark mode');
      const use = btn.querySelector('use');
      if (use) use.setAttribute('href', theme === 'dark' ? '/assets/icons.svg#ic-sun' : '/assets/icons.svg#ic-moon');
    }
    if (emitChange) {
      document.dispatchEvent(new CustomEvent('cryptox:themechange', { detail: { theme } }));
    }
  };

  applyTheme(document.documentElement.dataset.theme || 'dark', false);

  if (!btn) return;
  btn.addEventListener('click', (e) => {
    const next = document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark';
    const commit = () => {
      document.documentElement.dataset.theme = next;
      localStorage.setItem('cryptox-theme', next);
      applyTheme(next, true);
    };

    if (!reducedMotion && document.startViewTransition) {
      const rect = btn.getBoundingClientRect();
      const x = e.clientX || rect.left + rect.width / 2;
      const y = e.clientY || rect.top + rect.height / 2;
      const endRadius = Math.hypot(
        Math.max(x, window.innerWidth - x),
        Math.max(y, window.innerHeight - y)
      );
      const transition = document.startViewTransition(commit);
      transition.ready.then(() => {
        document.documentElement.animate(
          { clipPath: [`circle(0px at ${x}px ${y}px)`, `circle(${endRadius}px at ${x}px ${y}px)`] },
          { duration: 320, easing: 'cubic-bezier(0.22, 1, 0.36, 1)', pseudoElement: '::view-transition-new(root)' }
        );
      }).catch(() => {});
    } else {
      commit();
    }
  });
}

function initHeroInteractiveStage() {
  const stageEl = document.getElementById('heroClipStage');
  const dotsWrap = document.getElementById('heroDots');
  const capEl = document.getElementById('heroStageCap');
  const playToggle = document.getElementById('heroPlayToggle');
  const calloutBtns = Array.from(document.querySelectorAll('.callout-tag[data-jump-clip]'));
  if (!stageEl) return;

  const ctrl = createClipStage(stageEl, {
    mode: 'sequence',
    sequence: HERO_SEQUENCE,
    initialClip: HERO_SEQUENCE[0],
  });
  if (!ctrl) return;

  if (dotsWrap) {
    dotsWrap.innerHTML = HERO_SEQUENCE.map((id, i) => `
      <button class="stage-dot${i === 0 ? ' active' : ''}" type="button" aria-label="Show ${CLIP_MANIFEST[id].label}" aria-pressed="${i === 0 ? 'true' : 'false'}">
        <span class="stage-dot-fill"></span>
      </button>
    `).join('');
  }
  const dots = Array.from(dotsWrap?.querySelectorAll('.stage-dot') || []);
  const fills = dots.map((d) => d.querySelector('.stage-dot-fill'));

  const syncPlayBtn = (playing) => {
    if (playToggle) {
      playToggle.innerHTML = playing
        ? '<svg class="icon icon-sm" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><rect x="6" y="4.5" width="4.2" height="15" rx="1"/><rect x="13.8" y="4.5" width="4.2" height="15" rx="1"/></svg>'
        : '<svg class="icon icon-sm" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="M7 4.5v15l12.5-7.5L7 4.5z"/></svg>';
      playToggle.setAttribute('aria-label', playing ? 'Pause showcase' : 'Play showcase');
      playToggle.setAttribute('aria-pressed', playing ? 'true' : 'false');
    }
    stageEl.classList.toggle('show-paused', !playing);
  };

  const syncHeroMeta = (clipId, seqIdx, playing) => {
    dots.forEach((d, i) => {
      const active = i === seqIdx;
      d.classList.toggle('active', active);
      d.setAttribute('aria-pressed', active ? 'true' : 'false');
      if (!active && fills[i]) fills[i].style.transform = 'scaleX(0)';
    });
    calloutBtns.forEach((c) => {
      const match = c.dataset.jumpClip === clipId;
      c.classList.toggle('active', match);
      c.setAttribute('aria-pressed', match ? 'true' : 'false');
    });
    if (capEl) capEl.textContent = CLIP_MANIFEST[clipId]?.label || '';
    syncPlayBtn(playing);
  };

  stageEl.addEventListener('cryptox:clipchange', (e) => {
    syncHeroMeta(e.detail.clipId, e.detail.seqIdx, e.detail.playing);
  });
  stageEl.addEventListener('cryptox:playstate', (e) => {
    syncPlayBtn(e.detail.playing);
  });
  stageEl.addEventListener('cryptox:timeupdate', (e) => {
    const fill = fills[e.detail.seqIdx];
    if (fill) fill.style.transform = `scaleX(${e.detail.progress.toFixed(4)})`;
  });

  // Tap phone bezel to pause/play
  stageEl.addEventListener('click', (e) => {
    if (e.target.closest('button')) return;
    ctrl.togglePlay();
  });
  playToggle?.addEventListener('click', () => ctrl.togglePlay());

  dots.forEach((dot, i) => {
    dot.addEventListener('click', () => {
      ctrl.loadClip(HERO_SEQUENCE[i], { startTime: 0, autoplay: true, userInitiated: true });
    });
  });

  calloutBtns.forEach((btn) => {
    btn.addEventListener('click', () => {
      const clipId = btn.dataset.jumpClip;
      const startTime = Number(btn.dataset.jumpTime || '0');
      ctrl.loadClip(clipId, { startTime, autoplay: true, userInitiated: true });
    });
  });

  // Keep video off the LCP path: hydrate after idle
  const initialTheme = document.documentElement.dataset.theme === 'light' ? 'light' : 'dark';
  const poster = stageEl.querySelector('.clip-poster');
  if (poster) poster.src = `/assets/clips/${HERO_SEQUENCE[0]}-${initialTheme}-poster.webp`;
  syncHeroMeta(HERO_SEQUENCE[0], 0, false);

  if (!reducedMotion) {
    const boot = () => ctrl.loadClip(HERO_SEQUENCE[0], { startTime: 0, autoplay: true });
    if ('requestIdleCallback' in window) {
      window.requestIdleCallback(boot, { timeout: 1200 });
    } else {
      setTimeout(boot, 250);
    }
  }
}

export function initMotion() {
  document.body.classList.add('theme-ready');

  // Reading progress bar + subtle hero callout parallax
  const callouts = Array.from(document.querySelectorAll('.callout-tag'));
  const onScroll = () => {
    const y = window.scrollY;
    const max = document.documentElement.scrollHeight - window.innerHeight;
    const pct = max > 0 ? Math.min(1, Math.max(0, y / max)) : 0;
    document.documentElement.style.setProperty('--scroll-pct', pct.toFixed(4));
    if (!reducedMotion && callouts.length && y < 700) {
      callouts.forEach((c, idx) => {
        const dir = idx % 2 === 0 ? -1 : 1;
        c.style.transform = `translateY(${(y * 0.045 * dir).toFixed(1)}px)`;
      });
    }
  };
  window.addEventListener('scroll', onScroll, { passive: true });
  onScroll();

  // Scroll reveals + cipher-scramble section indices on entry
  const reveals = document.querySelectorAll('.reveal');
  if (!reducedMotion && 'IntersectionObserver' in window) {
    const io = new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          entry.target.classList.add('in-view');
          entry.target.querySelectorAll('[data-scramble]').forEach((el) => scrambleText(el, undefined, 280));
          io.unobserve(entry.target);
        }
      });
    }, { threshold: 0.02, rootMargin: '0px 0px 100px 0px' });
    reveals.forEach((el) => io.observe(el));
  } else {
    reveals.forEach((el) => el.classList.add('in-view'));
  }

  // Hover scramble on hero & section kickers
  document.querySelectorAll('[data-scramble]').forEach((el) => {
    el.addEventListener('mouseenter', () => scrambleText(el, undefined, 160));
  });
  const heroKicker = document.querySelector('.hero-copy [data-scramble]');
  if (heroKicker) scrambleText(heroKicker, undefined, 320);

  // Sliding lab tabs
  const tabs = Array.from(document.querySelectorAll('.lab-tab'));
  const panels = Array.from(document.querySelectorAll('.lab-panel'));
  const indicator = document.querySelector('.tab-indicator');

  function activateTab(idx) {
    tabs.forEach((t, i) => {
      t.classList.toggle('active', i === idx);
      t.setAttribute('aria-selected', i === idx ? 'true' : 'false');
    });
    panels.forEach((p, i) => p.classList.toggle('active', i === idx));
    if (indicator) {
      indicator.style.transform = `translateX(calc(${idx} * (100% + 4px)))`;
    }
  }
  tabs.forEach((t, i) => {
    t.addEventListener('click', () => activateTab(i));
    t.addEventListener('keydown', (e) => {
      if (e.key === 'ArrowRight') activateTab((i + 1) % tabs.length);
      if (e.key === 'ArrowLeft') activateTab((i - 1 + tabs.length) % tabs.length);
    });
  });

  // Mobile drawer
  const drawer = document.getElementById('mobileDrawer');
  document.getElementById('menuOpen')?.addEventListener('click', () => drawer?.classList.add('open'));
  document.getElementById('menuClose')?.addEventListener('click', () => drawer?.classList.remove('open'));
  drawer?.querySelectorAll('a').forEach((a) => a.addEventListener('click', () => drawer.classList.remove('open')));

  // Lightbox
  const lightbox = document.getElementById('lightbox');
  document.querySelectorAll('.zoomable').forEach((img) => {
    img.addEventListener('click', () => openLightbox(img.getAttribute('src'), img.getAttribute('alt')));
  });
  lightbox?.addEventListener('click', () => {
    lightbox.classList.remove('open');
    lightbox.setAttribute('aria-hidden', 'true');
  });
  document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') {
      lightbox?.classList.remove('open');
      drawer?.classList.remove('open');
    }
  });

  // Interactive Hero Clip Stage (Toolkit & Screens are owned by scroll-showcase.js)
  initHeroInteractiveStage();
}
