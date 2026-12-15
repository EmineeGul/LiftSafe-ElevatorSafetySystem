import { useEffect, useRef, useState } from 'react'

// Aynı fotoğrafın kartı ve önizlemesi ortak Blob isteğini kullanır.
export function Resim({ dosya, getir, ac }) {
  const kaynak = useRef(null)
  const [url, ayarla] = useState('')
  useEffect(() => {
    let aktif = true
    let adres
    getir(dosya.id).then(blob => {
      if (aktif) {
        kaynak.current = blob
        adres = URL.createObjectURL(blob)
        ayarla(adres)
      }
    }).catch(() => { if (aktif) ayarla(null) })
    return () => {
      aktif = false
      if (adres) URL.revokeObjectURL(adres)
    }
  }, [dosya.id, getir])
  if (url === null) return <span>Fotoğraf açılamadı.</span>
  return url ? <button className="detay-resim" data-testid={'onizle-' + dosya.id} onClick={() => ac(dosya, kaynak.current)} aria-label={dosya.dosyaAdi + ' önizle'}>
    <img src={url} alt={dosya.dosyaAdi} />
  </button> : 'Yükleniyor…'
}

export function Onizleme({ dosya, kapat }) {
  const pencere = useRef(null)
  const [adres, ayarla] = useState('')
  useEffect(() => {
    const url = URL.createObjectURL(dosya.blob)
    ayarla(url)
    return () => URL.revokeObjectURL(url)
  }, [dosya])
  useEffect(() => {
    const alan = pencere.current
    alan.showModal()
    return () => alan.close()
  }, [])
  return <dialog ref={pencere} className="panel-ayrinti detay-onizleme" onCancel={kapat}>
    <div className="detay-satir"><b>{dosya.dosyaAdi}</b><button onClick={kapat} data-testid="onizleme-kapat">Kapat</button></div>
    {dosya.icerikTuru === 'application/pdf'
      ? <iframe title={dosya.dosyaAdi} src={adres || undefined} />
      : <img src={adres || undefined} alt={dosya.dosyaAdi} />}
  </dialog>
}
