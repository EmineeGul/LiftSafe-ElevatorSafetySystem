import { useEffect, useRef, useState } from 'react'
import { belgeTurleri, dosyaKurallari } from '../../../utils/asansorFormAlanlari.js'
import { dosyaHatasi } from '../../../utils/asansorFormDogrulama.js'
import { AsansorFormKarti } from './AsansorFormBolumu.jsx'

function FotografOnizleme({ dosya }) {
  const resim = useRef(null)

  // URL önizlemenin ömrüne bağlıdır. Fotoğraf silindiğinde veya sayfadan çıkıldığında temizlenir.
  useEffect(() => {
    const url = URL.createObjectURL(dosya)
    resim.current.src = url
    return () => URL.revokeObjectURL(url)
  }, [dosya])

  return <img ref={resim} alt={dosya.name} />
}

export default function AsansorDosyaYukleme({ grup, dosyalar, dosyalariAyarla, anaFotograf, anaFotografAyarla, hata, kilitli, yuklemeler }) {
  const fotograf = grup === 'fotograflar'
  const { boyut, adet, formatlar } = dosyaKurallari[grup]
  const alan = fotograf ? 'fotograf' : 'belge'
  const alanId = `${alan}-yukleme-input`
  const [belgeTuru, belgeTuruAyarla] = useState('')
  const [secimHatasi, secimHatasiAyarla] = useState('')
  const [surukleniyor, surukleniyorAyarla] = useState(false)
  const belgeSecimi = useRef(null)
  const sira = useRef(0)
  const hataMetni = hata || secimHatasi
  const anaDosya = dosyalar.find(({ id }) => id === anaFotograf)
  const anaSecimBekliyor = fotograf && dosyalar.some(({ yuklemeId }) => yuklemeler[yuklemeId]?.belirsiz)

  function dosyaEkle(secilenler) {
    if (kilitli || !secilenler.length) return
    if (!fotograf && !belgeTuru) {
      secimHatasiAyarla('Dosya eklemek için belge türünü seçin.')
      belgeSecimi.current.focus()
      return
    }

    const eklenenler = []
    const hatalar = []
    for (const dosya of secilenler) {
      const dosyaSorunu = dosyaHatasi(dosya, grup)
      if (dosyaSorunu) hatalar.push(dosyaSorunu)
      else if (adet && dosyalar.length + eklenenler.length >= adet) {
        hatalar.push(`En fazla ${adet} ${fotograf ? 'fotoğraf' : 'belge'} ekleyebilirsiniz.`)
        break
      } else {
        eklenenler.push({ id: ++sira.current, yuklemeId: crypto.randomUUID(), dosya, tur: fotograf ? undefined : belgeTuru })
      }
    }
    if (eklenenler.length) dosyalariAyarla(grup, [...dosyalar, ...eklenenler])
    secimHatasiAyarla(hatalar.join(' '))
  }

  function dosyaKaldir(id) {
    dosyalariAyarla(grup, dosyalar.filter((kayit) => kayit.id !== id))
    secimHatasiAyarla('')
  }

  return (
    <AsansorFormKarti id={`${alan}-baslik`} baslik={fotograf ? 'Asansör Fotoğrafları' : 'Teknik Belgeler'}
      ek={fotograf ? `${dosyalar.length} / ${adet} fotoğraf` : `${dosyalar.length} / ${adet} belge`}>
      {fotograf ? (
        <div className="ekleme-ana-fotograf">
          {anaDosya ? <FotografOnizleme dosya={anaDosya.dosya} /> : <><span aria-hidden="true">▧</span>Ana fotoğraf önizlemesi</>}
        </div>
      ) : (
        <div className="ekleme-alan ekleme-belge-turu">
          <label htmlFor="belge-turu">Belge Türü</label>
          <select id="belge-turu" ref={belgeSecimi} data-testid="belge-turu-select" disabled={kilitli}
            value={belgeTuru} onChange={({ target }) => { belgeTuruAyarla(target.value); secimHatasiAyarla('') }}>
            <option value="">Teknik belge türünü seçin</option>
            {belgeTurleri.map((tur) => <option key={tur}>{tur}</option>)}
          </select>
        </div>
      )}
      <div className={`ekleme-birakma ${surukleniyor ? 'ekleme-birakma-aktif' : ''}`}
        onDragOver={(olay) => { olay.preventDefault(); if (!kilitli) surukleniyorAyarla(true) }}
        onDragLeave={() => surukleniyorAyarla(false)}
        onDrop={(olay) => { olay.preventDefault(); surukleniyorAyarla(false); dosyaEkle(olay.dataTransfer.files) }}>
        <input id={alanId} name={grup} type="file" multiple data-testid={alanId} disabled={kilitli}
          accept={Object.keys(formatlar).map((uzanti) => `.${uzanti}`).join(',')}
          aria-invalid={Boolean(hataMetni)} aria-describedby={`${alan}-sinir${hataMetni ? ` ${alan}-hata` : ''}`}
          onChange={({ target }) => { dosyaEkle(target.files); target.value = '' }} />
        <label htmlFor={alanId}>
          <span aria-hidden="true">{fotograf ? '▧' : '⇧'}</span>
          <strong>{fotograf ? 'Fotoğraf Seç' : 'Belge Seç'}</strong> veya sürükleyip bırakın
        </label>
        <small id={`${alan}-sinir`}>{Object.keys(formatlar).join(', ').toUpperCase()} · En fazla {boyut} MB / dosya</small>
      </div>
      {hataMetni && <p id={`${alan}-hata`} className="ekleme-hata" role="alert">{hataMetni}</p>}
      {dosyalar.length > 0 && (
        <ul className="ekleme-dosyalar">
          {dosyalar.map(({ id, yuklemeId, dosya, tur }) => {
            const yukleme = yuklemeler[yuklemeId]
            const degistirilemez = kilitli || yukleme?.tamamlandi || yukleme?.belirsiz
            return <li key={id} data-testid={`${alan}-satir-${id}`}>
              {fotograf && <FotografOnizleme dosya={dosya} />}
              <div><strong>{dosya.name}</strong><small>{tur && `${tur} · `}{Math.ceil(dosya.size / 1024)} KB</small>
                {yukleme?.tamamlandi && <small>Yüklendi</small>}
                {yukleme?.mesaj && <small className="ekleme-hata">{yukleme.mesaj}</small>}
              </div>
              {fotograf && <label className="ekleme-ana-secim">
                <input type="radio" name="ana-fotograf" checked={id === anaFotograf} disabled={degistirilemez || anaSecimBekliyor}
                  data-testid={`fotograf-ana-${id}`} onChange={() => anaFotografAyarla(id)} /> Ana
              </label>}
              <button type="button" className="panel-metin-dugme" aria-label={`${dosya.name} dosyasını kaldır`} disabled={degistirilemez}
                data-testid={`${alan}-kaldir-${id}`} onClick={() => dosyaKaldir(id)}>Kaldır</button>
            </li>
          })}
        </ul>
      )}
    </AsansorFormKarti>
  )
}
