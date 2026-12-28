# PDD-065-D · Abonelik ve finans politikaları · PARTIAL

2026-12-28 · [Özgün ortak prompt](../prompts/065-D-abonelik-finans.md)

B/C değişken adı düzeltmesi geliştirme öncesi Maven derlemesiyle doğrulandı. Kategoriler 5 ve 6, V39 ile eklenen işlem politikalarını mevcut sürüm denetimi, yönetici doğrulaması, atomik işlem ve alan bazlı Audit Log üzerinden kullanır.

Deneme paket sınırını aşamaz. Manuel yenileme, otomatik yenileme tercihi, işlem başına ek süre, paket geçişi, fiyat düzenleme ve özel kota denetlenir. Otomatik çalıştırma eklenmedi.

Yeni faturalar için KDV, azami vade ve numara ön eki denetlenir. Numara elle girilir. Yeni kısmi ödemeler, doğrulama için dekont şartı, yeni ve kısmi iadeler yapılandırılabilir. Geçmiş tutarları değiştiren işlem eklenmedi.

Abonelik servisindeki ad çakışması düzeltildi. Son doğrulamada 147 Java kaynağı target/065-compile dizinine başarıyla derlendi. Frontend build başarılı, Vite 500 kB uyarısı verdi. V39 uygulanmadı. Test ve canlı doğrulama yapılmadı.
