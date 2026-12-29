import IslemGecmisi from '../pages/IslemGecmisi.jsx'
import SistemAyarlari from '../components/SistemAyarlari.jsx'
import SistemIzleme from '../components/SistemIzleme.jsx'
import FinansIcerigi from '../components/FinansIcerigi.jsx'
import AbonelikYonetimi from '../pages/AbonelikYonetimi.jsx'
import SirketDetayi from '../pages/SirketDetayi.jsx'
import { useCallback, useEffect, useRef, useState } from 'react'
import logo from '../assets/images/LiftSafe logo.png'
import { apiAdresi } from '../services/KimlikDogrulamaServisi.js'
import PlatformGenelBakis from '../pages/PlatformGenelBakis.jsx'
import SirketYonetimi from '../pages/SirketYonetimi.jsx'
import YeniSirket from '../pages/YeniSirket.jsx'
import PlatformKullanicilari, { kullaniciYolu, kullaniciRotasi } from '../pages/PlatformKullanicilari.jsx'
import { usePlatformSirketleri } from '../hooks/usePlatformSirketleri.js'
import '../styles/super-admin.css'

const menu = [
  ['Platform Genel Bakış', 'M3 3h7v7H3z M14 3h7v7h-7z M3 14h7v7H3z M14 14h7v7h-7z'],
  ['Şirket Yönetimi', 'M4 21V3h11v18M15 9h5v12M2 21h20M8 7h3m-3 4h3m-3 4h3'],
  ['Abonelik Yönetimi', 'M2 5h20v14H2z M2 10h20M6 15h3'],
  ['Finans Yönetimi', 'M3 20h18M5 16v-5m6 5V4m6 12V8'],
  ['Kullanıcı Yönetimi', 'M15 8a4 4 0 1 1-8 0 4 4 0 1 1 8 0M3 21a8 7 0 0 1 16 0'],
  ['Sistem Sağlığı', 'M2 12h5l3-8 4 16 3-8h5'],
  ['İşlem Geçmişi', 'M3 12a9 9 0 1 0 2-6L3 8m0-5v5h5m4-1v6l4 2'],
  ['Sistem Ayarları', 'M4 6h6m4 0h6M4 12h10m4 0h2M4 18h2m4 0h10M10 4v4m6 2v4M8 16v4']
]

