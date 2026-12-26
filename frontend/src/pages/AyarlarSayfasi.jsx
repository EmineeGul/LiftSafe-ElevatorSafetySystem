import { useEffect, useRef, useState } from 'react'
import { guvenlikOzeti, profilIstegi } from '../services/ProfilServisi.js'
import { useVeri } from '../hooks/useBakimListeleme.js'
import { turler } from '../components/bakim/BakimFiltreleri.jsx'
import { useDenetimApi } from './DenetimListesi.jsx'
import { version } from '../../package.json'
import '../styles/ayarlar.css'

const gruplar = {
  'Hesap Ayarları': ['Profil Bilgileri', 'Hesap ve Güvenlik', 'Kullanıcı Tercihleri', 'Bildirim Tercihleri'],
  'Şirket ve Operasyon': ['Şirket Bilgileri', 'Kontrol Listesi Şablonları'],
  'Sistem Ayarları': ['Sistem Bilgileri'],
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

const bolumler = {
  'Profil Bilgileri': 'ayar-profil',
  'Hesap ve Güvenlik': 'ayar-guvenlik',
  'Kullanıcı Tercihleri': 'ayar-tercihler',
  'Bildirim Tercihleri': 'ayar-bildirim',
  'Şirket Bilgileri': 'ayar-sirket',
  'Kontrol Listesi Şablonları': 'ayar-sablon',
  'Sistem Bilgileri': 'ayar-sistem',
}

function AyarMenusu() {
  const menu = useRef(null)
  const [aktif, aktifAyarla] = useState('ayar-profil')

  function konumlar() {
    const nav = menu.current
    const ust = parseFloat(getComputedStyle(nav).top) +
      (matchMedia('(max-width: 740px)').matches ? nav.offsetHeight + 8 : 0)
    const son = document.documentElement.scrollHeight - innerHeight
    const ids = Object.values(bolumler)
    // Sayfa sonunda üst kenara ulaşamayan kartlara ayrı kaydırma konumları ayır.
    const aralik = Math.min(100, Math.max(0, son) / ids.length)
    return ids.map((id, i) => ({
      id, top: Math.max(0, Math.min(document.getElementById(id).getBoundingClientRect().top + scrollY - ust,
        son - (ids.length - 1 - i) * aralik)),
    }))
  }

  useEffect(() => {
    function izle() {
      const hedef = konumlar().findLast(b => b.top <= scrollY + 2)
      aktifAyarla(hedef?.id ?? 'ayar-profil')
    }
    const boyut = new ResizeObserver(izle)
    boyut.observe(menu.current.parentElement)
    window.addEventListener('scroll', izle, { passive: true })
    window.addEventListener('resize', izle)
    return () => {
      boyut.disconnect()
      window.removeEventListener('scroll', izle)
      window.removeEventListener('resize', izle)
    }
  }, [])

  useEffect(() => {
    const nav = menu.current
    const dugme = nav.querySelector('[aria-current]')
    const alan = nav.getBoundingClientRect()
    const kutu = dugme.getBoundingClientRect()
    nav.scrollBy({ left: Math.min(0, kutu.left - alan.left) + Math.max(0, kutu.right - alan.right),
      top: Math.min(0, kutu.top - alan.top) + Math.max(0, kutu.bottom - alan.bottom) })
  }, [aktif])

  return <nav ref={menu} className="panel-kutu" aria-label="Ayar kategorileri">
    {Object.entries(gruplar).map(([ad, liste]) => <section key={ad}>
      <h2>{ad}</h2>
      {liste.map(item => <button key={item} type="button"
        aria-controls={bolumler[item]} aria-current={aktif === bolumler[item] ? 'location' : undefined}
        onClick={() => window.scrollTo({
          top: konumlar().find(b => b.id === bolumler[item]).top,
          behavior: matchMedia('(prefers-reduced-motion: reduce)').matches ? 'instant' : 'smooth',
        })}>{item}</button>)}
    </section>)}
  </nav>
}

function Kart({ baslik, children, id }) {
  return <section id={id} className="panel-kutu"><h2>{baslik}</h2>{children}</section>
}

function Yukleme({ sonuc }) {
  return sonuc.hata ? <p role="alert">{sonuc.hata}
    <button type="button" onClick={sonuc.tekrar}>Tekrar dene</button>
  </p> : <p role="status">Yükleniyor…</p>
}

function Sablonlar({ bakimApi, token, cikisYap }) {
  const denetimApi = useDenetimApi(token, cikisYap)
  const [asansor, asansorSec] = useState('')
  const [alan, alanSec] = useState('bakim')
  const [tur, turSec] = useState('')
  const [arama, ara] = useState('')
  const denetim = alan === 'denetim'
  const kaynak = useVeri(bakimApi, '/planlama/asansorler')
  const ozet = useVeri(denetimApi, denetim && '/ozet')
  useEffect(() => {
    const sure = setTimeout(() => ara(tur.trim()), 300)
    return () => clearTimeout(sure)
  }, [tur])
  const sorgu = asansor && tur.trim() && (!denetim || arama === tur.trim()) &&
    '/planlama/kontrol-listeleri?' + new URLSearchParams({ asansor, tur: tur.trim() })
  const sonuc = useVeri(denetim ? denetimApi : bakimApi, sorgu)
  return <Kart id="ayar-sablon" baslik="Kontrol Listesi Şablonları">
    {!kaynak.veri ? <Yukleme sonuc={kaynak} /> : !kaynak.veri[0].length ?
      <p>Planlamaya uygun asansör bulunamadı.</p> : <>
      <div className="ayar-alanlar">
        <label>Asansör<select value={asansor} onChange={e => asansorSec(e.target.value)}>
          <option value="">Asansör seçin</option>
          {kaynak.veri[0].map(a => <option key={a.id} value={a.id}>{a.kod} · {a.ad}</option>)}
        </select></label>
        <label>İşlem<select value={alan} onChange={e => { alanSec(e.target.value); turSec('') }}>
          <option value="bakim">Bakım</option><option value="denetim">Güvenlik denetimi</option>
        </select></label>
        {denetim ? <label>Denetim türü
          <input list="ayar-denetim-turleri" maxLength={100} placeholder="Tür seçin veya yazın"
            value={tur} onChange={e => turSec(e.target.value)}
            onKeyDown={e => { if (e.key === 'Enter') e.preventDefault() }} />
          <datalist id="ayar-denetim-turleri">{ozet.veri?.[0].turler.map(t => <option key={t} value={t} />)}</datalist>
        </label> : <label>Bakım türü<select value={tur} onChange={e => turSec(e.target.value)}>
          <option value="">Tür seçin</option>
          {Object.entries(turler).map(([kod, ad]) => <option key={kod} value={kod}>{ad}</option>)}
        </select></label>}
      </div>
      {denetim && ozet.hata && <Yukleme sonuc={ozet} />}
      {sorgu && (!sonuc.veri ? <Yukleme sonuc={sonuc} /> : !sonuc.veri[0].length ?
        <p>Seçime uygun şablon bulunamadı.</p> : sonuc.veri[0].map(s =>
          <details className="ayar-sablon" key={s.id}>
            <summary>{s.ad} · v{s.surum} · {s.kategoriler.length} kategori</summary>
            {s.kategoriler.map((k, i) => <div key={i}>
              <strong>{k.ad}{k.zorunlu && ' · Zorunlu'}</strong>
              <ul>{k.maddeler.map((m, j) => <li key={j}>{m.ad ?? m}</li>)}</ul>
            </div>)}
          </details>))}
    </>}
  </Kart>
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

  return <Kart id="ayar-guvenlik" baslik="Hesap ve Güvenlik Özeti">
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

export default function AyarlarSayfasi({ kullanici, token, profilGuncelle, degisiklik, islemSuruyor, bakimApi, cikisYap, saklamaGun }) {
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
      <p>Profilinizi ve tercihlerinizi yönetin, şirket ve sistem bilgilerini inceleyin.</p>
    </div></div>
    <div className="ayar-icerik">
      <AyarMenusu />
      <div className="ayar-kolon">
        <section id="ayar-profil" className="panel-kutu ayar-profil">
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
        <Kart id="ayar-tercihler" baslik="Kullanıcı Tercihleri">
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
        <Kart id="ayar-bildirim" baslik="Bildirim Tercihleri Özeti">
          {bildirimler.map(([key, ad, zorunlu]) => <label className="ayar-satir" key={key}>
            <span>{ad} bildirimleri{zorunlu && <small> · Zorunlu</small>}</span>
            <input type="checkbox" role="switch" checked={secimler[key]} disabled={bekle || zorunlu}
              onChange={e => sec(key, e.target.checked)} />
          </label>)}
        </Kart>
        <Kart id="ayar-sirket" baslik="Şirket Bilgileri">
          <div className="ayar-satir">Şirket<strong>{sirket}</strong></div>
          {profil.sirket && <>
            <div className="ayar-satir">E-posta<strong>{profil.sirket.eposta || '—'}</strong></div>
            <div className="ayar-satir">Telefon<strong>{profil.sirket.telefon || '—'}</strong></div>
            <div className="ayar-satir">Adres<strong>{profil.sirket.adres || '—'}</strong></div>
            <div className="ayar-satir">Kayıt tarihi<strong>{tarih(profil.sirket.olusturmaTarihi, false)}</strong></div>
          </>}
        </Kart>
        <Sablonlar bakimApi={bakimApi} token={token} cikisYap={cikisYap} />
        <Kart id="ayar-sistem" baslik="Sistem Bilgileri">
          <div className="ayar-satir">Arayüz sürümü<strong>{version}</strong></div>
          <div className="ayar-satir">Tarayıcı saat dilimi<strong>{Intl.DateTimeFormat().resolvedOptions().timeZone}</strong></div>
          {saklamaGun != null && <div className="ayar-satir">Asansör arşivi saklama süresi<strong>{saklamaGun} gün</strong></div>}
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
