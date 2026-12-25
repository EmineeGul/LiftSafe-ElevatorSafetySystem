import '../styles/yeni-bakim-planlama.css'
import '../styles/yeni-ariza.css'
import { useMemo, useRef, useState } from 'react'
import { useVeri } from '../hooks/useBakimListeleme.js'
import { gun, dakika, zamanHatalari } from '../hooks/useBakimPlanlama.js'
import { arizaServisi, turler } from '../services/ArizaServisi.js'
import { ArizaBelgeSecimi } from '../components/ArizaBelgeleri.jsx'

function Durum({ sonuc, bos }) {
  if (sonuc.hata) return <p role="alert">{sonuc.hata} <button type="button" onClick={sonuc.tekrar}>Tekrar dene</button></p>
  if (!sonuc.veri) return <p role="status">Yükleniyor…</p>
  return bos ? <p>{bos}</p> : null
}

function BildirimSecimi({ ad, alan, liste, zorunlu }) {
  return <label>{ad}{zorunlu && <em> *</em>}
    <input name={alan} list={alan} required={zorunlu} maxLength={80} placeholder="Seçin veya yazın" />
    <datalist id={alan}>{liste?.map(x => <option key={x} value={x} />)}</datalist>
  </label>
}

const uygunluk = { DEGERLENDIRILMEDI:'Değerlendirilmedi', UYGUN:'Uygun', KOSULLU:'Koşullu', UYGUNSUZ:'Uygunsuz' }
const bildirimler = ['Kabinde mahsur kalan var', 'Yaralanma bildirildi', 'Asansör devre dışı bırakıldı', 'Güvenlik önlemleri alındı']

function Bilgiler({ alanlar }) {
  return <dl>{Object.entries(alanlar).map(([ad, deger]) =>
    <div key={ad}><dt>{ad}</dt><dd>{deger || '—'}</dd></div>)}</dl>
}

function SonArizalar({ sonuc, asansor }) {
  const kayitlar = sonuc.veri?.[0].sonArizalar
  if (!asansor) return <p>Önce asansör seçin.</p>
  if (!kayitlar) return <Durum sonuc={sonuc} />
  if (!kayitlar.length) return <p>Arıza kaydı bulunamadı.</p>
  return kayitlar.slice(0, 3).map(r => <div key={r.id}>
    <b>{r.baslik}</b><p>{r.numara} · {new Date(r.bildirimZamani).toLocaleDateString('tr-TR', { timeZone:'Europe/Istanbul' })}</p>
  </div>)
}

function kayitGovdesi(form, istekId, tespit, belgeler) {
  const [mahsur, yaralanma, devreDisi, onlem] = bildirimler
  const veri = {
    istekId, asansorId:Number(form.asansor), baslik:form.baslik, aciklama:form.aciklama,
    arizaTuru:form.tur, oncelik:{ Düşük:'DUSUK', Normal:'NORMAL', Yüksek:'YUKSEK', Kritik:'KRITIK' }[form.oncelik],
    bildirimKaynagi:form.kaynak, tespitZamani:tespit, teknikGozlemler:form.teknikGozlemler,
    belirtiler:form.belirtiler, hataKodu:form.hataKodu, oncelikGerekcesi:form.gerekce,
    bildirilenCalismaDurumu:{ Çalışıyor:'CALISIYOR', Çalışmıyor:'CALISMIYOR', 'Kısıtlı çalışıyor':'KISITLI_CALISIYOR' }[form.calisma],
    bildirilenGuvenlikRiski:{ 'Risk bildirildi':'RISK_BILDIRILDI', 'Risk bildirilmedi':'RISK_BILDIRILMEDI' }[form.risk],
    kabindeMahsurKalanVar:form[mahsur], yaralanmaBildirildi:form[yaralanma],
    asansorDevreDisiBirakildi:form[devreDisi], guvenlikOnlemleriAlindi:form[onlem],
    ekGuvenlikBildirimi:form.ekGuvenlikBildirimi, bildirenAdSoyad:form.bildirenAdSoyad,
    bildirenTelefon:form.bildirenTelefon, bildirenEposta:form.bildirenEposta, bildirimKanali:form.kanal,
    sorumluPersonelId:form.personel ? Number(form.personel) : null,
    planlananMudahaleZamani:form.tarih ? form.tarih + 'T' + form.baslangic + ':00+03:00' : null,
    tahminiSureDakika:form.tarih ? dakika(form.bitis) - dakika(form.baslangic) : null,
    ekTeknikTalimatlar:form.ekTeknikTalimatlar
  }
  if (!belgeler.length) return veri
  const govde = new FormData()
  const json = x => new Blob([JSON.stringify(x)], { type:'application/json' })
  govde.append('istek', json(veri))
  govde.append('aciklamalar', json(belgeler.map(b => b.aciklama)))
  belgeler.forEach(b => govde.append('dosyalar', b.dosya))
  return govde
}

