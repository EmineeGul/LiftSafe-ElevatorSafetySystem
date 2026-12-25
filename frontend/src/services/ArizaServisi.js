import { apiAdresi } from './KimlikDogrulamaServisi.js'

export const turler = {
  KAPI_VE_KABIN_SISTEMLERI: 'Kapı ve Kabin Sistemleri',
  ELEKTRIK_VE_KONTROL_SISTEMLERI: 'Elektrik ve Kontrol Sistemleri',
  MEKANIK_SISTEMLER: 'Mekanik Sistemler',
  TAHRIK_VE_FREN_SISTEMLERI: 'Tahrik ve Fren Sistemleri',
  ACIL_DURUM_SISTEMLERI: 'Acil Durum Sistemleri',
  KUYU_VE_MAKINE_DAIRESI: 'Kuyu ve Makine Dairesi', DIGER: 'Diğer',
}

export function arizaServisi(token) {
  return async (yol, signal, veri, yontem = veri ? 'POST' : 'GET') => {
    const json = veri && !(veri instanceof FormData)
    const cevap = await fetch(apiAdresi + '/api/arizalar' + yol, {
      method: yontem,
      body: json ? JSON.stringify(veri) : veri,
      headers: { Authorization: 'Bearer ' + token, ...(json && { 'Content-Type':'application/json' }) },
      signal: AbortSignal.any([signal, AbortSignal.timeout(25000)]),
    })
    if (cevap.status === 401) throw Error('Oturumunuz sona erdi. Yeniden giriş yapın.')
    if (cevap.status === 403) throw Error('Bu arıza işlemi için yetkiniz yok.')
    if (cevap.status === 404 && /^\/\d+$/.test(yol)) throw Error('Arıza kaydı bulunamadı.')
    if (!cevap.ok) {
      const hata = await cevap.json().catch(() => null)
      throw Error(hata?.mesaj || 'Arıza verileri alınamadı.')
    }
    if (cevap.status === 204) {
      if (/^\/\d+$/.test(yol)) return null
      throw Error('Dışa aktarılacak kayıt yok.')
    }
    return yol.startsWith('/disa-aktar?') || yol.includes('/icerik') ? cevap.blob() : cevap.json()
  }
}
