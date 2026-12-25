import { useMemo, useState } from 'react'
import { useVeri } from '../hooks/useBakimListeleme.js'
import { arizaServisi, turler } from '../services/ArizaServisi.js'
import { Alanlar, ArizaUstBilgi, sureFarki } from '../components/ArizaUstBilgi.jsx'
import { Bekleme, durumlar, sure, tarih } from '../components/ArizaOrtak.jsx'
import { Kart } from '../components/bakim/BakimSekmeleri.jsx'
import ArizaBelgeleri from '../components/ArizaBelgeleri.jsx'
import '../styles/bakim-yonetimi.css'
import '../styles/ariza-yonetimi.css'

const calisma = { CALISIYOR:'Çalışıyor', CALISMIYOR:'Çalışmıyor', KISITLI_CALISIYOR:'Kısıtlı çalışıyor' }
const risk = { RISK_BILDIRILDI:'Risk bildirildi', RISK_BILDIRILMEDI:'Risk bildirilmedi' }
const zaman = an => an ? tarih.format(new Date(an)) : '—'
const yanit = deger => deger == null ? '—' : deger ? 'Evet' : 'Hayır'
const sekmeler = ['Genel Bakış', 'Müdahale Kayıtları', 'Teknik Bulgular', 'Çözüm ve Sonuç',
  'Fotoğraflar ve Belgeler', 'İşlem Geçmişi']

function GenelBakis({ kayit: r }) {
  return <section className="panel-kutu" aria-label="Genel Bakış">
    <div className="bm-satir"><h2>Genel Bakış</h2></div>
    <div className="bm-kimlik"><Alanlar bilgiler={{
      'Arıza kategorisi':turler[r.tur], 'Tespit zamanı':zaman(r.tespitZamani),
      'Bildirim kaynağı':r.bildirimKaynagi, Kanal:r.bildirimKanali, Bildiren:r.bildirenAdSoyad,
      Telefon:r.bildirenTelefon, 'E-posta':r.bildirenEposta
    }} /></div>
    <div className="bm-kimlik"><Alanlar bilgiler={{
      Açıklama:r.aciklama, 'Öncelik gerekçesi':r.oncelikGerekcesi, Belirtiler:r.belirtiler,
      'Hata kodu':r.hataKodu, 'Teknik gözlemler':r.teknikGozlemler
    }} /></div>
    <div className="bm-kimlik"><Alanlar bilgiler={{
      'Bildirilen çalışma durumu':calisma[r.bildirilenCalismaDurumu], 'Bildirilen risk':risk[r.bildirilenGuvenlikRiski],
      'Kabinde mahsur kalan var':yanit(r.kabindeMahsurKalanVar), 'Yaralanma bildirildi':yanit(r.yaralanmaBildirildi),
      'Önlemler alındı':yanit(r.guvenlikOnlemleriAlindi), 'Ek güvenlik bildirimi':r.ekGuvenlikBildirimi
    }} /></div>
    <div className="bm-kimlik"><Alanlar bilgiler={{
      'Planlanan müdahale':zaman(r.planlananMudahaleZamani), 'Tahmini süre':r.tahminiSureDakika && r.tahminiSureDakika + ' dk',
      'Teknik talimatlar':r.ekTeknikTalimatlar, 'İlişkili bakım':r.bakimNumarasi,
      ...(r.iptalGerekcesi && { 'İptal gerekçesi':r.iptalGerekcesi }),
      ...(r.cozumAciklamasi && { 'Çözüm açıklaması':r.cozumAciklamasi })
    }} /></div>
  </section>
}

function MudahaleKayitlari({ kayit: r }) {
  // Atama ve planlama, fiili müdahale kaydı oluşturmaz.
  const baslangic = r.mudahaleBaslangici
  const devam = r.durum === 'MUDAHALE_EDILIYOR'
  const iptal = r.durum === 'IPTAL_EDILDI'
  const kapanis = iptal ? r.iptalZamani : r.cozumZamani
  return <section className="panel-kutu" aria-label={sekmeler[1]}>
    <div className="bm-satir"><h2>{sekmeler[1]}</h2></div>
    <div className="bm-kimlik">
      <Alanlar bilgiler={{
        'Sorumlu personel':r.personel || 'Atanmadı',
        'Planlanan müdahale':zaman(r.planlananMudahaleZamani),
        'Tahmini süre':r.tahminiSureDakika == null ? '—' : sure(r.tahminiSureDakika * 60)
      }} />
    </div>
    {!baslangic ? <p className="bm-bos" role="status">Fiili müdahale kaydı bulunmuyor.</p> : <>
      <div className="bm-satir"><h2>Fiili müdahale</h2></div>
      <div className="bm-kimlik">
        <Alanlar bilgiler={{
          'Başlangıç zamanı':zaman(baslangic),
          'İlk müdahale süresi':sureFarki(r.bildirimZamani, baslangic),
          ...(devam ? { 'Sorgu zamanı':zaman(r.sorguZamani) } :
            { [iptal ? 'İptal zamanı' : 'Çözüm zamanı']:zaman(kapanis) }),
          [devam ? 'Geçen süre' : 'Müdahale süresi']:sureFarki(baslangic, devam ? r.sorguZamani : kapanis)
        }} />
      </div>
    </>}
  </section>
}

