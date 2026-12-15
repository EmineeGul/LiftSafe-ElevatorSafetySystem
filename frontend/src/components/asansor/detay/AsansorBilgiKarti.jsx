import UygunlukDurumuRozeti from '../UygunlukDurumuRozeti.jsx'
import { VeriAlani } from './Ortak.jsx'

export default function AsansorBilgiKarti({ detay, fotograflar, ana, resim }) {
  const { bilgiler: b, asansor: a } = detay
  const alanlar = [
    ['Bina', b.bina], ['Marka / Model', [b.marka, b.model].filter(Boolean).join(' / ')],
    ['Konum', [b.il, b.ilce, b.mahalle, b.blokNumarasi, b.binaIciKonum].filter(Boolean).join(' · ')],
    ['Seri No', b.seriNumarasi], ['Tahrik', b.tur], ['Kullanım', b.kullanimTuru],
    ['Kapasite', [b.kapasite && b.kapasite + ' kg', b.kisiSayisi && b.kisiSayisi + ' kişi'].filter(Boolean).join(' / ')],
    ['Durak', b.durakSayisi], ['Adres', b.adres],
  ]
  return <section className="panel-kutu detay-kimlik" data-testid="asansor-bilgi-karti">
    <div className="detay-kapak"><VeriAlani kaynak={fotograflar}>
      {ana ? resim(ana) : 'Fotoğraf yok'}
    </VeriAlani></div>
    <div><h2><span className="detay-kod">{b.kod}</span> {b.ad}</h2>
      <dl>{alanlar.map(([ad, deger]) => <div key={ad}><dt>{ad}</dt><dd>{deger || '—'}</dd></div>)}</dl>
    </div>
    <div className="detay-durum">
      <div>Kayıt durumu <span className={'panel-rozet ' + (a.kayitDurumu === 'Aktif' ? 'renk-yesil' : 'renk-slate')}>{a.kayitDurumu}</span></div>
      <div>Bakım <span className={'panel-rozet ' + (a.bakimDurumu === 'Gecikmiş' ? 'renk-kirmizi' : 'renk-slate')}>{a.bakimDurumu}</span></div>
      <div>Güvenlik denetimi <span className="panel-rozet renk-slate">{b.sonDenetim ? 'Sonuç bilgisi yok' : detay.guvenlikDenetimi}</span></div>
      <div>Uygunluk <UygunlukDurumuRozeti durum={a.uygunluk} /></div>
    </div>
  </section>
}
