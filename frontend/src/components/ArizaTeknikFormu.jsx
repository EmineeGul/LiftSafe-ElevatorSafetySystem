import { useEffect, useState } from 'react'
import ArizaKanitlari from './ArizaKanitlari.jsx'
import ArizaSonucFormu from './ArizaSonucFormu.jsx'
import IslemKarti from './bakim/IslemKarti.jsx'
import { oncelikler } from './bakim/BakimFiltreleri.jsx'
import { tarih } from './ArizaOrtak.jsx'

// Tarih girişleri, tarayıcının saat diliminden bağımsız olarak Türkiye saatidir.
function yerel(an) {
  return new Date(Date.parse(an) + 3 * 3600000).toISOString().slice(0, 23)
}

function Metin({ ad, etiket, deger, gerekli = false }) {
  return <label>{etiket}{gerekli && ' *'}
    <textarea name={ad} rows={3} required={gerekli} maxLength={4000} defaultValue={deger ?? ''} />
  </label>
}

function Kayitlar({ bulgu, liste, taslak, kaydet, kilitli, bekle }) {
  const [secim, sec] = useState(null)
  const ad = bulgu ? 'Teknik Bulgu' : 'Teknik Müdahale'
  const zaman = bulgu ? 'tespitZamani' : 'islemZamani'
  const tur = bulgu ? 'tespit' : 'islem'

  async function gonder(e) {
    e.preventDefault()
    const { an, aciklama, oncelik, sonucNotu } = Object.fromEntries(new FormData(e.currentTarget))
    const bilgi = { id:secim.id, [zaman]:an + '+03:00' }
    const veri = bulgu ? { ...bilgi, bulgu:{ aciklama, oncelik } } : { ...bilgi, aciklama, sonucNotu }
    if (await kaydet({ [tur]:veri })) sec(null)
  }

  return <IslemKarti ad={bulgu ? 'Teknik Bulgular' : 'Teknik Müdahale Kayıtları'}>
    {!kilitli && !secim && <button type="button" className="panel-ana-dugme" disabled={bekle}
      onClick={() => sec({})}>＋ {ad} Ekle</button>}
    {secim && <form onSubmit={gonder} key={secim.id ?? 'yeni'}>
      <fieldset className="bg-form" disabled={bekle}>
        <legend>{ad} {secim.id ? 'Düzenle' : 'Ekle'}</legend>
        <label>{bulgu ? 'Tespit' : 'İşlem'} zamanı (TSİ) *
          <input type="datetime-local" name="an" required step="any"
            defaultValue={secim.id ? yerel(secim[zaman]) : ''} />
        </label>
        {bulgu && <label>Öncelik *
          <select required name="oncelik" defaultValue={secim.oncelik ?? ''}>
            <option value="">Seçin</option>
            {Object.entries(oncelikler).map(([kod, ad]) => <option key={kod} value={kod}>{ad}</option>)}
          </select>
        </label>}
        <Metin ad="aciklama" etiket={bulgu ? 'Bulgu açıklaması' : 'Yapılan işlem'} deger={secim.aciklama} gerekli />
        {!bulgu && <Metin ad="sonucNotu" etiket="İşlem sonucu" deger={secim.sonucNotu} gerekli />}
        <div className="bg-sonuc">
          <button className="panel-ana-dugme">Kaydet</button>
          <button className="asansor-ikincil-dugme" type="button" onClick={() => sec(null)}>Vazgeç</button>
        </div>
      </fieldset>
    </form>}
    {!liste.length && <p>Henüz kayıt yok.</p>}
    {liste.map(r => <details key={r.id} className="teknik-satir">
      <summary>{tarih.format(new Date(r[zaman]))} · {bulgu && <b>{oncelikler[r.oncelik]} · </b>}
        {r.aciklama.slice(0, 65)}{r.aciklama.length > 65 && '…'}</summary>
      <p>{r.aciklama}</p>
      {bulgu ? <p>{r.kapanisZamani ? 'Kapalı' : 'Açık'}</p> : <p>Sonuç · {r.sonucNotu}</p>}
      {!kilitli && !r.kapanisZamani && r.mudahaleId === taslak?.id &&
        <button type="button" className="asansor-ikincil-dugme" disabled={bekle || !!secim}
          onClick={() => sec(r)}>Düzenle</button>}
    </details>)}
  </IslemKarti>
}

