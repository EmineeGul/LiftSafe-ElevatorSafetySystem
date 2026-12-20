import { apiAdresi } from './KimlikDogrulamaServisi.js'

export function bakimServisi(token) {
  return async (yol, signal, veri, method = veri ? 'POST' : 'GET') => {
    const cevap = await fetch(apiAdresi + '/api/bakimlar' + yol, {
      method,
      headers: { Authorization: 'Bearer ' + token, ...(veri && !(veri instanceof FormData) ? { 'Content-Type': 'application/json' } : {}) },
      body: veri instanceof FormData ? veri : JSON.stringify(veri),
      signal: AbortSignal.any([signal, AbortSignal.timeout(25000)]),
    })
    if (cevap.status === 401) throw Error('Oturumunuz sona erdi. Yeniden giriş yapın.')
    if (cevap.status === 403) throw Error('Bakım kayıtlarını görüntüleme yetkiniz yok.')
    if (cevap.status === 404 && /^\/\d+$/.test(yol)) throw Error('Bakım kaydı bulunamadı.')
    if (!cevap.ok) {
      const hata = await cevap.json().catch(() => null)
      throw Object.assign(Error(hata?.mesaj || 'İşlem tamamlanamadı.'), { alanlar: hata?.alanlar, durum: cevap.status })
    }
    return yol.endsWith('/icerik') ? cevap.blob() : cevap.json()
  }
}
