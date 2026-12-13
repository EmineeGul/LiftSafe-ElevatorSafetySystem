// Üst çubuk oturumdan gelen şirket ve profil bilgilerini gösterir.
export default function Header({ sayfa, ustSayfa, sayfaAc, sirketAdi, kullaniciAdi, basHarfler, cikisYap, menuAcik, menuDegistir }) {
  return (
    <header className="panel-header" data-testid="panel-header">
      <div className="panel-konum">
        <button type="button" className="panel-menu-dugmesi" aria-controls="panel-sidebar"
          aria-expanded={menuAcik} aria-label="Gezinme menüsü" onClick={menuDegistir} data-testid="mobil-menu">☰</button>
        <nav aria-label="Sayfa konumu">
          <button type="button" onClick={() => sayfaAc('ana-sayfa')}>Ana Sayfa</button>
          <span aria-hidden="true">/</span>
          {ustSayfa && <>
            <button type="button" onClick={() => sayfaAc(ustSayfa.id)}>{ustSayfa.ad}</button>
            <span aria-hidden="true">/</span>
          </>}
          <strong aria-current="page">{sayfa}</strong>
        </nav>
      </div>
      <div className="panel-header-sag">
        <span className="panel-sirket" data-testid="panel-sirket"><span aria-hidden="true">▦</span> {sirketAdi}</span>
        <details className="panel-acilir">
          <summary aria-label="Bildirimler" data-testid="panel-bildirimler">
            <span className="panel-zil" aria-hidden="true" />
          </summary>
          <div className="panel-acilir-icerik">Bildirim merkezi henüz kullanıma açık değil.</div>
        </details>
        <details className="panel-acilir">
          <summary className="panel-kimlik" aria-label={`Kullanıcı menüsü, ${kullaniciAdi}`} data-testid="panel-profil">
            <span className="panel-avatar" aria-hidden="true">{basHarfler}</span>
            <span className="panel-profil-metni"><strong>{kullaniciAdi}</strong><small>Şirket Yöneticisi</small></span>
            <span aria-hidden="true">⌄</span>
          </summary>
          <div className="panel-acilir-icerik">
            <strong>{kullaniciAdi}</strong>
            <small>{sirketAdi}</small>
            <button type="button" onClick={cikisYap} data-testid="profil-cikis">Çıkış Yap</button>
          </div>
        </details>
      </div>
    </header>
  )
}
