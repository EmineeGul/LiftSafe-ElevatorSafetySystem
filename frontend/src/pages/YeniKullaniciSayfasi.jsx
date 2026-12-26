import { useEffect, useMemo, useRef, useState } from 'react'
import YeterlilikBelgeleri, { uygunDosya } from '../components/YeterlilikBelgeleri.jsx'
import { useVeri } from '../hooks/useBakimListeleme.js'
import { kullaniciYonetimiServisi } from '../services/KullaniciYonetimiServisi.js'
import { AsansorFormKarti as Kart } from '../components/asansor/ekleme/AsansorFormBolumu.jsx'
import { bildirimler, roller } from '../utils/kullaniciAlanlari.js'
import '../styles/asansor-ekleme.css'
import '../styles/yeni-kullanici.css'

const aciklama = {
  SIRKET_ADMIN: 'Şirket kullanıcılarını, asansörleri ve operasyonları yönetir.',
  TEKNISYEN: 'Kendisine atanan bakım görevlerini gerçekleştirir.',
  DENETCI: 'Kendi profiline erişir. Denetim planlama yetkisi bulunmaz.',
}

function useOnizleme(api, bilgiler) {
  const [sonuc, yaz] = useState({})
  useEffect(() => {
    if (!bilgiler) return
    const kontrol = new AbortController()
    const id = setTimeout(() => {
      api('/onizleme', kontrol.signal, bilgiler).then(veri => {
        if (!kontrol.signal.aborted) yaz({ bilgiler, veri })
      }).catch(e => {
        if (!kontrol.signal.aborted) yaz({ bilgiler, hata: e instanceof TypeError ? 'Servise ulaşılamadı.' : e.message })
      })
    }, 400)
    return () => { clearTimeout(id); kontrol.abort() }
  }, [api, bilgiler])
  return bilgiler && bilgiler === sonuc.bilgiler ? sonuc : {}
}

function parolaUret() {
  const alfabe = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789!#$%&*+-'
  let sonuc
  do {
    sonuc = Array.from(crypto.getRandomValues(new Uint8Array(20)), n => alfabe[n % alfabe.length]).join('')
  } while (!kurallar(sonuc).every(([, uygun]) => uygun))
  return sonuc
}

function kurallar(p) {
  return [['En az 12 karakter', p.length >= 12], ['Büyük ve küçük harf', /[A-Z]/.test(p) && /[a-z]/.test(p)],
    ['Rakam', /\d/.test(p)], ['Özel karakter', /[^\p{L}\d\s]/u.test(p)]]
}

function Alan({ ad, tam, bilgi, ...props }) {
  return <label className={'ekleme-alan' + (tam ? ' ekleme-tam' : '')}>
    <strong>{ad}{props.required && <em> *</em>}</strong>
    <input {...props} />
    {bilgi && <small>{bilgi}</small>}
  </label>
}

function Anahtar({ ad, ...props }) {
  return <label className="yk-anahtar">{ad}<input type="checkbox" role="switch" {...props} /></label>
}

function Ozet({ satirlar }) {
  return <dl className="ekleme-ozet">{satirlar.map(([ad, deger]) =>
    <div key={ad}><dt>{ad}</dt><dd>{deger || '—'}</dd></div>)}</dl>
}

function Kontroller({ liste }) {
  return <ul className="yk-kontrol">{liste.map(([ad, uygun]) =>
    <li key={ad} data-ok={!!uygun}>{uygun ? '✓' : '○'} {ad}</li>)}</ul>
}

function Yetkiler({ yetkiler, rol }) {
  const satirlar = yetkiler.map(({ modul, okuma, ekleme, duzenleme, aktarim }) =>
    [modul, ...[okuma, ekleme, duzenleme, aktarim].map(izin => izin.some(r => rol.includes(r)))])
  return <div className="yk-tablo">
    <table aria-label="Seçilen rollerin yetkileri">
      <thead><tr>{['Modül', 'Görüntüleme', 'Oluşturma', 'Güncelleme', 'Dışa aktarma'].map(ad => <th key={ad}>{ad}</th>)}</tr></thead>
      <tbody>{satirlar.map(([ad, ...haklar]) => <tr key={ad}><th scope="row">{ad}</th>
        {haklar.map((hak, i) => <td key={i} data-ok={hak}>{hak ? '✓' : '—'}</td>)}</tr>)}</tbody>
    </table>
    <small>Teknisyen erişimi atanan bakımlarla, kullanıcı güncellemesi hesap durumuyla sınırlıdır.</small>
  </div>
}

