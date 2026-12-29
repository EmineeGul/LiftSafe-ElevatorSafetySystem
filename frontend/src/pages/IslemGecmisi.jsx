import { apiAdresi } from '../services/KimlikDogrulamaServisi.js'
import { useState, useRef } from 'react'
import { useDenetim } from '../hooks/useDenetim.js'
import { etiket } from '../components/SistemAyarlari.jsx'
import '../styles/islem-gecmisi.css'

const kategoriler = ['Tümü','Şirketler','Kullanıcılar','Oturumlar','Rol ve yetki','Teknik operasyon','Abonelik','Finans','Sistem']
const renkler = ['#38d7c5','#649cff','#ffb455','#c38cff','#2cc4f1','#f080a2','#89ce65','#ff7575']
const sonuclar = ['Başarılı','Başarısız','Engellendi','İptal edildi']
const kaynaklar = {KUL:'Hesap yönetimi',RPR:'Denetim raporu',AYR:'Platform ayarları',SRK:'Şirket oluşturma',DRM:'Şirket durumu',PKT:'Paket',YNT:'Şirket yönetimi',
  ABN:'Abonelik görüntüsü',HSP:'Hesap',ASN:'Asansör',BKM:'Bakım',ARZ:'Arıza',MDH:'Müdahale',KRR:'Teknik karar',
  GDN:'Denetim kararı',PLN:'Denetim planı',SLM:'Asansör silme',UYG:'Asansör uygunluğu',KNT:'Bakım kontrolü',ROL:'Rol değişikliği',GUV:'Erişim denetimi'}
const gun = 86400000
const bugun = () => new Intl.DateTimeFormat('sv-SE',{timeZone:'Europe/Istanbul'}).format(new Date())
const ekle = (t,n) => new Date(Date.parse(t)+n*gun).toISOString().slice(0,10)
const donem = n => ({ilk:ekle(bugun(),1-n),son:bugun()})
const tarih = t => new Date(t).toLocaleString('tr-TR',{dateStyle:'short',timeStyle:'short',timeZone:'Europe/Istanbul'})
const miktar = (liste,sec=()=>true) => liste.reduce((n,r)=>n+(sec(r)?r.adet:0),0)
const kisi = r => r.kullanici ? '#'+r.kullanici : r.tur==='Sistem'?'Sistem':'—'
const sirket = r => r.sirket ? 'LS-'+r.sirket : '—'
const deger = v => typeof v==='string' && !/^[A-ZÇĞİÖŞÜ_, ·]+$|^(Aktif|Deneme|Pasif|Askıya alındı|Diğer)$/.test(v) ? '***' : typeof v==='boolean' ? (v?'Açık':'Kapalı') : v ?? '—'
const kartlar = [
  ['Toplam işlem','≡',()=>true],['Başarılı','✓',r=>r.sonuc==='Başarılı'],['Başarısız','×',r=>r.sonuc==='Başarısız'],
  ['Engellenen','⊘',r=>r.sonuc==='Engellendi'],['İptal edilen','↶',r=>r.sonuc==='İptal edildi'],
  ['Kullanıcı işlemi','♙',r=>r.tur==='Kullanıcı'],['Sistem işlemi','◇',r=>r.tur==='Sistem'],['Kritik işlem','△',r=>r.onem==='Kritik']
]
const uyarilar = [
  ['Başarısız girişler',r=>r.girishatasi],
  ['Engellenen işlemler',r=>r.sonuc==='Engellendi'],['Rol ve yetki',r=>r.kategori==='Rol ve yetki'],
  ['Kritik şirket işlemleri',r=>r.kategori==='Şirketler'&&r.onem==='Kritik'],
  ['Finansal iptaller',r=>r.kategori==='Finans'&&r.sonuc==='İptal edildi'],
  ['Yapılandırma değişiklikleri',r=>r.kategori==='Sistem'&&r.sonuc==='Başarılı']
]

function Tablo({sutun,children,durum}) {
  return <div className="sa-tablo"><table><thead><tr>{sutun.map(s=><th key={s}>{s}</th>)}</tr></thead>
    <tbody>{durum ? <tr><td colSpan={sutun.length}>{durum}</td></tr> : children}</tbody></table></div>
}

