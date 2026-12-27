import { useCallback, useEffect, useState } from 'react'
import { apiAdresi } from '../services/KimlikDogrulamaServisi.js'

const adres = apiAdresi + '/api/super-admin/sirketler'

export function usePlatformSirketleri(token, cikisYap, listele = true) {
  const [surum, yenile] = useState(0)
  const [sonuc, ayarla] = useState({ yukleniyor: true })
  const istek = useCallback(async (yol, govde, iptal) => {
    const dosya = yol.startsWith('/aktar/') || yol.includes('/belgeler/') || yol.endsWith('/rapor')
    const yukleme = govde instanceof FormData
    const sure = AbortSignal.timeout(dosya ? 120000 : 20000)
    const oku = govde === undefined
    const yanit = await fetch(adres + yol, {
      method: oku ? 'GET' : yol.endsWith('/durum') ? 'PATCH' : 'POST',
      headers: { Authorization: 'Bearer ' + token, ...(!yukleme && { 'Content-Type': 'application/json' }) },
      body: yukleme ? govde : JSON.stringify(govde), cache: 'no-store',
      signal: iptal ? AbortSignal.any([iptal,sure]) : sure
    }).catch(() => { throw new Error('Sunucu yanıtı alınamadı. Listeyi yenileyin.') })
    if ([401,403].includes(yanit.status)) cikisYap()
    if (!yanit.ok) {
      const hata = await yanit.json().catch(() => null)
      throw new Error(hata?.mesaj || 'İşlem tamamlanamadı.')
    }
    if (yanit.status === 204) return
    return dosya ? yanit.blob() : yanit.json()
  }, [token,cikisYap])

  useEffect(() => {
    if (!listele) return
    const iptal = new AbortController()
    async function getir() {
      ayarla(eski => ({ veri:eski.veri, yukleniyor: true }))
      try {
        const yanit = await fetch(adres, {
          headers: { Authorization: 'Bearer ' + token }, cache: 'no-store',
          signal: AbortSignal.any([iptal.signal, AbortSignal.timeout(15000)])
        })
        if (iptal.signal.aborted) return
        if ([401, 403].includes(yanit.status)) return cikisYap()
        if (!yanit.ok) throw new Error()
        const veri = await yanit.json()
        if (!Array.isArray(veri.sirketler) || veri.aylar?.length !== 6) throw new Error()
        if (!iptal.signal.aborted) ayarla({ veri })
      } catch {
        if (!iptal.signal.aborted) ayarla({ hata: 'Şirket verileri alınamadı.' })
      }
    }
    getir()
    return () => iptal.abort()
  }, [token, cikisYap, surum, listele])

  return { ...sonuc, istek, surum, yenile: () => yenile(n => n + 1) }
}

export function sirketOzeti(sirketler) {
  const toplam = alan => sirketler?.reduce((n, s) => n + s[alan].kullanim, 0)
  return {
    toplam: sirketler?.length,
    aktif: sirketler?.filter(s => s.durum === 'Aktif').length,
    kullanici: toplam('kullanici'),
    asansor: toplam('asansor'),
    abonelik: sirketler?.length && sirketler.every(s => s.abonelik)
      ? sirketler.filter(s => s.abonelik === 'Aktif').length : null
  }
}
