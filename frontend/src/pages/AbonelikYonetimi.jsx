import { Menu, Yonetim, TalepIslemleri, hedefOzeti, Hareketler, Politikalar } from '../components/AbonelikIslemleri.jsx'
import { useEffect, useRef, useState } from 'react'
import { moduller } from './YeniSirket.jsx'
import { Etiket, Kota, oran, tarih, yaz } from '../components/SirketGostergeleri.jsx'
import { para, depolama } from '../components/SirketKayitlari.jsx'
import { Dagilim } from '../components/SirketAnalizi.jsx'
import '../styles/abonelik.css'

const kotalar = { kullanici:'Kullanıcı', asansor:'Asansör', depolama:'Depolama (GB)' }
const ozellikler = { aylik:'Aylık fiyat', yillik:'Yıllık fiyat', ...kotalar, deneme:'Deneme (gün)', ...moduller, GUVENLIK:'Güvenlik', AUDIT:'Audit Log' }
const basliklar = ['Abonelik No','Şirket','Paket','Dönem','Abonelik bedeli','Başlangıç','Dönem bitişi','Kalan süre','Otomatik yenileme','Durum']
const aktif = s => s.abonelik === 'Aktif'
const deneme = s => s.abonelik === 'Deneme'
const askida = s => s.abonelik === 'Askıya alındı'
const yakin = s => s.yaklasan === true
const sekmeler = {
  'Tüm Abonelikler':()=>true, Aktif:aktif, 'Ücretsiz Deneme':deneme,
  'Yenilemesi Yaklaşan':yakin, 'Askıya Alınan':askida,
  'Sona Ermiş':s=>['Süresi doldu','Sona erdi','İptal'].includes(s.abonelik)
}
const toplam = (a,k) => a.reduce((n,s)=>n+s[k],0)
const sure = s => s.gun == null ? '—' : s.gun<0 ? 'Doldu' : s.gun+' gün'
const satir = s => [s.abonelikNo,s.ad,s.paket,s.donem,deneme(s)?'Ücretsiz':para(s.bedel),
  tarih(s.baslama),tarih(s.bitis),sure(s),s.otomatik,s.abonelik]

function aktar(liste) {
  const hucre = v => '"'+String(v??'').replace(/^[\s]*[=+@-]/,"'$&").replaceAll('"','""')+'"'
  const csv = [basliklar,...liste.map(satir)].map(r=>r.map(hucre).join(';')).join('\r\n')
  const a = document.createElement('a')
  a.href = URL.createObjectURL(new Blob(['\ufeff',csv],{type:'text/csv;charset=utf-8'}))
  a.download = 'abonelikler.csv'
  a.click()
  setTimeout(()=>URL.revokeObjectURL(a.href),1000)
}

function Tablo({ kolon, children, sira, sirala }) {
  return <div className="sa-tablo" tabIndex={0}><table><thead><tr>{kolon.map((k,i)=>{
    const alan = siralamaAlanlari[i]
    const secili = sira && sira.alan===alan
    return <th key={i} aria-sort={secili?(sira.yon===1?'ascending':'descending'):undefined}>
      {sira && alan ? <button onClick={()=>sirala({alan,yon:secili?-sira.yon:1})}>{k} {secili?(sira.yon===1?'↑':'↓'):'↕'}</button> : k}</th>
  })}</tr></thead>
    <tbody>{children?.length ? children : <tr><td colSpan={kolon.length}>Gösterilecek kayıt yok.</td></tr>}</tbody></table></div>
}

