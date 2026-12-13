const islemler = [
  ['asansorler', 'Yeni Asansör Ekle', '▥'],
  ['bakim', 'Bakım Kaydı Oluştur', '⚒'],
  ['ariza', 'Arıza Kaydı Oluştur', '⚠'],
  ['denetim', 'Güvenlik Denetimi Başlat', '◇'],
  ['kullanicilar', 'Yeni Kullanıcı Oluştur', '♙'],
]

// İşlem butonları ilgili modülün geçici ekranını açar.
export default function HizliIslemler({ sayfaAc }) {
  return (
    <section className="panel-kutu hizli-islemler" data-testid="hizli-islemler">
      <h2>Hızlı İşlemler</h2>
      {islemler.map(([hedef, ad, simge]) => (
        <button type="button" key={hedef} onClick={() => sayfaAc(hedef, ad)} data-testid={`hizli-${hedef}`}>
          <span aria-hidden="true">{simge}</span>{ad}
        </button>
      ))}
    </section>
  )
}