function Ozet({ozet=[],aktif=[],ilk,son,hata}) {
  const simdi=ozet.filter(r=>r.guncel), once=ozet.filter(r=>!r.guncel)
  const sure=1+(Date.parse(son)-Date.parse(ilk))/gun
  const adim=Math.ceil(sure/31)
  const seriler=Array.from({length:Math.ceil(sure/adim)},(_,i)=>{
    const t=ekle(ilk,i*adim)
    const satir=simdi.filter(r=>r.gun>=t && r.gun<ekle(t,adim))
    return {t,adet:miktar(satir),grup:sonuclar.map(s=>miktar(satir,r=>r.sonuc===s))}
  })
  const max=Math.max(...seriler.map(r=>r.adet))
  const toplam=miktar(simdi)
  let pay=0
  const dagilim=kategoriler.slice(1).map((k,i)=>{
    const adet=miktar(simdi,r=>r.kategori===k)
    const bas=pay
    pay+=adet*100/(toplam||1)
    return {k,adet,renk:renkler[i],dilim:renkler[i]+' '+bas+'% '+pay+'%'}
  })
  return <>
    <div className="sa-kpi">{kartlar.map(([ad,ikon,sec])=>{
      const adet=miktar(simdi,sec), fark=adet-miktar(once,sec)
      return <section key={ad}><div className="sa-satir">{ad}<i>{ikon}</i></div>
        <strong>{hata?'—':adet}</strong><small>Önceki {sure} güne göre {hata?'—':(fark>0?'+':'')+fark}</small></section>
    })}</div>
    <div className="sa-iki"><section><h2>İşlem yoğunluğu</h2>
      {!hata&&<small>İşlem yapan kullanıcı <b>{miktar(aktif,r=>r.guncel)}</b> · Önceki dönem {miktar(aktif,r=>!r.guncel)} · Günlük ortalama {(toplam/sure).toLocaleString('tr-TR',{maximumFractionDigits:1})} işlem</small>}
      <div className="sa-lejant">{sonuclar.map(s=><span key={s}>{s}</span>)} · {adim} günlük</div>
      <div className="sa-grafik">{hata || (!toplam && 'Kayıt yok') || <div className="ig-bar">{seriler.map(({t,adet,grup},i)=>
        <div key={t} title={t+' · '+adet+' işlem · '+sonuclar.map((s,j)=>s+' '+grup[j]).join(' / ')}>
          {grup.map((n,j)=><b key={j} style={{height:n*83/max+'%',background:['#38d7c5','#569cff','#fca842','#c38cff'][j]}}/>)}
          <small>{i%Math.ceil(seriler.length/6)===0?t.slice(5).split('-').reverse().join('.'):''}</small>
        </div>)}</div>}</div></section>
      <section><h2>Kategori dağılımı</h2><div className="ig-dagilim">
        <strong style={toplam?{background:'conic-gradient('+dagilim.map(d=>d.dilim).join(',')+')'}:{}}><span>{hata?'—':toplam}</span></strong>
        <div>{dagilim.map(d=><small key={d.k} style={{color:d.renk}}>{d.k} · {hata?'—':d.adet}</small>)}</div>
      </div></section></div>
    <section id="sa-uyari" tabIndex={-1}><h2>Kritik denetim ve güvenlik uyarıları</h2>
      <small>Güvenlik olayları inceleme gerektirebilir. Tek başına bir olay, ihlal olduğunu göstermez.</small>
      <div className="ig-risk">{uyarilar.map(([ad,sec])=><div key={ad}>{ad}<strong>{hata?'—':miktar(simdi,sec)}</strong></div>)}</div></section>
  </>
}

function Detay({veri:r,hata}) {
  const alanlar=r?[...new Set([...Object.keys(r.eski),...Object.keys(r.yeni)])].filter(k=>r.eski[k]!==r.yeni[k]):[]
  return <section><h2>İşlem detayı</h2>{!r?<p>{hata||'Tablodan bir kayıt seçin.'}</p>:<>
    <p>{r.no} · {tarih(r.zaman)}</p><h3>{r.islem}</h3>
    {[['Hareket türü',r.tur],['İlgili kullanıcı',kisi(r)],['Güncel rol',r.rol],['Şirket',sirket(r)],['Sonuç',r.sonuc],['Önem',r.onem]].map(([ad,v])=>
      <div key={ad} className="sa-satir">{ad}<b>{v||'—'}</b></div>)}
    <h3>Değer karşılaştırması</h3>
    <Tablo sutun={['Alan','Eski','Yeni']} durum={!alanlar.length&&'Gösterilebilir fark yok'}>
      {alanlar.map(k=><tr key={k}><td>{etiket[k]||k}</td><td>{deger(r.eski[k])}</td><td>{deger(r.yeni[k])}</td></tr>)}
    </Tablo>
    <h3>Değişiklik gerekçesi</h3><p>{r.gerekce?'***':'—'}</p>
    <h3>Teknik izlenebilirlik</h3>
    {[['Modül',r.modul],['Kaynak',kaynaklar[r.kaynak]],['Kayıt',r.referans],['Korelasyon kimliği',r.korelasyon]].map(([ad,v])=>
      <div key={ad} className="sa-satir">{ad}<b>{v||'—'}</b></div>)}
  </>}</section>
}

