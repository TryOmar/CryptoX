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

// Theme-synced Hero auto-cycling raw edge-to-edge screens
const HERO_SETS = {
  dark: [
    { src: '/assets/screens/home-dark.webp', cap: 'OLED Dark: Home Hub (4 Core Modules)' },
    { src: '/assets/screens/sub-dark.webp', cap: 'OLED Dark: 8 Substitution Ciphers' },
    { src: '/assets/screens/password-dark.webp', cap: 'OLED Dark: Password Generator (27 chars)' },
    { src: '/assets/screens/facts-dark.webp', cap: 'OLED Dark: CryptoX Facts Deck' }
  ],
  light: [
    { src: '/assets/screens/home-light.webp', cap: 'Light Mode: Home Hub (4 Core Modules)' },
    { src: '/assets/screens/hill-light.webp', cap: 'Light Mode: Hill 2x2 Matrix Cipher' },
    { src: '/assets/screens/lsb-light.webp', cap: 'Light Mode: LSB with DES (PSNR 83.98 dB)' },
    { src: '/assets/screens/stego-menu-light.webp', cap: 'Light Mode: Steganography Modes' }
  ]
};

let heroIdx = 0;
let heroTimer = null;

function renderHeroStage(theme) {
  const screen = document.getElementById('heroScreen');
  const cap = document.getElementById('heroStageCap');
  const dotsWrap = document.getElementById('heroDots');
  if (!screen) return;

  const slides = HERO_SETS[theme] || HERO_SETS.dark;
  screen.innerHTML = slides
    .map((s, i) => `<img src="${s.src}" alt="${s.cap}" class="zoomable${i === heroIdx ? ' active' : ''}" ${i === 0 ? 'fetchpriority="high"' : 'loading="lazy"'} />`)
    .join('');

  if (dotsWrap) {
    dotsWrap.innerHTML = slides
      .map((_, i) => `<button class="stage-dot${i === heroIdx ? ' active' : ''}" type="button" aria-label="Show screen ${i + 1}"></button>`)
      .join('');
    Array.from(dotsWrap.querySelectorAll('.stage-dot')).forEach((dot, i) => {
      dot.addEventListener('click', () => {
        heroIdx = i;
        updateHeroSlide(theme);
        restartHeroCycle();
      });
    });
  }

  screen.querySelectorAll('.zoomable').forEach((img) => {
    img.addEventListener('click', () => openLightbox(img.src, img.alt));
  });
  if (cap) cap.textContent = slides[heroIdx].cap;
}

function updateHeroSlide(theme) {
  const screen = document.getElementById('heroScreen');
  const cap = document.getElementById('heroStageCap');
  const dotsWrap = document.getElementById('heroDots');
  if (!screen) return;
  const slides = HERO_SETS[theme] || HERO_SETS.dark;
  screen.querySelectorAll('img').forEach((img, i) => img.classList.toggle('active', i === heroIdx));
  dotsWrap?.querySelectorAll('.stage-dot').forEach((dot, i) => dot.classList.toggle('active', i === heroIdx));
  if (cap) cap.textContent = slides[heroIdx].cap;
}

function restartHeroCycle() {
  if (heroTimer) clearInterval(heroTimer);
  if (reducedMotion || !document.getElementById('heroScreen')) return;
  heroTimer = setInterval(() => {
    const theme = document.documentElement.dataset.theme || 'dark';
    heroIdx = (heroIdx + 1) % HERO_SETS[theme].length;
    updateHeroSlide(theme);
  }, 3600);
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
  const applyTheme = (theme) => {
    if (btn) {
      btn.setAttribute('aria-pressed', theme === 'dark' ? 'true' : 'false');
      btn.setAttribute('aria-label', theme === 'dark' ? 'Switch to light mode' : 'Switch to dark mode');
      const use = btn.querySelector('use');
      if (use) use.setAttribute('href', theme === 'dark' ? '/assets/icons.svg#ic-sun' : '/assets/icons.svg#ic-moon');
    }
    heroIdx = 0;
    renderHeroStage(theme);
    restartHeroCycle();
  };

  applyTheme(document.documentElement.dataset.theme || 'dark');

  if (!btn) return;
  btn.addEventListener('click', (e) => {
    const next = document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark';
    const commit = () => {
      document.documentElement.dataset.theme = next;
      localStorage.setItem('cryptox-theme', next);
      applyTheme(next);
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

  // Screens Carousel: Custom Progress Thumb + Disabled Arrows + Desktop Drag
  const track = document.getElementById('galleryTrack');
  const prevBtn = document.getElementById('galleryPrev');
  const nextBtn = document.getElementById('galleryNext');
  const thumb = document.getElementById('carouselThumb');

  function syncCarousel() {
    if (!track) return;
    const maxScroll = Math.max(1, track.scrollWidth - track.clientWidth);
    const ratio = track.scrollLeft / maxScroll;
    if (prevBtn) prevBtn.disabled = track.scrollLeft <= 2;
    if (nextBtn) nextBtn.disabled = track.scrollLeft >= maxScroll - 2;
    if (thumb) {
      const thumbPct = Math.max(18, (track.clientWidth / track.scrollWidth) * 100);
      thumb.style.width = `${thumbPct}%`;
      const maxShift = (100 / thumbPct - 1) * 100;
      thumb.style.transform = `translateX(${(ratio * maxShift).toFixed(2)}%)`;
    }
  }

  prevBtn?.addEventListener('click', () => track?.scrollBy({ left: -290, behavior: 'smooth' }));
  nextBtn?.addEventListener('click', () => track?.scrollBy({ left: 290, behavior: 'smooth' }));
  track?.addEventListener('scroll', syncCarousel, { passive: true });
  window.addEventListener('resize', syncCarousel);
  syncCarousel();

  // Desktop click-and-drag scroll on carousel
  if (track) {
    let isDown = false;
    let startX = 0;
    let scrollStart = 0;
    let moved = false;
    track.addEventListener('pointerdown', (e) => {
      if (e.pointerType !== 'mouse') return;
      isDown = true;
      moved = false;
      startX = e.pageX;
      scrollStart = track.scrollLeft;
      track.classList.add('dragging');
    });
    window.addEventListener('pointermove', (e) => {
      if (!isDown) return;
      const walk = e.pageX - startX;
      if (Math.abs(walk) > 4) moved = true;
      track.scrollLeft = scrollStart - walk;
    });
    window.addEventListener('pointerup', () => {
      if (!isDown) return;
      isDown = false;
      track.classList.remove('dragging');
    });
    track.addEventListener('click', (e) => {
      if (moved) {
        e.preventDefault();
        e.stopPropagation();
        moved = false;
      }
    }, true);
  }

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
}
