import { useSistemIzleme, useIzlemeKaydi } from '../hooks/useSistemIzleme.js'
import { useState } from 'react'
import '../styles/sistem-izleme.css'

const yok = 'Veri Yok'
const grafikler = [
  ['CPU', '%', { cpu: 'Sistem', jvmCpu: 'JVM' }],
  ['RAM', '%', { ram: 'Kullanım' }],
  ['Disk', '%', { disk: 'Doluluk' }],
  ['Ağ', 'Mb/sn', { gelen: 'Gelen', giden: 'Giden' }],
  ['Spring Boot / JVM', 'MiB', { heap: 'Heap', nonHeap: 'Heap dışı' }],
  ['API performansı', 'ms', { ortalama: 'Ortalama', p95: 'P95 ≈' }]
]
const saat = zaman => new Date(zaman).toLocaleString('tr-TR')
const yaz = (n, birim = '') => Number.isFinite(n)
  ? (n > 0 && n < 0.01 ? '<0,01' : n.toLocaleString('tr-TR',{ maximumFractionDigits: 2 })) + birim : yok
const durum = kod => ({ UP: 'Sağlıklı', DOWN: 'Sorun var', OUT_OF_SERVICE: 'Hazır değil' })[kod] || yok

function Grafik({ ad, birim, alanlar, seri }) {
  const keys = Object.keys(alanlar)
  const values = seri.flatMap(p => keys.map(k => p.degerler[k])).filter(Number.isFinite)
  const max = birim === '%' ? 100 : Math.max(...values, 0)
  const first = seri[0]?.zaman
  const last = seri.at(-1)
  const x = t => last.zaman === first ? 250 : 6 + (t-first)/(last.zaman-first)*488
  const y = v => 136 - v/(max || 1)*128
  return <section>
    <h2>{ad}</h2>
    <div className="sa-lejant">{keys.map(k => <span key={k}>{alanlar[k]} {yaz(last?.degerler[k], ' '+birim)}</span>)}</div>
    <div className="sa-grafik">{!values.length ? <span>{yok}</span> :
      <svg viewBox="0 0 500 150" role="img" aria-label={ad + ' grafiği, üst değer ' + yaz(max,birim)}>
        {keys.map((k,i) => <g key={k} color={i ? '#569cff' : 'var(--turkuaz)'}>
          {seri.map((p,j) => {
            const v = p.degerler[k], once = seri[j-1]
            if (!Number.isFinite(v)) return null
            return <g key={p.zaman}>
              {Number.isFinite(once?.degerler[k]) && p.zaman-once.zaman <= Math.max(90000, (last.zaman-first)*2/seri.length) &&
                <line x1={x(once.zaman)} y1={y(once.degerler[k])} x2={x(p.zaman)} y2={y(v)} />}
              <circle cx={x(p.zaman)} cy={y(v)} r="2" fill="currentColor">
                <title>{saat(p.zaman)} · {alanlar[k]} {yaz(v,' '+birim)}</title>
              </circle>
            </g>
          })}
        </g>)}
      </svg>}</div>
    {!!values.length && <div className="sa-aylar"><span>{saat(first)}</span><span>{saat(last.zaman)}</span></div>}
  </section>
}

function Tablo({ ad, baslik, satirlar = [], uyari }) {
  const alanlar = baslik.split('|')
  return <section id={uyari ? 'sa-uyari' : undefined} tabIndex={uyari ? -1 : undefined}>
    <h2>{ad}</h2>
    <div className="sa-tablo"><table aria-label={ad}>
      <thead><tr>{alanlar.map(a => <th key={a}>{a}</th>)}</tr></thead>
      <tbody>{satirlar.length ? satirlar.map((satir, i) => <tr key={i}>
        {satir.map((deger, j) => <td key={j}>{deger}</td>)}
      </tr>) : <tr><td colSpan={alanlar.length}>{yok}</td></tr>}</tbody>
    </table></div>
  </section>
}

function Ozet({ ad, alanlar, bos = yok, veri = [] }) {
  return <section><h2>{ad}</h2><div className="sa-olcumler">
    {alanlar.split('|').map((a,i) => <div key={a}>{a}<b>{veri[i] ?? bos}</b></div>)}
  </div></section>
}

