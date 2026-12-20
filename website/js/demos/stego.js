function drawApertureCover(ctx, w, h) {
  ctx.fillStyle = '#0e0e0e';
  ctx.fillRect(0, 0, w, h);
  const grad = ctx.createLinearGradient(0, 0, w, h);
  grad.addColorStop(0, '#141414');
  grad.addColorStop(0.5, '#3b3b3b');
  grad.addColorStop(1, '#d8d8d8');
  ctx.fillStyle = grad;
  ctx.fillRect(0, 0, w, h);

  ctx.strokeStyle = 'rgba(255,255,255,0.72)';
  ctx.lineWidth = 2;
  ctx.beginPath();
  ctx.arc(w * 0.5, h * 0.5, 92, 0, Math.PI * 2);
  ctx.stroke();

  ctx.strokeStyle = 'rgba(255,255,255,0.35)';
  ctx.lineWidth = 1;
  ctx.beginPath();
  ctx.arc(w * 0.5, h * 0.5, 132, 0, Math.PI * 2);
  ctx.stroke();

  ctx.fillStyle = '#ffffff';
  ctx.fillRect(w * 0.5 - 3, h * 0.5 - 3, 6, 6);

  ctx.strokeStyle = 'rgba(255,255,255,0.12)';
  for (let x = 60; x < w; x += 60) {
    ctx.beginPath(); ctx.moveTo(x, 0); ctx.lineTo(x, h); ctx.stroke();
  }
  for (let y = 60; y < h; y += 60) {
    ctx.beginPath(); ctx.moveTo(0, y); ctx.lineTo(w, y); ctx.stroke();
  }
  ctx.fillStyle = 'rgba(255,255,255,0.75)';
  ctx.font = '500 12px monospace';
  ctx.fillText('COVER: APERTURE / 480x360', 18, 26);
}

function drawCityCover(ctx, w, h) {
  const sky = ctx.createLinearGradient(0, 0, 0, h);
  sky.addColorStop(0, '#101010');
  sky.addColorStop(0.65, '#343434');
  sky.addColorStop(1, '#585858');
  ctx.fillStyle = sky;
  ctx.fillRect(0, 0, w, h);

  // Subtle geometric moon
  ctx.fillStyle = '#e5e5e5';
  ctx.beginPath();
  ctx.arc(w * 0.78, h * 0.24, 34, 0, Math.PI * 2);
  ctx.fill();

  // Monochrome skyline silhouettes
  const towers = [
    [0, 180, 62], [58, 120, 56], [110, 200, 48], [154, 96, 74],
    [224, 152, 60], [280, 110, 68], [344, 174, 54], [394, 134, 86],
  ];
  towers.forEach(([x, top, tw], idx) => {
    ctx.fillStyle = idx % 2 === 0 ? '#121212' : '#1d1d1d';
    ctx.fillRect(x, top, tw, h - top);
    ctx.fillStyle = 'rgba(255,255,255,0.34)';
    for (let wy = top + 14; wy < h - 22; wy += 18) {
      for (let wx = x + 9; wx < x + tw - 10; wx += 14) {
        if ((wx * 7 + wy * 3 + idx) % 5 !== 0) {
          ctx.fillRect(wx, wy, 5, 7);
        }
      }
    }
  });
  ctx.fillStyle = 'rgba(255,255,255,0.75)';
  ctx.font = '500 12px monospace';
  ctx.fillText('COVER: SKYLINE / 480x360', 18, 26);
}

function drawBarsCover(ctx, w, h) {
  ctx.fillStyle = '#141414';
  ctx.fillRect(0, 0, w, h);
  const cols = 12;
  const cw = w / cols;
  for (let i = 0; i < cols; i++) {
    const shade = Math.round((i / (cols - 1)) * 220) + 18;
    ctx.fillStyle = `rgb(${shade},${shade},${shade})`;
    ctx.fillRect(i * cw, 0, cw + 1, h);
  }
  // High-contrast diagonal stripe accent
  ctx.strokeStyle = 'rgba(0,0,0,0.45)';
  ctx.lineWidth = 28;
  ctx.beginPath();
  ctx.moveTo(0, h * 0.72);
  ctx.lineTo(w, h * 0.28);
  ctx.stroke();

  ctx.fillStyle = 'rgba(255,255,255,0.92)';
  ctx.fillRect(14, 10, 210, 22);
  ctx.fillStyle = '#000000';
  ctx.font = '600 11px monospace';
  ctx.fillText('COVER: SPECTRUM / 480x360', 22, 25);
}

function toBin8(n) {
  return (n & 255).toString(2).padStart(8, '0');
}

