import { useState } from 'react'
import useAsansorVerisi from '../../../hooks/useAsansorVerisi.js'
import { Tablo, tarih, VeriAlani } from './Ortak.jsx'

const turler = ['Uygunluk kararı', 'Asansör arşivlendi', 'Asansör geri yüklendi', 'Asansör oluşturuldu', 'Asansör güncellendi', 'Fotoğraf eklendi', 'Fotoğraf silindi', 'Ana fotoğraf değiştirildi', 'Belge eklendi', 'Belge silindi']

export default function IslemGecmisiSekmesi({ api, id }) {
  const [filtre, ayarla] = useState({ baslangic: '', bitis: '', tur: '', sayfa: 0 })
  const kaynak = useAsansorVerisi(api, id, 'gecmis', filtre)
  const sonuc = kaynak.veri
  function degistir({ target }) {
    ayarla({ ...filtre, [target.name]: target.value, sayfa: 0 })
  }
  return <section className="panel-kutu">
    <div className="detay-arac">
      {['baslangic', 'bitis'].map(alan => <label key={alan}>{alan === 'baslangic' ? 'Başlangıç' : 'Bitiş'}
        <input type="date" name={alan} data-testid={alan} value={filtre[alan]} onChange={degistir} /></label>)}
      <label>İşlem türü<select name="tur" data-testid="islem-turu" value={filtre.tur} onChange={degistir}>
        <option value="">Tüm işlemler</option>{turler.map(ad => <option key={ad}>{ad}</option>)}
      </select></label>
      <button onClick={kaynak.yenile} data-testid="gecmis-yenile">Yenile</button>
    </div>
    <h2>İşlem Geçmişi</h2>
    <VeriAlani kaynak={kaynak}>
      <Tablo basliklar={['Tarih ve Saat', 'İşlem Türü', 'Kullanıcı', 'Açıklama']} bos="Bu filtrelerle eşleşen işlem yok.">
        {sonuc?.kayitlar.map(i => <tr key={i.id}><td>{tarih(i.tarih)}</td><td>{i.tur}</td><td>{i.kullanici}</td><td style={{ whiteSpace: 'pre-wrap' }}>{i.aciklama}</td></tr>)}
      </Tablo>
      {sonuc?.toplamSayfa > 1 && <div className="detay-satir">
        <button data-testid="gecmis-onceki" disabled={!filtre.sayfa} onClick={() => ayarla({ ...filtre, sayfa: filtre.sayfa - 1 })}>Önceki</button>
        {filtre.sayfa + 1} / {sonuc.toplamSayfa} · {sonuc.toplam} işlem
        <button data-testid="gecmis-sonraki" disabled={filtre.sayfa + 1 >= sonuc.toplamSayfa} onClick={() => ayarla({ ...filtre, sayfa: filtre.sayfa + 1 })}>Sonraki</button>
      </div>}
    </VeriAlani>
  </section>
}
