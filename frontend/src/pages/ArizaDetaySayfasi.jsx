import { useMemo, useState } from 'react'
import { useVeri } from '../hooks/useBakimListeleme.js'
import { arizaServisi, turler } from '../services/ArizaServisi.js'
import { oncelikler } from '../components/bakim/BakimFiltreleri.jsx'
import { Bekleme, durumlar, sure, tarih } from '../components/ArizaOrtak.jsx'
import { Kart } from '../components/bakim/BakimSekmeleri.jsx'
import { useDosya } from '../components/bakim/BakimKayitlari.jsx'
import { Onizleme } from '../components/asansor/detay/DosyaGorunumu.jsx'
import '../styles/bakim-yonetimi.css'
import '../styles/ariza-yonetimi.css'

const calisma = { CALISIYOR:'Çalışıyor', CALISMIYOR:'Çalışmıyor', KISITLI_CALISIYOR:'Kısıtlı çalışıyor' }
const risk = { RISK_BILDIRILDI:'Risk bildirildi', RISK_BILDIRILMEDI:'Risk bildirilmedi' }
const zaman = an => an ? tarih.format(new Date(an)) : '—'
const yanit = deger => deger == null ? '—' : deger ? 'Evet' : 'Hayır'
const sekmeler = ['Genel Bakış', 'Müdahale Kayıtları', 'Teknik Bulgular', 'Çözüm ve Sonuç',
  'Fotoğraflar ve Belgeler', 'İşlem Geçmişi']

function Alanlar({ bilgiler }) {
  return Object.entries(bilgiler).map(([ad, deger]) =>
    <div key={ad}><p>{ad}</p>{deger ?? '—'}</div>)
}

function sureFarki(bas, son) {
  if (!bas || !son) return '—'
  const saniye = (Date.parse(son) - Date.parse(bas)) / 1000
  return saniye >= 0 ? sure(saniye) : '—'
}

function Surec({ kayit: r }) {
  const iptal = r.durum === 'IPTAL_EDILDI'
  const son = iptal ? r.iptalZamani : r.durum === 'COZUMLENDI' ? r.cozumZamani : r.sorguZamani
  // Atama ve planlama, fiili müdahale süresini başlatmaz.
  const adimlar = [
    ['Arıza bildirimi', true, r.bildirimZamani],
    ['Müdahale bekliyor', !iptal || r.mudahaleBaslangici, null, 'MUDAHALE_BEKLIYOR'],
    ['Müdahale ediliyor', r.mudahaleBaslangici, r.mudahaleBaslangici, 'MUDAHALE_EDILIYOR'],
    iptal ? ['İptal edildi', true, r.iptalZamani, 'IPTAL_EDILDI'] : ['Çözüm', r.cozumZamani, r.cozumZamani, 'COZUMLENDI']
  ]
  const gostergeler = {
    'Açık kalma süresi':sureFarki(r.bildirimZamani, son),
    'İlk müdahale süresi':sureFarki(r.bildirimZamani, r.mudahaleBaslangici),
    'Müdahale süresi':sureFarki(r.mudahaleBaslangici, son),
    'Çözüm süresi':sureFarki(r.bildirimZamani, r.cozumZamani)
  }
  return <>
    <ol className="panel-kutu bm-surec" aria-label="Arıza süreci">
      {adimlar.map(([ad, ulasildi, an, durum]) => <li key={ad} className={ulasildi ? 'bm-bitti' : undefined}
        aria-current={durum === r.durum ? 'step' : undefined}>
        {durum === r.durum ? <strong>{ad}</strong> : ad}
        {an && <small>{zaman(an)}</small>}
      </li>)}
    </ol>
    <section className="bm-kartlar" aria-label="Arıza performansı">
      {Object.entries(gostergeler).map(([ad, deger]) => <div className="panel-kutu" key={ad}>{ad}<b>{deger}</b></div>)}
      <div className="panel-kutu">Duruş süresi<b>—</b>
        <small>Duruş saatleri kaydedilmiyor. Devre dışı bırakıldı mı? {yanit(r.asansorDevreDisiBirakildi)}</small>
      </div>
    </section>
  </>
}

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

