// Aynı kart, kısa ve açıklamalı istatistikleri gelen prop'lara göre gösterir.
export default function IstatistikKarti({ ad, adet, renk, simge, aciklama, toplam }) {
  const yuzde = toplam ? new Intl.NumberFormat('tr-TR', { style: 'percent', maximumFractionDigits: 1 }).format(adet / toplam) : null

  return (
    <article className={`panel-kutu istatistik ${aciklama ? 'istatistik-genis' : 'istatistik-kisa'}`} data-testid="istatistik-karti">
      <span className={`panel-simge renk-${renk}`} aria-hidden="true">{simge}</span>
      <h2>{ad}</h2>
      <p><strong>{adet}</strong>{yuzde && <small className={`renk-${renk}`}>{yuzde}</small>}</p>
      {aciklama && <div className="istatistik-aciklama">{aciklama}</div>}
    </article>
  )
}
