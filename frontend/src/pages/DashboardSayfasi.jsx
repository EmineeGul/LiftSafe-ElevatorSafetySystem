import { useBakimOzeti } from '../hooks/useBakimListeleme.js'
import { turler } from '../components/bakim/BakimFiltreleri.jsx'
import IstatistikKarti from '../components/dashboard/IstatistikKarti.jsx'
import UygunlukGrafigi from '../components/dashboard/UygunlukGrafigi.jsx'
import BakimDenetimGrafigi from '../components/dashboard/BakimDenetimGrafigi.jsx'
import HizliIslemler from '../components/dashboard/HizliIslemler.jsx'
import GuvenlikUyarilariTablosu from '../components/dashboard/GuvenlikUyarilariTablosu.jsx'
import YaklasanIslemlerTablosu from '../components/dashboard/YaklasanIslemlerTablosu.jsx'
import SonSistemHareketleri from '../components/dashboard/SonSistemHareketleri.jsx'
import { uygunlukSecenekleri } from '../utils/asansorKayitlari.js'
import { tarihBicimle } from '../utils/dashboardTarih.js'

const operasyonKartlari = [
  { ad: 'Açık Arızalar', renk: 'kirmizi', simge: '⚠' },
  { id: 'yaklasan', ad: 'Yaklaşan Bakımlar', renk: 'mavi', simge: '▣' },
  { id: 'geciken', ad: 'Geciken Bakımlar', renk: 'turuncu', simge: '◷' },
  { ad: 'Bekleyen Denetimler', renk: 'mor', simge: '◇' },
]

// Kartlar ve halka grafiği şirketin aynı API toplamını kullanır.
export default function DashboardSayfasi({ bakimApi, sayfaAc, sayilar, istatistikHatasi, istatistikleriYenile }) {
  const { ozet, yaklasan, aylar, hata, tekrar } = useBakimOzeti(bakimApi)
  const bakim = { yaklasan: yaklasan?.length, geciken: ozet?.sayilar.GECIKTI }
  const tarih = new Date()
  const toplam = sayilar?.toplam
  const uygunlukDurumlari = uygunlukSecenekleri
    .map(({ id, ...durum }) => ({ ...durum, adet: sayilar?.[id] ?? '—', aciklama: durum.aciklama ?? 'Değerlendirme bekleyen asansörler' }))

  return (
    <div className="dashboard" data-testid="dashboard-sayfasi">
      <section className="dashboard-ust">
        <div>
          <h1>Güvenlik ve Operasyon Genel Bakışı</h1>
          <p>Şirketinizin asansör kayıtları, kullanım uygunluğu ve planlanan bakım tarihleri.</p>
        </div>
        <div className="dashboard-filtreler">
          <span className="dashboard-tarih"><span aria-hidden="true">▣</span> {tarihBicimle(tarih)}</span>
          <select aria-label="Performans grafiği tarih aralığı" value={6} disabled data-testid="dashboard-tarih-araligi">
            {[3, 6, 12].map((ay) => <option key={ay} value={ay}>Son {ay} Ay</option>)}
          </select>
          <button type="button" className="panel-ana-dugme" onClick={() => sayfaAc('raporlar')} data-testid="dashboard-rapor">
            <span aria-hidden="true">▤</span> Rapor Görüntüle
          </button>
        </div>
      </section>

      {hata && <p role="alert">{hata} <button onClick={tekrar}>Yeniden Dene</button></p>}
      {istatistikHatasi ? <p role="alert">{istatistikHatasi} <button type="button" className="panel-metin-dugme"
        onClick={istatistikleriYenile}>Yeniden Dene</button></p> : !sayilar && <p role="status">Asansör istatistikleri yükleniyor…</p>}
      <div className="dashboard-kartlar dashboard-asansor-kartlari">
        <IstatistikKarti ad="Toplam Asansör" adet={toplam ?? '—'} simge="▥" renk="slate" aciklama={sayilar ? `Arşiv hariç · ${sayilar.aktif} aktif · ${sayilar.arsivlenen} arşivde` : "Arşiv hariç"} />
        {uygunlukDurumlari.map((durum) => <IstatistikKarti key={durum.ad} {...durum} toplam={toplam} />)}
      </div>
      <div className="dashboard-kartlar">
        {operasyonKartlari.map(({ id, ...durum }) => <IstatistikKarti key={durum.ad} {...durum}
          adet={id ? bakim[id] ?? '—' : '—'} aciklama={id ? undefined : 'Veri kaynağı henüz hazır değil.'} />)}
      </div>
      <div className="dashboard-grafikler">
        <UygunlukGrafigi durumlar={uygunlukDurumlari} toplam={toplam} />
        <BakimDenetimGrafigi aylar={aylar} />
      </div>
      <HizliIslemler sayfaAc={sayfaAc} />
      <GuvenlikUyarilariTablosu kayitlar={[]} tarih={tarih} />
      <div className="dashboard-alt">
        <YaklasanIslemlerTablosu mesaj={hata || (!yaklasan ? 'Bakımlar yükleniyor…' : 'Yaklaşan bakım yok.')}
          kayitlar={(yaklasan || []).map(r => ({ ...r, islem: turler[r.tur] }))} />
        <SonSistemHareketleri hareketler={[]} />
      </div>
    </div>
  )
}
