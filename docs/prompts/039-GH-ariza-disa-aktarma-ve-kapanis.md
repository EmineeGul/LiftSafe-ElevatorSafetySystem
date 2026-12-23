# PDD-039-G/H – Arıza Yönetimi Dışa Aktarma ve Modül Kapanışı

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-039-A/B/C/D/E/F tamamlandı. Mevcut arıza API'lerini ve ortak bileşenleri tekrar kullan.

## G – Dışa aktarma ve kritik arıza göstergeleri

- Excel (.xlsx), CSV ve PDF dışa aktarma işlemlerini geliştir.
- Mevcut arama, filtreleme ve sıralama koşullarını dışa aktarmada koru.
- Yalnızca yetkili şirketin filtrelenmiş tüm kayıtlarını dışa aktar.
- Excel ve CSV formül enjeksiyonuna karşı koruma sağla.
- Türkçe karakterleri koru.
- Boş kayıt ve dışa aktarma hatalarını yönet.
- Mevcut kütüphaneleri kullan. Gereksiz bağımlılık ekleme.

Kritik arıza ve güvenlik uyarıları panelini gerçek verilere bağla.

- Yalnızca kritik açık arızaları göster.
- Kritik arızaları görüntüle bağlantısını ilgili filtreye bağla.
- Personel atanmamış kritik arızaları vurgula.
- Kritik önceliği resmi kullanım yasağı veya güvenlik sonucu olarak gösterme.
- Müdahale hedefi ve tekrarlayan arıza politikaları tanımlanmadığı için ilgili göstergeleri Tanımlanmadı, filtreleri pasif bırak.
- Henüz geliştirilmeyen detay, oluşturma, düzenleme ve müdahale işlemlerini pasif tut.

## H – Nihai doğrulama ve kapanış

İzole PostgreSQL ortamında Flyway V1–V10 doğrulaması yap.



Geçici test verileriyle gerçek API ve Chrome üzerinden aşağıdaki senaryoları doğrula:

- Arıza listeleme ve şirket izolasyonu.
- Yetkisiz erişimin reddedilmesi.
- V10 FK, UNIQUE, CHECK ve işlem geçmişi korumaları.
- Altı istatistik kartının doğruluğu.
- Açık ve kritik açık arıza sayılarının tutarlılığı.
- Aylık grafikler ve tür dağılımı.
- Gerçek müdahale ve çözüm süreleri.
- Personel atamasının müdahale başlangıcı sayılmaması.
- Arama, filtreleme, sıralama ve sayfalama.
- Excel, CSV ve PDF çıktılarının içerik ve şirket izolasyonu.
- Kritik arıza paneli ve hızlı filtre.
- Boş veri ve API hata durumları.
- Tanımlanmamış politika göstergeleri.
- Mevcut asansör ve bakım işlevlerinin korunması.

Mevcut 326 Unit Testi tüm kod değişiklikleri tamamlandıktan sonra bir kez çalıştır. Surefire sonuçlarını doğrula.



Backend derleme ve frontend build gerçekleştir.



Başarısız veya doğrulanamayan işlemleri açıkça raporla. Zorunlu kabul kriterleri karşılanmadıysa PDD-039'u kapatma.

## Sınırlar

- Yalnızca ilgili dosyaları incele.
- Tüm projeyi tarama.
- Gereksiz refactoring yapma.
- Yeni Unit Test yazma.
- Mevcut testleri silme veya zayıflatma.
- Mevcut migration dosyalarını değiştirme.
- Yeni migration gerekirse dur ve gerekçesini bildir.
- Gerçek veritabanına dokunma.
- Yeni arıza oluşturma, detay, düzenleme ve müdahale modüllerini geliştirme.
- Şirket politikaları için rastgele süre veya eşik belirleme.
- 8085 ve 5175 portlarını değiştirme.
- İş sonunda yalnızca kendi başlattığın geçici süreçleri kapat.
- Git, GitHub ve Jenkins işlemleri yapma.

## PDD dokümantasyonu

Prompt:



docs/prompts/039-GH-ariza-disa-aktarma-ve-kapanis.md



Aşama raporu:



docs/reports/039-GH-ariza-disa-aktarma-ve-kapanis-raporu.md



Genel modül raporu:



docs/reports/039-ariza-yonetimi-modulu-raporu.md



İlgili indeksleri, modül dokümantasyonunu, gereksinimleri, test sonuçlarını ve izlenebilirlik matrisini güncelle.



Eksik şirket politikalarını ve henüz geliştirilmeyen işlemleri açıkça belgeleyerek kapsam dışında tut.



G ve H sonuçlarını ayrı raporla. Kapsamdaki tüm zorunlu doğrulamalar başarılıysa PDD-039'u kapat.



Kısa sonuç raporu ver ve dur. PDD-040'a geçme.
