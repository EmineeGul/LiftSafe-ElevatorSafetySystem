package com.liftsafe.unit.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.service.SirketAyarServisi;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import static org.junit.jupiter.api.Assertions.*;

class YeniSirketTest {
    @Test void gecerliPdfBelgeOlabilirAmaLogoOlamaz() throws Exception {
        try (var pdf = new org.apache.pdfbox.pdmodel.PDDocument()) {
            pdf.addPage(new org.apache.pdfbox.pdmodel.PDPage());
            var out = new java.io.ByteArrayOutputStream();
            pdf.save(out);
            var dosya = new MockMultipartFile("belge","belge.pdf","application/pdf",out.toByteArray());
            assertEquals("application/pdf",servis.dosyalar(admin,false,List.of(dosya)).get(0).mime());
            assertThrows(AsansorApiException.class, () -> servis.dosyalar(admin,true,List.of(dosya)));
        }
    }

    private final SirketAyarServisi servis = new SirketAyarServisi(null,null,null,null);
    private final OturumBilgisi admin = new OturumBilgisi(1L,"A","B","",List.of("SUPER_ADMIN"),null);

    @Test void sirketYetkisiDosyaOkumayaYetmez() {
        var yerel = new OturumBilgisi(2L,"A","B","",List.of("SIRKET_ADMIN"),null);
        assertThrows(AccessDeniedException.class, () -> servis.dosyalar(yerel,true,List.of()));
    }
}
