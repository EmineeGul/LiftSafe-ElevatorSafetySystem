import { useState } from 'react'
import Header from '../components/panel/Header.jsx'
import Sidebar from '../components/panel/Sidebar.jsx'
import DashboardSayfasi from '../pages/DashboardSayfasi.jsx'
import AsansorYonetimiSayfasi from '../pages/AsansorYonetimiSayfasi.jsx'
import { panelSayfalari } from '../routes/sirketAdminMenusu.js'
import '../styles/sirket-admin.css'

const anaSayfa = 'ana-sayfa'

// Panel gezinmesini ve mobil menünün açık/kapalı durumunu ortak yerleşim yönetir.
export default function SirketAdminLayout({ kullanici, cikisYap }) {
  const [hedef, hedefAyarla] = useState({ sayfa: anaSayfa })
  const [menuAcik, menuAcikAyarla] = useState(false)
  const kullaniciAdi = [kullanici.ad, kullanici.soyad].filter(Boolean).join(' ')
  const basHarfler = [kullanici.ad, kullanici.soyad].map((ad) => ad?.trim()[0]).join('').toLocaleUpperCase('tr-TR')
  const sayfaAdi = panelSayfalari.find(({ id }) => id === hedef.sayfa)?.ad

  // Hızlı işlemler hedef ekranın adını taşır. Geçici ekran kayıt oluşturmaz.
  function sayfaAc(sayfa, islem) {
    hedefAyarla({ sayfa, islem })
    menuAcikAyarla(false)
  }

  function panelIceriginiGoster() {
    if (hedef.sayfa === anaSayfa) return <DashboardSayfasi sayfaAc={sayfaAc} />
    if (hedef.sayfa === 'asansorler') {
      return <AsansorYonetimiSayfasi sirketAdi={kullanici.sirket.ad} ilkIslem={hedef.islem} />
    }

    return (
      <section className="panel-kutu panel-gecici" data-testid="gecici-sayfa">
        <h1>{hedef.islem ?? sayfaAdi}</h1>
        <p>Bu ekran henüz kullanıma açık değil.</p>
        <button type="button" className="panel-ana-dugme" onClick={() => sayfaAc(anaSayfa)}>Ana Sayfaya Dön</button>
      </section>
    )
  }

  return (
    <div className="sirket-panel" data-testid="sirket-admin-panel">
      <Sidebar aktifSayfa={hedef.sayfa} sayfaAc={sayfaAc} kullaniciAdi={kullaniciAdi}
        basHarfler={basHarfler} cikisYap={cikisYap} menuAcik={menuAcik} />
      <div className="panel-govde">
        <Header sayfa={hedef.sayfa === anaSayfa ? 'Genel Bakış' : sayfaAdi} sayfaAc={sayfaAc}
          sirketAdi={kullanici.sirket.ad} kullaniciAdi={kullaniciAdi} basHarfler={basHarfler}
          cikisYap={cikisYap} menuAcik={menuAcik} menuDegistir={() => menuAcikAyarla((acik) => !acik)} />
        <main className="panel-icerik">{panelIceriginiGoster()}</main>
      </div>
    </div>
  )
}
