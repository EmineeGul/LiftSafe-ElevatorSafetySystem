import { useVeri } from '../hooks/useBakimListeleme.js'
import IslemGecmisi from '../components/bakim/IslemGecmisi.jsx'
import { TeknikBulgular, BakimBelgeleri, BakimRaporu } from '../components/bakim/BakimKayitlari.jsx'
import BakimSekmeleri from '../components/bakim/BakimSekmeleri.jsx'
import { Fotograf } from '../components/bakim/PlanOzetleri.jsx'
import { durum, sonuc, tarih } from '../components/bakim/BakimTablosu.jsx'
import { turler, oncelikler } from '../components/bakim/BakimFiltreleri.jsx'
import { useMemo, useState } from 'react'
import '../styles/bakim-yonetimi.css'

const sekmeler = ['Genel Bakış', 'Kontrol Listesi', 'Teknik Bulgular', 'Fotoğraflar ve Belgeler', 'Bakım Raporu', 'İşlem Geçmişi']
export function Kimlik({ b, api }) {
  const a = useMemo(() => ({ id:b.asansorId, ad:b.kod, fotograf:b.fotograf }), [b])
  return <section className="panel-kutu bm-kimlik" aria-label="Bakım kimliği">
    <div className="bm-asansor">
      {api && <Fotograf a={a} api={api} />}
      <div><b>{b.numara}</b><h2>{b.baslik || turler[b.tur]}</h2>
        <a href={api ? `#/asansorler/${b.asansorId}` : undefined}>{b.kod} · {b.bina}</a>
        <small>{[b.ilce,b.il].filter(Boolean).join(' / ')}</small>
      </div>
    </div>
    <div><p>Sorumlu personel</p>{b.personel || '—'}
      <small>{turler[b.tur]}</small></div>
    <div><p>Planlanan tarih</p>{tarih(b.tarih)}
      <small>{[b.baslangic,b.bitis].map(s => s?.slice(0,5) || '—').join(' – ')}
        {b.dakika != null && ` · ${b.dakika} dk`}</small></div>
    <div className="bm-etiketler">
      <div>Durum <span className={'bm-rozet '+b.durum}>{durum[b.durum]}</span></div>
      <div>Öncelik <span className={'bm-rozet '+b.oncelik}>{oncelikler[b.oncelik]}</span></div>
      <div>Sonuç {b.sonuc ? <span className={'bm-rozet '+b.sonuc}>{sonuc[b.sonuc]}</span> : '—'}</div>
    </div>
  </section>
}

function Surec({ b }) {
  const adimlar = [
    ['Planlama', b.planIslemi, null, Boolean(b.tarih)],
    ['Bakım başlangıcı', b.baslamaIslemi, b.baslama],
    ['Teknik kontroller', b.kontrolAni],
    ['Tamamlama', b.bitisIslemi, b.tamamlanma],
  ]
  return <ol className="panel-kutu bm-surec" aria-label="Bakım süreci">
    {adimlar.map(([ad, an, gun, plan]) => {
      const tamam = Boolean(an || gun || plan)
      return <li key={ad} className={tamam ? 'bm-bitti' : undefined}>
        {tamam && '✓ '}{ad}
        <small>{an ? new Date(an).toLocaleString('tr-TR', { dateStyle:'short', timeStyle:'short', timeZone:'Europe/Istanbul' })
          : gun ? tarih(gun) : plan ? 'Plan kaydı mevcut' : 'Kayıt yok'}</small>
      </li>
    })}
  </ol>
}

const islemler = {
  PLANLANDI: ['Başlat','Düzenle','Yeniden Planla','Personel Değiştir','İptal Et'],
  DEVAM_EDIYOR: ['Bakım İşlemine Devam Et','Kontrol Listesi','Teknik Bulgular'],
  TAMAMLANDI: ['Bakım Raporu','PDF İndir','Asansör Detayı'],
  GECIKTI: ['Başlat','Düzenle','Yeniden Planla','Personel Değiştir'],
  IPTAL_EDILDI: ['İşlem Geçmişi'],
}

