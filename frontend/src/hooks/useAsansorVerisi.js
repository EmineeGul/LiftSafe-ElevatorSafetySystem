import { useEffect, useState } from 'react'

// Sekme ilk açıldığında yükle. Sorgu değişince önceki yanıtı kullanma.
export default function useAsansorVerisi(api, id, tur, sorgu = null) {
  const [durum, ayarla] = useState({})
  const [surum, yenile] = useState(0)
  useEffect(() => {
    if (!tur) return
    const kontrol = new AbortController()
    const { signal } = kontrol
    const istek = tur === 'detay' ? api.detay(id, signal)
      : tur === 'uygunluk' ? api.uygunluk(id, signal)
      : tur === 'teknisyenler' ? api.teknisyenler(signal)
      : tur === 'gecmis' ? api.gecmis(id, sorgu, signal)
      : api.dosyalariListele(id, tur, signal)
    istek.then(veri => {
      if (!signal.aborted) ayarla({ veri, sorgu, surum })
    }).catch(hata => {
      if (!signal.aborted) ayarla({ hata: hata.message, sorgu, surum })
    })
    return () => kontrol.abort()
  }, [api, id, tur, sorgu, surum])
  return { ...(durum.sorgu === sorgu && durum.surum === surum ? durum : {}),
    yenile: () => yenile(s => s + 1) }
}
