import { useEffect, useState } from 'react'
import { para } from './SirketKayitlari.jsx'
import '../styles/finans.css'

const renk = ['#49acff','#29dfad','#ffb54d','#ff747d','#b793ff','#49d7ed']
const tarih = d => d?.slice(0,10).split('-').reverse().join('.') || '—'
const odemeDurumu = {DOGRULANDI:'Doğrulandı',BEKLIYOR:'Doğrulama bekliyor',BASARISIZ:'Başarısız',REDDEDILDI:'Reddedildi',IPTAL:'İptal',IADE:'İade'}
function useKaynak(istek,yol,surum) {
  const [sonuc,ata] = useState({})
  useEffect(()=>{
    const iptal = new AbortController()
    ata({})
    if (yol) istek(yol,undefined,iptal.signal)
      .then(veri=>{ if (!iptal.signal.aborted) ata({yol,veri}) })
      .catch(e=>{ if (!iptal.signal.aborted) ata({yol,hata:e.message}) })
    return ()=>iptal.abort()
  },[istek,yol,surum])
  return sonuc.yol===yol ? sonuc : {}
}

function Grafik({ad,aylar,alanlar}) {
  const max = Math.max(0,...aylar.flatMap(a=>alanlar.map(([k])=>a[k]).filter(Number.isFinite)))
  return <section><h2>{ad}</h2>
    <div className="fn-row">{alanlar.map(([k,etiket],i)=><small key={k} style={{color:renk[i]}}>● {etiket}</small>)}</div>
    {!aylar.length ? <p>Dönem verisi yok.</p> : <div className="fn-chart">{aylar.map(a=>
      <div key={a.ay}><div>{alanlar.map(([k,etiket],i)=><i key={k} title={etiket+' · '+para(a[k])}
        style={{height:(max && Number.isFinite(a[k]) ? a[k]/max*100 : 0)+'%',background:renk[i]}}/>)}</div>
        <small>{a.ay}</small>{alanlar.map(([k],i)=><small key={k} style={{color:renk[i]}}>{para(a[k])}</small>)}</div>)}</div>}
  </section>
}

function Dagilim({ad,liste,tutar}) {
  let pay = 0
  const dilimler = tutar>0 && liste.length>0 && liste.every(x=>Number.isFinite(x[1]) && x[1]>=0) && liste.map(([,n],i)=>{
    const ilk = pay
    pay += n/tutar*100
    return renk[i%renk.length]+' '+ilk+'% '+pay+'%'
  })
  return <section><h2>{ad}</h2>
    {dilimler && <div className="fn-ring" style={{background:'conic-gradient('+dilimler.join(',')+')'}}><b>{para(tutar)}</b></div>}
    {!liste.length && <p>Dağılım verisi yok.</p>}
    {liste.map(([isim,n],i)=><div className="fn-line" key={isim}><span style={{color:renk[i%renk.length]}}>● {isim}</span><b>{para(n)}</b></div>)}
  </section>
}

function indir([ad,baslik,satirlar]) {
  const csv = [baslik,...satirlar].map(row=>row.map(v=>'"'+String(v??'').replace(/^[\s]*[=+@-]/,"'$&").replaceAll('"','""')+'"').join(';')).join('\r\n')
  const link = document.createElement('a')
  link.href = URL.createObjectURL(new Blob(['\uFEFF',csv],{type:'text/csv;charset=utf-8'}))
  link.download = ad+'.csv'
  link.click()
  setTimeout(()=>URL.revokeObjectURL(link.href),1000)
}

const bolumler = ['fatura','odeme','geciken','yas','yaklasan','inceleme']
const adlar = {ad:'Şirket',belge:'Belge',numara:'Fatura no',donem:'Dönem',tarih:'Tarih',vade:'Vade',
  vergi_orani:'Vergi oranı',vergi:'Vergi',tutar:'Tutar',alinan:'Tahsilat',kalan:'Kalan',durum:'Durum',
  vadeDurumu:'Vade durumu',gecikme:'Gecikme',yontem:'Yöntem',referans:'Referans',adet:'Fatura adedi'}
