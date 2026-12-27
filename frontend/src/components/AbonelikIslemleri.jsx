import { createContext, useContext, useEffect, useRef, useState } from 'react'
import { para } from './SirketKayitlari.jsx'
import { tarih, yaz } from './SirketGostergeleri.jsx'

const YonetimAlan = createContext(null)
const adlar = {
  AKTIFLESTIR:'Paketi Aktifleştir', PASIFLESTIR:'Paketi Pasifleştir', FIYAT:'Fiyat Güncelle',
  FIYATLAR:'Fiyat ve Sürüm Geçmişi', GECMIS:'Abonelik Geçmişi', YUKSELTME:'Paketi Yükselt',
  DUSURME:'Paketi Düşür', YENILE:'Aboneliği Yenile', UZATMA:'Süreyi Uzat', KOTA:'Özel Kota Tanımla',
  OTOMATIK:'Otomatik Yenilemeyi Yönet', ASKI:'Askıya Al', AC:'Yeniden Etkinleştir', IPTAL:'Aboneliği İptal Et',
  ONAY:'Talebi Onayla', RET:'Talebi Reddet', UYGULA:'Talebi Uygula'
}
const zaman = v => new Date(v).toLocaleString('tr-TR',{timeZone:'Europe/Istanbul'})
const fiyat = (p,s) => s.donem==='Aylık'?p.aylik:p.yillik
const yol = (s,p) => p?'/paketler/'+p.id:'/abonelikler/'+s.abonelikNo
const talepTuru = ['YUKSELTME','DUSURME','KOTA','UZATMA']

function Dugme({ tur,s,p,t,disabled }) {
  const { ac,hazir } = useContext(YonetimAlan)
  const oku = tur==='GECMIS'||tur==='FIYATLAR'
  const engel = disabled || (!oku && (!hazir || s?.kendi))
  return <button type="button" disabled={engel} title={s?.kendi && !oku?'Kendi şirketiniz için kullanılamaz.':undefined}
    onClick={e=>{
      const menu=e.currentTarget.closest('details')
      if (menu) menu.open=false
      ac({tur,s,p,t,oku})
    }}>{adlar[tur]}</button>
}

export function Menu({ s, paket:p, goster }) {
  const b = tur=><Dugme key={tur} tur={tur} s={s} p={p}/>
  const bitti=s?.abonelik==='Süresi doldu'
  const kapali=['Askıya alındı','Pasif'].includes(s?.abonelik)
  return <details><summary aria-label={(p||s).ad+' işlemleri'}>•••</summary>
    <div>{p ? <>
      <button onClick={goster}>Aboneleri Görüntüle</button>
      {b(p.aktif?'PASIFLESTIR':'AKTIFLESTIR')}{b('FIYAT')}{b('FIYATLAR')}
      <button disabled>Paketi Düzenle</button><button disabled>Paketi Kopyala</button>
    </> : <>
      <a href={'#/super-admin/sirketler/'+s.kod} onClick={()=>window.scrollTo(0,0)}>Şirket Detayına Git</a>
      {s.abonelik!=='İptal' && <>
        {!bitti && !kapali && ['YUKSELTME','DUSURME'].map(b)}
        {(bitti||s.abonelik==='Aktif') && b('YENILE')}
        {!bitti && b('UZATMA')}
        {b('KOTA')}{b('OTOMATIK')}
        {!bitti && b(kapali?'AC':'ASKI')}{b('IPTAL')}
      </>}
      {b('GECMIS')}<button disabled>Abonelik Detayı</button>
    </>}</div>
  </details>
}

export function TalepIslemleri({ t }) {
  const { veri } = useContext(YonetimAlan)
  const s=veri.sirketler.find(x=>x.no===t.no)
  if (!s || !['Bekliyor','Onaylandı'].includes(t.durum)) return '—'
  return <div className="sa-islemler">
    <Dugme tur={t.durum==='Bekliyor'?'ONAY':'UYGULA'} s={s} t={t}/>
    <Dugme tur="RET" s={s} t={t}/>
  </div>
}

function Gecmis({ s,p,istek }) {
  const [sonuc,ata]=useState({})
  useEffect(()=>{
    const iptal=new AbortController()
    istek(yol(s,p),undefined,iptal.signal).then(v=>{
      if (!iptal.signal.aborted) ata({liste:p?v.fiyatGecmisi:v.gecmis})
    }).catch(e=>{if (!iptal.signal.aborted) ata({hata:e.message})})
    return ()=>iptal.abort()
  },[istek,s,p])
  if (!sonuc.liste) return <p>{sonuc.hata||'Yükleniyor…'}</p>
  return sonuc.liste.length ? sonuc.liste.map((v,i)=><div key={i} className="ab-item">
    <b>{zaman(v.zaman)} · {p?'Sürüm '+v.surum:v.olay}</b>
    <p>{p ? 'Aylık '+para(v.aylik)+' · Yıllık '+para(v.yillik)+' · KDV %'+yaz(v.kdv)
      : 'Paket #'+v.paket_id+' · Sürüm '+(v.paket_surumu??'—')+' · '+v.donem+' '+para(v.bedel)+' · '+v.durum}</p>
    {v.ilk_gozlem && <small>İlk gözlem</small>}
  </div>) : <p>Geçmiş bulunamadı.</p>
}

