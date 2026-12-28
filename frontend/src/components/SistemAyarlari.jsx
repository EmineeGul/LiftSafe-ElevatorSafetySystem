import { apiAdresi } from '../services/KimlikDogrulamaServisi.js'
import { bildirimler } from '../utils/kullaniciAlanlari.js'
import { usePlatformAyarlari } from '../hooks/usePlatformAyarlari.js'
import { useEffect, useRef, useState } from 'react'
import '../styles/sistem-ayarlari.css'

const yok = 'Yapılandırılmadı'
const kilit = 'Zorunlu'
const bolumler = [
  ['Genel Platform Ayarları', [
    ['Platform adı','LiftSafe'], ['Varsayılan dil','Türkçe',['Türkçe']],
    ['Destek e-postası',null,'email'], ['Destek telefonu',null,'tel'],
    ['Zaman dilimi',null,['Europe/Istanbul','UTC']], ['Tarih biçimi',null,['GG.AA.YYYY','YYYY-AA-GG']],
    ['Saat biçimi',null,['24','12']], ['Varsayılan tema','Koyu',['Koyu']]]],
  ['Şirket ve Multi-Tenant Ayarları', [
    ['Şirket kodu ön eki','LS-'], ['Varsayılan şirket durumu',null,['true','false']],
    ['Şirket başına kullanıcı sınırı',null,'number'], ['Şirket başına asansör sınırı',null,'number']],
    ['Şirket izolasyonu','Şirket bazlı yetki denetimi','Kendi şirketinde kritik işlem kısıtı'],
    ['Otomatik şirket kaydı','Şirkete özel alan adı']],
  ['Kimlik Doğrulama ve Güvenlik', [
    ['En az parola uzunluğu',null,'number'], ['JWT süresi (dakika)',null,'number'],
    ['Başarısız giriş sınırı',null,'number'], ['Hesap kilidi (dakika)',null,'number']],
    ['Kimlik doğrulama','JWT geçerlilik denetimi','Parolaların güvenli saklanması'],
    ['Çok faktörlü kimlik doğrulama','IP izin listesi','Oturum yönetimi']],
  ['Rol ve Yetki Politikaları', [
    ['Varsayılan kullanıcı rolü',null,['SECIM','TEKNISYEN','DENETCI']]],
    ['Rol tabanlı erişim','Sistem ayarlarına yalnızca SUPER_ADMIN erişimi'],['Özel rol tanımlama']],
  ['Abonelik Politikaları', [
    ['Azami deneme (gün)',null,'number'], ['Yenileme bildirimi (gün)',null,'number'],
    ['Varsayılan dönem',null,['Aylık','Yıllık']], ['Uzatma başına ek süre (gün)',null,'number']],
    [],['Otomatik yenileme','Süre dolunca otomatik askıya alma']],
  ['Finans ve Faturalandırma', [
    ['Para birimi',null,['TRY','USD','EUR']], ['KDV oranı (%)',null,'number'],
    ['Fatura ön eki',null], ['Azami vade (gün)',null,'number']],
    ['Manuel ödeme doğrulaması'],['Otomatik fatura oluşturma','E-fatura entegrasyonu']],
  ['Operasyonel Sistem Kuralları', [
    ['Bakım planlama ufku (gün)',null,'number'], ['Denetim planlama ufku (gün)',null,'number'],
    ['Arıza müdahale planı sınırı (saat)',null,'number']],
    ['Teknik güvenlik kontrolleri','Uygunluk değerlendirme kuralları'],['Otomatik teknisyen atama']],
  ['Bildirim Ayarları', [],[],['Otomatik bildirim gönderimi']],
  ['Dosya ve Depolama', [
    ['Şirket kotası (GB)',null,'number'], ['Dosya boyutu sınırı (MB)',null,'number'],
    ['İzin verilen dosya türleri',null,['TUMU','PDF_JPG_PNG','JPG_PNG','PDF']], ['Depolama sağlayıcısı',undefined,'pasif']],
    ['Dosya türü ve boyut denetimi','Şirket kapsamı ve yetki denetimi'],['Harici depolama']],
  ['Yedekleme ve Kurtarma', [
    ['Planlanan saat',undefined,'pasif']],[],['Otomatik yedekleme ayarı']],
  ['Sistem İzleme ve Loglar', [
    ['Metrik aralığı (sn)',null,['15','30']], ['API P95 (ms)',null,'number'],
    ['CPU eşiği (%)',null,'number'], ['RAM eşiği (%)',null,'number'],
    ['Disk eşiği (%)',null,'number'], ['5xx hata eşiği (%)',null,'number']],
    ['Audit Log','Hassas log verilerini maskeleme'],['Harici log aktarımı']],
  ['CI/CD ve Entegrasyonlar', []],
  ['Veri Saklama ve Gizlilik', [
    ['Teknik log görünürlüğü (gün)',null,'number'], ['Güvenlik olayı görünürlüğü (gün)',null,'number']],
    ['Kişisel verilere erişim denetimi'],['Otomatik anonimleştirme']],
  ['Bakım Modu ve Sistem Duyuruları', [
    ['Başlangıç zamanı',null,'datetime-local'], ['Bitiş zamanı',null,'datetime-local'],
    ['Sistem duyurusu',null,['KAPALI','BAKIM','GUNCELLEME']]]]
]
export const etiket = {
  cpu:'CPU eşiği (%)',ram:'RAM eşiği (%)',disk:'Disk eşiği (%)',hataOrani:'5xx hata eşiği (%)',
  metrikSn:'Metrik aralığı (sn)',p95:'API P95 (ms)',gizle:'Teknik olay türlerini de maskele',
  logGun:'Teknik log görünürlüğü (gün)',olayGun:'Güvenlik olayı görünürlüğü (gün)',
  baslangic:'Başlangıç zamanı',bitis:'Bitiş zamanı',duyuru:'Sistem duyurusu',bakimModu:'Bakım modunu etkinleştir',
  ad:'Platform adı', bolge:'Zaman dilimi', tarih:'Tarih biçimi', saat:'Saat biçimi',
  sirketAktif:'Varsayılan şirket durumu', kullaniciSiniri:'Şirket başına kullanıcı sınırı',
  asansorSiniri:'Şirket başına asansör sınırı', minimum:'En az parola uzunluğu',
  jwt:'JWT süresi (dakika)', deneme:'Başarısız giriş sınırı', kilit:'Hesap kilidi (dakika)',
  ilkGiris:'Yeni kullanıcıda ilk parola değişimini zorunlu tut', rol:'Varsayılan kullanıcı rolü',
  tekRol:'Yeni kullanıcıya tek rol ata',
  denemeGun:'Azami deneme (gün)', ekGun:'Uzatma başına ek süre (gün)', yenileme:'Manuel yenilemeye izin ver',
  otomatikTercih:'Otomatik yenileme tercihi açılabilsin', paketDegisimi:'Paket yükseltme ve düşürme',
  fiyatDegisimi:'Paket fiyatlarını düzenleme', ozelKota:'Özel kota tanımlama',
  kdv:'KDV oranı (%)', onEk:'Fatura ön eki', vade:'Azami vade (gün)', kismiOdeme:'Kısmi ödeme',
  dekontZorunlu:'Ödeme doğrulamasında dekont zorunlu', iade:'Yeni iade talebi', kismiIade:'Kısmi iade',
  seriZorunlu:'Yeni asansör için seri numarası zorunlu', bakimGun:'Bakım planlama ufku (gün)',
  denetimGun:'Denetim planlama ufku (gün)', mudahaleSaat:'Arıza müdahale planı sınırı (saat)',
  dosyaMb:'Dosya boyutu sınırı (MB)', kotaGb:'Şirket kotası (GB)', uzantilar:'İzin verilen dosya türleri',
  teknisyenIndirme:'Teknisyenler görevlerine ait bakım dosyalarını indirebilsin',
  ...Object.fromEntries(bildirimler.filter(([, ,sabit]) => !sabit).map(([key,ad]) => [key,ad+' bildirimi']))
}
const switchler = {10:['gizle'],13:['bakimModu'],2:['ilkGiris'],3:['tekRol'],4:['yenileme','otomatikTercih','paketDegisimi','fiyatDegisimi','ozelKota'],
  5:['kismiOdeme','dekontZorunlu','iade','kismiIade'],6:['seriZorunlu'],8:['teknisyenIndirme']}