const islemAd = {FATURA:'Fatura oluştur',ODEME:'Manuel ödeme kaydet',DEKONT:'Dekont yükle',DOGRULA:'Ödemeyi doğrula',REDDET:'Ödemeyi reddet',
  IPTAL:'Faturayı iptal et',DUZELT:'Düzeltme faturası oluştur',IADE_TALEP:'İade talep et',IADE_ONAY:'Talebi onayla',
  IADE_RET:'Talebi reddet',IADE_ISLEM:'İşleme al',IADE_TAMAM:'Gerçekleşen iadeyi kaydet'}
const asamalar = {TALEP:'Onay bekliyor',ONAY:'Onaylandı',ISLEM:'İşlemde',RET:'Reddedildi',TAMAM:'Tamamlandı'}
const sonraki = {TALEP:'IADE_ONAY',ONAY:'IADE_ISLEM',ISLEM:'IADE_TAMAM'}
const bugun = () => new Intl.DateTimeFormat('sv-SE',{timeZone:'Europe/Istanbul'}).format(new Date())
const satirDegeri = (x,k) => {
  if (k==='ad') return x.kod+' · '+x.ad
  if (k==='gecikme') return x.aralik || x.gecikme+' gün'
  if (k==='durum') return x.yerine?'Düzeltildi → FTR-'+x.yerine:odemeDurumu[x.durum] || x.durum
  if (k==='vergi_orani') return x[k]==null?'—':'%'+x[k].toLocaleString('tr-TR',{maximumFractionDigits:4})
  if (['tutar','alinan','vergi','kalan'].includes(k)) return para(x[k])
  if (['tarih','vade'].includes(k)) return tarih(x[k])
  return x[k]??'—'
}

