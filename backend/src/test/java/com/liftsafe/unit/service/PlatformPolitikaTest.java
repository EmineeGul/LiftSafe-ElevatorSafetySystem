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

    @Test void izlemeSinirlariVeLogGorunurlugu() {
        ayar.put("metrikSn",15).put("cpu",100).put("logGun",1).put("p95",60000);
        assertDoesNotThrow(this::politika);
        for (String key:new String[]{"cpu","ram","disk","hataOrani","metrikSn","logGun","olayGun","p95"}) {
            var eski=ayar.get(key);
            ayar.put(key,key.equals("p95")?60001:101);
            assertThrows(AsansorApiException.class,this::politika,key);
            ayar.set(key,eski);
        }
    }

    @Test void istekParolasiJsonVeMetindeYok() throws Exception {
        String secret=UUID.randomUUID().toString();
        var istek=json.readValue(json.createObjectNode().put("parola",secret).toString(),Istek.class);
        assertEquals(secret,istek.parola());
        assertFalse(json.valueToTree(istek).has("parola"));
        assertFalse(istek.toString().contains(secret));
    }

    @Test void islemSinirlariVarsayilanlariBozmaz() {
        for (String key:new String[]{"kdv","denemeGun","vade","bakimGun","denetimGun","mudahaleSaat","dosyaMb","kotaGb"}) {
            var eski=ayar.get(key);
            ayar.put(key,-2);
            assertThrows(AsansorApiException.class,this::politika,key);
            ayar.set(key,eski);
        }
        assertEquals(IslemPolitikasi.TEMEL,politika());
    }
}
