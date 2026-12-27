# PDD-061-F · Şirket güvenliği ve geçmişi

2026-12-27 · [Özgün prompt](../prompts/061-F-sirket-guvenligi.md) · [Yönetim işlemleri](061-G-sirket-islemleri.md)

Şirket erişimi, yönetici aktivasyonu, son başarılı giriş, son başarısız giriş ve son 24 saatteki başarısız giriş sayısı şirket kapsamındaki kayıtlardan alınır. Kilit bilgisi mevcut değil. Uyarılar kritik arıza ve bulguları, geciken bakımları, bekleyen denetimleri, yönetici, kota, ödeme ve abonelik durumlarını içerir.

Zaman çizelgesi şirket oluşturma, durum, yönetim ve seçili hesap güvenliği kayıtlarından son 15 hareketi gösterir. İlk kayıt notu ve V31 dahili notları yalnız SUPER_ADMIN detay yanıtındadır. Not metni hesap hareketlerine ve XLSX raporuna eklenmez. Yeni notlar ve yönetim geçmişi için V31 hazırlandı, uygulanmadı.

F/G ortak doğrulamasında backend compile ve frontend build birer kez başarılı oldu. Test ve çalışma zamanı doğrulaması yapılmadı.
