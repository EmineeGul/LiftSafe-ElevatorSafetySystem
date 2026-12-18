import { yeniAsansorIslemi } from '../../routes/sirketAdminMenusu.js'

const islemler = [
  ['asansorler', 'Yeni Asansör Ekle', '▥', yeniAsansorIslemi],
  ['bakim', 'Bakım Kaydı Oluştur', '⚒'],
  ['ariza', 'Arıza Kaydı Oluştur', '⚠'],
  ['denetim', 'Güvenlik Denetimi Başlat', '◇'],
  ['kullanicilar', 'Yeni Kullanıcı Oluştur', '♙'],
]

// İşlem butonları ilgili modülü ve varsa alt ekranını açar.
export default function HizliIslemler({ sayfaAc }) {
  return (
    <section className="panel-kutu hizli-islemler" data-testid="hizli-islemler">
      <h2>Hızlı İşlemler</h2>
      {islemler.map(([hedef, ad, simge, islem = ad]) => (
        <button type="button" key={hedef} disabled={hedef === 'bakim'} title={hedef === 'bakim' ? 'Bakım planlama henüz kullanıma açık değil.' : undefined} onClick={() => sayfaAc(hedef, islem)} data-testid={`hizli-${hedef}`}>
          <span aria-hidden="true">{simge}</span>{ad}
        </button>
      ))}
    </section>
  )
}
