PDD-075-C: AGENTS.md ve PDD-072–075-B altyapısını incele.

- Docker Desktop, Docker Engine, WSL2 ve Jenkins servis hesabının Docker erişimini kontrol et.
- Mevcut Docker altyapısını kullan; gerekli düzeltmeleri yap.
- AI tarafından üretilen test ve onarım kodları için JDK 17 tabanlı güvenli container izolasyonu oluştur.
- Root yetkisini, dış ağ erişimini, Docker socket erişimini, gerçek DB ve gizli bilgilere erişimi engelle.
- CPU, RAM, süreç ve çalışma süresi sınırları uygula.
- Ana proje salt okunur olsun; yalnız geçici çalışma dizini yazılabilir olsun.
- İzolasyon sağlanamazsa üretilen kodu çalıştırma, BLOCKED döndür.
- Güvenli test çalıştırma, mutasyon yakalama, yetkisiz erişim engelleme ve kaynak sınırlarını hedefli doğrula.
- Jenkins, Quality Gate, SQLite ve Dashboard entegrasyonunu koru.
- Mevcut 665 uygulama testini ve 10 senaryo şablonunu değiştirme.
- PDD, README, rapor, indeks ve izlenebilirliği güncelle. Geçici container ve süreçleri temizle.

Yönetici yetkisi veya sistem değişikliği gerekiyorsa onay iste. Git, Groq, Jenkins build ve deploy çalıştırma. Minimum token kullan. Kısa sonuç raporu ver.
