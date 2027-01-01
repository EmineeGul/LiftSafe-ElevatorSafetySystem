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
}
