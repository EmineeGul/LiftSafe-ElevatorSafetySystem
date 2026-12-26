import DisaAktar from '../components/DisaAktar.jsx'
import { useEffect, useMemo, useRef, useState } from 'react'
import { useVeri } from '../hooks/useBakimListeleme.js'
import { kullaniciYonetimiServisi } from '../services/KullaniciYonetimiServisi.js'
import IstatistikKarti from '../components/dashboard/IstatistikKarti.jsx'
import Sayfalama from '../components/asansor/Sayfalama.jsx'
import '../styles/asansor-yonetimi.css'
import '../styles/kullanici-yonetimi.css'

import { roller } from '../utils/kullaniciAlanlari.js'
const kartlar = [
  ['toplam', 'Toplam Kullanıcı', 'Şirket hesabı', 'slate', '♙'],
  ['aktif', 'Aktif Kullanıcı', 'Hesabı aktif', 'yesil', '✓'],
  ['pasif', 'Pasif Kullanıcı', 'Erişimi durdurulmuş', 'slate', '⊘'],
  ['teknisyen', 'Teknisyen', 'Saha teknik ekibi', 'yesil', '⚒'],
  ['yonetici', 'Yönetici', 'Şirket yöneticisi', 'mavi', '♙'],
  ['girisKaydiYok', 'Giriş Kaydı Yok', 'Son giriş kaydedilmemiş', 'mor', '✉'],
]
const dagilim = [
  ['yonetici', 'SIRKET_ADMIN', '#11374d'], ['teknisyen', 'TEKNISYEN', '#00867e'], ['denetci', 'DENETCI', '#376bea'],
]
const gorevler = [
  ['gorevsiz', 'Açık görevi yok', { gorev: 'GOREVSIZ' }, '#08946c'],
  ['yalnizPlanli', 'Yalnızca planlı / bekleyen', { gorev: 'PLANLI' }, '#8495a6'],
  ['aktifGorevde', 'Aktif görevde', { devamEden: 'HERHANGI' }, '#00867e'],
  ['bakimda', 'Bakımda', { devamEden: 'BAKIM' }, '#735ba7'],
  ['arizada', 'Arıza müdahalesinde', { devamEden: 'ARIZA' }, '#df741a'],
  ['denetimde', 'Güvenlik denetiminde', { devamEden: 'DENETIM' }, '#376bea'],
]
const uyarilar = [
  ['girisKaydiYok', 'Giriş kaydı olmayanlar'],
  ['otuzGundurGirmeyen', 'En az 30 gündür giriş yapmayanlar'],
  ['degisimGerekli', 'Parola değişikliği gerekenler'],
]
const sekmeler = ['Tüm Kullanıcılar', 'Aktif Kullanıcılar', 'Pasif Kullanıcılar', 'Teknisyenler', 'Yöneticiler', 'Giriş Kaydı Olmayanlar']
const filtreler = {
  toplam: {}, aktif: { hesap: 'AKTIF' }, pasif: { hesap: 'PASIF' },
  ...Object.fromEntries(dagilim.map(([id, rol]) => [id, { rol }])),
  ...Object.fromEntries(uyarilar.map(([id]) => [id, { [id]: true }])),
  ...Object.fromEntries(gorevler.map(([id, , filtre]) => [id, { hesap: 'AKTIF', rol: 'TEKNISYEN', ...filtre }])),
}
const etiketler = Object.fromEntries([...kartlar, ...uyarilar, ...gorevler, ['denetci', 'Denetçiler']]
  .map(([id, ad]) => [id, ad]))
const sutunlar = ['Kullanıcı', 'Kullanıcı No', 'Rol', 'Departman / Ünvan', 'Telefon Numarası', 'Hesap', 'Aktif Görev', 'İşlemler']

function Durum({ sonuc }) {
  return sonuc.hata ? <div className="ky-durum" role="alert">{sonuc.hata}
    <button type="button" className="panel-kutu" onClick={sonuc.tekrar}>Tekrar dene</button>
  </div> : !sonuc.veri && <p className="ky-durum" role="status">Yükleniyor…</p>
}

