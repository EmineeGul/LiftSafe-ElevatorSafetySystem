import { Kanitlar } from '../components/bakim/BakimKayitlari.jsx'
import { useCallback, useEffect, useRef, useState } from 'react'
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

const genelAlanlar = {
  islemler: 'Gerçekleştirilen bakım işlemleri',
  genel: 'Genel teknik gözlemler ve bakım açıklaması',
  sorunlar: 'Tespit edilen sorunların özeti',
  duzeltmeler: 'Yapılan düzeltici işlemler',
  oneriler: 'Sonraki bakım için öneriler',
  notlar: 'Ek teknik notlar',
}

function ayni(a,b) {
  return Object.keys(genelAlanlar).every(k => a[k] === b[k])
}

function GenelForm({ deger, degistir, engelli, fark, sec }) {
  return <>
    <small>* Bakım tamamlanırken zorunlu. Eksik taslak kaydedebilirsiniz.</small>
    <fieldset className="bg-form" disabled={engelli}>
      {Object.entries(genelAlanlar).map(([k,ad]) => {
        const zorunlu = k === 'islemler' || k === 'genel'
        return <label key={k}>{ad}{zorunlu && ' *'}
          <span>{Array.from(deger[k]).length} karakter</span>
          <textarea id={k} rows={3} value={deger[k]} onChange={e => degistir({ ...deger, [k]:e.target.value })} />
        </label>
      })}
    </fieldset>
    {fark && <div role="alert">
      <p>Taslak değişti. Farklı alanların sunucudaki değerleri</p>
      {Object.entries(genelAlanlar).filter(([k]) => fark.alanlar[k] !== deger[k]).map(([k,ad]) =>
        <p key={k}><strong>{ad}</strong> · {fark.alanlar[k] || 'Boş'}</p>)}
      <button onClick={() => sec(false)}>Sunucudaki taslağı kullan</button>
      <button onClick={() => sec(true)}>Düzenlemelerimi koru ve incele</button>
    </div>}
  </>
}

function sure(sn) {
  return [Math.floor(sn/3600),Math.floor(sn/60)%60,sn%60].map(v => String(v).padStart(2,'0')).join(':')
}

function Onay({ b, ozet, vazgec, tamamla, bekle }) {
  const pencere = useRef(null)
  const [onay, ayarla] = useState(false)
  useEffect(() => {
    const d = pencere.current
    d.showModal()
    return () => d.close()
  }, [])
  return <dialog className="bg-onay" ref={pencere} aria-labelledby="onay-baslik"
    onCancel={e => { e.preventDefault(); if (!bekle) vazgec() }}>
    <h2 id="onay-baslik">Bakımı tamamla</h2>
    <p>{b.numara} · {b.kod} · {b.bina}</p>
    <p>{b.personel} · Geçen süre {sure(ozet.saniye)}</p>
    <p>{ozet.kontrol} değerlendirme · {ozet.kanit} kanıt</p>
    <strong>{sonuc[ozet.oneri.sonuc]}</strong>
    <p>{ozet.bulgular.length} açık bulgu · {ozet.bulgular.filter(k => k.oncelik === 'KRITIK').length} kritik</p>
    <ul>{ozet.bulgular.map((k,i) => <li key={i}>{k.oncelik} · {k.baslik}</li>)}</ul>
    <p>Teknik kayıtlar kilitlenecek. Açık bulgular ve arızalar açık kalacak.</p>
    <label><input type="checkbox" checked={onay} disabled={bekle}
      onChange={e => ayarla(e.target.checked)} /> Özeti inceledim ve tamamlamayı onaylıyorum.</label>
    <div className="bg-sonuc">
      <button className="asansor-ikincil-dugme" disabled={bekle} onClick={vazgec}>Vazgeç</button>
      <button className="panel-ana-dugme" disabled={!onay || bekle} onClick={tamamla}>
        {bekle ? 'Tamamlanıyor…' : 'Onayla ve Tamamla'}</button>
    </div>
  </dialog>
}

