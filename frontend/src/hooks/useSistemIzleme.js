import { useEffect, useState } from 'react'
import { apiAdresi } from '../services/KimlikDogrulamaServisi.js'

export function useSistemIzleme(token, cikisYap, dakika, ortam, aralik) {
  const [sonuc, ayarla] = useState({})
  const [sayac, artir] = useState(0)
  useEffect(() => {
    const iptal = new AbortController()
    let zamanlayici
    async function getir() {
      ayarla(eski => ({ veri: eski.dakika === dakika ? eski.veri : null, dakika, bekle: true }))
      try {
        const sorgu = new URLSearchParams({ dakika, ortam })
        const yanit = await fetch(apiAdresi + '/api/super-admin/sistem-izleme?' + sorgu, {
          headers: { Authorization: 'Bearer ' + token }, cache: 'no-store',
          signal: AbortSignal.any([iptal.signal, AbortSignal.timeout(15000)])
        })
        if (yanit.status === 401 || yanit.status === 403) return cikisYap()
        if (!yanit.ok) throw new Error()
        const veri = yanit.status === 204 ? null : await yanit.json()
        if (!iptal.signal.aborted) ayarla({ veri, dakika })
      } catch {
        if (!iptal.signal.aborted) ayarla({ hata: true })
      } finally {
        if (aralik && !iptal.signal.aborted) zamanlayici = setTimeout(getir, aralik * 1000)
      }
    }
    getir()
    return () => { iptal.abort(); clearTimeout(zamanlayici) }
  }, [token, cikisYap, dakika, ortam, aralik, sayac])
  const [detay, guncelle] = useState(null)
  useEffect(() => {
    const iptal = new AbortController()
    let zamanlayici
    async function getir() {
      try {
        const yanit = await fetch(apiAdresi + '/api/super-admin/sistem-izleme/detay', {
          headers: { Authorization: 'Bearer ' + token }, cache: 'no-store',
          signal: AbortSignal.any([iptal.signal, AbortSignal.timeout(12000)])
        })
        if ([401,403].includes(yanit.status)) return cikisYap()
        const data = yanit.ok ? await yanit.json() : null
        if (!iptal.signal.aborted) guncelle(data)
      } catch {
        if (!iptal.signal.aborted) guncelle(null)
      } finally {
        if (aralik && !iptal.signal.aborted) zamanlayici = setTimeout(getir, aralik * 1000)
      }
    }
    getir()
    return () => { iptal.abort(); clearTimeout(zamanlayici) }
  }, [token, cikisYap, aralik, sayac])
  return { ...sonuc, detay, sayac, yenile: () => artir(n => n + 1) }
}



export function useIzlemeKaydi(token, cikisYap, aralik, sayac, yol) {
  const [sonuc, ayarla] = useState({})
  useEffect(() => {
    const iptal = new AbortController()
    let zamanlayici
    async function getir() {
      try {
        const yanit = await fetch(apiAdresi + '/api/super-admin/sistem-izleme/' + yol, {
          headers: { Authorization: 'Bearer ' + token }, cache: 'no-store',
          signal: AbortSignal.any([iptal.signal, AbortSignal.timeout(12000)])
        })
        if ([401,403].includes(yanit.status)) return cikisYap()
        if (!yanit.ok) throw new Error()
        const veri = await yanit.json()
        if (!iptal.signal.aborted) ayarla({ yol, veri })
      } catch {
        if (!iptal.signal.aborted) ayarla({ yol, hata: true })
      } finally {
        if (aralik && !iptal.signal.aborted) zamanlayici = setTimeout(getir, aralik * 1000)
      }
    }
    getir()
    return () => { iptal.abort(); clearTimeout(zamanlayici) }
  }, [token, cikisYap, aralik, sayac, yol])
  return sonuc.yol === yol ? sonuc : {}
}
