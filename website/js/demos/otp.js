import { copyWithFeedback, spinRefresh } from '../motion.js';

const ALPHA = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ';

function lettersOnly(str) {
  return (str || '').toUpperCase().replace(/[^A-Z]/g, '');
}

function secureRandomInt(max) {
  const arr = new Uint32Array(1);
  const limit = Math.floor(0x100000000 / max) * max;
  let val;
  do {
    crypto.getRandomValues(arr);
    val = arr[0];
  } while (val >= limit);
  return val % max;
}

function generateOtpKey(len) {
  let out = '';
  for (let i = 0; i < len; i++) {
    out += ALPHA[secureRandomInt(26)];
  }
  return out;
}

function railFenceEncrypt(text, rails) {
  if (rails <= 1 || text.length === 0) return { out: text, grid: [text.split('')] };
  const grid = Array.from({ length: rails }, () => Array(text.length).fill(''));
  let r = 0;
  let dir = 1;
  for (let i = 0; i < text.length; i++) {
    grid[r][i] = text[i];
    if (r === 0) dir = 1;
    else if (r === rails - 1) dir = -1;
    r += dir;
  }
  const out = grid.map((row) => row.join('')).join('');
  return { out, grid };
}

function railFenceDecrypt(cipher, rails) {
  if (rails <= 1 || cipher.length === 0) return { out: cipher, grid: [cipher.split('')] };
  const len = cipher.length;
  const pattern = [];
  let r = 0;
  let dir = 1;
  for (let i = 0; i < len; i++) {
    pattern.push(r);
    if (r === 0) dir = 1;
    else if (r === rails - 1) dir = -1;
    r += dir;
  }
  const grid = Array.from({ length: rails }, () => Array(len).fill(''));
  let idx = 0;
  for (let row = 0; row < rails; row++) {
    for (let col = 0; col < len; col++) {
      if (pattern[col] === row && idx < len) {
        grid[row][col] = cipher[idx++];
      }
    }
  }
  let out = '';
  for (let col = 0; col < len; col++) {
    out += grid[pattern[col]][col];
  }
  return { out, grid };
}

