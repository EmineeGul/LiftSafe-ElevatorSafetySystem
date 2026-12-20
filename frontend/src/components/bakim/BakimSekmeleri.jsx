import { tarih, durum } from './BakimTablosu.jsx'
import { turler, oncelikler } from './BakimFiltreleri.jsx'
import '../../styles/bakim-sekmeleri.css'

export function Sayilar({ alanlar }) {
  return <dl className="bd-sayilar">{Object.entries(alanlar).map(([ad, sayi]) =>
    <div className="panel-kutu" key={ad}><dt>{ad}</dt><dd>{sayi ?? '—'}</dd></div>)}</dl>
}

export function Kart({ ad, alanlar, children }) {
  return <section className="panel-kutu bd-kart">
    <h2>{ad}</h2>
    {alanlar && <dl>{Object.entries(alanlar).map(([etiket, deger]) =>
      <div key={etiket}><dt>{etiket}</dt><dd>{deger || '—'}</dd></div>)}</dl>}
    {children}
  </section>
}

function Sablon({ b }) {
  if (!b.kategoriler?.length) return <p>Bu bakım için kayıtlı kontrol listesi bulunmuyor.</p>
  return <div><strong>{b.sablonAdi}</strong> {b.sablonSurumu != null && `· Sürüm ${b.sablonSurumu}`}
    <small>Planlama sırasında kaydedilen liste örnek amaçlıdır. Resmî teknik standart niteliği taşımaz.</small>
  </div>
}

function GenelBakis({ yonetici, b, toplam, degerlendirilen }) {
  return <>
    <Sayilar alanlar={{ 'Toplam kontrol maddesi':toplam, 'Değerlendirilen madde':degerlendirilen,
      'Teknik bulgu':null, 'Eklenen belge':b.belgeSayisi }} />
    <div className="bd-bilgiler">
      <Kart ad="Bakım Bilgileri" alanlar={{
        'Bakım türü':turler[b.tur], 'Durum':durum[b.durum], 'Öncelik':oncelikler[b.oncelik],
        'Planlanan tarih':tarih(b.tarih), 'Gerçek başlangıç':tarih(b.baslama), 'Tamamlanma':tarih(b.tamamlanma)
      }} />
      <Kart ad="Sorumlu Teknik Personel">
        {b.personel ? <strong className="bd-personel">{b.personel}</strong> : <p>Sorumlu personel kaydı yok.</p>}
      </Kart>
      <Kart ad="Asansör Teknik Bilgileri" alanlar={{
        Marka:b.marka, Model:b.model, Tür:b.asansorTuru, Kapasite:b.kapasite != null && b.kapasite+' kg'
      }}>
        {yonetici && <a href={`#/asansorler/${b.asansorId}`}>{b.kod} · Asansör detayına git →</a>}
      </Kart>
    </div>
    <Kart ad="Bakım Kapsamı ve Kontrol Listesi">
      <Sablon b={b} />
      {!!b.kategoriler?.length && <ul>{b.kategoriler.map((k,i) =>
        <li key={i}>{k.ad} <b>{k.maddeler.length} madde</b></li>)}</ul>}
    </Kart>
    <div className="bd-bilgiler">
      <Kart ad="Özel Bakım Talimatları"><p className="bd-talimat">{b.talimat || 'Özel talimat kaydedilmemiş.'}</p></Kart>
      <Kart ad="İlişkili Teknik Kayıtlar"><p>Teknik bulgular ve ilişkili kayıtlar henüz bu ekranda sunulmuyor.</p></Kart>
    </div>
  </>
}

function Ilerleme({ adet, toplam, ad }) {
  if (!toplam) return <span>Madde yok</span>
  const oran = Math.round(100 * adet / toplam)
  return <span className="bd-oran"><progress aria-label={ad} value={adet} max={toplam} />
    {adet} / {toplam} madde · %{oran}</span>
}

function Kategori({ kategori, sira }) {
  const { ad, maddeler } = kategori
  return <details className="panel-kutu bd-kategori" open={sira === 1}>
    <summary>{sira}. {ad} <Ilerleme ad={ad} adet={0} toplam={maddeler.length} /></summary>
    <div className="bm-kaydir" tabIndex={0}>
      <table aria-label={ad}>
        <thead><tr>{['Madde No', 'Kontrol Açıklaması', 'Zorunluluk', 'Kontrol Sonucu', 'Teknik Açıklama',
          'Eklenen Kanıt', 'Değerlendiren Personel'].map(baslik => <th scope="col" key={baslik}>{baslik}</th>)}</tr></thead>
        <tbody>{maddeler.map((metin,i) => <tr key={i}>
          <td>{sira}.{i+1}</td><td>{metin}</td><td>—</td>
          <td><span className="bm-rozet">Henüz Değerlendirilmedi</span></td>
          <td>—</td><td>—</td><td>—</td>
        </tr>)}</tbody>
      </table>
    </div>
  </details>
}

export default function BakimSekmeleri({ b, kontrol, yonetici }) {
  // PDD-031 kopyasında maddeler yalnızca metindir. Bakım sonucu madde değerlendirmesi değildir.
  const toplam = b.kategoriler?.length ? b.kategoriler.reduce((n,k) => n + k.maddeler.length, 0) : null
  const degerlendirilen = toplam == null ? null : 0
  if (!kontrol) return <GenelBakis yonetici={yonetici} b={b} toplam={toplam} degerlendirilen={degerlendirilen} />
  return <>
    <Kart ad="Kontrol Listesi">
      <Sablon b={b} />
      {toplam != null && <Ilerleme ad="Değerlendirme ilerlemesi" adet={degerlendirilen} toplam={toplam} />}
    </Kart>
    {toplam != null && <Sayilar alanlar={{ Toplam:toplam, Değerlendirilen:degerlendirilen,
      Bekleyen:toplam-degerlendirilen, 'Sorun tespit edilen':0, 'Sorun tespit edilmeyen':0, Uygulanamaz:0 }} />}
    {b.kategoriler?.map((k,i) => <Kategori key={i} kategori={k} sira={i+1} />)}
  </>
}