const opsiyonel = new Set(['denemeGun','ekGun','kdv','vade'])
const anahtar=Object.fromEntries(Object.entries(etiket).map(([key,ad]) => [ad,key]))
function goster(key,v) {
  if (key==='duyuru') return ({KAPALI:'Kapalı',BAKIM:'Bakım çalışması planlandı.',GUNCELLEME:'Sistem güncellendi.'})[v]
  if (opsiyonel.has(key) && v===-1) return 'Mevcut kural'
  if (key==='uzantilar') return ({TUMU:'Modülün izin verdikleri',PDF_JPG_PNG:'PDF, JPG, JPEG, PNG',JPG_PNG:'JPG, JPEG, PNG',PDF:'Yalnız PDF'})[v]
  if (key==='jwt' && v==null) return 'Ortam varsayılanı'
  if (key==='sirketAktif') return String(v)==='true'?'Aktif':'Pasif'
  if (key==='saat') return v+' saat'
  if (key==='rol') return ({SECIM:'Elle seç',TEKNISYEN:'Teknisyen',DENETCI:'Denetçi'})[v]
  if (typeof v==='boolean') return v?'Açık':'Kapalı'
  return v===''?'Boş':String(v)
}
const zaman = t => t ? new Date(t).toLocaleString('tr-TR') : 'Veri Yok'
const zorunlu = bolumler.flatMap(([, ,kurallar=[]]) => kurallar)
const renkler = ['#38d7c5','#ffba65','#b694ff','#65a5ff','#74c8fc','#4bd8a2']
const simgeler = [
  'M4 6h16M4 12h16M4 18h16M9 3v6m6 0v6m-7 0v6',
  'M12 2l9 4v6q0 6-9 10Q3 18 3 12V6zM8 12l3 3 5-6',
  'M3 4h18v16H3zM3 9h18m-12 0v11',
  'M3 12h4l3-8 4 16 3-8h4',
  'M8 4v6m8-6v6M5 10h14v2a7 7 0 0 1-14 0zM12 19v3',
  'M5 3h14v18H5zM9 8h6m-6 4h6m-6 4h3'
]
function Simge({ i }) {
  return <svg aria-hidden="true" viewBox="0 0 24 24"><path d={simgeler[i%6]} /></svg>
}