const varsayilan=()=>({...donem(14),sayfa:1,boyut:10,sira:'zaman',yon:'desc'})
export default function IslemGecmisi({token,cikisYap}) {
  const [f,ata]=useState(varsayilan)
  const [secim,sec]=useState(null)
  const [surum,yenile]=useState(0)
  const [uyari,bildir]=useState('')
  const [form,kur]=useState(0)
  const {veri={},hata}=useDenetim(token,cikisYap,'?'+new URLSearchParams(f),surum)
  const {satirlar=[],sekmeler=[],sirketler=[],sonIslemler=[],kritik=[]}=veri
  const toplam=miktar(sekmeler,r=>!f.kategori||r.kategori===f.kategori)
  const {durum:d={}}=veri
  const [mesaj,raporBildir]=useState('')
  const [mesgul,bekle]=useState(false)
  const sonIstek=useRef(null)
  async function indir(bicim) {
    if (mesgul) return
    bekle(true)
    raporBildir('Rapor hazırlanıyor…')
    try {
      const body=JSON.stringify(f)
      const anahtar=bicim+body
      if (sonIstek.current?.anahtar!==anahtar) sonIstek.current={anahtar,id:crypto.randomUUID()}
      const res=await fetch(apiAdresi+'/api/super-admin/islem-gecmisi/rapor/'+bicim+'?istek='+sonIstek.current.id,{
        method:'POST',body,signal:AbortSignal.timeout(60000),
        headers:{Authorization:'Bearer '+token,'Content-Type':'application/json'}
      })
      if ([401,403].includes(res.status)) return cikisYap()
      if (res.status===409) {
        sonIstek.current=null
        return raporBildir('Bu istek için rapor zaten oluşturuldu.')
      }
      if (res.status===413) return raporBildir('Filtreleri 1.000 kayda kadar daraltın.')
      if (!res.ok) throw new Error()
      const link=document.createElement('a')
      link.href=URL.createObjectURL(await res.blob())
      link.download='denetim-'+f.ilk+'-'+f.son+'.'+bicim
      link.click()
      setTimeout(()=>URL.revokeObjectURL(link.href),30000)
      sonIstek.current=null
      raporBildir('Rapor oluşturuldu.')
      yenile(n=>n+1)
    } catch { raporBildir('Rapor indirilemedi.') }
    finally { bekle(false) }
  }
  const no=secim||satirlar[0]?.no
  const detay=useDenetim(token,cikisYap,no?'/'+no:null,surum)
  function degistir(yeni) {
    sec(null)
    ata({...f,sayfa:1,...yeni})
  }
  function uygula(e) {
    e.preventDefault()
    const yeni=Object.fromEntries([...new FormData(e.currentTarget)].filter(([,v])=>v))
    if (yeni.ilk>yeni.son || Date.parse(yeni.son)-Date.parse(yeni.ilk)>92*gun) return bildir('En fazla 93 günlük geçerli bir aralık seçin.')
    bildir('')
    sec(null)
    ata({...varsayilan(),boyut:f.boyut,...(f.kategori?{kategori:f.kategori}:{}),...yeni})
  }
  const bos=hata||'Kayıt yok'
  const ac=r=><button aria-pressed={no===r.no} onClick={()=>{sec(r.no);document.getElementById('ig-detay').focus()}}>{r.no}</button>
  return <main className="ig">
    <div className="sa-satir"><div><small>PLATFORM DENETİMİ</small><h1>İşlem Geçmişi</h1>
      <p>{f.ilk} – {f.son} · İstanbul saati · Kaynak kayıtları</p></div>
      <div className="sa-islemler"><select aria-label="Dönem" value={[7,14,30].find(n=>f.son===bugun()&&donem(n).ilk===f.ilk)||''}
        onChange={e=>{degistir(donem(+e.target.value));kur(form+1);bildir('')}}>
        <option disabled value="">Özel dönem</option>{[7,14,30].map(n=><option key={n} value={n}>Son {n} gün</option>)}</select>
        <button onClick={()=>yenile(surum+1)}>↻ Yenile</button>
        <button className="sa-vurgu" onClick={()=>document.getElementById('ig-rapor').focus()}>Denetim raporu ↓</button></div></div>
    {hata&&<p role="status">{hata}</p>}
    <Ozet ozet={veri.ozet} aktif={veri.aktif} ilk={f.ilk} son={f.son} hata={hata}/>
    <section><div className="ig-tabs">{kategoriler.map((k,i)=><button key={k} aria-pressed={(f.kategori||'Tümü')===k}
      onClick={()=>{const yeni={...f,sayfa:1}; if(i) yeni.kategori=k; else delete yeni.kategori; sec(null);ata(yeni)}}>
      {k} · {hata?'—':miktar(sekmeler,r=>!i||r.kategori===k)}</button>)}</div>
      <form key={form} className="sa-islemler" onSubmit={uygula}>
        <input type="search" name="ara" maxLength={80} defaultValue={f.ara} aria-label="Arama" placeholder="İşlem, modül, referans veya korelasyon"/>
        {['ilk','son'].map((k,i)=><label key={k}>{i?'Bitiş':'Başlangıç'} <input name={k} type="date" defaultValue={f[k]} max={bugun()} min="2000-01-01" required/></label>)}
        {['sirket','kullanici'].map((k,i)=><input key={k} name={k} type="number" min="1" defaultValue={f[k]} placeholder={i?'Kullanıcı no':'Şirket no'} aria-label={i?'Kullanıcı no':'Şirket no'}/>)}
        {Object.entries({sonuc:['Sonuç',...sonuclar],onem:['Önem','Normal','Yüksek','Kritik'],tur:['Tür','Kullanıcı','Sistem'],kaynak:['Kaynak',...Object.keys(kaynaklar)],
          sira:['Sıralama','zaman','islem','sonuc','onem','sirket','kullanici','kategori'],yon:['Yön','desc','asc']}).map(([k,[ad,...liste]])=>
          <select key={k} aria-label={ad} name={k} defaultValue={f[k]}>{!['yon','sira'].includes(k)&&<option value="">{ad}</option>}
            {liste.map(v=><option key={v} disabled={v==='RPR'&&!d.hazir} value={v}>{kaynaklar[v]||({zaman:'Tarih',islem:'İşlem',sonuc:'Sonuç',onem:'Önem',sirket:'Şirket',kullanici:'Kullanıcı',kategori:'Kategori',desc:'Azalan',asc:'Artan'})[v]||v}</option>)}</select>)}
        <button className="sa-vurgu">Filtrele</button><button type="button" onClick={()=>{ata(varsayilan());sec(null);kur(form+1);bildir('')}}>Temizle</button>
      </form>{uyari&&<p role="alert">{uyari}</p>}</section>
    <div className="sa-iki"><section><div className="sa-satir"><h2>Merkezi Audit Log</h2><small>{hata||toplam+' kayıt'}</small></div>
      <Tablo sutun={['İşlem no','Tarih','Kullanıcı','Şirket','Kategori','İşlem','Sonuç','Önem']} durum={!satirlar.length&&bos}>
        {satirlar.map(r=><tr key={r.no}><td>{ac(r)}</td><td>{tarih(r.zaman)}</td><td>{kisi(r)}</td><td>{sirket(r)}</td>
          <td>{r.kategori}</td><td>{r.islem}</td><td>{r.sonuc}</td><td>{r.onem}</td></tr>)}</Tablo>
      <div className="sa-islemler"><select aria-label="Sayfa boyutu" value={f.boyut} onChange={e=>degistir({boyut:+e.target.value})}>
        {[10,25,50,100].map(n=><option key={n}>{n}</option>)}</select>
        <button disabled={f.sayfa===1} onClick={()=>degistir({sayfa:f.sayfa-1})}>Önceki</button>
        {f.sayfa} / {Math.max(1,Math.ceil(toplam/f.boyut))}
        <button disabled={f.sayfa*f.boyut>=toplam||f.sayfa*f.boyut>100000} onClick={()=>degistir({sayfa:f.sayfa+1})}>Sonraki</button></div>
      {toplam>100000+f.boyut&&<small>Daha eski kayıtlar için dönemi daraltın.</small>}
      <small>Aktif kullanıcı sayısı, dönemde işlem yapan benzersiz kullanıcıları kapsar. Kimliği doğrulanmamış girişler bu sayıya dahil edilmez.</small>
    </section><div id="ig-detay" tabIndex={-1}><Detay {...detay}/></div></div>
    <section><h2>Şirket bazlı işlem analizi</h2><small>En çok işlem gören 10 şirket</small>
      <Tablo sutun={['Şirket','İşlem','Aktif kullanıcı','İşlem günü','Toplamdaki pay','Başarısız','Kritik','Son işlem']} durum={!sirketler.length&&bos}>
        {sirketler.map(r=><tr key={r.sirket}><td>{sirket(r)}</td><td>{r.adet}</td><td>{r.aktif}</td><td>{r.gun}</td>
          <td><meter min="0" max={toplam} value={r.adet}/> %{(100*r.adet/toplam).toLocaleString('tr-TR',{maximumFractionDigits:1})}</td>
          <td>{r.hata}</td><td>{r.kritik}</td><td>{tarih(r.son)}</td></tr>)}</Tablo></section>
    <div className="ig-alt">{[
      ['Kimlik doğrulama ve oturum hareketleri','Oturumlar'],['Kullanıcı, rol ve yetki değişiklikleri','Rol ve yetki','Kullanıcılar'],
      ['Teknik operasyon işlem geçmişi','Teknik operasyon'],['Abonelik ve finansal işlem geçmişi','Abonelik','Finans'],
      ['Sistem yapılandırma değişiklikleri','Sistem']
    ].map(([ad,...grup])=>{
      const liste=sonIslemler.filter(r=>grup.includes(r.kategori)).slice(0,5)
      return <section key={ad}><h2>{ad}</h2><Tablo sutun={['İşlem no','Tarih','Kullanıcı','İşlem','Sonuç']} durum={!liste.length&&bos}>
        {liste.map(r=><tr key={r.no}><td>{ac(r)}</td><td>{tarih(r.zaman)}</td><td>{kisi(r)}</td><td>{r.islem}</td><td>{r.sonuc}</td></tr>)}
      </Tablo></section>
    })}
      <section><h2>Kritik işlem zaman çizelgesi</h2>{kritik.length?kritik.map(r=>
        <div className="ig-zaman" key={r.no}>{ac(r)} {r.islem}<small>{tarih(r.zaman)} · {sirket(r)} · {kisi(r)} · {r.sonuc}</small></div>):<p>{bos}</p>}</section>
      <section><h2>Audit Log bütünlük ve saklama durumu</h2>
        <small>{f.sirket?'LS-'+f.sirket:'Tüm platform'} · Tüm dönemler</small>
        {[['Toplam kayıt',d.toplam],['En eski kayıt',d.ilk&&tarih(d.ilk)],['En yeni kayıt',d.son&&tarih(d.son)],
          ['Bütünlük kontrolü',!d.kontrol?'Kontrol edilmedi':d.sorun>0?d.sorun+' uyuşmazlık':d.toplam>0&&d.sorun===0?'Doğrulandı':'Kayıt yok'],
          ['Son kontrol',d.kontrol&&tarih(d.kontrol)],['Saklama politikası',d.saklama],['Arşiv durumu',d.arsiv]]
          .map(([k,v])=><div className="sa-satir" key={k}>{k}<b>{v??'—'}</b></div>)}</section>
    </div>
    <section id="ig-rapor" tabIndex={-1}><h2>Denetim raporu</h2>
      <small>{d.hazir?'Aktif filtreler · En fazla 1.000 kayıt · Arama metni gizlenir':'Raporlama etkin değil'}</small>
      <div className="sa-islemler">{[['Excel','xlsx'],['CSV','csv'],['PDF','pdf']].map(([k,t])=>
        <button disabled={!d.hazir||mesgul||!toplam||toplam>1000} onClick={()=>indir(t)} key={k}>↓ {k}</button>)}</div>
      <small role="status">{mesaj}</small></section>
  </main>
}
