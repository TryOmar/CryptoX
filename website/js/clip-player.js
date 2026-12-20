/**
 * CryptoX Double-Buffered Interactive Clip Player
 * Zero dependencies. Enforces single active decoder, instant theme swap
 * preserving timestamp, exact chapter stepping, and reduced-motion safety.
 */

export const CLIP_MANIFEST = {
  'clip-home-nav': { label: 'Home Hub Navigation', duration: 3.5 },
  'clip-cipher-otp': { label: 'One-Time Pad (mod 26)', duration: 4.5 },
  'clip-stego-flow': {
    label: 'LSB with DES Steganography',
    duration: 12.0,
    chapters: [0, 3.0, 6.0, 9.0, 12.0],
    chapterLabels: ['01 Pick Photo', '02 Hide with DES', '03 Verify 83.98 dB', '04 Extract Secret'],
  },
  'clip-password-gen': { label: 'SecureRandom Password Gen', duration: 3.5 },
  'clip-trivia-quiz': { label: 'Facts & MCQ Quiz', duration: 4.0 },
};

export const HERO_SEQUENCE = [
  'clip-home-nav',
  'clip-cipher-otp',
  'clip-stego-flow',
  'clip-password-gen',
];

const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
const supportsVp9 = (() => {
  const probe = document.createElement('video');
  return probe.canPlayType('video/webm; codecs="vp9"') !== '';
})();
const EXT = supportsVp9 ? 'webm' : 'mp4';

const registry = new Set();

function getTheme() {
  return document.documentElement.dataset.theme === 'light' ? 'light' : 'dark';
}

const CLIP_VERSION = '3';

function clipUrl(clipId, theme = getTheme()) {
  const ver = clipId === 'clip-stego-flow' ? `?v=${CLIP_VERSION}` : '';
  return `/assets/clips/${clipId}-${theme}.${EXT}${ver}`;
}

function posterUrl(clipId, theme = getTheme()) {
  return `/assets/clips/${clipId}-${theme}-poster.webp`;
}

