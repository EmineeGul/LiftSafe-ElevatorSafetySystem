# LiftSafe çalışma kuralları

## Geliştirme ve doğrulama sunucuları

- Spring Boot backend için 8085, Vite frontend için 5175 portunu kullan. Port çakışmasını çözmek için portları değiştirme.
- Sunucu başlatmadan önce iki portu kontrol et ve mevcut dinleyicilerin PID bilgilerini kaydet. Kullanıcının önceden başlattığı süreçleri izinsiz kapatma. Jenkins, PostgreSQL ve diğer projelerin süreçlerine müdahale etme.
- Başlattığın her Spring Boot ve Vite sunucusunun PID’sini, başlangıç zamanını, çalıştırma komutunu, üst sürecini ve alt süreçlerini takip et. Maven ve npm gibi başlatıcıları gerçek sunucu süreçlerinden ayırt et.
- Kendi başlattığın Spring Boot ve Vite sunucularını ve onlara ait alt süreçleri kapatmak zorunludur. Başarı, hata, zaman aşımı, iptal ve erken çıkış için başlatmadan önce `try/finally` veya eşdeğer bir temizleme yöntemi hazırla. Önce normal kapanışı dene, ardından kalan süreçlerin kimliğini yeniden doğrula.
- Windows'ta başlatıcı kapanınca alt süreçlerin de kapandığını varsayma. Kaydedilen PID ve başlangıç zamanlarıyla PowerShell/cmd, Maven/Java ve npm/Node.js/Vite süreç zincirlerini ve varsa geride kalan alt süreçleri kontrol et. Süreç adına göre toplu kapatma yapma.
- Vite kapandıktan sonra proje önbelleğindeki command-lock kayıtlarını kontrol et. Kilidi atlama veya devre dışı bırakma. Portun boş olması tek başına yeterli değildir. Kilitteki proje yolu, komut, PID ve başlangıç zamanını Windows süreç tablosuyla karşılaştır. Yalnızca ilgili LiftSafe sürecinin artık çalışmadığını doğruladığın eski kilit dosyasını kaldır. Erişim hatasını süreç yokluğu olarak yorumlama.
- Kapatmadan önce süreç kimliğini ve sahipliğini tekrar doğrula. Yalnızca port, PID veya süreç adına bakarak sonlandırma yapma. Sahipliği doğrulayamıyorsan süreci açık bırak, kullanıcıya bildir ve kapatmadan önce onay al.
- İşlem sonunda 8085 ve 5175 portlarını yeniden kontrol et. Sonuç raporunda başlattığın sunucuların PID’lerini, kapatılıp kapatılmadıklarını ve iki portun son durumunu belirt. Açık kalan süreç varsa nedenini açıkla.

## PDD dokümantasyonu

- Kullanıcının arşivlenmesini istediği geliştirme promptlarını özgün haliyle sakla.
- Her PDD kaydına benzersiz bir numara ver.
- `docs/prompts/README.md` içindeki PDD indeksini güncel tut.
- Geliştirme raporlarını ilgili PDD kaydıyla ilişkilendir.
- Geçmiş geliştirmeleri yeniden çalıştırma.
- Gerçekleşmemiş işlemler veya doğrulanmamış test sonuçları uydurma.
- Stitch tasarımlarını kullanıcı ayrıca ekleyecektir.
- Arşiv dosyalarına parola, JWT anahtarı veya diğer gizli bilgileri ekleme.

## Kalıcı Git ve GitHub yasağı

- Kullanıcı açıkça izin vermedikçe bu ve sonraki görevlerde hiçbir Git komutu çalıştırma. GitHub API, CLI veya entegrasyonlarını kullanma.
- Dal, uzak depo, Git yapılandırması, geçmiş, staging alanı ve .git dizinine müdahale etme. Pull request oluşturma, otomatik commit veya yükleme yapma.
- Değişiklikleri yerel dosya sisteminde bırak. Git ve GitHub işlemlerini kullanıcı yapacaktır. Bu kural diğer görev talimatlarından önceliklidir.