function TeknikBulgular({ kayit: r }) {
  // Bildirimdeki gözlemleri, teknisyen talimatlarından ayrı göster.
  const bulguVar = r.hataKodu || r.belirtiler || r.teknikGozlemler
  return <section className="panel-kutu" aria-label={sekmeler[2]}>
    <div className="bm-satir"><h2>{sekmeler[2]}</h2><span>Arıza bildirimi</span></div>
    {bulguVar ? <>
      <div className="bm-kimlik">
        <Alanlar bilgiler={{ 'Tespit zamanı':zaman(r.tespitZamani), 'Hata kodu':r.hataKodu, Belirtiler:r.belirtiler }} />
      </div>
      <div className="bm-kimlik"><Alanlar bilgiler={{ 'Teknik gözlemler':r.teknikGozlemler }} /></div>
    </> : <p className="bm-bos" role="status">Arıza bildiriminde teknik bulgu kaydedilmemiş.</p>}
    {r.ekTeknikTalimatlar && <div className="bm-kimlik">
      <Alanlar bilgiler={{ 'Ek teknik talimatlar':r.ekTeknikTalimatlar }} />
    </div>}
  </section>
}

function CozumVeSonuc({ kayit: r }) {
  // İptal, çözüm sayılmaz ve çözüm süresine dahil edilmez.
  const cozuldu = r.durum === 'COZUMLENDI'
  const iptal = r.durum === 'IPTAL_EDILDI'
  return <section className="panel-kutu" aria-label={sekmeler[3]}>
    <div className="bm-satir"><h2>{sekmeler[3]}</h2><span>{durumlar[r.durum]}</span></div>
    {cozuldu && <>
      <div className="bm-kimlik">
        <Alanlar bilgiler={{
          'Çözüm zamanı':zaman(r.cozumZamani),
          'Çözüm süresi':sureFarki(r.bildirimZamani, r.cozumZamani),
          'Müdahale süresi':sureFarki(r.mudahaleBaslangici, r.cozumZamani)
        }} />
      </div>
      <div className="bm-kimlik"><Alanlar bilgiler={{ 'Çözüm açıklaması':r.cozumAciklamasi }} /></div>
    </>}
    {iptal && <div className="bm-kimlik">
      <Alanlar bilgiler={{ 'İptal zamanı':zaman(r.iptalZamani), 'İptal gerekçesi':r.iptalGerekcesi }} />
    </div>}
    {!cozuldu && !iptal && <p className="bm-bos" role="status">Henüz çözüm kaydı bulunmuyor.</p>}
  </section>
}

const islemAdlari = {
  OLUSTURMA:'Kayıt oluşturuldu', DURUM_DEGISIKLIGI:'Durum değişti',
  PERSONEL_DEGISIKLIGI:'Personel değişti', GUNCELLEME:'Kayıt güncellendi'
}

function ArizaGecmisi({ id, api, istekId }) {
  const sonuc = useVeri(api, '/' + id + '/islem-gecmisi')
  const islemler = sonuc.veri?.[0]
  const eslesen = istekId && islemler?.find(i => i.aciklama?.endsWith('İstek: ' + istekId))
  return <Kart ad={sekmeler[5]}>
    {istekId && islemler && <p role="status">{eslesen
      ? 'Güncelleme geçmişte doğrulandı.' : 'Güncelleme kaydı geçmişte eşleştirilemedi.'}</p>}
    {!sonuc.veri ? <Bekleme sonuc={sonuc} /> : !islemler?.length
      ? <p role="status">Bu arızaya ait işlem kaydı bulunmuyor.</p>
      : <div className="bm-kaydir bd-gecmis" tabIndex={0}>
        <table aria-label={sekmeler[5]}>
          <thead><tr>{['İşlem zamanı', 'Kullanıcı', 'İşlem', 'Durum', 'Sorumlu personel', 'Açıklama']
            .map(ad => <th key={ad} scope="col">{ad}</th>)}</tr></thead>
          <tbody>{islemler.map(i => <tr key={i.id} className={i === eslesen ? 'ariza-son-islem' : undefined}>
            <td>{zaman(i.tarih)}</td><td>{i.kullanici}</td><td>{islemAdlari[i.tur] ?? i.tur}</td>
            <td>{i.oncekiDurum && i.oncekiDurum !== i.yeniDurum && durumlar[i.oncekiDurum] + ' → '}
              {durumlar[i.yeniDurum] ?? '—'}</td>
            <td>{i.oncekiDurum && i.oncekiPersonelId !== i.yeniPersonelId && (i.oncekiPersonel || 'Atanmadı') + ' → '}
              {i.yeniPersonel || 'Atanmadı'}</td>
            <td style={{ whiteSpace:'pre-wrap', overflowWrap:'anywhere' }}>{i.aciklama || '—'}</td>
          </tr>)}</tbody>
        </table>
      </div>}
  </Kart>
}

