import { useRef, useState } from 'react'

export function uygunDosya(dosya, pdf = false) {
  const turler = { jpg: 'image/jpeg', jpeg: 'image/jpeg', png: 'image/png' }
  if (pdf) turler.pdf = 'application/pdf'
  const uzanti = dosya.name.match(/\.([a-z]+)$/i)?.[1].toLowerCase()
  return dosya.size > 0 && dosya.size <= 5242880 && turler[uzanti] === dosya.type
}

export default function YeterlilikBelgeleri({ belgeler, degistir, bekle }) {
  const secici = useRef(null)
  const [hata, hataSec] = useState('')
  function ekle(dosyalar) {
    if (bekle) return
    const yeni = [...belgeler]
    for (const dosya of dosyalar) {
      if (yeni.length >= 5) return hataSec('En fazla beş belge ekleyebilirsiniz.')
      if (!uygunDosya(dosya, true)) return hataSec('5 MB sınırını ve dosya türünü kontrol edin.')
      if (yeni.some(b => b.dosya.name === dosya.name && b.dosya.size === dosya.size))
        return hataSec('Aynı dosya zaten seçili.')
      yeni.push({ dosya, tur: 'YETERLILIK', gecerlilik: null })
    }
    hataSec('')
    degistir(yeni)
  }
  function duzenle(b, fark) {
    degistir(belgeler.map(x => x === b ? { ...b, ...fark } : x))
  }
  return <div className="ekleme-tam">
    <button type="button" className="yk-birak" onClick={() => secici.current.click()}
      onDragOver={e => e.preventDefault()} onDrop={e => {
        e.preventDefault()
        ekle(e.dataTransfer.files)
      }}>Yeterlilik belgelerini sürükleyin veya seçin
      <small>PDF, JPG, JPEG, PNG · En fazla 5 dosya · Dosya başına 5 MB</small>
    </button>
    <input hidden multiple ref={secici} type="file" accept=".jpg,.jpeg,.png,.pdf" onChange={e => {
      ekle(e.target.files)
      e.target.value = ''
    }} />
    {hata && <em role="alert">{hata}</em>}
    {belgeler.map(b => <div className="yk-belge ekleme-alanlar" key={b.dosya.name + ':' + b.dosya.size}>
      <strong>{b.dosya.name} · {Math.ceil(b.dosya.size / 1024)} KB</strong>
      <button type="button" onClick={() => {
        hataSec('')
        degistir(belgeler.filter(x => x !== b))
      }}>Kaldır</button>
      <label className="ekleme-alan">Belge türü
        <select value={b.tur} onChange={e => duzenle(b, { tur: e.target.value })}>
          <option value="YETERLILIK">Mesleki yeterlilik</option>
          <option value="SERTIFIKA">Sertifika</option>
          <option value="DIPLOMA">Diploma</option>
        </select>
      </label>
      <label className="ekleme-alan">Geçerlilik tarihi
        <input type="date" value={b.gecerlilik ?? ''} onChange={e => duzenle(b, { gecerlilik: e.target.value || null })} />
      </label>
    </div>)}
  </div>
}
