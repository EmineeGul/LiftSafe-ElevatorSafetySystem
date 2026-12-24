import { Belge } from './bakim/PlanBelgeleri.jsx'
import { Hata } from './bakim/PlanSecimleri.jsx'

const mime = { jpg:'image/jpeg', jpeg:'image/jpeg', png:'image/png', pdf:'application/pdf' }
const mb = 1024 * 1024

export default function ArizaBelgeleri({ belgeler, yaz, hata, uyar, bekle }) {
  function ekle(dosyalar) {
    if (bekle) return
    const yeni = Array.from(dosyalar)
    if (yeni.some(d => !d.size || !d.name.includes('.') || mime[d.name.split('.').pop().toLowerCase()] !== d.type))
      return uyar('Boş olmayan JPG, JPEG, PNG veya PDF dosyası seçin.')
    if (yeni.some(d => d.size > 10 * mb)) return uyar('Dosya başına en fazla 10 MB eklenebilir.')
    if ([...belgeler.map(b => b.dosya), ...yeni].reduce((n,d) => n+d.size, 0) >= 51 * mb)
      return uyar('Dosyalar 51 MB istek sınırına ulaştı.')
    uyar('')
    yaz([...belgeler, ...yeni.map(dosya => ({ dosya, id:crypto.randomUUID(), aciklama:'' }))])
  }
  return <section className="panel-kutu">
    <h2>Arıza Fotoğrafları ve Belgeleri</h2>
    <label className="yp-birak" onDragOver={e => e.preventDefault()}
      onDrop={e => { e.preventDefault(); ekle(e.dataTransfer.files) }}>
      Dosya seçin veya buraya sürükleyin
      <small>JPG, JPEG, PNG, PDF · Dosya başına 10 MB</small>
      <input type="file" accept=".jpg,.jpeg,.png,.pdf" multiple
        onChange={e => { ekle(e.target.files); e.target.value = '' }} />
    </label>
    <Hata metin={hata} />
    {hata && <button type="button" onClick={() => uyar('')}>Reddedilen dosyalar olmadan devam et</button>}
    {belgeler.map(b => <div key={b.id}>
      <Belge belge={b} kaldir={() => { uyar(''); yaz(belgeler.filter(x => x !== b)) }} />
      <label>Dosya açıklaması<input value={b.aciklama} onChange={e =>
        yaz(belgeler.map(x => x === b ? { ...x, aciklama:e.target.value } : x))} /></label>
    </div>)}
  </section>
}
