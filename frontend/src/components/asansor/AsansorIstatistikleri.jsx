import IstatistikKarti from '../dashboard/IstatistikKarti.jsx'
import { uygunlukSecenekleri } from '../../utils/asansorKayitlari.js'

export default function AsansorIstatistikleri({ sayilar }) {
  // Kartlar şirket kapsamındaki tüm örnek kayıtları özetler, tablo filtrelerinden etkilenmez.
  const kartlar = [
    { id: 'toplam', ad: 'Toplam Asansör', renk: 'slate', simge: '▥', aciklama: 'Kayıtlı asansör sayısı' },
    ...uygunlukSecenekleri.filter(({ simge }) => simge),
    { id: 'geciken', ad: 'Bakımı Geciken', renk: 'turuncu', simge: '◷', aciklama: 'Süresi aşan bakım' },
  ]

  return (
    <section className="asansor-istatistikler" aria-label="Asansör istatistikleri" data-testid="asansor-istatistikler">
      {kartlar.map(({ id, ...kart }) => <IstatistikKarti key={id} {...kart} adet={sayilar[id]} />)}
    </section>
  )
}
