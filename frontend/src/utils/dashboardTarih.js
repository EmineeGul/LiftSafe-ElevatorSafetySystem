const tarihBicimi = new Intl.DateTimeFormat('tr-TR', { dateStyle: 'medium' })

// Gün farkını yerel takvimde hesaplar ve ay geçişlerini Date'e bırakır.
export function tarihBicimle(tarih, gunFarki = 0) {
  const gun = new Date(tarih)
  gun.setDate(gun.getDate() + gunFarki)
  return tarihBicimi.format(gun)
}
