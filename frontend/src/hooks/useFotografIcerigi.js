import { useCallback, useEffect, useRef } from 'react'

export default function useFotografIcerigi(api, id, fotograflar) {
  const onbellek = useRef(new Map())
  // Silinen dosyaları bırak, değişmeyen fotoğrafları yeniden indirme.
  useEffect(() => {
    if (!fotograflar.veri) return
    const kalan = new Set(fotograflar.veri.map(f => f.id))
    for (const kimlik of onbellek.current.keys()) {
      if (!kalan.has(kimlik)) onbellek.current.delete(kimlik)
    }
  }, [fotograflar.veri])
  const getir = useCallback(dosyaId => {
    const liste = onbellek.current
    if (!liste.has(dosyaId)) {
      liste.set(dosyaId, api.dosyaIcerigi(id, 'fotograflar', dosyaId).catch(hata => {
        liste.delete(dosyaId)
        throw hata
      }))
    }
    return liste.get(dosyaId)
  }, [api, id])
  return getir
}
