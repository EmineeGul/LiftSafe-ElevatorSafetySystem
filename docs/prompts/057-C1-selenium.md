PDD-057-C1: Mevcut 10 Selenium testini koruyarak 10 yeni gerçek E2E testi geliştir.

Güvenlik:\
11\. Oturum süresinin dolması.\
12\. Rol bazlı erişim kısıtlaması.\
13\. Pasif hesapla girişin engellenmesi.\
14\. Şirketler arası yetkisiz erişimin engellenmesi.\
15\. Parola değiştirme.

Asansör yönetimi:\
16\. Asansör oluşturma.\
17\. Asansör güncelleme.\
18\. Mükerrer asansör kodunun reddedilmesi.\
19\. Asansör arşivleme.\
20\. Belge yükleme.

Mevcut Selenium Page Object Model, Maven E2E profili ve explicit wait altyapısını kullan. Gerçek Chrome, Spring Boot, React ve izole PostgreSQL ortamında çalıştır. MockMvc veya sahte API ile E2E sonucu üretme.

Senaryoları mevcut ekranlarla doğrula. Desteklenmeyen özellik varsa eşdeğer anlamlı senaryo öner; sahte başarı üretme. Test verilerini izole et, ana DB'yi koru. Sabit bekleme ve testler arası bağımlılık oluşturma.

Toplam 20 Selenium testini çalıştır. Hataları incele ve kapsam dahilinde düzelt. JUnit XML, Quality Dashboard, PDD prompt, rapor, indeks ve izlenebilirliği güncelle.

Birim ve entegrasyon testlerini değiştirme veya yeniden çalıştırma. Jenkins, Git ve deploy işlemi yapma. İşlem sonunda başlattığın süreçleri kapat. Minimum token kullan, kısa rapor ver.
