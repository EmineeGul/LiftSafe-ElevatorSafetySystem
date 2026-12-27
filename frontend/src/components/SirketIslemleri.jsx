import { useEffect, useState } from 'react'
import { parolaUret } from '../utils/geciciParola.js'
import SirketDurumOnayi from './SirketDurumOnayi.jsx'

const adlar = {NOT:'Dahili Not Ekle', EKLE:'Yönetici Ekle', AC:'Hesabı Etkinleştir', KAPAT:'Hesabı Pasifleştir',
  SIFIRLA:'Parolayı Sıfırla', ABONELIK:'Abonelik ve Paket Yönetimi', KOTA:'Kotaları Yönet'}

export function kullanilamaz(s,tur) {
  if (s.yonetimSurumu == null) return 'Yönetim kayıtları için V31 gerekli.'
  if ((tur==='KOTA' || tur==='ABONELIK') && !s.paketId) return 'Kayıtlı abonelik bulunmuyor.'
  if (tur==='EKLE' && s.kullanici.limit!=null && s.kullanici.kullanim>=s.kullanici.limit) return 'Kullanıcı kotası dolu.'
  return ''
}

export function Islem({ y, tur, hedef, neden, children }) {
  const engel = neden || y.engel || kullanilamaz(y.s,tur)
  return <button type="button" title={engel || undefined} disabled={!!engel}
    onClick={() => y.ac({tur,hedef})}>{children || adlar[tur]}</button>
}

export function Menu({ y, kendi }) {
  const {s} = y
  function git(id) {
    const eleman = document.getElementById(id)
    eleman?.focus({preventScroll:true})
    eleman?.scrollIntoView({block:'start'})
  }
  return <details onClick={e => { if(e.target.closest('button')) e.currentTarget.open=false }}>
    <summary aria-label="Ek şirket işlemleri">•••</summary><div>
      <button onClick={() => git('sd-yoneticiler')}>Şirket Yöneticileri</button>
      <Islem y={y} tur="ABONELIK">Abonelik ve Paket</Islem>
      <Islem y={y} tur="KOTA"/>
      <button onClick={() => git('sd-finans')}>Finansal Geçmiş</button>
      <button onClick={() => git('sd-belgeler')}>Şirket Belgeleri</button>
      <button onClick={() => git('sd-gecmis')}>İşlem Geçmişi</button>
      {[['Aktif','Aktifleştir'],['Pasif','Pasifleştir'],['Askıya alındı','Askıya Al']].filter(([v]) =>
        v!==s.durum && !(s.durum==='Pasif' && v==='Askıya alındı')).map(([yeni,ad]) =>
        <button key={yeni} disabled={kendi || !!y.engel} title={kendi ? 'Kendi şirketinizin durumu değiştirilemez.' : y.engel}
          onClick={() => y.ac({tur:'DURUM',yeni})}>{ad}</button>)}
    </div>
  </details>
}

export function Rapor({ s, istek }) {
  const [hata,bildir]=useState('')
  const [bekle,beklet]=useState(false)
  async function indir() {
    bildir('')
    beklet(true)
    try {
      const blob=await istek('/'+s.kod.slice(3)+'/rapor')
      const link=document.createElement('a')
      link.href=URL.createObjectURL(blob)
      link.download=s.kod+'-detay.xlsx'
      link.click()
      setTimeout(() => URL.revokeObjectURL(link.href),1000)
    } catch(e) { bildir(e.message) } finally { beklet(false) }
  }
  return <><button disabled={bekle} onClick={indir}>⇩ Rapor Dışa Aktar</button>{hata && <small role="alert">{hata}</small>}</>
}

function Abonelik({ s, istek }) {
  const [paketler,yaz]=useState(null)
  const [hata,bildir]=useState('')
  useEffect(() => {
    const iptal=new AbortController()
    istek('/yeni/katalog',{},iptal.signal).then(v => yaz(v.paketler)).catch(e => {
      if (!iptal.signal.aborted) bildir(e.message)
    })
    return () => iptal.abort()
  },[istek])
  return <>
    <label>Paket<select name="paket" required defaultValue={s.paketId} key={paketler?.length ?? -1}>
      <option value="">{hata || (paketler==null ? 'Paketler yükleniyor…' : paketler.length ? 'Seçin' : 'Etkin paket yok')}</option>
      {paketler?.map(p => <option key={p.id} value={p.id}>{p.ad} · Aylık {p.aylik ?? '—'} / Yıllık {p.yillik ?? '—'} ₺</option>)}
    </select></label>
    <label>Dönem<select name="donem" defaultValue={s.donem}><option>Aylık</option><option>Yıllık</option></select></label>
    <label>Başlangıç<input type="date" name="basla" defaultValue={s.baslama} required/></label>
    <label>Bitiş<input type="date" name="bitis" defaultValue={s.bitis} required/></label>
    <label>Deneme (gün)<input type="number" name="deneme" defaultValue={s.deneme} min="0" max="365" required/></label>
    <label><input type="checkbox" name="yenile" defaultChecked={s.yenile}/> Otomatik yenileme</label>
    <small className="sd-tam">Güncel katalog fiyatı ve mevcut indirim uygulanır. Ödeme kaydı değişmez. Mevcut modülleri destekleyen bir paket seçin.</small>
  </>
}