function hedefOzeti(t) {
  if (t.tip==='KOTA') return t.kullanici+' kullanıcı · '+t.asansor+' asansör · '+t.depolama+' GB'
  if (t.tip==='UZATMA') return tarih(t.bitis)
  return t.hedef||'—'
}
export { hedefOzeti }

function Islem({ secim, kapat, tamam, veri, istek }) {
  const {tur,s,p,t,oku}=secim
  const ref=useRef(null)
  const kilit=useRef(false)
  const [bekle,beklet]=useState(false)
  const [hata,bildir]=useState('')
  const [hedef,sec]=useState(t?.hedefId||'')
  const [talep,ayir]=useState(false)
  const paket=veri.paketler.find(x=>x.id===Number(hedef))
  const degisim=tur==='YUKSELTME'||tur==='DUSURME'
  const adaylar=degisim ? veri.paketler.filter(x=>x.aktif && x.id!==s.paketId && fiyat(x,s)!=null && s.sozlesmeFiyati!=null &&
    (tur==='YUKSELTME'?fiyat(x,s)>s.sozlesmeFiyati:fiyat(x,s)<s.sozlesmeFiyati)) : []
  useEffect(()=>{
    const d=ref.current
    d.showModal()
    return ()=>d.close()
  },[])
  async function gonder(e) {
    e.preventDefault()
    if (kilit.current || oku) return
    kilit.current=true
    beklet(true)
    bildir('')
    try {
      const a=Object.fromEntries(new FormData(e.currentTarget))
      for (const k of ['aylik','yillik','kullanici','asansor','depolama']) if (k in a) a[k]=a[k]===''?null:Number(a[k])
      if (tur==='OTOMATIK') a.yenile=a.yenile==='true'
      const body={...a,tur,istek:crypto.randomUUID(),rev:(p||s).rev,hedef:paket?.id,hedefRev:paket?.rev,
        talep:t?.id,talepRev:t?.rev,talepOlustur:talep}
      const sonuc=await istek(yol(s,p)+'/islem',body)
      tamam(sonuc.mesaj)
    } catch (e) { bildir(e.message) }
    finally { kilit.current=false; beklet(false) }
  }
  return <dialog ref={ref} className="ab-dialog" aria-labelledby="ab-islem" onCancel={e=>{e.preventDefault();if(!bekle) kapat()}}>
    <form onSubmit={gonder}>
      <h2 id="ab-islem">{adlar[tur]}</h2>
      <strong>{(p||s).ad} · {p?'Sürüm '+p.surum:s.abonelikNo+' · '+s.paket}</strong>
      {oku?<Gecmis {...{s,p,istek}}/>:<>
        {t && <p>{t.kod} · {t.tur} · {hedefOzeti(t)}</p>}
        {tur==='ONAY' && <small>Onay, sözleşmeyi değiştirmez. Uygulama ayrı bir işlemdir.</small>}
        {tur==='FIYAT' && <>
          <p>KDV hariç TL. Boş bırakılan dönem yeni satışa kapanır. Mevcut sözleşme fiyatları korunur.</p>
          {['aylik','yillik'].map(k=><label key={k}>{k==='aylik'?'Aylık':'Yıllık'}
            <input name={k} type="number" step="0.01" min="0" max="999999999999.99" defaultValue={p[k]??''}/></label>)}
        </>}
        {tur==='PASIFLESTIR' && <p>Yeni satışlar durur. Mevcut abonelikler devam eder.</p>}
        {degisim && <label>Hedef paket · {s.donem} liste fiyatı
          <select required value={hedef} onChange={e=>sec(e.target.value)}>
            <option value="">{adaylar.length?'Paket seçin':'Uygun etkin paket yok'}</option>
            {adaylar.map(x=><option key={x.id} value={x.id}>{x.ad} · {para(fiyat(x,s))}</option>)}
          </select></label>}
        {paket && tur!=='RET' && <p>{paket.ad} · {para(fiyat(paket,s))} · {paket.kullanici} kullanıcı · {paket.asansor} asansör · {paket.depolama} GB.
          Uygulamada hedef paket kotaları, modülleri ve sözleşme indirimi kullanılır.</p>}
        {tur==='KOTA' && [['kullanici','Kullanıcı',s.kullanici.limit,s.kullanici.kullanim],
          ['asansor','Asansör',s.asansor.limit,s.asansor.kullanim],['depolama','Depolama (GB)',s.depolama,Math.ceil(s.depolanan/1e9)]].map(([k,ad,v,min])=>
          <label key={k}>{ad} · En az {Math.max(1,min)}<input name={k} required type="number" min={Math.max(1,min)} defaultValue={v}/></label>)}
        {tur==='UZATMA' && <label>Yeni bitiş · Mevcut {tarih(s.sozlesmeBitisi||s.bitis)}
          <input name="bitis" type="date" required min={new Date(Date.parse(s.sozlesmeBitisi||s.bitis)+86400000).toISOString().slice(0,10)}/></label>}
        {tur==='YENILE' && <p>{s.abonelik==='Aktif'?'Mevcut bitişten sonra':'Bugünden itibaren'} bir dönem · {s.donem} · {para(s.bedel)}. Mevcut sözleşme fiyatı korunur.</p>}
        {tur==='OTOMATIK' && <label>Otomatik yenileme tercihi<select name="yenile" defaultValue={String(s.yenile)}>
          <option value="true">Açık</option><option value="false">Kapalı</option></select></label>}
        {tur==='IPTAL' && <p>Abonelik iptal edilecek ve otomatik yenileme kapanacak. Teknik kayıtlar korunacak.</p>}
        {talepTuru.includes(tur) && <label><span><input type="checkbox" checked={talep} onChange={e=>ayir(e.target.checked)}/> Uygulamadan onaya gönder</span></label>}
        <label>İşlem gerekçesi<input name="gerekce" required maxLength={500} pattern=".*\S.*"/></label>
      </>}
      {hata && <p role="alert">{hata}</p>}
      <div className="sa-islemler"><button type="button" disabled={bekle} onClick={kapat}>{oku?'Kapat':'Vazgeç'}</button>
        {!oku && <button className="sa-vurgu" disabled={bekle || (degisim && !adaylar.length)}>{bekle?'Kaydediliyor…':talep?'Talep Oluştur':adlar[tur]}</button>}</div>
    </form>
  </dialog>
}

