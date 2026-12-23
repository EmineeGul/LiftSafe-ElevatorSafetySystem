import { useEffect, useState } from 'react'

// Sorgu değiştiğinde önceki isteği durdur ve geç gelen yanıtı yok say.
export function useVeri(api, yollar) {
  const [sonuc, yaz] = useState({})
  const [surum, yenile] = useState(0)
  useEffect(() => {
    if (!yollar) return
    const kontrol = new AbortController()
    Promise.all(yollar.split('|').map(yol => api(yol, kontrol.signal)))
      .then(veri => { if (!kontrol.signal.aborted) yaz({ api, yollar, veri }) })
      .catch(e => {
        if (!kontrol.signal.aborted) yaz({ api, yollar, hata: e instanceof TypeError ? 'Servise ulaşılamadı.' : e.message })
      })
    return () => kontrol.abort()
  }, [api, yollar, surum])
  return { ...(sonuc.api === api && sonuc.yollar === yollar ? sonuc : {}), tekrar: () => { yaz({}); yenile(x => x + 1) } }
}

export function useBakimOzeti(api, filtre = false) {
  const sonuc = useVeri(api, '/istatistikler|/performans|/yaklasan' + (filtre ? '|/filtre-secenekleri' : ''))
  const [ozet, aylar, yaklasan, secenekler] = sonuc.veri ?? []
  return { ...sonuc, ozet, aylar, yaklasan, secenekler }
}

const ilk = { sayfa: 1, boyut: 10, sira: 'numara', yon: 'DESC' }

export function useBakimListeleme(api, hazir, numara = '') {
  return useListeleme(api, hazir, ilk, numara)
}

export function useListeleme(api, hazir, ilk, numara = '') {
  const [q, ayarla] = useState({ ...ilk, arama: numara })
  const [arama, ara] = useState(numara)
  useEffect(() => {
    if (arama === (q.arama ?? '')) return
    const id = setTimeout(() => ayarla(eski => ({ ...eski, arama, sayfa: 1 })), 350)
    return () => clearTimeout(id)
  }, [arama, q.arama])
  const { aralik, ...alanlar } = q
  const hatali = (aralik === 'Özel Tarih Aralığı' && (!q.baslangic || !q.bitis))
    || Boolean(q.baslangic && q.bitis && q.baslangic > q.bitis)
  const param = new URLSearchParams(Object.entries(alanlar).filter(([,v]) => v))
  const sonuc = useVeri(api, hazir && !hatali && arama === (q.arama ?? '') ? '?' + param : '')
  return { ...sonuc, liste: sonuc.veri?.[0], q, hatali, arama, ara,
    degistir: alan => ayarla(eski => ({ ...eski, sayfa: 1, ...alan })),
    temizle: () => { ara(''); ayarla(ilk) } }
}