export function IslemFormu({ s, istek, secim, kapat, tamam }) {
  const {tur,hedef}=secim
  const [id]=useState(() => crypto.randomUUID())
  const [ozel,ayarla]=useState(!!s.ozel)
  const [bekle,beklet]=useState(false)
  const [hata,bildir]=useState('')
  const [gecici,uret]=useState('')
  const [goster,gizle]=useState(false)
  useEffect(() => { document.getElementById('sd-form')?.focus() },[])
  if (tur==='DURUM') return <SirketDurumOnayi secim={{s,yeni:secim.yeni}} {...{istek,kapat,tamam}}/>
  async function kaydet(e) {
    e.preventDefault()
    if (bekle) return
    const veri=Object.fromEntries(new FormData(e.currentTarget))
    const g={tur,istek:id,surum:s.yonetimSurumu,hedef:hedef?.id,...veri}
    if (tur==='ABONELIK') g.yenile=!!veri.yenile
    if (tur==='KOTA') g.ozel=ozel
    if (tur==='NOT') g.gerekce='Dahili not eklendi'
    if (gecici) g.gecici=gecici
    for (const k of ['paket','deneme','kullanici','asansor','depolama']) if (k in g) g[k]=Number(g[k])
    beklet(true)
    bildir('')
    try {
      const yanit=await istek('/'+s.kod.slice(3)+'/islem',g)
      tamam(yanit.mesaj)
    } catch (err) { bildir(err.message); beklet(false) }
  }
  return <section id="sd-form" tabIndex={-1}><h2>{adlar[tur]} · {hedef?.ad || s.ad}</h2>
    <form autoComplete="off" onSubmit={kaydet}><fieldset disabled={bekle}>
      {tur==='NOT' && <label className="sd-tam">Yalnız Super Admin görebilir<textarea required maxLength="2000" name="metin"/></label>}
      {tur==='EKLE' && <><label>Ad<input name="ad" required maxLength="100"/></label><label>Soyad<input name="soyad" required maxLength="100"/></label></>}
      {['EKLE','SIFIRLA'].includes(tur) && <>
        <div className="sd-islem sd-tam">
          <button type="button" onClick={() => { uret(parolaUret()); gizle(false) }}>Geçici parola üret</button>
          {gecici && <><input readOnly aria-label="Geçici parola" autoComplete="new-password" type={goster?'text':'password'} value={gecici}/>
            <button type="button" onClick={() => gizle(!goster)}>{goster?'Gizle':'Göster'}</button></>}
        </div>
        <small className="sd-tam">Kaydetmeden önce geçici parolayı güvenli şekilde alın. İlk girişte değişiklik zorunludur. Sıfırlama mevcut oturumları kapatır.</small>
      </>}
      {tur==='ABONELIK' && <Abonelik {...{s,istek}}/>}
      {tur==='KOTA' && <>
        <label className="sd-tam"><input type="checkbox" checked={ozel} onChange={e => ayarla(e.target.checked)}/> Özel kota kullan</label>
        {ozel ? [['kullanici','Kullanıcı',s.kullanici.limit],['asansor','Asansör',s.asansor.limit],['depolama','Depolama (GB)',s.depolama]]
          .map(([k,ad,n]) => <label key={k}>{ad}<input type="number" name={k} min="1" required defaultValue={n}/></label>)
          : <small>Paketin varsayılan kotaları uygulanacak.</small>}
      </>}
      {tur!=='NOT' && <label className="sd-tam">Değişiklik gerekçesi<textarea name="gerekce" maxLength="500" required/></label>}
      {hata && <p role="alert" className="sd-tam">{hata}</p>}
      <div className="sd-islem sd-tam"><button type="button" onClick={kapat}>Vazgeç</button>
        <button className="sa-vurgu" disabled={['EKLE','SIFIRLA'].includes(tur) && !gecici}>Onayla ve kaydet</button></div>
    </fieldset></form>
  </section>
}
