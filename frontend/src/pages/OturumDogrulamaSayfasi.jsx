export default function OturumDogrulamaSayfasi({ kullanici, cikisYap }) {
  return (
    <main className="oturum-dogrulama" aria-labelledby="oturum-baslik">
      <h1 id="oturum-baslik">Hoş geldiniz</h1>
      <p id="oturum-kullanici">{kullanici.ad} {kullanici.soyad}</p>
      <dl>
        <dt>Şirket</dt>
        <dd id="oturum-sirket">{kullanici.sirket?.ad ?? 'Şirket bağlantısı yok'}</dd>
        <dt>Rol</dt>
        <dd id="oturum-roller">{kullanici.roller.join(', ')}</dd>
      </dl>
      <button id="oturum-cikis" className="giris-gonder" type="button" onClick={cikisYap}>
        Çıkış yap
      </button>
    </main>
  )
}
