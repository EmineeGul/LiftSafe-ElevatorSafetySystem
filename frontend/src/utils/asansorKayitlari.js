export const uygunlukSecenekleri = [
  { id: 'uygun', ad: 'Kullanıma Uygun', renk: 'yesil', simge: '✓', aciklama: 'Olumlu değerlendirilen asansörler' },
  { id: 'kosullu', ad: 'Koşullu Uygun', renk: 'turuncu', simge: '⚠', aciklama: 'Takip gerektiren asansörler' },
  { id: 'uygunsuz', ad: 'Kullanıma Uygun Değil', renk: 'kirmizi', simge: '⊗', aciklama: 'Kritik müdahale gerektiren asansörler' },
  { id: 'degerlendirilmedi', ad: 'Değerlendirilmedi', renk: 'slate', simge: '◇', aciklama: 'Değerlendirme bekleyen asansörler' },
]

const gunBicimi = new Intl.DateTimeFormat('tr-TR', { day: '2-digit', month: '2-digit', year: 'numeric' })

export function bakimTarihiBicimle(tarih) {
  return tarih == null ? '—' : gunBicimi.format(new Date(tarih + 'T00:00:00'))
}
