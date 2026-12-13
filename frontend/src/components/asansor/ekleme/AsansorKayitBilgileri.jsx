import UygunlukDurumuRozeti from '../UygunlukDurumuRozeti.jsx'
import { baslangicDurumlari } from '../../../utils/asansorFormAlanlari.js'
import { bugununTarihi } from '../../../utils/asansorFormDogrulama.js'
import { AsansorFormKarti } from './AsansorFormBolumu.jsx'

function planlananBakimDurumu(tarih) {
  if (!tarih) return baslangicDurumlari.bakimDurumu
  const bugun = bugununTarihi()
  if (tarih < bugun) return 'Gecikmiş'
  const sinir = new Date(`${bugun}T00:00:00Z`)
  sinir.setUTCDate(sinir.getUTCDate() + 7)
  return tarih <= sinir.toISOString().slice(0, 10) ? 'Yaklaşan' : 'Güncel'
}

export default function AsansorKayitBilgileri({ form }) {
  const { genelBilgiler, konumBilgileri, teknikOzellikler } = form
  const ozet = [
    ['Asansör Kodu', genelBilgiler['asansor-kodu']],
    ['Asansör Adı', genelBilgiler['asansor-adi']],
    ['Bina Adı', konumBilgileri['bina-adi']],
    ['Marka / Model', [genelBilgiler.marka, genelBilgiler.model].map((deger) => deger?.trim()).filter(Boolean).join(' / ')],
    ['Tahrik Türü', teknikOzellikler['tahrik-turu']],
    ['Taşıma Kapasitesi', teknikOzellikler['tasima-kapasitesi'] && `${teknikOzellikler['tasima-kapasitesi']} kg`],
    ['Durak Sayısı', teknikOzellikler['durak-sayisi']],
  ]

  return (
    <>
      <AsansorFormKarti id="kayit-ozeti-baslik" baslik="Kayıt Özeti" ek="Canlı önizleme">
        <dl className="ekleme-ozet" data-testid="asansor-kayit-ozeti">
          {ozet.map(([ad, deger]) => <div key={ad}><dt>{ad}</dt><dd>{deger?.trim() || '—'}</dd></div>)}
        </dl>
      </AsansorFormKarti>
      <AsansorFormKarti id="baslangic-durumlari" baslik="Başlangıç Durumları">
        <dl className="ekleme-ozet" data-testid="asansor-baslangic-durumlari">
          <div><dt>Kayıt Durumu</dt><dd><span className="panel-rozet renk-yesil">{baslangicDurumlari.kayitDurumu}</span></dd></div>
          <div><dt>Güvenlik Denetimi</dt><dd>{baslangicDurumlari.guvenlikDenetimi}</dd></div>
          <div><dt>Uygunluk Durumu</dt><dd><UygunlukDurumuRozeti durum={baslangicDurumlari.uygunluk} /></dd></div>
          <div><dt>Bakım Durumu</dt><dd>{planlananBakimDurumu(form.bakimDenetimBilgileri['sonraki-bakim'])}</dd></div>
        </dl>
      </AsansorFormKarti>
      <aside className="panel-kutu ekleme-kart ekleme-bilgilendirme">
        <strong>ⓘ Güvenlik ve uygunluk</strong>
        <p>Kullanım uygunluğu, güvenlik denetimi ve uygunluk değerlendirmesiyle belirlenir.</p>
      </aside>
    </>
  )
}
