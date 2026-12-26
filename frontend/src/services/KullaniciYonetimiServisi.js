import { apiAdresi } from './KimlikDogrulamaServisi.js'

export function kullaniciYonetimiServisi(token, cikisYap) {
  return async (yol, signal, hesap) => {
    const aktar = yol.startsWith('/disa-aktar?')
    const yanit = await fetch(apiAdresi + '/api/sirket-admin/kullanicilar' + yol, {
      method: hesap ? 'PATCH' : 'GET',
      headers: { Authorization: 'Bearer ' + token, ...(hesap && { 'Content-Type': 'application/json' }) },
      body: hesap ? JSON.stringify({ hesap }) : undefined,
      signal: AbortSignal.any([signal, AbortSignal.timeout(aktar ? 60000 : 20000)]),
    })
    if (yanit.status === 401) {
      cikisYap()
      throw Error('Oturumunuz sona erdi.')
    }
    if (yanit.status === 403) throw Error('Kullanıcı yönetimine erişim yetkiniz yok.')
    if (!yanit.ok) {
      const hata = await yanit.json().catch(() => null)
      throw Error(hata?.mesaj || 'Kullanıcı işlemi tamamlanamadı.')
    }
    if (yanit.status === 204) return
    return aktar ? yanit.blob() : yanit.json()
  }
}
