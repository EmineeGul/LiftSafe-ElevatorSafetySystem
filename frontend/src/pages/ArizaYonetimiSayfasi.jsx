import { useMemo, useState } from 'react'
import { useEffect, useRef } from 'react'
import { useListeleme, useVeri } from '../hooks/useBakimListeleme.js'
import { arizaServisi } from '../services/ArizaServisi.js'
import { oncelikler } from '../components/bakim/BakimFiltreleri.jsx'
import Sayfalama from '../components/asansor/Sayfalama.jsx'
import '../styles/bakim-yonetimi.css'
import '../styles/ariza-yonetimi.css'

const turler = {
  KAPI_VE_KABIN_SISTEMLERI: 'Kapı ve Kabin Sistemleri',
  ELEKTRIK_VE_KONTROL_SISTEMLERI: 'Elektrik ve Kontrol Sistemleri',
  MEKANIK_SISTEMLER: 'Mekanik Sistemler',
  TAHRIK_VE_FREN_SISTEMLERI: 'Tahrik ve Fren Sistemleri',
  ACIL_DURUM_SISTEMLERI: 'Acil Durum Sistemleri', DIGER: 'Diğer',
}
const durumlar = { MUDAHALE_BEKLIYOR: 'Müdahale Bekleyen', MUDAHALE_EDILIYOR: 'Müdahale Ediliyor',
  COZUMLENDI: 'Çözümlenen', IPTAL_EDILDI: 'İptal Edilen' }
const sekmeler = { '': 'Tüm Arızalar', ACIK: 'Açık Arızalar', ...durumlar }
const renkler = ['#008c83','#08283d','#64748b','#d97706','#dc2626','#93c5fd']
const ilk = { sayfa: 1, boyut: 10, sira: 'tarih', yon: 'DESC' }
const pasif = 'Henüz kullanıma açık değil.'
const tarih = new Intl.DateTimeFormat('tr-TR', { dateStyle:'short', timeStyle:'short', timeZone:'Europe/Istanbul' })

function sure(saniye) {
  if (saniye == null) return '—'
  if (saniye < 60) return Math.round(saniye) + ' sn'
  const dk = Math.floor(saniye / 60)
  return (dk >= 60 ? Math.floor(dk / 60) + ' sa ' : '') + dk % 60 + ' dk'
}

function Bekleme({ sonuc }) {
  return sonuc.hata ? <div className="bm-satir" role="alert">{sonuc.hata}
    <button onClick={sonuc.tekrar}>Yeniden Dene</button></div> : <p className="bm-bos" role="status">Yükleniyor…</p>
}

function Aylik({ api }) {
  const [ay, sec] = useState(6)
  const sonuc = useVeri(api, '/aylik?ay=' + ay)
  const aylar = sonuc.veri?.[0]
  const max = Math.max(0, ...(aylar ?? []).flatMap(a => [a.bildirilen, a.cozumlenen]))
  return <section className="panel-kutu">
    <div className="bm-satir"><h2>Aylık Arıza ve Çözüm Performansı</h2>
      <select className="bm-sag" aria-label="Grafik dönemi" value={ay} onChange={e => sec(Number(e.target.value))}>
        {[3,6,12].map(n => <option key={n} value={n}>Son {n} ay</option>)}
      </select>
    </div>
    {!aylar ? <Bekleme sonuc={sonuc} /> : !max ? <p className="bm-bos">Bu dönemde bildirim veya çözüm yok.</p> :
      <div className="bm-grafik">
        <div className="bm-aciklama"><span><i className="planlanan" />Bildirilen</span><span><i className="tamamlanan" />Çözümlenen</span></div>
        <div className="bm-aylar" style={{ minWidth: ay * 60 }}>{aylar.map(a =>
          <div key={a.ay}>
            <div className="bm-cubuklar">{[a.bildirilen,a.cozumlenen].map((n,i) =>
              <div key={i} className={i ? 'tamamlanan' : 'planlanan'} style={{ height: n/max*100+'%' }}><span>{n}</span></div>)}</div>
            {new Date(a.ay).toLocaleDateString('tr-TR',{ month:'short',year:'2-digit',timeZone:'UTC' })}
          </div>)}</div>
      </div>}
  </section>
}

