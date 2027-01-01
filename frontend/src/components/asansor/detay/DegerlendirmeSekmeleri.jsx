import UygunlukDurumuRozeti from '../UygunlukDurumuRozeti.jsx'
import { bakimTarihiBicimle } from '../../../utils/asansorKayitlari.js'
import { Tablo, tarih, VeriAlani } from './Ortak.jsx'
import { useState } from 'react'
import useAsansorVerisi from '../../../hooks/useAsansorVerisi.js'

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

const filtre = { tur: 'Uygunluk kararı' }

export function UygunlukDegerlendirmesi({ durum, api, id, arsiv, bekliyor, kilitle, kaydedildi }) {
  const kaynak = useAsansorVerisi(api, id, 'uygunluk')
  const gecmis = useAsansorVerisi(api, id, 'gecmis', filtre)
  const [hata, hataAyarla] = useState('')
  const { kanit, sonuc } = kaynak.veri || {}
  async function onayla() {
    kilitle(true)
    hataAyarla('')
    try {
      await api.uygunluguOnayla(id, kanit)
      kaydedildi()
    } catch (e) {
      hataAyarla(e.message)
      kaynak.yenile()
    } finally {
      kilitle(false)
    }
  }
  return <>
    <section className="panel-kutu">
      <div className="detay-satir"><h2>Güncel Teknik Değerlendirme Sonucu</h2><UygunlukDurumuRozeti durum={durum} /></div>
    </section>
    <section className="panel-kutu"><h2>Değerlendirme Kriterleri</h2>
      <VeriAlani kaynak={kaynak}>
        {kanit && <>
          <p>Son tamamlanan denetim {kanit.denetimNo || '—'} · {kanit.teknikSonuc || 'Sonuç yok'}
            {kanit.yeniden && ' · Yeniden denetim bekliyor'}</p>
          <p>Son tamamlanan bakım {kanit.bakimNo || '—'} · {kanit.bakimSonucu || 'Sonuç yok'}</p>
          <p>Açık denetim bulgusu {kanit.acik} · Kritik {kanit.kritik}</p>
          {sonuc === 'DEGERLENDIRILMEDI' ? <p>Karar için yeterli kayıt yok.</p> :
            <div className="detay-satir">Önerilen karar <UygunlukDurumuRozeti durum={sonuc.toLowerCase()} />
              {!arsiv && <button className="panel-ana-dugme" disabled={bekliyor} onClick={onayla}>Kararı onayla</button>}
            </div>}
        </>}
      </VeriAlani>
      {hata && <p role="alert">{hata}</p>}
    </section>
    <section className="panel-kutu"><h2>Değerlendirme Geçmişi</h2>
      <VeriAlani kaynak={gecmis}>
        <Tablo basliklar={['Tarih', 'Değerlendiren', 'Karar ve dayanaklar']} bos="Henüz değerlendirme kaydı yok.">
          {gecmis.veri?.kayitlar.map(i => <tr key={i.id}><td>{tarih(i.tarih)}</td><td>{i.kullanici}</td><td>{i.aciklama}</td></tr>)}
        </Tablo>
        {gecmis.veri?.toplamSayfa > 1 && <p>Önceki kararları İşlem Geçmişi sekmesinde görebilirsiniz.</p>}
      </VeriAlani>
    </section>
  </>
}