const tarih = t => t && Number.isFinite(new Date(t).getTime()) ? saat(t) : yok
const etiket = s => ({
  SUCCESS: 'Başarılı', FAILED: 'Başarısız', FAILURE: 'Başarısız', UNSTABLE: 'Kararsız',
  IN_PROGRESS: 'Sürüyor', ABORTED: 'İptal', PAUSED_PENDING_INPUT: 'Onay bekliyor',
  NOT_EXECUTED: 'Çalışmadı', SKIPPED: 'Atlanan var', NOT_BUILT: 'Derlenmedi',
  PENDING: 'Bekliyor', IGNORED: 'Yoksayıldı', OUT_OF_ORDER: 'Sıra dışı',
  MISSING_SUCCESS: 'Dosya eksik', FUTURE_SUCCESS: 'İleri sürüm', BASELINE: 'Başlangıç'
})[s] || yok
const kapsam = c => [c?.LINE,c?.BRANCH,c?.METHOD].map(v => Number.isFinite(v)
  ? <span className="si-kapsam">{yaz(v,'%')}<meter min="0" max="100" value={v} aria-label="Kapsam yüzdesi" /></span> : yok)

function IzlemeDetay({ detay, m, baglanti }) {
  const { db, flyway, ci, github, kalite } = detay || {}
  const builds = ci?.rows || []
  const son = builds[0]
  const gecisler = flyway?.rows || []
  const tarihler = gecisler.filter(r => r.date).map(r => new Date(r.date).getTime())
  const grup = kalite?.groups || {}
  const testler = ['Birim','Entegrasyon','Selenium'].map(ad => {
    const g = grup[ad]
    return [ad === 'Birim' ? 'JUnit · Birim' : ad, yaz(g?.passed), yaz(g?.failed), yaz(g?.skipped), tarih(g?.time)]
  })
  return <>
    <Ozet ad="PostgreSQL" alanlar="Bağlantı|İstemci / kapasite|Veritabanı|Ort. sorgu|Aktif > 1 sn|Bekleyen kilit|Ölçüm sorgusu"
      veri={[baglanti, db?.capacity != null ? yaz(db.clients)+' / '+yaz(db.capacity) : yok, yaz(db?.size,' MiB'),
        yaz(db?.avg,' ms'),yaz(db?.slow),yaz(db?.waiting),yaz(db?.probe,' ms')]} />
    <div className="si-grid">
      <Ozet ad="HikariCP" veri={[...[m.aktif,m.bos,m.bekleyen,m.limit,db?.timeouts].map(n => yaz(n)),yaz(db?.wait,' ms')]}
        alanlar="Aktif|Boşta|Bekleyen|Üst sınır|Zaman aşımı|Ort. edinme" />
      <Ozet ad="Flyway" alanlar="Şema sürümü|Son geçiş|Bekleyen|Başarılı|Başarısız|Doğrulama"
        veri={[flyway?.version,tarihler.length ? tarih(Math.max(...tarihler)) : yok,flyway?.pending,flyway?.passed,flyway?.failed,
          flyway?.valid == null ? yok : flyway.valid ? 'Geçerli' : 'Geçersiz']} />
    </div>
    <Tablo ad="Flyway geçişleri" baslik="Sürüm|Durum|Uygulanma|Süre"
      satirlar={gecisler.map(r => [r.version,etiket(r.state),tarih(r.date),yaz(r.duration,' ms')])} />
    <Ozet ad="LiftSafe-CI-CD · Son çalışma" alanlar="Pipeline|Build|Test|Deploy|Süre|Pipeline başarısı¹"
      veri={[etiket(son?.pipeline),etiket(son?.build),etiket(son?.test),etiket(son?.deploy),yaz(son?.duration,' ms'),yaz(ci?.rate,'%')]} />
    <Tablo ad="Build geçmişi" baslik="No|Tarih|Dal|Commit|Pipeline|Build|Test|Deploy|Süre|Tetikleyici"
      satirlar={builds.map(b => [b.number,tarih(b.date),b.branch || yok,b.commit || yok,etiket(b.pipeline),
        etiket(b.build),etiket(b.test),etiket(b.deploy),yaz(b.duration,' ms'),b.trigger || yok])} />
    <div className="sa-iki">
      <Tablo ad="Son pipeline aşamaları" baslik="Aşama|Durum|Süre"
        satirlar={son?.stages?.map(s => [s.name,etiket(s.status),yaz(s.duration,' ms')])} />
      <Ozet ad="GitHub ve webhook" alanlar="Depo|Webhook|Son teslim|HTTP sonucu|Jenkins tetikleyicisi"
        veri={[github?.repo,github?.active == null ? yok : github.active ? 'Açık' : 'Kapalı',
          tarih(github?.date),github?.code,son?.trigger]} />
    </div>
    <Tablo ad="Quality Dashboard · Yerel XML raporları" baslik="Test grubu|Başarılı|Başarısız|Atlanan|Son rapor" satirlar={testler} />
    <Ozet ad="JaCoCo · Yerel kapsam" alanlar="Satır|Dal|Metot|Rapor tarihi"
      veri={[...kapsam(kalite?.coverage),Object.keys(kalite?.coverage || {}).length ? tarih(kalite.time) : yok]} />
    <Tablo ad="Kalite eğilimi · Son altı Jenkins çalışması" baslik="No|Başarılı|Başarısız|Atlanan|Satır|Dal|Metot"
      satirlar={[...builds].reverse().map(b => [b.number,yaz(b.passed),yaz(b.failed),yaz(b.skipped),...kapsam(b.coverage)])} />
    <small>¹ Son altı çalışmada tamamlanan pipeline sonuçları kullanılır. Yerel raporlar Jenkins sonuçlarına eklenmez.</small>
  </>
}
export default function SistemIzleme({ token, cikisYap }) {
  const [sure, sureSec] = useState(60)
  const [aralik, aralikSec] = useState(0)
  const [ortam, ortamSec] = useState('mevcut')
  const { veri, detay, sayac, bekle, hata, yenile } = useSistemIzleme(token, cikisYap, sure, ortam, aralik)
  const [filtre, sec] = useState({ seviye: '', servis: '', grupla: true, sayfa: 0 })
  const degistir = alan => sec(eski => ({ ...eski, sayfa: 0, ...alan }))
  const op = useIzlemeKaydi(token, cikisYap, aralik, sayac, 'operasyon?dakika=' + sure)
  const log = useIzlemeKaydi(token, cikisYap, aralik, sayac, 'loglar?' + new URLSearchParams({ dakika: sure, ...filtre }))
  function raporAl() {
    const rapor = { ortam, dakika: sure, olusturma: new Date().toISOString(), metrikler: veri ?? null,
      detay: detay ?? null, operasyon: op.veri, logFiltresi: filtre, gorunenLogSayfasi: log.veri ?? null }
    const link = document.createElement('a')
    link.href = URL.createObjectURL(new Blob([JSON.stringify(rapor, null, 2)], { type: 'application/json' }))
    link.download = 'LiftSafe-Sistem-' + op.veri.time + '.json'
    link.click()
    setTimeout(() => URL.revokeObjectURL(link.href), 1000)
  }
  const m = veri?.son || {}, api = veri?.api || {}
  const kpi = [
    ['Çalışma süresi', yaz(m.uptime,' sn')], ['API yanıt süresi', yaz(api.ortalama,' ms')],
    ['Hata oranı (5xx)', yaz(api.hataOrani,'%')], ['API isteği', yaz(api.adet)],
    ['CPU kullanımı', yaz(m.cpu,'%')], ['RAM kullanımı', yaz(m.ram,'%')],
    ['Disk doluluğu', yaz(m.disk,'%')], ['Aktif bağlantılar', yaz(m.aktif)]
  ]
  const zaman = veri ? saat(veri.zaman) : yok
  return <main className="si">
    <div className="sa-satir">
      <div><small>PLATFORM YÖNETİMİ</small><h1>Sistem İzleme</h1></div>
      <div className="sa-islemler">
        <label>Ortam<select value={ortam} onChange={e => ortamSec(e.target.value)}>
          <option value="mevcut">Mevcut ortam</option><option disabled>Diğer ortamlar · Yapılandırılmadı</option></select></label>
        <label>Tarih aralığı<select value={sure} onChange={e => { sureSec(+e.target.value); degistir({}) }}>
          <option value="15">Son 15 dakika</option><option value="60">Son 1 saat</option>
          <option value="1440">Son 24 saat</option><option value="10080">Son 7 gün</option>
        </select></label>
        <label>Otomatik yenileme<select value={aralik} onChange={e => aralikSec(+e.target.value)}>
          <option value="0">Kapalı</option><option value="30">30 saniye</option><option value="60">1 dakika</option>
        </select></label>
        <button disabled={!op.veri || bekle} onClick={raporAl}>Sistem Raporu Al</button>
        <button className="sa-vurgu" disabled={bekle} onClick={yenile}>{bekle ? 'Yenileniyor…' : '↻ Yenile'}</button>
      </div>
    </div>
    {hata && <div role="alert">Sistem ölçümleri alınamadı. Yeniden deneyin.</div>}
    <section className="si-saglik">
      <div className="sa-satir"><h2>Genel sistem sağlığı</h2><strong data-state={veri?.saglik}>{durum(veri?.saglik)}</strong></div>
      <p>Spring Boot ve PostgreSQL · Son ölçüm {zaman} · İlk örnek {veri ? saat(veri.baslangic) : yok}</p>
      <div className="sa-olcumler">
        <div>Canlı thread<b>{yaz(m.thread)}</b></div>
        <div>Toplam GC<b>{yaz(m.gc)}</b></div>
        <div>Toplam GC süresi<b>{yaz(m.gcMs,' ms')}</b></div>
      </div>
    </section>
    <div className="sa-kpi">{kpi.map(([ad,deger],i) => <section key={ad}>
      <div className="sa-satir">{ad}<i aria-hidden="true">{['◷','↔','%','⇄','▦','▤','◉','⇆'][i]}</i></div>
      <strong>{deger}</strong>
    </section>)}</div>
    <Tablo ad="Servis durumları" baslik="Servis|Durum|Son kontrol"
      satirlar={['Spring Boot','PostgreSQL','Jenkins','GitHub','Webhook'].map(ad =>
        [ad, ({ Jenkins: detay?.ci && 'Erişildi', GitHub: detay?.github?.repo && 'Erişildi',
          Webhook: detay?.github?.active == null ? yok : detay.github.active ? 'Açık' : 'Kapalı' })[ad] || durum(veri?.servisler[ad]),
          ad === 'Webhook' ? tarih(detay?.github?.date) : veri?.servisler[ad] ? zaman : yok])} />
    <div className="si-grid">{grafikler.map(([ad,birim,alanlar]) =>
      <Grafik key={ad} {...{ad,birim,alanlar}} seri={veri?.seri || []} />)}</div>
    <Ozet ad="API gecikmesi · Yaklaşık yüzdelikler" alanlar="P50|P95|P99"
      veri={[api.p50,api.p95,api.p99].map(n => yaz(n,' ms'))} />
    <Tablo ad="HTTP durum dağılımı" baslik="HTTP kodu|İstek sayısı|Pay"
      satirlar={Object.entries(api.durumlar || {}).map(([kod,n]) => [kod,yaz(n),yaz(100*n/api.adet,'%')])} />
    <Tablo ad="Modül bazlı API performansı" baslik="Modül|İstek|Ortalama (ms)|≈ P50|≈ P95|≈ P99|5xx oranı"
      satirlar={Object.entries(veri?.moduller || {}).map(([ad,a]) =>
        [ad,yaz(a.adet),yaz(a.ortalama),yaz(a.p50),yaz(a.p95),yaz(a.p99),yaz(a.hataOrani,'%')])} />
    <IzlemeDetay detay={detay} m={m} baglanti={durum(veri?.servisler.PostgreSQL)} />
    {(op.hata || log.hata) && <div role="alert">Bazı izleme kayıtları alınamadı.</div>}
    <Operasyon data={op.veri} log={log.veri} {...{ filtre, degistir }} />
  </main>
}