function escapeHtml(str) {
  return str.replace(/[&<>"']/g, (c) => (
    { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]
  ));
}

export function initStegoDemo() {
  const stage = document.getElementById('stegoStage');
  const canvasStego = document.getElementById('stegoCanvas');
  const canvasPlane = document.getElementById('stegoPlaneCanvas');
  const overlay = document.getElementById('stegoOverlay');
  const handle = document.getElementById('stegoHandle');
  const msgInput = document.getElementById('stegoMessage');
  const embedBtn = document.getElementById('stegoEmbedBtn');
  const decodeBtn = document.getElementById('stegoDecodeBtn');
  const fileInput = document.getElementById('stegoFile');
  const psnrEl = document.getElementById('stegoPsnr');
  const bitsEl = document.getElementById('stegoBits');
  const capFill = document.getElementById('stegoCapFill');
  const capText = document.getElementById('stegoCapText');
  const pixelDiffEl = document.getElementById('stegoPixelDiff');
  const decodedBox = document.getElementById('stegoDecodedBox');
  const decodedOut = document.getElementById('stegoDecodedOut');
  const coverBtns = Array.from(document.querySelectorAll('[data-cover]'));

  if (!stage || !canvasStego || !canvasPlane) return;

  const W = 480;
  const H = 360;
  canvasStego.width = W;
  canvasStego.height = H;
  canvasPlane.width = W;
  canvasPlane.height = H;

  const ctxS = canvasStego.getContext('2d', { willReadFrequently: true });
  const ctxP = canvasPlane.getContext('2d', { willReadFrequently: true });

  let baseImageData = null;

  function setBaseFromCanvas() {
    baseImageData = ctxS.getImageData(0, 0, W, H);
  }

  function loadCover(name) {
    coverBtns.forEach((b) => b.classList.toggle('active', b.dataset.cover === name));
    if (name === 'city') drawCityCover(ctxS, W, H);
    else if (name === 'bars') drawBarsCover(ctxS, W, H);
    else drawApertureCover(ctxS, W, H);
    setBaseFromCanvas();
    runEmbed();
  }

  function runEmbed() {
    if (!baseImageData) return;
    const text = msgInput.value || 'CryptoX LSB Demo';
    const encoder = new TextEncoder();
    const payload = encoder.encode(text);
    const totalBytes = new Uint8Array(4 + payload.length);
    const len = payload.length;
    totalBytes[0] = (len >>> 24) & 255;
    totalBytes[1] = (len >>> 16) & 255;
    totalBytes[2] = (len >>> 8) & 255;
    totalBytes[3] = len & 255;
    totalBytes.set(payload, 4);

    const totalBits = totalBytes.length * 8;
    const maxBytes = Math.floor((W * H * 3) / 8) - 4;
    const maxBits = W * H * 3;
    if (totalBits > maxBits) {
      psnrEl.textContent = 'Message exceeds image capacity';
      psnrEl.className = 'status-fail';
      return;
    }

    const stegoData = new ImageData(new Uint8ClampedArray(baseImageData.data), W, H);
    const planeData = new ImageData(W, H);
    let bitIdx = 0;
    let mseSum = 0;
    let flippedCount = 0;
    let sampleDiff = null;

    for (let i = 0; i < stegoData.data.length; i += 4) {
      for (let c = 0; c < 3; c++) {
        const orig = stegoData.data[i + c];
        let next = orig;
        if (bitIdx < totalBits) {
          const byteVal = totalBytes[bitIdx >> 3];
          const bit = (byteVal >> (7 - (bitIdx & 7))) & 1;
          next = (orig & 0xfe) | bit;
          if (next !== orig) {
            flippedCount++;
            if (!sampleDiff && i >= 4 * 12) {
              const pxIdx = i / 4;
              const pxX = pxIdx % W;
              const pxY = Math.floor(pxIdx / W);
              const ch = ['R', 'G', 'B'][c];
              sampleDiff = { x: pxX, y: pxY, ch, orig, next };
            }
          }
          bitIdx++;
        }
        stegoData.data[i + c] = next;
        const diff = orig - next;
        mseSum += diff * diff;
        planeData.data[i + c] = (next & 1) * 255;
      }
      planeData.data[i + 3] = 255;
    }

    ctxS.putImageData(stegoData, 0, 0);
    ctxP.putImageData(planeData, 0, 0);

    const mse = mseSum / (W * H * 3);
    const psnr = mse < 1e-10 ? Infinity : 10 * Math.log10((255 * 255) / mse);
    if (!Number.isFinite(psnr)) {
      psnrEl.textContent = 'PSNR: Inf dB (Identical)';
      psnrEl.className = 'status-pass';
    } else {
      psnrEl.textContent = `PSNR: ${psnr.toFixed(2)} dB (${psnr >= 40 ? 'Invisible to humans' : 'Visible change'})`;
      psnrEl.className = psnr >= 40 ? 'status-pass' : 'status-fail';
    }

    const usedPct = (payload.length / maxBytes) * 100;
    if (bitsEl) {
      bitsEl.textContent = `${flippedCount} of ${maxBits.toLocaleString()} bits flipped`;
    }
    if (capFill) {
      capFill.style.width = `${Math.max(1.5, Math.min(100, usedPct))}%`;
    }
    if (capText) {
      capText.textContent = `${payload.length} / ${maxBytes.toLocaleString()} bytes (${usedPct < 0.1 ? '<0.1' : usedPct.toFixed(1)}% full)`;
    }
    if (pixelDiffEl && sampleDiff) {
      const ob = toBin8(sampleDiff.orig);
      const nb = toBin8(sampleDiff.next);
      pixelDiffEl.innerHTML =
        `<span class="px-label">PIXEL (${sampleDiff.x},${sampleDiff.y}) ${sampleDiff.ch}</span>` +
        `<span class="px-bin">${ob.slice(0, 7)}<b>${ob[7]}</b> (${sampleDiff.orig})</span>` +
        `<span class="px-arrow">-&gt;</span>` +
        `<span class="px-bin px-after">${nb.slice(0, 7)}<b>${nb[7]}</b> (${sampleDiff.next})</span>`;
    }
    if (decodedBox) decodedBox.classList.remove('visible');
  }

  function runDecode() {
    const img = ctxS.getImageData(0, 0, W, H).data;
    const readByte = (byteOffset) => {
      let val = 0;
      for (let b = 0; b < 8; b++) {
        const bitPos = byteOffset * 8 + b;
        const px = Math.floor(bitPos / 3);
        const ch = bitPos % 3;
        const bit = img[px * 4 + ch] & 1;
        val = (val << 1) | bit;
      }
      return val;
    };

    const len = ((readByte(0) << 24) | (readByte(1) << 16) | (readByte(2) << 8) | readByte(3)) >>> 0;
    const maxBytes = Math.floor((W * H * 3) / 8) - 4;
    if (len === 0 || len > maxBytes) {
      if (decodedOut) decodedOut.textContent = 'No hidden message found in this image.';
      decodedBox?.classList.add('visible');
      return;
    }

    const outBytes = new Uint8Array(len);
    for (let i = 0; i < len; i++) {
      outBytes[i] = readByte(4 + i);
    }
    const text = new TextDecoder().decode(outBytes);
    if (decodedOut) decodedOut.innerHTML = escapeHtml(text);
    decodedBox?.classList.add('visible');
  }

  // Draggable split curtain
  let dragging = false;
  function setSplit(clientX) {
    const rect = stage.getBoundingClientRect();
    const pct = Math.min(95, Math.max(5, ((clientX - rect.left) / rect.width) * 100));
    overlay.style.clipPath = `inset(0 0 0 ${pct}%)`;
    handle.style.left = `${pct}%`;
  }
  stage.addEventListener('pointerdown', (e) => {
    dragging = true;
    stage.setPointerCapture(e.pointerId);
    setSplit(e.clientX);
  });
  stage.addEventListener('pointermove', (e) => {
    if (!dragging) return;
    requestAnimationFrame(() => setSplit(e.clientX));
  });
  stage.addEventListener('pointerup', () => { dragging = false; });
  stage.addEventListener('pointercancel', () => { dragging = false; });

  coverBtns.forEach((btn) => {
    btn.addEventListener('click', () => loadCover(btn.dataset.cover));
  });

  fileInput?.addEventListener('change', () => {
    const file = fileInput.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      const img = new Image();
      img.onload = () => {
        ctxS.fillStyle = '#000000';
        ctxS.fillRect(0, 0, W, H);
        const scale = Math.max(W / img.width, H / img.height);
        const dw = img.width * scale;
        const dh = img.height * scale;
        ctxS.drawImage(img, (W - dw) / 2, (H - dh) / 2, dw, dh);
        coverBtns.forEach((b) => b.classList.remove('active'));
        setBaseFromCanvas();
        runEmbed();
      };
      img.src = reader.result;
    };
    reader.readAsDataURL(file);
  });

  msgInput?.addEventListener('input', runEmbed);
  embedBtn?.addEventListener('click', runEmbed);
  decodeBtn?.addEventListener('click', runDecode);

  loadCover('aperture');
}