export default function YeniArizaSayfasi({ token, bakimApi, tamam, islemSuruyor }) {
  const [istekId] = useState(() => crypto.randomUUID())
  const [bekle, beklet] = useState(false)
  const [uyari, uyar] = useState('')
  const api = useMemo(() => arizaServisi(token), [token])
  const [form, yaz] = useState({})
  const [belgeler, belgeYaz] = useState([])
  const [dosyaHatasi, dosyaUyar] = useState('')
  const asansorSonuc = useVeri(bakimApi, '/planlama/asansorler?arama=' + encodeURIComponent(form.ara?.trim() || ''))
  const personelSonuc = useVeri(bakimApi, '/planlama/personeller')
  const detay = useVeri(api, form.asansor && '/asansorler/' + form.asansor + '/ozet')
  const secenekSonuc = useVeri(api, '/filtre-secenekleri')
  const secenekler = secenekSonuc.veri?.[0]
  const asansorler = asansorSonuc.veri?.[0] || []
  const personeller = personelSonuc.veri?.[0] || []
  const pencere = useRef(null)
  function sec(e) {
    e.stopPropagation()
    degistir(e)
  }
  function degistir({ target: { name, value, type, checked } }) {
    if (!name) return
    yaz(eski => ({ ...eski, [name]: type === 'checkbox' ? checked : value,
      ...(name === 'ara' && { asansor:'' }), ...(name === 'personelAra' && { personel:'' }) }))
  }
  const a = detay.veri?.[0].asansor
  const bulunan = personeller.filter(x => x.ad.toLocaleLowerCase('tr').includes(form.personelAra?.trim().toLocaleLowerCase('tr') || ''))
  const kisi = personeller.find(x => String(x.id) === form.personel)
  const { tarih, baslangic, bitis, oncelik } = form
  const hata = Object.values(zamanHatalari({ tarih, baslangic, bitis }))[0]
  const sorgula = useMemo(() => (veri, signal) => api('/musaitlik-kontrolu', signal, JSON.parse(veri)), [api])
  const kontrol = useVeri(sorgula, kisi && !hata && JSON.stringify({
    personelId:kisi.id, planlananMudahaleZamani:tarih + 'T' + baslangic + ':00+03:00',
    tahminiSureDakika:dakika(bitis) - dakika(baslangic)
  }))
  const program = kontrol.veri?.[0]
  const tespit = form.tespitGun && form.tespitSaat && form.tespitGun + 'T' + form.tespitSaat + ':00+03:00'
  const guvenlik = [form.calisma, form.risk, ...bildirimler.filter(ad => form[ad])].filter(Boolean).join(' · ')
  const ozet = {
    Asansör: a && a.kod + ' · ' + a.ad, 'Arıza başlığı': form.baslik?.trim(), Öncelik: oncelik,
    'Bildirilen güvenlik durumu': guvenlik || 'Bildirilmedi', Personel: kisi?.ad || 'Seçilmedi'
  }
  const kontroller = { 'Asansör seçimi': a, Kategori:form.tur, Başlık:form.baslik?.trim(),
    'Tespit zamanı':tespit && Date.parse(tespit) <= Date.now(), 'Bildirim kaynağı':form.kaynak?.trim(),
    'Arıza açıklaması': form.aciklama?.trim(), 'Öncelik seçimi': oncelik }
  if (['Yüksek','Kritik'].includes(oncelik)) kontroller['Öncelik gerekçesi'] = form.gerekce?.trim()
  if (dosyaHatasi || belgeler.length) kontroller['Dosya seçimi'] = !dosyaHatasi
  if (tarih || baslangic || bitis) {
    kontroller['Müdahale zamanı'] = !hata
    if (kisi) kontroller['Personel müsaitliği'] = program?.musait
  }

  async function kaydet(onay) {
    if (islemSuruyor.current) return
    uyar('')
    const eksik = Object.keys(kontroller).filter(ad => !kontroller[ad])
    if (eksik.length) {
      pencere.current.close()
      return uyar('Kontrol edin · ' + eksik.join(', '))
    }
    if (tarih && Object.keys(zamanHatalari({ tarih, baslangic, bitis })).length) {
      pencere.current.close()
      return uyar('Müdahale zamanını güncelleyin.')
    }
    if (oncelik === 'Kritik' && !onay) return pencere.current.showModal()
    islemSuruyor.current = true
    beklet(true)
    try {
      const sonuc = await api('', new AbortController().signal, kayitGovdesi(form, istekId, tespit, belgeler))
      tamam(sonuc)
    } catch (e) {
      pencere.current.close()
      uyar(e.message || 'Arıza kaydedilemedi.')
      if (kisi && tarih) kontrol.tekrar()
    } finally {
      islemSuruyor.current = false
      beklet(false)
    }
  }

  return <form className="yp yeni-ariza" onSubmit={e => { e.preventDefault(); kaydet(false) }}>
    <div className="yp-bas">
      <div>
        <h1>Yeni Arıza Kaydı Oluştur</h1>
        <p>Arızalı asansörü seçin ve arıza bilgilerini girin.</p>
      </div>
      <button type="button" disabled={bekle} onClick={() => { window.location.hash = '#/arizalar' }}>
        ← Arıza Listesine Dön
      </button>
    </div>
    <div className="yp-icerik">
      <fieldset disabled={bekle} onChange={degistir} aria-label="Arıza kaydı">
        <section className="panel-kutu">
          <h2>Arızalı Asansör <em>*</em><small>Asansör seçimi zorunludur.</small></h2>
          <input type="search" name="ara" aria-label="Asansör ara" placeholder="Asansör kodu, seri numarası, adı veya bina adıyla ara" />
          <select name="asansor" aria-label="Arızalı asansör" required value={form.asansor || ''} onChange={sec}>
            <option value="">Asansör seçin</option>
            {asansorler.map(x => <option key={x.id} value={x.id}>{x.kod} · {x.ad} · {x.bina}</option>)}
          </select>
          <Durum sonuc={asansorSonuc} bos={!asansorler.length && 'Aktif asansör bulunamadı.'} />
        </section>
        <section className="panel-kutu">
          <h2>Arıza Genel Bilgileri</h2>
          <div className="yp-iki">
            <label>Arıza numarası<input disabled placeholder="Otomatik oluşturulur" /></label>
            <label>Arıza kategorisi <em>*</em><select name="tur" required>
              <option value="">Seçiniz</option>
              {secenekler?.turler?.map(k => <option key={k} value={k}>{turler[k] || k}</option>)}
            </select></label>
          </div>
          <Durum sonuc={secenekSonuc} bos={!secenekler?.turler?.length && 'Kategori bulunamadı.'} />
          <label>Arıza başlığı <em>*</em><input required maxLength={255} name="baslik" placeholder="Arızayı kısaca tanımlayın" /></label>
          <div className="yp-iki">
            <label>Tespit tarihi <em>*</em><input name="tespitGun" required type="date" /></label>
            <label>Tespit saati <em>*</em><input name="tespitSaat" required type="time" /></label>
          </div>
          {tespit && Date.parse(tespit) > Date.now() && <small className="yp-hata">Tespit zamanı gelecekte olamaz.</small>}
        </section>
        <section className="panel-kutu">
          <h2>Arıza Açıklaması ve Teknik Gözlemler</h2>
          <label>Arıza açıklaması <em>*</em>
            <textarea name="aciklama" required maxLength={2000} rows={4} placeholder="Arızanın nasıl ve ne zaman ortaya çıktığını açıklayın" />
            <small>{form.aciklama?.length || 0} / 2000</small>
          </label>
          <div className="yp-iki">
            <label>Hata kodu<input name="hataKodu" maxLength={100} /></label>
            <label>Belirtiler<input name="belirtiler" /></label>
          </div>
          <label>Teknik gözlemler<textarea name="teknikGozlemler" rows={2} /></label>
        </section>
        <section className="panel-kutu">
          <h2>Arıza Önceliği <em>*</em></h2>
          <div className="yp-dort">
            {['Düşük', 'Normal', 'Yüksek', 'Kritik'].map(ad =>
              <label className="ariza-secenek" key={ad}>
                <input type="radio" required name="oncelik" value={ad} />{ad}
              </label>)}
          </div>
          <label>Öncelik gerekçesi {['Yüksek','Kritik'].includes(oncelik) && <em>*</em>}
            <textarea name="gerekce" required={['Yüksek','Kritik'].includes(oncelik)} rows={2} placeholder="Öncelik seçiminin nedenini belirtin" /></label>
        </section>
        <section className="panel-kutu">
          <h2>İşletim ve Güvenlik Durumu</h2>
          <div className="yp-iki">
            <label>Asansörün çalışma durumu<select name="calisma"><option value="">Seçiniz</option>
              <option>Çalışıyor</option><option>Çalışmıyor</option><option>Kısıtlı çalışıyor</option></select></label>
            <label>Güvenlik riski<select name="risk"><option value="">Seçiniz</option>
              <option>Risk bildirildi</option><option>Risk bildirilmedi</option></select></label>
            {bildirimler.map(ad =>
              <label className="ariza-secenek" key={ad}><input name={ad} type="checkbox" />{ad}</label>)}
          </div>
          <label>Ek güvenlik bildirimi<textarea name="ekGuvenlikBildirimi" rows={2} /></label>
        </section>
        <section className="panel-kutu">
          <h2>Arıza Bildirim Bilgileri</h2>
          {secenekler && !secenekler.kaynaklar.length && !secenekler.kanallar?.length &&
            <small>Önceki bildirimlerden öneri bulunamadı. Kaynak ve kanalı yazabilirsiniz.</small>}
          <div className="yp-iki">
            <BildirimSecimi ad="Bildirim kaynağı" alan="kaynak" liste={secenekler?.kaynaklar} zorunlu />
            <BildirimSecimi ad="Bildirim kanalı" alan="kanal" liste={secenekler?.kanallar} />
            <label>Bildiren kişinin adı soyadı<input name="bildirenAdSoyad" maxLength={160} /></label>
            <label>Telefon numarası<input name="bildirenTelefon" maxLength={40} type="tel" /></label>
            <label>E-posta<input name="bildirenEposta" maxLength={254} type="email" /></label>
          </div>
        </section>
        <section className="panel-kutu">
          <h2>Teknik Personel Atama</h2>
          <input type="search" name="personelAra" aria-label="Personel ara" placeholder="Teknisyen adı veya soyadıyla ara" />
          <label>Teknik personel<select name="personel" value={form.personel || ''} onChange={sec}>
            <option value="">Atama yapma</option>
            {bulunan.map(x => <option key={x.id} value={x.id}>{x.ad}</option>)}</select></label>
          <Durum sonuc={personelSonuc} bos={!bulunan.length && 'Aktif teknisyen bulunamadı.'} />
          <h3>Müdahale Planlaması</h3>
          <div className="ariza-plan">
            <label>Müdahale tarihi<input name="tarih" type="date" /></label>
            <label>Başlangıç saati<input name="baslangic" type="time" /></label>
            <label>Bitiş saati<input name="bitis" type="time" /></label>
          </div>
        </section>
        <ArizaBelgeSecimi belgeler={belgeler} yaz={belgeYaz} bekle={bekle} hata={dosyaHatasi} uyar={dosyaUyar} />
        <section className="panel-kutu">
          <h2>Ek Bilgiler ve Teknik Talimatlar</h2>
          <textarea name="ekTeknikTalimatlar" maxLength={1000} aria-label="Ek bilgiler ve teknik talimatlar" rows={4} placeholder="Teknik ekibe iletilecek notları girin" />
          <small>{form.ekTeknikTalimatlar?.length || 0} / 1000</small>
        </section>
      </fieldset>
      <aside aria-label="Arıza özeti">
        <section className="panel-kutu">
          <h2>Seçilen Asansör Özeti</h2>
          {a ? <Bilgiler alanlar={{ Kod:a.kod, Ad:a.ad, Bina:a.bina, 'Son bakım':gun(a.son) }} /> :
            form.asansor ? <Durum sonuc={detay} /> : <p>Henüz asansör seçilmedi.</p>}
        </section>
        <section className="panel-kutu">
          <h2>Mevcut Güvenlik Durumu</h2>
          {a ? <><b>Son uygunluk · {uygunluk[a.uygunluk] || 'Bilgi yok'}</b>
            <small>Güncel kullanım güvenliği doğrulanmadı.</small></> :
            <p>{detay.hata ? 'Uygunluk alınamadı.' : form.asansor ? 'Uygunluk bilgisi bekleniyor.' : 'Önce asansör seçin.'}</p>}
        </section>
        <section className="panel-kutu">
          <h2>Son Üç Arıza Kaydı</h2>
          <SonArizalar sonuc={detay} asansor={form.asansor} />
        </section>
        <section className="panel-kutu">
          <h2>Personel Müsaitliği</h2>
          <b>{kisi?.ad || 'Personel seçilmedi'}</b>
          <p>{gun(tarih)} · {baslangic || '—'} – {bitis || '—'}</p>
          {!kisi ? <p>Müsaitlik için teknisyen seçin.</p> : hata ? <p>{hata}</p> :
            !program ? <Durum sonuc={kontrol} /> : <>
              <b role="status" className={program.musait ? 'yp-ok' : 'yp-hata'}>
                {program.musait ? 'Planlı görev çakışması yok.' : 'Görev saatleri çakışıyor.'}
              </b>
              {!program.aktifGorevler.length && <p>Aktif görev yok.</p>}
              {program.aktifGorevler.map(g => <p key={g.tur + g.id}>
                {program.cakisanlar.some(x => x.tur === g.tur && x.id === g.id) && <strong className="yp-hata">Çakışma · </strong>}
                {g.tur === 'BAKIM' ? 'Bakım' : g.tur === 'DENETIM' ? 'Denetim' : 'Arıza'} · {g.numara}
                <br />{[g.baslangic,g.bitis].filter(Boolean).map(x => new Date(x).toLocaleString('tr-TR',
                  { timeZone:'Europe/Istanbul', dateStyle:'short', timeStyle:'short' })).join(' – ') || 'Planlanmadı'}
              </p>)}
            </>}
          <small>Vardiya ve izin bilgisi dahil değildir.</small>
        </section>
        <section className="panel-kutu">
          <h2>Yeni Arıza Özeti</h2>
          <Bilgiler alanlar={{ ...ozet, Kategori:turler[form.tur], Açıklama:form.aciklama?.trim(),
            Tespit:tespit && gun(form.tespitGun) + ' ' + form.tespitSaat, Kaynak:form.kaynak, Kanal:form.kanal,
            'Ek dosya':String(belgeler.length) }} />
          <small>Şirketin müdahale hedefi ve tekrarlayan arıza ölçütleri tanımlı değil.</small>
        </section>
        <section className="panel-kutu">
          <h2>Kayıt Doğrulama Kontrolleri</h2>
          {Object.entries(kontroller).map(([ad, tamam]) =>
            <p key={ad} className={tamam ? 'yp-ok' : ''}>{tamam ? '✓' : '○'} {ad} · {tamam ? 'Tamam' : 'Bekliyor'}</p>)}
        </section>
      </aside>
      <dialog ref={pencere} aria-labelledby="kritik-baslik" onCancel={e => { if (bekle) e.preventDefault() }}>
        <h2 id="kritik-baslik">Kritik Arıza Onayı</h2>
        <Bilgiler alanlar={ozet} />
        <p className="kritik-uyari">Kritik arıza can güvenliğini etkileyebilir. Bildirilen riskleri ve alınan güvenlik önlemlerini kontrol edin.</p>
        <div className="ariza-islemler">
          <button type="button" disabled={bekle} onClick={() => pencere.current.close()}>Düzenlemeye Dön</button>
          <button type="button" disabled={bekle} onClick={() => kaydet(true)}>{bekle ? 'Kaydediliyor…' : 'Kritik Arızayı Kaydet'}</button>
        </div>
      </dialog>
    </div>
    <div className="yp-alt panel-kutu">
      <small>* Zorunlu alan</small>
      <div className="ariza-islemler">
        <button type="button" disabled={bekle} onClick={() => { window.location.hash = '#/arizalar' }}>Vazgeç</button>
        {uyari && <span role="alert" className="yp-hata">{uyari}</span>}
        <button type="submit" disabled={bekle}>{bekle ? 'Kaydediliyor…' : oncelik === 'Kritik' ? 'Kritik Arızayı İncele' : 'Arıza Kaydını Oluştur'}</button>
      </div>
    </div>
  </form>
}
