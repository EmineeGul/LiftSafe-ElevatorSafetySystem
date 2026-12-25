import { useEffect, useMemo, useState } from 'react'
import { useVeri } from '../hooks/useBakimListeleme.js'
import { arizaServisi, turler } from '../services/ArizaServisi.js'
import { Kart, Farklar } from '../components/bakim/DuzenlemeKartlari.jsx'
import { oncelikler } from '../components/bakim/BakimFiltreleri.jsx'
import { ArizaUstBilgi } from '../components/ArizaUstBilgi.jsx'
import { Bekleme, durumlar, tarih } from '../components/ArizaOrtak.jsx'
import ArizaGuncellemeOnayi from '../components/ArizaGuncellemeOnayi.jsx'
import ArizaBelgeleri, { ArizaBelgeSecimi } from '../components/ArizaBelgeleri.jsx'
import '../styles/yeni-bakim-planlama.css'
import './BakimDuzenlemeSayfasi.css'
import './ArizaDuzenlemeSayfasi.css'

const sinirlar = {
  baslik:255, aciklama:2000, hataKodu:100, bildirimKaynagi:80, bildirimKanali:80,
  bildirenAdSoyad:160, bildirenTelefon:40, bildirenEposta:254,
  ekTeknikTalimatlar:1000, personelGerekcesi:1000, gerekce:1000
}
const evetHayir = { true:'Evet', false:'Hayır' }
const calisma = { CALISIYOR:'Çalışıyor', CALISMIYOR:'Çalışmıyor', KISITLI_CALISIYOR:'Kısıtlı çalışıyor' }
const risk = { RISK_BILDIRILDI:'Risk bildirildi', RISK_BILDIRILMEDI:'Risk bildirilmedi' }
const uygunluk = { UYGUN:'Uygun', KOSULLU:'Koşullu', UYGUNSUZ:'Uygunsuz', DEGERLENDIRILMEDI:'Değerlendirilmedi' }
const zaman = an => an && tarih.format(new Date(an))
// Formun saat dilimi cihaz ayarından bağımsızdır.
const yerel = an => an ? new Date(Date.parse(an) + 10800000).toISOString().slice(0,23) : ''

export default function ArizaDuzenlemeSayfasi({ id, token, bakimApi, degisiklik, islemSuruyor, tamam }) {
  const api = useMemo(() => arizaServisi(token), [token])
  const sonuc = useVeri(api, '/' + id)
  const r = sonuc.veri?.[0]
  const geri = <a href={'#/arizalar/' + id}>← Arıza Detayına Dön</a>
  if (!sonuc.veri) return <Bekleme sonuc={sonuc} />
  if (!r || !['MUDAHALE_BEKLIYOR','MUDAHALE_EDILIYOR'].includes(r.durum))
    return <div role="alert">Bu arıza düzenlenemez. {geri}</div>
  return <div className="yp ariza-duzenleme">
    <div className="yp-bas"><h1>Arıza Bilgilerini Düzenle</h1>{geri}</div>
    <div className="bm ariza-detay"><ArizaUstBilgi kayit={r} sadeceKimlik /></div>
    <Duzenleme kayit={r} api={api} bakimApi={bakimApi} degisiklik={degisiklik} islemSuruyor={islemSuruyor} tamam={tamam} />
  </div>
}

