const sayi = new Intl.NumberFormat('tr-TR')
export const yaz = n => Number.isFinite(n) ? sayi.format(n) : '—'
export const oran = kota => kota?.limit > 0 && Number.isFinite(kota.kullanim) ? kota.kullanim * 100 / kota.limit : null
const renk = n => n >= 100 ? 'kirmizi' : n >= 90 ? 'turuncu' : n >= 80 ? 'sari' : 'yesil'
export const tarih = s => s ? s.split('-').reverse().join('.') : '—'

export function Kota({ veri, goster = yaz }) {
  const n = oran(veri)
  if (n == null) return <span title="Kota limiti tanımlanmamış">{goster(veri?.kullanim)} / —</span>
  return <div className="sy-kota" data-renk={renk(n)}>
    {goster(veri.kullanim)} / {goster(veri.limit)} <span>{n>0 && n<1 ? '<%1' : '%'+Math.floor(n)}</span>
    <div><i style={{ width: Math.min(100, Math.max(0, n)) + '%' }} /></div>
  </div>
}

export function Etiket({ deger }) {
  if (!deger) return '—'
  const ton = { Aktif:'yesil', Ödendi:'yesil', Bekliyor:'sari', Gecikti:'kirmizi', 'Askıya alındı':'kirmizi',
    Deneme:'mavi', Pasif:'gri', 'Süresi doldu':'turuncu', Onaylandı:'mavi', Uygulandı:'yesil', Reddedildi:'kirmizi' }[deger]
  return <span className="sy-etiket" data-renk={ton}>{deger}</span>
}