function Kontroller({ b, bitir, id, bakimApi, degisiklik, islemSuruyor, zamanAyarla }) {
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
  const [dosyaSecili, dosyaDegisti] = useState(false)
  const taslakYolu = '/' + id + '/taslak'
  const [kayitli, kayitAyarla] = useState(null)
  const [genel, genelAyarla] = useState(null)
  const [fark, farkAyarla] = useState(null)
  const genelKirli = genel && !ayni(genel,kayitli.alanlar)
  const [pencere, ac] = useState(false)
  const oneri = useVeri(bakimApi,'/' + id + '/tamamlama')
  const ozet = oneri.veri?.[0]
  const hesap = ozet?.oneri
  const kirli = !!genelKirli || dosyaSecili || Object.keys(formlar).length > 0 || Object.keys(taslaklar).length > 0

  useEffect(() => {
    const denetleyici = new AbortController()
    const { signal } = denetleyici
    Promise.all([bakimApi(yol, signal), bakimApi(taslakYolu, signal)]).then(([veri, t]) => {
      if (signal.aborted) return
      kayitAyarla(t)
      genelAyarla(t.alanlar)
      zamanAyarla(t.tarih)
      listeAyarla(veri)
    }).catch(e => {
      if (!signal.aborted) hataAyarla(e.message)
    })
    return () => denetleyici.abort()
  }, [bakimApi, yol, taslakYolu, tekrar, zamanAyarla])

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

  useEffect(() => {
    liste?.forEach(m => zamanAyarla(m.kayitTarihi))
    bulgular.veri?.[0]?.forEach(b => zamanAyarla(b.tarih))
  }, [liste, bulgular.veri, zamanAyarla])

  if (!liste) return hata ? <div role="alert">{hata} <button onClick={() => {
    hataAyarla('')
    yenile(n => n + 1)
  }}>Tekrar dene</button></div> : <p role="status">Kontroller yükleniyor…</p>


  const eski = ozet && (ozet.taslakVersion !== kayitli.version || ozet.surumler.length !== liste.length ||
    liste.some((m,i) => m.version !== ozet.surumler[i]))
  const pasif = !ozet || eski || ozet.eksikler.length > 0 || !hesap?.sonuc || kirli || bekle || !!cakisma || !!fark

  function git(e) {
    const hedefMadde = liste.find(m => m.id === e.maddeId)
    if (hedefMadde) goster(hedefMadde)
    requestAnimationFrame(() => {
      const hedef = document.getElementById(e.alan)
      hedef?.scrollIntoView({block:'center'})
      hedef?.focus({preventScroll:true})
    })
  }

  async function onayIste() {
    if (pasif || islemSuruyor.current) return
    islemSuruyor.current = true
    beklet(true)
    hataAyarla('')
    bildir('')
    try {
      const veri = await bakimApi('/' + id + '/tamamlama', new AbortController().signal)
      if (veri.version !== ozet.version || veri.eksikler.length || veri.oneri.sonuc !== hesap.sonuc) {
        oneri.tekrar()
        bulgular.tekrar()
        throw Error('Kayıtlar değişti. Güncel bilgileri inceleyin.')
      }
      ac(veri)
    } catch (e) {
      hataAyarla(e.message)
    } finally {
      islemSuruyor.current = false
      beklet(false)
    }
  }

  async function tamamla() {
    if (pasif || !pencere || islemSuruyor.current) return
    islemSuruyor.current = true
    beklet(true)
    bildir('')
    hataAyarla('')
    try {
      const r = await bakimApi('/' + id + '/tamamla', new AbortController().signal,
        { onay:true, version:pencere.version, sonuc:pencere.oneri.sonuc })
      if (r?.id !== Number(id) || r.durum !== 'TAMAMLANDI' || r.sonuc !== hesap.sonuc ||
          !Date.parse(r.bitis) || !Number.isFinite(r.saniye)) throw Error('Tamamlama doğrulanamadı.')
      bitir(r)
    } catch (e) {
      hataAyarla(e.message + ' Bakım detayından güncel durumu kontrol edin.')
      oneri.tekrar()
    } finally {
      islemSuruyor.current = false
      ac(false)
      beklet(false)
    }
  }

  const madde = liste.find(m => m.id === aktif) ?? liste[0]
  const form = madde && (formlar[madde.id] ?? alanlar(madde))
  const taslak = taslaklar[madde?.id]
  const sorunVar = form?.sonuc === 'UYGUN_DEGIL'
  const hazir = sorunVar && !formlar[madde.id] && !cakisma
  const sorun = madde && dogrula(madde, form)
  const sonraki = liste[liste.indexOf(madde) + 1]
  const kategoriler = [...new Map(liste.map(m => [m.kategoriNo, m.kategori]))]
  const say = kod => liste.filter(m => m.sonuc === kod).length
  const kalan = say('DEGERLENDIRILMEDI')
  const biten = liste.length - kalan
  const sayilar = [liste.length, biten, kalan, say('UYGUN'), say('UYGUN_DEGIL'), say('UYGULANAMAZ')]
  const oran = liste.length ? Math.round(100 * biten / liste.length) : 0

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
      zamanAyarla(kayit.tarih)
      bulgular.tekrar()
      oneri.tekrar()
    } catch (e) {
      hataAyarla(e instanceof TypeError ? 'Bulgu kaydı doğrulanamadı. Yeniden deneyin.' : e.message)
    } finally {
      islemSuruyor.current = false
      beklet(false)
    }
  }

  async function kaydet(ilerle, toplu = false) {
    if (islemSuruyor.current || cakisma) return
    if (!toplu && !formlar[madde.id]) {
      if (ilerle && sonraki) sec(sonraki.id)
      return
    }
    islemSuruyor.current = true
    beklet(true)
    bildir('')
    hataAyarla('')
    const { signal } = new AbortController()
    const kalanlar = { ...formlar }
    const hatalar = []
    let guncel = liste
    let cakisan
    try {
      for (const m of toplu ? liste : [madde]) {
        const veri = formlar[m.id]
        if (!veri) continue
        try {
          const sorun = dogrula(m, veri)
          if (sorun) throw Error(sorun)
          const k = await bakimApi(yol + '/' + m.id, signal, veri, 'PUT')
          if (k?.id !== m.id || k.version !== veri.version + 1 || !Date.parse(k.kayitTarihi)
              || k.sonuc !== veri.sonuc || (k.aciklama ?? '') !== (veri.aciklama.trim() ? veri.aciklama : ''))
            throw Error('Kayıt yanıtı doğrulanamadı.')
          guncel = guncel.map(x => x.id === k.id ? k : x)
          delete kalanlar[m.id]
        } catch (e) {
          hatalar.push(m.madde + ' · ' + e.message)
          if (e.durum === 409) cakisan ??= m
        }
      }
      if (cakisan) {
        try {
          guncel = await bakimApi(yol, signal)
          const k = guncel.find(x => x.id === cakisan.id)
          if (k && k.version !== formlar[k.id].version) {
            sec(k.id)
            karsilastir(k)
          }
        } catch (e) { hatalar.push(e.message) }
      }
      if (toplu && genelKirli && !fark) {
        try {
          const t = await bakimApi(taslakYolu,signal,{ version:kayitli.version, alanlar:genel },'PUT')
          if (!t?.alanlar || !ayni(t.alanlar,genel) || t.version <= kayitli.version || !Date.parse(t.tarih))
            throw Error('Taslak yanıtı doğrulanamadı.')
          kayitAyarla(t)
          zamanAyarla(t.tarih)
        } catch (e) {
          hatalar.push('Genel bakım açıklaması · ' + e.message)
          if (e.durum === 409) {
            try { farkAyarla(await bakimApi(taslakYolu,signal)) }
            catch (oku) { hatalar.push(oku.message) }
          }
        }
      }
      bulgular.tekrar()
      oneri.tekrar()
      listeAyarla(guncel)
      formAyarla(kalanlar)
      if (hatalar.length) hataAyarla('Kaydedilemedi · ' + hatalar.join(' / '))
      else {
        if (ilerle && sonraki) sec(sonraki.id)
        bildir(toplu ? 'Taslak kaydedildi.' : madde.madde + ' kaydedildi.')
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
        {madde ? <Kart ad="Aktif Kontrol Listesi">
          {liste.filter(m => m.kategoriNo === madde.kategoriNo).map(m =>
            <button key={m.id} className="bg-sec" disabled={bekle || !!cakisma}
              aria-pressed={m.id === madde.id} onClick={() => goster(m)}>
              {m.maddeNo}. {m.madde}
              <small>{formlar[m.id] || taslaklar[m.id] ? 'Kaydedilmedi' : secenekler[m.sonuc]}</small>
            </button>)}
          <fieldset id="kontrol" tabIndex={-1} className="bg-form" disabled={bekle || !!cakisma}>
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
          <div id="bulgu" tabIndex={-1}>{sorunVar && <BulguFormu madde={madde} form={taslak} degistir={bulguDuzenle}
            kaydet={bulguKaydet} hazir={hazir} bekle={bekle || !!cakisma} />}</div>
          {!sorunVar && taslak && <p>Kaydedilmemiş bulgu için “Sorun Tespit Edildi” seçin.
            <button disabled={bekle || !!cakisma} onClick={() => bulguDuzenle(null)}>Bulgu formunu temizle</button></p>}

          {cakisma && <div className="bg-sutun">
            <p>Sunucudaki sonuç: {secenekler[cakisma.sonuc]} · {cakisma.aciklama || 'Açıklama yok'}</p>
            <button onClick={() => { duzenle(alanlar(cakisma)); karsilastir(null) }}>Sunucudaki kaydı kullan</button>
            <button onClick={() => { duzenle({ ...form, version: cakisma.version }); karsilastir(null) }}>
              Düzenlememi koru ve yeniden incele</button>
          </div>}

        </Kart> : <Kart ad="Aktif Kontrol Listesi"><p>Bu bakıma ait kontrol maddesi bulunamadı.</p></Kart>}
        <Kart ad="Genel Bakım Açıklaması">
          <GenelForm deger={genel} engelli={bekle || !!fark} fark={fark}
            degistir={v => { genelAyarla(v); bildir('') }}
            sec={koru => {
              kayitAyarla(fark)
              zamanAyarla(fark.tarih)
              if (!koru) genelAyarla(fark.alanlar)
              farkAyarla(null)
              hataAyarla('')
            }} />
          {genelKirli && <small>Kaydedilmemiş değişiklikler var.</small>}
          {!genelKirli && kayitli.eksikler.length > 0 &&
            <p>Tamamlama için eksik alanlar · {kayitli.eksikler.join(', ')}</p>}
        </Kart>
        <Kart ad="Bakım Sonucu">
          {oneri.hata ? <p role="alert">{oneri.hata} <button onClick={oneri.tekrar}>Tekrar dene</button></p>
            : !hesap ? <p>Öneri hesaplanıyor…</p> : <>
              <strong>{hesap.sonuc ? 'Önerilen sonuç · ' + sonuc[hesap.sonuc] : 'Sonuç bekleniyor'}</strong>
              <p>{hesap.gerekce}</p>
              {hesap.zorunluEksik > 0 && <p>{hesap.zorunluEksik} zorunlu kontrol eksik. Sonuç kesinleşmedi.</p>}
              <small>Yalnızca kayıtlı kontroller ve teknik bulgular dikkate alınır.</small>
            </>}
        </Kart>
      </div>
      <aside className="bg-sutun">
        <Kart ad="Bakım Özeti"><p>{b.numara} · {b.kod}</p>
          {ozet && <p>{ozet.kontrol} değerlendirme · {ozet.bulgular.length} açık bulgu · {ozet.kanit} kanıt</p>}</Kart>
        <Kart ad="Teknik Bulgular"><BulguOzeti model={bulgular} /></Kart>
        <Kart ad="Fotoğraflar ve Belgeler">
          <div id="kanit" tabIndex={-1}><Kanitlar yenile={oneri.tekrar} id={id} api={bakimApi} madde={madde} kilit={islemSuruyor}
            dosyaDegisti={dosyaDegisti} beklet={v => { beklet(v); bildir('') }} engelli={bekle || !!cakisma} zaman={zamanAyarla} /></div>
        </Kart>
        <Kart ad="Tamamlama Doğrulamaları">
          {kirli && <p>Kaydedilmemiş değişiklikleri kaydedin veya temizleyin.</p>}
          {eski && <p>Kayıtlar değişti. Düzenlemelerinizi kontrol edip sayfayı yenileyin.</p>}
          {!ozet && <p>{oneri.hata || 'Koşullar denetleniyor…'}</p>}
          {ozet?.eksikler.map((e,i) => e.alan ? <button key={i} className="bg-sec"
            disabled={bekle || !!cakisma || !!fark} onClick={() => git(e)}>{e.mesaj} →</button> : <p key={i}>{e.mesaj}</p>)}
          {!pasif && <p>Tamamlama koşulları sağlandı.</p>}
        </Kart>
      </aside>
    </div>
    <footer className="panel-kutu bg-islem">
      <strong>{b.numara}</strong>
      <span role="status">{bekle ? 'İşlem sürüyor…' : mesaj}</span>
      {hata && <small role="alert" style={{maxHeight:90,overflow:'auto'}}>{hata}</small>}
      {dosyaSecili && <small>Seçilen kanıtı ayrıca yükleyin.</small>}
      {Object.keys(taslaklar).length > 0 && <small>Açık bulgu formlarını ayrıca kaydedin.</small>}
      <button className="panel-ana-dugme" disabled={bekle || !!cakisma || !!fark || (!genelKirli && !Object.keys(formlar).length)}
        onClick={() => kaydet(false,true)}>Taslağı Kaydet</button>
      <button disabled={pasif} onClick={onayIste}>Bakımı Tamamla</button>
      {pencere && ozet && <Onay b={b} ozet={pencere} bekle={bekle} vazgec={() => ac(false)} tamamla={tamamla} />}
    </footer>
  </>
}

export default function BakimGerceklestirmeSayfasi({ id, model, api, yenile, ...kontrol }) {
  const [sonKayit, ayarla] = useState(0)
  const zamanAyarla = useCallback(tarih => {
    const an = Date.parse(tarih)
    if (Number.isFinite(an)) ayarla(eski => Math.max(eski, an))
  }, [])
  const [bitis, bitir] = useState(null)
  const b = model.veri?.[0]
  if (bitis) return <div className="bm bg-ekran">
    <Kart ad="Bakım tamamlandı">
      <p role="status">{b.numara} · {sonuc[bitis.sonuc]}</p>
      <p>{new Date(bitis.bitis).toLocaleString('tr-TR',{timeZone:'Europe/Istanbul'})} · Süre {sure(bitis.saniye)}</p>
      <div className="bg-sonuc">
        <a href={'#/bakimlar/'+id}>Bakım Detayı</a>
        <a href="#/bakimlar">Bakım Listesi</a>
        <button disabled>Rapor mevcut değil</button>
      </div>
    </Kart>
  </div>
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
          <div><p>Son kayıt</p>{sonKayit ? new Date(sonKayit).toLocaleString('tr-TR', { timeZone:'Europe/Istanbul' }) : '—'}</div>
        </section>
        <Kontroller b={b} bitir={r => { bitir(r); yenile(); window.scrollTo(0,0) }} id={id} {...kontrol} zamanAyarla={zamanAyarla} />

      </>}
  </div>
}