export default function YeniKullaniciSayfasi({ sirket, token, cikisYap, geri, degisiklik, islemSuruyor, tamam }) {
  const [istekId] = useState(() => crypto.randomUUID())
  const [bekle, beklet] = useState(false)
  const [kayitHatasi, hataYaz] = useState('')
  const [dosya, dosyaSec] = useState(null)
  const [belgeler, belgeSec] = useState([])
  const [bildirim, bildirimSec] = useState(() => Object.fromEntries(bildirimler.map(([id]) => [id, id !== 'sistem'])))
  const api = useMemo(() => kullaniciYonetimiServisi(token, cikisYap), [token, cikisYap])
  const kaynak = useVeri(api, '/yeni')
  const form = kaynak.veri?.[0]
  const [departman, departmanSec] = useState('')
  const [personel, personelSec] = useState({ uzmanliklar: [] })
  function teknikAlan(alan) {
    return {
      value: personel[alan] ?? '',
      onChange: e => {
        const v = e.target.value
        personelSec({ ...personel, [alan]: !v ? null : alan === 'deneyim' ? Number(v) : v })
      },
    }
  }
  const [ad, adSec] = useState('')
  const [soyad, soyadSec] = useState('')
  const [unvan, unvanSec] = useState('')
  const [rol, rolSec] = useState([])
  const [foto, fotoSec] = useState('')
  const [hata, hataSec] = useState('')
  const [parola, parolaSec] = useState('')
  const [tekrar, tekrarSec] = useState('')
  const [goster, gosterSec] = useState(false)
  const [zorunlu, zorunluSec] = useState(true)
  const [aktif, aktifSec] = useState(true)
  const [not, notSec] = useState('')
  const secici = useRef(null)
  const [deneme, yenidenDene] = useState(0)
  const teknik = rol.includes('TEKNISYEN')
  const isim = [ad.trim(), soyad.trim()].filter(Boolean).join(' ')
  const bilgiler = useMemo(() => form && ad.trim() && soyad.trim() ? {
    ad, soyad, departman, unvan, roller: rol, teknik: teknik ? personel : null,
  } : null, [form, ad, soyad, departman, unvan, rol, teknik, personel, deneme])
  const onizleme = useOnizleme(api, bilgiler)
  const eposta = onizleme.veri?.eposta ?? ''
  const uygunluk = kurallar(parola)
  const puan = uygunluk.filter(([, ok]) => ok).length
  const ayni = !!parola && parola === tekrar
  const parolaUygun = parola.trim().length > 0 && parola.length >= 12 && new TextEncoder().encode(parola).length <= 72
  const kontroller = [['Ad ve soyad', ad.trim() && soyad.trim()], ['E-posta oluşturuldu', eposta],
    ['Şirket seçili', sirket.id], ['Rol seçildi', rol.length], ['Parola uzunluğu uygun', parolaUygun],
    ['Parolalar eşleşiyor', ayni], ['Zorunlu bildirimler açık', bildirim.kritikAriza && bildirim.kritikBulgu]]
  const hazir = kontroller.every(([, uygun]) => uygun)
  const avatar = foto ? <img className="yk-avatar" src={foto} alt="Profil" /> :
    <span className="yk-avatar">{(ad.trim().charAt(0) + soyad.trim().charAt(0)).toLocaleUpperCase('tr') || '♙'}</span>

  useEffect(() => () => { if (foto) URL.revokeObjectURL(foto) }, [foto])
  useEffect(() => {
    function ayril(e) {
      if (degisiklik.current) {
        e.preventDefault()
        e.returnValue = true
      }
    }
    window.addEventListener('beforeunload', ayril)
    return () => {
      window.removeEventListener('beforeunload', ayril)
      degisiklik.current = null
    }
  }, [degisiklik])

  function fotograf(file) {
    if (!file) return
    if (!uygunDosya(file)) {
      hataSec('En fazla 5 MB boyutunda bir JPG, JPEG veya PNG seçin.')
      return
    }
    hataSec('')
    dosyaSec(file)
    fotoSec(URL.createObjectURL(file))
  }

  async function kaydet(e) {
    e.preventDefault()
    if (islemSuruyor.current || !hazir) return
    const alanlar = new FormData(e.currentTarget)
    const secilen = teknik ? belgeler : []
    const kayit = {
      istekId, aktif, parola, parolaTekrari: tekrar, parolaDegistirilmeli: zorunlu,
      bilgiler: { ...bilgiler, telefon: alanlar.get('telefon') || null, dogum: alanlar.get('dogum') || null,
        bolge: alanlar.get('bolge') || null, baslangic: alanlar.get('baslangic') || null, aciklama: not },
      bildirim, belgeler: secilen.map(({ tur, gecerlilik }) => ({ tur, gecerlilik })),
    }
    const veri = new FormData()
    veri.append('kayit', new Blob([JSON.stringify(kayit)], { type: 'application/json' }))
    if (dosya) veri.append('fotograf', dosya)
    secilen.forEach(b => veri.append('belgeler', b.dosya))
    islemSuruyor.current = true
    beklet(true)
    hataYaz('')
    try {
      const sonuc = await api('', new AbortController().signal, veri)
      degisiklik.current = null
      tamam(sonuc)
      window.scrollTo(0, 0)
    } catch (err) {
      hataYaz(err instanceof TypeError || err.name === 'TimeoutError'
        ? 'Kayıt sonucu alınamadı. Bu formdan tekrar deneyin.' : err.message)
    } finally {
      islemSuruyor.current = false
      beklet(false)
    }
  }

  if (kaynak.hata) return <div role="alert">{kaynak.hata}
    <button type="button" onClick={kaynak.tekrar}>Tekrar dene</button>
    <button type="button" onClick={geri}>Listeye dön</button></div>
  if (!form) return <p role="status">Kullanıcı bilgileri yükleniyor…</p>

  return <form className="dashboard asansor-ekleme yk" onSubmit={kaydet}
    onChange={() => { degisiklik.current = true }}>
    <div className="dashboard-ust">
      <div><h1>Yeni Kullanıcı Ekle</h1><p>Şirketinize bağlı kullanıcının bilgilerini, görevlerini ve erişim yetkilerini belirleyin.</p></div>
      <button type="button" className="panel-kutu" onClick={geri}>← Kullanıcı Listesine Dön</button>
    </div>
    <div className="ekleme-yerlesim">
      <fieldset className="ekleme-sutun ekleme-alan-grubu" disabled={bekle}>
        <section className="panel-kutu ekleme-kart yk-foto">
          {avatar}<div><h2>1. Profil Fotoğrafı</h2><small>JPG, JPEG veya PNG · En fazla 5 MB</small></div>
          <input hidden ref={secici} type="file" accept="image/jpeg,image/png" onChange={e => {
            fotograf(e.target.files[0])
            e.target.value = ''
          }} />
          <button type="button" onClick={() => secici.current.click()}>{foto ? 'Fotoğrafı değiştir' : 'Fotoğraf yükle'}</button>
          <button type="button" disabled={!foto} onClick={() => {
            dosyaSec(null)
            fotoSec('')
            hataSec('')
          }}>Fotoğrafı kaldır</button>
          {hata && <em role="alert">{hata}</em>}
        </section>
        <Kart id="kisisel" baslik="2. Kişisel Bilgiler">
          <div className="ekleme-alanlar">
            <Alan ad="Ad" required maxLength={100} value={ad} onChange={e => adSec(e.target.value)} />
            <Alan ad="Soyad" required maxLength={100} value={soyad} onChange={e => soyadSec(e.target.value)} />
            <Alan tam ad="E-posta Adresi" readOnly value={eposta}
              bilgi={eposta ? 'Ön izleme adresidir. Kayıt sırasında çakışırsa numara eklenir.' :
                bilgiler ? (onizleme.hata || 'Adres kontrol ediliyor…') : 'Ad ve soyad girildiğinde otomatik oluşturulur.'} />
            {onizleme.hata && <button type="button" onClick={() => yenidenDene(x => x + 1)}>Tekrar dene</button>}
            <Alan ad="Telefon Numarası" name="telefon" type="tel" maxLength={32} />
            <Alan ad="Doğum Tarihi" name="dogum" type="date" max={new Date().toLocaleDateString('sv-SE')} />
          </div>
        </Kart>
        <Kart id="sirket" baslik="3. Şirket ve Görev Bilgileri">
          <div className="ekleme-alanlar">
            <Alan ad="Şirket Adı" readOnly value={sirket.ad} />
            <Alan ad="Kullanıcı Numarası" readOnly placeholder="Kayıt sırasında otomatik atanır" />
            <Alan ad="Departman" list="departmanlar" maxLength={100} value={departman} onChange={e => departmanSec(e.target.value)} />
            <datalist id="departmanlar">{form.secenekler.departmanlar.map(x => <option key={x} value={x} />)}</datalist>
            <Alan ad="Görev / Unvan" list="unvanlar" maxLength={100} value={unvan} onChange={e => unvanSec(e.target.value)} />
            <datalist id="unvanlar">{form.secenekler.unvanlar.map(x => <option key={x} value={x} />)}</datalist>
            <Alan ad="Çalışma Bölgesi" name="bolge" maxLength={100} />
            <Alan ad="İşe Başlama Tarihi" name="baslangic" type="date" />
          </div>
        </Kart>
        <Kart id="roller" baslik="4. Kullanıcı Rolü Seçimi *" ek="Birden fazla rol seçebilirsiniz.">
          <div className="ekleme-alanlar">
            {form.roller.map(id => [id, roller[id]]).map(([id, isim]) => <label className="yk-rol" key={id}>
              <span aria-hidden="true">{{ SIRKET_ADMIN: '♙', TEKNISYEN: '⚒', DENETCI: '◇' }[id]}</span>
              <div><strong>{isim}</strong><small>{aciklama[id]}</small></div>
              <input type="checkbox" checked={rol.includes(id)} onChange={e =>
                rolSec(e.target.checked ? [...rol, id] : rol.filter(r => r !== id))} />
            </label>)}
          </div>
        </Kart>
        {teknik && <Kart id="teknik" baslik="5. Teknik Personel Bilgileri" ek="Teknisyen">
          <div className="ekleme-alanlar">
            <fieldset className="ekleme-tam yk-uzman"><legend>Uzmanlık Alanları</legend>
              {form.uzmanliklar.map(x =>
                <label key={x}><input type="checkbox" checked={personel.uzmanliklar.includes(x)} onChange={e =>
                  personelSec({ ...personel, uzmanliklar: e.target.checked
                    ? [...personel.uzmanliklar, x] : personel.uzmanliklar.filter(ad => ad !== x) })} /> {x}</label>)}
            </fieldset>
            <Alan ad="Deneyim (yıl)" type="number" min="0" {...teknikAlan('deneyim')} />
            <Alan ad="Mesleki Yeterlilik" maxLength={160} {...teknikAlan('yeterlilik')} />
            <Alan ad="Sertifika Numarası" maxLength={100} {...teknikAlan('sertifikaNo')} />
            <Alan ad="Sertifika Geçerlilik Tarihi" type="date" {...teknikAlan('gecerlilik')} />
            <YeterlilikBelgeleri belgeler={belgeler} bekle={bekle} degistir={yeni => {
              degisiklik.current = true
              belgeSec(yeni)
            }} />
          </div>
        </Kart>}
        <Kart id="yetki" baslik="6. Erişim Yetkileri" ek="Role göre otomatik">
          <Yetkiler yetkiler={form.yetkiler} rol={rol} />
        </Kart>
        <Kart id="guvenlik" baslik="7. Hesap ve Güvenlik Ayarları" ek={<button type="button" onClick={() => {
          const yeni = parolaUret()
          parolaSec(yeni)
          tekrarSec(yeni)
          degisiklik.current = true
        }}>⚿ Güvenli parola üret</button>}>
          <div className="ekleme-alanlar">
            <Alan ad="Geçici Parola" required autoComplete="new-password" type={goster ? 'text' : 'password'}
              value={parola} onChange={e => parolaSec(e.target.value)} />
            <Alan ad="Geçici Parola Tekrarı" required autoComplete="new-password" type={goster ? 'text' : 'password'}
              value={tekrar} onChange={e => tekrarSec(e.target.value)} aria-invalid={!!tekrar && !ayni} />
          </div>
          {tekrar && !ayni && <em role="alert">Parolalar eşleşmiyor.</em>}
          {parola && !parolaUygun && <em role="alert">En az 12 karakter, en fazla 72 bayt kullanın.</em>}
          <label className="yk-goster"><input type="checkbox" checked={goster} onChange={e => gosterSec(e.target.checked)} /> Parolaları göster</label>
          <div className="yk-guc">Parola önerileri · {puan}/4
            <progress aria-label="Karşılanan parola önerileri" value={puan} max="4" />
            <Kontroller liste={uygunluk} />
          </div>
          <Anahtar ad="İlk girişte parola değişikliği zorunlu" checked={zorunlu} onChange={e => zorunluSec(e.target.checked)} />
          <Anahtar ad="Hesap aktif" checked={aktif} onChange={e => aktifSec(e.target.checked)} />
        </Kart>
        <Kart id="bildirim" baslik="8. Bildirim Tercihleri">
          {bildirimler.map(([id, ad, sabit]) => <Anahtar key={id} ad={ad + (sabit ? ' (zorunlu)' : '')}
            checked={bildirim[id]} disabled={sabit} onChange={e => bildirimSec({ ...bildirim, [id]: e.target.checked })} />)}
        </Kart>
        <Kart id="aciklama" baslik="9. Açıklamalar" ek={not.length + ' / 500'}>
          <div className="ekleme-alan"><textarea aria-label="Açıklamalar" rows={4} maxLength={500} value={not}
            placeholder="Kullanıcı hakkında ek bilgi girin" onChange={e => notSec(e.target.value)} /></div>
        </Kart>
      </fieldset>
      <aside className="ekleme-sutun">
        <Kart id="onizleme" baslik="Kullanıcı Ön İzlemesi">
          <div className="yk-kisi">{avatar}<div><strong>{isim || 'Ad Soyad'}</strong><small>{unvan}</small><small>{eposta}</small></div></div>
          <Ozet satirlar={[[ 'Şirket', sirket.ad ], ['Departman', onizleme.veri?.departman],
            ...(teknik ? [['Uzmanlık', onizleme.veri?.teknik?.uzmanliklar.join(', ')]] : []),
            ...(teknik ? [['Yeterlilik belgesi', String(belgeler.length)]] : []),
            ['Bildirimler', Object.values(bildirim).filter(Boolean).length + ' / ' + bildirimler.length],
            ['Açıklama', not.trim() ? 'Eklendi' : 'Yok'], ['Hesap durumu', aktif ? 'Aktif' : 'Pasif']]} />
        </Kart>
        <Kart id="firma" baslik="Şirket Bilgileri">
          <Ozet satirlar={[['Şirket adı', sirket.ad], ['Şirket kimliği', sirket.id]]} />
          <small>Oturumdaki şirket değiştirilemez.</small>
        </Kart>
        <Kart id="rol-ozet" baslik="Rol ve Yetki Özeti">
          {!rol.length && <small>Henüz rol seçilmedi.</small>}
          {rol.map(r => <p key={r}><strong>{roller[r]}</strong><small>{aciklama[r]}</small></p>)}
        </Kart>
        <Kart id="guvenlik-ozet" baslik="Hesap Güvenliği Özeti">
          <Ozet satirlar={[['Parola önerileri', puan + '/4'], ['Parola tekrarı', ayni ? 'Eşleşiyor' : 'Bekleniyor'],
            ['İlk girişte değişiklik', zorunlu ? 'Zorunlu' : 'İsteğe bağlı']]} />
        </Kart>
        <Kart id="kontrol" baslik="Kayıt Kontrolleri">
          <Kontroller liste={kontroller} />
        </Kart>
      </aside>
    </div>
    <footer className="panel-kutu ekleme-islemler">
      {kayitHatasi && <div role="alert">{kayitHatasi}</div>}
      <small>{hazir ? 'Seçili dosyalar kayıtla birlikte yüklenir.' : 'Kayıt kontrollerindeki eksikleri tamamlayın.'}</small>
      <div><button type="button" disabled={bekle} onClick={geri}>Vazgeç</button>
        <button type="submit" className="panel-ana-dugme" disabled={bekle || !hazir}>
          {bekle ? 'Kaydediliyor…' : '＋ Kullanıcı Ekle'}</button></div>
    </footer>
  </form>
}
