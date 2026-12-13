import { useRef, useState } from 'react'
import { tarihBicimle } from '../../utils/dashboardTarih.js'

// Veri kaynağı hazır olduğunda satır ayrıntısı aynı karttan açılır.
export default function GuvenlikUyarilariTablosu({ kayitlar, tarih, tumunuAc }) {
  const pencere = useRef(null)
  const [secilen, secilenAyarla] = useState(null)

  function ayrintiAc(kayit) {
    secilenAyarla(kayit)
    pencere.current.showModal()
  }

  return (
    <section className="panel-kutu panel-tablo" data-testid="guvenlik-uyarilari">
      <div className="panel-bolum-baslik">
        <h2><span className="uyari-simgesi" aria-hidden="true">◇</span> Öncelikli İşlemler ve Güvenlik Uyarıları</h2>
        <button type="button" className="panel-metin-dugme" disabled={!tumunuAc} onClick={tumunuAc}>Tümünü Görüntüle</button>
      </div>
      <div className="tablo-kaydir" tabIndex="0" role="region" aria-label="Güvenlik uyarıları tablosu">
        <table>
          <thead><tr>{['Asansör Kodu', 'Bina / Konum', 'Tespit Edilen Sorun', 'Öncelik', 'Tespit Tarihi', 'Durum', 'İşlemler'].map((ad) => <th key={ad} scope="col">{ad}</th>)}</tr></thead>
          <tbody>{!kayitlar.length && <tr><td colSpan={7}>Güvenlik uyarıları için veri kaynağı henüz hazır değil.</td></tr>}{kayitlar.map((kayit) => (
            <tr key={kayit.kod}>
              <th scope="row">{kayit.kod}</th><td>{kayit.bina}</td><td>{kayit.sorun}</td>
              <td><span className={`panel-rozet renk-${kayit.renk}`}>{kayit.oncelik}</span></td>
              <td>{tarihBicimle(tarih, kayit.gun)}</td>
              <td><span className={`panel-rozet renk-${kayit.renk}`}>{kayit.durum}</span></td>
              <td><button type="button" className="panel-metin-dugme" aria-label={`${kayit.kod} detayını görüntüle`}
                data-testid={`uyari-detay-${kayit.kod}`} onClick={() => ayrintiAc(kayit)}>Detay Görüntüle</button></td>
            </tr>
          ))}</tbody>
        </table>
      </div>
      <dialog ref={pencere} className="panel-ayrinti" aria-labelledby="uyari-ayrinti-baslik" data-testid="uyari-ayrinti">
        {secilen && <><h2 id="uyari-ayrinti-baslik">{secilen.kod} · {secilen.bina}</h2>
          <p>{secilen.sorun}</p><p>{secilen.oncelik} · {secilen.durum} · {tarihBicimle(tarih, secilen.gun)}</p></>}
        <form method="dialog"><button className="panel-ana-dugme">Kapat</button></form>
      </dialog>
    </section>
  )
}