const seviyeAdi = { ERROR: 'Hata', WARN: 'Uyarı', INFO: 'Bilgi' }
const yedekDurum = kod => ({ SUCCESS: 'Başarılı', FAILED: 'Başarısız', SKIPPED: 'Atlandı', RUNNING: 'Sürüyor' })[kod] || yok
const ayar = durum => durum == null ? yok : durum ? 'Yapılandırıldı' : 'Yapılandırılmadı'

function Operasyon({ data, log, filtre, degistir }) {
  const sayfa = log?.page ?? 0
  const seri = data?.availability || []
  const olcum = seri.reduce((n,p) => n + p.samples, 0)
  const oran = olcum ? seri.reduce((n,p) => n + (p.percent ?? 0)*p.samples, 0)/olcum : null
  const esikler = Object.entries(data?.limits || {}).map(([ad,n]) => ad.toUpperCase()+' ≥ '+yaz(n)+(ad==='p95'?' ms':'%'))
  return <>
    <div className="si-grid">
      <Tablo ad="Güvenlik olayları" baslik="Zaman|Olay türü|Modül"
        satirlar={data?.security.map(e => [tarih(e.time),e.kind,e.service])} />
      <Tablo ad="Şirket bazlı kaynak kullanımı" baslik="Şirket|İstek|Ort. (ms)|5xx|Dosyalar (MiB)"
        satirlar={data?.companies.map(c => [c.code,yaz(c.calls),yaz(c.avg),yaz(c.errors,'%'),yaz(c.bytes == null ? null : c.bytes/1048576)])} />
    </div>
    <div className="si-log">
      <div className="sa-islemler">
        <label>Seviye<select value={filtre.seviye} onChange={e => degistir({ seviye: e.target.value })}>
          <option value="">Tümü</option>
          {Object.entries(seviyeAdi).map(([k,v]) => <option key={k} value={k}>{v}</option>)}
        </select></label>
        <label>Servis<select value={filtre.servis} onChange={e => degistir({ servis: e.target.value })}>
          <option value="">Tümü</option>
          {[...new Set([...(log?.services || []),filtre.servis])].filter(Boolean).map(k => <option key={k}>{k}</option>)}
        </select></label>
        <label><input type="checkbox" checked={filtre.grupla} onChange={e => degistir({ grupla: e.target.checked })} />Tekrarları grupla</label>
      </div>
      <Tablo ad="Teknik loglar" baslik="Son kayıt|Seviye|Servis|Olay türü|Adet"
        satirlar={log?.rows.map(e => [tarih(e.time),seviyeAdi[e.level],e.service,e.kind,e.count])} />
      <div className="sa-satir">
        <small>{log?.total ? (sayfa+1)+' / '+Math.ceil(log.total/10)+' sayfa' : yok}</small>
        <div className="sa-islemler">
          <button disabled={!sayfa} onClick={() => degistir({ sayfa: sayfa-1 })}>Önceki</button>
          <button disabled={!log || (sayfa+1)*10 >= log.total} onClick={() => degistir({ sayfa: sayfa+1 })}>Sonraki</button>
        </div>
      </div>
    </div>
    <Tablo uyari ad="Sistem uyarıları" baslik="Başlangıç|Önem|Kaynak|Etkin uyarı"
      satirlar={data?.alerts.map(e => [tarih(e.time),seviyeAdi[e.level],e.service.toUpperCase(),e.kind])} />
    <div className="si-grid">
      <section>
        <div className="sa-satir"><h2>Erişilebilirlik</h2><strong>{yaz(oran,'%')}</strong></div>
        <div className="si-uptime" aria-label="Ölçülen örneklerde erişilebilirlik">
          {seri.map(p => <span key={p.time} title={tarih(p.time)+' · '+yaz(p.percent,'%')+' · '+p.samples+' ölçüm'}
            className={p.percent == null ? '' : p.percent === 100 ? 'tam' : p.percent === 0 ? 'kesik' : 'kismi'} />)}
        </div>
        {!!seri.length && <div className="sa-aylar"><span>{tarih(seri[0].time)}</span><span>{tarih(data.time)}</span></div>}
        <p>Yeşil sağlıklı, turuncu kısmi, kırmızı kesinti, gri ölçüm yok. Oran yalnızca alınan {olcum} örneği kapsar.</p>
      </section>
      <Tablo ad="Kesinti geçmişi" baslik="Servis|İlk gözlem|Sonuç|Süre"
        satirlar={data?.incidents.map(i => [i.service,tarih(i.start),i.status,i.end ? yaz((i.end-i.start)/1000,' sn') : yok])} />
    </div>
    <div className="si-grid">
      <Tablo ad="Yedekleme ve kurtarma" baslik="Zaman|Yedek|Bütünlük|Geri yükleme testi"
        satirlar={data?.backups.map(b => [tarih(b.time),yedekDurum(b.status),yedekDurum(b.integrity),yedekDurum(b.restoreTest)])} />
      <Tablo ad="Teknik hareketler" baslik="Zaman|Servis|Hareket"
        satirlar={data?.changes.map(e => [tarih(e.time),e.service,({UP:'Hazır',DOWN:'Kesinti',OUT_OF_SERVICE:'Hazır değil',UNKNOWN:'Bilinmiyor'})[e.kind] || e.kind])} />
    </div>
    <Ozet ad="İzleme yapılandırması" alanlar="İzleme başlangıcı|Uygulama logları|Metrik eşikleri|Jenkins|GitHub|Webhook|Yedek izleme|Depolama ölçümü"
      veri={[tarih(data?.start),ayar(data?.appLogs),esikler.join(' · ') || ayar(data && false),ayar(data?.jenkinsConfigured),
        ayar(data?.githubConfigured),ayar(data?.webhookConfigured),ayar(data?.backupConfigured),tarih(data?.storageTime)]} />
  </>
}
