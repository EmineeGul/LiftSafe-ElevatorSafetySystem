# PDD-068-C · Frontend

PDD-068-B/C: Super Admin merkezi Kullanıcı Yönetimi ekranının backend ve frontend entegrasyonunu tamamla.

- Mevcut kullanıcı, şirket, rol, abonelik, kota, hesap güvenliği ve Audit Log altyapısını tekrar kullan.
- Yalnızca SUPER_ADMIN erişebilen merkezi kullanıcı listeleme ve istatistik API'lerini geliştir.
- 8 KPI, son 6 aylık kullanıcı büyümesi, rol dağılımı, şirket bazlı kullanıcı/kota analizi ve güvenlik uyarılarını gerçek verilerle bağla.
- Kategori sekmeleri, ad/soyad/e-posta/kullanıcı numarası/şirket araması, rol, departman, hesap durumu, abonelik ve tarih filtrelerini çalıştır.
- Backend taraflı sıralama, sayfalama ve toplam kayıt sayılarını uygula.
- Kullanıcı tablosu, profil fotoğrafları, durum etiketleri ve son kullanıcı yönetimi hareketlerini bağla.
- Verileri Yenile, filtre temizleme, kullanıcı detayı/düzenleme ve şirket detayı bağlantılarını çalıştır.
- Yetkili ve filtrelenmiş Excel, CSV ve PDF dışa aktarma işlemlerini mevcut altyapıyla geliştir.
- Hassas bilgileri maskele. Şifre, JWT ve oturum anahtarlarını döndürme.
- Mevcut dört rolü koru. Desteklenmeyen rol, istatistik ve güvenlik özelliklerini uydurma.
- Şirket Admini yetkilerini ve şirket izolasyonunu değiştirme.
- Migration gerekirse V43 veya sıradaki uygun sürümü hazırla; gerçek DB'ye uygulama.
- Stitch tasarımını koru. Gereksiz refactoring yapma.
- Backend compile ve frontend build doğrulaması yap.
- PDD-068-B/C prompt, rapor, indeks ve izlenebilirlik kayıtlarını ayrı güncelle.

Yeni kullanıcı oluşturma, detay API'si, düzenleme ve kritik hesap işlemlerini sonraki aşamalara bırak. Yeni test, sunucu, Jenkins, Git ve AI Agent işlemi yapma. Minimum token kullan, kısa sonuç raporu ver.
