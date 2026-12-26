import { useEffect, useState } from 'react'
import { ArsivModal, ArsivFiltreleri, ArsivTablosu } from '../components/asansor/ArsivIslemleri.jsx'
import IstatistikKarti from '../components/dashboard/IstatistikKarti.jsx'
import AsansorIstatistikleri from '../components/asansor/AsansorIstatistikleri.jsx'
import AsansorFiltreleri from '../components/asansor/AsansorFiltreleri.jsx'
import AsansorTablosu from '../components/asansor/AsansorTablosu.jsx'
import Sayfalama from '../components/asansor/Sayfalama.jsx'
import '../styles/asansor-yonetimi.css'

export default function AsansorYonetimiSayfasi({ arsiv, geri, sirketAdi, api, sayilar, istatistikHatasi, istatistikleriYenile, yeniKod, ilkMesaj, yeniAsansorAc, boyut = 10 }) {
  const [modal, ac] = useState(null)
  const [filtreler, filtreleriAyarla] = useState({ arama: yeniKod ?? '' })
  const [siralama, siralamaAyarla] = useState(arsiv ? { alan: 'arsivTarihi', yon: -1 } : { alan: 'kod', yon: 1 })
  const [sayfa, sayfaAyarla] = useState(1)
  const [sayfaBoyutu, sayfaBoyutuAyarla] = useState(boyut)
  const [mesaj, mesajAyarla] = useState(ilkMesaj ?? '')
  const [sonuc, sonucuAyarla] = useState(null)
  const [hata, hatayiAyarla] = useState('')
  const [yenileme, yenilemeAyarla] = useState(0)

  // Eski bir sorgunun yaniti yeni arama veya sayfa secimini ezmemelidir.
  useEffect(() => {
    const denetleyici = new AbortController()
    const gecikme = setTimeout(() => {
      const getir = arsiv ? api.arsiv : api.listele
      getir({
        ...filtreler, sayfa: sayfa - 1, boyut: sayfaBoyutu, sirala: siralama.alan, yon: siralama.yon === 1 ? 'asc' : 'desc',
      }, denetleyici.signal).then((veri) => {
        if (denetleyici.signal.aborted) return
        if (sayfa > Math.max(veri.sayfaSayisi, 1)) sayfaAyarla(Math.max(veri.sayfaSayisi, 1))
        else sonucuAyarla(veri)
      }).catch((sorun) => {
        if (!denetleyici.signal.aborted) hatayiAyarla(sorun.message)
      })
    }, 180)
    return () => { clearTimeout(gecikme); denetleyici.abort() }
  }, [api, arsiv, filtreler, sayfa, sayfaBoyutu, siralama, yenileme])

  const konumlar = sayilar?.konumlar.map(({ il, ilce }) => [il, ilce].filter(Boolean).join(' / ')) ?? []

  function listeyiBekle() {
    sonucuAyarla(null)
    hatayiAyarla('')
  }

  function filtreDegistir(alan, deger) {
    listeyiBekle()
    filtreleriAyarla((onceki) => ({ ...onceki, [alan]: deger }))
    sayfaAyarla(1)
  }

  function filtreleriTemizle() {
    listeyiBekle()
    filtreleriAyarla({ arama: '' })
    sayfaAyarla(1)
  }

  function sirala(alan) {
    listeyiBekle()
    siralamaAyarla((onceki) => ({ alan, yon: onceki.alan === alan ? -onceki.yon : 1 }))
    sayfaAyarla(1)
  }

  function boyutDegistir(boyut) {
    listeyiBekle()
    sayfaBoyutuAyarla(boyut)
    sayfaAyarla(1)
  }

  function sayfaDegistir(hedef) {
    if (hedef === sayfa) return
    listeyiBekle()
    sayfaAyarla(hedef)
  }

  return (
    <div className="asansor-yonetimi" data-testid="asansor-yonetimi">
      <section className="dashboard-ust">
        <div>
          <h1>{arsiv ? 'Arşivlenmiş Asansörler' : 'Asansör Yönetimi'}</h1>
           {arsiv ? <p>Süresi dolan kayıtlar arşivde kalır. Otomatik silme yapılmaz.</p> : <p>Şirketinize ait asansörleri, teknik bilgilerini, bakım süreçlerini ve güvenlik durumlarını tek bir ekrandan yönetin.</p>}
        </div>
        <div className="asansor-ust-islemler">
          {arsiv ? <button className="asansor-ikincil-dugme" onClick={geri}>← Asansör Yönetimi</button> : <>
          <button className="asansor-ikincil-dugme" data-testid="arsiv-ac" onClick={() => { window.location.hash = '/asansorler/arsiv' }}>
            Arşivlenmiş Asansörler {sayilar?.arsivlenen}</button>
          <button type="button" className="asansor-ikincil-dugme" data-testid="asansor-disa-aktar"
            onClick={() => mesajAyarla('Dışa aktarma henüz kullanıma açık değil.')}><span aria-hidden="true">↓</span> Dışa Aktar</button>
          <button type="button" className="panel-ana-dugme" data-testid="yeni-asansor-ekle"
            onClick={yeniAsansorAc}><span aria-hidden="true">+</span> Yeni Asansör Ekle</button></>}
        </div>
      </section>
      {modal && <ArsivModal {...modal} api={api} gun={sayilar?.saklamaGun} kapat={() => ac(null)} tamam={bilgi => {
        ac(null)
        mesajAyarla(bilgi)
        listeyiBekle()
        yenilemeAyarla(v => v + 1)
        istatistikleriYenile()
      }} />}
      {arsiv ? <>
        {sonuc && <section className="arsiv-sayilar">
          <IstatistikKarti ad="Arşivde" adet={sonuc.arsivlenen} renk="slate" simge="▥" />
          <IstatistikKarti ad="Süresi devam eden" adet={sonuc.arsivlenen - sonuc.dolmus} renk="turuncu" simge="◷" />
          <IstatistikKarti ad="Süresi dolmuş" adet={sonuc.dolmus} renk="yesil" simge="✓" />
        </section>}
        <ArsivFiltreleri filtreler={filtreler} filtreDegistir={filtreDegistir} temizle={filtreleriTemizle} />
      </> : <>
      {istatistikHatasi ? <p role="alert">{istatistikHatasi} <button type="button" className="panel-metin-dugme" onClick={istatistikleriYenile}>İstatistikleri Yeniden Getir</button></p>
        : sayilar ? <AsansorIstatistikleri sayilar={sayilar} /> : <p role="status">İstatistikler yükleniyor…</p>}
      <AsansorFiltreleri filtreler={filtreler} konumlar={konumlar}
        filtreDegistir={filtreDegistir} temizle={filtreleriTemizle} />
      </>}
      <section className="panel-kutu panel-tablo asansor-kayitlar" aria-labelledby="asansor-kayitlar-baslik">
        <div className="panel-bolum-baslik">
          <h2 id="asansor-kayitlar-baslik">Asansör Kayıtları {sonuc && <span className="panel-rozet renk-slate">{sonuc.toplam} kayıt</span>}</h2>
          <small>Şirket kapsamı: {sirketAdi}</small>
        </div>
        <p className="asansor-islem-mesaji" role="status" data-testid="asansor-islem-mesaji">{mesaj}</p>
        {hata ? <div className="asansor-bos-durum" role="alert" data-testid="asansor-liste-hatasi">
          {hata} <button type="button" className="panel-metin-dugme" onClick={() => {
            listeyiBekle()
            yenilemeAyarla((onceki) => onceki + 1)
          }}>Yeniden Dene</button>
        </div> : !sonuc ? <div className="asansor-bos-durum" role="status" data-testid="asansor-liste-yukleniyor">Asansörler yükleniyor…</div> : <>
          {arsiv ? <ArsivTablosu kayitlar={sonuc.kayitlar} {...{ siralama, sirala, ac }} />
            : <AsansorTablosu arsivle={kayit => ac({ kayit, islem: 'arsivle' })} kayitlar={sonuc.kayitlar} siralama={siralama} sirala={sirala}
            bosMesaj={Object.values(filtreler).some((deger) => deger.trim())
              ? 'Arama ve filtrelere uyan asansör bulunamadı.' : 'Şirketiniz için henüz asansör kaydı yok.'} />}
          <Sayfalama sayfa={sayfa} sayfaSayisi={sonuc.sayfaSayisi} sayfaBoyutu={sayfaBoyutu} toplam={sonuc.toplam}
            baslangic={(sayfa - 1) * sayfaBoyutu} sayfaDegistir={sayfaDegistir} boyutDegistir={boyutDegistir} />
        </>}
      </section>
    </div>
  )
}
