package com.liftsafe.service;

import com.liftsafe.dto.AsansorOlusturmaIstegi;
import java.util.Objects;
import java.util.StringJoiner;

// Yalnızca düzenlenebilir alanları karşılaştır. Kimlikler ve sistem bilgileri günlüğe girmez.
final class AsansorDegisiklikleri {
    private final StringJoiner satirlar = new StringJoiner("\n");

    static String karsilastir(AsansorOlusturmaIstegi eski, AsansorOlusturmaIstegi yeni, boolean atamaDegisti) {
        var fark = new AsansorDegisiklikleri();
        fark.ekle("Asansör kodu", eski.kod(), yeni.kod());
        fark.ekle("Asansör adı", eski.ad(), yeni.ad());
        fark.ekle("Marka", eski.marka(), yeni.marka());
        fark.ekle("Model", eski.model(), yeni.model());
        fark.ekle("Seri numarası", eski.seriNumarasi(), yeni.seriNumarasi());
        fark.ekle("Üretim yılı", eski.uretimYili(), yeni.uretimYili());
        fark.ekle("Montaj tarihi", eski.montajTarihi(), yeni.montajTarihi());
        fark.ekle("Hizmete başlama", eski.hizmeteBaslama(), yeni.hizmeteBaslama());
        fark.ekle("Bina", eski.bina(), yeni.bina());
        fark.ekle("Bina türü", eski.binaTuru(), yeni.binaTuru());
        fark.ekle("İl", eski.il(), yeni.il());
        fark.ekle("İlçe", eski.ilce(), yeni.ilce());
        fark.ekle("Mahalle", eski.mahalle(), yeni.mahalle());
        fark.ekle("Blok numarası", eski.blokNumarasi(), yeni.blokNumarasi());
        fark.ekle("Adres", eski.adres(), yeni.adres());
        fark.ekle("Bina içi konum", eski.binaIciKonum(), yeni.binaIciKonum());
        fark.ekle("Tahrik türü", eski.tur(), yeni.tur());
        fark.ekle("Kullanım türü", eski.kullanimTuru(), yeni.kullanimTuru());
        fark.ekle("Taşıma kapasitesi", eski.kapasite(), yeni.kapasite());
        fark.ekle("Kişi kapasitesi", eski.kisiSayisi(), yeni.kisiSayisi());
        fark.ekle("Durak sayısı", eski.durakSayisi(), yeni.durakSayisi());
        fark.ekle("Seyir mesafesi", eski.seyirMesafesi(), yeni.seyirMesafesi());
        fark.ekle("Nominal hız", eski.nominalHiz(), yeni.nominalHiz());
        fark.ekle("Makine dairesi", eski.makineDairesi(), yeni.makineDairesi());
        fark.ekle("Kapı türü", eski.kapiTuru(), yeni.kapiTuru());
        fark.ekle("Kontrol sistemi", eski.kontrolSistemi(), yeni.kontrolSistemi());
        fark.ekle("Bakım periyodu", eski.bakimPeriyodu(), yeni.bakimPeriyodu());
        fark.ekle("Planlanan bakım", eski.sonrakiBakim(), yeni.sonrakiBakim());
        fark.ekle("Planlanan denetim", eski.sonrakiDenetim(), yeni.sonrakiDenetim());
        fark.ekle("Teknik personel", eski.teknikPersonel(), yeni.teknikPersonel());
        fark.ekle("Teknik notlar", eski.teknikNotlar(), yeni.teknikNotlar());
        if (atamaDegisti && Objects.equals(eski.teknikPersonel(), yeni.teknikPersonel())) {
            fark.satirlar.add("Teknisyen ataması değişti (aynı ad): " + yeni.teknikPersonel());
        }
        return fark.satirlar.toString();
    }

    private void ekle(String alan, Object eski, Object yeni) {
        if (!Objects.equals(eski, yeni)) {
            satirlar.add(alan + ": " + deger(eski) + " → " + deger(yeni));
        }
    }

    private String deger(Object veri) {
        return veri == null ? "—" : veri.toString().replaceAll("[\\r\\n]+", " ");
    }
}
