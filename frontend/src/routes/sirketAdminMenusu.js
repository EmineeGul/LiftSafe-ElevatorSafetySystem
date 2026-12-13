export const yeniAsansorIslemi = 'yeni'

export const menuGruplari = [
  { ad: 'Genel', sayfalar: [{ id: 'ana-sayfa', ad: 'Ana Sayfa', simge: '⌂' }] },
  {
    ad: 'Güvenlik ve Operasyon',
    sayfalar: [
      { id: 'asansorler', ad: 'Asansörler', simge: '▥' },
      { id: 'bakim', ad: 'Bakım Yönetimi', simge: '⚒' },
      { id: 'ariza', ad: 'Arıza Yönetimi', simge: '⚠' },
      { id: 'denetim', ad: 'Güvenlik Denetimleri', simge: '◇' },
      { id: 'uygunluk', ad: 'Uygunluk Değerlendirmesi', simge: '✓' },
      { id: 'takvim', ad: 'Takvim', simge: '▣' },
    ],
  },
  {
    ad: 'Yönetim',
    sayfalar: [
      { id: 'kullanicilar', ad: 'Kullanıcı Yönetimi', simge: '♙' },
      { id: 'raporlar', ad: 'Raporlar', simge: '▤' },
      { id: 'ayarlar', ad: 'Ayarlar', simge: '⚙' },
    ],
  },
]

export const panelSayfalari = menuGruplari.flatMap(({ sayfalar }) => sayfalar)
