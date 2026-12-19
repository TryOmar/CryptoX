import { copyWithFeedback, spinRefresh } from '../motion.js';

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
    out += String.fromCharCode(65 + secureRandomInt(26));
  }
  return out;
}

export function initOtpDemo() {
  const modeOtpBtn = document.getElementById('cipherModeOtp');
  const modeCaesarBtn = document.getElementById('cipherModeCaesar');
  const opEncBtn = document.getElementById('cipherOpEnc');
  const opDecBtn = document.getElementById('cipherOpDec');
  const plainEl = document.getElementById('otpInput');
  const keyField = document.getElementById('otpKeyField');
  const keyEl = document.getElementById('otpKey');
  const shiftField = document.getElementById('caesarShiftField');
  const shiftEl = document.getElementById('caesarShift');
  const shiftVal = document.getElementById('caesarShiftVal');
  const genBtn = document.getElementById('otpGenKey');
  const outEl = document.getElementById('otpOutput');
  const tapeEl = document.getElementById('otpTape');
  const copyBtn = document.getElementById('otpCopyBtn');

  if (!plainEl || !outEl || !tapeEl) return;

  let mode = 'otp';
  let op = 'enc';

  function render() {
    const clean = lettersOnly(plainEl.value);
    let result = '';
    const tapeCount = Math.min(clean.length, 8);
    const rowIn = [];
    const rowKey = [];
    const rowOut = [];

    if (mode === 'otp') {
      let key = lettersOnly(keyEl.value);
      if (key.length < clean.length) {
        key = key + generateOtpKey(clean.length - key.length);
        keyEl.value = key;
      }
      for (let i = 0; i < clean.length; i++) {
        const p = clean.charCodeAt(i) - 65;
        const k = key.charCodeAt(i) - 65;
        const c = op === 'enc' ? (p + k) % 26 : (p - k + 26) % 26;
        result += String.fromCharCode(65 + c);
        if (i < tapeCount) {
          rowIn.push(`${clean[i]}(${String(p).padStart(2, '0')})`);
          rowKey.push(`${op === 'enc' ? '+' : '-'}${key[i]}(${String(k).padStart(2, '0')})`);
          rowOut.push(`${String.fromCharCode(65 + c)}(${String(c).padStart(2, '0')})`);
        }
      }
      if (tapeCount > 0) {
        tapeEl.textContent =
          `${(op === 'enc' ? 'PLAIN ' : 'CIPHER')}:  ${rowIn.join('  ')}\n` +
          `KEY   : ${rowKey.join(' ')}\n` +
          `MOD26 :  ${rowOut.join('  ')}`;
      } else {
        tapeEl.textContent = 'Type letters A-Z above to inspect the live modular math tape.';
      }
    } else {
      const shift = Number(shiftEl.value) || 0;
      shiftVal.textContent = String(shift);
      for (let i = 0; i < clean.length; i++) {
        const p = clean.charCodeAt(i) - 65;
        const c = op === 'enc' ? (p + shift) % 26 : (p - shift + 26) % 26;
        result += String.fromCharCode(65 + c);
        if (i < tapeCount) {
          rowIn.push(`${clean[i]}(${String(p).padStart(2, '0')})`);
          rowKey.push(`${op === 'enc' ? '+' : '-'}${String(shift).padStart(2, '0')}   `);
          rowOut.push(`${String.fromCharCode(65 + c)}(${String(c).padStart(2, '0')})`);
        }
      }
      if (tapeCount > 0) {
        tapeEl.textContent =
          `${(op === 'enc' ? 'PLAIN ' : 'CIPHER')}:  ${rowIn.join('  ')}\n` +
          `SHIFT :  ${rowKey.join('')}\n` +
          `MOD26 :  ${rowOut.join('  ')}`;
      } else {
        tapeEl.textContent = 'Type letters A-Z above to inspect the live Caesar shift tape.';
      }
    }
    outEl.textContent = result || '(letters only A-Z)';
  }

  modeOtpBtn?.addEventListener('click', () => {
    mode = 'otp';
    modeOtpBtn.classList.add('active');
    modeCaesarBtn.classList.remove('active');
    keyField.style.display = 'flex';
    shiftField.style.display = 'none';
    render();
  });
  modeCaesarBtn?.addEventListener('click', () => {
    mode = 'caesar';
    modeCaesarBtn.classList.add('active');
    modeOtpBtn.classList.remove('active');
    keyField.style.display = 'none';
    shiftField.style.display = 'flex';
    render();
  });
  opEncBtn?.addEventListener('click', () => {
    op = 'enc';
    opEncBtn.classList.add('active');
    opDecBtn.classList.remove('active');
    render();
  });
  opDecBtn?.addEventListener('click', () => {
    op = 'dec';
    opDecBtn.classList.add('active');
    opEncBtn.classList.remove('active');
    render();
  });
  genBtn?.addEventListener('click', () => {
    spinRefresh(genBtn);
    const len = Math.max(lettersOnly(plainEl.value).length, 12);
    keyEl.value = generateOtpKey(len);
    render();
  });
  plainEl.addEventListener('input', render);
  keyEl?.addEventListener('input', render);
  shiftEl?.addEventListener('input', render);
  copyBtn?.addEventListener('click', () => copyWithFeedback(outEl.textContent, copyBtn));

  // Initial key + render
  if (keyEl && !keyEl.value) {
    keyEl.value = generateOtpKey(lettersOnly(plainEl.value).length || 12);
  }
  render();
}
