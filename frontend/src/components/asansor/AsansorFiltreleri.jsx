import { uygunlukSecenekleri } from '../../utils/asansorKayitlari.js'
import { baslangicDurumlari } from '../../utils/asansorFormAlanlari.js'

const filtreTanimlari = [
  { alan: 'tur', ad: 'Asansör Türü', secenekler: ['Elektrikli', 'Hidrolik', 'Diğer'] },
  { alan: 'konum', ad: 'İl / İlçe' },
  { alan: 'uygunluk', ad: 'Kullanım Uygunluğu', secenekler: uygunlukSecenekleri },
  { alan: 'bakimDurumu', ad: 'Bakım Durumu', secenekler: ['Güncel', 'Yaklaşan', 'Gecikmiş', baslangicDurumlari.bakimDurumu] },
  { alan: 'kayitDurumu', ad: 'Kayıt Durumu', secenekler: ['Aktif', 'Pasif'] },
]

function secenekBicimle(secenek) {
  return typeof secenek === 'string' ? { id: secenek, ad: secenek } : secenek
}

// Alan değerleri sayfadan gelir. Kullanıcı değişiklikleri aynı güncelleme fonksiyonuna iletilir.
export default function AsansorFiltreleri({ filtreler, konumlar, filtreDegistir, temizle }) {
  const aktifFiltreler = filtreTanimlari.flatMap(({ alan, secenekler = konumlar }) =>
    secenekler.map(secenekBicimle).filter(({ id }) => id === filtreler[alan]),
  )

  return (
    <section className="panel-kutu asansor-filtreler" aria-label="Asansör arama ve filtreleme">
      <div className="asansor-filtre-satiri">
        <label className="asansor-arama">
          <span aria-hidden="true">⌕</span>
          <input type="search" aria-label="Asansör kodu, bina adı veya adres ara"
            placeholder="Asansör kodu, bina adı veya adres ile ara…" value={filtreler.arama} maxLength={250}
            onChange={(olay) => filtreDegistir('arama', olay.target.value)} data-testid="asansor-arama" />
        </label>
        {filtreTanimlari.map(({ alan, ad, secenekler = konumlar }) => (
          <select key={alan} aria-label={ad} value={filtreler[alan] ?? ''}
            onChange={(olay) => filtreDegistir(alan, olay.target.value)} data-testid={`asansor-filtre-${alan}`}>
            <option value="">{ad}</option>
            {secenekler.map(secenekBicimle).map(({ id, ad: etiket }) => <option key={id} value={id}>{etiket}</option>)}
          </select>
        ))}
      </div>
      <div className="asansor-aktif-filtreler">
        <div data-testid="asansor-aktif-filtreler">
          <strong>Aktif filtreler</strong>
          {filtreler.arama.trim() && <span>Arama: {filtreler.arama.trim()}</span>}
          {aktifFiltreler.map(({ id, ad }) => <span key={id}>{ad}</span>)}
          {!filtreler.arama.trim() && !aktifFiltreler.length && <span>Yok</span>}
        </div>
        <button type="button" className="panel-metin-dugme" onClick={temizle} data-testid="asansor-filtreleri-temizle">
          Filtreleri Temizle
        </button>
      </div>
    </section>
  )
}
