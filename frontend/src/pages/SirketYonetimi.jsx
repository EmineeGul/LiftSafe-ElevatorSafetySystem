import { useEffect, useMemo, useRef, useState } from 'react'
import SirketDurumOnayi from '../components/SirketDurumOnayi.jsx'
import { Buyume, Dagilim } from '../components/PlatformGrafikleri.jsx'
import { sirketOzeti } from '../hooks/usePlatformSirketleri.js'
import '../styles/sirket-yonetimi.css'

const durumlar = ['Aktif', 'Deneme', 'Askıya alındı', 'Pasif']
const basliklar = [
  ['ad', 'Şirket adı'], ['kod', 'Şirket kodu'], ['sehir', 'İl'], ['kayit', 'Kayıt tarihi'], ['yonetici', 'Şirket yöneticisi'],
  ['paket', 'Abonelik paketi'], ['kullanici', 'Kullanıcı kotası'], ['asansor', 'Asansör kotası'],
  ['bitis', 'Abonelik bitişi'], ['abonelik', 'Abonelik durumu'], ['odeme', 'Ödeme durumu'], ['durum', 'Şirket durumu']
]
const filtreler = [['sehir', 'İl'], ['paket', 'Paket'], ['abonelik', 'Abonelik'], ['odeme', 'Ödeme'], ['kota', 'Kota']]
const sayi = new Intl.NumberFormat('tr-TR')
const yaz = n => Number.isFinite(n) ? sayi.format(n) : '—'
const oran = kota => kota?.limit > 0 && Number.isFinite(kota.kullanim) ? kota.kullanim * 100 / kota.limit : null
const renk = n => n >= 100 ? 'kirmizi' : n >= 90 ? 'turuncu' : n >= 80 ? 'sari' : 'yesil'
const kotaEtiketi = { yesil: '%80 altı', sari: '%80–89', turuncu: '%90–99', kirmizi: '%100 ve üzeri' }
const karsilastir = new Intl.Collator('tr', { numeric: true, sensitivity: 'base' })
const tarih = s => s ? s.split('-').reverse().join('.') : '—'

function Kota({ veri }) {
  const n = oran(veri)
  if (n == null) return <span title="Kota limiti tanımlanmamış">{yaz(veri?.kullanim)} / —</span>
  return <div className="sy-kota" data-renk={renk(n)}>
    {yaz(veri.kullanim)} / {yaz(veri.limit)} <span>%{Math.floor(n)}</span>
    <div><i style={{ width: Math.min(100, Math.max(0, n)) + '%' }} /></div>
  </div>
}

function Etiket({ deger }) {
  if (!deger) return '—'
  const ton = { Aktif:'yesil', Ödendi:'yesil', Bekliyor:'sari', Gecikti:'kirmizi', 'Askıya alındı':'kirmizi',
    Deneme:'mavi', Pasif:'gri', 'Süresi doldu':'turuncu' }[deger]
  return <span className="sy-etiket" data-renk={ton}>{deger}</span>
}

const islemler = [['Aktif','Aktifleştir'], ['Pasif','Pasifleştir'], ['Askıya alındı','Askıya al']]

function SirketSatiri({ s, sutunlar, sec, kendiSirket }) {
  const kapali = s.surum == null || s.kod === kendiSirket
  function hucre(k) {
    if (k === 'ad') return <th key={k} scope="row"><div className="sy-ad">
      <b>{s.ad.slice(0,2).toLocaleUpperCase('tr')}</b><div>{s.ad}</div></div></th>
    if (['kullanici','asansor'].includes(k)) return <td key={k}><Kota veri={s[k]} /></td>
    if (['kayit','bitis'].includes(k)) return <td key={k}>{tarih(s[k])}</td>
    if (['paket','abonelik','odeme','durum'].includes(k)) return <td key={k}><Etiket deger={s[k]} /></td>
    return <td key={k}>{s[k] ?? '—'}</td>
  }
  return <tr>
    {sutunlar.map(hucre)}
    <td><details><summary aria-label={s.ad + ' işlemleri'}>•••</summary>
      <div>
        {islemler.filter(([yeni]) => yeni !== s.durum && !(s.durum === 'Pasif' && yeni === 'Askıya alındı'))
          .map(([yeni,ad]) => <button key={yeni} disabled={kapali} onClick={e => {
            e.currentTarget.closest('details').open = false
            sec({ s, yeni })
          }}>{ad}</button>)}
        {kapali && <small>{s.surum == null ? 'Durum geçmişi altyapısı hazır değil.' : 'Kendi şirketiniz.'}</small>}
        {['Detay', 'Düzenle', 'Aboneliği yönet', 'Finans'].map(ad => <button key={ad} disabled>{ad}</button>)}
      </div>
    </details></td>
  </tr>
}

