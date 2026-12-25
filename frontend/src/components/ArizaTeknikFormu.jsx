import { useEffect, useRef, useState } from 'react'
import { Alanlar, ArizaUstBilgi } from './ArizaUstBilgi.jsx'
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

function Kayitlar({ bulgu, liste, taslak, vazgec, kilitli, bekle }) {
  const [secim, sec] = useState(null)
  const ad = bulgu ? 'Teknik Bulgu' : 'Teknik Müdahale'
  const zaman = bulgu ? 'tespitZamani' : 'islemZamani'
  const tur = bulgu ? 'tespit' : 'islem'

  return <IslemKarti ad={bulgu ? 'Teknik Bulgular' : 'Teknik Müdahale Kayıtları'}>
    {!kilitli && !secim && <button type="button" className="panel-ana-dugme" disabled={bekle}
      onClick={() => sec({})}>＋ {ad} Ekle</button>}
    {secim && <form data-bolum={tur} data-id={secim.id} key={secim.id ?? 'yeni'}>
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
          <button className="asansor-ikincil-dugme" type="button" onClick={() => { sec(null); vazgec(tur) }}>Vazgeç</button>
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

function bolumOku(form) {
  const tur = form.dataset.bolum
  const alanlar = new FormData(form)
  if (tur === 'kontroller') {
    const uygun = alanlar.getAll('uygun')
    const aciklama = alanlar.getAll('aciklama')
    return alanlar.getAll('madde').map((madde,i) => ({ madde, uygun:JSON.parse(uygun[i]), aciklama:aciklama[i] }))
  }
  const veri = Object.fromEntries(alanlar)
  const id = Number(form.dataset.id) || null
  const { an, aciklama, oncelik, sonucNotu } = veri
  if (tur === 'islem') return { id, islemZamani:an + '+03:00', aciklama, sonucNotu }
  if (tur === 'tespit') return { id, tespitZamani:an + '+03:00', bulgu:{ aciklama, oncelik } }
  return veri
}

export default function ArizaTeknikFormu({ api, yol, kayit, ilk, degisiklik, islemSuruyor, OzetPaneli }) {
  const formlar = useRef(null)
  const pencere = useRef(null)
  const [kirli, ayarla] = useState([])
  const [anahtar, yenile] = useState({})
  const [bitti, bitir] = useState(false)
  const [simdi, saat] = useState(kayit.sorguZamani)
  function degistirildi(tur) {
    if (tur) ayarla(eski => eski.includes(tur) ? eski : [...eski, tur])
  }
  function vazgec(tur) {
    ayarla(eski => eski.filter(t => t !== tur))
  }

  useEffect(() => {
    degisiklik.current = kirli.length > 0
    function uyar(e) {
      if (degisiklik.current || islemSuruyor.current) {
        e.preventDefault()
        e.returnValue = true
      }
    }
    window.addEventListener('beforeunload', uyar)
    return () => {
      degisiklik.current = false
      window.removeEventListener('beforeunload', uyar)
    }
  }, [kirli, degisiklik, islemSuruyor])

  useEffect(() => {
    const bas = Date.now()
    const sure = setInterval(() => saat(new Date(Date.parse(kayit.sorguZamani) + Date.now() - bas).toISOString()), 30000)
    return () => clearInterval(sure)
  }, [kayit.sorguZamani])
  const [veri, yaz] = useState(ilk)
  const [bekle, beklet] = useState(false)
  const [mesaj, bildir] = useState('')
  const taslak = veri.kayitlar.find(k => k.sonuc === 'TASLAK')
  const kilitli = !['MUDAHALE_BEKLIYOR','MUDAHALE_EDILIYOR'].includes(veri.durum)
  const inceleme = taslak ?? (kilitli ? veri.kayitlar.at(-1) : null)
  const kritik = veri.bulgular.filter(b => b.oncelik === 'KRITIK' && !b.kapanisZamani)

  useEffect(() => {
    if (!mesaj) return
    const zamanlayici = setTimeout(() => bildir(''), 6500)
    return () => clearTimeout(zamanlayici)
  }, [mesaj])

  const aktif = kilitli ? inceleme : taslak
  const kontroller = veri.kontroller.filter(k => k.mudahaleId === aktif?.id)
  const islemler = veri.islemler.filter(i => i.mudahaleId === aktif?.id)
  const cozuldu = aktif?.teknikSonuc === 'COZUMLENDI'
  const not = cozuldu ? aktif?.cozumAciklamasi : aktif?.gerekce
  const adimlar = [
    ['Teknik inceleme', aktif?.teknikInceleme?.trim() && !kirli.includes('inceleme')],
    ['Müdahale kaydı', islemler.length > 0 && !kirli.includes('islem')],
    ['Test ve kontroller', kontroller.length > 0 && !kirli.includes('kontroller')
      && (!cozuldu || !kontroller.some(k => k.uygun === false))],
    ['Teknik sonuç', aktif?.teknikSonuc && not?.trim() && !kirli.includes('cozum')],
    ...(cozuldu ? [['Açık kritik bulgu yok', !kritik.length && !kirli.includes('tespit')]] : [])
  ]
  const adet = adimlar.filter(([,tam]) => tam).length
  const hazir = taslak && adet === adimlar.length && !kirli.length && !bekle
  const degisen = kirli.filter(t => t !== 'belge')

  async function kaydet(bolum, son = false) {
    if (kilitli || islemSuruyor.current || (son && !hazir)) return false
    islemSuruyor.current = true
    beklet(true)
    bildir('')
    try {
      const dosya = bolum instanceof FormData
      const ek = son ? '/tamamla' : dosya ? '/belgeler' : ''
      const cevap = await api(yol + ek, new AbortController().signal,
        dosya ? bolum : { surum:veri.surum, ...bolum })
      yaz(cevap)
      // Yalnızca başarıyla yazılan satırın düzenleyicisini sıfırla.
      if (bolum.islem || bolum.tespit) yenile(eski => ({
        islem:bolum.islem ? cevap.surum : eski.islem,
        tespit:bolum.tespit ? cevap.surum : eski.tespit
      }))
      ayarla(eski => eski.filter(t => dosya ? t !== 'belge' : !(t in bolum)))
      if (son) bitir(true)
      else bildir(dosya ? 'Belgeler yüklendi.' : 'Taslak kaydedildi.')
      return true
    } catch (hata) {
      if (son) pencere.current.close()
      bildir(hata instanceof TypeError ? 'Servise ulaşılamadı.' : hata.message)
      return false
    } finally {
      islemSuruyor.current = false
      beklet(false)
    }
  }

  // Değişen bölümler aynı sürümle tek işlemde yazılır.
  function taslakKaydet(turler) {
    const paket = {}
    for (const tur of turler) {
      const form = formlar.current.querySelector('form[data-bolum="' + tur + '"]')
      if (!form?.reportValidity()) return
      paket[tur] = bolumOku(form)
    }
    kaydet(paket)
  }

  function gonder(e) {
    e.preventDefault()
    const tur = e.target.dataset.bolum
    if (tur !== 'belge') taslakKaydet([tur])
  }

  const detay = '#/arizalar/' + kayit.id
  const ortak = { taslak, kilitli, bekle, kaydet, vazgec, degistirildi }
  const ilkIslem = veri.islemler[0]?.islemZamani
  const baslangic = kayit.mudahaleBaslangici || ilkIslem
  if (bitti) return <IslemKarti ad="Müdahale kaydedildi">
    <p role="status">{veri.durum === 'COZUMLENDI' ? 'Arıza çözümlendi.' : 'Arıza açık bırakıldı.'}</p>
    <div className="bg-sonuc">
      <a className="panel-ana-dugme" href={detay}>Arıza Detayı</a>
      <a className="asansor-ikincil-dugme" href="#/arizalar">Arıza Listesi</a>
      {veri.durum === 'COZUMLENDI' && <a href={detay + '/rapor'}>Çözüm Raporu</a>}
    </div>
  </IslemKarti>
  return <>
    <ArizaUstBilgi kayit={{ ...kayit, sorguZamani:simdi, mudahaleBaslangici:baslangic }} />
    <div className="bg-alan">
    <div className="bg-sutun" ref={formlar} onSubmit={gonder}
      onChange={e => degistirildi(e.target.form?.dataset.bolum)}
      onDrop={e => { if (e.target.closest('[data-bolum="belge"]')) degistirildi('belge') }}>
    {kritik.length > 0 && <div className="teknik-uyari" role="alert">
      <strong>{kritik.length} açık kritik bulgu</strong>
      {kritik.map(b => <p key={b.id}>{b.aciklama}</p>)}
    </div>}
    <form id="teknik-inceleme" data-bolum="inceleme">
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
      {!kilitli && <button className="panel-ana-dugme" disabled={bekle}>İnceleme ve Teşhisi Kaydet</button>}
    </form>
    <Kayitlar key={'i' + anahtar.islem} {...ortak} liste={veri.islemler} />
    <Kayitlar key={'b' + anahtar.tespit} {...ortak} bulgu liste={veri.bulgular} />
    <IslemKarti ad="Değiştirilen Parça Bilgileri">
      <fieldset className="bg-form" disabled>
        <Metin ad="parca" etiket="Parça adı" />
        <Metin ad="degisim" etiket="Değişim gerekçesi" />
      </fieldset>
    </IslemKarti>
    <ArizaKanitlari {...ortak} api={api} id={kayit.id} veri={veri} />
    <ArizaSonucFormu {...ortak} kayit={kilitli ? inceleme : taslak} kontroller={veri.kontroller} />
    </div>
    <OzetPaneli kayit={kayit}>
      <IslemKarti ad="Tamamlama kontrolleri">
        <progress max={adimlar.length} value={adet} aria-label="İlerleme" /> {adet}/{adimlar.length}
        {adimlar.map(([ad,tam]) => <p key={ad}>{tam ? '✓' : '○'} {ad}</p>)}
        {cozuldu && kontroller.some(k => k.uygun === false) && <p>Başarısız kontrol çözümü engelliyor.</p>}
      </IslemKarti>
      <IslemKarti ad="Kayıt özeti">
        <Alanlar bilgiler={{ İşlem:veri.islemler.length, 'Açık bulgu':veri.bulgular.filter(b => !b.kapanisZamani).length,
          'Kritik açık':kritik.length, Belge:veri.belgeSayisi, 'Bu müdahaledeki kontrol':kontroller.length,
          'Son kayıt':inceleme && tarih.format(new Date(inceleme.kayitZamani)) }} />
      </IslemKarti>
    </OzetPaneli>
    </div>
    <div className="teknik-bildirim" role="status">{bekle ? 'Kaydediliyor…' : mesaj}</div>
    <footer className="panel-kutu bg-islem">
      <strong>{kayit.numara}</strong>
      {kirli.length > 0 && <span>{kirli.includes('belge') ? 'Belgeleri ayrıca yükleyin.' : 'Kaydedilmemiş değişiklikler var.'}</span>}
      {veri.durum === 'COZUMLENDI' && <a href={detay + '/rapor'}>Çözüm Raporu</a>}
      {!kilitli && <>
        <button disabled={bekle || !degisen.length} onClick={() => taslakKaydet(degisen)}>Taslağı Kaydet</button>
        <button disabled={!hazir} onClick={() => pencere.current.showModal()}>Müdahaleyi Tamamla</button>
      </>}
    </footer>
    <dialog className="panel-ayrinti teknik-onay" ref={pencere} aria-labelledby="onay-baslik"
      onCancel={e => { if (bekle) e.preventDefault() }}>
      <small>{kayit.numara} · {islemler.length} işlem · {kontroller.length} kontrol</small>
      <h2 id="onay-baslik">Müdahaleyi tamamla</h2>
      <strong>{cozuldu ? 'Arıza çözümlenecek.' : aktif?.teknikSonuc === 'EK_MUDAHALE_GEREKLI'
        ? 'Ek müdahale gerekiyor. Arıza açık kalacak.' : 'Arıza çözümlenemedi. Kayıt açık kalacak.'}</strong>
      <p>{not}</p>
      <p>Bulgular ve asansörün kullanım uygunluğu değişmez. Bu müdahale artık düzenlenemez.</p>
      <div className="bg-sonuc">
        <button className="asansor-ikincil-dugme" disabled={bekle} onClick={() => pencere.current.close()}>Vazgeç</button>
        <button className="panel-ana-dugme" disabled={!hazir}
          onClick={() => kaydet({ taslakId:taslak.id }, true)}>{bekle ? 'Kaydediliyor…' : 'Onayla ve Tamamla'}</button>
      </div>
    </dialog>
  </>
}