function Paketler({ paketler, sec, bos }) {
  return <section><h2>Abonelik Paketleri</h2>
    {!paketler.some(p=>p.aktif) && <p>{bos}</p>}
    <div className="ab-grid">{paketler.map(p=>{

      const goster = ()=>sec({paket:p.ad})
      return <article key={p.id} data-ad={p.ad}>
        <div className="sa-satir"><h3>{p.ad}</h3><Menu paket={p} goster={goster}/></div>
        <Etiket deger={p.aktif?'Aktif':'Pasif'}/> <small>#{p.id} · Sürüm {p.surum}</small>
        <h2>{para(p.aylik)} <small>/ ay</small></h2><p>{para(p.yillik)} / yıl</p>
        {Object.entries(kotalar).map(([k,ad])=><div className="ab-line" key={k}>{ad}<b>{yaz(p[k])}</b></div>)}
        <p>{p.moduller?.map(k=>ozellikler[k]||k).join(' · ')}</p>
        <div className="ab-line">Aktif abonelik<b>{yaz(p.aktifAbone)}</b></div>
        <div className="ab-line">MRR katkısı<b>{para(p.mrr)}</b></div>
        <small>Oluşturma {tarih(p.olusturma)} · Fiyat güncelleme {tarih(p.fiyatTarihi)}</small>
        <div className="sa-islemler"><button disabled>Paketi Düzenle</button><button onClick={goster}>Aboneleri Görüntüle</button></div>
      </article>
    })}</div>
  </section>
}

function Trend({ ad, aylar, seriler, format=yaz }) {
  const alanlar = Object.keys(seriler)
  const veri = aylar?.some(a=>alanlar.some(k=>Number.isFinite(a[k])))
  const max = Math.max(1,...(aylar||[]).flatMap(a=>alanlar.map(k=>Math.abs(a[k]??0))))
  return <section><h2>{ad}</h2><div className="ab-legend">{Object.values(seriler).map(x=><span key={x}>{x}</span>)}</div>
    <div className="ab-chart">{veri ? aylar.map(a=><div key={a.ay}>{alanlar.map(k=>{
      const v = a[k]
      if (!Number.isFinite(v)) return <span key={k} title="Veri yetersiz">—</span>
      return <i key={k} title={seriler[k]+' · '+format(v)} style={{height:Math.abs(v)*100/max+'%',...(v<0 && {background:'#ff8484'})}}/>
    })}<small>{a.ay.slice(5)}/{a.ay.slice(2,4)}</small></div>)
      : <p>Aylık geçmiş verisi bulunmuyor.</p>}</div>
    {veri && <div className="ab-legend">{aylar.map(a=><small key={a.ay}>{a.ay} · {alanlar.map(k=>format(a[k])).join(' / ')}</small>)}</div>}
  </section>
}

const kullanim = (s,k) => k==='depolama' ? depolama(s) : s[k]
const bicim = k => n => k!=='depolama' ? yaz(n) : n>0 && n<1e6 ? '<0,001' : yaz(n/1e9)

function Kapasite({ liste }) {
  return <section><h2>Kapasite Kullanımı</h2><div className="ab-grid">{Object.entries(kotalar).map(([k,ad])=>{
    const a = liste?.map(s=>kullanim(s,k)).filter(v=>oran(v)!=null)||[]
    const goster = bicim(k)
    const kalan = a.reduce((n,v)=>n+Math.max(0,v.limit-v.kullanim),0)
    const asim = a.reduce((n,v)=>n+Math.max(0,v.kullanim-v.limit),0)
    return <article key={k}><h3>{ad}</h3>{a.length ? <>
      <Kota veri={{kullanim:toplam(a,'kullanim'),limit:toplam(a,'limit')}} goster={goster}/>
      <div className="ab-line">Kalan<b>{goster(kalan)}</b></div>
      <div className="ab-line">Aşım<b className={asim>0?'ab-asim':''}>{goster(asim)}</b></div>
      <small>{a.length} / {liste.length} abonelikte kota tanımlı</small>
    </> : <p>Kota verisi eksik.</p>}</article>
  })}</div>
  <small>Kalan kapasite ve aşım şirket bazında hesaplanır. Bir şirketin boş kotası diğerinin aşımını azaltmaz.</small></section>
}

