import { useEffect, useRef, useState } from 'react'

const saat = { timeZone:'Europe/Istanbul' }
export const zaman = deger => deger ? new Date(deger).toLocaleString('tr-TR',saat) : 'Kayıt yok'
const gun = new Intl.DateTimeFormat('sv-SE',saat)
const belgeTurleri = { YETERLILIK:'Yeterlilik', SERTIFIKA:'Sertifika', DIPLOMA:'Diploma' }

function useIstek() {
  const kontrol = useRef(null)
  const [bekle, beklet] = useState(false)
  const [hata, bildir] = useState('')
  useEffect(() => () => kontrol.current?.abort(), [])
  async function calistir(islem) {
    if (kontrol.current) return
    const istek = new AbortController()
    kontrol.current = istek
    beklet(true)
    bildir('')
    try {
      await islem(istek.signal)
    } catch (e) {
      if (!istek.signal.aborted) bildir(e instanceof TypeError ? 'Servise ulaşılamadı.' : e.message)
    } finally {
      kontrol.current = null
      if (!istek.signal.aborted) beklet(false)
    }
  }
  return { bekle, hata, calistir }
}

export function Belgeler({ api, id, belgeler, bugun }) {
  const { bekle, hata, calistir } = useIstek()
  const [resim, goster] = useState(null)
  useEffect(() => () => { if (resim) URL.revokeObjectURL(resim.url) }, [resim])
  function ac(b, indir) {
    calistir(async signal => {
      const dosya = await api('/'+id+'/belgeler/'+b.id+'?indir='+indir, signal)
      if (signal.aborted) return
      if (!indir && !['image/png','image/jpeg'].includes(dosya.type)) throw Error('Ön izleme biçimi desteklenmiyor.')
      const url = URL.createObjectURL(dosya)
      if (!indir) return goster({ url, ad:b.ad, id:b.id })
      const link = document.createElement('a')
      link.href = url
      link.download = b.ad
      link.click()
      setTimeout(() => URL.revokeObjectURL(url), 30000)
    })
  }
  if (!belgeler.length) return <small>Kayıtlı belge yok.</small>
  return <>
    {belgeler.map(b => <div className="kd-belge" key={b.id}>
      <b>{belgeTurleri[b.tur] || b.tur} · {b.ad}</b>
      <small>Geçerlilik · {b.gecerlilik ? b.gecerlilik.split('-').reverse().join('.') : 'Belirtilmemiş'}
        {b.gecerlilik && b.gecerlilik < bugun && ' · Süresi doldu'}</small>
      <small>{b.dogrulamaZamani ? 'Doğrulandı · '+zaman(b.dogrulamaZamani) : 'Doğrulama kaydı yok'}</small>
      <div className="kd-filtre">
        {resim?.id === b.id ? <button onClick={() => goster(null)}>Ön izlemeyi kapat</button>
          : <button disabled={bekle} onClick={() => ac(b,false)}>Ön izle{/\.pdf$/i.test(b.ad) && ' · İlk sayfa'}</button>}
        <button disabled={bekle} onClick={() => ac(b,true)}>İndir</button>
      </div>
      {resim?.id === b.id && <img alt={resim.ad} src={resim.url} />}
    </div>)}
    {hata && <p role="alert">{hata}</p>}
  </>
}

export function Hareketler({ hareketler, ozet=false }) {
  const [tur, sec] = useState('')
  const [ilk, baslat] = useState('')
  const [son, bitir] = useState('')
  const [ters, cevir] = useState(false)
  const hatali = ilk && son && ilk > son
  const liste = ozet ? hareketler.slice(0,5) : hareketler.filter(h => {
    const tarih = gun.format(new Date(h.zaman))
    return (!tur || tur===h.tur) && (!ilk || tarih>=ilk) && (!son || tarih<=son)
  })
  if (ters) liste.reverse()
  return <>
    {!ozet && <div className="kd-filtre">
      <label>İşlem türü <select value={tur} onChange={e => sec(e.target.value)}>
        <option value="">Tümü</option>
        {[...new Set(hareketler.map(h => h.tur))].map(t => <option key={t}>{t}</option>)}
      </select></label>
      <label>İlk gün <input type="date" value={ilk} max={son} onChange={e => baslat(e.target.value)} /></label>
      <label>Son gün <input type="date" value={son} min={ilk} onChange={e => bitir(e.target.value)} /></label>
      <select aria-label="Tarih sıralaması" value={ters ? 'artan':'azalan'} onChange={e => cevir(e.target.value==='artan')}>
        <option value="azalan">Önce en yeni</option><option value="artan">Önce en eski</option>
      </select>
      <button onClick={() => { sec(''); baslat(''); bitir(''); cevir(false) }}>Temizle</button>
    </div>}
    {hatali ? <p role="alert">Tarih aralığını kontrol edin.</p> : liste.length ?
      <ol className="kd-hareket">{liste.map((h,i) => <li key={i}>
        <small>{h.tur} · {zaman(h.zaman)}</small>{h.islem.replaceAll('_',' ')}
      </li>)}</ol> : <small>İşlem kaydı yok.</small>}
  </>
}