function RolGrafigi({ veri, sec }) {
  const toplam = dagilim.reduce((n, [id]) => n + (veri?.[id] ?? 0), 0)
  let aci = 0
  const dilimler = dagilim.map(([id, , renk]) => {
    const bas = aci
    aci += toplam ? 360 * veri[id] / toplam : 0
    return renk + ' ' + bas + 'deg ' + aci + 'deg'
  })
  return <section className="panel-kutu ky-kutu">
    <h2>Kullanıcı Rollerine Göre Dağılım</h2>
    <p>Bir kullanıcı birden fazla role sahip olabilir. Yüzdeler rol atamalarına göredir.</p>
    <div className="ky-dagilim">
      <div className="ky-halka" aria-hidden="true" style={{ background: toplam ? 'conic-gradient(' + dilimler.join(',') + ')' : undefined }}>
        <div><strong>{veri?.toplam ?? '—'}</strong>Kullanıcı</div>
      </div>
      <ul>{dagilim.map(([id, rol, renk]) => <li key={id} style={{ '--rol': renk }}>
        <button type="button" disabled={!veri} onClick={() => sec(id)}>{roller[rol]}
          <span>{veri?.[id] ?? '—'} {toplam > 0 && '(' + (veri[id] / toplam).toLocaleString('tr-TR', { style: 'percent', maximumFractionDigits: 1 }) + ')'}</span>
        </button>
      </li>)}</ul>
    </div>
  </section>
}

function Ozetler({ veri, gorev, sec }) {
  const durum = gorev.veri?.[0]
  return <>
    <div className="ky-kartlar">
      {kartlar.map(([id, ad, aciklama, renk, simge]) => <div key={id}>
        <IstatistikKarti {...{ ad, aciklama, renk, simge }} adet={veri?.[id] ?? '—'} />
        <button type="button" disabled={!veri} aria-label={ad + ' listesini göster'} onClick={() => sec(id)} />
      </div>)}
    </div>
    <div className="ky-ozet">
      <RolGrafigi veri={veri} sec={sec} />
      <section className="panel-kutu ky-kutu">
        <h2>Teknik Personel Görev Durumu</h2>
        <p>Aktif teknisyenler · Aynı kişi birden fazla görev türünde yer alabilir.</p>
        <Durum sonuc={gorev} />
        {durum && gorevler.map(([id, ad, , renk]) =>
          <button className="ky-gorev" type="button" key={id} onClick={() => sec(id)}
            style={{ '--oran': (durum.aktifTeknisyen ? 100 * durum[id] / durum.aktifTeknisyen : 0) + '%', '--renk': renk }}>
            {ad}<span>{durum[id]} / {durum.aktifTeknisyen}</span>
          </button>)}
      </section>
    </div>
    <section className="panel-kutu ky-kutu ky-uyari">
      <h2>⚠ Dikkat Gerektiren Kullanıcı Hesapları</h2>
      <div>{uyarilar.map(([id, ad]) => <div key={id}>
        <span><strong>{veri?.[id] ?? '—'}</strong> {ad}</span>
        <button type="button" disabled={!veri} aria-label={ad + ' listesini göster'} onClick={() => sec(id)}>Görüntüle</button>
      </div>)}</div>
    </section>
  </>
}

const hesaplar = { AKTIF: 'Aktif', PASIF: 'Pasif' }
const durumlar = {
  GOREVSIZ: 'Açık görev yok', PLANLI: 'Planlı / bekleyen', BAKIM: 'Bakım', ARIZA: 'Arıza',
  DENETIM: 'Denetim', BIRDEN_FAZLA: 'Birden fazla görev',
}
const devam = { HERHANGI: 'Aktif görevde', BAKIM: 'Bakımda', ARIZA: 'Arıza müdahalesinde', DENETIM: 'Denetimde' }
const guvenlik = { true: 'Parola değişikliği gerekli', false: 'Parola değişikliği gerekmiyor' }

