import { useState } from 'react'
import IslemKarti from './bakim/IslemKarti.jsx'

const sonuclar = {
  COZUMLENDI:'Çözümlendi', EK_MUDAHALE_GEREKLI:'Ek Müdahale Gerekli', COZUMLENEMEDI:'Çözümlenemedi'
}

function KontrolListesi({ liste, kilitli, bekle, degistirildi }) {
  const [satirlar, yaz] = useState(() => liste.length || kilitli ? liste : [{}])
  function degistir(i, alan, deger) {
    yaz(eski => eski.map((k, j) => i === j ? { ...k, [alan]:deger } : k))
  }
  return <IslemKarti ad="Müdahale Sonrası Test ve Kontroller">
    <form data-bolum="kontroller">
      <fieldset disabled={kilitli || bekle} className="teknik-grup">
        {!satirlar.length && <p>Kontrol kaydı yok.</p>}
        {satirlar.map((k,i) => {
          const gerekli = k.uygun === false || k.uygun === null
          return <div key={i} className="bg-form teknik-satir">
            <label>{i+1}. Kontrol maddesi *
              <input name="madde" required maxLength={300} pattern=".*\S.*" value={k.madde ?? ''}
                onChange={e => degistir(i,'madde',e.target.value)} />
            </label>
            <label>Test sonucu *
              <select name="uygun" required value={k.uygun === undefined ? '' : String(k.uygun)}
                onChange={e => degistir(i,'uygun',e.target.value ? JSON.parse(e.target.value) : undefined)}>
                <option value="">Seçin</option>
                <option value="true">Başarılı</option>
                <option value="false">Başarısız</option>
                <option value="null">Uygulanamaz</option>
              </select>
            </label>
            <label>{gerekli ? 'Gerekçe *' : 'Açıklama'}
              <textarea name="aciklama" required={gerekli} maxLength={2000} rows={2} value={k.aciklama ?? ''}
                onChange={e => degistir(i,'aciklama',e.target.value)} />
            </label>
            {!kilitli && satirlar.length > 1 && <button type="button" className="asansor-ikincil-dugme"
              onClick={() => { yaz(satirlar.filter((_,j) => i !== j)); degistirildi('kontroller') }}>Maddeyi kaldır</button>}
          </div>
        })}
        {!kilitli && <div className="bg-sonuc">
          <button type="button" className="asansor-ikincil-dugme" disabled={satirlar.length >= 100}
            onClick={() => { yaz([...satirlar, {}]); degistirildi('kontroller') }}>＋ Kontrol Ekle</button>
          <button className="panel-ana-dugme">Kontrolleri Kaydet</button>
        </div>}
      </fieldset>
    </form>
  </IslemKarti>
}

export default function ArizaSonucFormu({ kayit, kontroller, kilitli, bekle, degistirildi }) {
  const [karar, sec] = useState(kayit?.teknikSonuc ?? '')
  const basarili = karar === 'COZUMLENDI'
  return <>
    <KontrolListesi liste={kontroller.filter(k => k.mudahaleId === kayit?.id)}
      kilitli={kilitli} bekle={bekle} degistirildi={degistirildi} />
    <IslemKarti ad="Çözüm ve Teknik Sonuç">
      <p>Teknik sonuç taslak olarak kaydedilir. Arıza, bulgular ve asansörün kullanım uygunluğu değişmez.</p>
      <form data-bolum="cozum">
        <fieldset className="bg-form" disabled={kilitli || bekle}>
          <div className="bg-sonuc teknik-karar">
            {Object.entries(sonuclar).map(([kod, ad]) => <label key={kod}>
              <input required type="radio" name="teknikSonuc" value={kod} checked={karar === kod}
                onChange={() => sec(kod)} /> {ad}
            </label>)}
          </div>
          <label>Çözüm açıklaması {basarili && '*'}
            <textarea name="cozumAciklamasi" rows={4} required={basarili} maxLength={4000}
              defaultValue={kayit?.cozumAciklamasi ?? ''} />
          </label>
          <label>Gerekçe {karar && !basarili && '*'}
            <textarea name="gerekce" rows={4} required={!!karar && !basarili} maxLength={4000}
              defaultValue={kayit?.gerekce ?? ''} />
          </label>
          {!kilitli && <button className="panel-ana-dugme">Teknik Sonucu Kaydet</button>}
        </fieldset>
      </form>
    </IslemKarti>
  </>
}
