export const ilceSecenekleri = {
  Malatya: ['Battalgazi', 'Yeşilyurt'],
  Ankara: ['Çankaya', 'Keçiören', 'Yenimahalle'],
  İstanbul: ['Beşiktaş', 'Kadıköy', 'Üsküdar'],
}

export const asansorBolumleri = [
  { id: 'genelBilgiler', baslik: 'Genel Bilgiler', alanlar: [
    { id: 'asansor-kodu', ad: 'Asansör Kodu', zorunlu: true, ipucu: 'LS-0049' },
    { id: 'asansor-adi', ad: 'Asansör Adı', zorunlu: true, ipucu: 'Örn. Ana Bina Asansörü' },
    { id: 'marka', ad: 'Marka', zorunlu: true },
    { id: 'model', ad: 'Model', zorunlu: true },
    { id: 'seri-numarasi', ad: 'Seri Numarası' },
    { id: 'uretim-yili', ad: 'Üretim Yılı', tur: 'number', min: 1 },
    { id: 'montaj-tarihi', ad: 'Montaj Tarihi', tur: 'date' },
    { id: 'hizmete-baslama', ad: 'Hizmete Başlama Tarihi', tur: 'date' },
  ] },
  { id: 'konumBilgileri', baslik: 'Bina ve Konum Bilgileri', alanlar: [
    { id: 'bina-adi', ad: 'Bina / Tesis Adı', zorunlu: true },
    { id: 'bina-turu', ad: 'Bina Türü', secenekler: ['Konut', 'İş Merkezi', 'Alışveriş Merkezi', 'Hastane', 'Otel', 'Kamu Binası', 'Eğitim Kurumu', 'Diğer'] },
    { id: 'il', ad: 'İl', secenekler: Object.keys(ilceSecenekleri), bilgi: 'Örnek il ve ilçe listesi.' },
    { id: 'ilce', ad: 'İlçe', secenekler: [] },
    { id: 'mahalle', ad: 'Mahalle' },
    { id: 'blok-numarasi', ad: 'Bina / Blok Numarası' },
    { id: 'acik-adres', ad: 'Açık Adres', tur: 'textarea', tam: true, zorunlu: true },
    { id: 'bina-ici-konum', ad: 'Asansörün Bina İçerisindeki Konumu', tam: true, ipucu: 'Örn. A Blok, giriş holü' },
  ] },
  { id: 'teknikOzellikler', baslik: 'Teknik Özellikler', sutun: 3, alanlar: [
    { id: 'tahrik-turu', ad: 'Tahrik Türü', secenekler: ['Elektrikli', 'Hidrolik', 'Diğer'] },
    { id: 'kullanim-turu', ad: 'Kullanım Türü', secenekler: ['Yolcu Asansörü', 'Yük Asansörü', 'Yolcu ve Yük Asansörü', 'Sedye Asansörü', 'Servis Asansörü', 'Diğer'] },
    { id: 'tasima-kapasitesi', ad: 'Taşıma Kapasitesi (kg)', tur: 'number', min: 1 },
    { id: 'kisi-kapasitesi', ad: 'Kişi Kapasitesi', tur: 'number', min: 1 },
    { id: 'durak-sayisi', ad: 'Durak Sayısı', tur: 'number', min: 1 },
    { id: 'seyir-mesafesi', ad: 'Seyir Mesafesi (m)', tur: 'number', adim: 'any' },
    { id: 'nominal-hiz', ad: 'Nominal Hız (m/s)', tur: 'number', adim: 'any' },
    { id: 'makine-dairesi', ad: 'Makine Dairesi Durumu', secenekler: ['Makine Daireli', 'Makine Dairesiz'] },
    { id: 'kapi-turu', ad: 'Kapı Türü', secenekler: ['Otomatik', 'Yarı Otomatik', 'Manuel'] },
    { id: 'kontrol-sistemi', ad: 'Kontrol Sistemi', tam: true },
  ] },
  { id: 'bakimDenetimBilgileri', baslik: 'Bakım ve Denetim Bilgileri', sutun: 3,
    bilgi: 'Bakım periyodu ve planlanan tarihler kayıt bilgisidir. Uygunluk değerlendirmesi denetim sürecinde yapılır.',
    alanlar: [
      { id: 'son-bakim', ad: 'Son Bakım Tarihi', tur: 'date' },
      { id: 'bakim-periyodu', ad: 'Bakım Periyodu', secenekler: ['Aylık', 'İki Aylık', 'Üç Aylık', 'Altı Aylık', 'Yıllık'] },
      { id: 'sonraki-bakim', ad: 'Sonraki Planlanan Bakım Tarihi', tur: 'date' },
      { id: 'son-denetim', ad: 'Son Güvenlik Denetimi Tarihi', tur: 'date' },
      { id: 'sonraki-denetim', ad: 'Sonraki Planlanan Denetim Tarihi', tur: 'date' },
      { id: 'teknik-personel', ad: 'Sorumlu Teknik Personel', ipucu: 'Ad ve soyad' },
    ] },
]

export const dosyaKurallari = {
  fotograflar: { boyut: 5, adet: 5, formatlar: { jpg: 'image/jpeg', jpeg: 'image/jpeg', png: 'image/png', webp: 'image/webp' } },
  belgeler: { boyut: 10, adet: 25, formatlar: { pdf: 'application/pdf', jpg: 'image/jpeg', jpeg: 'image/jpeg', png: 'image/png' } },
}

export const belgeTurleri = ['Asansör Tescil Belgesi', 'CE Uygunluk Belgesi', 'Teknik Doküman', 'Bakım Raporu', 'Periyodik Kontrol Raporu', 'Diğer']
export const notSiniri = 1000

export const baslangicDurumlari = {
  kayitDurumu: 'Aktif',
  guvenlikDenetimi: 'Henüz Denetlenmedi',
  uygunluk: 'degerlendirilmedi',
  bakimDurumu: 'Bakım Planı Oluşturulmadı',
}
