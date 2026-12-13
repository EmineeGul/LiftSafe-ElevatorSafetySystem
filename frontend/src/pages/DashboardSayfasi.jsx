import { useState } from 'react'
import IstatistikKarti from '../components/dashboard/IstatistikKarti.jsx'
import UygunlukGrafigi from '../components/dashboard/UygunlukGrafigi.jsx'
import BakimDenetimGrafigi from '../components/dashboard/BakimDenetimGrafigi.jsx'
import HizliIslemler from '../components/dashboard/HizliIslemler.jsx'
import GuvenlikUyarilariTablosu from '../components/dashboard/GuvenlikUyarilariTablosu.jsx'
import YaklasanIslemlerTablosu from '../components/dashboard/YaklasanIslemlerTablosu.jsx'
import SonSistemHareketleri from '../components/dashboard/SonSistemHareketleri.jsx'
import { uygunlukAciklamalari, operasyonSayilari, guvenlikUyarilari, yaklasanIslemler, sistemHareketleri } from '../utils/dashboardOrnekVerileri.js'
import { ornekAsansorleriGetir } from '../utils/asansorOrnekVerileri.js'
import { asansorIstatistikleriniHesapla, uygunlukSecenekleri } from '../utils/asansorKayitlari.js'
import { tarihBicimle } from '../utils/dashboardTarih.js'

// Kartlar ve halka grafiği aynı toplamı kullanır. Tarih aralığı aylık performans grafiğini günceller.
export default function DashboardSayfasi({ sayfaAc }) {
  const [aySayisi, aySayisiAyarla] = useState(6)
  const tarih = new Date()
  const sayilar = asansorIstatistikleriniHesapla(ornekAsansorleriGetir(tarih))
  const { toplam } = sayilar
  const uygunlukDurumlari = uygunlukSecenekleri
    .filter(({ id }) => uygunlukAciklamalari[id] || sayilar[id] > 0)
    .map(({ id, ...durum }) => ({ ...durum, adet: sayilar[id], aciklama: uygunlukAciklamalari[id] ?? 'Değerlendirme bekleyen asansörler' }))

  return (
    <div className="dashboard" data-testid="dashboard-sayfasi">
      <section className="dashboard-ust">
        <div>
          <h1>Güvenlik ve Operasyon Genel Bakışı</h1>
          <p>Asansör güvenliği, bakım planları ve denetimler. Operasyon verileri örnektir.</p>
        </div>
        <div className="dashboard-filtreler">
          <span className="dashboard-tarih"><span aria-hidden="true">▣</span> {tarihBicimle(tarih)}</span>
          <select aria-label="Performans grafiği tarih aralığı" value={aySayisi}
            onChange={(olay) => aySayisiAyarla(Number(olay.target.value))} data-testid="dashboard-tarih-araligi">
            {[3, 6, 12].map((ay) => <option key={ay} value={ay}>Son {ay} Ay</option>)}
          </select>
          <button type="button" className="panel-ana-dugme" onClick={() => sayfaAc('raporlar')} data-testid="dashboard-rapor">
            <span aria-hidden="true">▤</span> Rapor Görüntüle
          </button>
        </div>
      </section>

      <div className="dashboard-kartlar">
        <IstatistikKarti ad="Toplam Asansör" adet={toplam} simge="▥" renk="slate" aciklama="Sistemde kayıtlı toplam asansör sayısı" />
        {uygunlukDurumlari.map((durum) => <IstatistikKarti key={durum.ad} {...durum} toplam={toplam} />)}
      </div>
      <div className="dashboard-kartlar">
        {operasyonSayilari.map(({ id, ...durum }) => <IstatistikKarti key={durum.ad} {...durum} adet={id ? sayilar[id] : durum.adet} />)}
      </div>
      <div className="dashboard-grafikler">
        <UygunlukGrafigi durumlar={uygunlukDurumlari} toplam={toplam} />
        <BakimDenetimGrafigi tarih={tarih} aySayisi={aySayisi} />
      </div>
      <HizliIslemler sayfaAc={sayfaAc} />
      <GuvenlikUyarilariTablosu kayitlar={guvenlikUyarilari} tarih={tarih} tumunuAc={() => sayfaAc('denetim', 'Güvenlik Uyarıları')} />
      <div className="dashboard-alt">
        <YaklasanIslemlerTablosu kayitlar={yaklasanIslemler} tarih={tarih} takvimAc={() => sayfaAc('takvim')} />
        <SonSistemHareketleri hareketler={sistemHareketleri} />
      </div>
    </div>
  )
}
