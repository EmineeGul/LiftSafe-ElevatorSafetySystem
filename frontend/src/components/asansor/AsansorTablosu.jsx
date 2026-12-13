import { bakimTarihiBicimle } from '../../utils/asansorKayitlari.js'
import UygunlukDurumuRozeti from './UygunlukDurumuRozeti.jsx'

const sutunlar = [
  { ad: 'Asansör Kodu', alan: 'kod' },
  { ad: 'Bina / Konum', alan: 'bina' },
  { ad: 'Marka / Model' },
  { ad: 'Asansör Türü' },
  { ad: 'Kapasite' },
  { ad: 'Son Bakım', alan: 'sonBakim' },
  { ad: 'Sonraki Bakım', alan: 'sonrakiBakim' },
  { ad: 'Kullanım Uygunluğu' },
]

const bakimRenkleri = { 'Gecikmiş': 'renk-kirmizi', 'Yaklaşan': 'renk-turuncu' }

// Yalnızca görünür sayfanın satırlarını gösterir. Sıralama sayfanın tamamındaki kayıtları etkiler.
export default function AsansorTablosu({ kayitlar, siralama, sirala, detayAc }) {
  return (
    <div className="tablo-kaydir" role="region" aria-label="Asansör kayıtları tablosu" tabIndex="0">
      <table data-testid="asansor-tablosu">
        <thead><tr>{sutunlar.map(({ ad, alan }) => {
          const aktif = alan === siralama.alan
          const yon = siralama.yon === 1 ? 'ascending' : 'descending'
          return <th key={ad} scope="col" aria-sort={aktif ? yon : undefined}>
            {alan ? <button type="button" onClick={() => sirala(alan)} data-testid={`asansor-sirala-${alan}`}>
              {ad} <span aria-hidden="true">{aktif ? (siralama.yon === 1 ? '↑' : '↓') : '↕'}</span>
            </button> : ad}
          </th>
        })}</tr></thead>
        <tbody>
          {kayitlar.map((kayit) => (
            <tr key={kayit.kod} data-testid={`asansor-satir-${kayit.kod}`}>
              <th scope="row"><button type="button" className="panel-metin-dugme asansor-kod"
                aria-label={`${kayit.kod} detayını aç`} onClick={() => detayAc(kayit)}>{kayit.kod}</button></th>
              <td><strong>{kayit.bina}</strong><small>{kayit.konum}</small></td>
              <td>{kayit.marka}<small>{kayit.model}</small></td>
              <td>{kayit.tur}</td>
              <td>{kayit.kapasite} kg / {kayit.kisiSayisi} kişi</td>
              <td>{bakimTarihiBicimle(kayit.sonBakim)}</td>
              <td><span className={bakimRenkleri[kayit.bakimDurumu]} title={kayit.bakimDurumu}
                aria-label={`${bakimTarihiBicimle(kayit.sonrakiBakim)} · ${kayit.bakimDurumu}`}>
                {bakimTarihiBicimle(kayit.sonrakiBakim)}
              </span></td>
              <td><UygunlukDurumuRozeti durum={kayit.uygunluk} /></td>
            </tr>
          ))}
          {!kayitlar.length && <tr><td colSpan={sutunlar.length} className="asansor-bos-durum" data-testid="asansor-bos-durum">
            Arama ve filtrelere uyan asansör bulunamadı. Filtreleri temizleyip tekrar deneyebilirsiniz.
          </td></tr>}
        </tbody>
      </table>
    </div>
  )
}
