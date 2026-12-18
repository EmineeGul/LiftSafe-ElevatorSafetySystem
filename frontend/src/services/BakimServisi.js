import { apiAdresi } from './KimlikDogrulamaServisi.js'

export function bakimServisi(token) {
  return async (yol, signal) => {
    const cevap = await fetch(apiAdresi + '/api/bakimlar' + yol, {
      headers: { Authorization: 'Bearer ' + token },
      signal: AbortSignal.any([signal, AbortSignal.timeout(25000)]),
    })
    if (cevap.status === 401) throw Error('Oturumunuz sona erdi. Yeniden giriş yapın.')
    if (cevap.status === 403) throw Error('Bakım kayıtlarını görüntüleme yetkiniz yok.')
    if (!cevap.ok) throw Error((await cevap.json().catch(() => null))?.mesaj || 'Bakım verileri yüklenemedi.')
    return cevap.json()
  }
}