function Anahtar({ ad, sabit }) {
  return <label className="ayar-anahtar"><span>{ad}</span><small>{sabit ? kilit : yok}</small>
    <input type="checkbox" role="switch" checked={sabit} disabled /></label>
}

function EkAlan({ i,veri,kontrol, logo, taslak, degistir, pasif }) {
  if (i===0) return <div className="ayar-logo"><img src={logo} alt="LiftSafe" />
    <div><b>Platform logosu</b><small>Mevcut logo korunuyor</small></div><button disabled>Logo değiştir</button></div>
  if (i===3) return <div className="sa-tablo"><table><thead><tr><th>Rol</th><th>Sistem ayarları</th><th>Yetki düzenleme</th></tr></thead>
    <tbody>{['SUPER_ADMIN','Şirket yöneticisi','Teknisyen','Denetçi'].map((rol,j) =>
      <tr key={rol}><td>{rol}</td><td>{j===0?'Erişebilir':'Kapalı'}</td><td>{yok}</td></tr>)}</tbody></table></div>
  if (i===7) return <div className="sa-tablo"><table><thead><tr><th>Bildirim türü</th><th>Uygulama</th><th>E-posta</th><th>SMS</th></tr></thead>
    <tbody>{bildirimler.map(([key,ad,sabit]) => <tr key={key}><td>{ad}{sabit && <small>Zorunlu</small>}</td>
      <td><input aria-label={ad+' uygulama'} type="checkbox" checked={!!sabit || !!taslak[key]}
        disabled={pasif || sabit || !(key in taslak)} onChange={e => degistir(key,e.target.checked)} /></td>
      {['E-posta','SMS'].map(kanal => <td key={kanal}><input aria-label={ad+' '+kanal+' '+yok} type="checkbox" disabled /></td>)}</tr>)}</tbody>
    </table><small>Uygulama sütunu kullanıcıların seçebileceği bildirimleri belirler. E-posta ve SMS · {yok}</small></div>
  if (i===9) {
    const y=veri?.yedek
    return <>{[['Sıklık (saat)',y?.frequencyHours],['Saklama (gün)',y?.retentionDays],['Son kayıt',zaman(y?.time)],
      ['Yedek',y?.status],['Bütünlük',y?.integrity],['Geri yükleme testi',y?.restoreTest]].map(([ad,v]) =>
      <div className="ayar-satir" key={ad}>{ad}<b>{v ?? 'Veri yok'}</b></div>)}
      <small>Harici yedekleme raporu · Salt okunur</small></>
  }
  if (i===10) return <small>0 ortam eşiğini korur. P95 için 0 uyarıyı kapatır. Teknik log toplayıcı · {veri?.log==null?'Bilinmiyor':veri.log?'Etkin':'Pasif'}</small>
  if (i===11) return <><div className="ayar-entegrasyon">{['Jenkins','GitHub','PostgreSQL','Actuator','JaCoCo'].map((ad,j) =>
    <div key={ad}><Simge i={j} /><b>{ad}</b><small>{veri?.[ad] ?? veri?.mesaj ?? 'Bilinmiyor'}</small><button disabled>Devre dışı bırak</button></div>)}</div>
    <button disabled={pasif || veri?.bekle} onClick={() => kontrol()}>Bağlantıları kontrol et</button>
    <small>Salt okunur · Sonuçlar 90 saniyeye kadar önbellekte kalır.</small></>
  if (i===12) return <small>İzleme görünürlüğü 1–7 gün. Saklama süreleri değişmez. Yasal, finansal, teknik ve Audit Log kayıtları silinmez.</small>
  if (i===13) return <p className="ayar-not">İstanbul saati. İki tarih de boşsa bakım hemen başlar. Bakım yalnızca paket, abonelik ve profil fotoğrafı değişikliklerini durdurur. Güvenlik kayıtları erişilebilir. Seçilen duyuru kayıttan itibaren tüm oturumlarda gösterilir.</p>
  return null
}

