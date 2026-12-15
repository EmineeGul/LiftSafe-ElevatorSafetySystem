import { AsansorFormKarti } from './ekleme/AsansorFormBolumu.jsx'
import UygunlukDurumuRozeti from './UygunlukDurumuRozeti.jsx'
import { bakimTarihiBicimle } from '../../utils/asansorKayitlari.js'
import { tarih } from './detay/Ortak.jsx'

function Bilgiler({ alanlar }) {
  return <dl className="ekleme-ozet">{alanlar.map(([ad, deger]) =>
    <div key={ad}><dt>{ad}</dt><dd>{deger || '—'}</dd></div>)}</dl>
}

export default function AsansorDuzenlemePanelleri({ detay, farklar }) {
  const { asansor, bilgiler } = detay
  return <>
    <AsansorFormKarti id="mevcut-durum" baslik="Mevcut Asansör Durumu">
      <Bilgiler alanlar={[
        ['Kayıt durumu', asansor.kayitDurumu],
        ['Kullanım uygunluğu', <UygunlukDurumuRozeti durum={asansor.uygunluk} />],
        ['Bakım durumu', asansor.bakimDurumu],
        ['Güvenlik denetimi', bilgiler.sonDenetim ? 'Sonuç bilgisi yok' : detay.guvenlikDenetimi],
        ['Son bakım', bakimTarihiBicimle(bilgiler.sonBakim)],
        ['Son denetim', bakimTarihiBicimle(bilgiler.sonDenetim)],
      ]} />
      <p className="ekleme-bilgi">Durumlar kayıtlı bilgileri gösterir. Bu form uygunluk kararı vermez.</p>
    </AsansorFormKarti>
    <AsansorFormKarti id="degisiklikler" baslik="Yapılan Değişiklikler" ek={farklar.length + ' alan'}>
      <div data-testid="degisiklik-ozeti" aria-live="polite">
        {!farklar.length && <small>Henüz herhangi bir değişiklik yapılmadı.</small>}
        {farklar.map(f => <div key={f.id} className="duzenleme-fark" data-testid={'fark-' + f.id}>
          <strong>{f.ad}</strong><span>{f.once}</span> → <b>{f.sonra}</b>
        </div>)}
        {farklar.some(f => f.grup === 'teknikOzellikler') &&
          <p className="duzenleme-uyari">Teknik değişiklikler mevcut uygunluk değerlendirmesini etkileyebilir. Yeniden değerlendirme gerekebilir.</p>}
      </div>
    </AsansorFormKarti>
    <AsansorFormKarti id="son-guncelleme" baslik="Son Güncelleme Bilgileri">
      <Bilgiler alanlar={[
        ['Kaydı oluşturan', detay.olusturanAdi],
        ['Oluşturulma tarihi', tarih(detay.olusturmaTarihi)],
        ['Son güncelleyen', detay.guncelleyenAdi],
        ['Son güncelleme', detay.guncellemeTarihi !== detay.olusturmaTarihi ? tarih(detay.guncellemeTarihi) : null],
      ]} />
    </AsansorFormKarti>
  </>
}
