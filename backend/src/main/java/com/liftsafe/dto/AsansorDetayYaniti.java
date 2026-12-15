package com.liftsafe.dto;

import java.time.OffsetDateTime;

public record AsansorDetayYaniti(AsansorListeSatiri asansor, AsansorOlusturmaIstegi bilgiler,
        String guvenlikDenetimi, Long olusturanId, OffsetDateTime olusturmaTarihi, OffsetDateTime guncellemeTarihi,
        long surum, Long teknisyenId, String olusturanAdi, String guncelleyenAdi) {}
