import { useEffect, useState } from 'react'
import { useVeri } from '../hooks/useBakimListeleme.js'
import { BulguFormu, BulguOzeti } from '../components/bakim/BulguFormu.jsx'
import { Kimlik } from './BakimDetaySayfasi.jsx'
import { durum, sonuc, tarih } from '../components/bakim/BakimTablosu.jsx'
import '../styles/bakim-gerceklestirme.css'

const istatistikler = ['Toplam kontrol', 'Tamamlanan', 'Bekleyen', 'Uygun', 'Uygun değil', 'Uygulanamaz']

function GecenSure({ baslama }) {
  const [simdi, ayarla] = useState(Date.now)
  useEffect(() => {
    if (!baslama) return
    const zamanlayici = setInterval(() => ayarla(Date.now()), 1000)
    return () => clearInterval(zamanlayici)
  }, [baslama])
  if (!baslama) return '—'
  const sn = Math.max(0, Math.floor((simdi - Date.parse(baslama)) / 1000))
  return [Math.floor(sn / 3600), Math.floor(sn / 60) % 60, sn % 60]
    .map(n => String(n).padStart(2, '0')).join(':')
}

function Kart({ ad, children }) {
  return <section className="panel-kutu bg-kart">
    <h2>{ad}</h2>
    {children || <p>Henüz görüntülenemiyor.</p>}
  </section>
}

const secenekler = {
  DEGERLENDIRILMEDI: 'Değerlendirilmedi', UYGUN: 'Sorun yok',
  UYGUN_DEGIL: 'Sorun Tespit Edildi', UYGULANAMAZ: 'Uygulanamaz',
}

function dogrula(madde, form) {
  if (form.sonuc === 'UYGULANAMAZ' && !madde.uygulanamazIzni) return 'Bu madde için uygulanamaz izni yok.'
  if (Array.from(form.aciklama).length > 1000) return 'Açıklama en fazla 1000 karakter olabilir.'
  if (!form.aciklama.trim()) {
    if (form.sonuc === 'UYGUN_DEGIL') return 'Sorunu açıklayın.'
    if (form.sonuc === 'UYGULANAMAZ') return 'Uygulanamama gerekçesini yazın.'
  }
}

function alanlar(m) {
  return { sonuc: m.sonuc, aciklama: m.aciklama ?? '', version: m.version }
}