function ArizaBelgeleri({ id, api }) {
  const sonuc = useVeri(api, '/' + id + '/belgeler')
  const belgeler = sonuc.veri?.[0]
  const { getir, bekliyor, hata, onizleme, goster } = useDosya(api, id, 'belgeler')
  return <Kart ad={sekmeler[4]}>
    {!sonuc.veri ? <Bekleme sonuc={sonuc} /> : !belgeler?.length
      ? <p role="status">Arıza bildirimine fotoğraf veya belge eklenmemiş.</p>
      : belgeler.map(b => {
        // Ortak ön izleme bileşeni MIME türünü icerikTuru alanından okur.
        const dosya = { ...b, icerikTuru:b.mimeTuru }
        return <div className="bd-belge" key={b.id}>
          <span className="bm-rozet">{b.mimeTuru.split('/')[1].toUpperCase()}</span>
          <div>
            <strong>{b.dosyaAdi}</strong>
            <small>{b.boyutBayt.toLocaleString('tr-TR')} bayt · {zaman(b.yuklemeZamani)} · Yükleyen ID {b.yukleyenKullaniciId}</small>
            {b.aciklama && <p>{b.aciklama}</p>}
          </div>
          <button type="button" disabled={bekliyor} onClick={() => getir(dosya, false)}>Ön İzleme</button>
          <button type="button" disabled={bekliyor} onClick={() => getir(dosya, true)}>İndir</button>
        </div>
      })}
    {bekliyor && <p role="status">Dosya yükleniyor…</p>}
    {hata && <p role="alert">{hata}</p>}
    {onizleme && <Onizleme dosya={onizleme} kapat={() => goster(null)} />}
  </Kart>
}

const islemAdlari = {
  OLUSTURMA:'Kayıt oluşturuldu', DURUM_DEGISIKLIGI:'Durum değişti',
  PERSONEL_DEGISIKLIGI:'Personel değişti', GUNCELLEME:'Kayıt güncellendi'
}

function ArizaGecmisi({ id, api }) {
  const sonuc = useVeri(api, '/' + id + '/islem-gecmisi')
  const islemler = sonuc.veri?.[0]
  return <Kart ad={sekmeler[5]}>
    {!sonuc.veri ? <Bekleme sonuc={sonuc} /> : !islemler?.length
      ? <p role="status">Bu arızaya ait işlem kaydı bulunmuyor.</p>
      : <div className="bm-kaydir bd-gecmis" tabIndex={0}>
        <table aria-label={sekmeler[5]}>
          <thead><tr>{['İşlem zamanı', 'Kullanıcı', 'İşlem', 'Durum', 'Sorumlu personel', 'Açıklama']
            .map(ad => <th key={ad} scope="col">{ad}</th>)}</tr></thead>
          <tbody>{islemler.map(i => <tr key={i.id}>
            <td>{zaman(i.tarih)}</td><td>{i.kullanici}</td><td>{islemAdlari[i.tur] ?? i.tur}</td>
            <td>{i.oncekiDurum && i.oncekiDurum !== i.yeniDurum && durumlar[i.oncekiDurum] + ' → '}
              {durumlar[i.yeniDurum] ?? '—'}</td>
            <td>{i.oncekiDurum && i.oncekiPersonelId !== i.yeniPersonelId && (i.oncekiPersonel || 'Atanmadı') + ' → '}
              {i.yeniPersonel || 'Atanmadı'}</td>
            <td>{i.aciklama || '—'}</td>
          </tr>)}</tbody>
        </table>
      </div>}
  </Kart>
}

export default function ArizaDetaySayfasi({ id, token }) {
  const [aktif, sec] = useState(0)
  const api = useMemo(() => arizaServisi(token), [token])
  const sonuc = useVeri(api, '/' + id)
  const r = sonuc.veri?.[0]
  return <div className="bm ariza-detay">
    <div className="bm-baslik">
      <div><h1>Arıza Detayı</h1></div>
      <button type="button" onClick={() => { window.location.hash = '#/arizalar' }}>← Arıza Listesine Dön</button>
    </div>
    {!sonuc.veri ? <Bekleme sonuc={sonuc} /> : !r ? <p className="bm-bos" role="status">Arıza kaydı bulunamadı.</p> : <>
    <section className="panel-kutu bm-kimlik" aria-label="Arıza kimliği">
      <div className="bm-asansor"><div>
        <b>Kayıt ID · {r.id}</b>
        <h2>{r.baslik}</h2>
        <small>Arıza numarası · {r.numara}</small>
      </div></div>
      <Alanlar bilgiler={{ 'Asansör / Bina':r.kod + ' · ' + r.bina, 'Bildirim zamanı':zaman(r.bildirimZamani),
        'Sorumlu personel':r.personel || 'Atanmadı', Öncelik:oncelikler[r.oncelik], Durum:durumlar[r.durum] }} />
    </section>
    <Surec kayit={r} />
    </>}
    <nav className="bm-sekmeler" aria-label="Arıza detayları">
      {sekmeler.map((ad, i) => <button key={ad} type="button" aria-pressed={aktif === i}
        onClick={() => sec(i)}>{ad}</button>)}
    </nav>
    {r && aktif === 0 && <GenelBakis kayit={r} />}
    {r && aktif === 1 && <MudahaleKayitlari kayit={r} />}
    {r && aktif === 2 && <TeknikBulgular kayit={r} />}
    {r && aktif === 3 && <CozumVeSonuc kayit={r} />}
    {r && aktif === 4 && <ArizaBelgeleri key={id} id={id} api={api} />}
    {r && aktif === 5 && <ArizaGecmisi id={id} api={api} />}
  </div>
}