function KotaDetayi({ s }) {
  return <details><summary data-renk={({Normal:'yesil',Uyarı:'sari',Kritik:'turuncu',Dolu:'kirmizi',Aşım:'kirmizi'})[s.kota]} aria-label={s.ad+' kota kullanımı'}>{s.kota||'—'} ▾</summary>
    <div>{Object.entries(kotalar).map(([k,ad])=>{
      const v = kullanim(s,k)
      const fark = oran(v)==null ? null : v.limit-v.kullanim
      return <div key={k}>{ad}<Kota veri={v} goster={bicim(k)}/>
        {fark!=null && <small>{fark<0?'Aşım':'Kalan'} · {bicim(k)(Math.abs(fark))}</small>}</div>
    })}</div></details>
}

const siralamaAlanlari = ['abonelikNo','ad','paket','donem','bedel','baslama','bitis','gun','otomatik','abonelik','enYuksek']
const siralaTR = new Intl.Collator('tr',{numeric:true,sensitivity:'base'})
function sirala(liste,{alan,yon}) {
  const oku = s=>alan==='bedel' && deneme(s) ? 0 : s[alan]
  return [...liste].sort((a,b)=>{
    const x=oku(a), y=oku(b)
    if (x==null || y==null) return Number(x==null)-Number(y==null)
    const fark = typeof x==='number' ? x-y : siralaTR.compare(x,y)
    return yon*fark || siralaTR.compare(a.abonelikNo,b.abonelikNo)
  })
}

function Kayitlar({ liste, sira, sirala, f, degistir, sonuc, sayfa, git }) {
  const [adet, boyut] = useState(10)
  const son = Math.max(1,Math.ceil(sonuc.length/adet))
  const no = Math.min(son,sayfa)
  const alan = (k,ad) => ({'aria-label':ad,value:f[k]||'',onChange:e=>degistir({...f,[k]:e.target.value})})
  const filtreler = {paket:'Paket',abonelik:'Durum',donem:'Dönem',yenileme:'Yenileme',otomatik:'Otomatik yenileme',kota:'Kota kullanımı'}
  const tarihler = {ilk:'Başlangıç alt sınırı',son:'Başlangıç üst sınırı',min:'Bitiş alt sınırı',max:'Bitiş üst sınırı'}
  return <section id="abonelikler"><h2>Şirket Abonelik Kayıtları</h2>
    <div className="ab-tools">{Object.entries(sekmeler).map(([ad,test])=>
      <button key={ad} aria-pressed={test===yakin ? f.yenileme==='Yaklaşan' : (f.sekme||'Tüm Abonelikler')===ad}
        onClick={()=>degistir(test===yakin ? {...f,yenileme:f.yenileme==='Yaklaşan'?'':'Yaklaşan'}
          : {...f,sekme:test===sekmeler['Tüm Abonelikler']?'':ad,abonelik:'',yenileme:ad==='Tüm Abonelikler'?'':f.yenileme})}>
        {ad} ({yaz(liste?.filter(test).length)})</button>)}</div>
    <small>Yaklaşan yenilemeler diğer sekmelerle kesişebilir. Denemelerde bitiş ve kalan süre deneme dönemine aittir.</small>
    <div className="ab-tools"><input type="search" placeholder="Şirket veya abonelik no" {...alan('q','Şirket veya abonelik no')}/>
      {Object.entries(filtreler).map(([k,ad])=>{
        const degerler = [...new Set(liste?.map(s=>s[k]).filter(Boolean))]
        return <select key={k} {...alan(k,ad)} disabled={!degerler.length && !f[k]}><option value="">{ad}</option>
          {degerler.map(v=><option key={v}>{v}</option>)}</select>
      })}
      {Object.entries(tarihler).map(([k,ad])=><label key={k}>{ad}<input type="date" {...alan(k,ad)}/></label>)}
      <button onClick={()=>degistir({})}>Filtreleri Temizle</button>
    </div>
    <div className="ab-tools">{Object.entries(f).filter(([,v])=>v).map(([k,v])=>
      <button key={k} onClick={()=>degistir({...f,[k]:''})}>{tarihler[k]||filtreler[k]} {v} ×</button>)}</div>
    <Tablo kolon={[...basliklar,'Kota kullanımı','İşlemler']} sira={sira} sirala={sirala}>{sonuc.slice((no-1)*adet,no*adet).map(s=>
      <tr key={s.kod}>{satir(s).map((v,i)=><td key={i}>{i===9?<Etiket deger={v}/>:i===7?
        <span style={{color:s.gun==null||s.gun<0?'#94a3b8':s.gun<7?'#ff8585':s.gun<15?'#ffba66':s.gun<=30?'#78baff':'#42dcb6'}}>{v}</span>:v??'—'}</td>)}
        <td><KotaDetayi s={s}/></td><td><Menu s={s}/></td></tr>)}</Tablo>
    <div className="ab-tools">{sonuc.length} kayıt
      <select aria-label="Sayfa boyutu" value={adet} onChange={e=>{boyut(+e.target.value);git(1)}}>{[10,25,50,100].map(n=><option key={n}>{n}</option>)}</select>
      <button disabled={no===1} onClick={()=>git(no-1)}>Önceki</button>{no} / {son}<button disabled={no===son} onClick={()=>git(no+1)}>Sonraki</button>
    </div></section>
}