function Kontroller({ id, bakimApi, degisiklik, islemSuruyor, zamanAyarla }) {
  const yol = '/' + id + '/kontrol-maddeleri'
  const [liste, listeAyarla] = useState(null)
  const [tekrar, yenile] = useState(0)
  const [aktif, sec] = useState(null)
  const [formlar, formAyarla] = useState({})
  const [bekle, beklet] = useState(false)
  const [hata, hataAyarla] = useState('')
  const [mesaj, bildir] = useState('')
  const [cakisma, karsilastir] = useState(null)
  const bulguYolu = '/' + id + '/bulgular'
  const bulgular = useVeri(bakimApi, bulguYolu)
  const [taslaklar, taslakAyarla] = useState({})
  const kirli = Object.keys(formlar).length > 0 || Object.keys(taslaklar).length > 0

  useEffect(() => {
    const denetleyici = new AbortController()
    const { signal } = denetleyici
    bakimApi(yol, signal).then(veri => {
      if (!signal.aborted) listeAyarla(veri)
    }).catch(e => {
      if (!signal.aborted) hataAyarla(e.message)
    })
    return () => denetleyici.abort()
  }, [bakimApi, yol, tekrar])

  useEffect(() => {
    degisiklik.current = kirli
    function uyar(e) {
      if (kirli || islemSuruyor.current) {
        e.preventDefault()
        e.returnValue = true
      }
    }
    window.addEventListener('beforeunload', uyar)
    return () => {
      window.removeEventListener('beforeunload', uyar)
      degisiklik.current = null
    }
  }, [kirli, degisiklik, islemSuruyor])

  if (!liste) return hata ? <div role="alert">{hata} <button onClick={() => {
    hataAyarla('')
    yenile(n => n + 1)
  }}>Tekrar dene</button></div> : <p role="status">Kontroller yükleniyor…</p>
  if (!liste.length) return <p>Bu bakıma ait kontrol maddesi bulunamadı.</p>

  const madde = liste.find(m => m.id === aktif) ?? liste[0]
  const form = formlar[madde.id] ?? alanlar(madde)
  const taslak = taslaklar[madde.id]
  const sorunVar = form.sonuc === 'UYGUN_DEGIL'
  const hazir = sorunVar && !formlar[madde.id] && !cakisma
  const sorun = dogrula(madde, form)
  const sonraki = liste[liste.indexOf(madde) + 1]
  const kategoriler = [...new Map(liste.map(m => [m.kategoriNo, m.kategori]))]
  const say = kod => liste.filter(m => m.sonuc === kod).length
  const kalan = say('DEGERLENDIRILMEDI')
  const biten = liste.length - kalan
  const sayilar = [liste.length, biten, kalan, say('UYGUN'), say('UYGUN_DEGIL'), say('UYGULANAMAZ')]
  const oran = Math.round(100 * biten / liste.length)

  function goster(m) {
    sec(m.id)
    hataAyarla('')
    bildir('')
  }

  function duzenle(yeni, kaynak = madde) {
    const kopya = { ...formlar }
    if (yeni.sonuc === kaynak.sonuc && yeni.aciklama === (kaynak.aciklama ?? '')) delete kopya[kaynak.id]
    else kopya[kaynak.id] = yeni
    formAyarla(kopya)
    hataAyarla('')
    bildir('')
  }

  function bulguDuzenle(yeni) {
    const kopya = { ...taslaklar }
    if (yeni) kopya[madde.id] = { ...yeni, maddeId:madde.id, istekId:crypto.randomUUID() }
    else delete kopya[madde.id]
    taslakAyarla(kopya)
    hataAyarla('')
    bildir('')
  }

  async function bulguKaydet() {
    if (!hazir || !taslak || islemSuruyor.current) return
    islemSuruyor.current = true
    beklet(true)
    hataAyarla('')
    bildir('')
    try {
      const kayit = await bakimApi(bulguYolu, new AbortController().signal, taslak)
      if (!kayit?.numara || kayit.maddeId !== madde.id) throw Error('Bulgu yanıtı doğrulanamadı.')
      bulguDuzenle(null)
      bildir(kayit.numara + ' teknik bulgusu kaydedildi.')
      zamanAyarla(new Date(kayit.tarih).toLocaleTimeString('tr-TR'))
      bulgular.tekrar()
    } catch (e) {
      hataAyarla(e instanceof TypeError ? 'Bulgu kaydı doğrulanamadı. Yeniden deneyin.' : e.message)
    } finally {
      islemSuruyor.current = false
      beklet(false)
    }
  }

  async function kaydet(ilerle) {
    if (sorun || islemSuruyor.current || cakisma) return
    islemSuruyor.current = true
    beklet(true)
    bildir('')
    hataAyarla('')
    const { signal } = new AbortController()
    try {
      const kayit = await bakimApi(yol + '/' + madde.id, signal, form, 'PUT')
      if (kayit?.id !== madde.id || kayit.version !== form.version + 1)
        throw Error('Kayıt yanıtı doğrulanamadı.')
      listeAyarla(liste.map(m => m.id === kayit.id ? kayit : m))
      duzenle(alanlar(kayit), kayit)
      if (ilerle && sonraki) sec(sonraki.id)
      zamanAyarla(new Date().toLocaleTimeString('tr-TR'))
      bildir(madde.madde + ' kaydedildi.')
    } catch (e) {
      hataAyarla(e.message)
      if (e.durum === 409) {
        try {
          const guncel = await bakimApi(yol, signal)
          const kayit = guncel.find(m => m.id === madde.id)
          if (kayit && kayit.version !== form.version) {
            listeAyarla(guncel)
            karsilastir(kayit)
          }
        } catch (okuHatasi) {
          hataAyarla(e.message + ' ' + okuHatasi.message)
        }
      }
    } finally {
      islemSuruyor.current = false
      beklet(false)
    }
  }

  return <>
    <section className="panel-kutu bg-istatistik" aria-label="Kontrol istatistikleri">
      {istatistikler.map((ad, i) => <div key={ad}><p>{ad}</p><strong>{sayilar[i]}</strong></div>)}
      <label>Kontrol listesi ilerlemesi <span>%{oran}</span></label>
      <div className="bg-cubuk" aria-hidden="true"><div style={{ width: oran + '%' }} /></div>
    </section>
    <div className="bg-alan">
      <Kart ad="Kontrol Kategorileri">
        {kategoriler.map(([no, ad]) => {
          const grup = liste.filter(m => m.kategoriNo === no)
          return <button className="bg-sec" key={no} disabled={bekle || !!cakisma}
            aria-pressed={no === madde.kategoriNo} onClick={() => goster(grup[0])}>
            {ad} {grup.some(m => formlar[m.id] || taslaklar[m.id]) && ' •'}
            <small>{grup.filter(m => m.sonuc !== 'DEGERLENDIRILMEDI').length}/{grup.length}</small>
          </button>
        })}
      </Kart>
      <div className="bg-sutun">
        <Kart ad="Aktif Kontrol Listesi">
          {liste.filter(m => m.kategoriNo === madde.kategoriNo).map(m =>
            <button key={m.id} className="bg-sec" disabled={bekle || !!cakisma}
              aria-pressed={m.id === madde.id} onClick={() => goster(m)}>
              {m.maddeNo}. {m.madde}
              <small>{formlar[m.id] || taslaklar[m.id] ? 'Kaydedilmedi' : secenekler[m.sonuc]}</small>
            </button>)}
          <fieldset className="bg-form" disabled={bekle || !!cakisma}>
            <legend>{madde.madde}</legend>
            <div className="bg-sonuc">{Object.entries(secenekler).map(([kod, ad]) =>
              <label key={kod}><input type="radio" name="kontrol" checked={form.sonuc === kod}
                disabled={kod === 'UYGULANAMAZ' && !madde.uygulanamazIzni}
                onChange={() => duzenle({ ...form, sonuc: kod })} />{ad}</label>)}</div>
            {!madde.uygulanamazIzni && <small>Bu madde için “Uygulanamaz” seçimine izin verilmiyor.</small>}
            <label>Teknik açıklama <span>{Array.from(form.aciklama).length}/1000</span>
              <textarea rows={4} value={form.aciklama} onChange={e => duzenle({ ...form, aciklama: e.target.value })} />
            </label>
            {sorun && <p role="alert">{sorun}</p>}
            <div className="bg-sonuc">
              <button className="asansor-ikincil-dugme" disabled={!!sorun || !formlar[madde.id]}
                onClick={() => kaydet(false)}>Kaydet</button>
              <button className="panel-ana-dugme" disabled={!!sorun || !sonraki}
                onClick={() => kaydet(true)}>Kaydet ve Sonraki Kontrol</button>
            </div>
          </fieldset>
          {sorunVar && <BulguFormu madde={madde} form={taslak} degistir={bulguDuzenle}
            kaydet={bulguKaydet} hazir={hazir} bekle={bekle || !!cakisma} />}
          {!sorunVar && taslak && <p>Kaydedilmemiş bulgu için “Sorun Tespit Edildi” seçin.
            <button disabled={bekle || !!cakisma} onClick={() => bulguDuzenle(null)}>Bulgu formunu temizle</button></p>}
          {hata && <p role="alert">{hata}</p>}
          {cakisma && <div className="bg-sutun">
            <p>Sunucudaki sonuç: {secenekler[cakisma.sonuc]} · {cakisma.aciklama || 'Açıklama yok'}</p>
            <button onClick={() => { duzenle(alanlar(cakisma)); karsilastir(null) }}>Sunucudaki kaydı kullan</button>
            <button onClick={() => { duzenle({ ...form, version: cakisma.version }); karsilastir(null) }}>
              Düzenlememi koru ve yeniden incele</button>
          </div>}
          <p role="status">{bekle ? 'Kaydediliyor…' : mesaj}</p>
        </Kart>
        <Kart ad="Genel Bakım Açıklaması">
          <textarea disabled rows={4} aria-label="Genel bakım açıklaması" />
        </Kart>
        <Kart ad="Bakım Sonucu">
          <div className="bg-sonuc">{Object.values(sonuc).map(ad =>
            <label key={ad}><input type="radio" disabled />{ad}</label>)}</div>
        </Kart>
      </div>
      <aside className="bg-sutun">
        <Kart ad="Bakım Özeti" />
        <Kart ad="Teknik Bulgular"><BulguOzeti model={bulgular} /></Kart>
        <Kart ad="Fotoğraflar ve Belgeler" />
        <Kart ad="Tamamlama Doğrulamaları" />
      </aside>
    </div>
  </>
}

