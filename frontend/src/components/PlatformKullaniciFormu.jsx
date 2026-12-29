import { Gerekce } from './KritikIslem.jsx'
import { useEffect, useState, useRef, useMemo } from 'react'
import { useMerkeziVeri } from '../hooks/useMerkeziKullanicilar.js'
import { roller, bildirimler } from '../utils/kullaniciAlanlari.js'
import { kurallar, parolaUret } from '../utils/geciciParola.js'
import { Kota } from './SirketGostergeleri.jsx'

export const rolAdi = {...roller,SUPER_ADMIN:'Super Admin'}
const kapsam = {
  SIRKET_ADMIN:'Şirket kullanıcılarını ve operasyonlarını yönetir.',
  TEKNISYEN:'Kendisine atanmış bakım işlerini yürütür.',
  DENETCI:'Kendi profiline erişir. Denetim planlayamaz.',
  SUPER_ADMIN:'Platform yönetimine erişir. Ek yetki ve yeniden doğrulama gerekir.'
}
const etiket = {ad:'Ad soyad',isim:'Ad',soyad:'Soyad',eposta:'E-posta',telefon:'Telefon',unvan:'Unvan',
  bolge:'Çalışma bölgesi',dogum:'Doğum tarihi',yeterlilik:'Yeterlilik',
  departman:'Departman',sicil:'Personel numarası',tarih:'İşe giriş tarihi',uzmanlik:'Uzmanlık alanı',
  deneyim:'Deneyim (yıl)',belge:'Sertifika numarası',gecerli:'Geçerlilik tarihi',not:'Yönetici notu',
  rol:'Roller',gerekce:'Değişiklik gerekçesi',...Object.fromEntries(bildirimler.map(([k,a])=>[k,a]))}
const rolYaz = liste => liste.map(r=>rolAdi[r] ?? r).join(', ') || 'Seçilmedi'
const goster = v => Array.isArray(v) ? v.map(x=>rolAdi[x]??x).join(", ") : typeof v==='boolean' ? (v?'Açık':'Kapalı') : v || '—'

export function Ozet({ hesap, resim }) {
  const harf = hesap.ad?.trim().split(/\s+/).slice(0,2).map(a=>a[0]).join('').toLocaleUpperCase('tr')
  return <div className="pk-profil">{resim ?? <b>{harf}</b>}<div><h2>{hesap.ad}</h2>
    <p>{hesap.eposta} · No {hesap.id}</p><small>{rolYaz(hesap.roller)} · {hesap.sirket ?? 'Platform'}</small></div></div>
}

export function YetkiMatrisi({ secim }) {
  // Rol açıklamaları bir ön izlemedir, erişim kararı sunucuya aittir.
  const satirlar = [
    ['Platform yönetimi','SUPER_ADMIN'],['Şirket kullanıcılarını yönetme','SIRKET_ADMIN'],
    ['Atanmış bakımı gerçekleştirme','TEKNISYEN'],['Şirket denetimi planlama','SIRKET_ADMIN']
  ]
  return <section><h2>Yetki Matrisi</h2>
    <div className="pk-tablo"><table><thead><tr><th>İşlem</th>{Object.entries(rolAdi).map(([r,ad])=>
      <th key={r} className={secim.includes(r)?'pk-secili':''}>{ad}</th>)}</tr></thead>
      <tbody>{satirlar.map(([islem,rol])=><tr key={islem}><th>{islem}</th>
        {Object.keys(rolAdi).map(r=><td key={r} className={secim.includes(r)?'pk-secili':''}>{r===rol?'✓':'—'}</td>)}</tr>)}</tbody></table></div>
    <small>Rol kapsamı ön izlemesi · Seçili sütunlar vurgulanır. Ayrıntılı izin verisi yok.</small></section>
}

