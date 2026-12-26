import { useMemo } from 'react'
import { apiAdresi } from '../services/KimlikDogrulamaServisi.js'
import { useListeleme, useVeri } from '../hooks/useBakimListeleme.js'
import DisaAktar from '../components/DisaAktar.jsx'
import { Bekleme } from '../components/ArizaOrtak.jsx'
import BakimPerformansGrafigi from '../components/bakim/BakimPerformansGrafigi.jsx'
import Sayfalama from '../components/asansor/Sayfalama.jsx'
import { bakimTarihiBicimle as tarih } from '../utils/asansorKayitlari.js'
import '../styles/bakim-yonetimi.css'
import '../styles/ariza-yonetimi.css'
import '../styles/denetim.css'

const adlar = { TOPLAM:'Tüm Denetimler', PLANLANDI:'Planlanan', DEVAM_EDIYOR:'Devam Eden',
  TAMAMLANDI:'Tamamlanan', GECIKEN:'Geciken', IPTAL_EDILDI:'İptal Edilen', UYARI:'Öncelikli Uyarılar', TARIHLER:'Asansör Tarihleri' }
const ilk = { sayfa:1, boyut:10, tarih:'planlanan', durum:'', kod:'', tur:'', personel:'', sonuc:'', baslangic:'', bitis:'' }
const simgeler = ['◇','▣','◷','✓','⚠','⊘']
const bilgiler = ['Denetim kaydı','Planlandı','Devam ediyor','Tamamlandı','Açık ve tarihi geçmiş','İptal edildi']

function Dagilim({ dagilim }) {
  const gruplar = Object.entries(dagilim)
  const toplam = gruplar.reduce((n,[,sayi]) => n+sayi,0)
  const renk = i => ['#00966b','#e56915','#cf3535'][i] ?? 'hsl(' + (177+i*137)%360 + ' 65% 36%)'
  let son = 0
  const dilimler = gruplar.map(([,sayi],i) => {
    const bas = son
    son += sayi/toplam*100
    return renk(i)+' '+bas+'% '+son+'%'
  })
  return <section className="panel-kutu">
    <div className="bm-satir"><h2>Tamamlanan Denetimlerin Sonuç Dağılımı</h2></div>
    <div className="bm-satir">
      <div className="ariza-halka" style={toplam ? { background:'conic-gradient('+dilimler.join(',')+')' } : {}}>
        <b>{toplam || '—'}</b>
      </div>
      {toplam ? <div className="ariza-tur">{gruplar.map(([ad,n],i) =>
        <div key={ad}><span style={{ color:renk(i) }}>●</span> {ad} <b>{n} ({(n/toplam).toLocaleString('tr-TR',{ style:'percent', maximumFractionDigits:1 })})</b></div>)}</div> : 'Teknik sonuç verisi yok.'}
    </div>
  </section>
}

import YeniDenetimPlanlamaSayfasi from './YeniDenetimPlanlamaSayfasi.jsx'

export function useDenetimApi(token, cikisYap) {
  return useMemo(() => async (yol, signal, govde) => {
    const belge = govde instanceof FormData
    const yanit = await fetch(apiAdresi+'/api/denetimler'+yol, {
      method:govde ? 'POST' : 'GET', body:belge ? govde : JSON.stringify(govde),
      headers:{ Authorization:'Bearer '+token, ...(govde && !belge ? {'Content-Type':'application/json'} : {}) }, signal:AbortSignal.any([signal,AbortSignal.timeout(25000)])
    })
    if (yanit.status === 401) cikisYap()
    if (!yanit.ok && govde) {
      const hata = await yanit.json().catch(()=>null)
      if (yol==='') {
        const mesaj = Object.values(hata?.alanlar || {}).join(' ') || hata?.mesaj ||
          (yanit.status===403 ? 'Denetim planlama yetkiniz yok.' : 'Denetim kaydedilemedi.')
        throw Object.assign(Error(mesaj), { durum:yanit.status })
      }
      throw Error(hata?.mesaj || (belge ? 'Belge doğrulanamadı. Dosyayı ve erişim yetkinizi kontrol edin.' : 'Müsaitlik doğrulanamadı. Seçimleri kontrol edin.'))
    }
    if (!yanit.ok) throw Error(yanit.status === 403 ? 'Denetimleri görüntüleme yetkiniz yok.' : 'Denetimler alınamadı.')
    if (yanit.status === 204) throw Error('Aktarılacak kayıt yok.')
    return yol.startsWith('/disa-aktar?') ? yanit.blob() : yanit.json()
  }, [token,cikisYap])
}

