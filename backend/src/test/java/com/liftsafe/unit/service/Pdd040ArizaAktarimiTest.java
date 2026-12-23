package com.liftsafe.unit.service;

import com.liftsafe.dto.ArizaYaniti.Satir;
import com.liftsafe.entity.*;
import com.liftsafe.service.ArizaAktarimi;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Pdd040ArizaAktarimiTest {
    private final ArizaAktarimi aktarim = new ArizaAktarimi("");

    private Satir atanmis(String baslik) {
        return new Satir(1, "AR-1", 2, "A1", "Bina", baslik, ArizaTuru.DIGER, "Telefon",
                ArizaOnceligi.KRITIK, ArizaDurumu.MUDAHALE_BEKLIYOR, 7L, "Ali Can",
                OffsetDateTime.parse("2025-12-31T21:00Z"), null, null, null);
    }

    @ParameterizedTest
    @ValueSource(strings = {"=1+1", "+2", "-3", "@SUM(A1)", " ＝1", "\u200B＋2", "＠A", "－3",
            "\tmetin", "\rmetin", "\nmetin", " \t=1"})
    void csvRiskliAlaniMetneCevirir(String baslik) {
        String csv = new String(aktarim.olustur("csv", List.of(atanmis(baslik))), StandardCharsets.UTF_8);
        assertTrue(csv.contains("\"Bina\";\"'" + baslik + "\";\"DIGER\""));
    }

    @Test
    void csvTirnakVeAyraciAlanIcindeTutarAtamayaSureVermez() {
        String csv = new String(aktarim.olustur("csv", List.of(atanmis("Kapı\";=1"))), StandardCharsets.UTF_8);
        assertTrue(csv.endsWith("\"AR-1\";\"A1\";\"Bina\";\"Kapı\"\";=1\";\"DIGER\";\"Telefon\";"
                + "\"01.01.2026 00:00:00\";\"KRITIK\";\"Ali Can\";\"\";\"MUDAHALE_BEKLIYOR\"\r\n"));
    }

    @Test
    void excelFormulYerineMetinYazarAtamayaSureVermez() throws IOException {
        var basliklar = List.of("=1+1", "+2", "-3", "@SUM(A1)", " ＝1", "\t=1");
        byte[] veri = aktarim.olustur("xlsx", basliklar.stream().map(this::atanmis).toList());
        try (var kitap = new XSSFWorkbook(new ByteArrayInputStream(veri))) {
            var sayfa = kitap.getSheetAt(0);
            for (int i = 0; i < basliklar.size(); i++) {
                var satir = sayfa.getRow(i + 1);
                assertEquals(CellType.STRING, satir.getCell(3).getCellType());
                assertEquals(basliklar.get(i), satir.getCell(3).getStringCellValue());
                assertEquals("Ali Can", satir.getCell(8).getStringCellValue());
                assertEquals("", satir.getCell(9).getStringCellValue());
            }
        }
    }
}
