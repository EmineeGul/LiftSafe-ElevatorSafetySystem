import { useState } from 'react'
import useFotografIcerigi from '../hooks/useFotografIcerigi.js'
import AsansorBilgiKarti from '../components/asansor/detay/AsansorBilgiKarti.jsx'
import { GuvenlikDenetimleri, UygunlukDegerlendirmesi } from '../components/asansor/detay/DegerlendirmeSekmeleri.jsx'
import FotografBelgelerSekmesi from '../components/asansor/detay/FotografBelgelerSekmesi.jsx'
import IslemGecmisiSekmesi from '../components/asansor/detay/IslemGecmisiSekmesi.jsx'
import { Resim, Onizleme } from '../components/asansor/detay/DosyaGorunumu.jsx'
import { VeriAlani } from '../components/asansor/detay/Ortak.jsx'
import useAsansorVerisi from '../hooks/useAsansorVerisi.js'
import '../styles/asansor-detay.css'

const sekmeler = {
  denetim: 'Güvenlik Denetimleri', uygunluk: 'Uygunluk Değerlendirmesi',
  dosya: 'Fotoğraflar ve Belgeler', gecmis: 'İşlem Geçmişi',
}

function DetaySekmeleri({ aktif, sec, bekliyor }) {
  return <nav aria-label="Asansör detayları">{Object.entries(sekmeler).map(([kod, ad]) =>
    <button key={kod} aria-pressed={aktif === kod} disabled={bekliyor}
      data-testid={'sekme-' + kod} onClick={() => sec(kod)}>{ad}</button>)}</nav>
}

export default function AsansorDetaySayfasi({ id, api, geri, mesaj }) {
  const [aktif, sec] = useState('denetim')
  const [gelen, ziyaret] = useState({})
  const [onizleme, goster] = useState(null)
  const [bekliyor, kilitle] = useState(false)
  const gecerli = /^[1-9]\d{0,18}$/.test(id)
  const detay = useAsansorVerisi(api, id, gecerli && 'detay')
  const fotograflar = useAsansorVerisi(api, id, gecerli && 'fotograflar')
  const belgeler = useAsansorVerisi(api, id, gelen.dosya && 'belgeler')
  const ana = fotograflar.veri?.find(f => f.ana)
  const getir = useFotografIcerigi(api, id, fotograflar)
  const ac = (dosya, blob) => goster({ ...dosya, blob })
  const resim = f => <Resim key={f.id} dosya={f} getir={getir} ac={ac} />

  function degisti(grup) {
    if (grup === 'fotograflar') {
      fotograflar.yenile()
    } else belgeler.yenile()
    // Geçmişi bir sonraki açılışta yeni işlemle birlikte yükle.
    ziyaret({ dosya: true })
  }

  return <div className="asansor-detay" data-testid="asansor-detay">
    <div className="detay-satir">
      <div><h1>Asansör Detay</h1><button onClick={geri} data-testid="detay-geri">← Asansör Yönetimi</button></div>
      {detay.veri && <button className="panel-ana-dugme" disabled={bekliyor} data-testid="asansor-duzenle"
        onClick={() => { window.location.hash = '/asansorler/' + id + '/duzenle' }}>Bilgileri Düzenle</button>}
      {aktif === 'denetim' && detay.veri && <button className="panel-ana-dugme" disabled data-testid="denetim-baslat">
        Yeni Güvenlik Denetimi · Henüz kullanılamıyor</button>}
    </div>
    {mesaj && <p role="status" data-testid="guncelleme-basarili">{mesaj}</p>}
    {!gecerli ? <p role="alert">Asansör bulunamadı.</p> : <VeriAlani kaynak={detay}>
      {detay.veri && <>
        <AsansorBilgiKarti detay={detay.veri} fotograflar={fotograflar} ana={ana} resim={resim} />
        <DetaySekmeleri aktif={aktif} bekliyor={bekliyor} sec={kod => {
          sec(kod)
          ziyaret(eski => ({ ...eski, [kod]: true }))
        }} />
        {aktif === 'denetim' && <GuvenlikDenetimleri bilgiler={detay.veri.bilgiler} />}
        {aktif === 'uygunluk' && <UygunlukDegerlendirmesi durum={detay.veri.asansor.uygunluk} />}
        {aktif === 'dosya' && <FotografBelgelerSekmesi {...{ api, id, fotograflar, belgeler, resim, ac, degisti, bekliyor, kilitle }} />}
        {gelen.gecmis && <div hidden={aktif !== 'gecmis'}><IslemGecmisiSekmesi api={api} id={id} /></div>}
        {onizleme && <Onizleme dosya={onizleme} kapat={() => goster(null)} />}
      </>}
    </VeriAlani>}
  </div>
}
