# PDD-047-G — Denetim planı kaydı

[Özgün prompt](../prompts/047-G-plan-kaydi.md) · 2026-12-26

F aşamasında Java farklı kullanıcı dizinine bakıyordu. Mevcut kullanıcı Maven deposu açıkça seçilerek çevrimdışı compile bir kez başarılı oldu. Maven sınıfları güncel buldu. Frontend build bir kez geçti.

Dinamik özet ve zorunlu kontroller JSON ve multipart kaydına bağlandı. Öncelik kodu ve zorunlu kategoriler gönderilir. Hata halinde form ve dosyalar korunur. Başarıda liste ve özet yeniden yüklenir.

Çift gönderim istemcide kilitlenir. Kod incelemesinde iki kayıt yolunun da şirket yöneticisi ve şirket kapsamını, aktif personel ve asansörü, şablon sürümü ve zorunlu kategorileri doğruladığı görüldü. Mevcut satır kilitlerinden sonra aynı saat için yeniden çakışma kontrolü yapılır.

V17–V19 uygulanmadı. Sunucu, test ve Git işlemi yapılmadı. Canlı kayıt doğrulanmadı. PDD-047 açık.
