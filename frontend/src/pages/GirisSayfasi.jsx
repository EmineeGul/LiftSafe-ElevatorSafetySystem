import { useCallback, useState } from 'react'
import GirisFormu from '../components/giris/GirisFormu.jsx'
import GirisTanitimAlani from '../components/giris/GirisTanitimAlani.jsx'
import OturumDogrulamaSayfasi from './OturumDogrulamaSayfasi.jsx'
import SirketAdminLayout from '../layouts/SirketAdminLayout.jsx'
import liftSafeLogosu from '../assets/images/LiftSafe logo.png'
import '../styles/giris.css'

export default function GirisSayfasi() {
  // Token ve kullanici bilgileri yalnizca React belleginde tutulur.
  const [oturum, oturumAyarla] = useState(null)
  const cikisYap = useCallback(() => oturumAyarla(null), [])

  if (oturum) {
    const { kullanici } = oturum

    // Paneli yalnızca API'nin şirket yöneticisi olarak doğruladığı kullanıcıya aç.
    if (kullanici.roller.includes('SIRKET_ADMIN') && kullanici.sirket) {
      return <SirketAdminLayout kullanici={kullanici} token={oturum.token} cikisYap={cikisYap} />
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
