import { useEffect, useMemo, useRef, useState } from 'react'
import AsansorDuzenlemeSayfasi from '../pages/AsansorDuzenlemeSayfasi.jsx'
import AsansorDetaySayfasi from '../pages/AsansorDetaySayfasi.jsx'
import Header from '../components/panel/Header.jsx'
import Sidebar from '../components/panel/Sidebar.jsx'
import BakimYonetimiSayfasi from '../pages/BakimYonetimiSayfasi.jsx'
import ArizaDuzenlemeSayfasi from '../pages/ArizaDuzenlemeSayfasi.jsx'
import ArizaMudahaleSayfasi from '../pages/ArizaMudahaleSayfasi.jsx'
import ArizaDetaySayfasi from '../pages/ArizaDetaySayfasi.jsx'
import YeniArizaSayfasi from '../pages/YeniArizaSayfasi.jsx'
import DenetimListesi from '../pages/DenetimListesi.jsx'
import ArizaYonetimiSayfasi from '../pages/ArizaYonetimiSayfasi.jsx'
import { useVeri } from '../hooks/useBakimListeleme.js'
import BakimDuzenlemeSayfasi from '../pages/BakimDuzenlemeSayfasi.jsx'
import BakimDetaySayfasi from '../pages/BakimDetaySayfasi.jsx'
import BakimGerceklestirmeSayfasi from '../pages/BakimGerceklestirmeSayfasi.jsx'
import YeniBakimPlanlamaSayfasi from '../pages/YeniBakimPlanlamaSayfasi.jsx'
import { bakimServisi } from '../services/BakimServisi.js'
import DashboardSayfasi from '../pages/DashboardSayfasi.jsx'
import AyarlarSayfasi from '../pages/AyarlarSayfasi.jsx'
import KullaniciYonetimiSayfasi from '../pages/KullaniciYonetimiSayfasi.jsx'
import KullaniciDetaySayfasi from '../pages/KullaniciDetaySayfasi.jsx'
import YeniKullaniciSayfasi from '../pages/YeniKullaniciSayfasi.jsx'
import { yeniKullaniciIslemi } from '../utils/kullaniciAlanlari.js'
import AsansorYonetimiSayfasi from '../pages/AsansorYonetimiSayfasi.jsx'
import YeniAsansorEkleSayfasi from '../pages/YeniAsansorEkleSayfasi.jsx'
import { asansorServisiOlustur } from '../services/AsansorServisi.js'
import { panelSayfalari, yeniAsansorIslemi } from '../routes/sirketAdminMenusu.js'
import '../styles/sirket-admin.css'

const anaSayfa = 'ana-sayfa'

function adresHedefi() {
  const ariza = /^#\/arizalar\/([1-9]\d*)(\/mudahale|\/rapor|\/duzenle)?$/.exec(window.location.hash)
  if (ariza) return { sayfa: 'ariza', arizaId: ariza[1], arizaDuzenle: ariza[2] === '/duzenle', mudahale: ariza[2] === '/mudahale', rapor: ariza[2] === '/rapor' }
  if (window.location.hash === '#/arizalar/yeni') return { sayfa: 'ariza', yeniAriza: true }
  if (window.location.hash === '#/denetimler/yeni') return { sayfa: 'denetim', yeniDenetim: true }
  if (window.location.hash === '#/denetimler') return { sayfa: 'denetim' }
  if (window.location.hash === '#/arizalar') return { sayfa: 'ariza' }
  if (window.location.hash === '#/bakimlar/yeni') return { sayfa: 'bakim', plan: true }
  if (window.location.hash === '#/bakimlar') return { sayfa: 'bakim' }
  const bakimDuzenle = /^#\/bakimlar\/([1-9]\d*)\/duzenle$/.exec(window.location.hash)
  if (bakimDuzenle) return { sayfa: 'bakim', bakimId: bakimDuzenle[1], bakimDuzenle: true }
  const gerceklestir = /^#\/bakimlar\/([1-9]\d*)\/gerceklestir$/.exec(window.location.hash)
  if (gerceklestir) return { sayfa: 'bakim', bakimId: gerceklestir[1], gerceklestir: true }
  const bakim = /^#\/bakimlar\/([^/]+)$/.exec(window.location.hash)
  if (bakim) return { sayfa: 'bakim', bakimId: bakim[1] }
  const eslesme = /^#\/asansorler\/([^/]+)(\/duzenle)?$/.exec(window.location.hash)
  return eslesme ? { sayfa: 'asansorler', detay: eslesme[1], duzenle: Boolean(eslesme[2]) } : { sayfa: anaSayfa }
}

