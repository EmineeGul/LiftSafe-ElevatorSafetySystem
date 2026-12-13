import { aylikPerformans, performansSerileri } from '../../utils/dashboardOrnekVerileri.js'

const ayBicimi = new Intl.DateTimeFormat('tr-TR', { month: 'short' })
const ustSinir = 40

// Seçilen aralık son 3, 6 veya 12 ayı aynı ölçekte karşılaştırır.
export default function BakimDenetimGrafigi({ tarih, aySayisi }) {
  const aylar = aylikPerformans.slice(-aySayisi)

  return (
    <section className="panel-kutu panel-grafik" data-testid="bakim-denetim-grafigi">
      <div className="panel-bolum-baslik">
        <h2>Aylık Bakım ve Denetim Performansı</h2>
        <ul className="performans-aciklama">
          {performansSerileri.map(({ ad, renk }) => <li key={ad}><span className={`grafik-nokta renk-${renk}`} />{ad}</li>)}
        </ul>
      </div>
      <div className="performans-kaydir">
        <div className="performans-govde" style={{ '--ay-sayisi': aySayisi }}>
          <div className="performans-olcek" aria-hidden="true">{[40, 30, 20, 10, 0].map((adet) => <span key={adet}>{adet}</span>)}</div>
          <div className="performans-aylar">
            {aylar.map((adetler, aySirasi) => {
              const ay = new Date(tarih.getFullYear(), tarih.getMonth() + aySirasi - aylar.length + 1, 1)
              const ayAdi = ayBicimi.format(ay)
              return (
                <div className="performans-ay" key={ay.toISOString()}>
                  <div className="performans-cubuklar">
                    {adetler.map((adet, seriSirasi) => {
                      const { ad, renk } = performansSerileri[seriSirasi]
                      const aciklama = `${ayAdi} · ${ad}: ${adet}`
                      return (
                        <div key={ad} className={`performans-cubuk renk-${renk}`}
                          style={{ height: `${adet / ustSinir * 100}%` }} tabIndex="0" role="img" aria-label={aciklama}>
                          <span aria-hidden="true">{aciklama}</span>
                        </div>
                      )
                    })}
                  </div>
                  <span className="performans-ay-adi">{ayAdi}</span>
                </div>
              )
            })}
          </div>
        </div>
      </div>
    </section>
  )
}