export function Notlar({ api, id, notlar }) {
  const [liste, yaz] = useState(notlar)
  const [metin, degistir] = useState('')
  const { bekle, hata, calistir } = useIstek()
  function kaydet(e) {
    e.preventDefault()
    if (!metin.trim()) return
    calistir(async signal => {
      const sonuc = await api('/'+id+'/notlar',signal,{ metin:metin.trim() })
      if (!signal.aborted) { yaz(sonuc); degistir('') }
    })
  }
  return <>
    <form className="kd-not" onSubmit={kaydet}>
      <textarea required maxLength={1000} disabled={bekle} value={metin} rows={3}
        aria-label="Yönetici notu" placeholder="Yönetici notu yazın" onChange={e => degistir(e.target.value)} />
      <button className="panel-ana-dugme" disabled={bekle || !metin.trim()}>{bekle ? 'Ekleniyor…':'Not ekle'}</button>
      {hata && <small role="alert">{hata}</small>}
    </form>
    <div aria-live="polite">{liste.length ? liste.map(n => <div className="kd-not-kayit" key={n.id}>
      <small>{n.yazar} · {zaman(n.zaman)}</small>{n.metin}
    </div>) : <small>Yönetici notu yok.</small>}</div>
  </>
}

export function Islemler({ kisi, api, benimId, teknik, acik, sec, planla, yenile }) {
  const menu = useRef(null)
  const pencere = useRef(null)
  const [islem, belirle] = useState('')
  const [hata, bildir] = useState('')
  const [bekle, beklet] = useState(false)
  const benim = kisi.id === benimId
  const durum = kisi.aktif ? 'Pasifleştir' : 'Etkinleştir'
  const sifirla = islem === 'Parolayı sıfırla'
  function sor(ad) {
    menu.current.open = false
    bildir('')
    belirle(ad)
    pencere.current.showModal()
  }
  async function uygula(e) {
    e.preventDefault()
    if (bekle) return
    const form = new FormData(e.currentTarget)
    const gecici = form.get('gecici')
    if (sifirla && (!gecici.trim() || gecici !== form.get('tekrar') || gecici.length < 12 || new TextEncoder().encode(gecici).length > 72)) {
      bildir('Parolalar aynı, en az 12 karakter ve en fazla 72 bayt olmalı.')
      return
    }
    const yol = sifirla ? 'parola-sifirla' : islem === durum ? 'hesap' : 'degisim-zorla'
    const veri = sifirla ? { gecici } : islem === durum ? (kisi.aktif ? 'PASIF' : 'AKTIF') : {}
    beklet(true)
    try {
      await api('/'+kisi.id+'/'+yol,new AbortController().signal,veri)
      pencere.current.close()
      yenile(islem+' işlemi tamamlandı.')
    } catch (e) {
      bildir(e.message)
    } finally {
      beklet(false)
    }
  }
  return <>
    <details className="kd-menu" ref={menu} onBlur={e => {
      if (e.relatedTarget && !e.currentTarget.contains(e.relatedTarget)) menu.current.open=false
    }}>
      <summary aria-label="Kullanıcı işlemleri">•••</summary>
      <div className="panel-kutu">
        <button disabled>Kullanıcıyı düzenle</button>
        <button disabled>Rolleri yönet</button>
        <button disabled={!teknik || !kisi.aktif} onClick={() => planla(kisi.id)}>Bakım görevi ata</button>
        {['Parolayı sıfırla','Parola değişikliğini zorunlu kıl',durum].map(ad =>
          <button key={ad} disabled={benim || (ad===durum && kisi.aktif && acik>0)} onClick={() => sor(ad)}>{ad}</button>)}
        {benim ? <small>Kendi hesabınız için profil ayarlarını kullanın.</small> :
          !!acik && kisi.aktif && <small>Pasifleştirmek için açık görevleri devredin veya tamamlayın.</small>}
        <button onClick={() => { menu.current.open=false; sec(7) }}>İşlem Geçmişi</button>
      </div>
    </details>
    <dialog className="kd-onay" ref={pencere} aria-labelledby="kd-soru" onCancel={e => { if (bekle) e.preventDefault() }}
      onClose={() => { pencere.current.querySelector('form').reset(); belirle('') }}>
      <form onSubmit={uygula}>
        <h2 id="kd-soru">{islem}</h2>
        <b>{kisi.ad} {kisi.soyad} · #{kisi.id}</b>
        {islem!==durum && <p>Mevcut oturumlar sonlanacak. Sonraki girişte yeni parola gerekecek.</p>}
        {sifirla && <>
          <label>Geçici parola<input type="password" name="gecici" autoComplete="new-password" minLength={12} required /></label>
          <label>Geçici parola tekrarı<input type="password" name="tekrar" autoComplete="new-password" required /></label>
        </>}
        {hata && <p role="alert">{hata}</p>}
        <div className="kd-filtre">
          <button disabled={bekle} type="button" onClick={() => pencere.current.close()}>Vazgeç</button>
          <button disabled={bekle} className="panel-ana-dugme">Onayla</button>
        </div>
      </form>
    </dialog>
  </>
}