function Filtreler({ sirket, veri, sec, hedef, q, degistir, secenekler, arama, ara }) {
  const kaynak = secenekler.veri?.[0]
  const liste = degerler => Object.fromEntries((degerler ?? []).map(ad => [ad, ad]))
  const alanlar = [
    ['rol', 'Kullanıcı rolü', roller],
    ['departman', 'Departman', liste(kaynak?.departmanlar)],
    ['unvan', 'Unvan', liste(kaynak?.unvanlar)],
    ['hesap', 'Hesap durumu', hesaplar],
    ['gorev', 'Görev durumu', durumlar],
    ['devamEden', 'Devam eden iş', devam],
    ['degisimGerekli', 'Güvenlik', guvenlik],
  ]
  const giris = q.otuzGundurGirmeyen ? 'eski' : q.girisKaydiYok ? 'yok' : ''
  const aktif = kartlar.findIndex(([id]) => id !== 'toplam' &&
    Object.entries(filtreler[id]).every(([k, v]) => q[k] === v))
  return <>
    <div className="ky-sekmeler" ref={hedef} tabIndex={-1} role="group" aria-label="Kullanıcı grupları">
      {sekmeler.map((ad, i) => <button key={ad} type="button" onClick={() => sec(kartlar[i][0])}
        aria-pressed={i === Math.max(0, aktif)}>{ad} ({veri?.[kartlar[i][0]] ?? '—'})</button>)}
    </div>
    <section className="panel-kutu ky-kutu" aria-label="Kullanıcı filtreleri">
      <div className="ky-filtre">
        <input type="search" maxLength={200} value={arama} onChange={e => ara(e.target.value)}
          aria-label="Kullanıcı ara" placeholder="Ad, soyad, e-posta veya kullanıcı no" />
        {alanlar.map(([key, ad, degerler]) =>
          <select key={key} aria-label={ad} disabled={!Object.keys(degerler).length} value={q[key] ?? ''}
            onChange={e => degistir({ [key]: e.target.value,
              ...(key === 'gorev' && { devamEden: '' }), ...(key === 'devamEden' && { gorev: '' }) })}>
            <option value="">{ad}</option>
            {Object.entries(degerler).map(([kod, etiket]) => <option key={kod} value={kod}>{etiket}</option>)}
          </select>)}
        <select aria-label="Giriş kaydı" value={giris} onChange={e => degistir({
          girisKaydiYok: e.target.value === 'yok' || '', otuzGundurGirmeyen: e.target.value === 'eski' || '',
          sonGirisBaslangic: '', sonGirisBitis: '',
        })}>
          <option value="">Son giriş</option><option value="yok">Giriş kaydı yok</option>
          <option value="eski">En az 30 gündür giriş yok</option>
        </select>
        <label>Son giriş başlangıcı<input type="date" value={q.sonGirisBaslangic ?? ''} disabled={!!giris}
          max={q.sonGirisBitis} onChange={e => degistir({ sonGirisBaslangic: e.target.value })} /></label>
        <label>Son giriş bitişi<input type="date" value={q.sonGirisBitis ?? ''} disabled={!!giris}
          min={q.sonGirisBaslangic} onChange={e => degistir({ sonGirisBitis: e.target.value })} /></label>
      </div>
      {secenekler.hata && <Durum sonuc={secenekler} />}
      <div className="asansor-aktif-filtreler">
        <div>Aktif filtreler <span>Şirket · {sirket}</span>
          {alanlar.map(([key, ad, degerler]) => q[key] != null && <span key={key}>{ad} · {degerler[q[key]]}</span>)}
          {giris && <span>{etiketler[giris === 'eski' ? 'otuzGundurGirmeyen' : 'girisKaydiYok']}</span>}
          {q.sonGirisBaslangic && <span>Başlangıç · {q.sonGirisBaslangic}</span>}
          {q.sonGirisBitis && <span>Bitiş · {q.sonGirisBitis}</span>}
          {q.arama && <span>Arama · {q.arama}</span>}
        </div>
        <button type="button" disabled={!Object.keys(q).length && !arama} onClick={() => sec('toplam')}>Filtreleri Temizle</button>
      </div>
    </section>
  </>
}