export function Yonetim({ children,veri,istek,yenile,yukleniyor }) {
  const [secim,ac]=useState(null)
  const [mesaj,bildir]=useState('')
  function tamam(metin) {
    ac(null)
    bildir(metin)
    yenile()
  }
  return <YonetimAlan.Provider value={{ac,veri,hazir:veri?.yonetim && !yukleniyor}}>
    {mesaj && <div className="sa-durum" role="status">{mesaj}<button onClick={()=>bildir('')}>Kapat</button></div>}
    {children}
    {secim && <Islem {...{secim,tamam,veri,istek}} kapat={()=>ac(null)}/>}
  </YonetimAlan.Provider>
}

export function Hareketler({ liste }) {
  return <section><h2>Son Abonelik ve Paket Hareketleri</h2>
    {!liste?.length && <p>Hareket geçmişi bulunmuyor.</p>}
    <div className="ab-hareket">{liste?.map((h,i)=><details key={i}>
      <summary>{h.islem} · {h.ad}<br/><small>{zaman(h.zaman)} · {h.kullanici}</small></summary>
      <p>{h.gerekce}</p>
      {['eski','yeni'].map(k=><div key={k}><b>{k==='eski'?'Önce':'Sonra'}</b><pre>{JSON.stringify(JSON.parse(h[k]),null,2)}</pre></div>)}
    </details>)}</div>
  </section>
}

export function Politikalar({ veri }) {
  const liste=veri?.sirketler
  const aktif=veri?.paketler.filter(x=>x.aktif)
  return <section><h2>Abonelik Politikası Özeti</h2><div className="ab-grid">
    <article>Deneme sınırları{aktif?.length?aktif.map(p=><p key={p.id}>{p.ad} · {p.deneme} gün</p>):<p>Etkin paket yok.</p>}</article>
    <article>Otomatik yenileme<p>Açık · {yaz(liste?.filter(s=>s.yenile===true).length)}</p><p>Kapalı · {yaz(liste?.filter(s=>s.yenile===false).length)}</p></article>
    <article>Özel kota<p>{yaz(liste?.filter(s=>s.ozel===true).length)} abonelik</p><small>Limit kullanımın altına indirilemez.</small></article>
    <article>Askıya alma<p>{yaz(veri?.askida)} askıda</p><small>Şirket ve ödeme durumları bağımsızdır.</small></article>
  </div></section>
}
