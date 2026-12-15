package com.liftsafe.entity;

import com.liftsafe.dto.AsansorDosyaYaniti;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "asansor_fotograflari")
public class AsansorFotografi extends AsansorDosyasi {
    @Column(nullable = false)
    private boolean ana;

    protected AsansorFotografi() {}

    public AsansorFotografi(Asansor asansor, UUID yuklemeId, String ad, String tur, byte[] icerik, boolean ana) {
        super(asansor, yuklemeId, ad, tur, icerik);
        this.ana = ana;
    }

    public boolean isAna() { return ana; }
    public void anaYap() { ana = true; }

    public AsansorDosyaYaniti yanit() {
        return new AsansorDosyaYaniti(id, dosyaAdi, icerikTuru, boyut, yuklemeTarihi, ana, null);
    }
}