export default function SistemAyarlari({ kirli,logo, token, cikisYap }) {
  const {panel,taslak,degistir,uygula,yukle,bekle,mesaj,gerekce,sec:gerekceSec,parola,onay,cakisma,vazgec}
    = usePlatformAyarlari(token,cikisYap)
  const eski=panel && {...panel.kayit.ayar,...panel.kayit.ayar.ek}
  const pasif=!panel || bekle || cakisma
  const durum=bekle?'Bekleyin…':cakisma?'Sürüm değişti':onay?'Doğrulandı':!panel?'Erişilemiyor':'Bağlı'
  useEffect(() => {
    if (!eski) return
    const onceki=document.title
    document.title=eski.ad+' · Sistem Ayarları'
    return () => { document.title=onceki }
  },[eski?.ad])
  const [aktif, sec] = useState(0)
  const menu = useRef(null)
  const alan = useRef([])
  const fark = eski ? Object.keys(etiket).filter(key => taslak[key] !== eski[key]) : []
  const [veri,durumAta]=useState(null)
  async function kontrol(signal) {
    durumAta({bekle:true,mesaj:'Kontrol ediliyor…'})
    try {
      const res=await fetch(apiAdresi+'/api/super-admin/sistem-izleme/baglantilar?kontrol='+(!signal),{
        headers:{Authorization:'Bearer '+token},cache:'no-store',signal:AbortSignal.any([AbortSignal.timeout(15000),...(signal?[signal]:[])])})
      if (!res.ok) throw Error()
      const data=await res.json()
      if (!signal?.aborted) durumAta(data)
    } catch { if (!signal?.aborted) durumAta({mesaj:'Kontrol edilemedi'}) }
  }
  useEffect(() => {
    const iptal=new AbortController()
    kontrol(iptal.signal)
    return () => iptal.abort()
  },[token])
  useEffect(() => {
    kirli.current=!!fark.length
    function uyar(e) { e.preventDefault(); e.returnValue='' }
    if (kirli.current) window.addEventListener('beforeunload',uyar)
    return () => { kirli.current=false; window.removeEventListener('beforeunload',uyar) }
  },[kirli,fark.length])
  function aktar() {
    const ayar=Object.fromEntries(Object.keys(etiket).map(k => [k,['ad','onEk'].includes(k)?'***':eski[k]]))
    const link=document.createElement('a')
    link.href=URL.createObjectURL(new Blob([JSON.stringify({surum:panel.kayit.surum,ayar},null,2)],{type:'application/json'}))
    link.download='platform-ayarlari.json'
    link.click()
    setTimeout(() => URL.revokeObjectURL(link.href),1000)
  }
  function varsayilan(i,liste) {
    const temel={...panel.varsayilan,...panel.varsayilan.ek}
    const keys=[...liste.map(([ad]) => anahtar[ad]),...(switchler[i]||[]),...(i===7?bildirimler.map(([k]) => k):[])]
    keys.filter(k => k in taslak && k in temel).forEach(k => degistir(k,temel[k]))
  }
  const kartlar = [['Ayar kategorisi',bolumler.length],['Zorunlu kural',zorunlu.length],['Değişiklik',fark.length],
    ['Aktif kategori',String(aktif+1).padStart(2,'0')],['Ayar servisi',durum],['Sürüm',panel?.kayit.surum ?? '—']]
  useEffect(() => {
    if (onay) document.getElementById('ayar-onay')?.focus()
  },[onay])
  function git(i) {
    alan.current[i].focus({preventScroll:true})
    alan.current[i].scrollIntoView({block:'start'})
    sec(i)
  }
  useEffect(() => {
    function izle() {
      const sinir = getComputedStyle(menu.current).display === 'flex' ? 105 : 54
      const index = alan.current.findLastIndex(el => el.getBoundingClientRect().top <= sinir)
      sec(Math.max(index,0))
    }
    izle()
    window.addEventListener('scroll',izle,{passive:true})
    return () => window.removeEventListener('scroll',izle)
  },[])
  useEffect(() => {
    const nav=menu.current, el=nav.children[aktif]
    if (nav.scrollWidth>nav.clientWidth) nav.scrollLeft=el.offsetLeft-nav.clientWidth/2+el.offsetWidth/2
    if (nav.scrollHeight>nav.clientHeight) nav.scrollTop=el.offsetTop-nav.clientHeight/2
  },[aktif])
  return <main className="ayar">
    <div className="sa-satir"><div><small>PLATFORM YÖNETİMİ</small><h1>Sistem Ayarları</h1>
      <p>Platform kurallarını ve entegrasyonları yönetin.</p></div>
      <div className="sa-islemler"><button disabled={pasif} onClick={aktar}>Kayıtlı ayarları dışa aktar</button><button onClick={() => document.getElementById('ayar-gecmis').focus()}>Değişiklik geçmişi</button>
        <button className="sa-vurgu" disabled={pasif || !fark.length} onClick={() => uygula(onay)}>{onay?'Kaydet':'Doğrula'}</button></div>
    </div>
    {(!panel || cakisma) && !bekle && <div className="sa-durum" role="alert">{mesaj}
      <button onClick={() => { if (!fark.length || window.confirm('Kaydedilmemiş ayarlar bırakılsın mı?')) yukle() }}>{cakisma?'Taslağı bırak ve güncel sürümü yükle':'Tekrar dene'}</button></div>}
    <div className="ayar-kartlar">{kartlar.map(([ad,deger],i) => <section key={ad} style={{'--renk':renkler[i]}}>
      <Simge i={i} />{ad}<strong>{deger}</strong></section>)}</div>
    <div className="ayar-govde">
      <nav ref={menu} aria-label="Ayar kategorileri">{bolumler.map(([ad],i) =>
        <button key={ad} aria-current={aktif===i?'location':undefined} onClick={() => git(i)}>
          <span>{String(i+1).padStart(2,'0')}</span>{ad}</button>)}</nav>
      <div className="sa-kolon">
        {bolumler.map(([ad,liste,kurallar=[],desteksiz=[]],i) =>
          <section key={ad} ref={el => { alan.current[i]=el }} tabIndex={-1}>
            <h2><Simge i={i} />{ad}</h2>
            {liste.length>0 && <div className="ayar-form">{liste.map(([isim,sabit,tur]) => {
              const key=anahtar[isim]
              const props = { disabled:!key || !(key in taslak) || pasif, value:key ? (opsiyonel.has(key) && taslak[key]===-1 ? '' : taslak[key] ?? '') : sabit ?? '',
                onChange:e => {
                  const v=e.target.value
                  degistir(key,key==='sirketAktif'?v==='true':tur==='number'||key==='metrikSn'?
                    (v===''?(key==='jwt'?null:opsiyonel.has(key)?-1:''):Number(v)):v)
                } }
              return <label key={isim}>{isim}
                {Array.isArray(tur) ? <select {...props}>{props.value==='' && <option value="" disabled>{yok}</option>}
                  {tur.map(v => <option key={v} value={v}>{goster(key,v)}</option>)}</select> :
                  <input {...props} type={tur==='pasif'?'text':tur || 'text'} placeholder={opsiyonel.has(key) && panel ? 'Mevcut kural' : key==='onEk' && panel ? 'Ön ek yok' : key==='jwt' && panel ? 'Ortam · '+panel.varsayilanSaniye+' sn' : yok}
                    min={tur==='number'?0:undefined} max={isim.includes('%')?100:undefined} maxLength={100} />}
              </label>
            })}</div>}
            {i===0 && <small>Tarih ve saat tercihleri yeni kullanıcılar için geçerlidir.</small>}
            {i===1 && <small>Kayıt sınırı 0 ise platform ek sınır koymaz. Şirket paketleri değişmez.</small>}
            {i===2 && <small>Parola 12–20 karakter aralığında bir alt sınıra sahiptir. JWT için 5–120 dakika girin veya ortam süresini kullanmak için boş bırakın. Kilit için 3–10 deneme ve 1–60 dakika girin. İki alan da 0 ise kilit kapalıdır.</small>}
            {i===4 && <small>Boş alanlar mevcut sınırları korur. Deneme paket süresini aşamaz. Otomatik yenileme tercihi işlem başlatmaz.</small>}
            {i===5 && <small>Yeni faturalar için geçerlidir. Boş oran ve vade mevcut kuralları korur. Ön ek büyük harf, rakam ve tire içerebilir.</small>}
            {i===6 && <small>Yeni planlar için ileri tarih sınırı uygulanır. Arıza süresi tespit anından başlar. 0 ek sınır koymaz.</small>}
            {i===8 && <small>0 ek sınır koymaz. Modülün dosya kısıtları her zaman geçerlidir. Yeni yüklemeler şirket kotasına tabidir.</small>}
            {switchler[i]?.map(key =>
              <label key={key} className="ayar-anahtar"><span>{etiket[key]}</span>
                <input type="checkbox" role="switch" disabled={pasif || !(key in taslak)} checked={!!taslak[key]} onChange={e => degistir(key,e.target.checked)} /></label>)}
            <EkAlan {...{i,veri,kontrol,logo,taslak,degistir,pasif}} />
            <button disabled={pasif || !panel?.varsayilan || [9,11].includes(i)} onClick={() => varsayilan(i,liste)}>Kategori varsayılanlarını taslağa al</button>
            {kurallar.map(k => <Anahtar key={k} ad={k} sabit />)}
            {desteksiz.map(k => <Anahtar key={k} ad={k} sabit={false} />)}
            {i===1 && <p className="ayar-bilgi">Şirket verileri birbirinden ayrılır. İzolasyon kapatılamaz.</p>}
          </section>)}
        <section id="ayar-gecmis" tabIndex={-1}><h2>Değişiklik geçmişi</h2>
          <div className="sa-tablo"><table><thead><tr>{['Tarih','Yönetici','Alan','Eski değer','Yeni değer','Gerekçe'].map(v => <th key={v}>{v}</th>)}</tr></thead>
            <tbody>{panel?.gecmis.length ? panel.gecmis.flatMap(h => Object.keys(h.yeni).filter(k => etiket[k]).map(k =>
              <tr key={h.surum+'-'+k}><td>{zaman(h.zaman)}</td><td>#{h.yonetici}</td><td>{etiket[k]}</td>
                <td>{goster(k,h.eski[k])}</td><td>{goster(k,h.yeni[k])}</td><td>{h.gerekce}</td></tr>))
              : <tr><td colSpan={6}>Veri Yok</td></tr>}</tbody></table></div></section>
        <section className="ayar-kritik"><h2>Kritik işlemler</h2><small>Bu işlemler platformun tamamını etkiler. {yok}.</small>
          <div className="ayar-form">{['Oturumları sonlandır','Önbelleği temizle'].map(v =>
            <button key={v} disabled>{v}</button>)}</div></section>
      </div>
      <aside className="sa-kolon ayar-ozet" aria-label="Yapılandırma özeti">
        <section id="sa-uyari" tabIndex={-1}><h2>Yapılandırma özeti</h2>
          <small>Desteklenen ayarları platform genelinde geçerlidir.</small>
          <div className="ayar-satir">Erişim <b>SUPER_ADMIN</b></div>
          <div className="ayar-satir">Doğrulama <b>{fark.length && !onay ? "Bekliyor" : durum}</b></div>
          <div className="ayar-satir">Son güncelleme <b>{zaman(panel?.kayit.guncelleme)}</b></div></section>
        <section id="ayar-fark" tabIndex={-1}><h2>Değişiklikler ({fark.length})</h2><small>Eski değer → Yeni değer</small>
          {!fark.length && <p>Bekleyen değişiklik yok.</p>}
          {fark.map(key => <div key={key} className="ayar-degisim"><b>{etiket[key]}</b>
            <span>{goster(key,eski[key])} → <strong>{goster(key,taslak[key])}</strong></span>
            <button disabled={pasif} onClick={() => degistir(key,eski[key])}>Geri al</button></div>)}</section>
        {onay && <section id="ayar-onay" tabIndex={-1}><h2>Yönetici doğrulaması</h2>
          <p>{fark.length} değişiklik tüm şirketlere uygulanacak. {fark.map(k => etiket[k]).join(', ')}.
          {fark.some(k => ['bakimModu','baslangic','bitis'].includes(k)) && ' Bakım süresince paket, abonelik ve profil fotoğrafı değişiklikleri durur.'}</p>
          <div className="ayar-form"><label>Gerekçe<select disabled={pasif} value={gerekce} onChange={e => gerekceSec(e.target.value)}>
            <option value="">Seçin</option>{['Platform düzenlemesi','Güvenlik iyileştirmesi','Operasyon gereksinimi','Uyumluluk'].map(v => <option key={v}>{v}</option>)}
          </select></label>
          <label>Mevcut parola<input ref={parola} type="password" autoComplete="current-password" disabled={pasif} /></label></div>
          <button className="sa-vurgu" disabled={pasif || !gerekce} onClick={() => uygula(true)}>Onayla ve kaydet</button></section>}
        <section><h2>Korunan kurallar</h2>{['Şirket izolasyonu','Audit Log','JWT denetimi','Rol denetimi'].map(k =>
          <div className="ayar-satir" key={k}>{k}<b>{kilit}</b></div>)}</section>
      </aside>
    </div>
    <footer className="ayar-alt"><button aria-live="polite" onClick={() => document.getElementById('ayar-fark').focus()}>
      {fark.length} değişiklik</button><span role="status">{mesaj}</span>
      <button disabled={pasif || !fark.length} onClick={() => window.confirm('Tüm taslak değişiklikleri bırakılsın mı?') && vazgec()}>Vazgeç</button>
      {cakisma && <button onClick={() => { if (!fark.length || window.confirm('Kaydedilmemiş ayarlar bırakılsın mı?')) yukle() }}>Taslağı bırak ve yenile</button>}
      <button className="sa-vurgu" disabled={pasif || !fark.length} onClick={() => uygula(onay)}>{onay?'Kaydet':'Doğrula'}</button></footer>
  </main>
}

