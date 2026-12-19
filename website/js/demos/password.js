import { copyWithFeedback } from '../motion.js';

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
  const fillEl = document.getElementById('pwStrengthFill');

  if (!slider || !outEl) return;

  function generate() {
    const length = Number(slider.value) || 24;
    lenVal.textContent = `${length} characters`;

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
      fillEl.style.width = '0%';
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
    outEl.textContent = chars.join('');

    const entropy = length * Math.log2(pool.length);
    entropyEl.textContent = `${entropy.toFixed(0)} bits entropy`;
    if (entropy >= 80) {
      strengthEl.textContent = 'Very Strong';
      strengthEl.className = 'status-pass';
      fillEl.style.width = '100%';
      fillEl.style.background = 'var(--semantic-pass)';
    } else if (entropy >= 60) {
      strengthEl.textContent = 'Strong';
      strengthEl.className = 'status-pass';
      fillEl.style.width = '72%';
      fillEl.style.background = 'var(--semantic-pass)';
    } else if (entropy >= 40) {
      strengthEl.textContent = 'Moderate';
      strengthEl.className = '';
      fillEl.style.width = '48%';
      fillEl.style.background = 'var(--ink)';
    } else {
      strengthEl.textContent = 'Weak';
      strengthEl.className = 'status-fail';
      fillEl.style.width = '24%';
      fillEl.style.background = 'var(--semantic-fail)';
    }
  }

  [slider, cbU, cbL, cbN, cbS].forEach((el) => el?.addEventListener('input', generate));
  genBtn?.addEventListener('click', generate);
  copyBtn?.addEventListener('click', () => copyWithFeedback(outEl.textContent, copyBtn));
  generate();
}
