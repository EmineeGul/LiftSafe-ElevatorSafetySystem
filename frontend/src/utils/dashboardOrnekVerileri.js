// Dashboard API'si hazır olana kadar ekranın kullandığı bağımsız örnek veri.
export const uygunlukAciklamalari = {
  uygun: 'Güvenlik koşullarını karşılayan asansörler',
  kosullu: 'İyileştirme koşuluyla kullanılabilen asansörler',
  uygunsuz: 'Kullanımı durdurulması gereken asansörler',
}

export const operasyonSayilari = [
  { ad: 'Açık Arızalar', adet: 8, renk: 'kirmizi', simge: '⚠' },
  { id: 'yaklasan', ad: 'Yaklaşan Bakımlar', renk: 'mavi', simge: '▣' },
  { id: 'geciken', ad: 'Geciken Bakımlar', renk: 'turuncu', simge: '◷' },
  { ad: 'Bekleyen Denetimler', adet: 6, renk: 'mor', simge: '◇' },
]

export const performansSerileri = [
  { ad: 'Planlanan bakım', renk: 'slate' },
  { ad: 'Tamamlanan bakım', renk: 'lacivert' },
  { ad: 'Güvenlik denetimi', renk: 'turkuaz' },
]

export const aylikPerformans = [
  [24, 21, 13], [28, 25, 16], [26, 23, 14], [30, 27, 17],
  [29, 26, 18], [31, 28, 19], [32, 28, 18], [36, 32, 21],
  [35, 31, 22], [37, 34, 24], [36, 33, 23], [40, 36, 25],
]

export const guvenlikUyarilari = [
  { kod: 'LS-0012', bina: 'Vadi Plaza', sorun: 'Güvenlik kontrolü uygunsuzluğu', oncelik: 'Kritik', gun: -3, durum: 'Kullanıma Uygun Değil', renk: 'kirmizi' },
  { kod: 'LS-0024', bina: 'Merkez Sitesi', sorun: 'Bakım tarihi geçmiş', oncelik: 'Yüksek', gun: -4, durum: 'Koşullu Uygun', renk: 'turuncu' },
  { kod: 'LS-0031', bina: 'Atlas İş Merkezi', sorun: 'Güvenlik denetimi bekliyor', oncelik: 'Orta', gun: -5, durum: 'Denetim Bekliyor', renk: 'mavi' },
]

export const yaklasanIslemler = [
  { kod: 'LS-0006', bina: 'Kuzey Kule', islem: 'Periyodik bakım', gun: 1, personel: 'M. Demir' },
  { kod: 'LS-0019', bina: 'Teknopark B Blok', islem: 'Güvenlik denetimi', gun: 2, personel: 'E. Kaya' },
  { kod: 'LS-0027', bina: 'Pınar Konutları', islem: 'Arıza sonrası kontrol', gun: 4, personel: 'S. Aydın' },
  { kod: 'LS-0041', bina: 'Marmara Ticaret Merkezi', islem: 'Yeniden uygunluk değerlendirmesi', gun: 6, personel: 'E. Kaya' },
]

export const sistemHareketleri = [
  { renk: 'yesil', simge: '✓', metin: 'LS-0015 numaralı asansörün bakımı tamamlandı.', kisi: 'M. Demir', zaman: '15 dakika önce' },
  { renk: 'kirmizi', simge: '⚠', metin: 'LS-0021 numaralı asansör için arıza kaydı oluşturuldu.', kisi: 'Sistem kaydı', zaman: '1 saat önce' },
  { renk: 'mavi', simge: '◇', metin: 'LS-0012 numaralı asansörün güvenlik denetimi tamamlandı.', kisi: 'E. Kaya', zaman: '2 saat önce' },
  { renk: 'turuncu', simge: '▣', metin: 'LS-0035 numaralı asansörün uygunluk durumu güncellendi.', kisi: 'Yönetim', zaman: '3 saat önce' },
  { renk: 'slate', simge: '♙', metin: 'Yeni teknik personel hesabı oluşturuldu.', kisi: 'Yönetim', zaman: '5 saat önce' },
]
