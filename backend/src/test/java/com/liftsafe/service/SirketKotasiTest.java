package com.liftsafe.service;

import com.liftsafe.exception.AsansorApiException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SirketKotasiTest {
    @Mock JdbcTemplate db;
    @InjectMocks PlatformAyarServisi servis;

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void sinirsizSirketIcinSayimYapilmaz(boolean kullanici) {
        servis.kapasite(42, kullanici, 0);

        verifyNoInteractions(db);
    }

    @ParameterizedTest
    @CsvSource({"true,kullanicilar,4,true", "true,kullanicilar,5,false", "true,kullanicilar,6,false",
                "false,asansorler,4,true", "false,asansorler,5,false", "false,asansorler,6,false"})
    void sirketKotasiKayitTuruneGoreDenetlenir(boolean kullanici, String tablo, long adet, boolean uygun) {
        String sorgu = "select count(*) from " + tablo + " where sirket_id=?";
        when(db.queryForObject("select id from sirketler where id=? for update", Long.class, 42L))
                .thenReturn(42L);
        when(db.queryForObject(sorgu, Long.class, 42L)).thenReturn(adet);

        if (uygun) {
            assertDoesNotThrow(() -> servis.kapasite(42, kullanici, 5));
        } else {
            var hata = assertThrows(AsansorApiException.class, () -> servis.kapasite(42, kullanici, 5));
            assertEquals(409, hata.getDurum().value());
        }
        verify(db).queryForObject("select id from sirketler where id=? for update", Long.class, 42L);
    }
}