function Dagilim({ veriler }) {
  const toplam = veriler.reduce((n,v) => n + v.sayi, 0)
  let son = 0
  const dilimler = veriler.map(({sayi},i) => {
    const bas = son
    son += sayi / toplam * 100
    return renkler[i] + ' ' + bas + '% ' + son + '%'
  })
  return <section className="panel-kutu">
    <div className="bm-satir"><h2>Arıza Türlerine Göre Dağılım</h2></div>
    {!toplam ? <p className="bm-bos">Henüz arıza kaydı yok.</p> : <div className="bm-satir">
      <div className="ariza-halka" style={{ background:'conic-gradient('+dilimler.join(',')+')' }}><b>{toplam}</b></div>
      <div className="ariza-tur">{veriler.map(({tur,sayi},i) => <div key={tur}>
        <span style={{color:renkler[i]}}>●</span> {turler[tur]} <b>{sayi}</b></div>)}</div>
    </div>}
  </section>
}

function DisaAktar({ api, model }) {
  const [mesaj, bildir] = useState('')
  const [bekle, beklet] = useState(false)
  const istek = useRef(null)
  useEffect(() => {
    bildir('')
    beklet(false)
    return () => istek.current?.abort()
  }, [api, model.yollar])

  async function indir(bicim) {
    if (!bicim || bekle) return
    const kontrol = new AbortController()
    istek.current = kontrol
    beklet(true)
    bildir('')
    try {
      const dosya = await api('/disa-aktar' + model.yollar + '&bicim=' + bicim, kontrol.signal)
      if (kontrol.signal.aborted) return
      const a = document.createElement('a')
      a.href = URL.createObjectURL(dosya)
      a.download = 'arizalar.' + bicim
      a.click()
      setTimeout(() => URL.revokeObjectURL(a.href), 30000)
    } catch (e) {
      if (!kontrol.signal.aborted) bildir(e instanceof TypeError ? 'Dosya indirilemedi.' : e.message)
    } finally {
      if (!kontrol.signal.aborted) beklet(false)
    }
  }
  return <section className="ariza-aktar">
    <select aria-label="Dışa Aktar" disabled={bekle || !model.liste?.toplam} value="" onChange={e => indir(e.target.value)}>
      <option value="" disabled>{bekle ? 'Hazırlanıyor…' : model.liste?.toplam === 0 ? 'Aktarılacak kayıt yok' : '⇩ Dışa Aktar'}</option>
      <option value="xlsx">Excel (.xlsx)</option><option value="csv">CSV</option><option value="pdf">PDF</option>
    </select>
    {mesaj && <small role="alert">{mesaj}</small>}
  </section>
}

function KritikPanel({ api, model }) {
  const sonuc = useVeri(api, '?kritik=true&acik=true&boyut=10')
  const liste = sonuc.veri?.[0]
  function goster() {
    model.temizle()
    model.degistir({ kritik:true, acik:true })
    document.getElementById('ariza-sekmeler')?.scrollIntoView({block:'start'})
  }
  return <section className={'ariza-kritik ' + (liste?.toplam ? 'bm-uyari' : 'panel-kutu')}>
    <div className="bm-satir"><strong>Kritik Açık Arızalar {liste && '('+liste.toplam+')'}</strong>
      <button className="bm-sag" disabled={!liste?.toplam} onClick={goster}>Kritik Arızaları Görüntüle</button></div>
    {!liste ? <Bekleme sonuc={sonuc} /> : !liste.toplam ? <p>Kritik açık arıza yok.</p> : <>
      <p>Kritik öncelik tek başına kullanım yasağı veya güvenlik değerlendirmesi anlamına gelmez.</p>
      <ul>{liste.kayitlar.map(r => <li key={r.id}><b>{r.numara} · {r.kod}</b> {r.bina} — {r.baslik}
        <small>{r.personel || <strong className="KRITIK">⚠ Personel atanmadı</strong>}</small></li>)}</ul>
      {liste.toplam > 10 && <p>Son 10 bildirim gösteriliyor.</p>}
    </>}
  </section>
}

