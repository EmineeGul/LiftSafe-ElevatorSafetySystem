import { useEffect, useState } from 'react'
import { dakika, gun } from '../../hooks/useBakimPlanlama.js'
import { turler, oncelikler } from './BakimFiltreleri.jsx'
import { durum } from './PlanSecimleri.jsx'

export const uygunluk = { DEGERLENDIRILMEDI:'Değerlendirilmedi', UYGUN:'Uygun', KOSULLU:'Koşullu', UYGUNSUZ:'Uygunsuz' }

function Bilgiler({ alanlar }) {
  return <dl>{Object.entries(alanlar).map(([ad,deger])=><div key={ad}><dt>{ad}</dt><dd>{deger || '—'}</dd></div>)}</dl>
}

export function Fotograf({ a, api }) {
  const [adres,ata] = useState('')
  useEffect(()=>{
    if (!a.fotograf) return
    const iptal = new AbortController()
    let url
    api.dosyaIcerigi(a.id,'fotograflar',a.fotograf,iptal.signal).then(blob=>{
      if (iptal.signal.aborted) return
      url = URL.createObjectURL(blob)
      ata(url)
    }).catch(()=>{})
    return ()=>{ iptal.abort(); if (url) URL.revokeObjectURL(url) }
  },[a,api])
  return adres ? <img src={adres} alt={a.ad} /> : <i>↕</i>
}

export function AsansorOzeti({ a, api, bugun }) {
  return <section className="panel-kutu"><h2>Asansör Özeti<small>{a?.kod}</small></h2>
    {!a ? <p>Bilgileri görmek için asansör seçin.</p> : <>
      <div className="yp-kimlik"><Fotograf key={a.id} a={a} api={api} /><span><b>{a.ad}</b><small>{a.bina}</small>
        <small>{[a.marka+' '+a.model,[a.ilce,a.il].filter(Boolean).join(' / ')].filter(Boolean).join(' · ')}</small></span></div>
      <Bilgiler alanlar={{ 'Tür / kapasite':[a.tur,a.kapasite && a.kapasite+' kg'].filter(Boolean).join(' · '),
        'Son bakım':gun(a.son),'Periyodik tarih':gun(a.periyot),'İlk açık görev':gun(a.gorev),
        'Periyodik durum':durum(a,bugun),'Son uygunluk':uygunluk[a.uygunluk] }} />
      <a href={'#/asansorler/'+a.id}>Asansör Detayını Görüntüle →</a>
    </>}
  </section>
}

function Cizelge({ m }) {
  const bas = dakika(m.p.baslangic), son = dakika(m.p.bitis)
  const gorevler = m.veri.gorevler
  const isler = gorevler.filter(g=>g.baslangic).map(g=>[dakika(g.baslangic),dakika(g.bitis)])
  const ilk = Math.floor(Math.min(540,bas,...isler.map(x=>x[0]))/60)*60
  const sonSaat = Math.ceil(Math.max(1080,son,...isler.map(x=>x[1]))/60)*60
  const konum = n => (n-ilk)*100/(sonSaat-ilk)+'%'
  const etiket = n => String(Math.floor(n/60)).padStart(2,'0')+':'+String(n%60).padStart(2,'0')
  return <>
    <div className="yp-olcek">{[ilk,Math.floor((ilk+sonSaat)/120)*60,sonSaat].map(n=><span key={n}>{etiket(n)}</span>)}</div>
    {[...isler,[bas,son]].map(([b,s],i)=>{
      const yeni = i===isler.length
      const cakisma = yeni ? m.dolu : b<son && s>bas
      const metin = (yeni?'Yeni plan':'Görev')+' · '+etiket(b)+'–'+etiket(s)
      return <div key={i} className="yp-cizgi" title={metin} aria-label={metin}>
        <span style={{ left:konum(b),width:(s-b)*100/(sonSaat-ilk)+'%',background:cakisma?'#dc2626':yeni?'#008c83':'#799acf' }} />
      </div>
    })}
    <small>Mevcut görevler · {gorevler.map(g=>g.baslangic ? g.baslangic.slice(0,5)+'–'+g.bitis.slice(0,5) : 'Saat bilinmiyor, gün kapalı').join(', ') || 'Yok'}</small>
  </>
}

function Kontroller({ m }) {
  const { p, veri, hatalar:h } = m
  const bekle = m.a && m.gecerli && !veri && !m.kontrol.hata
  const maddeler = [
    ['Asansör seçildi',m.a,!m.a && h.asansor],['Bakım başlığı girildi',p.baslik.trim(),h.baslik],
    ['Bakım türü belirlendi',p.tur,h.tur],['Geçerli tarih ve saat seçildi',m.gecerli,h.tarih||h.baslangic||h.bitis],
    ['Teknik personel atandı',m.kisi,!m.kisi && h.personel],
    ['Personel zaman çakışması yok',m.kisi && veri,m.dolu || m.kontrol.hata || m.kisi && h.personel,bekle && m.kisi],
    ['Asansör plan çakışması yok',veri,veri?.asansorDolu || m.kontrol.hata || m.a && h.asansor,bekle],
    ['Kontrol listesi seçildi',m.sablon,h.sablon],['Dosya türü ve boyutu geçerli',true,h.belgeler],
  ]
  return <section className="panel-kutu"><h2>Planlama Kontrolleri</h2>
    {maddeler.map(([ad,tamam,hata,bekliyor])=><div className={'yp-kural '+(hata?'yp-hata':tamam?'yp-ok':'')} key={ad}>
      {hata?'×':tamam?'✓':bekliyor?'…':'○'}　{ad}{bekliyor?' · Kontrol ediliyor':''}</div>)}
    <small>Yalnızca planlama koşullarını gösterir. Güvenlik onayı vermez.</small></section>
}

export default function PlanOzetleri({ m, api }) {
  const { a,p,kisi,veri } = m
  return <aside>
    <AsansorOzeti a={a} api={api} bugun={m.bugun} />
    <section className="panel-kutu" data-testid="bakim-musaitlik-durumu">
      <h2>Personel Müsaitliği{veri && kisi && <small className={m.dolu?'yp-hata':'yp-ok'}>{m.dolu?'Çakışma':'Müsait'}</small>}</h2>
      <b>{kisi?.ad || 'Teknisyen seçilmedi'}</b>
      <p>{gun(p.tarih)} · {p.baslangic || '—'} – {p.bitis || '—'}</p>
      {veri && kisi ? <Cizelge m={m} /> : <small>{m.kontrol.hata?.message || (m.gecerli && a && kisi?'Kontrol ediliyor…':'Asansör, teknisyen ve saat seçin.')}</small>}
      <small>Yalnızca açık bakım görevleri kontrol edilir. Vardiya ve izin bilgisi içermez.</small>
    </section>
    <section className="panel-kutu"><h2>Bakım Planı Özeti<small>Planlandı</small></h2>
      <Bilgiler alanlar={{ 'Numara':'Kayıtta oluşturulacak',Asansör:a?.kod,Bina:a?.bina,Başlık:p.baslik,Tür:turler[p.tur],
        Öncelik:oncelikler[p.oncelik],Tarih:gun(p.tarih),Başlangıç:p.baslangic,Bitiş:p.bitis,Süre:m.sure,
        Sorumlu:kisi?.ad,'Kontrol listesi':m.sablon?.ad,'Ek belge':String(p.belgeler.length) }} />
    </section>
    <Kontroller m={m} />
  </aside>
}
