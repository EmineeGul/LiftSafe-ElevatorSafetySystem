import { useState } from 'react'
import AsansorFormBolumu, { AsansorFormKarti } from '../components/asansor/ekleme/AsansorFormBolumu.jsx'
import AsansorDuzenlemePanelleri from '../components/asansor/AsansorDuzenlemePanelleri.jsx'
import FotografBelgelerSekmesi from '../components/asansor/detay/FotografBelgelerSekmesi.jsx'
import { Onizleme, Resim } from '../components/asansor/detay/DosyaGorunumu.jsx'
import { VeriAlani } from '../components/asansor/detay/Ortak.jsx'
import UygunlukDurumuRozeti from '../components/asansor/UygunlukDurumuRozeti.jsx'
import useAsansorVerisi from '../hooks/useAsansorVerisi.js'
import useAsansorDuzenleme from '../hooks/useAsansorDuzenleme.js'
import useFotografIcerigi from '../hooks/useFotografIcerigi.js'
import { asansorBolumleri, notSiniri } from '../utils/asansorFormAlanlari.js'
import '../styles/asansor-duzenleme.css'

function planlama(bolum, personel) {
  if (bolum.id !== 'bakimDenetimBilgileri') return bolum
  return { ...bolum, baslik: 'Bakım ve Planlama Bilgileri',
    bilgi: 'Son bakım ve denetim tarihleri salt okunurdur. Planlanan tarihleri ve sorumluyu düzenleyebilirsiniz.',
    alanlar: bolum.alanlar.map(alan => alan.id === 'teknik-personel'
      ? { ...alan, secenekler: personel, bilgi: personel.some(p => !p.pasif) ? '' : 'Aktif teknisyen bulunamadı.' }
      : { ...alan, saltOkunur: ['son-bakim', 'son-denetim'].includes(alan.id) }) }
}

function DuzenlemeFormu(props) {
  const { api, id, detay, vazgec } = props
  const { form, hatalar, alanDegistir, notlariAyarla, farklar, personel, bekliyor, kilitle, kaydet, kaydediliyor, mesaj } =
    useAsansorDuzenleme(props)
  const fotograflar = useAsansorVerisi(api, id, 'fotograflar')
  const belgeler = useAsansorVerisi(api, id, 'belgeler')
  const getir = useFotografIcerigi(api, id, fotograflar)
  const [onizleme, goster] = useState(null)
  const ac = (dosya, blob) => goster({ ...dosya, blob })
  const resim = f => <Resim key={f.id} dosya={f} getir={getir} ac={ac} />
  const ana = fotograflar.veri?.find(f => f.ana)
  const a = detay.asansor

  // Dosya düğmeleri formu göndermeden kendi endpointlerini çağırır.
  function dosyaKarti(bolum) {
    return <div className="asansor-detay">
      <FotografBelgelerSekmesi {...{ api, id, fotograflar, belgeler, resim, ac, bekliyor, kilitle, bolum }}
        degisti={grup => (grup === 'belgeler' ? belgeler : fotograflar).yenile()} />
    </div>
  }

  return <>
    <section className="panel-kutu duzenleme-kimlik">
      <div className="asansor-detay">{ana ? resim(ana) : '—'}</div>
      <div><strong><span className="detay-kod">{a.kod}</span> {a.ad}</strong>
        <small>{[a.bina, a.ilce, a.il, a.marka, a.model].filter(Boolean).join(' · ')}</small></div>
      <span className="panel-rozet renk-slate">{a.kayitDurumu}</span>
      <UygunlukDurumuRozeti durum={a.uygunluk} />
    </section>
    <div className="ekleme-yerlesim">
      <div className="ekleme-sutun">
        <form id="duzenleme-formu" data-testid="asansor-duzenleme-formu" noValidate onSubmit={kaydet}>
          <fieldset className="ekleme-alan-grubu" disabled={kaydediliyor}>
            {asansorBolumleri.map(b => <AsansorFormBolumu key={b.id} bolum={planlama(b, personel)}
              degerler={form[b.id]} hatalar={hatalar} alanDegistir={alanDegistir} />)}
          </fieldset>
        </form>
        {dosyaKarti('belgeler')}
        <AsansorFormKarti id="not-baslik" baslik="Ek Bilgiler ve Teknik Notlar" ek={form.teknikNotlar.length + ' / ' + notSiniri}>
          <div className="ekleme-alan">
            <textarea form="duzenleme-formu" aria-labelledby="not-baslik" name="teknik-notlar" data-testid="teknik-notlar-input"
              disabled={kaydediliyor} rows={4} maxLength={notSiniri} value={form.teknikNotlar}
              onChange={e => notlariAyarla(e.target.value)} />
            {hatalar['teknik-notlar'] && <small className="ekleme-hata">{hatalar['teknik-notlar']}</small>}
          </div>
        </AsansorFormKarti>
      </div>
      <aside className="ekleme-sutun">
        {dosyaKarti('fotograflar')}
        <AsansorDuzenlemePanelleri detay={detay} farklar={farklar} />
      </aside>
    </div>
    {mesaj && <p className="ekleme-sunucu-hatasi" role="alert" data-testid="duzenleme-hatasi">{mesaj}</p>}
    <footer className="panel-kutu ekleme-islemler">
      <small>Fotoğraf ve belge işlemleri anında kaydedilir. Vazgeçmek bu işlemleri geri almaz.</small>
      <div>
        <button className="asansor-ikincil-dugme" data-testid="duzenleme-vazgec" disabled={bekliyor} onClick={vazgec}>Vazgeç</button>
        <button className="panel-ana-dugme" type="submit" form="duzenleme-formu" data-testid="duzenleme-kaydet"
          disabled={bekliyor || !farklar.length}>{kaydediliyor ? 'Kaydediliyor…' : 'Değişiklikleri Kaydet'}</button>
      </div>
    </footer>
    {onizleme && <div className="asansor-detay"><Onizleme dosya={onizleme} kapat={() => goster(null)} /></div>}
  </>
}

export default function AsansorDuzenlemeSayfasi(props) {
  const { api, id, vazgec } = props
  const gecerli = /^[1-9]\d{0,18}$/.test(id)
  const detay = useAsansorVerisi(api, id, gecerli && 'detay')
  const teknisyenler = useAsansorVerisi(api, id, gecerli && 'teknisyenler')
  return <div className="asansor-ekleme asansor-duzenleme">
    <div className="dashboard-ust">
      <div><h1>Asansör Bilgilerini Düzenle</h1>
        <p>Formu kaydetmeden önce değişiklikleri inceleyin. Fotoğraf ve belge işlemleri anında kaydedilir.</p></div>
      <button className="asansor-ikincil-dugme" data-testid="duzenleme-detaya-don" onClick={vazgec}>← Asansör Detayına Dön</button>
    </div>
    {!gecerli ? <p role="alert">Asansör bulunamadı.</p> : <VeriAlani kaynak={detay}>
      <VeriAlani kaynak={teknisyenler}>
        {detay.veri?.asansor.arsiv ? <p role="alert">Arşivlenmiş asansör salt okunurdur.</p>
          : <DuzenlemeFormu {...props} detay={detay.veri} teknisyenler={teknisyenler.veri} />}
      </VeriAlani>
    </VeriAlani>}
  </div>
}