function usePanel(istek, surum, sorgu) {
  const [sonuc, ata] = useState({yukleniyor:true})
  const son = useRef(null)
  useEffect(()=>{
    const iptal = new AbortController()
    ata(eski=>({veri:eski.veri,yukleniyor:true}))
    const trend = son.current?.surum===surum && son.current?.istek===istek
    const param = new URLSearchParams(sorgu)
    if (trend) param.set('sadeceTrend','true')
    istek('/abonelikler/panel?'+param,undefined,iptal.signal)
      .then(veri=>{
        if (iptal.signal.aborted) return
        son.current = {surum,istek}
        ata(eski=>({veri:trend ? {...eski.veri,...veri} : veri}))
      })
      .catch(e=>{ if (!iptal.signal.aborted) ata(eski=>({veri:trend?eski.veri:null,hata:e.message})) })
    return ()=>iptal.abort()
  },[istek,surum,sorgu])
  return sonuc
}

function satirlar(sirketler) {
  return sirketler?.map(kayit=>{
    const gecis = deneme(kayit) && kayit.deneme>0 ? new Date(Date.parse(kayit.baslama)+kayit.deneme*86400000).toISOString().slice(0,10) : null
    const s = gecis ? {...kayit,gecis,sozlesmeBitisi:kayit.bitis,bitis:new Date(Date.parse(gecis)-86400000).toISOString().slice(0,10)} : kayit
    const gun = s.bitis ? (Date.parse(s.bitis)-Date.parse(s.bugun))/86400000 : null
    const oranlar = [s.kullanici,s.asansor,depolama(s)].map(oran)
    const enYuksek = oranlar.every(n=>n==null) ? null : Math.max(...oranlar.filter(n=>n!=null))
    return {...s, gun, enYuksek, otomatik:s.yenile==null?null:s.yenile?'Açık':'Kapalı',
      yenileme:yakin({...s,gun})?'Yaklaşan':gun==null?null:gun<0?'Süresi doldu':'Diğer',
      kota:enYuksek>100?'Aşım':enYuksek===100?'Dolu':enYuksek>=90?'Kritik':enYuksek>=80?'Uyarı':oranlar.includes(null)?null:'Normal'}
  })

}

