export const durumlar = { MUDAHALE_BEKLIYOR: 'Müdahale Bekleyen', MUDAHALE_EDILIYOR: 'Müdahale Ediliyor',
  COZUMLENDI: 'Çözümlenen', IPTAL_EDILDI: 'İptal Edilen' }
export const tarih = new Intl.DateTimeFormat('tr-TR', { dateStyle:'short', timeStyle:'short', timeZone:'Europe/Istanbul' })

export function sure(saniye) {
  if (saniye == null) return '—'
  if (saniye < 60) return Math.round(saniye) + ' sn'
  const dk = Math.floor(saniye / 60)
  return (dk >= 60 ? Math.floor(dk / 60) + ' sa ' : '') + dk % 60 + ' dk'
}

export function Bekleme({ sonuc }) {
  return sonuc.hata ? <div className="bm-satir" role="alert">{sonuc.hata}
    <button onClick={sonuc.tekrar}>Yeniden Dene</button></div> : <p className="bm-bos" role="status">Yükleniyor…</p>
}