// Panel gezinmesini ve mobil menünün açık/kapalı durumunu ortak yerleşim yönetir.
export default function SirketAdminLayout({ kullanici, token, cikisYap, elleCikis=cikisYap, profilGuncelle, acilis, boyut }) {
  const [hedef, hedefAyarla] = useState(() =>
    !window.location.hash && kullanici.roller.includes('SIRKET_ADMIN') && ['asansorler', 'ayarlar'].includes(acilis)
      ? { sayfa: acilis } : adresHedefi())
  useEffect(() => {
    function adresDegisti() {
      const yeni = adresHedefi()
      const yonetim = [yeni.sayfa, hedef.sayfa].some(id => id === 'bakim' || id === 'ariza' || id === 'denetim')
      if (!yeni.detay && !hedef.detay && !yonetim) return
      const adres = window.location.href
      // Geri/ileri hareketinde kullanıcı onay verene kadar form adresini koru.
      if (islemSuruyor.current || degisiklik.current) {
        history.replaceState(null, '', hedef.arizaDuzenle ? '#/arizalar/' + hedef.arizaId + '/duzenle'
          : hedef.mudahale ? '#/arizalar/' + hedef.arizaId + '/mudahale'
          : hedef.gerceklestir ? '#/bakimlar/' + hedef.bakimId + '/gerceklestir'
          : hedef.bakimDuzenle ? '#/bakimlar/' + hedef.bakimId + '/duzenle'
          : hedef.plan ? '#/bakimlar/yeni' : hedef.duzenle ? '#/asansorler/' + hedef.detay + '/duzenle' : window.location.pathname)
      }
      ayril(() => {
        history.replaceState(null, '', adres)
        hedefAyarla(yeni.detay || yonetim ? yeni : { sayfa: 'asansorler' })
      })
    }
    window.addEventListener('hashchange', adresDegisti)
    return () => window.removeEventListener('hashchange', adresDegisti)
  })
  const [menuAcik, menuAcikAyarla] = useState(false)
  const bakimApi = useMemo(() => bakimServisi(token), [token])
  const detayYolu = /^[1-9]\d*$/.test(hedef.bakimId) && '/' + hedef.bakimId
  const detay = useVeri(bakimApi, detayYolu && (hedef.gerceklestir ? detayYolu+'?gerceklestir=true' : detayYolu))
  const yonetici = kullanici.roller.includes('SIRKET_ADMIN')
  const gorevler = useVeri(bakimApi, !yonetici && !hedef.bakimId && '/gorevlerim')
  const atanmis = kullanici.roller.includes('TEKNISYEN') &&
    detay.veri?.[0]?.sorumluPersonelId === kullanici.kullaniciId
  const bakimNo = detay.veri?.[0]?.numara
  const api = useMemo(() => asansorServisiOlustur(token, cikisYap), [token, cikisYap])
  const [istatistikler, istatistikleriAyarla] = useState(null)
  const [istatistikHatasi, istatistikHatasiAyarla] = useState('')
  const [yenileme, yenilemeAyarla] = useState(0)
  const degisiklik = useRef(null)
  const islemSuruyor = useRef(false)
  const onayPenceresi = useRef(null)
  const bekleyenIslem = useRef(null)
  const [dosyaOnayi, dosyaOnayiAyarla] = useState(false)
  const kullaniciAdi = [kullanici.ad, kullanici.soyad].filter(Boolean).join(' ')
  const basHarfler = [kullanici.ad, kullanici.soyad].map((ad) => ad?.trim()[0]).join('').toLocaleUpperCase('tr-TR')
  const sayfaAdi = panelSayfalari.find(({ id }) => id === hedef.sayfa)?.ad

  const eklemeAcik = hedef.sayfa === 'asansorler' && hedef.islem === yeniAsansorIslemi
  const kullaniciEkle = hedef.sayfa === 'kullanicilar' && hedef.islem === yeniKullaniciIslemi

  useEffect(() => {
    if (!yonetici) return
    const denetleyici = new AbortController()
    api.istatistikler(denetleyici.signal).then((sonuc) => {
      if (!denetleyici.signal.aborted) istatistikleriAyarla(sonuc)
    }).catch((hata) => {
      if (!denetleyici.signal.aborted) istatistikHatasiAyarla(hata.message)
    })
    return () => denetleyici.abort()
  }, [api, hedef.sayfa, yenileme, yonetici])

  function istatistikleriYenile() {
    istatistikHatasiAyarla('')
    yenilemeAyarla((onceki) => onceki + 1)
  }

  function ayril(islem) {
    if (islemSuruyor.current) return
    if ((kullaniciEkle || hedef.sayfa === 'ayarlar' || hedef.gerceklestir || hedef.mudahale || hedef.arizaDuzenle) && degisiklik.current &&
        !window.confirm('Kaydedilmemiş değişiklikler silinecek. Ayrılmak istiyor musunuz?')) return
    if ((hedef.bakimDuzenle || hedef.plan || eklemeAcik || hedef.duzenle) && degisiklik.current) {
      bekleyenIslem.current = islem
      dosyaOnayiAyarla(degisiklik.current === 'dosyalar')
      onayPenceresi.current.showModal()
    } else {
      islem()
    }
  }

  function sayfaAc(sayfa, islem) {
    ayril(() => {
      if (sayfa === 'bakim') history.replaceState(null, '', '#/bakimlar')
      else if (sayfa === 'ariza') history.replaceState(null, '', '#/arizalar')
      else if (sayfa === 'denetim') history.replaceState(null, '', '#/denetimler')
      else if (hedef.sayfa === 'denetim' || hedef.detay || hedef.sayfa === 'bakim' || hedef.sayfa === 'ariza') history.replaceState(null, '', window.location.pathname)
      hedefAyarla({ sayfa, islem })
      menuAcikAyarla(false)
    })
  }

  function listeyeDon(yeniKod, mesaj) {
    hedefAyarla({ sayfa: 'asansorler', yeniKod, mesaj })
    menuAcikAyarla(false)
  }

  function detayaDon(mesaj) {
    history.replaceState(null, '', '#/asansorler/' + hedef.detay)
    hedefAyarla({ sayfa: 'asansorler', detay: hedef.detay, mesaj })
    if (mesaj) istatistikleriYenile()
    window.scrollTo(0, 0)
  }

  function panelIceriginiGoster() {
    if (hedef.gerceklestir) {
      if (detay.veri && (!atanmis || detay.veri[0].durum !== 'DEVAM_EDIYOR'))
        return <p role="alert">Bu bakım işlemine devam edemezsiniz. <a href="#/bakimlar">Bakıma dön</a></p>
      return <BakimGerceklestirmeSayfasi yenile={istatistikleriYenile} key={hedef.bakimId} id={hedef.bakimId} model={detay}
        bakimApi={bakimApi} degisiklik={degisiklik} islemSuruyor={islemSuruyor} api={yonetici ? api : null} />
    }
    if (hedef.bakimDuzenle) {
      const b = detay.veri?.[0]
      if (!yonetici || (b && (!['PLANLANDI','GECIKTI'].includes(b.durum) || b.baslama || b.baslamaIslemi)))
        return <p role="alert">Bu bakımı düzenleyemezsiniz. <a href="#/bakimlar">Bakıma dön</a></p>
      if (detay.hata) return <p role="alert">{detay.hata}</p>
      if (!detay.veri) return <p role="status">Bakım bilgileri yükleniyor…</p>
      if (!b) return <p role="alert">Bakım kaydı bulunamadı.</p>
      if (!b.baslik) return <p role="alert">Eski plan formatındaki başlıksız kayıtlar düzenlenemez.</p>
      return <BakimDuzenlemeSayfasi key={b.id + '-' + b.version} b={b} api={api} bakimApi={bakimApi} sirket={kullanici.sirket.ad}
        degisiklik={degisiklik} islemSuruyor={islemSuruyor} tamam={() => {
          history.replaceState(null, '', '#/bakimlar/' + b.id)
          hedefAyarla({ sayfa:'bakim', bakimId:String(b.id), guncellendi:true })
          detay.tekrar()
          istatistikleriYenile()
          window.scrollTo(0,0)
        }} />
    }
    if (hedef.bakimId) return <BakimDetaySayfasi key={hedef.bakimId}
      model={detayYolu ? detay : { hata:'Bakım kaydı bulunamadı.' }}
      yonetici={yonetici} atanmis={atanmis}
      bakimApi={bakimApi} asansorApi={yonetici ? api : null} geri={() => sayfaAc('bakim')} />
    if (!yonetici) return <section className="bm bg-ekran">
      <h1>Bakım Görevlerim</h1>
      {gorevler.hata ? <p role="alert">{gorevler.hata}</p>
        : !gorevler.veri ? <p>Görevler yükleniyor…</p>
        : !gorevler.veri[0].length ? <p>Atanmış açık bakım bulunmuyor.</p>
        : gorevler.veri[0].map(g => <a className="panel-kutu bg-kart" key={g.id} href={'#/bakimlar/' + g.id}>
          {g.numara} · {g.baslik} · {g.tarih}
        </a>)}
    </section>
    if (hedef.plan) return <YeniBakimPlanlamaSayfasi personel={hedef.personel} api={bakimApi} asansorApi={api}
      degisiklik={degisiklik} islemSuruyor={islemSuruyor} geri={() => sayfaAc('bakim')}
      tamam={id => {
        history.replaceState(null, '', '#/bakimlar/' + id)
        hedefAyarla({ sayfa: 'bakim', bakimId: String(id) })
        window.scrollTo(0, 0)
      }} />
    if (hedef.arizaDuzenle) return <ArizaDuzenlemeSayfasi key={hedef.arizaId} id={hedef.arizaId}
      token={token} bakimApi={bakimApi} degisiklik={degisiklik} islemSuruyor={islemSuruyor}
      tamam={guncelleme => {
        history.replaceState(null, '', '#/arizalar/' + hedef.arizaId)
        hedefAyarla({ sayfa:'ariza', arizaId:hedef.arizaId, guncelleme })
        window.scrollTo(0, 0)
      }} />
    if (hedef.mudahale) return <ArizaMudahaleSayfasi degisiklik={degisiklik} islemSuruyor={islemSuruyor} key={hedef.arizaId} id={hedef.arizaId} token={token} />
    if (hedef.arizaId) return <ArizaDetaySayfasi guncelleme={hedef.guncelleme} rapor={hedef.rapor} id={hedef.arizaId} token={token} />
    if (hedef.yeniAriza) return <YeniArizaSayfasi token={token} bakimApi={bakimApi} islemSuruyor={islemSuruyor}
      tamam={({ id, numara }) => {
        history.replaceState(null, '', '#/arizalar')
        hedefAyarla({ sayfa:'ariza', yeniArizaId:id, mesaj:numara + ' numaralı arıza kaydedildi.' })
        window.scrollTo(0, 0)
      }} />
    if (hedef.sayfa === 'denetim') return <DenetimListesi key={hedef.yeniDenetim ? 'plan' : 'liste'} bakimApi={bakimApi} asansorApi={api} planlama={hedef.yeniDenetim} yonetici={yonetici} token={token} cikisYap={cikisYap} sirket={kullanici.sirket.ad} />
    if (hedef.sayfa === 'ariza') return <ArizaYonetimiSayfasi yeniArizaId={hedef.yeniArizaId} mesaj={hedef.mesaj} token={token} sirket={kullanici.sirket.ad} />
    if (hedef.sayfa === 'bakim') return <BakimYonetimiSayfasi numara={hedef.numara} api={bakimApi} sirket={kullanici.sirket.ad} />
    if (hedef.sayfa === 'kullanicilar' && yonetici && kullanici.sirket?.id != null)
      return kullaniciEkle
        ? <YeniKullaniciSayfasi sirket={kullanici.sirket} token={token} cikisYap={cikisYap}
            degisiklik={degisiklik} islemSuruyor={islemSuruyor} geri={() => sayfaAc('kullanicilar')}
            tamam={sonuc => hedefAyarla({ sayfa: 'kullanicilar', sonuc })} />
        : hedef.kisi
          ? <KullaniciDetaySayfasi benimId={kullanici.kullaniciId} planla={personel => ayril(() => {
              history.replaceState(null,'','#/bakimlar/yeni')
              hedefAyarla({ sayfa:'bakim', plan:true, personel })
            })} id={hedef.kisi.kullaniciId} token={token} cikisYap={cikisYap}
              geri={() => sayfaAc('kullanicilar')} />
          : <KullaniciYonetimiSayfasi detayAc={kisi => hedefAyarla({ sayfa: 'kullanicilar', kisi })} sonucKayit={hedef.sonuc} kullanici={kullanici} adSoyad={kullaniciAdi} token={token} cikisYap={cikisYap} yeniAc={() => sayfaAc('kullanicilar', yeniKullaniciIslemi)} />
    if (hedef.sayfa === 'ayarlar') return <AyarlarSayfasi kullanici={kullanici} token={token}
      bakimApi={bakimApi} cikisYap={cikisYap} saklamaGun={istatistikler?.saklamaGun}
      profilGuncelle={profilGuncelle} degisiklik={degisiklik} islemSuruyor={islemSuruyor} />
    if (hedef.sayfa === anaSayfa) {
      return <DashboardSayfasi bakimApi={bakimApi} sayfaAc={sayfaAc} sayilar={istatistikler}
        istatistikHatasi={istatistikHatasi} istatistikleriYenile={istatistikleriYenile} />
    }
    if (hedef.sayfa === 'asansorler') {
      if (hedef.detay === 'arsiv') return <AsansorYonetimiSayfasi key="arsiv" arsiv api={api} boyut={boyut}
        sirketAdi={kullanici.sirket.ad} istatistikleriYenile={istatistikleriYenile}
        geri={() => sayfaAc('asansorler')} />
      if (hedef.duzenle) return <AsansorDuzenlemeSayfasi key={hedef.detay} api={api} id={hedef.detay}
        degisiklik={degisiklik} islemSuruyor={islemSuruyor} tamamlandi={detayaDon}
        vazgec={() => ayril(() => detayaDon())} />
      if (hedef.detay) return <AsansorDetaySayfasi bakimApi={bakimApi} gun={istatistikler?.saklamaGun} yenile={istatistikleriYenile} mesaj={hedef.mesaj} key={hedef.detay} id={hedef.detay} api={api}
        geri={() => sayfaAc('asansorler')} />
      if (eklemeAcik) {
        return <YeniAsansorEkleSayfasi api={api} degisiklik={degisiklik} islemSuruyor={islemSuruyor}
          kayitOlustu={istatistikleriYenile}
          tamamlandi={({ kod }) => listeyeDon(kod, `${kod} asansörü kaydedildi.`)}
          listeyeDon={(kod) => ayril(() => listeyeDon(kod, kod ? `${kod} kaydedildi. Bekleyen dosya yüklemeleri iptal edildi.` : ''))} />
      }
      return <AsansorYonetimiSayfasi sirketAdi={kullanici.sirket.ad} api={api} boyut={boyut}
        sayilar={istatistikler} istatistikHatasi={istatistikHatasi} istatistikleriYenile={istatistikleriYenile}
        yeniKod={hedef.yeniKod} ilkMesaj={hedef.mesaj}
        yeniAsansorAc={() => sayfaAc('asansorler', yeniAsansorIslemi)} />
    }

    return (
      <section className="panel-kutu panel-gecici" data-testid="gecici-sayfa">
        <h1>{hedef.islem ?? sayfaAdi}</h1>
        <p>Bu ekran henüz kullanıma açık değil.</p>
        <button type="button" className="panel-ana-dugme" onClick={() => sayfaAc(anaSayfa)}>Ana Sayfaya Dön</button>
      </section>
    )
  }

  if (!yonetici) return <div className="sirket-panel bg-teknisyen">
    <main className="panel-icerik">
      <nav className="panel-kutu bg-surec">
        <a href="#/bakimlar">Bakım Görevlerim</a>
        {hedef.bakimId && (hedef.gerceklestir ? 'Bakım Gerçekleştirme' : 'Bakım Detay')}
        <span>{kullaniciAdi}</span>
        <button className="panel-ana-dugme" onClick={() => ayril(elleCikis)}>Çıkış yap</button>
      </nav>
      {panelIceriginiGoster()}
    </main>
  </div>

  return (
    <div className="sirket-panel" data-testid="sirket-admin-panel">
      <Sidebar aktifSayfa={hedef.sayfa} sayfaAc={sayfaAc} kullaniciAdi={kullaniciAdi}
        basHarfler={basHarfler} cikisYap={() => ayril(elleCikis)} menuAcik={menuAcik} />
      <div className="panel-govde">
        <Header sayfa={hedef.kisi ? 'Kullanıcı Detayı' : kullaniciEkle ? 'Yeni Kullanıcı Ekle' : hedef.yeniDenetim ? 'Yeni Güvenlik Denetimi Planla' : hedef.arizaDuzenle ? 'Arıza Bilgilerini Düzenle' : hedef.mudahale ? 'Arıza Müdahale ve Çözüm İşlemleri' : hedef.arizaId ? 'Arıza Detayı' : hedef.yeniAriza ? 'Yeni Arıza Kaydı Oluştur' : hedef.bakimDuzenle ? 'Bakım Bilgilerini Düzenle' : hedef.gerceklestir ? 'Bakım Gerçekleştirme' : hedef.bakimId ? (bakimNo || 'Bakım Detay') : hedef.plan ? 'Yeni Bakım Planla' : hedef.detay === 'arsiv' ? 'Arşivlenmiş Asansörler' : hedef.duzenle ? 'Asansör Bilgilerini Düzenle' : hedef.detay ? 'Asansör Detay' : eklemeAcik ? 'Yeni Asansör Ekle' : hedef.sayfa === anaSayfa ? 'Genel Bakış' : sayfaAdi}
          ustSayfa={hedef.kisi || kullaniciEkle ? { id: 'kullanicilar', ad: 'Kullanıcı Yönetimi' } : hedef.yeniDenetim ? { id: 'denetim', ad: 'Güvenlik Denetimleri' } : hedef.arizaId || hedef.yeniAriza ? { id: 'ariza', ad: 'Arıza Yönetimi' } : hedef.plan || hedef.bakimId ? { id: 'bakim', ad: 'Bakım Yönetimi' } : hedef.detay || eklemeAcik ? { id: 'asansorler', ad: 'Asansör Yönetimi' } : undefined} sayfaAc={sayfaAc}
          sirketAdi={kullanici.sirket.ad} kullaniciAdi={kullaniciAdi} basHarfler={basHarfler}
          cikisYap={() => ayril(elleCikis)} menuAcik={menuAcik} menuDegistir={() => menuAcikAyarla((acik) => !acik)} />
        <main className="panel-icerik">
          {hedef.guncellendi && <p role="status" className="panel-kutu">Bakım planı güncellendi.</p>}
          {panelIceriginiGoster()}
        </main>
      </div>
      <dialog ref={onayPenceresi} className="panel-ayrinti" aria-labelledby="ekleme-onay-baslik"
        data-testid="asansor-ayrilma-onayi" onClose={() => { bekleyenIslem.current = null }}>
        <h2 id="ekleme-onay-baslik">Kaydedilmemiş değişiklikler</h2>
        <p>{hedef.duzenle ? 'Kaydedilmemiş form değişiklikleri kaybolacak. Tamamlanan fotoğraf ve belge işlemleri korunacak.'
          : dosyaOnayi ? 'Asansör kaydı ve tamamlanan yüklemeler saklanır. Bekleyen dosya yüklemeleri iptal edilir.'
          : 'Sayfadan ayrılırsanız formdaki kaydedilmemiş bilgiler ve dosyalar silinir.'}</p>
        <form method="dialog" className="ekleme-onay-islemleri">
          <button className="asansor-ikincil-dugme" autoFocus data-testid="asansor-formda-kal">Formda Kal</button>
          <button type="button" className="panel-ana-dugme" data-testid="asansor-kaydetmeden-cik" onClick={() => {
            const islem = bekleyenIslem.current
            onayPenceresi.current.close()
            islem?.()
          }}>Kaydetmeden Çık</button>
        </form>
      </dialog>
    </div>
  )
}

