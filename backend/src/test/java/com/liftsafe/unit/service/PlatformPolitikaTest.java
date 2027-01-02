package com.liftsafe.unit.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.liftsafe.controller.PlatformAyarController.Istek;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.service.IslemPolitikasi;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlatformPolitikaTest {
    private final ObjectMapper json=new ObjectMapper();
    private final ObjectNode ayar=json.valueToTree(IslemPolitikasi.TEMEL);

    private IslemPolitikasi politika() {
        var p=json.convertValue(ayar,IslemPolitikasi.class);
        p.dogrula();
        return p;
    }

    @Test void planliBakimYalnizAraliktaEtkin() {
        ayar.put("bakimModu",true).put("baslangic","2000-01-01T00:00").put("bitis","2099-01-01T00:00");
        assertTrue(politika().bakimAktif());
        ayar.put("bitis","2001-01-01T00:00");
        assertFalse(politika().bakimAktif());
        ayar.put("bitis","1999-01-01T00:00");
        assertThrows(AsansorApiException.class,this::politika);
        ayar.put("bitis","");
        assertThrows(AsansorApiException.class,this::politika);
    }

    @Test void istekParolasiJsonVeMetindeYok() throws Exception {
        String secret=UUID.randomUUID().toString();
        var istek=json.readValue(json.createObjectNode().put("parola",secret).toString(),Istek.class);
        assertEquals(secret,istek.parola());
        assertFalse(json.valueToTree(istek).has("parola"));
        assertFalse(istek.toString().contains(secret));
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
        "denemeGun,-1,365", "ekGun,-1,365", "kdv,-1,100", "vade,-1,365",
        "bakimGun,0,730", "denetimGun,0,730", "mudahaleSaat,0,720",
        "dosyaMb,0,10", "kotaGb,0,100000", "cpu,0,100", "ram,0,100",
        "disk,0,100", "hataOrani,0,100", "p95,0,60000", "logGun,1,7", "olayGun,1,7"
    })
    void ayarSinirlariDahilDisiGecersiz(String alan, int alt, int ust) {
        ayar.put(alan, alt);
        assertDoesNotThrow(() -> { politika(); });
        ayar.put(alan, ust);
        assertDoesNotThrow(() -> { politika(); });

        ayar.put(alan, alt - 1);
        assertThrows(AsansorApiException.class, this::politika);
        ayar.put(alan, ust + 1);
        assertThrows(AsansorApiException.class, this::politika);
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
        "onEk,LS-1234567,LS-12345678", "onEk,ABC,abc", "onEk,A-B,A/B",
        "duyuru,GUNCELLEME,ACIK", "uzantilar,PDF_JPG_PNG,EXE"
    })
    void tanimsizPolitikaMetniReddedilir(String alan, String uygun, String hatali) {
        ayar.put(alan, uygun);
        politika();

        ayar.put(alan, hatali);
        assertThrows(AsansorApiException.class, this::politika);
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {
        "yaklasanBakim", "gecikenBakim", "yeniAriza", "denetim", "uygunluk", "sistem"
    })
    void yalnizSecilenBildirimKapanir(String alan) {
        ayar.put(alan, false);

        var kapali = politika().kapaliBildirimler();

        assertEquals(java.util.Set.of(alan), kapali);
    }
}
