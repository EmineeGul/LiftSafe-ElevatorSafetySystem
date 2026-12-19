# PDD-033-I/J/K – Bakım Detay Modülü Kapanışı

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token tüketimiyle çalış.



PDD-033-A ile H arasındaki adımlar tamamlandı. Mevcut geliştirmeleri koru.

## Adım I – İşlem Geçmişi

Mevcut bakim_islem_gecmisi tablosunu kullanarak salt okunur İşlem Geçmişi sekmesini tamamla.



Stitch tasarımına uygun filtreler:

- Tarih aralığı.
- Kullanıcı.
- İşlem türü.

Tablo alanları:

- İşlem tarihi ve saati.
- Kullanıcı.
- Kullanıcı rolü.
- İşlem türü.
- Açıklama.
- Önceki değer.
- Yeni değer.

Yalnızca gerçek kayıtları göster. Saklanmamış geçmiş rol ve değer bilgilerini uydurma.



Gerekli salt okunur API endpointini oluştur. Şirket ve bakım izolasyonunu uygula.



Mevcut sayfalama altyapısını tekrar kullan.



İşlem geçmişi ekleme, düzenleme veya silme ekranı oluşturma.

## Adım J – Durum ve yetki kontrolleri

Bakım durumuna ve kullanıcı yetkisine göre işlem butonlarının görünürlüğünü düzenle.

- Planlandı: Başlat, Düzenle, Yeniden Planla, Personel Değiştir, İptal Et.
- Devam Ediyor: Bakım İşlemine Devam Et, Kontrol Listesi, Teknik Bulgular.
- Tamamlandı: Bakım Raporu, PDF İndir, Asansör Detayı.
- Gecikti: Gecikme uyarısı, Başlat, Yeniden Planla, Personel Değiştir.
- İptal Edildi: İptal gerekçesi, tarihi ve işlem geçmişi.

Mevcut rol ve yetkilendirme kurallarını koru.



Henüz geliştirilmemiş işlemleri açıklamalı şekilde pasif tut. Yetkisiz işlemleri gösterme.



Bu aşamada bakım başlatma, düzenleme, yeniden planlama, iptal, tamamlama veya rapor üretme backend işlemlerini geliştirme.



Bakım Detay ekranı salt okunur kalmalıdır.

## Adım K – Nihai doğrulama

Yalnızca PDD-033 kapsamında geliştirilen bileşenleri kontrol et.

- Bakım listesinden detay ekranına geçiş.
- Gerçek bakım detay API'si.
- Kimlik kartı ve süreç göstergesi.
- Altı sekmenin navigasyonu ve içerikleri.
- Kontrol listesi kayıtlı şablon bütünlüğü.
- Referans belge ön izleme ve indirme.
- İşlem geçmişi ve filtreler.
- Şirket ve belge izolasyonu.
- Duruma ve yetkiye bağlı butonlar.
- Boş durumlar ve hata yönetimi.

PDD-033-B/C raporundaki doğrulanmamış teknik kontrol tamamlanma işlem kodunu kontrol et. Gerçek kayıtla desteklenmeyen süreç aşamalarını tamamlanmış gösterme.



PDD-033-F/G/H kapsamında belge bazında yükleyen ve tarih tutulmadığı için kullanılan plan oluşturucusu ve plan zamanını açıkça bu isimlerle göster. Bunları kesin belge yükleme bilgisi olarak sunma.



PDD-031 başarılı kayıt yönlendirmesini artık gerçek Bakım Detay ekranına bağla.



Yeni migration oluşturma.



Backend için mvn.cmd test çalıştır ve mevcut 241 testin korunduğunu doğrula.



Backend derleme ve frontend build gerçekleştir.



Mümkünse tek bir izole ortamda gerçek API ve tarayıcı doğrulaması yap. Gerçek kullanıcı veritabanını değiştirme.



Doğrulanamayan davranışları raporla. Derleme başarısını gerçek entegrasyon başarısı olarak sunma.



Yeni kapsamlı Unit Test yazma. Bunlar PDD-034 kapsamında geliştirilecektir.

## PDD arşivleme

Özgün prompt:



docs/prompts/033-IJK-bakim-detay-modulu-kapanisi.md



Alt adım sonuç raporu:



docs/reports/033-IJK-bakim-detay-modulu-kapanisi-raporu.md



PDD-033 genel geliştirme raporu:



docs/reports/033-bakim-detay-modulu-raporu.md



Önceki A–H raporlarını tekrar üretme. Genel raporda mevcut raporlara bağlantı ver.



İlgili PDD indekslerini, bakım modülü dokümantasyonunu ve gereksinim izlenebilirliğini yalnızca gerekli ölçüde güncelle.



Başarılı geliştirmeleri ve doğrulama sınırlarını ayrı belirt. Kritik hata veya eksik zorunlu iş varsa PDD-033'ü tamamlandı olarak işaretleme.

## Token tasarrufu ve çalışma sınırları

- Tüm projeyi baştan sona tarama.
- Yalnızca ilgili dosyaları ve gerekli rapor bölümlerini incele.
- Önceki geliştirmeleri tekrar yapma.
- Gereksiz refactoring ve dokümantasyon oluşturma.
- Testleri gereksiz yere tekrar çalıştırma.
- Stitch belgelerine müdahale etme.
- Git, GitHub ve Jenkins işlemleri yapma.
- 8085 ve 5175 portlarını değiştirme.
- Başlattığın süreçleri işlem sonunda kapat.
- Kullanıcıya veya başka projelere ait süreçleri kapatma.
- Sonuç raporunu kısa tut.

I, J ve K tamamlandığında dur. PDD-034 Unit Test aşamasına geçme.