function DetayIslemleri({ b, sec, yonetici, atanmis, bakimApi, yenile }) {
  const [bekle, beklet] = useState(false)
  const [hata, bildir] = useState('')
  const hedef = '#/bakimlar/' + b.id + '/gerceklestir'
  async function baslat() {
    beklet(true)
    bildir('')
    const adres = window.location.hash
    try {
      await bakimApi('/' + b.id + '/baslat', new AbortController().signal, {})
      if (window.location.hash === adres) {
        yenile()
        window.location.hash = hedef
      }
    } catch (e) {
      bildir(e.message)
    } finally {
      beklet(false)
    }
  }
  return <div className="bd-islemler">
    {islemler[b.durum]?.map(ad => {
      if (atanmis && ad === 'Başlat')
        return <button key={ad} disabled={bekle} onClick={baslat}>{bekle ? 'Başlatılıyor…' : ad}</button>
      if (atanmis && ad === 'Bakım İşlemine Devam Et') return <a key={ad} href={hedef}>{ad}</a>
      if (!yonetici) return null
      if (ad === 'Düzenle' && b.baslik && !b.baslama && !b.baslamaIslemi) return <a key={ad} href={'#/bakimlar/' + b.id + '/duzenle'}>{ad}</a>
      if (ad === 'Asansör Detayı') return <a key={ad} href={`#/asansorler/${b.asansorId}`}>{ad}</a>
      if (ad === 'Bakım Raporu') return <button key={ad} disabled>{ad}</button>
      if (sekmeler.includes(ad)) return <button key={ad} onClick={() => sec(ad)}>{ad}</button>
      return <button key={ad} disabled title="Bu işlem henüz kullanıma açık değil.">{ad}</button>
    })}
    {hata && <span role="alert">{hata}</span>}
    {yonetici && b.durum !== 'IPTAL_EDILDI' && <small>Pasif işlemler henüz kullanıma açık değil.</small>}
  </div>
}

export default function BakimDetaySayfasi({ model, asansorApi, bakimApi, geri, yonetici, atanmis }) {
  const kayit = model.veri?.[0]
  const teknik = useVeri(bakimApi,kayit && '/'+kayit.id+'/kontrol-maddeleri|/'+kayit.id+'/bulgular')
  const maddeler = teknik.veri?.[0]
  const kontrolAni = maddeler?.reduce((an,m) => m.kayitTarihi && (!an || Date.parse(m.kayitTarihi)>Date.parse(an))
    ? m.kayitTarihi : an,null)
  const b = kayit && { ...kayit, kontrolAni, maddeler, bulguSayisi:teknik.veri?.[1].length }
  const [aktif, sec] = useState(sekmeler[0])
  return <div className="bm">
    <div className="bm-baslik">
      <div><h1>Bakım Detay</h1></div>
      <button type="button" onClick={geri}>← Bakım Listesine Dön</button>
    </div>
    {model.hata ? <div role="alert">{model.hata} {model.tekrar && <button onClick={model.tekrar}>Yeniden Dene</button>}</div>
      : !b ? <p role="status">Bakım bilgileri yükleniyor…</p>
      : <>
        <DetayIslemleri b={b} sec={sec} yonetici={yonetici} atanmis={atanmis} bakimApi={bakimApi} yenile={model.tekrar} />
        <Kimlik b={b} api={asansorApi} />
        {b.gecikmeGun > 0 && <p className="GECIKTI">{b.gecikmeGun} gün gecikti</p>}
        {b.durum === 'IPTAL_EDILDI' && <p>İptal tarihi · {tarih(b.iptalTarihi)}　 İptal gerekçesi · {b.iptalNedeni || 'Kaydedilmedi'}</p>}
        <Surec b={b} />
        {b.baslamaIslemi && b.bitisIslemi && <p>Bakım süresi · {Math.floor((Date.parse(b.bitisIslemi)-Date.parse(b.baslamaIslemi))/1000)} saniye</p>}
        {teknik.hata && <p role="alert">{teknik.hata} <button onClick={teknik.tekrar}>Tekrar dene</button></p>}
      </>}
    <nav className="bm-sekmeler" aria-label="Bakım detayları">
      {(yonetici ? sekmeler : sekmeler.filter(ad => ad !== sekmeler[4])).map(ad => <button type="button" key={ad} aria-pressed={aktif === ad}
        onClick={() => sec(ad)}>{ad}</button>)}
    </nav>
    {b && maddeler && (aktif === sekmeler[0] || aktif === sekmeler[1]) &&
      <BakimSekmeleri yonetici={yonetici} b={b} kontrol={aktif === sekmeler[1]} />}
    {b && aktif === sekmeler[2] && <TeknikBulgular id={b.id} api={bakimApi} />}
    {b && aktif === sekmeler[3] && <BakimBelgeleri b={b} api={bakimApi} />}
    {b && aktif === sekmeler[4] && <BakimRaporu durum={b.durum} />}
    {b && aktif === sekmeler[5] && <IslemGecmisi id={b.id} api={bakimApi} />}
  </div>
}