function ArizaOzeti({ api, ozet, dagilim, model }) {
  const { sayilar:s, performans:p } = ozet
  const kartlar = [
    ['Toplam Arıza', 'Toplam kayıt sayısı', '⚠', '', s.toplam],
    ['Açık Arızalar', 'Bekleyen ve müdahale edilen', '⚑', 'YUKSEK', s.acik],
    ['Müdahale Bekleyen', 'Müdahale başlatılmadı', '◷', 'NORMAL', s.mudahaleBekliyor],
    ['Müdahale Ediliyor', 'Aktif teknik müdahale', '⚒', 'DEVAM_EDIYOR', s.mudahaleEdiliyor],
    ['Çözümlenen', 'Başarıyla çözüldü', '✓', 'TAMAMLANDI', s.cozumlendi],
    ['Kritik Açık Arızalar', 'Öncelikli değerlendirme', '⚠', 'KRITIK', s.kritikAcik],
  ]
  return <>
    <div className="bm-kartlar">{kartlar.map(([ad,bilgi,simge,renk,n]) =>
      <button key={ad} disabled className="panel-kutu"><span aria-hidden="true" className={'bm-rozet '+renk}>{simge}</span>{ad}
        <b>{n}</b><small className={renk}>{bilgi}</small></button>)}</div>
    <div className="bm-paneller"><Aylik api={api} /><Dagilim veriler={dagilim} /></div>
    <section aria-label="Müdahale performansı" className="panel-kutu bm-kimlik">
      <div><p>Ortalama İlk Müdahale Süresi</p><b>{sure(p.ortalamaIlkMudahaleSaniye)}</b></div>
      <div><p>Ortalama Çözüm Süresi</p><b>{sure(p.ortalamaCozumSaniye)}</b></div>
      <div><p>Hedef Süreyi Aşan Açık Arızalar</p><b>{p.hedefSuresiniAsanAcik ?? 'Tanımlanmadı'}</b></div>
      <div><p>Bu Ay Tekrarlayan Arızalar</p><b>{p.buAyTekrarlayan ?? 'Tanımlanmadı'}</b></div>
    </section>
    <KritikPanel api={api} model={model} />
  </>
}

function ArizaFiltreleri({ model, secenekler }) {
  const { q, arama, ara, degistir, temizle } = model
  const aktif = q.acik ? 'ACIK' : q.durum || ''
  const durumSec = d => degistir({ durum:d === 'ACIK' ? '' : d, acik:d === 'ACIK' })
  const secimler = [
    ['asansor','Asansör',secenekler.asansorler.map(x => [String(x.id),x.ad])],
    ['tur','Arıza türü',Object.entries(turler)],
    ['oncelik','Öncelik',Object.entries(oncelikler)],
    ['durum','Durum',Object.entries(durumlar)],
    ['personel','Teknik personel',secenekler.personeller.map(x => [String(x.id),x.ad])],
    ['kaynak','Bildirim kaynağı',secenekler.kaynaklar.map(x => [x,x])],
  ]
  function sec(k,v) {
    if (k === 'durum') return durumSec(v)
    if (k === 'personel') return degistir({personel:v, atanmamis:false})
    if (k === 'oncelik') return degistir({oncelik:v, kritik:false})
    degistir({[k]:v})
  }
  const tarihler = [['baslangic','Başlangıç'],['bitis','Bitiş']]
  const etiketler = secimler.filter(([k]) => q[k]).map(([k,ad,liste]) =>
    [ad+' · '+liste.find(([id]) => id === q[k])?.[1], () => sec(k,'')])
  if (arama) etiketler.push(['Arama · '+arama, () => ara('')])
  if (q.acik) etiketler.push(['Açık arızalar', () => durumSec('')])
  if (q.kritik) etiketler.push(['Kritik', () => degistir({kritik:false})])
  if (q.atanmamis) etiketler.push(['Personel atanmamış', () => degistir({atanmamis:false})])
  tarihler.forEach(([k,ad]) => {
    if (q[k]) etiketler.push([ad+' · '+q[k], () => sec(k,'')])
  })
  return <>
    <div className="bm-sekmeler" id="ariza-sekmeler">
      {Object.entries(sekmeler).map(([k,ad]) => <button key={k} aria-pressed={aktif===k} onClick={() => durumSec(k)}>{ad}</button>)}
      <button className="bm-sag KRITIK" aria-pressed={!!q.kritik}
        onClick={() => degistir({kritik:!q.kritik,oncelik:''})}>Yalnızca Kritik Arızalar</button>
    </div>
    <section className="panel-kutu bm-filtre" aria-label="Gelişmiş filtreler">
      <div className="bm-alanlar">
        <input type="search" aria-label="Arıza ara" placeholder="Arıza no, asansör, bina, başlık veya açıklama"
          maxLength={200} value={arama} onChange={e => ara(e.target.value)} />
        {secimler.map(([k,ad,liste]) => <select key={k} aria-label={ad} value={q[k] || ''} onChange={e => sec(k,e.target.value)}>
          <option value="">{ad} · Tümü</option>
          {liste.map(([id,etiket]) => <option key={id} value={id}>{etiket}</option>)}
        </select>)}
      </div>
      <div className="bm-satir">
        {tarihler.map(([k,ad]) => <label key={k}>{ad} <input type="date" value={q[k] || ''} onChange={e => sec(k,e.target.value)} /></label>)}
        <label><input type="checkbox" checked={!!q.atanmamis} onChange={e => degistir({atanmamis:e.target.checked,personel:''})} /> Personel atanmamış</label>
        {['Hedef süreyi aşanlar','Tekrarlayan arızalar'].map(ad =>
          <label key={ad} title="Şirket politikası tanımlanmadı"><input type="checkbox" disabled /> {ad}</label>)}
        <button className="bm-sag" onClick={temizle}>Filtreleri Temizle</button>
      </div>
      {!!etiketler.length && <div className="bm-satir">{etiketler.map(([ad,kaldir]) =>
        <button key={ad} className="bm-rozet" onClick={kaldir} aria-label={ad+' filtresini kaldır'}>{ad} ×</button>)}</div>}
    </section>
  </>
}

