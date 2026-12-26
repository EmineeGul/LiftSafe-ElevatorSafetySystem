import { useCallback, useState } from 'react'
import GirisFormu from '../components/giris/GirisFormu.jsx'
import GirisTanitimAlani from '../components/giris/GirisTanitimAlani.jsx'
import OturumDogrulamaSayfasi from './OturumDogrulamaSayfasi.jsx'
import SirketAdminLayout from '../layouts/SirketAdminLayout.jsx'
import SuperAdminLayout from '../layouts/SuperAdminLayout.jsx'
import liftSafeLogosu from '../assets/images/LiftSafe logo.png'
import '../styles/giris.css'

export default function GirisSayfasi() {
  // Token ve kullanici bilgileri yalnizca React belleginde tutulur.
  const [oturum, oturumAyarla] = useState(null)
  const cikisYap = useCallback(() => oturumAyarla(null), [])

  if (oturum) {
    const { kullanici } = oturum

    if (kullanici.roller.includes('SUPER_ADMIN')) {
      return <SuperAdminLayout kullanici={kullanici} token={oturum.token} cikisYap={cikisYap} />
    }

    if (kullanici.sirket && kullanici.roller.some(r => ['SIRKET_ADMIN','TEKNISYEN'].includes(r))) {
      return <SirketAdminLayout kullanici={kullanici} token={oturum.token} cikisYap={cikisYap}
        acilis={oturum.acilis} boyut={oturum.boyut}
        profilGuncelle={({ ad, soyad, eposta, tercihler }) => oturumAyarla(eski => eski?.token === oturum.token
          ? { ...eski, boyut: tercihler.boyut, kullanici: { ...eski.kullanici, ad, soyad, eposta } } : eski)} />
    }

    return <OturumDogrulamaSayfasi kullanici={kullanici} cikisYap={cikisYap} />
  }

  return (
    <main className="giris-sayfasi">
      <section className="giris-paneli" aria-labelledby="giris-baslik">
        <div className="giris-icerigi">
          <img className="giris-logo" src={liftSafeLogosu} alt="LiftSafe" width="2172" height="724" />
          <h1 id="giris-baslik">Tekrar Hoş Geldiniz</h1>
          <p>LiftSafe hesabınıza giriş yaparak güvenlik ve denetim süreçlerinizi yönetin.</p>
          <GirisFormu girisBasarili={oturumAyarla} />
        </div>
        <footer className="giris-telif">© 2026 LiftSafe. Tüm hakları saklıdır.</footer>
      </section>
      <GirisTanitimAlani />
    </main>
  )
}
