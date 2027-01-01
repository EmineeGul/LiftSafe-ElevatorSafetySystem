package com.liftsafe.unit.repository;

import com.liftsafe.dto.Bakim.*;
import com.liftsafe.repository.BakimRepository;
import com.liftsafe.service.AsansorDosyaServisi.DosyaIcerigi;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BakimRepositoryTest {

    @Mock NamedParameterJdbcTemplate db;
    @InjectMocks BakimRepository repo;
    @Captor ArgumentCaptor<String> sql;
    @Captor ArgumentCaptor<Map<String, Object>> parametreler;

    @Test
    void belgeyiYalnizAyniSirketVeBakimIleEsler() {
        assertTrue(repo.belge(42L, 91L, 17L).isEmpty());
        verify(db).query(sql.capture(), parametreler.capture(), ArgumentMatchers.<RowMapper<DosyaIcerigi>>any());
        // Belge tek başına ID ile okunmamalı.
        String sorgu = sql.getValue();
        assertTrue(sorgu.contains("b.id=d.bakim_id"));
        assertTrue(sorgu.contains("b.sirket_id=d.sirket_id"));
        assertTrue(sorgu.contains("b.sirket_id=:sirket"));
        assertTrue(sorgu.contains("b.id=:id"));
        assertTrue(sorgu.contains("d.id=:belge"));
        assertEquals(Map.of("sirket", 42L, "id", 91L, "belge", 17L), parametreler.getValue());
    }

    // Üretilen parametre adının sıra numarasına bağımlı olmadan bağlanan değeri denetle.
}
