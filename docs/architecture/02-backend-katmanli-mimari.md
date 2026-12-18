# Backend katmanları

PDD-003–005, 008, 015 · [com.liftsafe](../../backend/src/main/java/com/liftsafe) içinde config güvenlik, saat ve geliştirme verisini yapılandırır. controller HTTP girdisini dto isteklerine bağlar. service şirket yetkisini ve iş kurallarını denetler. repository sorguları yürütür. entity kalıcı kayıtları modeller. exception API hatalarını ve hata eşlemelerini içerir.

Örnek akış — GET /api/asansorler/{id} → AsansorController → AsansorServisi → AsansorRepository → PostgreSQL. Servis sonucu AsansorDetayYaniti olarak döndürür. Şirket kapsamı dışında kalan kimlik için 404 üretilir.
