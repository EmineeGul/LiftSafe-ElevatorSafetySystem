import { useState } from 'react'
import { Genel, TarihSaat } from './YeniBakimPlanlamaSayfasi.jsx'
import { Kimlik } from './BakimDetaySayfasi.jsx'
import { tarih } from '../components/bakim/BakimTablosu.jsx'
import { turler, oncelikler } from '../components/bakim/BakimFiltreleri.jsx'
import './BakimDuzenlemeSayfasi.css'

function Kart({ ad, alanlar, children }) {
  return <section className="panel-kutu">
    <h2>{ad}</h2>
    {alanlar && <dl>{Object.entries(alanlar).map(([etiket, deger]) =>
      <div key={etiket}><dt>{etiket}</dt><dd>{deger || '—'}</dd></div>)}</dl>}
    {children}
  </section>
}

const zaman = an => an ? new Date(an).toLocaleString('tr-TR') : '—'
const alanlar = { baslik:'Bakım başlığı', oncelik:'Öncelik', talimat:'Özel bakım talimatları' }

export default function BakimDuzenlemeSayfasi({ b, api, sirket }) {
  const kayit = { baslik:b.baslik, oncelik:b.oncelik, talimat:b.talimat ?? '' }
  const [form, ayarla] = useState(kayit)
  const degisen = Object.keys(alanlar).filter(ad => kayit[ad] !== form[ad])
  const degistir = (ad, deger) => ayarla(onceki => ({ ...onceki, [ad]:deger }))
  const geri = () => { window.location.hash = '/bakimlar/' + b.id }
  const baslangic = b.baslangic?.slice(0,5) || ''
  const bitis = b.bitis?.slice(0,5) || ''
  const model = {
    p: { ...form, tur:b.tur, tarih:b.tarih, baslangic, bitis }, degistir,
    sure: b.dakika != null ? b.dakika + ' dk' : '',
    hatalar:{}, kontrol:{}
  }
  return <div className="yp bakim-duzenleme">
    <div className="yp-bas">
      <div><h1>Bakım Bilgilerini Düzenle</h1><p>Mevcut bakım planını ve görev bilgilerini inceleyin.</p></div>
      <button onClick={geri}>← Bakım Detayına Dön</button>
    </div>
    <div className="bm"><Kimlik b={b} api={api} /></div>
    <div className="yp-icerik">
      <div className="duzenleme-alanlari">
        <Kart ad="Bakım Yapılacak Asansör">
          <div className="yp-secili"><b>{b.kod} · {b.bina}</b><small>Salt okunur</small></div>
          <div className="yp-iki">
            <label>Şirket<input value={sirket} readOnly /></label>
            <label>Konum<input value={[b.ilce,b.il].filter(Boolean).join(' / ')} readOnly /></label>
            <label>Marka / Model<input value={[b.marka,b.model].filter(Boolean).join(' / ')} readOnly /></label>
            <label>Asansör Türü<input value={b.asansorTuru ?? ''} readOnly /></label>
          </div>
        </Kart>
        <Genel m={model} numara={b.numara} />
        <fieldset disabled><TarihSaat m={model} /></fieldset>
        <Kart ad="Sorumlu Teknik Personel">
          <div className="yp-iki">
            <label>Mevcut personel<input readOnly value={b.personel || '—'} /></label>
            <label>Yeni personel<select disabled><option>Personel seçin</option></select></label>
          </div>
        </Kart>
        <Kart ad="Bakım Kapsamı ve Kontrol Listesi">
          <label>Kontrol listesi şablonu<select disabled><option>{b.sablonAdi || '—'}</option></select></label>
          <div className="yp-iki">{b.kategoriler?.map((k,i) =>
            <div className="yp-secili" key={i}>{k.ad}<small>{k.maddeler.length} madde</small></div>)}</div>
        </Kart>
        <Kart ad="Özel Bakım Talimatları">
          <textarea aria-label="Özel bakım talimatları" rows={4} maxLength={1000} value={form.talimat}
            onChange={e => degistir('talimat', e.target.value)} />
          <small>{form.talimat.length} / 1000</small>
        </Kart>
        <Kart ad="Bakım Öncesi Referans Belgeleri">
          <p>Kayıtlı belge sayısı · {b.belgeSayisi ?? '—'}</p>
          {b.referansBelgeleri?.map(d => <div key={d.id}>{d.dosyaAdi}</div>)}
          <button disabled className="yp-birak" type="button">Referans belgesi ekle</button>
        </Kart>
        <Kart ad="Değişiklik Gerekçesi">
          <textarea disabled aria-label="Değişiklik gerekçesi" rows={4} placeholder="Planı neden değiştirdiğinizi açıklayın." />
        </Kart>
      </div>
      <aside>
        <Kart ad="Mevcut Bakım Planı" alanlar={{
          'Bakım no':b.numara, Tür:turler[b.tur], Öncelik:oncelikler[b.oncelik],
          Tarih:tarih(b.tarih), Başlangıç:baslangic, Bitiş:bitis, Süre:model.sure, Personel:b.personel
        }} />
        <Kart ad="Personel Müsaitliği"><strong>{b.personel || '—'}</strong><p>Müsaitlik kontrol edilmedi.</p></Kart>
        <Kart ad="Yapılan Değişiklikler">{degisen.length ? degisen.map(ad => <p key={ad}>{alanlar[ad]}</p>) : <p>Henüz değişiklik yapılmadı.</p>}</Kart>
        <Kart ad="Güncelleme Kontrolleri">
          {['Tarih ve saat','Personel ataması','Kontrol listesi','Değişiklik gerekçesi'].map(ad =>
            <label key={ad}><input type="checkbox" disabled /> {ad}</label>)}
        </Kart>
        <Kart ad="Kayıt Bilgileri" alanlar={{ Şirket:sirket, Planlayan:b.planlayan,
          Oluşturulma:zaman(b.olusturmaTarihi), 'Planlama tarihi':zaman(b.planIslemi),
          Güncelleyen:b.guncelleyen, Güncelleme:zaman(b.guncellemeTarihi), Sürüm:String(b.version) }} />
      </aside>
    </div>
    <div className="yp-alt panel-kutu">
      <div>Değişiklikler henüz kaydedilemez.</div>
      <button onClick={geri}>Vazgeç</button>
      <button disabled={!degisen.length} onClick={() => ayarla(kayit)}>Değişiklikleri Geri Al</button>
      <button type="submit" disabled>Değişiklikleri Kaydet</button>
    </div>
  </div>
}
