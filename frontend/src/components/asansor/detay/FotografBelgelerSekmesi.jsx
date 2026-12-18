import { useState } from 'react'
import { belgeTurleri, dosyaKurallari } from '../../../utils/asansorFormAlanlari.js'
import { dosyaHatasi } from '../../../utils/asansorFormDogrulama.js'
import { Tablo, tarih, VeriAlani } from './Ortak.jsx'

function Yukleme({ grup, adet, yukle }) {
  const [tur, sec] = useState('')
  const { formatlar, boyut, adet: sinir } = dosyaKurallari[grup]
  const belge = grup === 'belgeler'
  const dolu = adet >= sinir
  return <div className="detay-arac">
    <small>{adet} / {sinir} · En fazla {boyut} MB</small>
    {belge && <select aria-label="Belge türü" data-testid="detay-belge-turu" value={tur} onChange={e => sec(e.target.value)}>
      <option value="">Belge türü seçin</option>{belgeTurleri.map(t => <option key={t}>{t}</option>)}
    </select>}
    <label className="panel-ana-dugme detay-yukle">
      {dolu ? 'Sınıra ulaşıldı' : belge ? '+ Belge Yükle' : '+ Fotoğraf Ekle'}
      <input type="file" data-testid={grup + '-yukle'} disabled={dolu || (belge && !tur)}
        accept={Object.keys(formatlar).map(u => '.' + u).join(',')} onChange={({ target }) => {
          const dosya = target.files[0]
          target.value = ''
          if (dosya) yukle(grup, dosya, tur)
        }} />
    </label>
  </div>
}

function TeknikBelgeler({ belgeler, goster, sil }) {
  return <Tablo basliklar={['Belge Adı', 'Belge Türü', 'Format', 'Boyut', 'Yükleme Tarihi', 'İşlemler']} bos="Teknik belge yüklenmemiş.">
    {belgeler.map(b => <tr key={b.id}>
      <td>{b.dosyaAdi}</td><td>{b.belgeTuru}</td><td>{b.icerikTuru.split('/')[1].toUpperCase()}</td>
      <td>{(b.boyut / 1024).toLocaleString('tr-TR', { maximumFractionDigits: 1 })} KB</td><td>{tarih(b.yuklemeTarihi)}</td>
      <td><div className="detay-arac">
        <button data-testid={'belge-ac-' + b.id} onClick={() => goster(b)}>Görüntüle</button>
        <button data-testid={'belge-indir-' + b.id} onClick={() => goster(b, true)}>İndir</button>
        {sil && <button className="detay-sil" data-testid={'belge-sil-' + b.id} onClick={() => sil('belgeler', b)}>Sil</button>}
      </div></td>
    </tr>)}
  </Tablo>
}

export default function FotografBelgelerSekmesi({ api, id, fotograflar, belgeler, resim, ac, degisti, bekliyor, kilitle, saltOkunur, bolum }) {
  const [mesaj, bildir] = useState({})
  async function calistir(islem, basari, grup) {
    kilitle(true)
    bildir({ bilgi: 'İşlem sürüyor…' })
    try {
      await islem()
      if (grup) degisti(grup)
      bildir({ bilgi: basari })
    } catch (hata) {
      bildir({ hata: hata.message })
    } finally {
      kilitle(false)
    }
  }
  function yukle(grup, dosya, tur) {
    const hata = dosyaHatasi(dosya, grup)
    if (hata) return bildir({ hata })
    calistir(() => api.dosyaYukle(id, grup, { dosya, tur, yuklemeId: crypto.randomUUID() }, false),
      'Dosya yüklendi.', grup)
  }
  function sil(grup, dosya) {
    if (window.confirm(dosya.dosyaAdi + ' kalıcı olarak silinsin mi?')) {
      calistir(() => api.sil(id, grup, dosya.id), 'Dosya silindi.', grup)
    }
  }
  function goster(belge, indir) {
    calistir(async () => {
      const blob = await api.dosyaIcerigi(id, 'belgeler', belge.id)
      if (!indir) return ac(belge, blob)
      const link = document.createElement('a')
      link.href = URL.createObjectURL(blob)
      link.download = belge.dosyaAdi
      link.click()
      setTimeout(() => URL.revokeObjectURL(link.href), 1000)
    }, indir ? 'İndirme başlatıldı.' : '')
  }
  return <fieldset disabled={bekliyor}>
    {mesaj.hata && <p role="alert">{mesaj.hata}</p>}
    {mesaj.bilgi && <p role="status">{mesaj.bilgi}</p>}
    {bolum !== 'belgeler' && <section className="panel-kutu">
      <div className="detay-satir"><h2>Asansör Fotoğrafları</h2>
        {!saltOkunur && fotograflar.veri && <Yukleme grup="fotograflar" adet={fotograflar.veri.length} yukle={yukle} />}
      </div>
      <VeriAlani kaynak={fotograflar}>
        {fotograflar.veri?.length ? <div className="detay-galeri">{fotograflar.veri.map(f =>
          <article key={f.id} data-ana={f.ana} data-testid={'fotograf-' + f.id}>
            {resim(f)}<strong>{f.dosyaAdi}</strong><small>{tarih(f.yuklemeTarihi)}</small>
            <div className="detay-satir">
              {f.ana ? <span className="panel-rozet renk-yesil">Ana fotoğraf</span> : !saltOkunur &&
                <button data-testid={'ana-yap-' + f.id} onClick={() => calistir(() => api.anaYap(id, f.id),
                  'Ana fotoğraf değiştirildi.', 'fotograflar')}>Ana yap</button>}
              {!saltOkunur && <button className="detay-sil" data-testid={'fotograf-sil-' + f.id} onClick={() => sil('fotograflar', f)}>Sil</button>}
            </div>
          </article>)}</div> : <p className="detay-bos">Fotoğraf yüklenmemiş.</p>}
      </VeriAlani>
    </section>}
    {bolum !== 'fotograflar' && <section className="panel-kutu">
      <div className="detay-satir"><h2>Teknik Belgeler</h2>
        {!saltOkunur && belgeler.veri && <Yukleme grup="belgeler" adet={belgeler.veri.length} yukle={yukle} />}
      </div>
      <VeriAlani kaynak={belgeler}>
        {belgeler.veri && <TeknikBelgeler belgeler={belgeler.veri} goster={goster} sil={saltOkunur ? null : sil} />}
      </VeriAlani>
    </section>}
  </fieldset>
}
