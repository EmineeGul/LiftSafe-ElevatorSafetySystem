import { useEffect, useRef, useState } from 'react'
import '../../styles/arsiv.css'

const nedenler = {
  SOZLESME: 'Bakım sözleşmesi sona erdi', DEVIR: 'Bakım hizmeti başka firmaya geçti',
  GECICI: 'Müşteri hizmeti geçici olarak durdurdu', HIZMET_DISI: 'Asansör hizmet dışı bırakıldı', DIGER: 'Diğer',
}
const basliklar = { arsivle: 'Arşive Al', geriYukle: 'Arşivden Geri Yükle', kaliciSil: 'Kalıcı Olarak Sil' }
const tarih = t => new Date(t).toLocaleString('tr-TR', { timeZone: 'Europe/Istanbul' })

function Neden({ deger, sec, filtre }) {
  return <select required={!filtre} value={deger} data-testid="arsiv-neden" onChange={e => sec(e.target.value)}>
    <option value="">{filtre ? 'Tüm nedenler' : 'Neden seçin'}</option>
    {Object.entries(nedenler).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
  </select>
}

export function ArsivModal({ api, kayit, islem, gun, kapat, tamam }) {
  const pencere = useRef(null)
  const [neden, sec] = useState('')
  const [hata, bildir] = useState('')
  const [bekle, kilitle] = useState(false)
  useEffect(() => { pencere.current.showModal() }, [])
  async function gonder(e) {
    e.preventDefault()
    const alan = new FormData(e.currentTarget)
    const body = { surum: kayit.surum }
    if (islem === 'arsivle') Object.assign(body, { neden, aciklama: alan.get('aciklama').trim() })
    if (islem === 'kaliciSil') Object.assign(body, {
      kod: alan.get('kod'), neden: alan.get('neden').trim(), onay: alan.has('onay'),
    })
    if (islem === 'kaliciSil' && (body.kod !== kayit.kod || !body.neden)) {
      bildir('Asansör kodunu doğrulayın ve silme nedeni girin.')
      return
    }
    kilitle(true)
    try {
      await api[islem](kayit.id, body)
      tamam(islem === 'geriYukle' ? 'Asansör geri yüklendi. Güvenlik durumunu yeniden değerlendirin.'
        : islem === 'arsivle' ? 'Asansör arşivlendi.' : 'Asansör silindi.')
    } catch (err) { bildir(err.message); kilitle(false) }
  }
  return <dialog ref={pencere} className="arsiv-modal" aria-labelledby="arsiv-baslik"
    onCancel={e => { e.preventDefault(); if (!bekle) kapat() }}>
    <form onSubmit={gonder}>
      <h2 id="arsiv-baslik">{basliklar[islem]}</h2>
      <strong>{kayit.kod} · {kayit.ad} · {kayit.bina}</strong>
      {islem === 'arsivle' && <>
        {gun == null && <p role="alert">Saklama süresi alınamadı. İstatistikleri yenileyin.</p>}
        <p>Geçmiş kayıtlar ve dosyalar korunur. Saklama süresi {gun ?? '…'} gün. Otomatik silme yapılmaz.</p>
        <label>Arşivleme nedeni<Neden deger={neden} sec={sec} /></label>
        <label>Açıklama {neden === 'DIGER' && '(zorunlu)'}
          <textarea name="aciklama" data-testid="arsiv-aciklama" maxLength={1000} required={neden === 'DIGER'} /></label>
      </>}
      {islem === 'geriYukle' && <p>Önceki kayıt durumu geri getirilecek. Güvenlik durumunu yeniden değerlendirin. Bu işlem güvenlik onayı vermez.</p>}
      {islem === 'kaliciSil' && <>
        <p>Bu işlem geri alınamaz.</p>
        <label>Asansör kodunu tekrar yazın<input name="kod" required /></label>
        <label>Silme nedeni<textarea name="neden" maxLength={500} required /></label>
        <label><input name="onay" type="checkbox" required /> Kalıcı silmeyi onaylıyorum</label>
      </>}
      {hata && <p role="alert">{hata}</p>}
      <footer><button type="button" disabled={bekle} onClick={kapat}>Vazgeç</button>
        <button className="panel-ana-dugme" data-testid="arsiv-onay" disabled={bekle || (islem === 'arsivle' && gun == null)}>{basliklar[islem]}</button></footer>
    </form>
  </dialog>
}

export function ArsivFiltreleri({ filtreler: f, filtreDegistir: degistir, temizle }) {
  return <section className="panel-kutu arsiv-filtre">
    <label>Arama<input type="search" value={f.arama} placeholder="Kod, ad, bina veya konum" onChange={e => degistir('arama', e.target.value)} /></label>
    <label>Arşiv tarihi<input type="date" value={f.tarih || ''} onChange={e => degistir('tarih', e.target.value)} /></label>
    <label>Neden<Neden filtre deger={f.neden || ''} sec={v => degistir('neden', v)} /></label>
    <label>Saklama süresi<select value={f.doldu || ''} onChange={e => degistir('doldu', e.target.value)}>
      <option value="">Tümü</option><option value="false">Devam ediyor</option><option value="true">Doldu</option>
    </select></label>
    <button className="panel-metin-dugme" onClick={temizle}>Temizle</button>
  </section>
}

export function Sure({ bilgi }) {
  return <><span className={'panel-rozet ' + (bilgi.doldu ? 'renk-turuncu' : 'renk-slate')}>
    {bilgi.doldu ? 'Süre doldu · Silme değerlendirmesine uygun' : 'Süre devam ediyor'}</span>
    <small>En erken {tarih(bilgi.silmeTarihi)}</small></>
}

export function ArsivUyarisi({ bilgi }) {
  return <section className="arsiv-uyari" data-testid="arsiv-uyari"><strong>Arşivlenmiş Asansör · Salt okunur</strong>
    <p>{tarih(bilgi.tarih)} · {bilgi.kullanici} · {bilgi.neden}</p>
    {bilgi.aciklama && <p>{bilgi.aciklama}</p>}<Sure bilgi={bilgi} /></section>
}

export function ArsivTablosu({ kayitlar, siralama, sirala, ac }) {
  return <div className="tablo-kaydir"><table data-testid="arsiv-tablosu">
    <thead><tr>{[['kod','Kod'],['ad','Ad'],[null,'Bina / Konum'],[null,'Marka / Model'],
      ['arsivTarihi','Arşiv tarihi'],[null,'Neden'],[null,'Arşivleyen'],['silmeTarihi','Saklama süresi'],[null,'İşlemler']]
      .map(([alan, ad]) => <th key={ad}>{alan ? <button onClick={() => sirala(alan)}>{ad}
        {siralama.alan === alan && (siralama.yon === 1 ? ' ↑' : ' ↓')}</button> : ad}</th>)}</tr></thead>
    <tbody>{kayitlar.map(k => <tr key={k.id} data-testid={'arsiv-' + k.id}>
      <th>{k.kod}</th><td>{k.ad}</td><td>{k.bina}<small>{[k.il,k.ilce].filter(Boolean).join(' / ')}</small></td>
      <td>{k.marka} / {k.model}</td><td>{tarih(k.arsiv.tarih)}</td><td>{k.arsiv.neden}</td><td>{k.arsiv.kullanici}</td>
      <td><Sure bilgi={k.arsiv} /></td><td><div className="arsiv-eylem">
        <a href={'#/asansorler/' + k.id}>Detayları Görüntüle</a>
        <button data-testid={'geri-yukle-' + k.id} onClick={() => ac({ kayit: k, islem: 'geriYukle' })}>Arşivden Geri Yükle</button>
        <button disabled={!k.arsiv.silme.uygun} data-testid={'kalici-sil-' + k.id}
          onClick={() => ac({ kayit: k, islem: 'kaliciSil' })}>Kalıcı Olarak Sil</button>
        <small>{k.arsiv.silme.engel}</small>
      </div></td></tr>)}
      {!kayitlar.length && <tr><td colSpan={9}>Arşivde eşleşen kayıt yok.</td></tr>}
    </tbody></table></div>
}
