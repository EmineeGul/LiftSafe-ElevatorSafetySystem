import { useState } from 'react'

// Halka dilimlerinin açısı kartlarda kullanılan adetlerden hesaplanır.
export default function UygunlukGrafigi({ durumlar, toplam }) {
  const [aktifDurum, aktifDurumAyarla] = useState(null)
  let aci = 0

  return (
    <section className="panel-kutu panel-grafik" data-testid="uygunluk-grafigi">
      <div className="panel-bolum-baslik"><h2>Asansör Uygunluk Durumu</h2><small>Şirket kayıtları</small></div>
      <div className="uygunluk-govde">
        <div className="uygunluk-halka">
          <svg viewBox="0 0 120 120" aria-label="Asansör uygunluk dağılımı">
            {!toplam && <circle className="renk-slate" cx="60" cy="60" r="50" />}
            {Boolean(toplam) && durumlar.filter(({ adet }) => adet > 0).map((durum) => {
              const pay = durum.adet / toplam * 100
              const baslangic = aci
              aci += pay
              return (
                <circle key={durum.ad} className={`renk-${durum.renk}`} cx="60" cy="60" r="50"
                  pathLength="100" strokeDasharray={`${pay} ${100 - pay}`} strokeDashoffset={-baslangic}
                  transform="rotate(-90 60 60)" tabIndex="0" aria-label={`${durum.ad}: ${durum.adet}`}
                  onMouseEnter={() => aktifDurumAyarla(durum)} onMouseLeave={() => aktifDurumAyarla(null)}
                  onFocus={() => aktifDurumAyarla(durum)} onBlur={() => aktifDurumAyarla(null)} />
              )
            })}
          </svg>
          <div className="uygunluk-merkez" aria-hidden="true"><strong>{aktifDurum?.adet ?? toplam ?? '—'}</strong>
            <small>{aktifDurum?.ad ?? 'Toplam'}</small></div>
        </div>
        <ul className="uygunluk-aciklama">
          {durumlar.map(({ ad, adet, renk }) => <li key={ad}><span className={`grafik-nokta renk-${renk}`} />{ad}<strong>{adet}</strong></li>)}
        </ul>
      </div>
    </section>
  )
}