function SatirIslemleri({ kisi, benimId, veri, bekle, degistir }) {
  const aktif = kisi.hesap === 'AKTIF'
  const yonetici = kisi.roller.includes('SIRKET_ADMIN')
  const engel = kisi.kullaniciId === benimId ? 'Kendi hesabınızın durumu değiştirilemez.'
    : !aktif && !kisi.roller.length ? 'Bu hesaba rol atanmamış.'
    : aktif && yonetici && !veri ? 'Yönetici sayısı doğrulanamadı.'
    : aktif && yonetici && veri.aktifYonetici <= 1 ? 'Son aktif yönetici pasifleştirilemez.'
    : aktif && kisi.gorev.acik > 0 ? 'Önce açık görevleri tamamlayın veya devredin.' : ''
  return <details className="ky-satir">
    <summary>İşlemler</summary>
    <small>Son giriş · {kisi.guvenlik.sonGiris ? new Date(kisi.guvenlik.sonGiris).toLocaleString('tr-TR',
      { timeZone: 'Europe/Istanbul' }) : 'Kayıt yok'}</small>
    <small>{guvenlik[kisi.guvenlik.degisimGerekli]}</small>
    <small>Açık iş · {kisi.gorev.acik}</small>
    <button type="button" disabled={bekle || !!engel}
      onClick={() => degistir(kisi)}>{aktif ? 'Pasifleştir' : 'Etkinleştir'}</button>
    {engel && <small>{engel}</small>}
    {['Detay', 'Düzenle', 'Rol ve Yetkiler'].map(ad => <button key={ad} type="button" disabled>{ad}</button>)}
  </details>
}

function Kayitlar({ sonuc, liste, benimId, veri, bekle, hesapDegistir, sayfaSec, boyutSec }) {
  return <section className="panel-kutu panel-tablo asansor-kayitlar">
    <div className="panel-bolum-baslik">
      <h2>Kullanıcı Kayıtları</h2>
      <small aria-live="polite">{liste?.toplam ?? '—'} kayıt</small>
    </div>
    <Durum sonuc={sonuc} />
    <div className="tablo-kaydir" role="region" aria-label="Kullanıcı kayıtları" tabIndex="0">
      <table>
        <thead><tr>{sutunlar.map(ad => <th key={ad} scope="col">{ad}</th>)}</tr></thead>
        <tbody>
        {liste && !liste.kayitlar.length && <tr><td colSpan={sutunlar.length}>Bu filtreye uygun kullanıcı bulunamadı.</td></tr>}
        {liste?.kayitlar.map(kullanici => <tr key={kullanici.kullaniciId}>
          <th scope="row"><div className="ky-hesap">
            <span className="panel-avatar" aria-hidden="true">{[kullanici.ad, kullanici.soyad].map(ad => ad[0]).join('').toLocaleUpperCase('tr-TR')}</span>
            <div>{kullanici.ad} {kullanici.soyad} {kullanici.kullaniciId === benimId && <span className="panel-rozet renk-yesil">Siz</span>}<small>{kullanici.eposta}</small></div>
          </div></th>
          <td>{kullanici.kullaniciId}</td>
          <td>{kullanici.roller.filter(kod => roller[kod]).map(kod =>
            <span className="panel-rozet renk-mavi" key={kod}>{roller[kod]}</span>)}</td>
          <td>{[kullanici.departman, kullanici.unvan].filter(Boolean).join(' / ') || '—'}</td><td>{kullanici.telefon || '—'}</td>
          <td>{hesaplar[kullanici.hesap]}</td>
          <td>{kullanici.gorev.devamEdenBakim + kullanici.gorev.devamEdenAriza + kullanici.gorev.devamEdenDenetim}<small>{durumlar[kullanici.gorev.durum]}</small></td>
          <td><SatirIslemleri kisi={kullanici} {...{ benimId, veri, bekle }} degistir={hesapDegistir} /></td>
        </tr>)}</tbody>
      </table>
    </div>
    {liste && <Sayfalama kayitAdi="Kullanıcı" {...liste} baslangic={(liste.sayfa - 1) * liste.sayfaBoyutu} sayfaDegistir={sayfaSec} boyutDegistir={boyutSec} />}
  </section>
}

