import { useEffect, useState } from 'react'
import { parolaUret } from '../utils/geciciParola.js'
import '../styles/yeni-sirket.css'

const adimlar = ['Şirket bilgileri', 'İlk yönetici', 'Abonelik', 'Yapılandırma', 'Belgeler ve kontrol']
const kotalar = { kullanici:'Kullanıcı', asansor:'Asansör', depolama:'Depolama (GB)' }
export const moduller = { ASANSOR:'Asansör Yönetimi', BAKIM:'Bakım Yönetimi', ARIZA:'Arıza Yönetimi',
  MUSTERI:'Müşteri Yönetimi', KULLANICI:'Kullanıcı Yönetimi', STOK:'Stok Yönetimi',
  BELGE:'Belge Yönetimi', BILDIRIM:'Bildirimler' }
const para = n => n == null ? '—' : n.toLocaleString('tr-TR',{style:'currency',currency:'TRY'})
const genel = ['unvan','kisa','tur','mersis','daire','vergi','sicil','kurulus']
const adres = ['il','ilce','mahalle','kod','adres','sektor','bolge','tse','yetki','personel','portfoy']
const iletisim = ['tel','mail','web','kep']
const yonetici = ['ad','soyad','cep','gorev','rol']
const alanlar = [...genel,...adres,...iletisim,...yonetici]

export function useOnizleme(istek, yol, veri) {
  const [sonuc, kaydet] = useState(null)
  const [surum, yenile] = useState(0)
  // Gecikmeli isteklerde yalnız güncel formun yanıtını kullan.
  useEffect(() => {
    const iptal = new AbortController()
    const sure = setTimeout(async () => {
      try {
        const yanit = await istek(yol, JSON.parse(veri), iptal.signal)
        if (!iptal.signal.aborted) kaydet({ veri, yanit })
      } catch {
        if (!iptal.signal.aborted) kaydet({ veri, hata:true })
      }
    }, 400)
    return () => { clearTimeout(sure); iptal.abort() }
  }, [istek,yol,veri,surum])
  return { ...(sonuc?.veri === veri ? sonuc : {}), tekrar:() => { kaydet(null); yenile(n => n+1) } }
}

function Onizleme({ dosya }) {
  const [url, ata] = useState('')
  useEffect(() => {
    const adres = URL.createObjectURL(dosya)
    ata(adres)
    return () => URL.revokeObjectURL(adres)
  }, [dosya])
  return dosya.type === 'application/pdf'
    ? <a href={url} target="_blank" rel="noopener noreferrer">PDF ön izleme ↗</a>
    : <a href={url} target="_blank" rel="noopener noreferrer"><img src={url} alt={dosya.name} /></a>
}

function Yukle({ logo=false, liste, degistir, istek, durum, bildir }) {
  const tipler = logo ? ['image/png','image/jpeg'] : ['image/png','image/jpeg','application/pdf']
  const sinir = logo ? 2 : 5
  const bekle = durum === 'Yükleniyor…'
  async function ekle(dosyalar) {
    if (!dosyalar.length || bekle) return
    const yeni = logo ? [...dosyalar] : [...liste,...dosyalar]
    if (yeni.length > (logo ? 1 : 5) || yeni.some(d => !tipler.includes(d.type) || !d.size || d.size > sinir*1048576))
      return bildir('Dosya türü, boyutu veya adedi uygun değil.')
    const veri = new FormData()
    veri.append('logo',String(logo))
    yeni.forEach(d => veri.append('dosya',d))
    bildir('Yükleniyor…')
    try {
      await istek('/yeni/dosya',veri)
      degistir(yeni)
      bildir('')
    } catch (e) { bildir(e.message) }
  }
  return <div className="ys-yukle" onDragOver={e => e.preventDefault()} onDrop={e => {
    e.preventDefault()
    ekle(e.dataTransfer.files)
  }}>
    <label>↑　{logo ? 'Şirket logosu' : 'Şirket belgeleri'} · Sürükleyip bırakın veya dosya seçin
      <small>PNG, JPG{!logo && ', PDF'} · En fazla {logo ? 1 : 5} dosya · Dosya başına {sinir} MB</small>
      <input type="file" disabled={bekle} multiple={!logo} accept={tipler.join(',')} onChange={e => {
        ekle(e.target.files)
        e.target.value = ''
      }} />
    </label>
    {durum && <p role={bekle?'status':'alert'}>{durum} {!bekle && <button type="button" onClick={() => bildir('')}>Kapat</button>}</p>}
    {liste.map((d,i) => <div className="sa-satir" key={i + d.name}>
      <Onizleme dosya={d} />{d.name} · {Math.ceil(d.size/1024)} KB
      <button type="button" disabled={bekle} onClick={() => { degistir(liste.filter((_,j) => i !== j)); bildir('') }}>Kaldır</button>
    </div>)}
  </div>
}