function IslemFormu({secim,kapat,kaydet,bekle}) {
  const {tur,x} = secim
  const [uuid] = useState(()=>crypto.randomUUID())
  function gonder(e) {
    e.preventDefault()
    const {dosya,...veri} = Object.fromEntries(new FormData(e.currentTarget))
    if (!veri.oran) delete veri.oran
    if (x.belge?.startsWith('FTR-')) veri.fatura=Number(x.belge.slice(4))
    if (x.belge?.startsWith('ODM-')) {
      veri.odeme=Number(x.belge.slice(4))
      veri.dekontVar=!!x.dekont
    }
    if (x.id && tur.startsWith('IADE_')) {
      veri.talep=x.id
      veri.asama=x.durum
    }
    if (tur==='IADE_TAMAM') veri.teyit=veri.teyit==='on'
    const form = new FormData()
    form.set('veri',new Blob([JSON.stringify({...veri,tur,istek:uuid})],{type:'application/json'}))
    if (dosya?.name) form.set('dosya',dosya)
    kaydet(x.kod,form)
  }
  return <form className="fn-form" onSubmit={gonder}>
    <h3>{islemAd[tur]} · {x.kod} · {x.ad}</h3>
    {x.belge && <p>{x.belge} · Fatura {x.numara} · {para(x.tutar)}
      {tur==='ODEME' && ' · Dönem sonu kalan '+para(x.kalan)}
      {tur==='IADE_TALEP' && ' · İade edilebilir '+para(x.musait)}
      {x.yontem && ' · '+x.yontem+' · '+(x.dekont||'Dekont yok')}
      {x.id && ' · TLP-'+x.id+' · '+asamalar[x.durum]}</p>}
    {tur==='IPTAL' && <p>İptal edilen fatura geçmişte saklanır ve aktif bakiyeden çıkarılır.</p>}
    {tur==='DUZELT' && <p>Eski fatura iptal edilerek yeni numaralı bir kayıtla ilişkilendirilir. Vergi oranını belgeye göre girin.</p>}
    {tur.startsWith('IADE_') && <p>Bu işlem para göndermez. Yalnızca haricen gerçekleştiği teyit edilen iade nakit çıkışına eklenir.</p>}
    <div className="fn-row">
      {['FATURA','DUZELT'].includes(tur) && <>
        <label>Fatura no<input required name="numara" maxLength={80}/></label>
        <label>Dönem<input required name="donem" defaultValue={x.donem} maxLength={80}/></label>
        <label>Fatura tarihi<input required type="date" name="tarih" readOnly={tur==='DUZELT'} defaultValue={bugun()}/></label>
        <label>Vade<input required type="date" name="vade"/></label>
        <label>Vergi oranı (%) · İsteğe bağlı<input type="number" step="0.0001" min="0" max="100" name="oran"/></label>
      </>}
      {tur==='ODEME' && <>
        <label>İşlem referansı<input required name="referans" autoComplete="off" maxLength={120}/></label>
        <label>Ödeme yöntemi<input required name="yontem" maxLength={60}/></label>
      </>}
      {tur==='IADE_TAMAM' && <>
        <label>Harici iade referansı<input required name="referans" autoComplete="off" maxLength={120}/></label>
        <label><span><input type="checkbox" required name="teyit"/> Harici iadenin gerçekleştiğini doğruladım.</span></label>
      </>}
      {['ODEME','FATURA','DUZELT','IADE_TALEP'].includes(tur) && <label>{tur==='IADE_TALEP'?'Kısmi veya tam iade':tur==='ODEME'?'Ödeme tutarı':'Vergi dahil tutar'} (₺)
        <input required name="tutar" type="number" max={tur==='IADE_TALEP'?x.musait:undefined} step="0.01" min="0.01"/></label>}
      {['DEKONT','ODEME'].includes(tur) && <label>Dekont · PDF, JPG, PNG · En fazla 10 MB {tur==='ODEME'?'(isteğe bağlı)':''}
        <input type="file" name="dosya" required={tur==='DEKONT'} accept=".pdf,.png,.jpg,.jpeg"/></label>}
      <label>İşlem gerekçesi<input name="gerekce" required maxLength={500} pattern=".*\S.*"/></label>
    </div>
    <small>Kart, hesap veya kişisel bilgileri açıklamaya ve referansa yazmayın.</small>
    {['ODEME','DEKONT'].includes(tur) && <p>Kayıt ve dekont yükleme tahsilat sayılmaz. Bekleyen tutar yeni ödeme için ayrılır.</p>}
    {tur==='DOGRULA' && <p>Doğrulama tutarı borçtan düşer. Banka kaydını kontrol edin. Bu işlem para çekmez.</p>}
    <div className="fn-row"><button type="submit" className="sa-vurgu" disabled={bekle}>{islemAd[tur]}</button>
      <button type="button" disabled={bekle} onClick={kapat}>Vazgeç</button></div>
  </form>
}