export default function DenetimListesi({ bakimApi, asansorApi, planlama, token, cikisYap, sirket, yonetici }) {
  const api = useDenetimApi(token, cikisYap)
  const sonuc = useVeri(api,yonetici && '/ozet')
  const ozet = sonuc.veri?.[0]
  const model = useListeleme(api,!!ozet && !planlama,ilk)
  if (!yonetici) return <p role="alert">Denetimleri görüntüleme yetkiniz yok.</p>
  if (planlama) return ozet ? <YeniDenetimPlanlamaSayfasi {...{ api, bakimApi, asansorApi, ozet }} /> : <Bekleme sonuc={sonuc} />
  return <div className="bm denetim">
    <div className="bm-baslik"><div><h1>Güvenlik Denetimleri</h1>
      <p>Denetimlerin durumunu, teknik sonuçlarını ve açık bulgularını takip edin.</p></div>
      <DisaAktar api={api} model={model} dosyaAdi={model.q.durum==='TARIHLER' ? 'asansor-tarihleri' : 'denetimler'} />
      <button onClick={() => { window.location.hash = '#/denetimler/yeni' }}>＋ Yeni Denetim Planla</button>
    </div>
    {ozet ? <Liste {...{ ozet, model, sirket, yonetici }} /> : <Bekleme sonuc={sonuc} />}
  </div>
}

function Liste({ ozet, model, sirket, yonetici }) {
  const { sayilar, aylar, uyarilar } = ozet
  const { q, degistir, ara, arama, temizle } = model
  const aktif = q.durum || 'TOPLAM'
  const eski = aktif === 'TARIHLER'
  function sec(durum, kod='') {
    ara('')
    degistir({ ...ilk, boyut:q.boyut, arama:'', durum:durum==='TOPLAM' ? '' : durum, kod })
  }
  const filtreler = [['kod','Tüm asansörler',ozet.kodlar],['tur','Denetim türü',ozet.turler],
    ['personel','Sorumlu personel',ozet.personeller],['sonuc','Teknik sonuç',Object.keys(ozet.dagilim)]]
  return <>
    <div className="bm-kartlar">{Object.keys(adlar).slice(0,6).map((k,i) =>
      <button key={k} className="panel-kutu" aria-pressed={aktif===k} onClick={() => sec(k)}>
        <span className={'bm-rozet '+(k==='GECIKEN' ? 'KRITIK' : k)}>{simgeler[i]}</span>{adlar[k]}
        <b>{sayilar[k] ?? 0}</b><small>{bilgiler[i]}</small>
      </button>)}</div>
    <div className="bm-paneller">
      <section className="panel-kutu"><div className="bm-satir"><h2>Aylık Güvenlik Denetimi Performansı</h2></div>
        {aylar.some(a => a.planlanan || a.tamamlanan) ? <BakimPerformansGrafigi aylar={aylar} /> :
          <p className="bm-bos">Son altı ayda kayıtlı tarih yok.</p>}
      </section>
      <Dagilim dagilim={ozet.dagilim} />
    </div>
    <section className="panel-kutu bm-kimlik">
      {[['Açık Teknik Bulgu',ozet.acik],['Açık Kritik Bulgu',ozet.kritik],['Yaklaşan Denetim · Bugün ve 7 gün',ozet.yakin],
        ['Yeniden Denetim Bekleyen',ozet.yeniden]].map(([ad,n],i) => <div key={ad}>
          <span aria-hidden="true" className="denetim-simge">{['▤','⚠','▣','↻'][i]}</span>
          <p>{ad}</p><strong>{n}</strong></div>)}
    </section>
    <section className="panel-kutu denetim-uyari">
      <div className="bm-satir"><h2>⚠ Öncelikli Güvenlik Uyarıları</h2>
        <button className="bm-sag" onClick={() => sec('UYARI')}>Tüm uyarıları göster ({sayilar.UYARI})</button></div>
      <div className="bm-kimlik">{uyarilar.length ? uyarilar.map(r =>
        <div key={r.id}><strong>{r.numara} · {r.kod} · {r.bina}</strong>
          {r.kritik>0 && <p>{r.kritik} açık kritik bulgu</p>}
          {r.geciken && <p>Plan tarihi geçti · {tarih(r.planlanan)}</p>}
          <button onClick={() => sec('UYARI',r.kod)}>Listede göster →</button></div>) : 'Öncelikli uyarı yok.'}</div>
    </section>
    <div className="bm-sekmeler">{Object.entries(adlar).map(([k,ad]) =>
      <button key={k} aria-pressed={aktif===k} onClick={() => sec(k)}>{ad} ({sayilar[k] ?? 0})</button>)}</div>
    <section className="panel-kutu bm-filtre"><div className="bm-satir">
      <input type="search" aria-label="Numara, asansör veya bina" placeholder="Numara, asansör veya bina ara" maxLength={200} value={arama} onChange={e => ara(e.target.value)} />
      {filtreler.slice(0,eski ? 1 : 4).map(([k,ad,veri]) =>
        <select key={k} aria-label={ad} value={q[k]} onChange={e => degistir({ [k]:e.target.value })}>
          <option value="">{ad}</option>{veri.map(v => <option key={v}>{v}</option>)}</select>)}
      <select aria-label="Tarih alanı" value={q.tarih} onChange={e => degistir({ tarih:e.target.value })}>
        <option value="planlanan">Planlanan tarih</option><option value="gerceklesen">Gerçekleşen tarih</option></select>
      <label>Başlangıç <input type="date" value={q.baslangic} onChange={e => degistir({ baslangic:e.target.value })} /></label>
      <label>Bitiş <input type="date" value={q.bitis} onChange={e => degistir({ bitis:e.target.value })} /></label>
      <button className="bm-sag" onClick={temizle}>Filtreleri Temizle</button>
    </div></section>
    {model.hatali ? <p role="alert">Başlangıç tarihi bitişten sonra olamaz.</p> :
      model.liste ? <Tablo {...{ model, sirket, eski, yonetici }} /> : <Bekleme sonuc={model} />}
  </>
}

