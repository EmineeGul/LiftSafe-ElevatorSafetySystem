# Arıza müdahale backend altyapısı

[PDD-044-B](../prompts/044-B-ariza-mudahale-backend.md) · 24.12.2026 · PDD-044 açık

ArizaMudahalesi DTO, ArizaMudahaleRepository ve ArizaMudahaleServisi eklendi. Mevcut Ariza entity, şirket yöneticisi kontrolü, sürüm alanı ve geçmiş tetikleyicisi kullanıldı. V12, bakım maddesinden bağımsız müdahale, bulgu ve kontrol tablolarını şirket kapsamlı yabancı anahtarlarla tanımlar.

Arıza başına tek taslak vardır. Her kayıt taslağın tüm bulgu ve kontrollerini gönderilen listeyle değiştirir. Kesinleşmiş müdahaleler korunur. Taslak durumu değiştirmez. Başarısız işlem arızayı müdahalede bırakır. Başlangıç yoksa ilk kesin kaydın zamanı kullanılır. Çözüm bulguları kapatmaz ve asansör uygunluğunu değiştirmez.

`mvn.cmd -o compile` bir kez başarılı oldu. V12 uygulanmadı, çalışma zamanı davranışı doğrulanmadı. HTTP uç noktası eklenmedi. C aşamasına geçilmedi.
