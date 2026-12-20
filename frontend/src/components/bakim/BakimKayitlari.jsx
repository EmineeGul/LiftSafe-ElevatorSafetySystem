import { useEffect, useRef, useState } from 'react'
import { Onizleme } from '../asansor/detay/DosyaGorunumu.jsx'
import { Kart, Sayilar } from './BakimSekmeleri.jsx'
import { turler } from './PlanBelgeleri.jsx'
import { useVeri } from '../../hooks/useBakimListeleme.js'
import { seviyeler, BulguOzeti, KritikUyari } from './BulguFormu.jsx'

const sutunlar = ['Bulgu No / Başlık', 'İlişkili Kontrol Maddesi', 'Teknik Kategori', 'Önem Seviyesi',
  'Tespit Tarihi', 'Kaydeden', 'Durum', 'Açıklama ve öneri']

export function TeknikBulgular({ id, api }) {
  const model = useVeri(api, '/' + id + '/bulgular')
  const liste = model.veri?.[0]
  return <>
    <BulguOzeti model={model} Sayilar={Sayilar} />
    {liste && <Kart ad="Teknik Bulgular">
      <div className="bm-kaydir" tabIndex={0}>
        <table aria-label="Teknik bulgular">
          <thead><tr>{sutunlar.map(ad => <th scope="col" key={ad}>{ad}</th>)}</tr></thead>
          <tbody>{liste.map(b => <tr key={b.numara}>
            <td><strong>{b.numara}</strong> · {b.baslik}</td><td>{b.madde}</td><td>{b.kategori}</td>
            <td>{seviyeler[b.oncelik]}</td><td>{new Date(b.tarih).toLocaleString('tr-TR')}</td>
            <td>{b.kaydeden || '#' + b.kullaniciId}</td><td>{b.durum === 'ACIK' ? 'Açık' : b.durum}</td>
            <td><details><summary>İncele</summary><p>{b.aciklama}</p>
              <p>Önerilen işlem · {b.oneri || 'Belirtilmedi'}</p>
              {b.oncelik === 'KRITIK' && <KritikUyari />}</details></td>
          </tr>)}</tbody>
        </table>
      </div>
      {!liste.length && <div className="bd-bos">
        <strong>Bu bakım kapsamında henüz teknik bulgu kaydedilmemiştir.</strong>
        <p>Bulgu kaydı olmaması, kontrollerin tamamlandığı veya sorun bulunmadığı anlamına gelmez.</p>
      </div>}
    </Kart>}
  </>
}

export function BakimBelgeleri({ b, api }) {
  const [onizleme, goster] = useState(null)
  const [hata, bildir] = useState('')
  const [bekliyor, bekle] = useState(false)
  const istek = useRef(null)
  useEffect(() => () => istek.current?.abort(), [])

  async function getir(dosya, indir) {
    const kontrol = new AbortController()
    istek.current = kontrol
    bildir('')
    bekle(true)
    try {
      const blob = await api(`/${b.id}/belgeler/${dosya.id}/icerik`, kontrol.signal)
      if (kontrol.signal.aborted) return
      if (blob.type !== dosya.icerikTuru) throw Error('Beklenen belge biçimi alınamadı.')
      if (!indir) return goster({ ...dosya, blob })
      const link = document.createElement('a')
      link.download = dosya.dosyaAdi
      link.href = URL.createObjectURL(blob)
      try { link.click() } finally { setTimeout(() => URL.revokeObjectURL(link.href), 1000) }
    } catch (e) {
      if (!kontrol.signal.aborted) bildir(e instanceof TypeError ? 'Belgeye erişilemedi.' : e.message)
    } finally {
      if (!kontrol.signal.aborted) bekle(false)
    }
  }

  return <>
    <Kart ad="Bakım Öncesi Referans Belgeleri">
      {!b.referansBelgeleri?.length ? <p>Planlama sırasında referans belgesi eklenmemiş.</p> : <>
        <p>Belge bazında yükleyen ve yükleme zamanı kaydedilmemiştir. Referans belgeleri bakımın tamamlandığını göstermez.</p>
        <p>Plan oluşturucusu · {b.planlayan || '—'}　 Plan zamanı · {b.olusturmaTarihi
          ? new Date(b.olusturmaTarihi).toLocaleString('tr-TR', { timeZone:'Europe/Istanbul' }) : '—'}</p>
        {b.referansBelgeleri.map(d => <div className="bd-belge" key={d.id}>
          <span className="bm-rozet">{d.icerikTuru.split('/')[1].toUpperCase()}</span>
          <div><strong>{d.dosyaAdi}</strong><small>{turler[d.kategori]} · {d.boyut.toLocaleString('tr-TR')} bayt</small></div>
          <button disabled={bekliyor} onClick={() => getir(d,false)}>Ön İzleme</button>
          <button disabled={bekliyor} onClick={() => getir(d,true)}>İndir</button>
        </div>)}
      </>}
      {bekliyor && <p role="status">Belge yükleniyor…</p>}
      {hata && <p role="alert">{hata}</p>}
      {onizleme && <Onizleme dosya={onizleme} kapat={() => goster(null)} />}
    </Kart>
    <Kart ad="Bakım Sırasında Eklenen Fotoğraflar"><p>Bakım sırasında çekilen fotoğraflar henüz bu ekranda sunulmuyor.</p></Kart>
    <Kart ad="Bakım Belgeleri"><p>Bakım sırasında oluşturulan belgeler henüz bu ekranda sunulmuyor.</p></Kart>
  </>
}

export function BakimRaporu({ durum }) {
  const mesaj = durum === 'TAMAMLANDI' ? 'Bakım tamamlanmış ancak bu kayda ait nihai bakım raporu bulunmuyor.'
    : durum === 'IPTAL_EDILDI' ? 'Bakım iptal edildiği için nihai bakım raporu bulunmuyor.'
    : 'Bakım işlemi henüz tamamlanmadığı için nihai bakım raporu oluşturulmamıştır.'
  return <Kart ad="Bakım Raporu">
    <div className="bd-bos">
      <strong>{mesaj}</strong>
      <p>Rapor hazır olduğunda asansör ve bakım bilgileri, kontrol sonuçları, teknik bulgular, gerçekleştirilen işlemler ve bakım sonucu burada yer alacak.</p>
      <div className="bd-rapor-islemleri">
        <button disabled>Ön İzleme</button><button disabled>PDF İndir</button><button disabled>Yazdır</button>
      </div>
    </div>
  </Kart>
}