const tumu = basliklar.map(([k]) => k)
const etiket = Object.fromEntries(basliklar)

function Kayitlar({ sirketler, profilDestegi, istek, yenile, surum, kendiSirket, aktarRef, tercihDestegi, sutunTercihi }) {
  const [filtre, ayarla] = useState({})
  const [boyut, boyutSec] = useState(10)
  const [sayfa, git] = useState(1)
  const [[alan, yon], sirala] = useState(['ad', 1])
  const [sutunlar, duzenle] = useState(() => sutunTercihi?.includes('ad') ? sutunTercihi.filter(k => tumu.includes(k)) : tumu)
  const [kayit, kaydediliyor] = useState(false)
  const [sutunAcik, goster] = useState(false)
  const [secim, sec] = useState(null)
  const [mesaj, bildir] = useState('')
  const [aktariliyor, aktarim] = useState(false)
  const [sonuc, sonucuYaz] = useState(null)
  const [hata, hataYaz] = useState('')
  const [bekle, beklet] = useState(true)
  const degistir = yeni => { ayarla(yeni); git(1) }
  const liste = sirketler ?? []
  const sorgu = useMemo(() => ({ ...filtre, boyut, sayfa, alan, yon, sutunlar }),
    [filtre, boyut, sayfa, alan, yon, sutunlar])

  useEffect(() => {
    const iptal = new AbortController()
    beklet(true)
    hataYaz('')
    sonucuYaz(null)
    const zaman = setTimeout(async () => {
      try {
        const veri = await istek('/liste', sorgu, iptal.signal)
        if (!iptal.signal.aborted) {
          sonucuYaz(veri)
          if (veri.sayfa !== sayfa) git(veri.sayfa)
        }
      } catch (err) {
        if (!iptal.signal.aborted) hataYaz(err.message)
      } finally {
        if (!iptal.signal.aborted) beklet(false)
      }
    }, 220)
    return () => { clearTimeout(zaman); iptal.abort() }
  }, [sorgu, istek, surum, sayfa])

  async function aktar(bicim) {
    if (aktariliyor || !sonuc?.toplam) return
    aktarim(true)
    bildir('')
    try {
      const dosya = await istek('/aktar/' + bicim, sorgu)
      const a = document.createElement('a')
      a.href = URL.createObjectURL(dosya)
      a.download = 'sirketler.' + bicim
      a.click()
      setTimeout(() => URL.revokeObjectURL(a.href), 1000)
    } catch (err) {
      bildir(err.message)
    } finally {
      aktarim(false)
    }
  }

  function tasi(i, fark) {
    const yeni = [...sutunlar]
    yeni.splice(i+fark,0,...yeni.splice(i,1))
    duzenle(yeni)
  }

  async function tercihKaydet() {
    kaydediliyor(true)
    try {
      await istek('/sutunlar', sutunlar)
      bildir('Sütun tercihiniz kaydedildi.')
      goster(false)
      yenile()
    } catch (err) {
      bildir(err.message)
    } finally {
      kaydediliyor(false)
    }
  }

  const toplam = sonuc?.toplam ?? 0
  const son = Math.ceil(toplam / boyut)
  const ilk = (sayfa - 1) * boyut
  const basla = Math.max(1, Math.min(sayfa - 2, son - 4))
  return <section className="sy-liste">
    <div className="sy-sekmeler" role="group" aria-label="Şirket durumu">
      {['', ...durumlar.filter(d => profilDestegi || ['Aktif','Pasif'].includes(d))].map(d => <button key={d} aria-pressed={(filtre.durum ?? '') === d}
        onClick={() => degistir({ ...filtre, durum:d })}>
        {d || 'Tüm şirketler'} ({yaz(sirketler?.filter(s => !d || s.durum === d).length)})
      </button>)}
    </div>
    <div className="sy-filtre">
      <input type="search" maxLength={255} aria-label="Şirket ara" placeholder="Şirket adı, kodu veya yönetici ara" value={filtre.ara ?? ''}
        onChange={e => degistir({ ...filtre, ara:e.target.value })} />
      {filtreler.map(([k,ad]) => <select key={k} aria-label={ad} value={filtre[k] ?? ''}
        disabled={!liste.some(s => k === 'kota' ? s.kullanici.limit || s.asansor.limit : s[k])}
        onChange={e => degistir({ ...filtre, [k]:e.target.value })}>
        <option value="">{ad} · Tümü</option>
        {k === 'kota' ? Object.entries(kotaEtiketi).map(([v,t]) => <option key={v} value={v}>{t}</option>) :
          [...new Set(liste.map(s => s[k]).filter(Boolean))].sort(karsilastir.compare).map(v => <option key={v}>{v}</option>)}
      </select>)}
      <button onClick={() => degistir({})}>Filtreleri temizle</button>
    </div>
    <div className="sa-satir"><h2>Şirket Kayıtları <small>{yaz(sonuc?.toplam)} kayıt</small></h2>
      <div className="sa-islemler">
        <button aria-expanded={sutunAcik} onClick={() => goster(!sutunAcik)}>Sütunları düzenle</button>
        <details className="sy-aktar" ref={aktarRef}><summary>Dışa aktar</summary>
          <div>{[['xlsx','Excel'],['csv','CSV'],['pdf','PDF']].map(([k,ad]) =>
            <button key={k} disabled={!toplam || aktariliyor || bekle} onClick={() => aktar(k)}>{ad}</button>)}
            <small>{aktariliyor ? 'Hazırlanıyor…' : 'Tüm eşleşmeler · Görünen sütunlar'}</small>
          </div>
        </details>
      </div>
    </div>
    {sutunAcik && <div className="sy-sutun">
      {[...sutunlar, ...tumu.filter(k => !sutunlar.includes(k))].map((k,i) => {
        const acik = sutunlar.includes(k)
        return <div key={k}><label><input type="checkbox" checked={acik} disabled={k === 'ad'}
          onChange={() => {
            duzenle(acik ? sutunlar.filter(v => v !== k) : [...sutunlar,k])
            if (alan === k) sirala(['ad',1])
          }} /> {etiket[k]}</label>
          {acik && <>
            <button disabled={i === 0} aria-label={etiket[k]+' sola'} onClick={() => tasi(i,-1)}>←</button>
            <button disabled={i === sutunlar.length-1} aria-label={etiket[k]+' sağa'} onClick={() => tasi(i,1)}>→</button>
          </>}
        </div>
      })}
      <button onClick={() => duzenle(tumu)}>Varsayılana dön</button>
      <button disabled={!tercihDestegi || kayit} onClick={tercihKaydet}>
        {tercihDestegi ? 'Sütun tercihini kaydet' : 'Yalnızca bu görünümde'}
      </button>
    </div>}
    {mesaj && <p role="status">{mesaj}</p>}
    {secim && <SirketDurumOnayi secim={secim} istek={istek} kapat={() => sec(null)}
      tamam={metin => { sec(null); bildir(metin); yenile() }} />}
    <div className="sa-tablo" tabIndex={0} role="region" aria-label="Şirket kayıtları" aria-busy={bekle}>
      <table><thead><tr>{sutunlar.map(k => <th key={k} scope="col"
        aria-sort={alan !== k ? 'none' : yon === 1 ? 'ascending' : 'descending'}>
        <button disabled={!liste.some(s => s[k] != null)} onClick={() => { sirala([k, alan === k ? -yon : 1]); git(1) }}>
          {etiket[k]} {alan !== k ? '↕' : yon === 1 ? '↑' : '↓'}
        </button></th>)}<th>İşlemler</th></tr></thead>
        <tbody>{sonuc?.kayitlar.map(s => <SirketSatiri s={s} key={s.kod} sutunlar={sonuc.sutunlar}
          sec={sec} kendiSirket={kendiSirket} />)}</tbody>
      </table>
    </div>
    {!toplam && <p role="status">{bekle ? 'Yükleniyor…' : hata || 'Eşleşen şirket bulunamadı.'}</p>}
    <div className="sa-satir sy-alt">
      <span>{toplam ? (ilk+1)+'–'+Math.min(ilk+boyut, toplam)+' / '+toplam : '—'}</span>
      <label>Sayfa başına <select value={boyut} onChange={e => { boyutSec(Number(e.target.value)); git(1) }}>
        {[10,25,50,100].map(n => <option key={n}>{n}</option>)}</select></label>
      <nav aria-label="Şirket sayfaları"><button disabled={sayfa <= 1} onClick={() => git(sayfa-1)}>Önceki</button>
        {Array.from({length:Math.min(5, son)}, (_,i) => basla+i).map(n =>
          <button key={n} aria-current={n === sayfa ? 'page' : undefined} onClick={() => git(n)}>{n}</button>)}
        <button disabled={sayfa >= son} onClick={() => git(sayfa+1)}>Sonraki</button></nav>
    </div>
  </section>
}

