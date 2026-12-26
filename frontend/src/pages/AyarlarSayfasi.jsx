import { useEffect, useRef, useState } from 'react'
import { guvenlikOzeti, profilIstegi } from '../services/ProfilServisi.js'
import '../styles/ayarlar.css'

const gruplar = {
  'Hesap Ayarları': ['Profil Bilgileri', 'Hesap ve Güvenlik', 'Bildirim Tercihleri', 'Oturum Yönetimi'],
  'Şirket ve Operasyon': ['Şirket Bilgileri', 'Bakım Ayarları', 'Arıza Ayarları', 'Güvenlik Denetimi Ayarları', 'Kontrol Listesi Şablonları'],
  'Sistem Ayarları': ['Rapor ve Belge Ayarları', 'Veri Yönetimi', 'Erişim ve Güvenlik Ayarları', 'Sistem Bilgileri'],
}
const tercihler = [
  ['dil', 'Arayüz Dili', { tr: 'Türkçe' }],
  ['saatDilimi', 'Saat Dilimi', { 'Europe/Istanbul': 'Türkiye (UTC+3)', UTC: 'UTC' }],
  ['tarihBicimi', 'Tarih Formatı', { 'GG.AA.YYYY': 'GG.AA.YYYY', 'YYYY-AA-GG': 'YYYY-AA-GG' }],
  ['saatBicimi', 'Saat Formatı', { 12: '12 saat', 24: '24 saat' }],
  ['acilis', 'Varsayılan Açılış Sayfası', { 'ana-sayfa': 'Ana Sayfa', asansorler: 'Asansörler', ayarlar: 'Ayarlar' }],
  ['boyut', 'Tablo Sayfa Kayıt Sayısı', { 5: 5, 10: 10, 20: 20, 50: 50 }],
]
const bildirimler = [
  ['yaklasanBakim', 'Yaklaşan bakım'], ['gecikenBakim', 'Geciken bakım'], ['yeniAriza', 'Yeni arıza'],
  ['kritikAriza', 'Kritik arıza', true], ['denetim', 'Yaklaşan güvenlik denetimi'],
  ['kritikBulgu', 'Kritik teknik bulgu', true], ['uygunluk', 'Uygunluk değerlendirmesi'], ['sistem', 'Sistem'],
]

function Kart({ baslik, children }) {
  return <section className="panel-kutu"><h2>{baslik}</h2>{children}</section>
}

function tarihMetni(deger, t, saat = true) {
  if (!deger) return 'Kayıt yok'
  const an = new Date(deger)
  const timeZone = t.saatDilimi
  const gun = an.toLocaleDateString(t.tarihBicimi === 'YYYY-AA-GG' ? 'sv-SE' : 'tr-TR',
    { timeZone, year: 'numeric', month: '2-digit', day: '2-digit' })
  return saat ? gun + ' ' + an.toLocaleTimeString('tr-TR',
    { timeZone, hour: '2-digit', minute: '2-digit', hour12: t.saatBicimi === '12' }) : gun
}

function GuvenlikOzeti({ token, tarih }) {
  const [ozet, ozetAyarla] = useState(null)
  const [hata, hataAyarla] = useState(false)
  const [deneme, yenile] = useState(0)
  useEffect(() => {
    const iptal = new AbortController()
    hataAyarla(false)
    guvenlikOzeti(token, AbortSignal.any([iptal.signal, AbortSignal.timeout(15000)]))
      .then(veri => { if (!iptal.signal.aborted) ozetAyarla(veri) })
      .catch(() => { if (!iptal.signal.aborted) hataAyarla(true) })
    return () => iptal.abort()
  }, [token, deneme])

  return <Kart baslik="Hesap ve Güvenlik Özeti">
    {hata ? <div role="alert">Güvenlik özeti alınamadı.
      <button type="button" onClick={() => yenile(n => n + 1)}>Tekrar dene</button>
    </div> : !ozet ? <p role="status">Güvenlik özeti yükleniyor…</p> :
      <div className="ayar-alanlar">
        <div>Son başarılı giriş<p>{tarih(ozet.sonGiris)}</p></div>
        <div>Son parola değişikliği<p>{tarih(ozet.parolaDegisimi)}</p></div>
        <div>Hesap durumu<p>{ozet.aktif ? 'Aktif' : 'Pasif'}</p></div>
        <div>Mevcut oturum
          <p>Başlangıç · {tarih(ozet.oturum?.baslangic)}</p>
          <p>Bitiş · {tarih(ozet.oturum?.bitis)}</p>
        </div>
      </div>}
    <div className="ayar-satir">
      <button type="button" disabled>Parola değiştir</button>
      <button type="button" disabled>Diğer oturumları yönet</button>
    </div>
  </Kart>
}

const alanlar = [
  ['ad', 'Ad', 100, 'text', true], ['soyad', 'Soyad', 100, 'text', true],
  ['eposta', 'E-posta Adresi', 254, 'email', true], ['telefon', 'Telefon Numarası', 32, 'tel'],
  ['unvan', 'Görev / Ünvan', 100, 'text'], ['departman', 'Departman', 100, 'text'],
]

