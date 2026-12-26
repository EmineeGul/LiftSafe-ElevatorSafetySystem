export const roller = { SIRKET_ADMIN: 'Şirket Yöneticisi', TEKNISYEN: 'Teknisyen', DENETCI: 'Denetçi' }

export const bildirimler = [
  ['yaklasanBakim', 'Yaklaşan bakım'], ['gecikenBakim', 'Geciken bakım'], ['yeniAriza', 'Yeni arıza'],
  ['kritikAriza', 'Kritik arıza', true], ['denetim', 'Yaklaşan güvenlik denetimi'],
  ['kritikBulgu', 'Kritik teknik bulgu', true], ['uygunluk', 'Uygunluk değerlendirmesi'], ['sistem', 'Sistem'],
]

export const yeniKullaniciIslemi = 'yeni-kullanici'

export const hesaplar = { AKTIF: 'Aktif', PASIF: 'Pasif' }
export const durumlar = {
  GOREVSIZ: 'Açık görev yok', PLANLI: 'Planlı / bekleyen', BAKIM: 'Bakım', ARIZA: 'Arıza',
  DENETIM: 'Denetim', BIRDEN_FAZLA: 'Birden fazla görev',
}