function filtre(s,f) {
  return (!f.denemeSon || deneme(s) && s.gun>=0 && s.gun<7) && (!f.sekme || sekmeler[f.sekme](s)) &&
    (!f.q || [s.ad,s.abonelikNo].some(v=>String(v??'').toLocaleLowerCase('tr').includes(f.q.toLocaleLowerCase('tr')))) &&
    ['paket','abonelik','donem','otomatik','yenileme','kota'].every(k=>!f[k]||s[k]===f[k]) &&
    (!f.ilk || s.baslama>=f.ilk) && (!f.son || s.baslama && s.baslama<=f.son) &&
    (!f.min || s.bitis>=f.min) && (!f.max || s.bitis && s.bitis<=f.max)
}

function Takvim({ ad, liste, test }) {
  const kayit = liste?.filter(test).map(s=>test===yakin && s.sozlesmeBitisi
    ? {...s,bitis:s.sozlesmeBitisi,gun:(Date.parse(s.sozlesmeBitisi)-Date.parse(s.bugun))/86400000}
    : s).sort((a,b)=>a.gun-b.gun)
  return <section><h2>{ad}</h2>{!kayit?.length && <p>Kayıt yok.</p>}
    {kayit?.map(s=>{
      const toplamGun = (Date.parse(s.bitis)-Date.parse(s.baslama))/86400000+1
      return <div key={s.abonelikNo} className="ab-item">
        <div className="sa-satir"><b>{s.ad}</b><strong>{sure(s)}</strong></div>
        <small>{s.paket} · {tarih(s.baslama)} – {tarih(s.bitis)}</small>
        {test===deneme ? <p>Ücretsiz · {s.bedel>0?'Ücretli dönem başlangıcı '+tarih(s.gecis):'Ücretli geçiş bilgisi yok'}</p>
          : <p>Sözleşme bedeli {para(s.bedel)} · {s.donem} · Otomatik yenileme {s.otomatik||'—'}</p>}
        <progress aria-label="Bugün dahil kalan süre" value={s.gun+1} max={toplamGun}/>
      </div>
    })}</section>
}

function Talepler({ liste }) {
  const [durum, sec] = useState('')
  return <section><h2>Paket Değişikliği Talepleri</h2>
    {!liste ? <p>Talep verisi kullanılamıyor.</p> : <>
      <div className="ab-tools">{['','Bekliyor','Onaylandı','Uygulandı','Reddedildi'].map(d=>
        <button key={d} aria-pressed={durum===d} onClick={()=>sec(d)}>{d||'Tümü'} ({liste.filter(t=>!d||t.durum===d).length})</button>)}</div>
      <Tablo kolon={['Talep No','Şirket','Mevcut paket','Talep edilen paket','Tür','Talep tarihi','Onay','Uygulama','Durum','İşlemler']}>
        {liste.filter(t=>!durum||t.durum===durum).map(t=><tr key={t.kod}>
          {[t.kod,t.ad,t.mevcut,hedefOzeti(t),t.tur,t.talep,t.onay,t.uygulama].map((v,i)=><td key={i}>{v??'—'}</td>)}
          <td><Etiket deger={t.durum}/></td><td><TalepIslemleri t={t}/></td></tr>)}
      </Tablo></>}
  </section>
}

function Performans({ veri:p, ort }) {
  const alanlar={yenileme:'Yenileme oranı',donusum:'Denemeden ücretliye geçiş',yukseltme:'Paket yükseltme',
    dusurme:'Paket düşürme',kayip:'Ücretli abonelik kaybı',sure:'Ortalama aktif ücretli dönem süresi'}
  return <section><h2>Abonelik Performans Göstergeleri</h2>
    {p && <small>{p.ilk} – {p.son} · Tamamlanan günler</small>}
    {Object.entries(alanlar).map(([k,ad])=><div key={k} className="ab-line">
      <span>{ad}{['yukseltme','dusurme'].includes(k) && p && p.talepbas!==p.ilk && p[k]!=null && <small> · {p.talepbas} itibarıyla</small>}</span>
      <b>{p?.[k]==null?'Veri Yetersiz':k==='sure'?yaz(p[k])+' gün':'%'+yaz(p[k])}</b></div>)}
    <div className="ab-line">Şirket başına aylık gelir · Güncel<b>{para(ort)}</b></div>
  </section>
}

