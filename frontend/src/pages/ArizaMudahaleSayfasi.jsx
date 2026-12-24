import ArizaTeknikFormu from '../components/ArizaTeknikFormu.jsx'
import { useMemo } from 'react'
import { useVeri } from '../hooks/useBakimListeleme.js'
import { arizaServisi, turler } from '../services/ArizaServisi.js'
import { Bekleme, tarih } from '../components/ArizaOrtak.jsx'
import { ArizaUstBilgi, Alanlar } from '../components/ArizaUstBilgi.jsx'
import IslemKarti from '../components/bakim/IslemKarti.jsx'
import '../styles/bakim-yonetimi.css'
import '../styles/bakim-gerceklestirme.css'
import '../styles/ariza-yonetimi.css'

function OzetPaneli({ kayit: r }) {
  const plan = r.planlananMudahaleZamani
  return <aside className="bg-sutun" aria-label="Müdahale özeti">
    <IslemKarti ad="Arıza Özeti">
      <Alanlar bilgiler={{ Kategori:turler[r.tur], Açıklama:r.aciklama, Belirtiler:r.belirtiler, 'Hata kodu':r.hataKodu }} />
    </IslemKarti>
    <IslemKarti ad="Müdahale Planı">
      <Alanlar bilgiler={{ Personel:r.personel, 'Planlanan zaman':plan && tarih.format(new Date(plan)),
        'Tahmini süre':r.tahminiSureDakika == null ? null : r.tahminiSureDakika + ' dk',
        'Teknik talimatlar':r.ekTeknikTalimatlar }} />
    </IslemKarti>
    <IslemKarti ad="Güvenlik Bildirimi">
      <Alanlar bilgiler={{ 'Öncelik gerekçesi':r.oncelikGerekcesi, 'Ek bildirim':r.ekGuvenlikBildirimi }} />
    </IslemKarti>
    <IslemKarti ad="İlişkili Bakım"><Alanlar bilgiler={{ 'Bakım numarası':r.bakimNumarasi }} /></IslemKarti>
  </aside>
}

export default function ArizaMudahaleSayfasi({ id, token }) {
  const api = useMemo(() => arizaServisi(token), [token])
  const yol = '/' + id + '/mudahale'
  const sonuc = useVeri(api, '/' + id + '|' + yol)
  const teknik = sonuc.veri?.[1]
  const acik = ['MUDAHALE_BEKLIYOR','MUDAHALE_EDILIYOR'].includes(teknik?.durum)
  const kayit = sonuc.veri?.[0]
  return <div className="bm bg-ekran ariza-detay ariza-mudahale">
    <div className="bm-baslik">
      <div><h1>Arıza Müdahale ve Çözüm İşlemleri</h1><p>İnceleme ve teşhisi birlikte, müdahale ve bulguları ayrı ayrı kaydedin.</p></div>
      <a href={'#/arizalar/' + id}>← Arıza Detayına Dön</a>
    </div>
    {!sonuc.veri ? <Bekleme sonuc={sonuc} /> : !kayit ? <p role="status">Arıza kaydı bulunamadı.</p> : <>
      <ArizaUstBilgi kayit={kayit} />
      <div className="bg-alan">
        <div className="bg-sutun"><ArizaTeknikFormu api={api} yol={yol} kayit={kayit} ilk={teknik} /></div>
        <OzetPaneli kayit={kayit} />
      </div>
      <footer className="panel-kutu bg-islem">
        <strong>{kayit.numara}</strong>
        <button type="submit" form="teknik-inceleme" disabled={!acik}>İnceleme ve Teşhisi Kaydet</button>
        <button type="button" disabled>Müdahaleyi Tamamla</button>
      </footer>
    </>}
  </div>
}