export default function AyarlarSayfasi({ kullanici, token, profilGuncelle, degisiklik, islemSuruyor }) {
  const [profil, profilAyarla] = useState(null)
  const [taslak, taslakAyarla] = useState({})
  const [hata, hataAyarla] = useState(null)
  const [mesaj, mesajAyarla] = useState('')
  const [bekle, bekleAyarla] = useState(false)
  const [deneme, yenile] = useState(0)
  const secici = useRef(null)
  const secimler = { ...profil?.tercihler, ...taslak.tercihler }
  const degisti = alanlar.some(([key]) => key in taslak && taslak[key] !== (profil?.[key] ?? '')) ||
    Object.keys(secimler).some(key => secimler[key] !== profil.tercihler[key])

  function sec(key, deger) {
    taslakAyarla({ ...taslak, tercihler: { ...taslak.tercihler, [key]: deger } })
    temizle()
  }

  useEffect(() => {
    degisiklik.current = degisti
    function uyar(e) { e.preventDefault(); e.returnValue = true }
    if (degisti || bekle) window.addEventListener('beforeunload', uyar)
    return () => {
      degisiklik.current = null
      window.removeEventListener('beforeunload', uyar)
    }
  }, [degisti, degisiklik, bekle])

  useEffect(() => {
    const iptal = new AbortController()
    hataAyarla(null)
    profilIstegi(token, 'GET', null, AbortSignal.any([iptal.signal, AbortSignal.timeout(15000)]))
      .then(veri => { if (!iptal.signal.aborted) profilAyarla(veri) })
      .catch(e => { if (!iptal.signal.aborted) hataAyarla(e) })
    return () => iptal.abort()
  }, [token, deneme])

  function temizle() {
    mesajAyarla('')
    hataAyarla(null)
  }

  async function gonder(method, dosya) {
    if (islemSuruyor.current) return
    const kayit = method === 'PUT'
    const veri = kayit ? Object.fromEntries(alanlar.map(([key]) =>
      [key, (taslak[key] ?? profil[key] ?? '').trim()])) : dosya
    if (kayit) veri.tercihler = secimler
    islemSuruyor.current = true
    bekleAyarla(true)
    temizle()
    try {
      const sonuc = await profilIstegi(token, method, veri)
      profilAyarla(sonuc)
      profilGuncelle(sonuc)
      if (kayit) taslakAyarla({})
      mesajAyarla(kayit ? 'Değişiklikler kaydedildi.' : method === 'POST' ? 'Fotoğraf yüklendi.' : 'Fotoğraf kaldırıldı.')
    } catch (e) {
      hataAyarla(e)
    } finally {
      islemSuruyor.current = false
      bekleAyarla(false)
    }
  }

  if (!profil) return <section className="panel-kutu ayar-durum">
    <h1>Ayarlar</h1>
    {hata ? <><p role="alert">{hata.message}</p>
      <button className="panel-ana-dugme" onClick={() => yenile(n => n + 1)}>Tekrar dene</button></>
      : <p role="status">Profil yükleniyor…</p>}
  </section>
  const adSoyad = [profil.ad, profil.soyad].join(' ')
  const basHarfler = [profil.ad, profil.soyad].map(ad => ad[0]).join('').toLocaleUpperCase('tr-TR')
  const sirket = profil.sirket?.ad ?? kullanici.sirket.ad
  const tarih = (deger, saat) => tarihMetni(deger, profil.tercihler, saat)
  const rol = kullanici.roller.map(kod => ({
    SIRKET_ADMIN: 'Şirket Yöneticisi', TEKNISYEN: 'Teknisyen',
  })[kod] ?? kod).join(', ')
  const sabitler = [
    ['Kullanıcı Numarası', kullanici.kullaniciId], ['Kullanıcı Rolü', rol],
    ['Bağlı Şirket', sirket], ['Hesap Oluşturulma Tarihi', tarih(profil.olusturmaTarihi, false)],
  ]
  return <form className="ayarlar" onSubmit={e => {
    e.preventDefault()
    if (degisti) gonder('PUT')
  }}>
    <div className="dashboard-ust"><div>
      <h1>Ayarlar</h1>
      <p>Hesap bilgilerinizi, güvenlik tercihlerinizi ve sistem ayarlarınızı yönetin.</p>
    </div></div>
    <div className="ayar-icerik">
      <nav className="panel-kutu" aria-label="Ayar kategorileri">
        {Object.entries(gruplar).map(([ad, liste]) => <section key={ad}>
          <h2>{ad}</h2>
          {liste.map(item => item === 'Profil Bilgileri'
            ? <span key={item} aria-current="page">{item}</span>
            : <button key={item} type="button" disabled>{item}</button>)}
        </section>)}
      </nav>
      <div className="ayar-kolon">
        <section className="panel-kutu ayar-profil">
          {profil.fotograf ? <img className="panel-avatar" src={profil.fotograf} alt="Profil fotoğrafı" />
            : <span className="panel-avatar" aria-hidden="true">{basHarfler}</span>}
          <div><h2>{adSoyad}</h2><strong>{rol}</strong><p>{sirket}</p></div>
          <div className="ayar-foto">
            <input hidden type="file" accept="image/jpeg,image/png" ref={secici} onChange={e => {
              const dosya = e.target.files[0]
              e.target.value = ''
              if (dosya) gonder('POST', dosya)
            }} />
            <button type="button" disabled={bekle} onClick={() => secici.current.click()}>
              {profil.fotograf ? 'Fotoğrafı değiştir' : 'Fotoğraf yükle'}
            </button>
            {profil.fotograf && <button type="button" disabled={bekle} onClick={() => {
              if (window.confirm('Profil fotoğrafı kaldırılsın mı?')) gonder('DELETE')
            }}>Fotoğrafı kaldır</button>}
            <small>JPEG, PNG · En fazla 2 MB<br />Fotoğraf anında kaydedilir.</small>
          </div>
        </section>
        <Kart baslik="Kişisel Bilgiler">
          <div className="ayar-alanlar">
            {alanlar.map(([key, ad, max, type, zorunlu]) => <label key={key}>{ad}
              <input name={key} type={type} required={zorunlu} maxLength={max} disabled={bekle}
                value={taslak[key] ?? profil[key] ?? ''} aria-invalid={!!hata?.alanlar?.[key]}
                onChange={e => {
                  taslakAyarla({ ...taslak, [key]: e.target.value })
                  temizle()
                }} />
              {hata?.alanlar?.[key] && <small role="alert">{hata.alanlar[key]}</small>}
            </label>)}
            {sabitler.map(([ad, deger]) => <label key={ad}>{ad}
              <input value={deger} readOnly />
            </label>)}
          </div>
        </Kart>
        <GuvenlikOzeti token={token} tarih={tarih} />
        <Kart baslik="Kullanıcı Tercihleri">
          <div className="ayar-alanlar">
            {tercihler.map(([key, ad, liste]) => <label key={key}>{ad}
              <select disabled={bekle || key === 'dil'} value={secimler[key]}
                onChange={e => sec(key, key === 'boyut' ? Number(e.target.value) : e.target.value)}>
                {Object.entries(liste).map(([kod, etiket]) => <option key={kod} value={kod}>{etiket}</option>)}
              </select>
              <small role="alert">{hata?.alanlar?.['tercihler.' + key]}</small>
            </label>)}
          </div>
        </Kart>
        <Kart baslik="Bildirim Tercihleri Özeti">
          {bildirimler.map(([key, ad, zorunlu]) => <label className="ayar-satir" key={key}>
            <span>{ad} bildirimleri{zorunlu && <small> · Zorunlu</small>}</span>
            <input type="checkbox" role="switch" checked={secimler[key]} disabled={bekle || zorunlu}
              onChange={e => sec(key, e.target.checked)} />
          </label>)}
        </Kart>
      </div>
      <aside className="ayar-kolon">
        <Kart baslik="Hesap Özeti">
          <div className="ayar-satir">Kullanıcı<strong>{adSoyad}</strong></div>
          <div className="ayar-satir">Rol<strong>{rol}</strong></div>
          <div className="ayar-satir">Durum<strong>{profil.aktif ? 'Aktif' : 'Pasif'}</strong></div>
          <div className="ayar-satir">Kayıt<strong>{tarih(profil.olusturmaTarihi, false)}</strong></div>
        </Kart>
        <Kart baslik="Şirket Özeti"><strong>{sirket}</strong>
          {profil.sirket && <>
            <div className="ayar-satir">Aktif kullanıcı<strong>{profil.sirket.aktifKullanici}</strong></div>
            <div className="ayar-satir">Aktif asansör<strong>{profil.sirket.aktifAsansor}</strong></div>
            <div className="ayar-satir">Durum<strong>{profil.sirket.aktif ? 'Aktif' : 'Pasif'}</strong></div>
          </>}
        </Kart>
        <Kart baslik="Son Hesap Hareketleri">
          {profil.hareketler.length ? <ul className="ayar-gecmis">
            {profil.hareketler.map(({ islem, zaman }, i) => <li key={zaman + i}>
              {islem}<time dateTime={zaman}>{tarih(zaman)}</time>
            </li>)}
          </ul> : <p>Kayıtlı hareket yok.</p>}
        </Kart>
        <Kart baslik="Yardım ve Destek">
          {['Kullanım Kılavuzu', 'Sistem Hakkında', 'Teknik Destek'].map(ad =>
            <button type="button" key={ad} disabled>{ad}</button>)}
        </Kart>
      </aside>
    </div>
    <footer>
      <small role={hata ? 'alert' : 'status'}>{bekle ? 'İşlem sürüyor…' :
        hata?.message || mesaj || (degisti ? 'Kaydedilmemiş değişiklikler var.' : '')}</small>
      <button className="panel-kutu" type="button" disabled={bekle || !degisti} onClick={() => {
        taslakAyarla({})
        temizle()
      }}>Vazgeç</button>
      <button className="panel-ana-dugme" type="submit" disabled={bekle || !degisti}>Değişiklikleri Kaydet</button>
    </footer>
  </form>
}