export default function ArizaTeknikFormu({ api, yol, kayit, ilk }) {
  const [veri, yaz] = useState(ilk)
  const [bekle, beklet] = useState(false)
  const [mesaj, bildir] = useState('')
  const taslak = veri.kayitlar.find(k => k.sonuc === 'TASLAK')
  const inceleme = taslak ?? veri.kayitlar.at(-1)
  const kilitli = !['MUDAHALE_BEKLIYOR','MUDAHALE_EDILIYOR'].includes(veri.durum)
  const kritik = veri.bulgular.filter(b => b.oncelik === 'KRITIK' && !b.kapanisZamani)

  useEffect(() => {
    if (!mesaj) return
    const zamanlayici = setTimeout(() => bildir(''), 6500)
    return () => clearTimeout(zamanlayici)
  }, [mesaj])

  async function kaydet(bolum) {
    const an = bolum.islem?.islemZamani ?? bolum.tespit?.tespitZamani
    if (an && (Date.parse(an) < Date.parse(kayit.bildirimZamani) || Date.parse(an) > Date.now())) {
      bildir('Tarih bildirim zamanı ile şimdi arasında olmalıdır.')
      return false
    }
    const alanlar = bolum.inceleme ? [bolum.inceleme.teknikInceleme]
      : bolum.islem ? [bolum.islem.aciklama, bolum.islem.sonucNotu] : bolum.tespit ? [bolum.tespit.bulgu.aciklama] : []
    if (bolum.cozum) alanlar.push(bolum.cozum.teknikSonuc === 'COZUMLENDI'
      ? bolum.cozum.cozumAciklamasi : bolum.cozum.gerekce)
    for (const k of bolum.kontroller ?? []) {
      alanlar.push(k.madde)
      if (k.uygun !== true) alanlar.push(k.aciklama)
    }
    if (alanlar.some(metin => !metin?.trim())) {
      bildir('Zorunlu alanları doldurun.')
      return false
    }
    if (kilitli || bekle) return false
    beklet(true)
    bildir('')
    try {
      const dosya = bolum instanceof FormData
      const cevap = await api(dosya ? yol + '/belgeler' : yol, new AbortController().signal,
        dosya ? bolum : { surum:veri.surum, ...bolum })
      yaz(cevap)
      bildir('Kaydedildi.')
      return true
    } catch (hata) {
      bildir(hata instanceof TypeError ? 'Servise ulaşılamadı.' : hata.message)
      return false
    } finally {
      beklet(false)
    }
  }

  function gonder(e) {
    e.preventDefault()
    kaydet({ inceleme:Object.fromEntries(new FormData(e.currentTarget)) })
  }

  const ortak = { taslak, kilitli, bekle, kaydet }
  return <>
    {kritik.length > 0 && <div className="teknik-uyari" role="alert">
      <strong>{kritik.length} açık kritik bulgu</strong>
      {kritik.map(b => <p key={b.id}>{b.aciklama}</p>)}
    </div>}
    <form id="teknik-inceleme" onSubmit={gonder}>
      <fieldset className="teknik-grup" disabled={kilitli || bekle}>
        <IslemKarti ad="İlk Teknik İnceleme">
          <p>Bildirilen belirtiler · {kayit.belirtiler || '—'}</p>
          <div className="bg-form">
            <Metin ad="teknikInceleme" etiket="Doğrulanan gözlemler" deger={inceleme?.teknikInceleme} gerekli />
          </div>
        </IslemKarti>
        <IslemKarti ad="Arıza Teşhisi">
          <div className="bg-form">
            <Metin ad="olasiNeden" etiket="Olası neden" deger={inceleme?.olasiNeden} />
            <Metin ad="dogrulananNeden" etiket="Doğrulanmış neden" deger={inceleme?.dogrulananNeden} />
            <Metin ad="teshis" etiket="Teşhis notları" deger={inceleme?.teshis} />
          </div>
        </IslemKarti>
      </fieldset>
    </form>
    <Kayitlar {...ortak} liste={veri.islemler} />
    <Kayitlar {...ortak} bulgu liste={veri.bulgular} />
    <IslemKarti ad="Değiştirilen Parça Bilgileri">
      <fieldset className="bg-form" disabled>
        <Metin ad="parca" etiket="Parça adı" />
        <Metin ad="degisim" etiket="Değişim gerekçesi" />
      </fieldset>
    </IslemKarti>
    <ArizaKanitlari {...ortak} api={api} id={kayit.id} veri={veri} />
    <ArizaSonucFormu {...ortak} kayit={kilitli ? inceleme : taslak} kontroller={veri.kontroller} />
    <div className="teknik-bildirim" role="status">{bekle ? 'Kaydediliyor…' : mesaj}</div>
  </>
}
