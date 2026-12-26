import { useEffect, useRef, useState } from 'react'

export default function SirketDurumOnayi({ secim, istek, kapat, tamam }) {
  const pencere = useRef(null)
  const [gerekce, yaz] = useState('')
  const [onay, onayla] = useState(false)
  const [bekle, beklet] = useState(false)
  const [hata, bildir] = useState('')
  const { s, yeni } = secim
  useEffect(() => {
    const eleman = pencere.current
    eleman.showModal()
    return () => eleman.close()
  }, [])

  async function gonder(e) {
    e.preventDefault()
    if (!onay || !gerekce.trim() || bekle) return
    beklet(true)
    bildir('')
    try {
      await istek('/' + s.kod + '/durum', { eski:s.durum, yeni, gerekce:gerekce.trim(), onay, surum:s.surum })
      tamam(s.ad + ' · ' + s.durum + ' → ' + yeni)
    } catch (err) {
      bildir(err.message)
      beklet(false)
    }
  }

  return <dialog className="sy-onay" ref={pencere} aria-labelledby="sy-baslik"
    onCancel={e => { e.preventDefault(); if (!bekle) kapat() }}>
    <form onSubmit={gonder}>
      <h2 id="sy-baslik">Şirket durumunu değiştir</h2>
      <strong>{s.ad} · {s.kod}</strong>
      <div>{s.durum} → {yeni}</div>
      <p>{yeni === 'Aktif' ? 'Aktif hesaplar yeniden giriş yapabilir.' :
        'Şirket kullanıcılarının erişimi kapalı olacaktır. Açık kritik kayıtlar varsa işlem engellenir.'}
        {' '}Abonelik ve ödeme durumu değişmez.</p>
      <label>İşlem gerekçesi
        <textarea required maxLength={500} rows={4} disabled={bekle} value={gerekce}
          onChange={e => yaz(e.target.value)} placeholder="Gerekçe denetim kaydına yazılır." />
      </label>
      <label><input type="checkbox" required disabled={bekle} checked={onay} onChange={e => onayla(e.target.checked)} />
        {' '}Bu durum değişikliğini onaylıyorum.</label>
      {hata && <p role="alert">{hata}</p>}
      <div className="sa-islemler">
        <button type="button" disabled={bekle} onClick={kapat}>Vazgeç</button>
        <button type="submit" className="sa-vurgu" disabled={!onay || !gerekce.trim() || bekle}>
          {bekle ? 'Kaydediliyor…' : 'Durumu değiştir'}
        </button>
      </div>
    </form>
  </dialog>
}
