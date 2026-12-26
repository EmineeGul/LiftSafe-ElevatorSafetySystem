import { apiAdresi } from './KimlikDogrulamaServisi.js'

export function kullaniciYonetimiServisi(token, cikisYap) {
  return async (yol, signal, veri) => {
    const jsonPost = yol === '/onizleme' || /[/](notlar|parola-sifirla|degisim-zorla)$/.test(yol)
    const kayit = yol === '' && veri instanceof FormData
    const aktar = yol.startsWith('/disa-aktar?')
    const yanit = await fetch(apiAdresi + '/api/sirket-admin/kullanicilar' + yol, {
      method: kayit || jsonPost ? 'POST' : veri ? 'PATCH' : 'GET',
      headers: { Authorization: 'Bearer ' + token, ...(veri && !kayit && { 'Content-Type': 'application/json' }) },
      body: kayit ? veri : veri ? JSON.stringify(jsonPost ? veri : { hesap: veri }) : undefined,
      signal: AbortSignal.any([signal, AbortSignal.timeout(aktar || kayit ? 60000 : 20000)]),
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
    return aktar || yol.includes('/belgeler/') ? yanit.blob() : yanit.json()
  }
}
