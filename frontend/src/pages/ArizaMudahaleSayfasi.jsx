import ArizaTeknikFormu from '../components/ArizaTeknikFormu.jsx'
import { useMemo } from 'react'
import { useVeri } from '../hooks/useBakimListeleme.js'
import { arizaServisi, turler } from '../services/ArizaServisi.js'
import { Bekleme, tarih } from '../components/ArizaOrtak.jsx'
import { Alanlar } from '../components/ArizaUstBilgi.jsx'
import IslemKarti from '../components/bakim/IslemKarti.jsx'
import '../styles/bakim-yonetimi.css'
import '../styles/bakim-gerceklestirme.css'
import '../styles/ariza-yonetimi.css'

function OzetPaneli({ kayit: r, children }) {
  const plan = r.planlananMudahaleZamani
  return <aside className="bg-sutun" aria-label="Müdahale özeti">
    {children}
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

export default function ArizaMudahaleSayfasi({ id, token, degisiklik, islemSuruyor }) {
  const api = useMemo(() => arizaServisi(token), [token])
  const yol = '/' + id + '/mudahale'
  const sonuc = useVeri(api, '/' + id + '|' + yol)
  const teknik = sonuc.veri?.[1]
  const kayit = sonuc.veri?.[0]
  return <div className="bm bg-ekran ariza-detay ariza-mudahale">
    <div className="bm-baslik">
      <div><h1>Arıza Müdahale ve Çözüm İşlemleri</h1><p>Bölümleri tek tek veya birlikte taslağa kaydedin. Belgeleri ayrıca yükleyin.</p></div>
      <a href={'#/arizalar/' + id}>← Arıza Detayına Dön</a>
    </div>
    {!sonuc.veri ? <Bekleme sonuc={sonuc} /> : !kayit ? <p role="status">Arıza kaydı bulunamadı.</p> :
      <ArizaTeknikFormu api={api} yol={yol} kayit={kayit} ilk={teknik}
        degisiklik={degisiklik} islemSuruyor={islemSuruyor} OzetPaneli={OzetPaneli} />}
  </div>
}