const yollar = ['#/super-admin', '#/super-admin/sirketler', '#/super-admin/abonelikler', '#/super-admin/finans', kullaniciYolu, '#/super-admin/sistem-izleme', '#/super-admin/islem-gecmisi', '#/super-admin/sistem-ayarlari']
const aktifSayfa = () => kullaniciRotasi.test(window.location.hash) ? window.location.hash : window.location.hash.match(/^#\/super-admin\/sirketler\/(LS-\d+)$/)?.[1] ??
  (window.location.hash === yollar[1] + '/yeni' ? 'yeni' : Math.max(0, yollar.indexOf(window.location.hash)))

function Navigasyon({ kapat, cikisYap, harfler, sayfa }) {
  return <>
    <div className="sa-logo"><img src={logo} alt="LiftSafe" /></div>
    <small>SUPER ADMIN</small>
    <nav aria-label="Platform yönetimi">
      {menu.map(([ad, yol], i) => <button key={ad} disabled={!yollar[i]}
        aria-current={i === sayfa ? 'page' : undefined} onClick={() => { kapat(); window.location.hash = yollar[i]; window.scrollTo(0, 0) }}>
        <svg viewBox="0 0 24 24" aria-hidden="true"><path d={yol} /></svg>{ad}
      </button>)}
    </nav>
    <div className="sa-hesap"><b>{harfler}</b>Super Admin</div>
    <button onClick={cikisYap}>↪　Çıkış yap</button>
  </>
}

export default function SuperAdminLayout({ kullanici, token, cikisYap, elleCikis=cikisYap }) {
  const kirli=useRef(false)
  const ayril=() => !kirli.current || window.confirm('Kaydedilmemiş değişiklikler kaybolacak. Ayrılmak istiyor musunuz?')
  const cik=() => { if (ayril()) elleCikis() }
  const [rota, sayfaSec] = useState(aktifSayfa)
  const yeni = rota === 'yeni'
  const hesap = typeof rota === 'string' && kullaniciRotasi.test(rota)
  const detay = typeof rota === 'string' && !yeni && !hesap
  const sayfa = hesap ? 4 : yeni || detay ? 1 : rota
  const platform = usePlatformSirketleri(token, cikisYap, !detay && sayfa !== 2 && ![5, 6, 7].includes(sayfa))
  useEffect(() => {
    const degistir = olay => {
      if (!ayril()) window.history.replaceState(null,'',olay.oldURL)
      else sayfaSec(aktifSayfa())
    }
    window.addEventListener('hashchange', degistir)
    return () => window.removeEventListener('hashchange', degistir)
  }, [])
  const mobil = useRef(null)
  const istek = useRef(null)
  const [bekle, beklet] = useState(false)
  const [kayitlar, kaydet] = useState(() => [{ zaman: new Date(), mesaj: 'Platform oturumu açıldı' }])
  const kontrol = useCallback(async () => {
    if (istek.current) return
    const denetleyici = new AbortController()
    istek.current = denetleyici
    beklet(true)
    const baslangic = performance.now()
    let sonuc
    try {
      const yanit = await fetch(apiAdresi + '/api/auth/oturum', {
        headers: { Authorization: 'Bearer ' + token }, cache: 'no-store',
        signal: AbortSignal.any([denetleyici.signal, AbortSignal.timeout(10000)])
      })
      if (yanit.status === 401 || yanit.status === 403) return cikisYap()
      if (!yanit.ok) throw new Error()
      const veri = await yanit.json()
      if (veri.kullaniciId !== kullanici.kullaniciId || !veri.roller?.includes('SUPER_ADMIN')) return cikisYap()
      sonuc = { ms: Math.round(performance.now() - baslangic), mesaj: 'Oturum doğrulandı' }
    } catch {
      sonuc = { hata: true, mesaj: 'Oturum servisi doğrulanamadı' }
    } finally {
      if (!denetleyici.signal.aborted) {
        istek.current = null
        beklet(false)
        if (sonuc) kaydet(eski => [{ ...sonuc, zaman: new Date() }, ...eski].slice(0, 10))
      }
    }
  }, [token, kullanici.kullaniciId, cikisYap])

  useEffect(() => {
    kontrol()
    return () => { istek.current?.abort(); istek.current = null }
  }, [kontrol])

  const isim = kullanici.ad + ' ' + kullanici.soyad
  const harfler = (kullanici.ad[0] + kullanici.soyad[0]).toLocaleUpperCase('tr')
  const nav = <Navigasyon sayfa={sayfa} harfler={harfler} cikisYap={cik} kapat={() => mobil.current.close()} />
  return <div className="sa">
    <aside className="sa-nav">{nav}</aside>
    <dialog ref={mobil} aria-label="Super Admin menüsü">
      <div className="sa-nav"><button className="sa-kapat" aria-label="Menüyü kapat" onClick={() => mobil.current.close()}>×</button>{nav}</div>
    </dialog>
    <div className="sa-govde">
      <header className="sa-ust">
        <button className="sa-menu" aria-label="Menüyü aç" onClick={() => mobil.current.showModal()}>☰</button>
        <span>Super Admin　 /　 <strong>{sayfa === 2 ? 'Abonelik ve Paket Yönetimi' : menu[sayfa][0]}{yeni && ' / Yeni Şirket'}{detay && ' / ' + rota}</strong></span>
        <button className="sa-zil" aria-label="Uyarılara git" onClick={() => document.getElementById('sa-uyari')?.focus()}>
          <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 10a7 7 0 0 1 14 0v5l2 3H3l2-3zM10 21h4" /></svg>
        </button>
        <div className="sa-hesap"><b>{harfler}</b><div><strong id="oturum-kullanici">{isim}</strong><small>Super Admin</small></div></div>
        <button id="oturum-cikis" onClick={cik}>Çıkış yap</button>
      </header>
      {!detay && sayfa !== 2 && ![5, 6, 7].includes(sayfa) && platform.hata && <div role="alert" className="sa-durum">{platform.hata}
        <button onClick={platform.yenile}>Tekrar dene</button></div>}
      {detay ? <SirketDetayi key={rota} kod={rota} istek={platform.istek} kendi={rota==='LS-'+kullanici.sirket?.id} /> : yeni ? <YeniSirket istek={platform.istek} yenile={platform.yenile} /> : sayfa === 1 ? <SirketYonetimi {...platform.veri} istek={platform.istek} surum={platform.surum}
        kendiSirket={kullanici.sirket && 'LS-' + kullanici.sirket.id} yenile={platform.yenile} yukleniyor={platform.yukleniyor} />
        : hesap ? <PlatformKullanicilari key={rota} {...{ rota, kullanici, platform, token, cikisYap, kirli }} />
        : sayfa === 7 ? <SistemAyarlari kirli={kirli} logo={logo} token={token} cikisYap={cikisYap} />
        : sayfa === 6 ? <IslemGecmisi token={token} cikisYap={cikisYap} />
        : sayfa === 5 ? <SistemIzleme {...{ token, cikisYap, kayitlar }} />
        : sayfa === 3 ? <FinansIcerigi {...platform} kendi={'LS-'+kullanici.sirket?.id} />
        : sayfa === 2 ? <AbonelikYonetimi {...platform} /> : <PlatformGenelBakis {...{ kontrol, bekle, kayitlar }} platform={platform.veri} />}
    </div>
  </div>
}