function Tablo({ model, sirket, eski, yonetici }) {
  const { liste, q, degistir } = model
  return <section className="panel-kutu"><div className="bm-satir"><h2>{eski ? 'Asansör Tarihleri' : 'Güvenlik Denetimi Kayıtları'}</h2>
    <span className="bm-sag">Şirket kapsamı · {sirket}</span></div>
    {eski && <p className="bm-satir">Asansör kartındaki sonraki plan ve son denetim tarihleri farklı işlemlere ait olabilir. İstatistiklere dahil edilmez.</p>}
    <div className="bm-kaydir" tabIndex={0}><table aria-label={eski ? 'Asansör tarihleri' : 'Güvenlik denetimleri'}>
      <thead><tr>{['Denetim No','Asansör / Bina','Denetim Türü','Planlanan Tarih','Gerçekleşen Tarih','Sorumlu Personel','Teknik Bulgu','Denetim Durumu','Teknik Sonuç','İşlem'].map(ad => <th key={ad}>{ad}</th>)}</tr></thead>
      <tbody>{liste.kayitlar.map(r => <tr key={q.durum+'-'+r.id}>
        <td>{r.numara || '—'}</td><td><strong>{r.kod}</strong><small>{r.bina}</small></td><td>{r.tur || '—'}</td>
        <td>{tarih(r.planlanan)}</td><td>{tarih(r.gerceklesen)}</td><td>{r.personel || '—'}</td>
        <td>{eski ? '—' : r.bulgu}{r.kritik>0 && <small className="KRITIK">{r.kritik} açık kritik</small>}</td>
        <td><span className={'bm-rozet '+(r.durum || '')}>{adlar[r.durum] || '—'}</span>
          {r.geciken && <small className="KRITIK">Geciken</small>}</td><td>{r.teknikSonuc || '—'}</td>
        <td><SatirIslemleri {...{ r, eski, model, yonetici }} /></td>
      </tr>)}</tbody>
    </table></div>
    {!liste.toplam && <p className="bm-bos" role="status">Gösterilecek kayıt yok.</p>}
    <Sayfalama kayitAdi="Denetim" {...liste} baslangic={(liste.sayfa-1)*liste.sayfaBoyutu}
      sayfaDegistir={sayfa => degistir({ sayfa })} boyutDegistir={boyut => degistir({ boyut })} />
  </section>
}

function SatirIslemleri({ r, eski, model, yonetici }) {
  if (!yonetici) return null
  const { q, degistir } = model
  const plan = r.durum === 'PLANLANDI'
  const devam = r.durum === 'DEVAM_EDIYOR'
  const tamam = r.durum === 'TAMAMLANDI'
  const kritik = r.durum !== 'IPTAL_EDILDI' && r.kritik > 0
  const yok = 'Bu işlem henüz kullanıma açık değil.'
  return <details name="denetim-islemleri" className="denetim-menu"
    onKeyDown={e => {
      if (e.key === 'Escape') {
        e.currentTarget.open = false
        e.currentTarget.querySelector('summary').focus()
      }
    }}>
    <summary aria-label={(r.numara || r.kod)+' işlemleri'}>•••</summary>
    <div>
      {r.asansorId && <a href={'#/asansorler/'+r.asansorId}>Asansör detayı</a>}
      <button onClick={() => degistir({ kod:r.kod })}>Asansöre göre filtrele</button>
      {r[q.tarih] && <button onClick={() => degistir({ baslangic:r[q.tarih], bitis:r[q.tarih] })}>Aynı günü göster</button>}
      {!eski && <>
        <button disabled title={yok}>Denetim detayı</button>
        {kritik && <small className="KRITIK">{r.kritik} açık kritik bulgu</small>}
        {(plan || devam) && <>
          <button disabled title={yok}>{plan ? 'Denetimi başlat' : 'Denetime devam et'}</button>
          <button disabled title={yok}>Düzenle</button>
          <button disabled title={kritik ? 'Açık kritik bulgu var. '+yok : yok}>İptal et</button>
        </>}
        {tamam && <button disabled title={yok}>Denetim raporu</button>}
        {!plan && !devam && <small>{adlar[r.durum] || 'Durum bilinmiyor'} · Salt okunur</small>}
      </>}
    </div>
  </details>
}
