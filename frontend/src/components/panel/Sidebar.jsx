import logo from '../../assets/images/LiftSafe logo.png'
import { menuGruplari } from '../../routes/sirketAdminMenusu.js'

// Aktif sayfayı işaretler ve sayfa değişimini ortak yerleşime bildirir.
export default function Sidebar({ aktifSayfa, sayfaAc, kullaniciAdi, basHarfler, cikisYap, menuAcik }) {
  return (
    <aside id="panel-sidebar" className={`panel-sidebar ${menuAcik ? 'menu-acik' : ''}`} data-testid="panel-sidebar">
      <button type="button" className="panel-logo" onClick={() => sayfaAc('ana-sayfa')} aria-label="LiftSafe ana sayfa">
        <img src={logo} alt="LiftSafe" width="2172" height="724" />
      </button>
      <nav aria-label="Şirket yönetimi">
        {menuGruplari.map(({ ad, sayfalar }) => (
          <section key={ad} className="panel-menu-grubu">
            <h2>{ad}</h2>
            {sayfalar.map((sayfa) => (
              <button key={sayfa.id} type="button" aria-current={aktifSayfa === sayfa.id ? 'page' : undefined}
                data-testid={`menu-${sayfa.id}`} onClick={() => sayfaAc(sayfa.id)}>
                <span aria-hidden="true">{sayfa.simge}</span>{sayfa.ad}
              </button>
            ))}
          </section>
        ))}
      </nav>
      <div className="panel-sidebar-alt">
        <div className="panel-kimlik">
          <span className="panel-avatar" aria-hidden="true">{basHarfler}</span>
          <div><strong>{kullaniciAdi}</strong><small>Şirket Yöneticisi</small></div>
        </div>
        <button type="button" className="panel-cikis" onClick={cikisYap} data-testid="sidebar-cikis">
          <span aria-hidden="true">↪</span> Çıkış Yap
        </button>
      </div>
    </aside>
  )
}
