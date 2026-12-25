import { Belge } from './bakim/PlanBelgeleri.jsx'
import { useDosya } from './bakim/BakimKayitlari.jsx'
import { Onizleme } from './asansor/detay/DosyaGorunumu.jsx'
import { Kart } from './bakim/BakimSekmeleri.jsx'
import { Bekleme, tarih } from './ArizaOrtak.jsx'
import { useVeri } from '../hooks/useBakimListeleme.js'

export const kategoriler = {
  ONCESI:'Müdahale öncesi', MUDAHALE:'Müdahale sırasında', SONRASI:'Müdahale sonrası',
  TEST:'Test ve kontrol', DIGER:'Diğer'
}

const mime = { jpg:'image/jpeg', jpeg:'image/jpeg', png:'image/png', pdf:'application/pdf' }

export function dosyaUygun(dosya) {
  const uzanti = dosya.name.split('.').pop().toLowerCase()
  return dosya.name.includes('.') && dosya.size > 0 && dosya.size <= 10 * 1024 * 1024 && mime[uzanti] === dosya.type
}

export function ArizaBelgeSecimi({ belgeler, yaz, bekle, hata, uyar, children }) {
  function ekle(liste) {
    if (bekle || !liste.length) return
    const yeni = Array.from(liste)
    if (belgeler.length + yeni.length > 5 || !yeni.every(dosyaUygun))
      return uyar('En fazla 5 dolu JPG, JPEG, PNG veya PDF seçin. Dosya başına sınır 10 MB.')
    uyar('')
    yaz([...belgeler, ...yeni.map(dosya => ({ dosya, aciklama:'' }))])
  }

  return <section className="panel-kutu">
    <h2>Fotoğraf ve Belge Ekle</h2>
    <fieldset disabled={bekle}>
      <label className="yp-birak" onDragOver={e => e.preventDefault()}
        onDrop={e => { e.preventDefault(); ekle(e.dataTransfer.files) }}>
        ＋ Dosya seçin veya buraya bırakın
        <small> JPG, JPEG, PNG, PDF · En fazla 5 dosya · Dosya başına 10 MB</small>
        <input type="file" accept=".jpg,.jpeg,.png,.pdf" multiple onChange={e => {
          ekle(e.target.files)
          e.target.value = ''
        }} />
      </label>
      {belgeler.map((b,i) => <div key={i}>
        <Belge belge={b} kaldir={() => { yaz(belgeler.filter(x => x !== b)); uyar('') }} />
        <label>{b.dosya.name} açıklaması
          <input value={b.aciklama} maxLength={1000} onChange={e =>
            yaz(belgeler.map(x => x === b ? { ...b, aciklama:e.target.value } : x))} />
        </label>
      </div>)}
      {hata && <p className="yp-hata" role="alert">{hata}</p>}
      {children}
    </fieldset>
  </section>
}

export default function ArizaBelgeleri({ id, api }) {
  const sonuc = useVeri(api, '/' + id + '/belgeler')
  const belgeler = sonuc.veri?.[0]
  const { getir, bekliyor, hata, onizleme, goster } = useDosya(api, id, 'belgeler')
  return <Kart ad="Fotoğraflar ve Belgeler">
    {!sonuc.veri ? <Bekleme sonuc={sonuc} /> : !belgeler?.length
      ? <p role="status">Arızaya fotoğraf veya belge eklenmemiş.</p>
      : belgeler.map(b => {
        // Ortak ön izleme bileşeni MIME türünü icerikTuru alanından okur.
        const dosya = { ...b, icerikTuru:b.mimeTuru }
        return <div className="bd-belge" key={b.id}>
          <span className="bm-rozet">{b.mimeTuru.split('/')[1].toUpperCase()}</span>
          <div>
            <strong>{b.dosyaAdi}</strong>
            <small>{b.boyutBayt.toLocaleString('tr-TR')} bayt · {tarih.format(new Date(b.yuklemeZamani))} · Yükleyen ID {b.yukleyenKullaniciId}</small>
            {b.kategori && <small>Teknik kanıt · Salt okunur · {kategoriler[b.kategori]}
              {b.islemId && ' · İşlem #' + b.islemId}{b.bulguId && ' · Bulgu #' + b.bulguId}
            </small>}
            {b.aciklama && <p>{b.aciklama}</p>}
          </div>
          <button type="button" disabled={bekliyor} onClick={() => getir(dosya, false)}>Ön İzleme</button>
          <button type="button" disabled={bekliyor} onClick={() => getir(dosya, true)}>İndir</button>
        </div>
      })}
    {bekliyor && <p role="status">Dosya yükleniyor…</p>}
    {hata && <p role="alert">{hata}</p>}
    {onizleme && <Onizleme dosya={onizleme} kapat={() => goster(null)} />}
  </Kart>
}

