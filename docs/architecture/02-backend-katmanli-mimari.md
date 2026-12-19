# Backend katmanları

PDD-003–005, 008, 015 · [com.liftsafe](../../backend/src/main/java/com/liftsafe) içinde config güvenlik, saat ve geliştirme verisini yapılandırır. controller HTTP girdisini dto isteklerine bağlar. service şirket yetkisini ve iş kurallarını denetler. repository sorguları yürütür. entity kalıcı kayıtları modeller. exception API hatalarını ve hata eşlemelerini içerir.

Örnek akış — GET /api/asansorler/{id} → AsansorController → AsansorServisi → AsansorRepository → PostgreSQL. Servis sonucu AsansorDetayYaniti olarak döndürür. Şirket kapsamı dışında kalan kimlik için 404 üretilir.

## Yeni bakım planlama · [PDD-031](../prompts/031-yeni-bakim-planlama-modulu.md) · [Geliştirme raporu](../reports/031-yeni-bakim-planlama-modulu-raporu.md)

BakimPlanlamaController çok parçalı istekte plan JSON nesnesini doğrular. BakimPlanlamaServisi oturum şirketini, İstanbul saatini ve DosyaBicimi denetimini kullanır. BakimPlanlamaRepository aynı transaction içinde JDBC ile asansör ve ardından teknisyen satırını kilitler. READ COMMITTED altında bekleme bittikten sonra açık işler tekrar okunur. Diğer yazma yolları da bu sırayı korumalıdır.