function Duzenleme({ kayit:r, api, bakimApi, degisiklik, islemSuruyor, tamam }) {
  const secimler = useVeri(bakimApi, '/planlama/asansorler?arama=|/planlama/personeller')
  const [asansorler, personeller] = secimler.veri ?? [[],[]]
  const kaynaklar = useVeri(api, '/filtre-secenekleri')
  const oneriler = { bildirimKaynagi:kaynaklar.veri?.[0].kaynaklar, bildirimKanali:kaynaklar.veri?.[0].kanallar }
  const [belgeler, sec] = useState([])
  const [hata, uyar] = useState('')
  const [bekle, beklet] = useState(false)
  const [kayit, yenile] = useState({ surum:r.surum, guncellemeTarihi:r.guncellemeTarihi })
  const ilk = { ...r, tespitZamani:yerel(r.tespitZamani), planlananMudahaleZamani:yerel(r.planlananMudahaleZamani) }
  const [form, yaz] = useState(ilk)
  const [onay, onayla] = useState(null)
  const [kaydediliyor, kaydetme] = useState(false)
  const [kontrol, sonucYaz] = useState(null)
  const asansor = asansorler.find(a => a.id === Number(form.asansorId))
  const kilitli = r.islemVar || !!r.mudahaleBaslangici || r.durum === 'MUDAHALE_EDILIYOR'
  const personelDegisti = String(form.sorumluPersonelId ?? '') !== String(r.sorumluPersonelId ?? '')
  const secilen = personeller.find(p => p.id === Number(form.sorumluPersonelId))
  const oncelikDegisti = form.oncelik !== r.oncelik
  const gerek = oncelikDegisti || ['YUKSEK','KRITIK'].includes(form.oncelik)
  const bas = form.planlananMudahaleZamani
  const sure = Number(form.tahminiSureDakika)
  const planVar = !!(bas || form.tahminiSureDakika)
  const ayniZaman = (a,b) => a === b || Date.parse(a + '+03:00') === Date.parse(b + '+03:00')
  const planDegisti = personelDegisti || !ayniZaman(bas, ilk.planlananMudahaleZamani) || sure !== Number(r.tahminiSureDakika)
  const planTam = !!bas && Number.isFinite(Date.parse(bas + '+03:00')) && Number.isInteger(sure) && sure > 0
  const gecmis = planTam && Date.parse(bas + '+03:00') <= Date.now()
  const sorgula = useMemo(() => (veri, signal) => api('/musaitlik-kontrolu', signal, JSON.parse(veri)), [api])
  const program = useVeri(sorgula, secilen && planTam && !gecmis && JSON.stringify({
    personelId:Number(form.sorumluPersonelId), planlananMudahaleZamani:bas + '+03:00', tahminiSureDakika:sure
  }))
  const cakisan = program.veri?.[0].cakisanlar.filter(g => g.tur !== 'ARIZA' || g.id !== r.id)
  const asansorAdlari = Object.fromEntries(asansorler.map(a => [a.id, a.kod + ' · ' + a.bina]))
  const personelAdlari = Object.fromEntries(personeller.map(p => [p.id, p.ad]))
  asansorAdlari[r.asansorId] ??= r.kod + ' · ' + r.bina
  if (r.sorumluPersonelId) personelAdlari[r.sorumluPersonelId] ??= r.personel

  const alanlar = {
    asansorId:['Asansör',asansorAdlari], baslik:['Arıza başlığı'], tur:['Kategori',turler],
    tespitZamani:['Tespit zamanı (TSİ)','datetime-local'], bildirimKaynagi:['Bildirim kaynağı'],
    aciklama:['Arıza açıklaması','metin'], teknikGozlemler:['Teknik gözlemler','metin'],
    belirtiler:['Belirtiler','metin'], hataKodu:['Hata kodu'], oncelik:['Öncelik',oncelikler],
    oncelikGerekcesi:['Öncelik gerekçesi','metin'], bildirilenCalismaDurumu:['Çalışma durumu',calisma],
    bildirilenGuvenlikRiski:['Güvenlik riski',risk], kabindeMahsurKalanVar:['Kabinde mahsur kalan var',evetHayir],
    yaralanmaBildirildi:['Yaralanma bildirildi',evetHayir], asansorDevreDisiBirakildi:['Asansör devre dışı bırakıldı',evetHayir],
    guvenlikOnlemleriAlindi:['Güvenlik önlemleri alındı',evetHayir], ekGuvenlikBildirimi:['Ek güvenlik bildirimi','metin'],
    bildirenAdSoyad:['Bildiren kişi'], bildirenTelefon:['Telefon','tel'], bildirenEposta:['E-posta','email'],
    bildirimKanali:['Bildirim kanalı'], sorumluPersonelId:['Sorumlu teknik personel',personelAdlari],
    personelGerekcesi:['Personel değişikliği gerekçesi','metin'], planlananMudahaleZamani:['Planlanan müdahale (TSİ)','datetime-local'],
    tahminiSureDakika:['Tahmini süre (dk)','number'], ekTeknikTalimatlar:['Ek teknik talimatlar','metin'],
    gerekce:['Güncelleme gerekçesi','metin']
  }
  async function kontrolEt(pencereAc = false) {
    if (!hazir || islemSuruyor.current) return
    // Salt okunur kimlik ve süreç alanlarını isteğe taşımıyoruz.
    const bilgiler = Object.fromEntries(Object.keys(alanlar)
      .filter(ad => !['tur','gerekce','personelGerekcesi'].includes(ad))
      .map(ad => [ad, form[ad] ?? null]))
    for (const ad of ['tespitZamani','planlananMudahaleZamani']) {
      bilgiler[ad] = ayniZaman(form[ad], ilk[ad]) ? r[ad] : form[ad] ? form[ad] + '+03:00' : null
    }
    Object.assign(bilgiler, {
      istekId:crypto.randomUUID(), arizaTuru:form.tur, asansorId:Number(form.asansorId) || null,
      bakimId:r.bakimId, sorumluPersonelId:Number(form.sorumluPersonelId) || null,
      tahminiSureDakika:sure || null, bildirilenCalismaDurumu:form.bildirilenCalismaDurumu || null,
      bildirilenGuvenlikRiski:form.bildirilenGuvenlikRiski || null
    })
    const istek = { surum:kayit.surum, bilgiler, gerekce:form.gerekce, personelGerekcesi:form.personelGerekcesi }
    islemSuruyor.current = true
    sonucYaz({ form, kayit, bekliyor:true })
    try {
      await api('/' + r.id + '/duzenleme-kontrolu', new AbortController().signal, istek)
      if (pencereAc) onayla({ istek, farklar })
      sonucYaz({ form, kayit, mesaj:'Alanlar doğrulandı. Değişiklikler kaydedilmedi.' })
    } catch (e) {
      sonucYaz({ form, kayit, hata:e instanceof TypeError ? 'Kontrol servisine ulaşılamadı.' : e.message })
    } finally {
      islemSuruyor.current = false
    }
  }

  async function guncelle() {
    if (!onay || islemSuruyor.current) return
    islemSuruyor.current = true
    kaydetme(true)
    try {
      // Sadece onay penceresine gönderilen sürümü ve değerleri yaz.
      const surum = await api('/' + r.id, new AbortController().signal, onay.istek, 'PUT')
      degisiklik.current = false
      tamam({ surum, istekId:onay.istek.bilgiler.istekId,
        alanlar:degisenler.map(ad => [ad, deger(ad, form)]) })
    } catch (e) {
      const mesaj = e instanceof TypeError || e.name === 'TimeoutError' ? 'Servise ulaşılamadı. Kayıt durumunu kontrol edin.' : e.message
      onayla({ ...onay, hata:mesaj })
      sonucYaz({ form, kayit, hata:mesaj })
    } finally {
      islemSuruyor.current = false
      kaydetme(false)
    }
  }

  const guncelKontrol = kontrol?.form === form && kontrol.kayit === kayit ? kontrol : null
  const zorunlu = ['asansorId','baslik','tur','tespitZamani','bildirimKaynagi','aciklama','oncelik','gerekce']
  if (gerek) zorunlu.push('oncelikGerekcesi')
  if (personelDegisti) zorunlu.push('personelGerekcesi')
  function deger(ad, veri) {
    const v = String(veri[ad] ?? '').trim()
    if (!v) return ''
    if (alanlar[ad][1] === 'datetime-local' && Number.isFinite(Date.parse(v + '+03:00')))
      return new Date(v + '+03:00').toISOString()
    return ad === 'tahminiSureDakika' ? String(Number(v)) : v
  }
  const degisenler = Object.keys(alanlar).filter(ad =>
    !['gerekce','personelGerekcesi'].includes(ad) && deger(ad, ilk) !== deger(ad, form))
  const farklar = degisenler.map(ad => {
    const [etiket,tur] = alanlar[ad]
    function goster(veri) {
      const v = deger(ad, veri)
      if (tur === 'datetime-local' && v) return new Date(v).toLocaleString('tr-TR', { timeZone:'Europe/Istanbul' })
      if (ad === 'sorumluPersonelId' && v) return personelAdlari[v] + ' (#' + v + ')'
      return typeof tur === 'object' ? tur[v] ?? v : v
    }
    return [etiket,goster(ilk),goster(form)]
  })
  const degisti = !!(farklar.length || form.gerekce || form.personelGerekcesi || belgeler.length)

  async function yukle() {
    if (islemSuruyor.current || !belgeler.length) return
    const govde = new FormData()
    const ek = { surum:kayit.surum, aciklamalar:belgeler.map(b => b.aciklama) }
    govde.append('ek', new Blob([JSON.stringify(ek)], { type:'application/json' }))
    belgeler.forEach(b => govde.append('dosyalar', b.dosya))
    islemSuruyor.current = true
    beklet(true)
    uyar('')
    try {
      // Yalnız sürüm ve belge listesi yenilenir, formdaki değişiklikler korunur.
      yenile(await api('/' + r.id + '/belgeler', new AbortController().signal, govde))
      sec([])
    } catch (e) {
      uyar(e instanceof TypeError ? 'Belge servisine ulaşılamadı.' : e.message)
    } finally {
      islemSuruyor.current = false
      beklet(false)
    }
  }

  useEffect(() => {
    degisiklik.current = degisti
    function uyar(e) { e.preventDefault(); e.returnValue = true }
    if (degisti) window.addEventListener('beforeunload', uyar)
    return () => {
      degisiklik.current = false
      window.removeEventListener('beforeunload', uyar)
    }
  }, [degisti,degisiklik])

  function alan(ad) {
    const [etiket,tur] = alanlar[ad]
    const ozellik = { name:ad, maxLength:sinirlar[ad], value:form[ad] ?? '', required:zorunlu.includes(ad),
      onChange:e => yaz({ ...form, [ad]:tur === evetHayir ? (e.target.value ? e.target.value === 'true' : null) : e.target.value,
        ...(ad === 'sorumluPersonelId' && { personelGerekcesi:'' }) }) }
    return <label key={ad} className={degisenler.includes(ad) ? 'ariza-degisti' : undefined}>{etiket}{ozellik.required && <em> *</em>}
      {typeof tur === 'object' ? <select {...ozellik} disabled={(ad === 'asansorId' && kilitli) ||
        (!secimler.veri && ['asansorId','sorumluPersonelId'].includes(ad))}>
        <option value="">{ad === 'sorumluPersonelId' ? 'Atanmadı' : 'Seçin'}</option>
        {Object.entries(tur).map(([kod,ad]) => <option key={kod} value={kod}>{ad}</option>)}
      </select> : tur === 'metin' ? <textarea {...ozellik} rows={3} /> :
        <input {...ozellik} list={oneriler[ad] ? ad : undefined} type={tur || 'text'} min={tur === 'number' ? 1 : undefined}
          step={tur === 'datetime-local' ? 'any' : undefined} />}
      {oneriler[ad] && <datalist id={ad}>{oneriler[ad].map(v => <option key={v} value={v} />)}</datalist>}
    </label>
  }
  const grup = (...adlar) => <div className="yp-iki">{adlar.map(alan)}</div>
  const kontroller = {
    'Aktif asansör':!!asansor,
    'Personel seçimi':!form.sorumluPersonelId || !!secilen,
    'Değişiklik var':farklar.length > 0,
    'Zorunlu alanlar':zorunlu.every(ad => String(form[ad] ?? '').trim()),
    'Tespit zamanı':Date.parse(form.tespitZamani + '+03:00') <= Date.now(),
    'Plan bilgileri':!planVar || (planTam && !(gecmis && planDegisti)),
    'Güncelleme gerekçesi':form.gerekce?.trim()
  }
  if (form.bildirenEposta) kontroller['E-posta biçimi'] = /^[^\s@]+@[^\s@]+$/.test(form.bildirenEposta)
  if (belgeler.length) kontroller['Seçilen belgeleri yükleyin veya kaldırın'] = false
  if (r.bakimId) kontroller['Bakım ile aynı asansör'] = Number(form.asansorId) === r.asansorId
  if (oncelikDegisti) kontroller['Öncelik değişikliği gerekçesi'] = form.oncelikGerekcesi?.trim()
  if (personelDegisti) kontroller['Personel değişikliği gerekçesi'] = form.personelGerekcesi?.trim()
  if (form.sorumluPersonelId && planTam && !gecmis) kontroller['Personel müsaitliği'] = cakisan?.length === 0
  const hazir = !bekle && !kontrol?.bekliyor && !kaydediliyor && Object.values(kontroller).every(Boolean)
  function geriAl() {
    if (!window.confirm('Kaydedilmemiş değişiklikler ve yüklenmemiş dosyalar silinsin mi?')) return
    yaz(ilk)
    sec([])
    uyar('')
    sonucYaz(null)
  }
  return <>
    <div className="yp-icerik">
      <fieldset className="duzenleme-alanlari" disabled={kontrol?.bekliyor || kaydediliyor}>
        <Kart ad="İlgili Asansör">
          {!secimler.veri && <Bekleme sonuc={secimler} />}
          {alan('asansorId')}
          {asansor && <div className="yp-secili"><b>{asansor.ad}</b>{asansor.marka} · {asansor.model} · {asansor.bina}</div>}
          {kilitli && <p>Müdahale başladığı için asansör değiştirilemez.</p>}
          {r.bakimNumarasi && <p>İlişkili bakım · {r.bakimNumarasi}</p>}
        </Kart>
        <Kart ad="Arıza Genel Bilgileri">
          {alan('baslik')}{grup('tur','tespitZamani')}{alan('aciklama')}
        </Kart>
        <Kart ad="Teknik Gözlemler ve Belirtiler">
          {alan('teknikGozlemler')}{grup('belirtiler','hataKodu')}
        </Kart>
        <Kart ad="Öncelik ve Güvenlik Bilgileri">
          <div className={oncelikDegisti ? 'yp-dort ariza-degisti' : 'yp-dort'}>{Object.entries(oncelikler).map(([kod,ad]) =>
            <button key={kod} type="button" aria-pressed={form.oncelik === kod}
              onClick={() => {
                if (kod !== form.oncelik) yaz({ ...form, oncelik:kod, oncelikGerekcesi:kod === r.oncelik ? r.oncelikGerekcesi : '' })
              }}>{ad}</button>)}</div>
          {form.oncelik === 'KRITIK' && <p role="alert" className="yp-hata">Kritik öncelik seçildi. Güvenlik bilgilerini kontrol edin.</p>}
          {oncelikDegisti && <p>Öncelik değişikliği · {oncelikler[r.oncelik]} → {oncelikler[form.oncelik]}</p>}
          {alan('oncelikGerekcesi')}
          {grup('bildirilenCalismaDurumu','bildirilenGuvenlikRiski','kabindeMahsurKalanVar',
            'yaralanmaBildirildi','asansorDevreDisiBirakildi','guvenlikOnlemleriAlindi')}
          {alan('ekGuvenlikBildirimi')}
          <p>Bildirim, asansörün kullanım uygunluğunu değiştirmez.</p>
        </Kart>
        <Kart ad="Bildirim Bilgileri">{grup('bildirimKaynagi','bildirimKanali','bildirenAdSoyad','bildirenTelefon')}{alan('bildirenEposta')}</Kart>
        <Kart ad="Sorumlu Teknik Personel">
          <div className="yp-iki">
            <div className="yp-secili">Mevcut<b>{r.personel || 'Atanmadı'}</b></div>
            <div className="yp-secili">Seçilen<b>{personelAdlari[form.sorumluPersonelId] || 'Atanmadı'}</b></div>
          </div>
          {alan('sorumluPersonelId')}
          {personelDegisti && alan('personelGerekcesi')}
        </Kart>
        <Kart ad="Müdahale Planlaması">
          <div className="yp-secili">Fiili başlangıç (salt okunur)<b>{zaman(r.mudahaleBaslangici) || 'Kaydedilmedi'}</b></div>
          {grup('planlananMudahaleZamani','tahminiSureDakika')}
          {planVar && !planTam && <p role="alert" className="yp-hata">Zaman ve pozitif tam dakika değerini birlikte girin.</p>}
          {planDegisti && gecmis && <p role="alert" className="yp-hata">Yeni plan için gelecek bir zaman seçin.</p>}
          {cakisan?.length > 0 && <p role="alert" className="yp-hata">Seçilen personelin göreviyle çakışıyor.</p>}
        </Kart>
        <ArizaBelgeleri key={kayit.surum} api={api} id={r.id} />
        <ArizaBelgeSecimi belgeler={belgeler} yaz={sec} bekle={bekle} hata={hata} uyar={uyar}>
          <p>Yüklenen belgeler hemen kaydedilir. Formu geri almak yüklenen belgeleri kaldırmaz.</p>
          {kayit.surum !== r.surum && !belgeler.length && !hata && <p role="status" className="yp-ok">Belge listesi güncellendi.</p>}
          <button type="button" disabled={!belgeler.length || bekle || kontrol?.bekliyor} onClick={yukle}>
            {bekle ? 'Yükleniyor…' : 'Belgeleri Yükle'}
          </button>
        </ArizaBelgeSecimi>
        <Kart ad="Teknik Notlar">
          {alan('ekTeknikTalimatlar')}
          <small>{form.ekTeknikTalimatlar?.length ?? 0}/1000 karakter</small>
        </Kart>
        <Kart ad="Güncelleme Gerekçesi">{alan('gerekce')}</Kart>
      </fieldset>
      <aside>
        <Kart ad="Mevcut Arıza Özeti" alanlar={{ Numara:r.numara, Durum:durumlar[r.durum],
          Kategori:turler[r.tur], Öncelik:oncelikler[r.oncelik], Personel:r.personel || 'Atanmadı',
          Plan:zaman(r.planlananMudahaleZamani) }} />
        <Kart ad="Asansör Durumu" alanlar={{ Kod:asansor?.kod, Bina:asansor?.bina, Uygunluk:uygunluk[asansor?.uygunluk] }} />
        <Kart ad="Personel Müsaitliği">
          {secilen && <b>{secilen.ad}</b>}
          {!form.sorumluPersonelId ? <p>Personel atanmadı.</p>
            : !secimler.veri ? <Bekleme sonuc={secimler} />
            : !secilen ? <p className="yp-hata">Mevcut personel aktif teknisyen listesinde yok.</p>
            : !planTam ? <p>Plan zamanı ve süre girin.</p>
            : gecmis ? <p>Geçmiş plan için müsaitlik sorgulanmaz.</p>
            : !cakisan ? <Bekleme sonuc={program} /> : cakisan.length
              ? <p className="yp-hata">Çakışan görevler · {cakisan.map(g => g.numara + ' · ' + zaman(g.baslangic)).join(', ')}</p>
              : <p className="yp-ok">Seçilen aralıkta müsait.</p>}
        </Kart>
        <Kart ad={'Yapılan Değişiklikler (' + farklar.length + ')'}><Farklar liste={farklar} /></Kart>
        <Kart ad="Güncelleme Kontrolleri">{Object.entries(kontroller).map(([ad,tam]) =>
          <p key={ad} className={tam ? 'yp-ok' : ''}>{tam ? '✓' : '○'} {ad}</p>)}
          <button type="button" onClick={() => kontrolEt()} disabled={!hazir}>
            {kontrol?.bekliyor ? 'Kontrol ediliyor…' : 'Alanları Kontrol Et'}
          </button>
          {guncelKontrol?.mesaj && <p className="yp-ok" role="status">{kontrol.mesaj}</p>}
        </Kart>
        <Kart ad="Kayıt Bilgileri" alanlar={{ Oluşturma:zaman(r.olusturmaTarihi),
          'Son güncelleme':zaman(kayit.guncellemeTarihi), 'Fiili başlangıç':zaman(r.mudahaleBaslangici), Sürüm:String(kayit.surum) }} />
      </aside>
    </div>
    <div className="yp-alt panel-kutu">
      {guncelKontrol?.hata && <p className="yp-hata" role="alert">{kontrol.hata}</p>}
      <div role="status">{degisti ? 'Kaydedilmemiş değişiklikler var.' : 'Henüz değişiklik yapılmadı.'}</div>
      <a href={'#/arizalar/' + r.id}>Vazgeç</a>
      <button type="button" onClick={geriAl} disabled={!degisti || bekle || kontrol?.bekliyor}>Değişiklikleri Geri Al</button>
      <button className="ariza-guncelle" type="button" disabled={!hazir} onClick={() => kontrolEt(true)}>
        {kontrol?.bekliyor ? 'Kontrol ediliyor…' : 'Arıza Bilgilerini Güncelle'}
      </button>
    </div>
    {onay && <ArizaGuncellemeOnayi {...onay} kayit={r} bekle={kaydediliyor}
      kapat={() => onayla(null)} kaydet={guncelle} />}
  </>
}