const sutunlar = { numara:'Arıza No', kod:'Asansör / Bina', baslik:'Arıza Başlığı', tur:'Arıza Türü',
  tarih:'Bildirim Tarihi', oncelik:'Öncelik', personel:'Sorumlu Personel', sure:'Müdahale Süresi', durum:'Durum' }
const rozet = { MUDAHALE_BEKLIYOR:'NORMAL', MUDAHALE_EDILIYOR:'DEVAM_EDIYOR', COZUMLENDI:'TAMAMLANDI' }

function ArizaTablosu({ model, sirket, toplam }) {
  const { q, liste, degistir } = model
  if (model.hatali) return <p role="alert">Başlangıç tarihi bitişten sonra olamaz.</p>
  if (!liste) return <Bekleme sonuc={model} />
  return <section className="panel-kutu">
    <div className="bm-satir"><h2>Arıza Kayıtları</h2>{liste.toplam} kayıt<span className="bm-sag">Şirket kapsamı · {sirket}</span></div>
    <div className="bm-kaydir" tabIndex={0}>
      <table aria-label="Arıza kayıtları">
        <thead><tr>{Object.entries(sutunlar).map(([k,ad]) => <th key={k}>
          <button onClick={() => degistir({sira:k, yon:q.sira===k && q.yon==='ASC' ? 'DESC':'ASC'})}>
            {ad} {q.sira===k ? q.yon==='ASC' ? '↑':'↓' : '↕'}</button></th>)}<th>İşlem</th></tr></thead>
        <tbody>{liste.kayitlar.map(r => <tr key={r.id}>
          <td><strong>{r.numara}</strong></td><td>{r.kod}<small>{r.bina}</small></td>
          <td>{r.baslik}<small>{r.bildirimKaynagi}</small></td><td>{turler[r.tur]}</td>
          <td>{tarih.format(new Date(r.bildirimZamani))}</td>
          <td><span className={'bm-rozet '+r.oncelik}>{oncelikler[r.oncelik]}</span></td>
          <td>{r.personel || 'Atanmadı'}</td><td>{sure(r.ilkMudahaleSaniye)}</td>
          <td><span className={'bm-rozet '+(rozet[r.durum] || '')}>{durumlar[r.durum]}</span></td>
          <td><button disabled aria-label="Satır işlemleri" title={pasif}>⋮</button></td>
        </tr>)}</tbody>
      </table>
    </div>
    {!liste.kayitlar.length && <p className="bm-bos">{toplam ? 'Filtrelere uygun arıza bulunamadı.' : 'Henüz arıza kaydı yok.'}</p>}
    <Sayfalama {...liste} kayitAdi="Arıza" baslangic={(q.sayfa-1)*q.boyut} boyutlar={[10,25,50]}
      sayfaDegistir={sayfa => degistir({sayfa})} boyutDegistir={boyut => degistir({boyut})} />
  </section>
}

export default function ArizaYonetimiSayfasi({ token, sirket }) {
  const api = useMemo(() => arizaServisi(token), [token])
  const sonuc = useVeri(api, '/istatistikler|/tur-dagilimi|/filtre-secenekleri')
  const [ozet, dagilim, secenekler] = sonuc.veri ?? []
  const model = useListeleme(api, !!ozet, ilk)
  return <div className="bm ariza">
    <div className="bm-baslik">
      <div><h1>Arıza Yönetimi</h1><p>Arıza bildirimlerini, teknik müdahaleleri ve çözüm kayıtlarını takip edin.</p></div>
      <DisaAktar api={api} model={model} />
      <button type="button" onClick={() => { window.location.hash = '#/arizalar/yeni' }}>＋　Yeni Arıza Kaydı</button>
    </div>
    {!ozet ? <Bekleme sonuc={sonuc} /> : <>
      <ArizaOzeti api={api} ozet={ozet} dagilim={dagilim} model={model} />
      <ArizaFiltreleri model={model} secenekler={secenekler} />
      <ArizaTablosu model={model} sirket={sirket} toplam={ozet.sayilar.toplam} />
    </>}
  </div>
}