export default function AbonelikYonetimi({ istek, yenile, surum }) {
  const [sorgu, sorgula] = useState('')
  const { veri, hata, yukleniyor } = usePanel(istek,surum,sorgu)
  const paketler = veri?.paketler||[]
  const liste = satirlar(veri?.sirketler)
  const [f, ayarla] = useState({})
  const [sayfa, git] = useState(1)
  function degistir(v) { ayarla(v); git(1) }
  function sec(v) { degistir(v); document.getElementById('abonelikler').scrollIntoView() }
  const [sira, siralamaSec] = useState({alan:'ad',yon:1})
  const sonuc = sirala(liste?.filter(s=>filtre(s,f))||[],sira)
  const ort = veri?.ortalama
  const dagilim = paketler.filter(p=>p.ucretli>0).map(p=>[p.ad+' · %'+yaz(p.ucretli*100/veri.ucretli),p.ucretli])
  const kartlar = [
    ['Toplam Paket',yaz(veri?.toplamPaket),'◇',paketler.length?paketler.filter(p=>p.aktif).length+' etkin paket':'Tüm durumlar'],
    ['Aktif Ücretli Abonelik',yaz(veri?.ucretli),'✓','Denemeler hariç'],
    ['Ücretsiz Deneme',yaz(veri?.denemeSayisi),'◷','Devam eden'],
    ['Yaklaşan Yenileme',yaz(veri?.yakin),'↻','Önümüzdeki 30 gün'],
    ['Askıya Alınan Abonelik',yaz(veri?.askida),'Ⅱ','Abonelik durumu'],
    ['Aylık Gelir · MRR',para(veri?.mrr),'₺','Tekrarlayan gelir'],
    ['Yıllık Gelir · ARR',para(veri?.arr),'↗','MRR × 12'],
    ['Ortalama Abonelik Geliri',para(ort),'≈','Ücretli abonelik başına / ay']
  ]
  return <main className="sy ab"><Yonetim {...{veri,istek,yenile,yukleniyor}}>
    <div className="sa-satir"><div><small>PLATFORM YÖNETİMİ</small><h1>Abonelik ve Paket Yönetimi</h1>
      <p>Paketler, şirket abonelikleri, gelir ve kullanım kotaları</p></div>
      <div className="sa-islemler"><button disabled={yukleniyor} onClick={yenile}>↻ Verileri Yenile</button>
        <button disabled={!sonuc.length||yukleniyor} onClick={()=>aktar(sonuc)}>↓ Dışa Aktar</button>
        <button className="sa-vurgu" disabled>＋ Yeni Paket Oluştur</button></div></div>
    {yukleniyor && <div role="status">Abonelikler yükleniyor…</div>}
    {hata && <div role="alert">{hata} <button onClick={()=>sorgula('')}>Varsayılan döneme dön</button></div>}
    <small>Güncel göstergeler · {tarih(veri?.bugun)}</small>
    <div className="sa-kpi">{kartlar.map(([ad,v,i,alt])=><section key={ad}><div className="sa-satir">{ad}<i>{i}</i></div>
      <strong>{v}</strong><small>{alt}</small></section>)}</div>
    <small>MRR ve ARR tahsilat göstermez. Denemeler hariçtir. KDV hariç indirimli yıllık bedeller 12 aya bölünür. Eksik fiyatla gelir hesaplanmaz.</small>
    <Paketler paketler={paketler} sec={sec} bos={veri?'Etkin paket bulunamadı.':yukleniyor?'Katalog yükleniyor…':'Katalog alınamadı.'}/>
    <section><h2>Abonelik ve Gelir Analizi</h2>
      <form key={veri?.baslangic+'-'+veri?.bitis} className="ab-tools" onSubmit={e=>{
        e.preventDefault()
        sorgula('?'+new URLSearchParams(new FormData(e.currentTarget)))
      }}>
        <label>Başlangıç<input required type="date" name="baslangic" defaultValue={veri?.baslangic} max={veri?.bugun}/></label>
        <label>Bitiş<input required type="date" name="bitis" defaultValue={veri?.bitis} max={veri?.bugun}/></label>
        <button disabled={yukleniyor}>Uygula</button><button type="button" onClick={()=>{sorgula('');yenile()}}>Son 6 ay</button>
      </form>
      <small>En fazla altı takvim ayı. Büyüme, MRR ve gelir değişimi yalnızca izlenen dönemleri kapsar. Paket dağılımı günceldir.</small>
    </section>
    <div className="sa-iki"><Trend ad="Abonelik Büyüme Analizi" aylar={veri?.abonelikAylar} seriler={{yeni:'Yeni',yenilenen:'Yenilenen',iptal:'İptal'}}/>
      <section><Dagilim ad="Paketlere Göre Abonelik Dağılımı" veri={veri?.ucretli ? Object.fromEntries(dagilim) : null} birim="aktif ücretli"/></section></div>
    <div className="ab-pair"><Trend ad="Aylık Tekrarlayan Abonelik Geliri" aylar={veri?.abonelikAylar} seriler={{mrr:'Toplam MRR'}} format={para}/>
      <Trend ad="Gelir Değişimi" aylar={veri?.abonelikAylar} seriler={{degisim:'Önceki döneme göre MRR farkı'}} format={para}/></div>
    <section><h2>Paket Özellikleri Karşılaştırması</h2>
      <Tablo kolon={['Özellik',...paketler.map(p=>p.ad)]}>{paketler.length ? Object.entries(ozellikler).map(([k,ad])=>
        <tr key={k}><th>{ad}</th>{paketler.map(p=><td key={p.id}>{k in moduller||['AUDIT','GUVENLIK'].includes(k)
          ? p.moduller?.includes(k)?<span aria-label="Dahil">✓</span>:'Dahil değil':['aylik','yillik'].includes(k)?para(p[k]):yaz(p[k])}</td>)}</tr>):[]}</Tablo></section>
    <Kapasite liste={liste}/>
    <section id="sa-uyari" tabIndex={-1}><h2>Abonelik Uyarıları</h2><div className="ab-grid">
      {[['Yaklaşan yenilemeler',{yenileme:'Yaklaşan'}],['7 gün içinde bitecek denemeler',{denemeSon:'Son 7 gün'}],['Sona ermiş',{sekme:'Sona Ermiş'}],['Askıya alınanlar',{sekme:'Askıya Alınan'}],['Kapasite %80–89',{kota:'Uyarı'}],['Kapasite %90–99',{kota:'Kritik'}],['Dolu kota',{kota:'Dolu'}],['Kota aşımı',{kota:'Aşım'}]].map(([ad,v])=>
        <button key={ad} onClick={()=>sec(v)}>{ad} · {yaz(liste?.filter(s=>filtre(s,v)).length)}　Görüntüle →</button>)}</div></section>
    <Kayitlar {...{liste,f,degistir,sonuc,sayfa,git,sira}} sirala={v=>{siralamaSec(v);git(1)}}/>
    <div className="ab-pair"><Takvim ad="Yaklaşan Abonelik Yenilemeleri" liste={liste} test={yakin}/><Takvim ad="Ücretsiz Deneme Süreçleri" liste={liste} test={deneme}/></div>
    <Talepler liste={veri?.talepler}/>
    <div className="ab-pair"><Performans veri={veri?.performans} ort={ort}/>
      <Hareketler liste={veri?.hareketler}/></div>
    <Politikalar veri={veri}/>
    </Yonetim></main>
}
