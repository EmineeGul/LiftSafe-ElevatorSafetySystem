package com.liftsafe.repository;

import com.liftsafe.entity.Kullanici;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface KullaniciRepository extends JpaRepository<Kullanici, Long> {

    @Modifying
    @Query(value = """
            UPDATE kullanicilar SET son_basarili_giris = clock_timestamp()
            WHERE id = ?1 AND sirket_id IS NOT DISTINCT FROM ?2 AND aktif
            """, nativeQuery = true)
    int girisiKaydet(Long kullaniciId, Long sirketId);

    @Modifying(clearAutomatically=true, flushAutomatically=true)
    @Query(value = """
            UPDATE kullanicilar SET parola=?3, parola_degistirilmeli=false
            WHERE id=?1 AND aktif AND parola_degistirilmeli AND parola=?2
            """, nativeQuery = true)
    int ilkParola(Long id, String onceki, String yeni);

    // E-posta adresine gore harf farki gozetmeden kullaniciyi bulur.
    Optional<Kullanici> findByEpostaIgnoreCase(String eposta);

    // E-posta adresinin kayitli olup olmadigini harf farki gozetmeden kontrol eder.
    boolean existsByEpostaIgnoreCase(String eposta);

    // Sirket kimligine gore kullanicilari listeler.
    List<Kullanici> findAllBySirket_Id(Long sirketId);

    // Sirket kimligine gore aktif kullanicilari listeler.
    List<Kullanici> findAllBySirket_IdAndAktifTrue(Long sirketId);

    // Sirket kimligine gore pasif kullanicilari listeler.
    List<Kullanici> findAllBySirket_IdAndAktifFalse(Long sirketId);

    // Kullaniciyi yalnizca belirtilen sirkete aitse bulur.
    Optional<Kullanici> findByIdAndSirket_Id(Long kullaniciId, Long sirketId);

    // Giris icin kullaniciyi harf farki gozetmeden bulur ve rollerini yukler.
    @EntityGraph(attributePaths = "roller")
    Optional<Kullanici> findGirisIcinByEpostaIgnoreCase(String eposta);

    @Modifying
    @Query(value = """
            INSERT INTO hesap_hareketleri(kullanici_id,sirket_id,islem)
            SELECT id,sirket_id,'Başarısız giriş' FROM kullanicilar WHERE id=?1 AND sirket_id IS NOT DISTINCT FROM ?2
            """, nativeQuery=true)
    void basarisizGiris(Long id, Long sirket);

    @Modifying
    @Query(value = """
            INSERT INTO hesap_hareketleri(kullanici_id,sirket_id,islem)
            SELECT id,sirket_id,'Engellenen giriş' FROM kullanicilar WHERE id=?1
            """, nativeQuery=true)
    void engellenenGiris(Long id);

    @Modifying
    @Query(value="insert into denetim_olayi(kaynak,olay,sonuc) values ('GUV','Başarısız giriş','Başarısız')",
           nativeQuery=true)
    void anonimGirisHatasi();
}
