import { useDosya } from './bakim/BakimKayitlari.jsx'
import { Onizleme } from './asansor/detay/DosyaGorunumu.jsx'
import { Kart } from './bakim/BakimSekmeleri.jsx'
import { Bekleme, tarih } from './ArizaOrtak.jsx'
import { useVeri } from '../hooks/useBakimListeleme.js'

export const kategoriler = {
  ONCESI:'Müdahale öncesi', MUDAHALE:'Müdahale sırasında', SONRASI:'Müdahale sonrası',
  TEST:'Test ve kontrol', DIGER:'Diğer'
}

export default function ArizaBelgeleri({ id, api }) {
  const sonuc = useVeri(api, '/' + id + '/belgeler')
  const belgeler = sonuc.veri?.[0]
  const { getir, bekliyor, hata, onizleme, goster } = useDosya(api, id, 'belgeler')
  return <Kart ad="Fotoğraflar ve Belgeler">
    {!sonuc.veri ? <Bekleme sonuc={sonuc} /> : !belgeler?.length
      ? <p role="status">Arızaya fotoğraf veya belge eklenmemiş.</p>
      : belgeler.map(b => {
        // Ortak ön izleme bileşeni MIME türünü icerikTuru alanından okur.
        const dosya = { ...b, icerikTuru:b.mimeTuru }
        return <div className="bd-belge" key={b.id}>
          <span className="bm-rozet">{b.mimeTuru.split('/')[1].toUpperCase()}</span>
          <div>
            <strong>{b.dosyaAdi}</strong>
            <small>{b.boyutBayt.toLocaleString('tr-TR')} bayt · {tarih.format(new Date(b.yuklemeZamani))} · Yükleyen ID {b.yukleyenKullaniciId}</small>
            {b.kategori && <small>{kategoriler[b.kategori]}
              {b.islemId && ' · İşlem #' + b.islemId}{b.bulguId && ' · Bulgu #' + b.bulguId}
            </small>}
            {b.aciklama && <p>{b.aciklama}</p>}
          </div>
          <button type="button" disabled={bekliyor} onClick={() => getir(dosya, false)}>Ön İzleme</button>
          <button type="button" disabled={bekliyor} onClick={() => getir(dosya, true)}>İndir</button>
        </div>
      })}
    {bekliyor && <p role="status">Dosya yükleniyor…</p>}
    {hata && <p role="alert">{hata}</p>}
    {onizleme && <Onizleme dosya={onizleme} kapat={() => goster(null)} />}
  </Kart>
}

