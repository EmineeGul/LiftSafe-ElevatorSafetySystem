# PDD-090-F3 · Jenkins #86

[Görev](../prompts/090-F3-jenkins.md) · 2027-01-01

## Son doğrulama

**PASS** Python 81/81 ve Maven birim 125/125 yeniden çalıştı. Güncel kaynaklarla eşleşen önceki FULL XML kayıtlarında 215/215 başarılı. Entegrasyon ve Selenium yeniden çalıştırılmadı. FAST kontrolü mevcut kanıtlarla geçti. Sunucu başlatılmadı, 8085 ve 5175 boş.

**PASS** Geçiş oranları artık aşağıdaki #86 ölçümünden hesaplanıyor. Sayaçlar önceki yerel karşılaştırma oranlarını tam olarak üretti. #86 arşiv XML’i bu turda yeniden okunmadı. Geçiş testi #86 üzerinde ve kaynak değiştiğinde istisnanın uygulanmadığını da doğruladı.

**BLOCKED** Yerel FULL Gate mevcut raporlarla tekrar `incomplete agent` sonucunu verdi.

## Önceki çalışma

**FAIL — #86.** Silinen Java metodu nedeniyle 300 karakterlik girdi bulunamıyor, test bozulmuyor ve onarım önerisi oluşmuyordu. Dört doğrulama çalışan DosyaBicimiTest içine geri alındı. Onarım kimliği güncellendi. Kaynak özeti, uygulama kontrolü ve REVIEW_ONLY korundu.

**PASS — yerel.** Python 80/80 ve yeni geçiş testi 1/1. Maven 125 birim, 60 izole PostgreSQL, 17+13 Selenium. Hata ve atlama yok. FAST aynı birim ve entegrasyon kanıtlarıyla ayrı 9+9 Selenium çalıştırdı. Dört JaCoCo oturumu birleşti.

| Ölçüm | Satır | Dal |
|---|---:|---:|
| #83 SUCCESS | %87,07 | %65,87 |
| #86 arşiv XML | 4144/6340 | 1970/4688 |
| Yerel FULL | 4141/6340 | 1967/4688 |

#83 → #86 karşılaştırmasında 400 silinmiş ve 103 eksik test kimliği, iki kritik düşüş vardı. [Geçiş kaydı](../../ai-agent/pdd090.json) iş adı, #83 revizyonu, ölçümleri, 666 eski ve 215 yeni test kimliğinin özetleri ile mevcut Java kaynak ve test özetlerini sabitler. #86 sonrası yalnızca bu eşleşmede ölçüm #86’dan gelir. #83 kaynak satırlarıyla karşılaştırma sürer. İlk başarılı FULL referansı değiştirir. İzin verilen düşüş 1 yüzde puanı, değişen satır alt sınırı %80, kayıp test toleransı 0.

**PASS — yerel geçiş denemesi.** Bellek içi SQLite ile #83 arşiv envanteri ve ölçümleri kullanıldı. #86 değişen satır sayısı sıfır olduğundan eski kaynaklar için yerel satır özetleri varsayıldı. Canlı SQLite doğrulanmadı. Kapsam düşüşü ve sonraki referansta her gruptan birer test kaybı engellendi.

[Matriste](090-F3-matrix.csv) 91 verified, 71 partial, 214 missing tekrarlandı. 164 missing ve 26 partial eski #83 metotlarına bağlı. Kalan 50 missing için metot veya sınıf eşlemesi yok. 45 partial için eski metot bulunmadı. Kanıt boşluğu işlevin test edilmediğini tek başına kanıtlamaz. Otomatik yeniden eşleme yapılmadı.

**BLOCKED — FULL Gate.** Canlı AI yürütme kanıtı yok. Yerel Gate incomplete agent ile durdu. Jenkinsfile, PowerShell, Maven ve Python incelendi. FAST dağıtmaz. FULL dağıtımı SUCCESS ve Gate onayı gerektirir. Jenkins tetiklenmedi, dağıtım yapılmadı.

Spring PID 54600, 25320, 13104, 12672, 11284 ve Vite PID 65904, 61604, 38380, 25980 kapandı. 8085 ve 5175 boş.