export function initOtpDemo() {
  const modeCaesarBtn = document.getElementById('cipherModeCaesar');
  const modeRailBtn = document.getElementById('cipherModeRail');
  const modeOtpBtn = document.getElementById('cipherModeOtp');
  const opEncBtn = document.getElementById('cipherOpEnc');
  const opDecBtn = document.getElementById('cipherOpDec');
  const plainEl = document.getElementById('otpInput');
  const keyField = document.getElementById('otpKeyField');
  const keyEl = document.getElementById('otpKey');
  const shiftField = document.getElementById('caesarShiftField');
  const shiftEl = document.getElementById('caesarShift');
  const shiftVal = document.getElementById('caesarShiftVal');
  const railField = document.getElementById('railCountField');
  const railEl = document.getElementById('railCount');
  const railVal = document.getElementById('railCountVal');
  const genBtn = document.getElementById('otpGenKey');
  const outEl = document.getElementById('otpOutput');
  const visualEl = document.getElementById('cipherVisual');
  const copyBtn = document.getElementById('otpCopyBtn');
  const explainEl = document.getElementById('cipherExplain');

  if (!plainEl || !outEl || !visualEl) return;

  let mode = 'caesar';
  let op = 'enc';

  function renderCaesarVisual(clean, shift) {
    const activeChar = clean[0] || 'H';
    const activeIdx = activeChar.charCodeAt(0) - 65;
    const mappedIdx = op === 'enc' ? (activeIdx + shift) % 26 : (activeIdx - shift + 26) % 26;

    const topCells = ALPHA.split('').map((ch, i) => (
      `<span class="alpha-cell${i === activeIdx ? ' is-hi' : ''}">${ch}</span>`
    )).join('');

    const botCells = ALPHA.split('').map((_, i) => {
      const targetIdx = op === 'enc' ? (i + shift) % 26 : (i - shift + 26) % 26;
      return `<span class="alpha-cell${i === activeIdx ? ' is-hi-out' : ''}">${ALPHA[targetIdx]}</span>`;
    }).join('');

    visualEl.innerHTML =
      `<div class="alpha-wrap">` +
      `<div class="alpha-row"><span class="alpha-tag">${op === 'enc' ? 'IN' : 'OUT'}</span>${topCells}</div>` +
      `<div class="alpha-row"><span class="alpha-tag">${op === 'enc' ? 'OUT' : 'IN'}</span>${botCells}</div>` +
      `</div>`;

    if (explainEl) {
      explainEl.textContent = `Shift ${op === 'enc' ? '+' : '-'}${shift}: letter ${activeChar} moves to ${ALPHA[mappedIdx]}. Every letter slides the same number of spots around A-Z.`;
    }
  }

  function renderRailVisual(grid) {
    const cols = Math.min(grid[0]?.length || 0, 16);
    if (!cols) {
      visualEl.innerHTML = '<div class="visual-empty">Type a word above to see the zig-zag wave.</div>';
      return;
    }
    const rowsHtml = grid.map((row) => (
      `<div class="rail-row" style="grid-template-columns:repeat(${cols},minmax(22px,1fr));">` +
      row.slice(0, cols).map((ch) => (
        ch ? `<span class="rail-cell filled">${ch}</span>` : '<span class="rail-cell dot">.</span>'
      )).join('') +
      `</div>`
    )).join('');
    visualEl.innerHTML = `<div class="rail-grid">${rowsHtml}</div>`;
    if (explainEl) {
      explainEl.textContent = op === 'enc'
        ? 'Write your message diagonally down and up across the rails, then read each row left to right.'
        : 'The ciphertext refills each zig-zag row in order so you can read the original sentence along the wave.';
    }
  }

  function renderOtpVisual(clean, key, result) {
    const n = Math.min(clean.length, 8);
    if (!n) {
      visualEl.innerHTML = '<div class="visual-empty">Type letters A-Z above to see the live letter-by-letter mix.</div>';
      return;
    }
    const cols = Array.from({ length: n }, (_, i) => {
      const p = clean[i];
      const k = key[i];
      const c = result[i];
      return (
        `<div class="otp-col">` +
        `<span class="otp-top">${p}</span>` +
        `<span class="otp-op">${op === 'enc' ? '+' : '-'} ${k}</span>` +
        `<span class="otp-bot">${c}</span>` +
        `</div>`
      );
    }).join('');
    visualEl.innerHTML = `<div class="otp-strip">${cols}</div>`;
    if (explainEl) {
      explainEl.textContent = 'Each letter gets its own unique random shift from the key. Using a fresh key of the same length makes it unbreakable.';
    }
  }

  function render() {
    const clean = lettersOnly(plainEl.value);
    let result = '';

    if (mode === 'caesar') {
      const shift = Number(shiftEl?.value) || 0;
      if (shiftVal) shiftVal.textContent = `${shift} spots`;
      for (let i = 0; i < clean.length; i++) {
        const p = clean.charCodeAt(i) - 65;
        const c = op === 'enc' ? (p + shift) % 26 : (p - shift + 26) % 26;
        result += ALPHA[c];
      }
      renderCaesarVisual(clean, shift);
    } else if (mode === 'rail') {
      const rails = Number(railEl?.value) || 3;
      if (railVal) railVal.textContent = `${rails} rails`;
      const res = op === 'enc' ? railFenceEncrypt(clean, rails) : railFenceDecrypt(clean, rails);
      result = res.out;
      renderRailVisual(res.grid);
    } else {
      let key = lettersOnly(keyEl?.value || '');
      if (key.length < clean.length) {
        key = key + generateOtpKey(clean.length - key.length);
        if (keyEl) keyEl.value = key;
      }
      for (let i = 0; i < clean.length; i++) {
        const p = clean.charCodeAt(i) - 65;
        const k = key.charCodeAt(i) - 65;
        const c = op === 'enc' ? (p + k) % 26 : (p - k + 26) % 26;
        result += ALPHA[c];
      }
      renderOtpVisual(clean, key, result);
    }

    outEl.textContent = result || '(type letters A-Z)';
  }

  function setMode(next) {
    mode = next;
    modeCaesarBtn?.classList.toggle('active', next === 'caesar');
    modeRailBtn?.classList.toggle('active', next === 'rail');
    modeOtpBtn?.classList.toggle('active', next === 'otp');
    if (shiftField) shiftField.style.display = next === 'caesar' ? 'flex' : 'none';
    if (railField) railField.style.display = next === 'rail' ? 'flex' : 'none';
    if (keyField) keyField.style.display = next === 'otp' ? 'flex' : 'none';
    render();
  }

  modeCaesarBtn?.addEventListener('click', () => setMode('caesar'));
  modeRailBtn?.addEventListener('click', () => setMode('rail'));
  modeOtpBtn?.addEventListener('click', () => setMode('otp'));

  opEncBtn?.addEventListener('click', () => {
    op = 'enc';
    opEncBtn.classList.add('active');
    opDecBtn?.classList.remove('active');
    render();
  });
  opDecBtn?.addEventListener('click', () => {
    op = 'dec';
    opDecBtn.classList.add('active');
    opEncBtn?.classList.remove('active');
    render();
  });

  genBtn?.addEventListener('click', () => {
    spinRefresh(genBtn);
    const len = Math.max(lettersOnly(plainEl.value).length, 12);
    if (keyEl) keyEl.value = generateOtpKey(len);
    render();
  });

  plainEl.addEventListener('input', render);
  keyEl?.addEventListener('input', render);
  shiftEl?.addEventListener('input', render);
  railEl?.addEventListener('input', render);
  copyBtn?.addEventListener('click', () => copyWithFeedback(outEl.textContent, copyBtn));

  if (keyEl && !keyEl.value) {
    keyEl.value = generateOtpKey(lettersOnly(plainEl.value).length || 12);
  }
  setMode('caesar');
}
