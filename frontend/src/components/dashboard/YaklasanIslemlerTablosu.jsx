import { tarihBicimle } from '../../utils/dashboardTarih.js'

// Planlanan tarih ve kalan süre aynı gün farkından türetilir.
export default function YaklasanIslemlerTablosu({ kayitlar, tarih, takvimAc }) {
  return (
    <section className="panel-kutu panel-tablo" data-testid="yaklasan-islemler">
      <div className="panel-bolum-baslik">
        <h2>Yaklaşan Bakım ve Denetimler</h2>
        <button type="button" className="panel-metin-dugme" disabled={!takvimAc} onClick={takvimAc}>Takvimi Görüntüle</button>
      </div>
      <div className="tablo-kaydir" tabIndex="0" role="region" aria-label="Planlanan bakım ve denetimler tablosu">
        <table>
          <thead><tr>{['Asansör Kodu', 'Bina Adı', 'İşlem Türü', 'Planlanan Tarih', 'Personel', 'Kalan Süre'].map((ad) => <th key={ad} scope="col">{ad}</th>)}</tr></thead>
          <tbody>{!kayitlar.length && <tr><td colSpan={6}>Bakım ve denetim takvimi için veri kaynağı henüz hazır değil.</td></tr>}{kayitlar.map(({ kod, bina, islem, gun, personel }) => (
            <tr key={kod}><th scope="row">{kod}</th><td>{bina}</td><td>{islem}</td>
              <td>{tarihBicimle(tarih, gun)}</td><td>{personel}</td><td>{gun} gün</td></tr>
          ))}</tbody>
        </table>
      </div>
    </section>
  )
}
