export const uygunlukSecenekleri = [
  { id: 'uygun', ad: 'Kullanıma Uygun', renk: 'yesil', simge: '✓', aciklama: 'Olumlu değerlendirilen asansörler' },
  { id: 'kosullu', ad: 'Koşullu Uygun', renk: 'turuncu', simge: '⚠', aciklama: 'Takip gerektiren asansörler' },
  { id: 'uygunsuz', ad: 'Kullanıma Uygun Değil', renk: 'kirmizi', simge: '⊗', aciklama: 'Kritik müdahale gerektiren asansörler' },
  { id: 'degerlendirilmedi', ad: 'Değerlendirilmedi', renk: 'slate' },
]

const gunBicimi = new Intl.DateTimeFormat('tr-TR', { day: '2-digit', month: '2-digit', year: 'numeric' })

export function bakimTarihiBicimle(tarih) {
  return gunBicimi.format(tarih)
}

// Takvim günü karşılaştırılır. Bugünden önce gecikmiş, bugün ve sonraki 7 gün yaklaşandır.
export function bakimDurumuBul(sonrakiBakim, bugun) {
  const bugunBaslangici = new Date(bugun.getFullYear(), bugun.getMonth(), bugun.getDate())
  const yaklasanSiniri = new Date(bugun.getFullYear(), bugun.getMonth(), bugun.getDate() + 8)
  if (sonrakiBakim < bugunBaslangici) return 'Gecikmiş'
  return sonrakiBakim < yaklasanSiniri ? 'Yaklaşan' : 'Güncel'
}

// Her iki ekranın sayaçları aynı kayıt listesinden türetilir.
export function asansorIstatistikleriniHesapla(kayitlar) {
  return kayitlar.reduce((sayilar, { uygunluk, bakimDurumu }) => {
    sayilar[uygunluk]++
    if (bakimDurumu === 'Gecikmiş') sayilar.geciken++
    if (bakimDurumu === 'Yaklaşan') sayilar.yaklasan++
    return sayilar
  }, { toplam: kayitlar.length, uygun: 0, kosullu: 0, uygunsuz: 0, degerlendirilmedi: 0, geciken: 0, yaklasan: 0 })
}

const siralamaBicimi = new Intl.Collator('tr-TR', { numeric: true })
const aramaMetni = (deger) => deger.trim().toLocaleLowerCase('tr-TR').normalize('NFD').replace(/\p{M}/gu, '').replaceAll('ı', 'i')

// Aramanın her kelimesi kod, bina veya adres metninde bulunmalı. Seçili filtreler birlikte uygulanır.
export function asansorleriFiltrele(kayitlar, filtreler) {
  const kelimeler = aramaMetni(filtreler.arama).split(/\s+/).filter(Boolean)
  return kayitlar.filter((kayit) => {
    const metin = aramaMetni([kayit.kod, kayit.bina, kayit.adres, kayit.konum].join(' '))
    return kelimeler.every((kelime) => metin.includes(kelime))
      && Object.entries(filtreler).every(([alan, deger]) => alan === 'arama' || !deger || kayit[alan] === deger)
  })
}

// Metinler Türkçe alfabetik sırayla, bakım tarihleri kronolojik sırayla karşılaştırılır.
export function asansorleriSirala(kayitlar, { alan, yon }) {
  return kayitlar.toSorted((ilk, ikinci) => {
    const fark = ilk[alan] instanceof Date
      ? ilk[alan] - ikinci[alan]
      : siralamaBicimi.compare(ilk[alan], ikinci[alan])
    return fark * yon || siralamaBicimi.compare(ilk.kod, ikinci.kod)
  })
}
