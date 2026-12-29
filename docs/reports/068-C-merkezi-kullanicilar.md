# PDD-068-C · Merkezi kullanıcı arayüzü

[Özgün prompt](../prompts/068-C-merkezi-kullanicilar.md) · [Backend](068-B-merkezi-kullanicilar.md) · 2026-12-29 · Frontend build PASS

PlatformKullanicilari ve useMerkeziKullanicilar üzerinden liste, güvenlik uyarıları, son hareketler, rol dağılımı, KPI ve aylık grafik bağlandı. Kota için mevcut şirket servisi kullanılıyor. Şirket seçimi analiz ve listeyi birlikte sınırlar. Diğer filtreler tabloyu ve dışa aktarmayı etkiler. Yenileme, temizleme, sıralama, sayfalama, profil fotoğrafları ve şirket bağlantıları eklendi.

Detay ve düzenleme rotaları kullanıcı numarasıyla maskeli liste satırını okur. Yeni detay API’si, kayıt veya kritik işlem eklenmedi. npm.cmd run build başarılı, 166 modül. Vite ana paket için 500 kB uyarısı verdi. Tarayıcı ve canlı API doğrulaması yapılmadı.
