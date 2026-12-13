package com.liftsafe.service;

import com.liftsafe.dto.AsansorDosyaYaniti;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.entity.AsansorBelgesi;
import com.liftsafe.entity.AsansorFotografi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.AsansorBelgesiRepository;
import com.liftsafe.repository.AsansorFotografiRepository;
import com.liftsafe.repository.AsansorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class AsansorDosyaServisi {
    private static final int MEBIBAYT = 1024 * 1024;
    private static final int FOTOGRAF_SINIRI = 5;
    private static final int BELGE_SINIRI = 25;
    private static final Set<String> BELGE_TURLERI = Set.of("Asansör Tescil Belgesi", "CE Uygunluk Belgesi", "Teknik Doküman", "Bakım Raporu", "Periyodik Kontrol Raporu", "Diğer");

    private final AsansorRepository asansorler;
    private final AsansorFotografiRepository fotograflar;
    private final AsansorBelgesiRepository belgeler;

    public AsansorDosyaServisi(AsansorRepository asansorler, AsansorFotografiRepository fotograflar,
                              AsansorBelgesiRepository belgeler) {
        this.asansorler = asansorler;
        this.fotograflar = fotograflar;
        this.belgeler = belgeler;
    }

    // Ayni asansore paralel yuklemelerde adet siniri ve tek ana fotograf korunur.
    @Transactional
    public AsansorDosyaYaniti fotografYukle(OturumBilgisi oturum, Long asansorId,
                                          UUID yuklemeId, boolean ana, MultipartFile dosya) {
        Long sirketId = AsansorServisi.sirketKimligi(oturum);
        var asansor = asansorler.yuklemeIcinKilitle(asansorId, sirketId).orElseThrow(AsansorServisi::bulunamadi);
        var mevcut = fotograflar.findByYuklemeIdAndAsansor_IdAndAsansor_Sirket_Id(yuklemeId, asansorId, sirketId);
        if (mevcut.isPresent()) return mevcut.get().yanit();

        long adet = fotograflar.countByAsansor_IdAndAsansor_Sirket_Id(asansorId, sirketId);
        if (adet >= FOTOGRAF_SINIRI) throw new AsansorApiException(HttpStatus.CONFLICT, "En fazla 5 fotoğraf yüklenebilir.");

        var icerik = dosyayiDogrula(dosya, true);
        if (ana && adet > 0) fotograflar.anaFotografiTemizle(asansorId, sirketId);
        return fotograflar.save(new AsansorFotografi(asansor, yuklemeId, icerik.ad(), icerik.tur(),
                icerik.baytlar(), ana || adet == 0)).yanit();
    }

    // Yukleme kimligi, cevabi alinmamis basarili bir istegin guvenle tekrar edilmesini saglar.
    @Transactional
    public AsansorDosyaYaniti belgeYukle(OturumBilgisi oturum, Long asansorId,
                                       UUID yuklemeId, String belgeTuru, MultipartFile dosya) {
        Long sirketId = AsansorServisi.sirketKimligi(oturum);
        var asansor = asansorler.yuklemeIcinKilitle(asansorId, sirketId).orElseThrow(AsansorServisi::bulunamadi);
        var mevcut = belgeler.findByYuklemeIdAndAsansor_IdAndAsansor_Sirket_Id(yuklemeId, asansorId, sirketId);
        if (mevcut.isPresent()) return mevcut.get().yanit();
        if (!BELGE_TURLERI.contains(belgeTuru)) throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Geçerli bir belge türü seçin.");
        if (belgeler.countByAsansor_IdAndAsansor_Sirket_Id(asansorId, sirketId) >= BELGE_SINIRI) {
            throw new AsansorApiException(HttpStatus.CONFLICT, "En fazla 25 teknik belge yüklenebilir.");
        }

        var icerik = dosyayiDogrula(dosya, false);
        return belgeler.save(new AsansorBelgesi(asansor, yuklemeId, icerik.ad(), icerik.tur(),
                icerik.baytlar(), belgeTuru)).yanit();
    }

    // Metadata ve icerik sorgulari her zaman asansor kimligiyle birlikte sirketi de denetler.
    public List<AsansorDosyaYaniti> listele(OturumBilgisi oturum, Long asansorId, boolean fotograf) {
        Long sirketId = AsansorServisi.sirketKimligi(oturum);
        asansorler.findByIdAndSirket_Id(asansorId, sirketId).orElseThrow(AsansorServisi::bulunamadi);
        return fotograf ? fotograflar.listele(asansorId, sirketId) : belgeler.listele(asansorId, sirketId);
    }

    public DosyaIcerigi icerik(OturumBilgisi oturum, Long asansorId, Long dosyaId, boolean fotograf) {
        Long sirketId = AsansorServisi.sirketKimligi(oturum);
        var kayit = fotograf
                ? fotograflar.findByIdAndAsansor_IdAndAsansor_Sirket_Id(dosyaId, asansorId, sirketId).orElseThrow(AsansorServisi::bulunamadi)
                : belgeler.findByIdAndAsansor_IdAndAsansor_Sirket_Id(dosyaId, asansorId, sirketId).orElseThrow(AsansorServisi::bulunamadi);
        return new DosyaIcerigi(kayit.getDosyaAdi(), kayit.getIcerikTuru(), kayit.getIcerik());
    }

    private DosyaIcerigi dosyayiDogrula(MultipartFile dosya, boolean fotograf) {
        if (dosya.isEmpty()) throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Boş dosya yüklenemez.");
        int sinir = fotograf ? 5 : 10;
        if (dosya.getSize() > (long) sinir * MEBIBAYT) {
            throw new AsansorApiException(HttpStatus.PAYLOAD_TOO_LARGE, "Dosya en fazla " + sinir + " MB olabilir.");
        }
        try {
            byte[] icerik = dosya.getBytes();
            String ad = DosyaBicimi.temizAd(dosya.getOriginalFilename());
            String tur = DosyaBicimi.dogrula(ad, icerik, fotograf);
            return new DosyaIcerigi(ad, tur, icerik);
        } catch (IOException hata) {
            throw new AsansorApiException(HttpStatus.BAD_REQUEST, "Dosya okunamadı.");
        }
    }

    public record DosyaIcerigi(String ad, String tur, byte[] baytlar) {}
}