function Yonetim({istek,surum,yenile,param,veri,kod,kendi,f,sekmeler,gun,gunSec,ara,bul,aktif,git,durum,filtre}) {
  const [alan,sirala] = useState(aktif===3?'gecikme':aktif===4?'vade':'tarih')
  const [yon,yonSec] = useState([3,4].includes(aktif)?1:-1)
  const [sayfa,sayfala] = useState(1)
  const [boyut,boyutSec] = useState(10)
  const [secim,ac] = useState(null)
  const [bekle,kilitle] = useState(false)
  const [mesaj,bildir] = useState('')
  const [aranan,araSec] = useState(ara)
  useEffect(()=>{
    const timer=setTimeout(()=>araSec(ara),250)
    return ()=>clearTimeout(timer)
  },[ara])
  const odeme = aktif===1 || aktif===5
  const yas = aktif===3
  const bolum = bolumler[aktif]
  const sorgu = new URLSearchParams({bolum,gun,ara:aranan,durum,alan,yon,sayfa,boyut})
  const sonuc = useKaynak(istek,bolum?'/finans/liste?'+param+'&'+sorgu:'',surum)
  const liste = sonuc.veri
  const satirlar = liste?.kayitlar||[]
  const sayi = Math.max(1,Math.ceil((liste?.toplam||0)/boyut))
  const sutun = yas ? ['gecikme','adet','kalan'] : odeme ?
    ['ad','belge','referans','numara','tarih','yontem','tutar','durum'] :
    ['ad','belge','numara','donem','tarih','vade',...(aktif===2?['gecikme']:[]),'vergi_orani','vergi','tutar','alinan','kalan','durum','vadeDurumu']
  const durumlar = aktif===5?['BEKLIYOR','BASARISIZ','REDDEDILDI']:odeme?Object.keys(odemeDurumu):['Ödendi','Kısmi ödeme','Ödenmedi','Bekliyor','Gecikti','İptal','Düzeltildi']
  const rapor = [sekmeler[aktif],sutun.map(k=>adlar[k]),satirlar.map(x=>sutun.map(k=>satirDegeri(x,k)))]
  function degistir(i) {
    git(i); filtre(''); sayfala(1); ac(null); bildir('')
    if (i===6) { bul(''); araSec('') }
    sirala(i===3?'gecikme':i===4?'vade':'tarih')
    yonSec(i===3||i===4?1:-1)
  }
  async function kaydet(sirket,form) {
    kilitle(true); bildir('')
    try {
      const yanit=await istek('/finans/'+sirket.slice(3)+'/islem',form)
      bildir(yanit.mesaj); ac(null); yenile()
    } catch(e) { bildir(e.message) }
    finally { kilitle(false) }
  }
  async function belge(x) {
    const tur=odeme?'dekont':'fatura'
    try {
      const dosya=await istek('/finans/'+x.kod.slice(3)+'/belgeler/'+tur+'/'+x.belge.slice(4))
      const a=document.createElement('a')
      a.href=URL.createObjectURL(dosya)
      a.download=x.dekont||x.belge+'.pdf'
      a.click()
      setTimeout(()=>URL.revokeObjectURL(a.href),1000)
    } catch(e) { bildir(e.message) }
  }
  function islem(tur,x) {
    ac({tur,x}); bildir('')
    requestAnimationFrame(()=>document.getElementById('fn-islem')?.scrollIntoView({block:'center'}))
  }
  return <section>
    <div className="fn-row">{sekmeler.map((ad,i)=><button key={ad} disabled={bekle} aria-pressed={aktif===i} onClick={()=>degistir(i)}>{ad}</button>)}</div>
    {bolum && <>
      <div className="fn-row">
        <input type="search" maxLength={120} placeholder="Şirket, belge veya yöntem" aria-label="Kayıt ara" value={ara}
          onChange={e=>{bul(e.target.value);sayfala(1)}}/>
        <select aria-label="Durum" value={durum} onChange={e=>{filtre(e.target.value);sayfala(1)}}><option value="">Tüm durumlar</option>
          {durumlar.map(x=><option key={x} value={x}>{odemeDurumu[x]||x}</option>)}</select>
        {aktif===4 && <select aria-label="Yaklaşan vade" value={gun} onChange={e=>{gunSec(Number(e.target.value));sayfala(1)}}>
          {[7,15,30].map(n=><option key={n} value={n}>{n} gün içinde</option>)}</select>}
        <button onClick={()=>{bul('');filtre('');sayfala(1)}}>Temizle</button>
        {aktif===0 && <button disabled={!kod||kod===kendi||!liste?.yonetim||bekle} className="sa-vurgu"
          onClick={()=>islem('FATURA',{kod,ad:veri?.sirketler?.find(s=>s.kod===kod)?.ad})}>＋ Fatura oluştur</button>}
        {[2,4].includes(aktif) && <button disabled title="Bildirim servisi bağlı değil">Hatırlatma gönder</button>}
      </div>
      <small>{liste && !liste.yonetim?'Yönetim için V36 gerekli. ':''}{aktif===0&&!kod?'Fatura oluşturmak için üstten şirket seçin. ':''}
        {odeme?'Manuel doğrulama banka işlemi başlatmaz. Başarısız işlemler salt okunurdur.':'Alacaklar seçilen dönem sonuna göredir. Ödeme kaydında güncel bakiye kontrol edilir.'}</small>
      {aktif===5 && <div className="fn-row">
        {durumlar.map(k=><button key={k} aria-pressed={durum===k} onClick={()=>{filtre(k);sayfala(1)}}>{odemeDurumu[k]}</button>)}
        <button onClick={()=>degistir(1)}>İade için ödeme seç</button>
      </div>}
      {odeme && <div className="fn-refund">
        <h3>İade talepleri</h3>
        <small>{f?.ayar?.iade?'Güncel açık talepler ve dönem içinde kapananlar · Manuel kayıt':'İade yönetimi için V37 gerekli.'}</small>
        {f?.talepler?.length===0 && <p>Talep bulunamadı.</p>}
        {f?.talepler?.map(x=><div className="fn-line" key={x.id}>
          <span>TLP-{x.id} · {x.kod} · {x.ad}<br/><small>{x.belge} · {x.numara} · {tarih(x.tarih)}</small></span>
          <b>{para(x.tutar)}</b><span>{asamalar[x.durum]}</span>
          {sonraki[x.durum] && <div className="fn-row">
            <button disabled={bekle||x.kod===kendi} onClick={()=>islem(sonraki[x.durum],x)}>{islemAd[sonraki[x.durum]]}</button>
            <button disabled={bekle||x.kod===kendi} onClick={()=>islem('IADE_RET',x)}>Reddet</button>
          </div>}
        </div>)}
      </div>}
      <div id="fn-islem">{secim && <IslemFormu key={[secim.tur,secim.x.belge,secim.x.id].join('-')} secim={secim} kaydet={kaydet} kapat={()=>ac(null)} bekle={bekle}/>}</div>
      <p role="status">{mesaj}</p>
      <div className="fn-row"><h2>{sekmeler[aktif]} · {liste?.toplam??'—'}</h2>
        <button disabled={!satirlar.length} onClick={()=>indir(rapor)}>↓ Sayfayı aktar</button></div>
      <div className="fn-scroll"><table><thead><tr>
        {!yas && <th>İşlemler</th>}
        {sutun.map(k=><th key={k}><button onClick={()=>{sirala(k);yonSec(k===alan?-yon:1);sayfala(1)}}>
          {adlar[k]} {alan===k?(yon===1?'↑':'↓'):'↕'}</button></th>)}
      </tr></thead><tbody>{satirlar.map(x=><tr key={x.belge||x.aralik}>
        {!yas && <td>
          {(!odeme||x.dekont) && <button disabled={!liste.yonetim} onClick={()=>belge(x)}>{odeme?'↓ Dekont':'↓ PDF'}</button>}
          {!odeme && !x.iptal && x.alinan===0 && <>
            <button disabled={!f?.ayar?.iade||bekle||x.kod===kendi} onClick={()=>islem('DUZELT',x)}>Düzelt</button>
            <button disabled={!f?.ayar?.iade||bekle||x.kod===kendi} onClick={()=>islem('IPTAL',x)}>İptal et</button>
          </>}
          {x.durum==='DOGRULANDI' && <button disabled={!f?.ayar?.iade||bekle||x.kod===kendi||!x.musait||
            f?.talepler?.some(t=>t.belge===x.belge && sonraki[t.durum])} onClick={()=>islem('IADE_TALEP',x)}>İade talep et</button>}
          {!odeme && x.kalan>0 && <button disabled={x.kod===kendi||!liste.yonetim||bekle} onClick={()=>islem('ODEME',x)}>Ödeme kaydet</button>}
          {odeme && x.durum==='BEKLIYOR' && <div className="fn-row">
            {!x.dekont && <button disabled={x.kod===kendi||!liste.yonetim||bekle} onClick={()=>islem('DEKONT',x)}>Dekont ekle</button>}
            <button disabled={x.kod===kendi||!liste.yonetim||bekle} onClick={()=>islem('DOGRULA',x)}>Doğrula</button>
            <button disabled={x.kod===kendi||!liste.yonetim||bekle} onClick={()=>islem('REDDET',x)}>Reddet</button>
          </div>}
          {x.durum==='BASARISIZ' && <button disabled>Yeniden dene</button>}
        </td>}
        {sutun.map(k=><td key={k} data-value={x[k]}>{satirDegeri(x,k)}</td>)}
      </tr>)}</tbody></table></div>
      {!satirlar.length && <p>{sonuc.hata||(liste?'Bu seçim için kayıt yok.':'Yükleniyor…')}</p>}
      <div className="fn-row"><select aria-label="Sayfa boyutu" value={boyut} onChange={e=>{boyutSec(Number(e.target.value));sayfala(1)}}>
        {[10,25,50].map(n=><option key={n} value={n}>{n} kayıt</option>)}</select>
        <button disabled={!liste||liste.sayfa<=1} onClick={()=>sayfala(liste.sayfa-1)}>Önceki</button>
        {liste?.sayfa||1} / {sayi}
        <button disabled={!liste||liste.sayfa>=sayi} onClick={()=>sayfala(liste.sayfa+1)}>Sonraki</button>
      </div>
    </>}
  </section>
}

