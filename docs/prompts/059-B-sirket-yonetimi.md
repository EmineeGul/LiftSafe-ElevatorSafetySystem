PDD-059-B/C: Mevcut şirket ve SUPER_ADMIN altyapısını incele. Şirket Yönetimi ekranının gerçek backend API ve frontend entegrasyonunu geliştir.

- Yalnızca SUPER_ADMIN platform genelindeki şirket kayıtlarına erişebilsin. Backend yetkilendirmesi zorunlu olsun.
- Şirket kodu, yönetici, kayıt tarihi, durum, kullanıcı ve asansör sayılarını gerçek verilere bağla.
- 6 KPI kartı, son 6 aylık şirket büyümesi, abonelik dağılımı, kapasite göstergeleri ve uyarıları tamamla.
- Kullanıcı/asansör kota oranlarını gerçek limitlerden hesapla.
- Şirket, abonelik ve ödeme durumlarını bağımsız tut. Altyapısı olmayan finansal verileri uydurma.
- PDD-058 Platform Genel Bakış ekranıyla ortak kullanılabilecek servisleri tekrar kullan; mükerrer altyapı oluşturma.
- Şirket izolasyonunu ve teknik kayıtları koru. Hassas bilgileri API yanıtlarına dahil etme.
- Gerekirse V26 migration hazırla, uygulama.
- Şirket durum değiştirme, dışa aktarma ve diğer ekranları sonraki aşamaya bırak.

Backend compile ve frontend build birer kez çalıştır. PDD-B/C kayıtlarını ayrı güncelle. Test, sunucu, migration uygulama ve Git işlemi yapma. Minimum token kullan, kısa rapor ver.
