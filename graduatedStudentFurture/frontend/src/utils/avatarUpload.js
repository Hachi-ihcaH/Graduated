const MAX_KB = 500
const MAX_W = 1600
const MAX_H = 1200

/**
 * 轻度压缩：不裁剪，完整保留比例，缩放到不超过 MAX_W×MAX_H，质量优先，约 500KB 内
 */
export function compressImageToWebP(file, maxKb = MAX_KB) {
  return new Promise((resolve) => {
    const img = new Image()
    const url = URL.createObjectURL(file)
    img.onload = () => {
      URL.revokeObjectURL(url)
      const iw = img.width
      const ih = img.height
      const scale = Math.min(MAX_W / iw, MAX_H / ih, 1)
      const cw = Math.round(iw * scale)
      const ch = Math.round(ih * scale)
      const canvas = document.createElement('canvas')
      canvas.width = cw
      canvas.height = ch
      const ctx = canvas.getContext('2d')
      ctx.imageSmoothingEnabled = true
      ctx.imageSmoothingQuality = 'high'
      ctx.drawImage(img, 0, 0, iw, ih, 0, 0, cw, ch)
      for (let q = 0.96; q >= 0.82; q -= 0.04) {
        const dataUrl = canvas.toDataURL('image/webp', q)
        const base64 = dataUrl.replace(/^data:image\/webp;base64,/, '')
        const kb = (base64.length * 3) / 4 / 1024
        if (kb <= maxKb) {
          resolve(base64)
          return
        }
      }
      const dataUrl = canvas.toDataURL('image/webp', 0.88)
      resolve(dataUrl.replace(/^data:image\/webp;base64,/, ''))
    }
    img.onerror = () => {
      URL.revokeObjectURL(url)
      resolve(null)
    }
    img.src = url
  })
}

/** 兼容旧调用 */
export function compressImageToWebPLegacy(file, width, maxKb) {
  return compressImageToWebP(file, maxKb || 500)
}

/** 莫兰迪色系：根据姓氏生成柔和背景色 */
export function morandiColor(name) {
  const colors = [
    '#C4B8A8', '#B5A99A', '#A89F91', '#9A8F7E', '#8B7E6D',
    '#A8B5B0', '#9BA8A3', '#8F9C97', '#7A8A84', '#6B7A74'
  ]
  const code = (name || '?').charCodeAt(0) || 0
  return colors[code % colors.length]
}
