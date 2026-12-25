import { useState } from 'react'
import ArizaBelgeleri, { kategoriler } from './ArizaBelgeleri.jsx'
import IslemKarti from './bakim/IslemKarti.jsx'

const turler = { jpg:'image/jpeg', jpeg:'image/jpeg', png:'image/png', pdf:'application/pdf' }

function Iliski({ ad, etiket, liste, taslak }) {
  return <label>{etiket}
    <select name={ad}>
      <option value="">Bağlantı yok</option>
      {liste.filter(r => r.mudahaleId === taslak?.id).map(r =>
        <option key={r.id} value={r.id}>#{r.id} · {r.aciklama.slice(0, 70)}</option>)}
    </select>
  </label>
}

export default function ArizaKanitlari({ api, id, veri, taslak, kilitli, bekle, kaydet, vazgec }) {
  const [dosyalar, sec] = useState([])
  const [hata, bildir] = useState('')
  const [surum, yenile] = useState(0)

  function al(liste) {
    if (kilitli || bekle) return
    const yeni = Array.from(liste)
    const sorun = yeni.length > 5 || yeni.some(d => {
      const uzanti = d.name.split('.').pop().toLowerCase()
      return !d.name.includes('.') || !d.size || d.size > 10 * 1024 * 1024 || turler[uzanti] !== d.type
    })
    bildir(sorun ? 'En fazla 5 dolu JPG, JPEG, PNG veya PDF dosyası seçin. Dosya başına sınır 10 MB.' : '')
    sec(sorun ? [] : yeni)
  }

  async function yukle(e) {
    e.preventDefault()
    const form = e.currentTarget
    const { kategori, islemId, bulguId, aciklama } = Object.fromEntries(new FormData(form))
    const kanit = { surum:veri.surum, kategori, islemId:Number(islemId) || null,
      bulguId:Number(bulguId) || null, aciklama }
    const paket = new FormData()
    paket.append('kanit', new Blob([JSON.stringify(kanit)], { type:'application/json' }))
    dosyalar.forEach(d => paket.append('dosyalar', d))
    if (await kaydet(paket)) {
      sec([])
      form.reset()
      yenile(s => s + 1)
    }
  }

  return <>
    {!kilitli && <IslemKarti ad="Fotoğraf ve Belge Yükle">
      <form data-bolum="belge" onSubmit={yukle}>
        <fieldset className="bg-form" disabled={bekle}>
          <label className="kanit-alani" onDragOver={e => e.preventDefault()}
            onDrop={e => { e.preventDefault(); al(e.dataTransfer.files) }}>
            Dosyaları sürükleyip bırakın veya seçin · JPG, JPEG, PNG, PDF · En fazla 5 × 10 MB
            <input type="file" multiple accept=".jpg,.jpeg,.png,.pdf" onChange={e => {
              al(e.target.files)
              e.target.value = ''
            }} />
            {dosyalar.map((d,i) => <p key={i}>{d.name}</p>)}
          </label>
          {hata && <p role="alert">{hata}</p>}
          <label>Kategori *
            <select name="kategori" required>
              <option value="">Seçin</option>
              {Object.entries(kategoriler).map(([kod,ad]) => <option key={kod} value={kod}>{ad}</option>)}
            </select>
          </label>
          <Iliski ad="islemId" etiket="İlgili işlem" liste={veri.islemler} taslak={taslak} />
          <Iliski ad="bulguId" etiket="İlgili bulgu" liste={veri.bulgular} taslak={taslak} />
          <label>Açıklama<textarea name="aciklama" maxLength={1000} rows={2} /></label>
          <button type="reset" className="asansor-ikincil-dugme"
            onClick={() => { sec([]); bildir(''); vazgec('belge') }}>Vazgeç</button>
          <button className="panel-ana-dugme" disabled={!dosyalar.length}>Dosyaları Yükle</button>
        </fieldset>
      </form>
    </IslemKarti>}
    <ArizaBelgeleri key={surum} api={api} id={id} />
  </>
}