export default function PlatformKullaniciFormu({ hesap, sirketler, kod, geri, ayar, istek, yenile, detay, kirli, resim }) {
  const mevcut = Boolean(hesap)
  const [tur,turSec] = useState(hesap?.tur ?? 'Şirket')
  const [sirket,sirketSec] = useState(kod ?? '')
  const [ilk] = useState(()=>mevcut ? {...detay.veri,rol:hesap.roller,
    uzmanlik:detay.veri.alan?.split(',').filter(Boolean) ?? []} : {departman:'',rol:[]})
  const [form,ayarla] = useState(ilk)
  const [parola,belirle] = useState('')
  const [tekrar,tekrarla] = useState('')
  const [dogrulama,dogrula] = useState('')
  const [foto,fotoSec] = useState(null)
  const [belgeler,belgeSec] = useState([])
  const [hata,bildir] = useState('')
  const [bekle,beklet] = useState(false)
  const [sonuc,tamamla] = useState(null)
  const [istekId] = useState(()=>crypto.randomUUID())
  const govde = useRef(null)
  const platform = tur==='Platform'
  const secili = sirketler.find(s=>s.kod===sirket)
  const teknik = form.rol.includes('TEKNISYEN')
  const aday = useMemo(()=>!mevcut && form.isim?.trim() && form.soyad?.trim() && (platform || sirket)
    ? {tur:platform?'PLATFORM':'SIRKET',sirket:platform?null:Number(sirket.slice(3)),
      ad:form.isim.trim(),soyad:form.soyad.trim()} : null,[mevcut,form.isim,form.soyad,platform,sirket])
  const onizleme = useMerkeziVeri(istek,aday?'/onizleme':null,aday,0)
  const sinirlar = [secili?.kullanici?.limit,ayar?.sinir].filter(n=>n>0)
  const kalan = secili && sinirlar.length ? Math.max(0,Math.min(...sinirlar)-secili.kullanici.kullanim) : null
  const kurallarim = kurallar(parola,ayar?.minimum)
  const eksik = mevcut ? (ilk.surum==null?'Düzenleme için V44 gerekli.':!form.rol.length?'Rol seçin.':
    !form.gerekce || !dogrulama?'Gerekçe ve yönetici parolası gerekli.':'') : !ayar?.hazir ? 'Merkezi kayıt için V43 gerekli.'
    : platform && !ayar.platform ? 'Ek oluşturma yetkisi gerekli.'
    : !platform && !secili ? 'Şirket seçin.'
    : !platform && (!['Aktif','Deneme'].includes(secili.durum) || !['Aktif','Deneme'].includes(secili.abonelik)) ? 'Aktif şirket ve abonelik gerekli.'
    : !platform && kalan===0 ? 'Kullanıcı kotası dolu.'
    : !platform && secili.bitis && secili.bitis<new Intl.DateTimeFormat('sv-SE',{timeZone:'Europe/Istanbul'}).format(new Date()) ? 'Abonelik süresi dolmuş.'
    : !form.isim?.trim() || !form.soyad?.trim() ? 'Ad ve soyad gerekli.'
    : !form.rol.length ? 'Rol seçin.'
    : !kurallarim.every(([,ok])=>ok) || new TextEncoder().encode(parola).length>72 ? 'Parola koşullarını kontrol edin (en fazla 72 bayt).'
    : tekrar!==parola ? 'Parolalar eşleşmiyor.'
    : platform && !dogrulama ? 'Mevcut parolanızı doğrulayın.'
    : [foto,...belgeler.map(b=>b.dosya)].some(d=>d && (!d.size || d.size>5242880)) ? 'Her dosya 1 bayt–5 MB olmalıdır.' : ''
  async function kaydet() {
    if (bekle || eksik || !govde.current.reportValidity()) return
    const bilgiler = {ad:form.isim.trim(),soyad:form.soyad.trim(),telefon:form.telefon,dogum:form.dogum||null,
      departman:form.departman,unvan:form.unvan,bolge:form.bolge,baslangic:form.tarih||null,roller:form.rol,
      teknik:teknik ? {uzmanliklar:form.uzmanlik ?? [],deneyim:form.deneyim!=null && form.deneyim!=='' ? Number(form.deneyim):null,
        yeterlilik:form.yeterlilik,sertifikaNo:form.belge,gecerlilik:form.gecerli||null} : null}
    const bildirim = Object.fromEntries(bildirimler.filter(([, ,zorunlu])=>!zorunlu)
      .map(([k])=>[k, !ayar.kapali.includes(k) && Boolean(form[k] ?? k!=='sistem')]))
    const kayit = {tur:platform?'PLATFORM':'SIRKET',sirket:platform?null:Number(sirket.slice(3)),
      notMetni:form.not?.trim()||null,dogrulama:platform?dogrulama:null,
      hesap:{istekId,bilgiler,bildirim,parola,parolaTekrari:tekrar,aktif:true,parolaDegistirilmeli:true,
        belgeler:belgeler.map(({tur,gecerlilik})=>({tur,gecerlilik:gecerlilik||null}))}}
    const veri = new FormData()
    const guncelle=mevcut && {bilgiler,bildirim,eposta:form.eposta.trim(),belgeler:kayit.hesap.belgeler,
      onay:{islem:'DUZENLE',surum:ilk.surum,gerekce:form.gerekce,dogrulama}}
    if (mevcut && !window.confirm('Değişiklikleri inceleyin · '+farklar.map(k=>etiket[k]).join(', ')+
      (foto?' · Yeni fotoğraf':'')+' · '+belgeler.length+' yeni belge. Kaydedilsin mi?')) return
    veri.append('kayit',new Blob([JSON.stringify(guncelle || kayit)],{type:'application/json'}))
    if (foto) veri.append('fotograf',foto)
    belgeler.forEach(b=>veri.append('belgeler',b.dosya))
    bildir(''); beklet(true)
    try {
      if (mevcut) {
        await istek('/'+hesap.id+'/guncelle',veri)
        kirli.current=false
        window.location.hash=geri
        yenile()
        return
      }
      tamamla(await istek('',veri))
      belirle(''); tekrarla(''); yenile()
    } catch(e) { bildir(e.name==='Error'?e.message:'Kayıt sonucu alınamadı. Aynı formdan tekrar deneyin.') }
    finally { dogrula(''); beklet(false) }
  }
  const degis = (k,v) => ayarla(eski=>({...eski,[k]:v}))
  const alan = (k,tip='text',zorunlu=false) => <label key={k}>{etiket[k]}{zorunlu?' *':''}
    <input type={tip} value={form[k] ?? ''} required={zorunlu} min={tip==='number'?0:undefined}
      onChange={e=>degis(k,e.target.value)} maxLength={k==='telefon'?32:k==='eposta'?254:k==='yeterlilik'?160:100}/></label>
  const metin = k => <label>{etiket[k]}<textarea rows="3" required={k==='gerekce'} maxLength="800"
    value={form[k] ?? ''} onChange={e=>degis(k,e.target.value)}/></label>
  const ad = [form.isim,form.soyad].filter(Boolean).join(' ')
  const farklar = Object.keys(form).filter(k=>k!=='gerekce' && (teknik || !['uzmanlik','deneyim','belge','gecerli','yeterlilik'].includes(k)) &&
    (Array.isArray(form[k]) ? [...form.rol].sort().join()!==[...ilk.rol].sort().join() : (form[k]??'')!==(ilk[k]??'')))
  const degisti=!!(farklar.length || foto || belgeler.length)
  useEffect(()=>{
    if (!mevcut) return
    kirli.current=degisti
    const uyar=e=>{if(kirli.current){e.preventDefault();e.returnValue=''}}
    window.addEventListener('beforeunload',uyar)
    return ()=>{kirli.current=false;window.removeEventListener('beforeunload',uyar)}
  },[kirli,mevcut,degisti])
  function rolSec(r) {
    const rol = form.rol.includes(r) ? form.rol.filter(t=>t!==r) : ayar?.tekRol ? [r] : [...form.rol,r]
    const yeni = {...form,rol}
    if (!rol.includes('TEKNISYEN')) {
      belgeSec([])
      if (!mevcut) for (const k of ['uzmanlik','deneyim','belge','gecerli','yeterlilik']) delete yeni[k]
    }
    ayarla(yeni)
  }
  if (sonuc) return <section role="status"><h1>Kullanıcı oluşturuldu</h1>
    <p>#{sonuc.kullaniciNo} · {sonuc.eposta}</p>
    <a href={'#/super-admin/kullanicilar/'+sonuc.kullaniciNo}>Kullanıcı detayına git</a>　<a href={geri}>Listeye dön</a></section>
  return <>
    <div className="sa-satir"><div><small>KULLANICI YÖNETİMİ</small><h1>{mevcut?'Kullanıcı Bilgilerini Düzenle':'Yeni Kullanıcı Ekle'}</h1>
      <p>{mevcut?'Şirket ve kullanıcı numarası değiştirilemez.':'İlk girişte geçici parolanın değiştirilmesi zorunludur.'}</p></div>
      <a href={geri}>← {mevcut?'Kullanıcı detayına':'Kullanıcı listesine'} dön</a></div>
    <div className="pk-duzen pk-form">
      <form className="sa-kolon" ref={govde} onSubmit={e=>e.preventDefault()} inert={bekle}>
        {mevcut ? <section><h2>Mevcut Kullanıcı</h2><Ozet hesap={hesap} resim={resim}/>
          <div className="pk-alanlar"><label>Kullanıcı numarası<input readOnly value={hesap.id}/></label>
            <label>Şirket<input readOnly value={[hesap.sirket,kod].filter(Boolean).join(' · ') || 'Platform'}/></label></div></section>
          : <section><h2>1. Hesap Türü ve Şirket Seçimi</h2>
            <div className="pk-alanlar">{['Şirket','Platform'].map(t=><button type="button" key={t} aria-pressed={t===tur}
              disabled={t==='Platform'&&!ayar?.platform}
              onClick={()=>{if(t!==tur){turSec(t);ayarla({...ilk,rol:t==='Platform'?['SUPER_ADMIN']:[]});belirle('');tekrarla('');dogrula('');belgeSec([]);fotoSec(null);bildir('')}}}>
              <strong>{t} kullanıcısı</strong><small>{t==='Şirket'?'Şirkete bağlı operasyon hesabı':ayar?.platform?'Yeniden doğrulama gerekli':'Ek yetki gerekli'}</small></button>)}</div>
            {!platform && <><label>Şirket *<select value={sirket} onChange={e=>sirketSec(e.target.value)}>
              <option value="">Şirket seçin</option>{sirketler.map(s=><option key={s.kod} value={s.kod}>{s.ad} · {s.kod}</option>)}</select></label>
              {secili && <div className="sa-satir"><span>{secili.paket} · {secili.abonelik ?? 'Abonelik bilgisi yok'}</span>
                <Kota veri={secili.kullanici}/><span>Kalan kapasite · {kalan ?? '—'}</span></div>}</>}
          </section>}
        <section><h2>2. Kişisel Bilgiler</h2><div className="pk-alanlar">
          {[alan('isim','text',true),alan('soyad','text',true)]}
          {mevcut && alan('eposta','email',true)}{alan('dogum','date')}{alan('telefon','tel')}</div>
          {<label>Profil fotoğrafı · JPG veya PNG, en fazla 5 MB<input key={tur} type="file" accept="image/jpeg,image/png" onChange={e=>fotoSec(e.target.files[0])}/></label>}</section>
        <section><h2>3. Kurumsal Bilgiler</h2><div className="pk-alanlar">
          {alan('unvan')}{alan('departman')}{alan('bolge')}{alan('tarih','date')}</div></section>
        <section><h2>4. {mevcut?'Rol Karşılaştırması':'Kullanıcı Rolü Seçimi'}</h2>
          {mevcut && <p>Mevcut · {rolYaz(ilk.rol)}　→　Yeni · {rolYaz(form.rol)}</p>}
          <div className="pk-alanlar">{Object.entries(rolAdi).map(([r,a])=>
            <button type="button" key={r} aria-pressed={form.rol.includes(r)} disabled={platform||r==='SUPER_ADMIN'} onClick={()=>rolSec(r)}>
              <strong>{form.rol.includes(r)?'✓ ':'○ '}{a}</strong><small>{kapsam[r]}</small></button>)}</div>
        </section>
        <YetkiMatrisi secim={form.rol}/>
        {teknik && <section><h2>Teknik Personel Bilgileri</h2><div className="pk-alanlar">
          {<label>Uzmanlıklar<select multiple value={form.uzmanlik ?? []} onChange={e=>degis('uzmanlik',Array.from(e.target.selectedOptions,o=>o.value))}>
            {ayar.uzmanliklar.map(u=><option key={u}>{u}</option>)}</select></label>}
          {alan('deneyim','number')}{alan('belge')}{alan('gecerli','date')}{alan('yeterlilik')}</div>
          {detay?.belgeler.map(b=><small key={b.id}>#{b.id} · {b.tur} · Korunacak</small>)}
          {<><label>Teknik belgeler · En fazla 5 PDF, JPG veya PNG<input type="file" multiple accept="application/pdf,image/jpeg,image/png"
            onChange={e=>{const secim=Array.from(e.target.files); e.target.value=''
              if(secim.length+belgeler.length>5) return bildir('En fazla 5 belge eklenebilir.')
              bildir(''); belgeSec([...belgeler,...secim.map(dosya=>({dosya,tur:'SERTIFIKA'}))])}}/></label>
            {belgeler.map((b,i)=><div key={i} className="pk-alanlar"><label>{b.dosya.name}
              <select value={b.tur} onChange={e=>belgeSec(belgeler.map(d=>d===b?{...d,tur:e.target.value}:d))}>
                <option value="SERTIFIKA">Sertifika</option><option value="DIPLOMA">Diploma</option><option value="YETERLILIK">Yeterlilik</option></select></label>
              <label>Geçerlilik<input type="date" value={b.gecerlilik ?? ''} onChange={e=>belgeSec(belgeler.map(d=>d===b?{...d,gecerlilik:e.target.value}:d))}/></label>
              <button type="button" onClick={()=>belgeSec(belgeler.filter(d=>d!==b))}>Kaldır</button></div>)}</>}</section>}
        <section id="sa-uyari" tabIndex={-1}><h2>Hesap Güvenliği</h2>
          {mevcut ? <>
            <a href={geri}>Hesap işlemleri için detaya dön</a>
            <label>Yönetici parolanız *<input required type="password" autoComplete="current-password" value={dogrulama} onChange={e=>dogrula(e.target.value)}/></label></> : <>
            <label>Geçici parola<input type="password" autoComplete="new-password" value={parola} onChange={e=>belirle(e.target.value)}/></label>
            <label>Geçici parolayı tekrarla<input type="password" autoComplete="new-password" value={tekrar} onChange={e=>tekrarla(e.target.value)}/></label>
            <button type="button" onClick={()=>{const p=parolaUret();belirle(p);tekrarla(p)}}>Güçlü parola oluştur</button>
            <button type="button" disabled={!parola} onClick={async()=>{try{await navigator.clipboard.writeText(parola);bildir('Geçici parola panoya kopyalandı.')}catch{bildir('Panoya erişilemedi.')}}}>Geçici parolayı kopyala</button>
            <div className="sa-islemler">{kurallarim.map(([ad,uygun])=><small key={ad} className={uygun?'pk-tamam':''}>{uygun?'✓':'○'} {ad}</small>)}</div>
            {platform && <label>Mevcut yönetici parolanız<input type="password" autoComplete="current-password" value={dogrulama} onChange={e=>dogrula(e.target.value)}/></label>}</>}
        </section>
        <section><h2>Bildirim Tercihleri</h2>
          <div className="pk-alanlar">{bildirimler.map(([k,a,zorunlu])=>
            <label className="pk-sec" key={k}><input type="checkbox" disabled={zorunlu || ayar?.kapali.includes(k)}
              checked={Boolean(zorunlu || (!ayar?.kapali.includes(k) && (form[k] ?? (!mevcut && k!=='sistem'))))} onChange={e=>degis(k,e.target.checked)}/>{a}{zorunlu?' · Zorunlu':''}</label>)}</div>
          {mevcut?<Gerekce deger={form.gerekce} sec={v=>degis('gerekce',v)}/>:metin('not')}</section>
      </form>
      <aside className="sa-kolon pk-yan"><section><h2>{mevcut?'Değişiklik Özeti':'Yeni Kullanıcı Özeti'}</h2>
        <dl>{[['Kullanıcı',ad],['Hesap türü',tur],['Şirket', platform?null:secili?.ad ?? hesap?.sirket],['Rol',rolYaz(form.rol)]].map(([k,v])=>
          <div key={k}><dt>{k}</dt><dd>{v || '—'}</dd></div>)}</dl>
        {mevcut && <><h3>Eski → Yeni</h3>{farklar.length ? farklar.map(k=>
          <p key={k}><small>{etiket[k]}</small>{goster(ilk[k])} → {goster(form[k])}</p>) : <p>Değişiklik yok.</p>}</>}
        <h3>Etki Analizi</h3>
        {platform ? <p>Platform genelinde yönetim yetkisi.</p> : <>
          {!mevcut && <p>{secili ? 'Yeni hesap şirketin kullanıcı kotasından bir yer kullanır.' : 'Şirket seçilmedi.'}</p>}
          {farklar.includes('rol') && <p>Rol seçimi erişim kapsamını etkiler. {mevcut && 'Oturumlar kapanır. Açık görev varken rol kaldırılamaz.'}</p>}
          {teknik && <p>Teknisyen bilgilerini kontrol edin.</p>}
          {mevcut && <p>{farklar.length} alan değişti. {form.gerekce?.trim()?'Gerekçe girildi.':'Gerekçe bekleniyor.'}</p>}</>}
        {!mevcut && aday && <p>Önerilen e-posta · {onizleme.veri?.eposta ?? (onizleme.bekle?'Hesaplanıyor…':'Ön izleme alınamadı')}</p>}
        <small>{mevcut?'Mevcut belgeler korunur.':'E-posta ve kullanıcı numarası kayıtta kesinleşir.'}</small>
        {<small>{belgeler.length} teknik belge · {foto?'Fotoğraf seçildi':hesap?.foto?'Fotoğraf korunacak':'Fotoğraf yok'}</small>}
      </section></aside>
    </div>
    <div className="pk-alt"><small role="status">{hata || eksik || 'Kayıt için hazır'}</small>{!bekle && <a href={geri}>Vazgeç</a>}
      <button disabled={(mevcut && !degisti) || bekle || !!eksik} onClick={kaydet}>{mevcut?'İncele ve Kaydet':bekle?'Kaydediliyor…':'Kullanıcı Oluştur'}</button></div>
  </>
}