export default function BakimGerceklestirmeSayfasi({ id, model, api, ...kontrol }) {
  const [sonKayit, zamanAyarla] = useState('')
  const b = model.veri?.[0]
  return <div className="bm bg-ekran">
    <div className="bm-baslik">
      <div><h1>Bakım Gerçekleştirme</h1></div>
      <a href={'#/bakimlar/' + id}>← Bakım Detayına Dön</a>
    </div>
    {model.hata ? <div role="alert">{model.hata}</div>
      : !b ? <p role="status">Bakım bilgileri yükleniyor…</p>
      : <>
        <Kimlik b={b} api={api} />
        <section className="panel-kutu bg-surec">
          <h2>Aktif Bakım Süreci</h2>
          <div><p>Başlangıç</p>{b.baslamaIslemi ? new Date(b.baslamaIslemi).toLocaleString('tr-TR', { timeZone:'Europe/Istanbul' }) : b.baslama ? tarih(b.baslama) : '—'}</div>
          <div><p>Geçen süre</p><GecenSure baslama={b.baslamaIslemi} /></div>
          <div><p>Durum</p>{durum[b.durum]}</div>
          <div><p>Son kayıt</p>{sonKayit || '—'}</div>
        </section>
        <Kontroller id={id} {...kontrol} zamanAyarla={zamanAyarla} />
        <footer className="panel-kutu bg-islem">
          <strong>{b.numara}</strong>
          <button disabled>Taslağı Kaydet</button>
          <button disabled>Bakımı Tamamla</button>
        </footer>
      </>}
  </div>
}
