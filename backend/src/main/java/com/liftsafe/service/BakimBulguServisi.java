package com.liftsafe.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.liftsafe.dto.Bakim.*;
import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.entity.BakimBulgu;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.BakimBulguRepository;
import com.liftsafe.repository.BakimRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.time.*;
import java.util.*;
import static org.springframework.http.HttpStatus.*;

@Service
public class BakimBulguServisi {
    public record Istek(UUID istekId, long maddeId, String baslik, String aciklama, String oncelik, String oneri) {}
    public record Bulgu(String numara, long maddeId, String kategori, String madde, String baslik,
                        String aciklama, String oncelik, String oneri, String durum, long kullaniciId,
                        String kaydeden, OffsetDateTime tarih) {}
    private record Icerik(UUID istekId, String aciklama, String oneri, String kaydeden) {}
    private static final String ONEK = "LiftSafe:bulgu:v1:";
    private final BakimServisi bakim;
    private final BakimRepository repo;
    private final BakimBulguRepository bulgular;
    private final Clock saat;
    private final ObjectMapper json;

    public BakimBulguServisi(BakimServisi bakim, BakimRepository repo, BakimBulguRepository bulgular,
                             Clock saat, ObjectMapper json) {
        this.bakim = bakim;
        this.repo = repo;
        this.bulgular = bulgular;
        this.saat = saat;
        this.json = json;
    }

    // V8 düz metin kayıtlarını da okuyabilmek için yapısal içeriği sürümle ayır.
    private Icerik oku(String metin) {
        if (metin.startsWith(ONEK)) {
            try {
                return json.readValue(metin.substring(ONEK.length()), Icerik.class);
            } catch (JsonProcessingException e) {
                throw new IllegalStateException("Bulgu içeriği okunamadı.", e);
            }
        }
        return new Icerik(null, metin, null, null);
    }

    private String yaz(Icerik veri) {
        try {
            return ONEK + json.writeValueAsString(veri);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Bulgu içeriği oluşturulamadı.", e);
        }
    }

    private Bulgu yanit(BakimBulgu b, KontrolMaddesi m, Icerik veri) {
        return new Bulgu("BLG-" + b.getId(), b.getMaddeId(), m.kategori(), m.madde(), b.getBaslik(),
                veri.aciklama(), b.getOncelik(), veri.oneri(), "ACIK", b.getKullaniciId(),
                veri.kaydeden(), b.getIslemTarihi());
    }

    @Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
    public List<Bulgu> liste(OturumBilgisi o, long id) {
        if (o.roller().contains("SIRKET_ADMIN")) bakim.detay(o, id);
        else bakim.gorevDetayi(o, id);
        long sirket = o.sirket().id();
        Map<Long,KontrolMaddesi> maddeler = new HashMap<>();
        repo.maddeler(sirket, id, null).forEach(m -> maddeler.put(m.id(), m));
        return bulgular.findBySirketIdAndBakimId(sirket, id).stream()
                .sorted(Comparator.comparing(BakimBulgu::getId).reversed())
                .map(b -> yanit(b, maddeler.get(b.getMaddeId()), oku(b.getAciklama()))).toList();
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Bulgu olustur(OturumBilgisi o, long id, Istek p) {
        long sirket = bakim.teknisyenSirketi(o);
        long kim = o.kullaniciId();
        // Aynı bakımın değerlendirme ve bulgu kayıtları ortak satır kilidini kullanır.
        if (bakim.gorev(sirket, kim, id, true) != Durum.DEVAM_EDIYOR)
            throw new AsansorApiException(CONFLICT, "Yalnızca devam eden bakımda bulgu oluşturulabilir.");
        if (p.istekId() == null || p.baslik() == null || p.baslik().isBlank() || p.aciklama() == null
                || p.aciklama().isBlank() || p.oncelik() == null
                || !Set.of("DUSUK","NORMAL","YUKSEK","KRITIK").contains(p.oncelik()))
            throw new AsansorApiException(BAD_REQUEST, "İstek kimliği, başlık, açıklama ve önem seviyesi zorunludur.");
        String baslik = p.baslik().strip();
        if (baslik.codePointCount(0, baslik.length()) > 160)
            throw new AsansorApiException(BAD_REQUEST, "Başlık en fazla 160 karakter olabilir.");
        var madde = repo.maddeler(sirket, id, p.maddeId()).stream().findFirst()
                .orElseThrow(() -> new AsansorApiException(NOT_FOUND, "Kontrol maddesi bulunamadı."));
        var veri = new Icerik(p.istekId(), p.aciklama().strip(),
                p.oneri() == null ? "" : p.oneri().strip(), o.ad() + " " + o.soyad());
        for (var b : bulgular.findBySirketIdAndBakimId(sirket, id)) {
            var eski = oku(b.getAciklama());
            if (!p.istekId().equals(eski.istekId())) continue;
            if (b.getKullaniciId() != kim || b.getMaddeId() != p.maddeId() || !baslik.equals(b.getBaslik())
                    || !p.oncelik().equals(b.getOncelik()) || !veri.aciklama().equals(eski.aciklama())
                    || !veri.oneri().equals(eski.oneri()))
                throw new AsansorApiException(CONFLICT, "Bu istek kimliği başka bir bulgu için kullanıldı.");
            return yanit(b, madde, eski);
        }
        if (!"UYGUN_DEGIL".equals(madde.sonuc()))
            throw new AsansorApiException(CONFLICT, "Önce ilgili maddede sorun tespit edildiğini kaydedin.");
        var an = OffsetDateTime.now(saat);
        var b = bulgular.save(new BakimBulgu(sirket, id, madde.id(), kim, an, baslik, yaz(veri), p.oncelik()));
        var sonuc = yanit(b, madde, veri);
        repo.bulguGecmisi(sirket, id, kim, an, sonuc.numara() + " · " + madde.madde()
                + " · " + baslik + " (" + p.oncelik() + ")");
        return sonuc;
    }
}