function Ozet({ baslik, bilgiler, children }) {
  return <section><h2>{baslik}</h2>{children}
    {bilgiler?.map(([ad,deger]) => <div className="ys-satir" key={ad}><span>{ad}</span><strong>{deger || '—'}</strong></div>)}
  </section>
}

export default function YeniSirket({ istek, yenile }) {
  const [istekId] = useState(() => crypto.randomUUID())
  const [kayitHatasi, hataYaz] = useState('')
  const [bekle, beklet] = useState(false)
  const [v, yaz] = useState({ dönem:'Aylık', aynı:true, değiştir:true, GUVENLIK:true, AUDIT:true, SIRKET_ADMIN:true })
  const [logoDurum, logoBildir] = useState('')
  const [belgeDurum, belgeBildir] = useState('')
  const [logo, logoSec] = useState([])
  const [belgeler, belgeSec] = useState([])
  const [aktif, sec] = useState(0)
  const [goster, gosterSec] = useState(false)
  const ata = (k,x) => yaz(eski => ({...eski, kontrol:false, [k]:x}))
  const sirketVeri = JSON.stringify(
    Object.fromEntries(alanlar.map(k => [k,k==='rol' ? 'SIRKET_ADMIN' : v[k]?.trim() || undefined])))
  const { yanit, hata, tekrar } = useOnizleme(istek,'/yeni/onizleme',sirketVeri)
  const posta = yanit?.eposta || ''
  const uygun = grup => yanit?.hatalar && grup.every(k => !yanit.hatalar[k])
  const mali = v.aynı ? v : { unvan:v.fatura, vergi:v.no, adres:v.fadres }
  const katalog = useOnizleme(istek,'/yeni/katalog','{}')
  const { paketler=[], roller=[], listeler=[] } = katalog.yanit || {}
  const paket = paketler.find(p => p.id===v.paket)
  const secili = ['GUVENLIK','AUDIT',...Object.keys(moduller).filter(k => v[k])]
  const ayarVeri = JSON.stringify({
    paket:v.paket, donem:v.dönem, basla:v.basla || null, bitis:v.bitis || null,
    deneme:v.deneme || 0, yenile:!!v.yenile, ozel:!!v.ozel, gerekce:v.ozel?v.gerekce:null,
    ...Object.fromEntries(Object.keys(kotalar).map(k => [k,v.ozel ? v[k] || null : null])),
    moduller:secili, roller:['SIRKET_ADMIN',...roller.filter(k => k!=='SIRKET_ADMIN' && v[k])],
    listeler:v.BAKIM ? listeler.filter(l => v['liste'+l.id]).map(l => l.id) : [],
    fatura:mali.unvan, no:mali.vergi, fadres:mali.adres, fm:v.fm || v.mail, ft:v.ft, yontem:v.yontem,
    vade:v.vade || 0, indirim:v.indirim || 0, davet:!!v.davet, bildirim:!!v.bildirim,
    notlar:v.not, kontrol:!!v.kontrol
  })
  const ayar = useOnizleme(istek,'/yeni/ayarlar',ayarVeri)
  const sonuc = ayar.yanit
  const hesap = sonuc?.hesap
  const sorun = sonuc?.hatalar
  const gecerli = (...grup) => sorun && grup.every(k => !sorun[k])
  const paketSec = p => yaz(eski => ({ ...eski, paket:p.id, kontrol:false, deneme:'0', bitis:'',
    dönem:p.aylik==null?'Yıllık':p.yillik==null?'Aylık':eski.dönem, ozel:false, gerekce:'',
    ...Object.fromEntries(Object.keys(kotalar).map(k => [k,String(p[k])])),
    ...Object.fromEntries(Object.keys(moduller).map(k => [k,p.moduller.includes(k)]))
  }))
  const kontroller = [
    ['Şirket ve vergi bilgileri', uygun(genel),0],
    ['Adres ve sektör', uygun(adres),0],
    ['İletişim', uygun(iletisim),0],
    ['Yönetici ve geçici parola', uygun(yonetici) && posta && v.parola && v.değiştir,1],
    ['Paket ve dönem', gecerli('paket','tarih'),2],
    ['Kota değerleri', gecerli('paket','kota'),2],
    ['Modül seçimi', gecerli('paket','modul'),3],
    ['Fatura ve dönem tutarı', hesap && gecerli('fatura','indirim'),3],
    ['Başlangıç ayarları', gecerli('roller','listeler'),3],
    ['Dosyalar ve notlar', !logoDurum && !belgeDurum && gecerli('notlar'),4],
    ['Son kontrol', gecerli('kontrol'),4]
  ]
  const tamam = adimlar.map((_,i) => kontroller.filter(c => c[2] === i).every(c => c[1]))
  const hazir = tamam.every(Boolean) && !bekle
  async function kaydet() {
    if (!hazir) return
    beklet(true)
    hataYaz('')
    const veri = new FormData()
    veri.append('istekId',istekId)
    veri.append('sirket',new Blob([sirketVeri],{type:'application/json'}))
    veri.append('ayar',new Blob([ayarVeri],{type:'application/json'}))
    veri.append('parola',v.parola)
    logo.forEach(d => veri.append('logo',d))
    belgeler.forEach(d => veri.append('belge',d))
    try {
      await istek('/yeni',veri)
      yenile()
      don()
    } catch (e) { hataYaz(e.message); beklet(false) }
  }
  useEffect(() => {
    function izle() {
      const son = window.scrollY + window.innerHeight >= document.documentElement.scrollHeight - 5
      sec(son ? 4 : adimlar.reduce((n,_,i) => document.getElementById('ys'+i).getBoundingClientRect().top < 180 ? i : n,0))
    }
    izle()
    window.addEventListener('scroll',izle)
    return () => window.removeEventListener('scroll',izle)
  }, [])
  function alan(k, ad, tur='text', props={}) {
    const mesaj = v[k] !== undefined && yanit?.hatalar?.[k]
    const ortak = {value:v[k] || '', onChange:e => ata(k,e.target.value), required:ad.endsWith('*'),
      'aria-invalid':!!mesaj, ...props}
    return <label key={k}>{ad}
      {Array.isArray(tur) ? <select {...ortak}><option value="" disabled>Seçiniz</option>{tur.map(x => <option key={x}>{x}</option>)}</select>
        : tur === 'textarea' ? <textarea rows="3" {...ortak}/> : <input type={tur} {...ortak}/>}
      {mesaj && <small role="alert">{mesaj}</small>}
    </label>
  }
  function anahtar(k,ad,sabit=false) {
    return <label key={k} className="ys-anahtar"><input type="checkbox" checked={!!v[k]} disabled={sabit}
      onChange={e => ata(k,e.target.checked)}/>{ad}</label>
  }
  const don = () => { window.location.hash = '#/super-admin/sirketler'; window.scrollTo(0,0) }
  return <main className="ys">
    <div className="sa-satir"><div><small>ŞİRKET YÖNETİMİ</small><h1>Yeni Şirket Oluştur</h1>
      <p>Şirket profilini, ilk yöneticiyi ve abonelik ayarlarını tanımlayın.</p></div>
      <button onClick={don}>← Şirket listesine dön</button></div>
    <nav className="ys-adim" aria-label="Form aşamaları">{adimlar.map((x,i) =>
      <button key={x} aria-current={aktif === i ? 'step' : undefined} className={tamam[i] ? 'bitti' : ''}
        onClick={() => document.getElementById('ys'+i).scrollIntoView()}><b>{tamam[i] ? '✓' : i+1}</b>{x}</button>)}</nav>
    <div className="ys-duzen">
      <form className="sa-kolon" inert={bekle} autoComplete="off" onSubmit={e => e.preventDefault()}>
        <section id="ys0"><h2>01　Şirket Genel Bilgileri</h2>
          <Yukle logo istek={istek} durum={logoDurum} bildir={logoBildir} liste={logo} degistir={x => { logoSec(x); ata('kontrol',false) }}/>
          <div className="ys-grid">
            {alan('unvan','Şirket unvanı *')}{alan('kisa','Kısa ad *')}
            {alan('tur','Şirket türü *',['Limited','Anonim','Şahıs','Diğer'])}{alan('mersis','MERSİS numarası')}
            {alan('daire','Vergi dairesi *')}{alan('vergi','Vergi / T.C. kimlik no *','text',{maxLength:11,inputMode:'numeric',pattern:'[0-9]{10,11}'})}
            {alan('sicil','Ticaret sicil no')}{alan('kurulus','Kuruluş tarihi','date')}
          </div>
        </section>
        <section><h2>02　Adres ve İletişim Bilgileri</h2><div className="ys-grid">
          {alan('il','İl *')}{alan('ilce','İlçe *')}{alan('mahalle','Mahalle')}{alan('kod','Posta kodu')}
          {alan('tel','Telefon *','tel')}{alan('mail','Kurumsal e-posta *','email')}
          {alan('web','Web sitesi','url')}{alan('kep','KEP adresi','email')}
        </div>{alan('adres','Açık adres *','textarea')}</section>
        <section><h2>03　Sektörel Bilgiler</h2><div className="ys-grid">
          {alan('sektor','Faaliyet alanı *',['Bakım ve servis','Montaj','Üretim','Bakım ve montaj','Diğer'])}
          {alan('bolge','Hizmet bölgesi')}{alan('tse','TSE hizmet yeterlilik belge no')}{alan('yetki','Yetki belgesi no')}
          {alan('personel','Teknik personel','number',{min:0})}{alan('portfoy','Mevcut asansör sayısı','number',{min:0})}
        </div></section>
        <section id="ys1"><h2>04　İlk Şirket Yöneticisi</h2><div className="ys-grid">
          {alan('ad','Ad *')}{alan('soyad','Soyad *')}{alan('cep','Cep telefonu','tel')}{alan('gorev','Görevi')}
          {alan('rol','Rol','text',{value:'SIRKET_ADMIN',readOnly:true})}
          {alan('posta','Otomatik e-posta','email',{value:posta,readOnly:true})}
        </div><p>Ad, soyad ve şirket kısa adıyla oluşturulan adres kayıt sırasında yeniden kontrol edilir.</p>
        <div className="sa-satir"><button type="button" onClick={() => { ata('parola',parolaUret()); gosterSec(false) }}>Güvenli geçici parola üret</button>
          {v.parola && <button type="button" onClick={() => gosterSec(!goster)}>{goster ? 'Gizle' : 'Göster'}</button>}</div>
        {alan('parola','Geçici parola *',goster ? 'text':'password',{readOnly:true,autoComplete:'new-password'})}
        {anahtar('değiştir','İlk girişte parola değişikliği zorunlu',true)}</section>
        <section id="ys2"><h2>05　Abonelik Paketi ve Dönem</h2>
          {katalog.hata ? <button type="button" onClick={katalog.tekrar}>Paketler alınamadı · Tekrar dene</button>
            : !katalog.yanit ? <p>Paketler yükleniyor…</p>
            : !paketler.length && <p>{katalog.yanit.hazir ? 'Etkin paket bulunmuyor.' : 'Paket kataloğu henüz hazır değil.'}</p>}
          <div className="ys-paket">{paketler.map(p => <button type="button" key={p.id} aria-pressed={paket===p} disabled={paket===p}
            onClick={() => paketSec(p)}><strong>{p.ad}</strong><small>Aylık {para(p.aylik)}<br/>Yıllık {para(p.yillik)}<br/>
            {p.kullanici} kullanıcı · {p.asansor} asansör · {p.depolama} GB</small>
            <b>{paket===p ? '✓ Seçildi':'Paketi seç'}</b></button>)}</div>
          <div className="ys-grid">
            {alan('dönem','Faturalandırma dönemi *',['Aylık','Yıllık'].filter(x => !paket || (x==='Aylık'?paket.aylik:paket.yillik)!=null))}
            {alan('deneme','Deneme (gün)','number',{min:0,max:paket?.deneme,disabled:!paket?.deneme,placeholder:'0'})}
            {alan('basla','Başlangıç *','date')}{alan('bitis','Bitiş','date',{min:v.basla,value:v.bitis || sonuc?.bitis || ''})}
          </div>
          <p>Boş bırakılan bitiş tarihi deneme ve bir ücretli dönem üzerinden hesaplanır. Deneme sınırı {paket?.deneme ?? '—'} gün.</p>
          {anahtar('yenile','Aboneliği otomatik yenile')}
          {sorun?.tarih && <p role="alert">{sorun.tarih}</p>}
        </section>
        <section><h2>06　Özel Kotalar</h2>{anahtar('ozel','Paket limitlerini özelleştir',!paket)}
          <div className="ys-grid">{Object.entries(kotalar).map(([k,ad]) => alan(k,ad + (v.ozel?' *':''),'number',
            {min:1,disabled:!v.ozel,value:v.ozel?v[k]||'':paket?.[k] ?? ''}))}</div>
          {v.ozel && alan('gerekce','Kota değişikliği gerekçesi *','textarea',{maxLength:500})}
          {sorun?.kota && <p role="alert">{sorun.kota}</p>}
        </section>
        <section id="ys3"><h2>07　Modül Yapılandırması</h2><div className="ys-grid">
          {anahtar('GUVENLIK','Kritik güvenlik',true)}{anahtar('AUDIT','Audit Log',true)}
          {Object.entries(moduller).map(([k,ad]) => anahtar(k,ad,!paket?.moduller.includes(k)))}
        </div></section>
        <section><h2>08　Faturalandırma Bilgileri</h2>
          {anahtar('aynı','Şirket bilgilerini kullan')}
          {!v.aynı && <>{alan('fatura','Fatura unvanı *')}{alan('no','Vergi / T.C. kimlik no *')}{alan('fadres','Fatura adresi *','textarea')}</>}
          <div className="ys-grid">{alan('fm','Fatura e-postası','email',{placeholder:v.mail})}{alan('ft','Fatura türü *',['E-Fatura','E-Arşiv'])}
            {alan('vade','Vade (gün)','number',{min:0,max:365})}{alan('indirim','İndirim (%)','number',{min:0,max:100,step:0.01})}
            {alan('yontem','Ödeme yöntemi *',['Havale / EFT','Kredi kartı'])}
            {alan('odeme','Ödeme durumu','text',{readOnly:true,value:hesap?.odeme || 'Doğrulanmadı'})}</div>
          {sorun?.indirim && <p role="alert">{sorun.indirim}</p>}
          {sorun?.fatura && <p role="alert">{sorun.fatura}</p>}
        </section>
        <section><h2>09　Başlangıç Ayarları</h2>
          {anahtar('davet','Yöneticiye davet e-postası gönder')}{anahtar('bildirim','E-posta bildirimlerini etkinleştir')}
          <h3>Varsayılan roller</h3><div className="ys-grid">{roller.map(k => anahtar(k,k,k==='SIRKET_ADMIN'))}</div>
          <h3>Ortak bakım kontrol listeleri</h3>
          {v.BAKIM ? <div className="ys-grid">{listeler.map(l => anahtar('liste'+l.id,l.ad))}</div> : <p>Bakım modülü kapalı.</p>}
        </section>
        <section id="ys4"><h2>10　Şirket Belgeleri</h2><Yukle istek={istek} durum={belgeDurum} bildir={belgeBildir}
          liste={belgeler} degistir={x => { belgeSec(x); ata('kontrol',false) }}/></section>
        <section><h2>11　Super Admin Notları</h2>{alan('not','Dahili not','textarea',{maxLength:2000})}
          {anahtar('kontrol','Bilgileri ve belgeleri kontrol ettim')}</section>
      </form>
      <aside className="sa-kolon">
        <Ozet baslik="Şirket Profili" bilgiler={[[ 'Unvan',v.unvan],['Şirket durumu','Taslak'],['Tür',v.tur],['İl',v.il],['Faaliyet',v.sektor],['Belge',String(belgeler.length)]]}>
          {logo[0] && <Onizleme dosya={logo[0]}/>}</Ozet>
        <Ozet baslik="Abonelik Özeti" bilgiler={[['Paket',paket?.ad],['Dönem',v.dönem],['Başlangıç',v.basla],['Bitiş',sonuc?.bitis],
          ['Abonelik',sonuc?.abonelik],['Yenileme',v.yenile?'Otomatik':'Manuel'],['Modül',String(secili.length)]]}/>
        <Ozet baslik="Kota Özeti" bilgiler={Object.entries(kotalar).map(([k,ad]) => [ad,sonuc?.[k]])}/>
        <Ozet baslik="İlk Yönetici" bilgiler={[['Ad soyad',[v.ad,v.soyad].join(' ').trim()],['E-posta',posta],['Rol','SIRKET_ADMIN']]}/>
        <Ozet baslik="Finansal Özet" bilgiler={[['Fatura',mali.unvan],['Dönem bedeli',para(hesap?.fiyat)],
          ['İndirim',para(hesap?.indirim)],['Matrah',para(hesap?.matrah)],['KDV',para(hesap?.kdv)],
          ['Dönem toplamı',para(hesap?.toplam)],['Ödeme',hesap?.odeme || 'Doğrulanmadı']]}/>
        <section id="sa-uyari" tabIndex={-1}><h2>Kayıt Kontrolleri</h2>
          {ayar.hata && <div role="alert">Ayarlar doğrulanamadı. <button onClick={ayar.tekrar}>Tekrar dene</button></div>}
          {['paket','modul','roller','listeler','notlar'].map(k => sorun?.[k] && <p key={k}>{sorun[k]}</p>)}
          {hata ? <div role="alert">Şirket bilgileri doğrulanamadı. <button onClick={tekrar}>Tekrar dene</button></div>
            : !yanit && <small role="status">Bilgiler kontrol ediliyor…</small>}
          <progress max={kontroller.length} value={kontroller.filter(c => c[1]).length} aria-label="Tamamlanan kontroller"/>
          {kontroller.map(([ad,ok]) => <div key={ad} className={ok?'bitti':''}>{ok?'✓':'○'}　{ad}</div>)}
          <p>Form ve dosyalar doğrulama için sunucuya gönderilir. Kayıt sırasında tahsilat yapılmaz. Geçici parolayı güvenli şekilde saklayın.</p>
        </section>
      </aside>
    </div>
    <div className="ys-islem">{kayitHatasi && <span role="alert">{kayitHatasi}</span>}
      <button disabled={bekle} onClick={don}>Vazgeç</button>
      <button className="sa-vurgu" disabled={!hazir} onClick={kaydet}>{bekle?'Kaydediliyor…':'＋ Şirketi Oluştur'}</button></div>
  </main>
}
