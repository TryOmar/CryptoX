import { copyWithFeedback, scrambleText, spinRefresh } from '../motion.js';

const UPPER = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ';
const LOWER = 'abcdefghijklmnopqrstuvwxyz';
const NUMS = '0123456789';
const SYMS = '!@#$%^&*()_+-=[]{}|;:,.<>?';

function randomIndex(max) {
  const arr = new Uint32Array(1);
  const limit = Math.floor(0x100000000 / max) * max;
  let val;
  do {
    crypto.getRandomValues(arr);
    val = arr[0];
  } while (val >= limit);
  return val % max;
}

export function initPasswordDemo() {
  const slider = document.getElementById('pwLength');
  const lenVal = document.getElementById('pwLengthVal');
  const cbU = document.getElementById('pwUpper');
  const cbL = document.getElementById('pwLower');
  const cbN = document.getElementById('pwNums');
  const cbS = document.getElementById('pwSyms');
  const outEl = document.getElementById('pwOutput');
  const genBtn = document.getElementById('pwGenBtn');
  const copyBtn = document.getElementById('pwCopyBtn');
  const entropyEl = document.getElementById('pwEntropy');
  const strengthEl = document.getElementById('pwStrength');
  const segs = Array.from(document.querySelectorAll('.entropy-seg'));
  const presets = Array.from(document.querySelectorAll('.preset-chip'));

  if (!slider || !outEl) return;

  function syncPresets(len) {
    presets.forEach((p) => p.classList.toggle('active', Number(p.dataset.len) === len));
  }

  function updateMeter(bars, cls) {
    segs.forEach((s, i) => {
      s.className = 'entropy-seg';
      if (i < bars) s.classList.add(cls);
    });
  }

  function generate(animate = true) {
    const length = Number(slider.value) || 24;
    lenVal.textContent = `${length} characters`;
    syncPresets(length);

    const groups = [];
    if (cbU.checked) groups.push(UPPER);
    if (cbL.checked) groups.push(LOWER);
    if (cbN.checked) groups.push(NUMS);
    if (cbS.checked) groups.push(SYMS);

    if (groups.length === 0) {
      outEl.textContent = 'Select at least one character type';
      entropyEl.textContent = '0 bits';
      strengthEl.textContent = 'None';
      strengthEl.className = 'status-fail';
      updateMeter(0, '');
      return;
    }

    const pool = groups.join('');
    const chars = [];
    for (const g of groups) {
      if (chars.length < length) chars.push(g[randomIndex(g.length)]);
    }
    while (chars.length < length) {
      chars.push(pool[randomIndex(pool.length)]);
    }
    for (let i = chars.length - 1; i > 0; i--) {
      const j = randomIndex(i + 1);
      [chars[i], chars[j]] = [chars[j], chars[i]];
    }
    const finalPw = chars.join('');
    if (animate) {
      scrambleText(outEl, finalPw, 180);
    } else {
      outEl.textContent = finalPw;
    }

    const entropy = length * Math.log2(pool.length);
    const crackEl = document.getElementById('pwCrackTime');
    if (crackEl) {
      // Offline GPU rate assumption: 100 billion guesses/sec
      const sec = Math.pow(2, entropy) / 1e11;
      let txt = 'Instantly';
      if (sec >= 3.15e16) txt = 'Millions of centuries';
      else if (sec >= 3.15e13) txt = `${Math.round(sec / 3.15e13)} thousand centuries`;
      else if (sec >= 3.15e7) txt = `${Math.round(sec / 3.15e7).toLocaleString()} years`;
      else if (sec >= 86400) txt = `${Math.round(sec / 86400)} days`;
      else if (sec >= 3600) txt = `${Math.round(sec / 3600)} hours`;
      else if (sec >= 60) txt = `${Math.round(sec / 60)} minutes`;
      else if (sec >= 1) txt = `${Math.round(sec)} seconds`;
      crackEl.textContent = `Est. crack time: ${txt}`;
    }
    entropyEl.textContent = `${entropy.toFixed(0)} bits`;
    if (entropy >= 80) {
      strengthEl.textContent = 'Very Strong';
      strengthEl.className = 'status-pass';
      updateMeter(4, 'filled-strong');
    } else if (entropy >= 60) {
      strengthEl.textContent = 'Strong';
      strengthEl.className = 'status-pass';
      updateMeter(3, 'filled-strong');
    } else if (entropy >= 40) {
      strengthEl.textContent = 'Moderate';
      strengthEl.className = '';
      updateMeter(2, 'filled-mod');
    } else {
      strengthEl.textContent = 'Weak';
      strengthEl.className = 'status-fail';
      updateMeter(1, 'filled-weak');
    }
  }

  presets.forEach((p) => {
    p.addEventListener('click', () => {
      slider.value = p.dataset.len;
      spinRefresh(genBtn);
      generate(true);
    });
  });
  [slider, cbU, cbL, cbN, cbS].forEach((el) => el?.addEventListener('input', () => generate(true)));
  genBtn?.addEventListener('click', () => {
    spinRefresh(genBtn);
    generate(true);
  });
  copyBtn?.addEventListener('click', () => copyWithFeedback(outEl.dataset.finalText || outEl.textContent, copyBtn));
  generate(false);
}
