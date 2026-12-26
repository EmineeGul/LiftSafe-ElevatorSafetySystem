import { Buyume, Dagilim } from '../components/PlatformGrafikleri.jsx'
import { sirketOzeti } from '../hooks/usePlatformSirketleri.js'

const kpi = [
  ['Toplam şirket', '▥'], ['Aktif şirket', '✓'], ['Toplam kullanıcı', '♙'], ['Toplam asansör', '⇅'],
  ['Aktif abonelik', '▤'], ['Aylık gelir', '₺'], ['Bekleyen tahsilat', '◷'], ['Kritik uyarılar', '△']
]
const operasyon = ['Toplam bakım', 'Tamamlanan bakım', 'Açık arıza', 'Toplam denetim', 'Geciken bakım', 'Kritik bulgu']
const ay = new Intl.DateTimeFormat('tr-TR', { month: 'short' })
const saat = zaman => zaman.toLocaleTimeString('tr-TR')
const tarih = zaman => zaman.toLocaleDateString('tr-TR', { day: 'numeric', month: 'short', year: 'numeric' })

function Gostergeler({ adlar }) {
  return <div className="sa-olcumler">{adlar.map(ad =>
    <div key={ad}>{ad}<b aria-label="Veri yok">—</b></div>)}</div>
}

function Grafik({ baslik, seriler, zaman }) {
  const aylar = Array.from({ length: 6 }, (_, i) => new Date(zaman.getFullYear(), zaman.getMonth() - 5 + i, 1))
  return <section>
    <div className="sa-satir"><h2>{baslik}</h2><small>Son 6 ay</small></div>
    {seriler.length === 3 && <Gostergeler adlar={seriler} />}
    <div className="sa-lejant">{seriler.map(ad => <span key={ad}>{ad}</span>)}</div>
    <div className="sa-grafik" role="img" aria-label={baslik + ' için aylık veri yok'}>
      <span>Aylık veriler mevcut değil</span>
    </div>
    <div className="sa-aylar">{aylar.map(d => <span key={d.getTime()}>{ay.format(d)}</span>)}</div>
  </section>
}

function Liste({ baslik, sutunlar, mesaj, satirlar }) {
  return <section>
    <h2>{baslik}</h2>
    <div className="sa-tablo"><table aria-label={baslik}>
      <thead><tr>{sutunlar.map(ad => <th key={ad}>{ad}</th>)}</tr></thead>
      <tbody>{satirlar?.length ? satirlar.map(({kod, hucreler}) => <tr key={kod}>
        {hucreler.map((deger,i) => <td key={sutunlar[i]}>{deger ?? '—'}</td>)}
      </tr>) : <tr><td colSpan={sutunlar.length}>{mesaj}</td></tr>}</tbody>
    </table></div>
  </section>
}

export default function PlatformGenelBakis({ kontrol, bekle, kayitlar, platform }) {
  const sirketler = platform?.sirketler
  const ozet = sirketOzeti(sirketler)
  const degerler = [ozet.toplam, ozet.aktif, ozet.kullanici, ozet.asansor, ozet.abonelik]
  const son = kayitlar[0]
  const durum = bekle ? 'Kontrol ediliyor…' : son.ms != null ? 'Erişilebilir' : 'Doğrulanamadı'
  return <main>
    <div className="sa-satir">
      <div><small>PLATFORM YÖNETİMİ</small>
        <h1>Platform Genel Bakış</h1>
        <p>Şirketler, abonelikler ve platform operasyonları</p>
      </div>
      <div className="sa-islemler">
        <span>{tarih(son.zaman)}</span>
        <button disabled>↓　Rapor al</button>
        <button className="sa-vurgu" onClick={kontrol} disabled={bekle}>↻　Oturumu kontrol et</button>
      </div>
    </div>
    <div className="sa-durum" role="status">
      <strong>Platform durumu</strong>
      <span>Oturum API’si　<b className={son.hata || bekle ? 'sa-sari' : ''}>{durum}</b></span>
      <span>Şirket verileri　<b className={platform ? '' : 'sa-sari'}>{platform ? 'Yüklendi' : 'Veri yok'}</b></span>
      <span>Son işlem　{saat(son.zaman)}</span>
    </div>
    <div className="sa-kpi">
      {kpi.map(([ad, ikon], i) => <section key={ad}>
        <div className="sa-satir">{ad}<i aria-hidden="true">{ikon}</i></div>
        <strong>{degerler[i]?.toLocaleString('tr-TR') ?? '—'}</strong><small>{degerler[i] == null ? 'Veri yok' : 'Platform geneli'}</small>
      </section>)}
    </div>
    <div className="sa-iki">
      <Buyume aylar={platform?.aylar} sonAy={platform?.sonAy} />
      <Dagilim sirketler={sirketler} />
    </div>
    <Grafik baslik="Aylık Gelir ve Finansal Performans" seriler={['Toplam gelir', 'Tahsilat', 'Bekleyen ödeme']} zaman={son.zaman} />
    <section><h2>Operasyonel İstatistikler</h2><Gostergeler adlar={operasyon} /></section>
    <div className="sa-iki">
      <div className="sa-kolon">
        <Liste baslik="Son Eklenen Şirketler" sutunlar={['Şirket', 'Şehir', 'Plan', 'Kullanıcı', 'Kayıt tarihi', 'Durum']}
          satirlar={sirketler?.slice(0, 5).map(s => ({ kod:s.kod, hucreler:[
            s.ad, s.sehir, s.paket, s.kullanici.kullanim, s.kayit.split('-').reverse().join('.'), s.durum
          ] }))}
          mesaj={sirketler ? 'Kayıt bulunamadı.' : 'Şirket kayıtları yüklenmedi.'} />
        <Liste baslik="Yaklaşan Abonelik Yenilemeleri" sutunlar={['Şirket', 'Plan', 'Yenileme', 'Kalan süre', 'Tutar']}
          mesaj="Yenileme bilgileri mevcut değil." />
        <section><h2>Hızlı İşlemler</h2>
          <div className="sa-islemler">
            {['＋ Şirket ekle', '＋ Abonelik oluştur', '＋ Kullanıcı ekle', '↓ Finans raporu al'].map(ad =>
              <button key={ad} disabled>{ad}</button>)}
          </div>
        </section>
      </div>
      <div className="sa-kolon">
        <section id="sa-uyari" tabIndex={-1}><h2>Platform Uyarıları</h2>
          {son.hata && <p role="alert">{son.mesaj}. Oturumu tekrar kontrol edin.</p>}
          <p>Platform uyarılarına ait veri kaynağı bulunmuyor.</p>
        </section>
        <section><h2>Sistem Sağlığı</h2>
          <dl>{[['Oturum API’si', durum], ['Son istek süresi', !bekle && son.ms != null ? son.ms + ' ms' : '—'],
            ['CPU kullanımı', '—'], ['Bellek kullanımı', '—'], ['Disk kullanımı', '—']].map(([ad, deger]) =>
              <div key={ad}><dt>{ad}</dt><dd>{deger}</dd></div>)}</dl>
        </section>
        <section><h2>İşlem Geçmişi</h2><small>Bu oturum</small>
          <ol>{kayitlar.map(({ zaman, mesaj }) => <li key={zaman.getTime()}>
            {mesaj}<small>{tarih(zaman)} · {saat(zaman)}</small>
          </li>)}</ol>
        </section>
      </div>
    </div>
  </main>
}