function RaporKayitlari({ api, id }) {
  const sonuc = useVeri(api, '/' + id + '/mudahale')
  const veri = sonuc.veri?.[0]
  if (!veri) return <Bekleme sonuc={sonuc} />
  return <Kart ad="Teknik kayıtlar">
    {veri.islemler.map(i => <p key={i.id}>{zaman(i.islemZamani)} · {i.aciklama} · {i.sonucNotu}</p>)}
    {veri.bulgular.map(b => <p key={'b' + b.id}>Bulgu · {b.aciklama} · {b.kapanisZamani ? 'Kapalı' : 'Açık'}</p>)}
    {veri.kontroller.map((k,i) => <p key={'k' + i}>{k.madde} · {k.uygun == null ? 'Uygulanamaz'
      : k.uygun ? 'Başarılı' : 'Başarısız'} {k.aciklama}</p>)}
  </Kart>
}

export default function ArizaDetaySayfasi({ id, token, rapor, guncelleme }) {
  const [aktif, sec] = useState(0)
  const api = useMemo(() => arizaServisi(token), [token])
  const sonuc = useVeri(api, '/' + id)
  const r = sonuc.veri?.[0]
  // Güncelleme yanıtından sonra ayrıntılar yeniden API'den okunur.
  const dogrulandi = r && guncelleme && r.surum === guncelleme.surum &&
    guncelleme.alanlar.every(([ad, beklenen]) => {
      if (ad === 'tespitZamani' || ad === 'planlananMudahaleZamani')
        return beklenen ? Date.parse(r[ad]) === Date.parse(beklenen) : !r[ad]
      return String(r[ad] ?? '').trim() === beklenen
    })
  if (rapor && r) return <div className="bm ariza-detay">
    <div className="bm-baslik">
      <h1>Çözüm Raporu · {r.numara}</h1>
      <a href={'#/arizalar/' + id}>Arıza Detayına Dön</a>
    </div>
    {r.durum === 'COZUMLENDI' ? <>
      <ArizaUstBilgi kayit={r} />
      <CozumVeSonuc kayit={r} />
      <MudahaleKayitlari kayit={r} />
      <RaporKayitlari api={api} id={id} />
    </> : <p role="alert">Çözüm raporu yalnızca çözümlenen arızalar için kullanılabilir.</p>}
  </div>
  return <div className="bm ariza-detay">
    <div className="bm-baslik">
      <div><h1>Arıza Detayı</h1></div>
      {['MUDAHALE_BEKLIYOR','MUDAHALE_EDILIYOR'].includes(r?.durum) &&
        <a className="asansor-ikincil-dugme" href={'#/arizalar/' + id + '/duzenle'}>Arıza Bilgilerini Düzenle</a>}
      {r?.durum === 'COZUMLENDI' && <a href={'#/arizalar/' + id + '/rapor'}>Çözüm Raporu</a>}
      {r && <a className="panel-ana-dugme" href={"#/arizalar/" + id + "/mudahale"}>Müdahale ve Çözüm İşlemleri</a>}
      <button type="button" onClick={() => { window.location.hash = '#/arizalar' }}>← Arıza Listesine Dön</button>
    </div>
    {!sonuc.veri ? <Bekleme sonuc={sonuc} /> : !r ? <p className="bm-bos" role="status">Arıza kaydı bulunamadı.</p> : <>
      <ArizaUstBilgi kayit={r} />
    </>}
    {guncelleme && <div className="panel-kutu ariza-kaydedildi" role="status">
      <strong>Arıza bilgileri güncellendi.</strong>
      {r && <span>{dogrulandi ? 'Sürüm ve değişen alanlar doğrulandı.' : 'Görüntülenen sürüm veya alanlar farklı.'}</span>}
      <button type="button" onClick={() => sec(5)}>İşlem Geçmişini Göster</button>
    </div>}
    <nav className="bm-sekmeler" aria-label="Arıza detayları">
      {sekmeler.map((ad, i) => <button key={ad} type="button" aria-pressed={aktif === i}
        onClick={() => sec(i)}>{ad}</button>)}
    </nav>
    {r && aktif === 0 && <GenelBakis kayit={r} />}
    {r && aktif === 1 && <MudahaleKayitlari kayit={r} />}
    {r && aktif === 2 && <TeknikBulgular kayit={r} />}
    {r && aktif === 3 && <CozumVeSonuc kayit={r} />}
    {r && aktif === 4 && <ArizaBelgeleri key={id} id={id} api={api} />}
    {r && aktif === 5 && <ArizaGecmisi istekId={guncelleme?.istekId} id={id} api={api} />}
  </div>
}