export default function FinansIcerigi({veri,istek,surum,yenile,kendi}) {
  const [kod,sec] = useState('')
  const [ay,donem] = useState(6)
  const [ara,bul] = useState('')
  const [durum,filtre] = useState('')
  const [aktif,git] = useState(0)
  const [gun,gunSec] = useState(7)
  const [ilk,ilkSec] = useState('')
  const [son,sonSec] = useState('')
  const param = new URLSearchParams({ay})
  if (kod) param.set('sirketId',kod.slice(3))
  if (ilk) param.set('baslangic',ilk)
  if (son) param.set('bitis',son)
  const panel = useKaynak(istek,'/finans/ozet?'+param,surum)
  const f = panel.veri
  const aylar = f?.aylar||[]
  const trend = f?.abonelikAylar||[]
  const bos = panel.hata || (!f ? 'Yükleniyor…' : 'Bu seçim için kayıt yok.')
  const tum = f?.faturalar||[]
  const faturalar = tum.filter(x=>x.tarih>=f.baslangic)
  const odemeler = f?.odemeler||[]
  const yontemler = Object.entries(f?.yontemler||{})
  const geciken = tum.filter(x=>x.vadeDurumu==='Gecikti')
  const bekleyen = tum.filter(x=>x.vadeDurumu==='Bekliyor' && Date.parse(x.vade)-Date.parse(f.bitis)<=gun*86400000).sort((a,b)=>a.vade.localeCompare(b.vade))
  const raporlar = [
    ['fatura','Fatura Kayıtları',faturalar],['odeme','Ödeme Geçmişi',odemeler],
    ['geciken','Gecikmiş Alacaklar',geciken],['yas','Alacak Yaşlandırma',geciken],
    ['yaklasan','Yaklaşan Ödemeler · '+gun+' gün',bekleyen],['mrr','Abonelik MRR / ARR',trend],
    ['paket','Paket Gelirleri',f?.paketler||[]],['nakit','Nakit Akışı',aylar]
  ]
  const [aktariliyor,kilitle] = useState(false)
  const [hata,bildir] = useState('')
  async function aktar(tur,bicim) {
    kilitle(true); bildir('')
    try {
      const dosya=await istek('/finans/belgeler/rapor/'+tur+'/'+bicim+'?'+param+'&gun='+gun)
      const link=document.createElement('a')
      link.href=URL.createObjectURL(dosya)
      link.download=[kod||'Platform',tur,f.baslangic,f.bitis].join('-')+'.'+bicim
      link.click()
      setTimeout(()=>URL.revokeObjectURL(link.href),1000)
    } catch(e) { bildir(e.message) }
    finally { kilitle(false) }
  }
  const sekmeler = ['Fatura Kayıtları','Ödeme Geçmişi','Gecikmiş Alacaklar','Alacak Yaşlandırma','Yaklaşan Ödemeler','Ödeme İşlemleri','Finansal Raporlar']
  const ayar=f?.ayar
  const hareketler = f?.finansHareketleri?.length ? f.finansHareketleri : [...faturalar.map(x=>({...x,tur:'Fatura'})),...odemeler.map(x=>({...x,tur:odemeDurumu[x.durum]}))]
    .sort((a,b)=>b.tarih.localeCompare(a.tarih)).slice(0,6)
  const kpi = [['MRR','mrr'],['Faturalanan','fatura'],['Doğrulanmış tahsilat','tahsilat'],
    ['Gecikmiş alacak','geciken'],['ARR','arr'],['Beklenen tahsilat','bekleyen'],
    ['Başarısız ödeme','basarisiz'],['Gerçekleşmiş iade','iade']]
  return <main><div className="fn">
    <div className="fn-row"><div><small>SUPER ADMIN / FİNANS</small><h1>Ödeme ve Finans Yönetimi</h1></div>
      <select aria-label="Şirket" value={kod} onChange={e=>sec(e.target.value)}><option value="">Tüm şirketler</option>
        {veri?.sirketler?.map(x=><option key={x.kod} value={x.kod}>{x.ad} · {x.kod}</option>)}</select>
      <select aria-label="Tarih aralığı" value={ilk||son?'':ay} onChange={e=>{ilkSec('');sonSec('');donem(Number(e.target.value))}}><option disabled value="">Özel dönem</option>{[1,3,6].map(n=><option key={n} value={n}>Son {n} ay</option>)}</select>
      <label>Başlangıç <input type="date" value={ilk} onChange={e=>ilkSec(e.target.value)}/></label>
      <label>Bitiş <input type="date" value={son} onChange={e=>sonSec(e.target.value)}/></label>
      <button onClick={yenile}>↻ Yenile</button><button className="sa-vurgu" disabled={aktariliyor||!faturalar.length} onClick={()=>aktar('fatura','xlsx')}>↓ Faturalar · Excel</button>
    </div>
    {hata && aktif!==6 && <p role="alert">{hata}</p>}
    <small role="status">{!f?bos:<>{kod||'Platform'} · {tarih(f.baslangic)} – {tarih(f.bitis)} · Önceki dönem {tarih(f.onceki.baslangic)} – {tarih(f.onceki.bitis)}<br/>
      MRR ve ARR dönem sonu abonelik geliridir. Tahsilatlar doğrulama tarihine göredir. Açık bakiyeler önceki aylardan devreden borçları da içerir.</>}</small>
    <div className="fn-grid">{kpi.map(([ad,k],i)=><section key={ad}><div className="fn-row">{ad}<b style={{color:renk[i%6]}}>{['↗','▤','✓','⚠','↗','◷','×','↩'][i]}</b></div>
      <strong style={{color:renk[i%6]}}>{para(f?.[k])}</strong><small>Önceki dönem · {para(f?.onceki?.[k])}</small></section>)}</div>
    <div className="fn-pair"><Grafik ad="Faturalanan Tutar ve Tahsilat" aylar={aylar} alanlar={[[ 'fatura','Fatura'],['tahsilat','Tahsilat'],['bekleyen','Bekleyen'],['geciken','Gecikmiş']]}/>
      <Dagilim ad="Paket Gelir Dağılımı · Dönem sonu MRR" tutar={f?.mrr} liste={(f?.paketler||[]).map(x=>[x.ad,x.mrr])}/></div>
    <div className="fn-pair"><Grafik ad="Abonelik Gelir Trendi" aylar={trend} alanlar={[['mrr','MRR']]}/>
      <Dagilim ad="Ödeme Yöntemleri · Doğrulanmış" tutar={f?.tahsilat} liste={yontemler}/></div>
    <Grafik ad={'Nakit Akışı · Net '+para(f?.net)} aylar={aylar} alanlar={[['tahsilat','Doğrulanmış giriş'],['iade','İade çıkışı']]}/>
    <section><h2>Finansal Uyarılar</h2>
      <div className="fn-line">Gecikmiş bakiye<b style={{color:renk[3]}}>{para(f?.geciken)}</b></div>
      <div className="fn-line">Dönem sonundaki ilk açık vade<b>{tarih(f?.sonraki)}</b></div>
      <small>{f && <>Gecikmiş fatura · {f.uyarilar.geciken}　Doğrulama bekleyen · {f.uyarilar.bekleyen}　Başarısız ödeme · {f.uyarilar.basarisiz}</>}</small></section>
    <Yonetim key={param.toString()} {...{istek,surum,yenile,param,veri,kod,kendi,f,sekmeler,gun,gunSec,ara,bul,aktif,git,durum,filtre}}/>
    {aktif===6 && <section id="Finansal-Raporlar">
      <div className="fn-row"><h2>Finansal Raporlar</h2>
        <select aria-label="Yaklaşan ödemeler için gün" value={gun} onChange={e=>gunSec(Number(e.target.value))}>
          {[7,15,30].map(n=><option key={n} value={n}>Yaklaşan {n} gün</option>)}
        </select>
      </div>
      <p>Seçilen şirket ve tarih aralığındaki tüm kayıtlar aktarılır. Tutarlar TRY cinsindendir.</p>
      {hata && <p role="alert">{hata}</p>}
      <div className="fn-grid">{raporlar.map(([tur,ad,liste])=>
        <article key={tur}><b>{ad}</b><div className="fn-row">
          {['xlsx','pdf','csv'].map(bicim=><button key={bicim} disabled={aktariliyor||!liste.length}
            onClick={()=>aktar(tur,bicim)}>{bicim==='xlsx'?'Excel':bicim.toUpperCase()}</button>)}
        </div></article>)}</div></section>}
    <div className="fn-pair"><section><h2>Son Finansal Hareketler</h2>{!hareketler.length && <p>{bos}</p>}
      {hareketler.map((x,i)=><div className="fn-line" key={i}><span>{x.kod} · {x.islem||x.tur+' · '+x.numara}<br/><small>{x.zaman?new Date(x.zaman).toLocaleString('tr-TR',{timeZone:'Europe/Istanbul'}):tarih(x.tarih)}</small></span><b>{para(x.tutar)}</b></div>)}</section>
      <section><h2>Yapılandırma Özeti</h2><small>Salt okunur</small>
        {!ayar && <p>{bos}</p>}
        {ayar && Object.entries({'Para birimi':ayar.para,'Şirket':kod||'Tüm şirketler','Saat dilimi':ayar.bolge,
          'Manuel doğrulama':ayar.dekont?'Etkin':'Pasif','İade kaydı':ayar.iade?'Manuel · Kısmi / tam':'Pasif',
          'Ödeme sağlayıcısı':ayar.saglayici?'Etkin':'Bağlı değil','Hatırlatma':ayar.hatirlatma?'Etkin':'Pasif',
          'Resmî e-Fatura':ayar.eFatura?'Etkin':'Bağlı değil'}).map(([ad,v])=>
          <div className="fn-line" key={ad}>{ad}<b>{v??'—'}</b></div>)}</section></div>
  </div></main>
}
