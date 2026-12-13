import { uygunlukSecenekleri } from '../../utils/asansorKayitlari.js'

// Tanımsız bir uygunluk sonucu değerlendirilmemiş olarak gösterilir.
export default function UygunlukDurumuRozeti({ durum }) {
  const { ad, renk } = uygunlukSecenekleri.find(({ id }) => id === durum) ?? uygunlukSecenekleri.at(-1)
  return <span className={`panel-rozet renk-${renk}`} data-testid="asansor-uygunluk-rozeti">{ad}</span>
}
