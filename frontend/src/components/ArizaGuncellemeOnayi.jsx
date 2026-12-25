import { useEffect, useRef } from 'react'
import { durumlar } from './ArizaOrtak.jsx'

export default function ArizaGuncellemeOnayi({ kayit, istek, farklar, bekle, hata, kapat, kaydet }) {
  const kutu = useRef(null)
  useEffect(() => {
    const pencere = kutu.current
    pencere.showModal()
    return () => pencere.close()
  }, [])
  const kritik = istek.bilgiler.oncelik === 'KRITIK'
  return <dialog ref={kutu} className="panel-ayrinti ariza-onay" aria-labelledby="ariza-onay-baslik"
    onCancel={e => { e.preventDefault(); if (!bekle) kapat() }}>
    <header>
      <div>
        <h2 id="ariza-onay-baslik">Arıza Bilgilerini Güncelle</h2>
        <p>Kaydetmeden önce değişiklikleri kontrol edin.</p>
      </div>
      <button type="button" aria-label="Kapat" disabled={bekle} onClick={kapat}>×</button>
    </header>
    <div className="ariza-onay-ozet yp-dort">
      {Object.entries({ 'Arıza numarası':kayit.numara, 'Asansör kodu':kayit.kod,
        Bina:kayit.bina, 'Mevcut durum':durumlar[kayit.durum] }).map(([ad,deger]) =>
        <div key={ad}><small>{ad}</small><b>{deger}</b></div>)}
    </div>
    {kritik && <p role="alert" className="ariza-kritik">Kritik öncelik seçildi. Güvenlik bilgilerini ve müdahale planını doğrulayın.</p>}
    <table>
      <thead><tr><th>Değiştirilen alan</th><th>Önceki değer</th><th>Yeni değer</th></tr></thead>
      <tbody>{farklar.map(([ad,eski,yeni]) => <tr key={ad}>
        <th scope="row">{ad}</th><td>{eski || '—'}</td>
        <td>{kritik && ad === 'Öncelik' ? <strong className="ariza-kritik">{yeni}</strong> : yeni || '—'}</td>
      </tr>)}</tbody>
    </table>
    <div className="ariza-onay-ozet">
      <b>Güncelleme gerekçesi</b><p>{istek.gerekce}</p>
      {istek.personelGerekcesi && <><b>Personel değişikliği gerekçesi</b><p>{istek.personelGerekcesi}</p></>}
      {istek.bilgiler.oncelik !== kayit.oncelik &&
        <><b>Öncelik değişikliği gerekçesi</b><p>{istek.bilgiler.oncelikGerekcesi}</p></>}
    </div>
    <p>Değişiklikler işlem geçmişine kaydedilir. Müdahale kayıtları, bulgular ve teknik kanıtlar korunur.</p>
    {hata && <p role="alert" className="yp-hata">{hata}</p>}
    <footer>
      <button type="button" onClick={kapat} disabled={bekle}>Düzenlemeye Dön</button>
      <button type="button" onClick={kaydet} disabled={bekle}>{bekle ? 'Güncelleniyor…' : '✓ Değişiklikleri Onayla'}</button>
    </footer>
  </dialog>
}
