import { apiAdresi } from '../services/KimlikDogrulamaServisi.js'
import { useEffect, useCallback, useState } from 'react'
import GirisFormu from '../components/giris/GirisFormu.jsx'
import GirisTanitimAlani from '../components/giris/GirisTanitimAlani.jsx'
import OturumDogrulamaSayfasi from './OturumDogrulamaSayfasi.jsx'
import SirketAdminLayout from '../layouts/SirketAdminLayout.jsx'
import SuperAdminLayout from '../layouts/SuperAdminLayout.jsx'
import liftSafeLogosu from '../assets/images/LiftSafe logo.png'
import '../styles/giris.css'

function Duyuru({token}) {
  const [data,ata]=useState(null)
  useEffect(() => {
    let iptal
    async function oku() {
      iptal?.abort()
      const controller=new AbortController()
      iptal=controller
      try {
        const res=await fetch(apiAdresi+'/api/platform-duyuru',{signal:controller.signal,cache:'no-store',headers:{Authorization:'Bearer '+token}})
        const veri=res.ok ? await res.json() : null
        if (!controller.signal.aborted) ata(veri)
      } catch { if (!controller.signal.aborted) ata(null) }
    }
    oku()
    const timer=setInterval(oku,60000)
    window.addEventListener('platform-duyuru',oku)
    return () => { clearInterval(timer); iptal?.abort(); window.removeEventListener('platform-duyuru',oku) }
  },[token])
  const mesaj=({BAKIM:'Bakım çalışması planlandı.',GUNCELLEME:'Sistem güncellendi.'})[data?.duyuru]
  if (!data?.bakim && !data?.plan && !mesaj) return null
  return <div role="status" style={{background:'#14344a',color:'white',padding:10,textAlign:'center'}}>
    {data.bakim && 'Bakım sürüyor. Paket, abonelik ve profil fotoğrafı işlemleri geçici olarak kapalı. '}
    {data.plan && 'Bakım (İstanbul) '+data.plan.replaceAll('T',' ')+' · '}{mesaj}</div>
}

export default function GirisSayfasi() {
  // Token ve kullanici bilgileri yalnizca React belleginde tutulur.
  const [oturum, oturumAyarla] = useState(null)
  const cikisYap = useCallback(() => oturumAyarla(null), [])
  function elleCikis() {
    fetch(apiAdresi+'/api/auth/cikis',{method:'POST',keepalive:true,
      headers:{Authorization:'Bearer '+oturum.token}}).catch(()=>{})
    cikisYap()
  }

  if (oturum) {
    const { kullanici } = oturum

    if (kullanici.roller.includes('SUPER_ADMIN')) {
      return <><Duyuru token={oturum.token}/><SuperAdminLayout kullanici={kullanici} token={oturum.token} cikisYap={cikisYap} elleCikis={elleCikis} /></>
    }

    if (kullanici.sirket && kullanici.roller.some(r => ['SIRKET_ADMIN','TEKNISYEN'].includes(r))) {
      return <><Duyuru token={oturum.token}/><SirketAdminLayout kullanici={kullanici} token={oturum.token} cikisYap={cikisYap}
        acilis={oturum.acilis} boyut={oturum.boyut} elleCikis={elleCikis}
        profilGuncelle={({ ad, soyad, eposta, tercihler }) => oturumAyarla(eski => eski?.token === oturum.token
          ? { ...eski, boyut: tercihler.boyut, kullanici: { ...eski.kullanici, ad, soyad, eposta } } : eski)} /></>
    }

    return <><Duyuru token={oturum.token}/><OturumDogrulamaSayfasi kullanici={kullanici} cikisYap={elleCikis} /></>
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