export default function KullaniciYonetimiSayfasi({ kullanici, adSoyad, token, cikisYap, yeniAc, sonucKayit }) {
  const api = useMemo(() => kullaniciYonetimiServisi(token, cikisYap), [token, cikisYap])
  const istatistik = useVeri(api, '/istatistikler')
  const gorev = useVeri(api, '/gorev-durumu')
  const veri = istatistik.veri?.[0]
  const secenekler = useVeri(api, '/filtre-secenekleri')
  const [q, sorguSec] = useState({})
  const [arama, ara] = useState('')
  const [sayfa, sayfaSec] = useState(1)
  const [boyut, boyutSec] = useState(10)
  const [mesaj, bildir] = useState(null)
  const [bekle, beklet] = useState(false)
  const hedef = useRef(null)
  const yazma = useRef(null)
  const yollar = '?' + new URLSearchParams({ ...q, sayfa, boyut })
  const sonuc = useVeri(api, yollar)
  const liste = sonuc.veri?.[0]
  const sonSayfa = liste?.sayfaSayisi

  useEffect(() => {
    if (sonSayfa != null && sayfa > Math.max(1, sonSayfa)) sayfaSec(Math.max(1, sonSayfa))
  }, [sonSayfa, sayfa])

  useEffect(() => () => yazma.current?.abort(), [])
  useEffect(() => {
    if (arama.trim() === (q.arama ?? '')) return
    const zaman = setTimeout(() => degistir({ arama: arama.trim() }), 300)
    return () => clearTimeout(zaman)
  }, [arama, q.arama])

  function degistir(alanlar) {
    sayfaSec(1)
    sorguSec(eski => Object.fromEntries(Object.entries({ ...eski, ...alanlar }).filter(([, v]) => v !== '')))
  }

  function sec(id) {
    ara('')
    sayfaSec(1)
    sorguSec(filtreler[id])
    hedef.current.focus({ preventScroll: true })
    hedef.current.scrollIntoView({ behavior: matchMedia('(prefers-reduced-motion: reduce)').matches ? 'instant' : 'smooth' })
  }

  async function hesapDegistir(kisi) {
    const aktif = kisi.hesap === 'AKTIF'
    const ad = kisi.ad + ' ' + kisi.soyad
    if (yazma.current || !window.confirm(ad + ' hesabı ' + (aktif ? 'pasifleştirilsin mi?' : 'etkinleştirilsin mi?'))) return
    const kontrol = new AbortController()
    yazma.current = kontrol
    beklet(true)
    bildir(null)
    try {
      await api('/' + kisi.kullaniciId + '/hesap', kontrol.signal, aktif ? 'PASIF' : 'AKTIF')
      bildir({ metin: ad + ' hesabı ' + (aktif ? 'pasifleştirildi.' : 'etkinleştirildi.') })
    } catch (e) {
      bildir({ hata: true, metin: e instanceof TypeError || e.name === 'TimeoutError'
        ? 'İşlem sonucu doğrulanamadı. Hesap durumunu kontrol edin.' : e.message })
    } finally {
      yazma.current = null
      if (!kontrol.signal.aborted) {
        beklet(false)
        sonuc.tekrar()
        istatistik.tekrar()
        gorev.tekrar()
      }
    }
  }
  return <div className="dashboard ky">
    {sonucKayit && <p className="panel-kutu ky-kutu" role="status">
      Kullanıcı #{sonucKayit.kullaniciNo} oluşturuldu · {sonucKayit.eposta}</p>}
    <div className="dashboard-ust">
      <div><h1>Kullanıcı Yönetimi</h1><p>Şirketinizin kullanıcıları, teknik personeli ve erişim yetkileri</p></div>
      <div className="ky-islemler">
        <DisaAktar api={api} model={{ yollar, liste: bekle || arama.trim() !== (q.arama ?? '') ? null : liste }} dosyaAdi="kullanicilar" />
        <button type="button" className="panel-kutu" disabled>Rol ve Yetkiler</button>
        <button type="button" className="panel-ana-dugme" onClick={yeniAc}>＋ Yeni Kullanıcı Ekle</button>
      </div>
    </div>
    <section className="panel-kutu ky-kutu ky-kapsam">
      <div><strong>Şirket · {kullanici.sirket.ad}</strong><span>Yönetici · {adSoyad}</span>
        <span className="panel-rozet">{roller.SIRKET_ADMIN}</span></div>
      <p>Yalnızca şirketinize bağlı kullanıcıları görüntüleyebilirsiniz.</p>
    </section>
    <Durum sonuc={istatistik} />
    <Ozetler {...{ veri, gorev, sec }} />
    <Filtreler sirket={kullanici.sirket.ad} {...{ veri, sec, hedef, q, degistir, secenekler, arama, ara }} />
    {mesaj && <div className="panel-kutu ky-durum" role={mesaj.hata ? 'alert' : 'status'}>{mesaj.metin}</div>}
    <Kayitlar benimId={kullanici.kullaniciId} {...{ sonuc, liste, veri, bekle, hesapDegistir, sayfaSec }}
      boyutSec={n => { boyutSec(n); sayfaSec(1) }} />
  </div>
}
