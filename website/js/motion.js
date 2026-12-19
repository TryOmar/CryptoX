const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
const ALPHABET = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789';

export function copyWithFeedback(text, btn) {
  if (!text) return;
  navigator.clipboard?.writeText(text).then(() => {
    const use = btn.querySelector('use');
    const label = btn.querySelector('.copy-label');
    const prevUse = use ? use.getAttribute('href') : null;
    const prevLabel = label ? label.textContent : null;
    if (use) use.setAttribute('href', '/assets/icons.svg#ic-check');
    if (label) label.textContent = 'Copied';
    setTimeout(() => {
      if (use && prevUse) use.setAttribute('href', prevUse);
      if (label && prevLabel) label.textContent = prevLabel;
    }, 1500);
  }).catch(() => {});
}

function scrambleText(el, duration = 280) {
  if (reducedMotion) return;
  const target = el.dataset.finalText || el.textContent;
  el.dataset.finalText = target;
  el.setAttribute('aria-label', target);
  const start = performance.now();
  const stepMs = 30;
  let lastStep = 0;

  function tick(now) {
    const elapsed = now - start;
    if (elapsed >= duration) {
      el.textContent = target;
      return;
    }
    if (now - lastStep >= stepMs) {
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

function syncHeroForTheme(theme) {
  const heroImg = document.getElementById('heroStageImg');
  const heroCap = document.getElementById('heroStageCap');
  if (!heroImg) return;
  if (theme === 'dark') {
    heroImg.src = '/assets/screen-5.webp';
    heroImg.alt = 'CryptoX Password Generator in OLED Dark mode';
    if (heroCap) heroCap.textContent = 'OLED Dark Mode: Password Generator (24 chars)';
  } else {
    heroImg.src = '/assets/screen-2.webp';
    heroImg.alt = 'CryptoX LSB Steganography in Light mode';
    if (heroCap) heroCap.textContent = 'Light Mode: LSB Steganography (PSNR 50.97 dB)';
  }
}

export function initThemeToggle() {
  const btn = document.getElementById('themeToggle');
  const applyThemeIcon = (theme) => {
    if (!btn) return;
    btn.setAttribute('aria-pressed', theme === 'dark' ? 'true' : 'false');
    btn.setAttribute('aria-label', theme === 'dark' ? 'Switch to light mode' : 'Switch to dark mode');
    const use = btn.querySelector('use');
    if (use) use.setAttribute('href', theme === 'dark' ? '/assets/icons.svg#ic-sun' : '/assets/icons.svg#ic-moon');
    syncHeroForTheme(theme);
  };

  applyThemeIcon(document.documentElement.dataset.theme || 'light');

  if (!btn) return;
  btn.addEventListener('click', (e) => {
    const next = document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark';
    const commit = () => {
      document.documentElement.dataset.theme = next;
      localStorage.setItem('cryptox-theme', next);
      applyThemeIcon(next);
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
          {
            clipPath: [
              `circle(0px at ${x}px ${y}px)`,
              `circle(${endRadius}px at ${x}px ${y}px)`
            ]
          },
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

  // Cipher-scramble kickers on load & hover
  document.querySelectorAll('[data-scramble]').forEach((el) => {
    scrambleText(el, 300);
    el.addEventListener('mouseenter', () => scrambleText(el, 160));
  });

  // Reading progress bar
  const onScroll = () => {
    const max = document.documentElement.scrollHeight - window.innerHeight;
    const pct = max > 0 ? Math.min(1, Math.max(0, window.scrollY / max)) : 0;
    document.documentElement.style.setProperty('--scroll-pct', pct.toFixed(4));
  };
  window.addEventListener('scroll', onScroll, { passive: true });
  onScroll();

  // Scroll reveals
  const reveals = document.querySelectorAll('.reveal');
  if (!reducedMotion && 'IntersectionObserver' in window) {
    const io = new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          entry.target.classList.add('in-view');
          io.unobserve(entry.target);
        }
      });
    }, { threshold: 0.02, rootMargin: '0px 0px 100px 0px' });
    reveals.forEach((el) => io.observe(el));
  } else {
    reveals.forEach((el) => el.classList.add('in-view'));
  }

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

  // Gallery prev/next
  const track = document.getElementById('galleryTrack');
  document.getElementById('galleryPrev')?.addEventListener('click', () => {
    track?.scrollBy({ left: -300, behavior: 'smooth' });
  });
  document.getElementById('galleryNext')?.addEventListener('click', () => {
    track?.scrollBy({ left: 300, behavior: 'smooth' });
  });

  // Mobile drawer
  const drawer = document.getElementById('mobileDrawer');
  document.getElementById('menuOpen')?.addEventListener('click', () => drawer?.classList.add('open'));
  document.getElementById('menuClose')?.addEventListener('click', () => drawer?.classList.remove('open'));
  drawer?.querySelectorAll('a').forEach((a) => a.addEventListener('click', () => drawer.classList.remove('open')));

  // Lightbox
  const lightbox = document.getElementById('lightbox');
  const lightboxImg = document.getElementById('lightboxImg');
  document.querySelectorAll('.zoomable').forEach((img) => {
    img.addEventListener('click', () => {
      if (!lightbox || !lightboxImg) return;
      lightboxImg.src = img.getAttribute('src');
      lightboxImg.alt = img.getAttribute('alt') || 'Enlarged screenshot';
      lightbox.classList.add('open');
      lightbox.setAttribute('aria-hidden', 'false');
    });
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