export function createClipStage(rootEl, options = {}) {
  if (!rootEl) return null;

  const poster = rootEl.querySelector('.clip-poster');
  const slotA = rootEl.querySelector('[data-slot="a"]');
  const slotB = rootEl.querySelector('[data-slot="b"]');
  if (!poster || !slotA || !slotB) return null;

  const mode = options.mode || rootEl.dataset.mode || 'oneshot';
  const sequence = options.sequence || HERO_SEQUENCE;

  let activeSlot = slotA;
  let standbySlot = slotB;
  let currentClipId = options.initialClip || sequence[0];
  let seqIdx = Math.max(0, sequence.indexOf(currentClipId));
  let isPlaying = false;
  let chapterEnd = null;
  let chapterIdx = 0;
  let rafId = null;
  let reqToken = 0;
  let wantsAutoResume = mode === 'sequence' && !reducedMotion;

  const emit = (name, detail) => {
    rootEl.dispatchEvent(new CustomEvent(name, { bubbles: true, detail }));
  };

  function pauseOthers() {
    for (const ctrl of registry) {
      if (ctrl !== api) ctrl.pause(false);
    }
  }

  function stopRaf() {
    if (rafId !== null) {
      cancelAnimationFrame(rafId);
      rafId = null;
    }
  }

  function startRaf() {
    stopRaf();
    const tick = () => {
      if (!isPlaying) return;
      const vid = activeSlot;
      const dur = vid.duration || CLIP_MANIFEST[currentClipId]?.duration || 1;
      emit('cryptox:timeupdate', {
        clipId: currentClipId,
        currentTime: vid.currentTime,
        duration: dur,
        progress: Math.min(1, Math.max(0, vid.currentTime / dur)),
        seqIdx,
        chapterIdx,
      });

      if (chapterEnd !== null && vid.currentTime >= chapterEnd - 0.04) {
        vid.pause();
        vid.currentTime = Math.max(0, chapterEnd - 0.04);
        isPlaying = false;
        stopRaf();
        rootEl.classList.remove('is-playing');
        emit('cryptox:chapterend', { clipId: currentClipId, chapterIdx });
        return;
      }
      rafId = requestAnimationFrame(tick);
    };
    rafId = requestAnimationFrame(tick);
  }

  function bindEnded(vid) {
    vid.onended = () => {
      if (vid !== activeSlot || !isPlaying) return;
      stopRaf();
      isPlaying = false;
      rootEl.classList.remove('is-playing');
      if (mode === 'sequence') {
        seqIdx = (seqIdx + 1) % sequence.length;
        api.loadClip(sequence[seqIdx], { startTime: 0, autoplay: true });
      } else {
        rootEl.classList.add('is-ended');
        emit('cryptox:clipend', { clipId: currentClipId });
      }
    };
  }

  function setPoster(clipId, theme = getTheme()) {
    poster.src = posterUrl(clipId, theme);
    poster.alt = CLIP_MANIFEST[clipId]?.label || 'CryptoX app preview';
  }

  const api = {
    el: rootEl,
    get clipId() { return currentClipId; },
    get chapterIdx() { return chapterIdx; },
    get isPlaying() { return isPlaying; },

    setPoster(clipId, theme = getTheme()) {
      ++reqToken;
      currentClipId = clipId;
      chapterEnd = null;
      chapterIdx = 0;
      rootEl.classList.remove('is-ended');
      setPoster(clipId, theme);
      activeSlot.classList.remove('is-active');
      standbySlot.classList.remove('is-active');
      activeSlot.pause();
      standbySlot.pause();
      isPlaying = false;
      stopRaf();
      rootEl.classList.remove('is-playing');
    },

    loadClip(clipId, opts = {}) {
      const {
        startTime = 0,
        endTime = null,
        autoplay = true,
        theme = getTheme(),
        chapter = 0,
        forcePosterOnly = false,
      } = opts;

      const myToken = ++reqToken;
      currentClipId = clipId;
      chapterIdx = chapter;
      chapterEnd = endTime;
      const sIdx = sequence.indexOf(clipId);
      if (sIdx >= 0) seqIdx = sIdx;

      rootEl.classList.remove('is-ended');
      setPoster(clipId, theme);

      if (forcePosterOnly || (reducedMotion && opts.userInitiated !== true)) {
        activeSlot.classList.remove('is-active');
        standbySlot.classList.remove('is-active');
        activeSlot.pause();
        standbySlot.pause();
        isPlaying = false;
        stopRaf();
        rootEl.classList.remove('is-playing');
        emit('cryptox:clipchange', { clipId, seqIdx, chapterIdx, playing: false });
        return;
      }

      if (autoplay) pauseOthers();

      const nextVid = standbySlot;
      const prevVid = activeSlot;
      const nextUrl = clipUrl(clipId, theme);

      const finishSwap = () => {
        if (myToken !== reqToken) return;
        const doShow = () => {
          if (myToken !== reqToken) return;
          activeSlot = nextVid;
          standbySlot = prevVid;
          bindEnded(activeSlot);
          activeSlot.classList.add('is-active');
          prevVid.classList.remove('is-active');
          prevVid.pause();
          if (autoplay) {
            const playPromise = activeSlot.play();
            if (playPromise && typeof playPromise.catch === 'function') {
              playPromise.catch(() => {
                isPlaying = false;
                rootEl.classList.remove('is-playing');
              });
            }
            isPlaying = true;
            rootEl.classList.add('is-playing');
            startRaf();
          } else {
            activeSlot.pause();
            isPlaying = false;
            rootEl.classList.remove('is-playing');
          }
          emit('cryptox:clipchange', { clipId, seqIdx, chapterIdx, playing: isPlaying });
        };

        if (startTime > 0 && Math.abs(nextVid.currentTime - startTime) > 0.08) {
          let settled = false;
          const settle = () => {
            if (settled) return;
            settled = true;
            nextVid.removeEventListener('seeked', settle);
            clearTimeout(timer);
            doShow();
          };
          const timer = setTimeout(settle, 1200);
          nextVid.addEventListener('seeked', settle, { once: true });
          try {
            const safeDur = Number.isFinite(nextVid.duration) && nextVid.duration > 0
              ? nextVid.duration
              : (CLIP_MANIFEST[clipId]?.duration || 12);
            nextVid.currentTime = Math.min(startTime, Math.max(0, safeDur - 0.05));
          } catch (_) {
            settle();
          }
        } else {
          doShow();
        }
      };

      const alreadyLoaded = nextVid.getAttribute('data-src') === nextUrl && nextVid.readyState >= 2;
      const activeSameClip = prevVid.getAttribute('data-src') === nextUrl && prevVid.readyState >= 2;

      if (activeSameClip && !opts.forceSwap) {
        try {
          const safeDur = Number.isFinite(prevVid.duration) && prevVid.duration > 0
            ? prevVid.duration
            : (CLIP_MANIFEST[clipId]?.duration || 12);
          prevVid.currentTime = Math.min(Math.max(0, startTime), Math.max(0, safeDur - 0.05));
        } catch (_) {}
        if (autoplay) {
          prevVid.play().catch(() => {});
          isPlaying = true;
          rootEl.classList.add('is-playing');
          startRaf();
        } else {
          prevVid.pause();
          isPlaying = false;
          rootEl.classList.remove('is-playing');
        }
        emit('cryptox:clipchange', { clipId, seqIdx, chapterIdx, playing: isPlaying });
        return;
      }

      if (alreadyLoaded) {
        finishSwap();
        return;
      }

      nextVid.setAttribute('data-src', nextUrl);
      nextVid.src = nextUrl;
      nextVid.addEventListener('loadeddata', finishSwap, { once: true });
      nextVid.load();
    },

    playChapter(clipId, idx) {
      const meta = CLIP_MANIFEST[clipId];
      if (!meta || !meta.chapters) {
        this.loadClip(clipId, { startTime: 0, autoplay: true, userInitiated: true });
        return;
      }
      const clamped = Math.max(0, Math.min(meta.chapters.length - 2, idx));
      this.loadClip(clipId, {
        startTime: meta.chapters[clamped],
        endTime: meta.chapters[clamped + 1],
        autoplay: true,
        chapter: clamped,
        userInitiated: true,
      });
    },

    replay() {
      if (CLIP_MANIFEST[currentClipId]?.chapters && chapterEnd !== null) {
        this.playChapter(currentClipId, chapterIdx);
      } else {
        this.loadClip(currentClipId, { startTime: 0, autoplay: true, userInitiated: true });
      }
    },

    togglePlay() {
      if (isPlaying) {
        this.pause(true);
      } else {
        if (!activeSlot.getAttribute('data-src')) {
          this.loadClip(currentClipId, { startTime: 0, autoplay: true, userInitiated: true });
          return;
        }
        pauseOthers();
        if (rootEl.classList.contains('is-ended')) {
          activeSlot.currentTime = 0;
          rootEl.classList.remove('is-ended');
        }
        activeSlot.play().catch(() => {});
        isPlaying = true;
        wantsAutoResume = mode === 'sequence';
        rootEl.classList.add('is-playing');
        startRaf();
      }
      emit('cryptox:playstate', { clipId: currentClipId, playing: isPlaying });
    },

    pause(clearAutoResume = true) {
      stopRaf();
      activeSlot.pause();
      isPlaying = false;
      if (clearAutoResume) wantsAutoResume = false;
      rootEl.classList.remove('is-playing');
    },

    teardown() {
      this.pause(true);
      [slotA, slotB].forEach((v) => {
        v.classList.remove('is-active');
        v.pause();
        v.removeAttribute('src');
        v.removeAttribute('data-src');
        v.load();
      });
      registry.delete(api);
    },

    syncTheme(theme) {
      const wasPlaying = isPlaying;
      const curTime = activeSlot.currentTime || 0;
      const hasLoaded = Boolean(activeSlot.getAttribute('data-src'));
      setPoster(currentClipId, theme);
      if (!hasLoaded) return;
      this.loadClip(currentClipId, {
        startTime: curTime,
        endTime: chapterEnd,
        autoplay: wasPlaying,
        theme,
        chapter: chapterIdx,
        forceSwap: true,
        userInitiated: wasPlaying,
      });
    },
  };

  registry.add(api);

  // Viewport guard: pause offscreen decoders
  if ('IntersectionObserver' in window) {
    const io = new IntersectionObserver(
      (entries) => {
        for (const entry of entries) {
          if (!entry.isIntersecting) {
            if (isPlaying) {
              api.pause(false);
            }
          } else if (wantsAutoResume && !isPlaying && activeSlot.getAttribute('data-src')) {
            pauseOthers();
            activeSlot.play().catch(() => {});
            isPlaying = true;
            rootEl.classList.add('is-playing');
            startRaf();
          }
        }
      },
      { threshold: 0.25 }
    );
    io.observe(rootEl);
  }

  return api;
}

// Broadcast live theme swaps to all mounted clip stages
document.addEventListener('cryptox:themechange', (e) => {
  const nextTheme = e.detail?.theme || getTheme();
  for (const ctrl of registry) {
    ctrl.syncTheme(nextTheme);
  }
});
