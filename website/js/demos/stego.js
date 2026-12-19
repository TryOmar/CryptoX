function drawSampleCover(ctx, w, h) {
  // Crisp monochrome architectural sample image (zero external fetch)
  ctx.fillStyle = '#0e0e0e';
  ctx.fillRect(0, 0, w, h);

  // Subtle diagonal tonal gradient
  const grad = ctx.createLinearGradient(0, 0, w, h);
  grad.addColorStop(0, '#141414');
  grad.addColorStop(0.5, '#3b3b3b');
  grad.addColorStop(1, '#d8d8d8');
  ctx.fillStyle = grad;
  ctx.fillRect(0, 0, w, h);

  // Geometric aperture rings echoing CryptoX mark
  ctx.strokeStyle = 'rgba(255,255,255,0.68)';
  ctx.lineWidth = 2;
  ctx.beginPath();
  ctx.arc(w * 0.5, h * 0.5, 92, 0, Math.PI * 2);
  ctx.stroke();

  ctx.strokeStyle = 'rgba(255,255,255,0.35)';
  ctx.lineWidth = 1;
  ctx.beginPath();
  ctx.arc(w * 0.5, h * 0.5, 130, 0, Math.PI * 2);
  ctx.stroke();

  ctx.fillStyle = '#ffffff';
  ctx.fillRect(w * 0.5 - 3, h * 0.5 - 3, 6, 6);

  // Crisp Swiss grid lines
  ctx.strokeStyle = 'rgba(255,255,255,0.12)';
  ctx.lineWidth = 1;
  for (let x = 60; x < w; x += 60) {
    ctx.beginPath(); ctx.moveTo(x, 0); ctx.lineTo(x, h); ctx.stroke();
  }
  for (let y = 60; y < h; y += 60) {
    ctx.beginPath(); ctx.moveTo(0, y); ctx.lineTo(w, y); ctx.stroke();
  }

  ctx.fillStyle = 'rgba(255,255,255,0.75)';
  ctx.font = '500 13px monospace';
  ctx.fillText('SAMPLE COVER // 480x360 RGB', 18, 28);
}

export function initStegoDemo() {
  const stage = document.getElementById('stegoStage');
  const canvasStego = document.getElementById('stegoCanvas');
  const canvasPlane = document.getElementById('stegoPlaneCanvas');
  const overlay = document.getElementById('stegoOverlay');
  const handle = document.getElementById('stegoHandle');
  const msgInput = document.getElementById('stegoMessage');
  const embedBtn = document.getElementById('stegoEmbedBtn');
  const fileInput = document.getElementById('stegoFile');
  const psnrEl = document.getElementById('stegoPsnr');
  const bitsEl = document.getElementById('stegoBits');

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

    for (let i = 0; i < stegoData.data.length; i += 4) {
      for (let c = 0; c < 3; c++) {
        const orig = stegoData.data[i + c];
        let next = orig;
        if (bitIdx < totalBits) {
          const byteVal = totalBytes[bitIdx >> 3];
          const bit = (byteVal >> (7 - (bitIdx & 7))) & 1;
          next = (orig & 0xfe) | bit;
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
      psnrEl.textContent = `PSNR: ${psnr.toFixed(2)} dB (${psnr >= 40 ? 'Visually Identical' : 'Visible Change'})`;
      psnrEl.className = psnr >= 40 ? 'status-pass' : 'status-fail';
    }
    bitsEl.textContent = `Embedded: ${totalBits} bits (${payload.length} bytes + 4-byte header)`;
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
        setBaseFromCanvas();
        runEmbed();
      };
      img.src = reader.result;
    };
    reader.readAsDataURL(file);
  });

  embedBtn?.addEventListener('click', runEmbed);
  drawSampleCover(ctxS, W, H);
  setBaseFromCanvas();
  runEmbed();
}
