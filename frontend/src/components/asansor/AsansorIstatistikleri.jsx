import IstatistikKarti from '../dashboard/IstatistikKarti.jsx'
import { uygunlukSecenekleri } from '../../utils/asansorKayitlari.js'

export default function AsansorIstatistikleri({ sayilar }) {
  // API sayaçları şirket kapsamındadır ve tablo filtrelerinden etkilenmez.
  const kartlar = [
    { id: 'toplam', ad: 'Toplam Asansör', renk: 'slate', simge: '▥', aciklama: `Arşiv hariç · ${sayilar.aktif} aktif` },
    ...uygunlukSecenekleri,
    { id: 'geciken', ad: 'Bakımı Geciken', renk: 'turuncu', simge: '◷', aciklama: 'Süresi aşan bakım' },
  ]

  return (
    <section className="asansor-istatistikler" aria-label="Asansör istatistikleri" data-testid="asansor-istatistikler">
      {kartlar.map(({ id, ...kart }) => <IstatistikKarti key={id} {...kart} adet={sayilar[id]} />)}
    </section>
  )
}
