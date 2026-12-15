import UygunlukDurumuRozeti from '../UygunlukDurumuRozeti.jsx'
import { bakimTarihiBicimle } from '../../../utils/asansorKayitlari.js'
import { Tablo } from './Ortak.jsx'

export function GuvenlikDenetimleri({ bilgiler }) {
  return <>
    <div className="detay-sayilar">{['Toplam', 'Başarılı', 'Başarısız', 'Bekleyen'].map(ad =>
      <div className="panel-kutu" key={ad}>{ad} denetim<strong>—</strong></div>)}</div>
    <section className="panel-kutu">
      <h2>Denetim Geçmişi</h2>
      <p>Kayıtta belirtilen son denetim <b>{bakimTarihiBicimle(bilgiler.sonDenetim)}</b> · Sonraki denetim <b>{bakimTarihiBicimle(bilgiler.sonrakiDenetim)}</b></p>
      <Tablo basliklar={['Denetim No', 'Tür', 'Tarih', 'Denetçi', 'Kontrol Sonucu', 'Durum', 'Sonraki Denetim']}
        bos="Denetim kaydı bulunmuyor. Denetim modülü henüz kullanıma açık değil." />
    </section>
  </>
}

export function UygunlukDegerlendirmesi({ durum }) {
  return <>
    <section className="panel-kutu">
      <div className="detay-satir"><h2>Güncel Teknik Değerlendirme Sonucu</h2><UygunlukDurumuRozeti durum={durum} /></div>
      <dl>{['Son değerlendirme', 'Değerlendiren', 'Sonraki değerlendirme', 'Açıklama'].map(ad =>
        <div key={ad}><dt>{ad}</dt><dd>—</dd></div>)}</dl>
    </section>
    <section className="panel-kutu"><h2>Değerlendirme Kriterleri</h2>
      <Tablo basliklar={['Kriter Adı', 'Sonuç', 'Kontrol Tarihi', 'Açıklama']} bos="Kayıtlı değerlendirme kriteri bulunmuyor." />
    </section>
    <section className="panel-kutu"><h2>Değerlendirme Geçmişi</h2>
      <Tablo basliklar={['Tarih', 'Önceki Durum', 'Yeni Durum', 'Değerlendiren', 'Açıklama']} bos="Henüz değerlendirme kaydı yok." />
    </section>
  </>
}
