import { oncelikler } from './bakim/BakimFiltreleri.jsx'
import { durumlar, sure, tarih } from './ArizaOrtak.jsx'

const zaman = an => an ? tarih.format(new Date(an)) : '—'
const yanit = deger => deger == null ? '—' : deger ? 'Evet' : 'Hayır'

export function Alanlar({ bilgiler }) {
  return Object.entries(bilgiler).map(([ad, deger]) =>
    <div key={ad}><p>{ad}</p>{deger ?? '—'}</div>)
}

export function sureFarki(bas, son) {
  if (!bas || !son) return '—'
  const saniye = (Date.parse(son) - Date.parse(bas)) / 1000
  return saniye >= 0 ? sure(saniye) : '—'
}

function Surec({ kayit: r }) {
  const iptal = r.durum === 'IPTAL_EDILDI'
  const son = iptal ? r.iptalZamani : r.durum === 'COZUMLENDI' ? r.cozumZamani : r.sorguZamani
  // Atama ve planlama, fiili müdahale süresini başlatmaz.
  const adimlar = [
    ['Arıza bildirimi', true, r.bildirimZamani],
    ['Müdahale bekliyor', !iptal || r.mudahaleBaslangici, null, 'MUDAHALE_BEKLIYOR'],
    ['Müdahale ediliyor', r.mudahaleBaslangici, r.mudahaleBaslangici, 'MUDAHALE_EDILIYOR'],
    iptal ? ['İptal edildi', true, r.iptalZamani, 'IPTAL_EDILDI'] : ['Çözüm', r.cozumZamani, r.cozumZamani, 'COZUMLENDI']
  ]
  const gostergeler = {
    'Açık kalma süresi':sureFarki(r.bildirimZamani, son),
    'İlk müdahale süresi':sureFarki(r.bildirimZamani, r.mudahaleBaslangici),
    'Müdahale süresi':sureFarki(r.mudahaleBaslangici, son),
    'Çözüm süresi':sureFarki(r.bildirimZamani, r.cozumZamani)
  }
  return <>
    <ol className="panel-kutu bm-surec" aria-label="Arıza süreci">
      {adimlar.map(([ad, ulasildi, an, durum]) => <li key={ad} className={ulasildi ? 'bm-bitti' : undefined}
        aria-current={durum === r.durum ? 'step' : undefined}>
        {durum === r.durum ? <strong>{ad}</strong> : ad}
        {an && <small>{zaman(an)}</small>}
      </li>)}
    </ol>
    <section className="bm-kartlar" aria-label="Arıza performansı">
      {Object.entries(gostergeler).map(([ad, deger]) => <div className="panel-kutu" key={ad}>{ad}<b>{deger}</b></div>)}
      <div className="panel-kutu">Duruş süresi<b>—</b>
        <small>Duruş saatleri kaydedilmiyor. Devre dışı bırakıldı mı? {yanit(r.asansorDevreDisiBirakildi)}</small>
      </div>
    </section>
  </>
}

export function ArizaUstBilgi({ kayit: r, sadeceKimlik = false }) {
  return <>
    <section className="panel-kutu bm-kimlik" aria-label="Arıza kimliği">
      <div className="bm-asansor"><div>
        <b>Kayıt ID · {r.id}</b>
        <h2>{r.baslik}</h2>
        <small>Arıza numarası · {r.numara}</small>
      </div></div>
      <Alanlar bilgiler={{ 'Asansör / Bina':r.kod + ' · ' + r.bina, 'Bildirim zamanı':zaman(r.bildirimZamani),
        'Sorumlu personel':r.personel || 'Atanmadı', Öncelik:oncelikler[r.oncelik], Durum:durumlar[r.durum] }} />
    </section>
    {!sadeceKimlik && <Surec kayit={r} />}
  </>
}