export default function SirketYonetimi({ sirketler, aylar, sonAy, profilDestegi, yenile, yukleniyor, istek, surum, kendiSirket, tercihDestegi, sutunTercihi }) {
  const aktarRef = useRef(null)
  const ozet = sirketOzeti(sirketler)
  const say = fn => sirketler?.filter(fn).length
  const deneme = profilDestegi ? say(s => s.durum === 'Deneme') : null
  const askida = profilDestegi ? say(s => s.durum === 'Askıya alındı') : null
  const dolu = k => sirketler?.some(s => oran(s[k]) != null) ? say(s => oran(s[k]) >= 80) : null
  const kartlar = [
    ['Toplam şirket', ozet.toplam, '▥'], ['Aktif şirket', ozet.aktif, '✓'],
    ['Deneme sürecinde', deneme, '◷'], ['Askıya alınan', askida, 'Ⅱ'],
    ['Pasif şirket', say(s => s.durum === 'Pasif'), '○'],
    ['Bu ay eklenen', aylar?.[5][0], '＋']
  ]
  const uyarilar = [['Kullanıcı kotası ≥ %80',dolu('kullanici')],['Asansör kotası ≥ %80',dolu('asansor')],
    ['Ödemesi geciken',null],['Askıya alınan',askida],['Deneme sürecinde',deneme]]
  return <main className="sy">
    <div className="sa-satir"><div><small>PLATFORM YÖNETİMİ</small><h1>Şirket Yönetimi</h1>
      <p>Şirketler, abonelikler ve kapasite kullanımı</p></div>
      <div className="sa-islemler"><button disabled={yukleniyor} onClick={yenile}>↻　Verileri yenile</button><button disabled={!sirketler} onClick={() => {
          if (aktarRef.current) {
            aktarRef.current.open = true
            aktarRef.current.scrollIntoView({block:"center"})
            aktarRef.current.querySelector("summary").focus()
          }
        }}>↓　Dışa aktar</button>
        <button onClick={() => { window.location.hash = '#/super-admin/sirketler/yeni'; window.scrollTo(0, 0) }} className="sa-vurgu">＋ Yeni Şirket</button></div>
    </div>
    <div className="sa-kpi">{kartlar.map(([ad,n,ikon]) => <section key={ad}>
      <div className="sa-satir">{ad}<i aria-hidden="true">{ikon}</i></div>
      <strong>{yaz(n)}</strong><small>{n == null ? 'Veri yok' : 'Şirket'}</small>
    </section>)}</div>
    <div className="sa-iki"><Buyume aylar={aylar} sonAy={sonAy} /><Dagilim sirketler={sirketler} /></div>
    <section className="sy-ozet" aria-label="Kapasite özeti">
      {[['Toplam kullanıcı',ozet.kullanici],['Toplam asansör',ozet.asansor],
        ['Teknik personel',sirketler?.every(s => Number.isFinite(s.teknisyen)) ? sirketler.reduce((n,s) => n+s.teknisyen,0) : null],
        ...uyarilar.slice(0,2)].map(([ad,n]) => <div key={ad}>{ad}<strong>{yaz(n)}</strong></div>)}
    </section>
    <section id="sa-uyari" tabIndex={-1}><h2>Dikkat Gerektiren Şirket İşlemleri</h2>
      <small>Kota uyarıları yalnızca limiti tanımlı şirketleri içerir. Ödeme verisi mevcut değil.</small>
      <div className="sa-olcumler">{uyarilar.map(([ad,n]) => <div key={ad}>{ad}<b>{yaz(n)}</b></div>)}</div>
    </section>
    {sirketler ? <Kayitlar {...{sirketler, profilDestegi, istek, surum, yenile, kendiSirket, aktarRef, tercihDestegi, sutunTercihi}} />
      : yukleniyor && <p role="status">Şirketler yükleniyor…</p>}
  </main>
}
