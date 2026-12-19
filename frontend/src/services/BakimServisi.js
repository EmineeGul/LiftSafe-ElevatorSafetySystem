import { apiAdresi } from './KimlikDogrulamaServisi.js'

export function bakimServisi(token) {
  return async (yol, signal, veri) => {
    const cevap = await fetch(apiAdresi + '/api/bakimlar' + yol, {
      method: veri ? 'POST' : 'GET',
      headers: { Authorization: 'Bearer ' + token, ...(veri && !(veri instanceof FormData) ? { 'Content-Type': 'application/json' } : {}) },
      body: veri instanceof FormData ? veri : JSON.stringify(veri),
      signal: AbortSignal.any([signal, AbortSignal.timeout(25000)]),
    })
    if (cevap.status === 401) throw Error('Oturumunuz sona erdi. Yeniden giriş yapın.')
    if (cevap.status === 403) throw Error('Bakım kayıtlarını görüntüleme yetkiniz yok.')
    if (!cevap.ok) {
      const hata = await cevap.json().catch(() => null)
      throw Object.assign(Error(hata?.mesaj || 'İşlem tamamlanamadı.'), { alanlar: hata?.alanlar, durum: cevap.status })
    }
    return cevap.json()
  }
}
