import { apiAdresi } from './KimlikDogrulamaServisi.js'

export function arizaServisi(token) {
  return async (yol, signal) => {
    const cevap = await fetch(apiAdresi + '/api/arizalar' + yol, {
      headers: { Authorization: 'Bearer ' + token },
      signal: AbortSignal.any([signal, AbortSignal.timeout(25000)]),
    })
    if (cevap.status === 401) throw Error('Oturumunuz sona erdi. Yeniden giriş yapın.')
    if (cevap.status === 403) throw Error('Arıza kayıtlarını görüntüleme yetkiniz yok.')
    if (!cevap.ok) {
      const hata = await cevap.json().catch(() => null)
      throw Error(hata?.mesaj || 'Arıza verileri alınamadı.')
    }
    if (cevap.status === 204) throw Error('Dışa aktarılacak kayıt yok.')
    return yol.startsWith('/disa-aktar?') ? cevap.blob() : cevap.json()
  }
}
