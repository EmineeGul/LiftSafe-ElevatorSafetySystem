export const durumlar = { PLANLANDI: 'Planlanan', DEVAM_EDIYOR: 'Devam Eden', TAMAMLANDI: 'Tamamlanan', GECIKTI: 'Geciken', IPTAL_EDILDI: 'İptal Edilen' }
export const turler = { PERIYODIK: 'Periyodik Bakım', ONLEYICI: 'Önleyici Bakım', DUZELTICI: 'Düzeltici Bakım', ARIZA_SONRASI: 'Arıza Sonrası Bakım' }
export const oncelikler = { DUSUK: 'Düşük', NORMAL: 'Normal', YUKSEK: 'Yüksek', KRITIK: 'Kritik' }
const tarihler = ['Bugün', 'Bu Hafta', 'Bu Ay', 'Son 30 Gün', 'Özel Tarih Aralığı']

// Sunucunun takvim gününü tarayıcının saat diliminden bağımsız işle.
function tarihAraligi(aralik, bugun) {
  const gun = new Date(bugun)
  const fark = (gun.getUTCDay() + 6) % 7
  const iso = zaman => new Date(zaman).toISOString().slice(0,10)
  const ekle = n => iso(+gun + n * 86400000)
  let baslangic = '', bitis = ''
  if (aralik === 'Bugün') baslangic = bitis = bugun
  if (aralik === 'Bu Hafta') { baslangic = ekle(-fark); bitis = ekle(6-fark) }
  if (aralik === 'Bu Ay') {
    baslangic = bugun.slice(0,8) + '01'
    bitis = iso(Date.UTC(gun.getUTCFullYear(), gun.getUTCMonth()+1, 0))
  }
  if (aralik === 'Son 30 Gün') { baslangic = ekle(-29); bitis = bugun }
  return { aralik, baslangic, bitis }
}

export default function BakimFiltreleri({ secenekler, model }) {
  const { q, degistir, temizle, arama, ara, hatali } = model
  const kayitlar = alan => secenekler[alan].map(x => [String(x.id), x.ad])
  const alanlar = [
    ['asansor','Asansör',kayitlar('asansor')], ['tur','Bakım Türü',Object.entries(turler)],
    ['durum','Durum',Object.entries(durumlar)], ['personel','Personel',kayitlar('personel')],
    ['oncelik','Öncelik',Object.entries(oncelikler)], ['aralik','Tarih Aralığı',tarihler.map(t => [t,t])],
  ]
  const sec = (k,v) => degistir(k === 'aralik' ? tarihAraligi(v, secenekler.bugun) : { [k]: v })
  const aktif = alanlar.filter(([k]) => q[k])
  return <section className="panel-kutu bm-filtre">
    <div className="bm-alanlar">
      <input type="search" maxLength={200} aria-label="Bakım ara" placeholder="Bakım numarası, asansör kodu veya bina adı ile ara..."
        data-testid="bakim-arama-input" value={arama} onChange={e => ara(e.target.value)} />
      {alanlar.map(([k,ad,liste]) => <select key={k} aria-label={ad} value={q[k] || ''} onChange={e => sec(k,e.target.value)}
        data-testid={'bakim-' + ({ tur:'turu', aralik:'tarih' }[k] || k) + '-filtresi'}>
        <option value="">{ad}</option>{liste.map(([v,a]) => <option key={v} value={v}>{a}</option>)}
      </select>)}
    </div>
    {q.aralik === tarihler[4] && <div className="bm-satir">
      {['baslangic','bitis'].map((k,i) => <label key={k}>{i ? 'Bitiş' : 'Başlangıç'} <input type="date" value={q[k]}
        onChange={e => degistir({ [k]: e.target.value })} /></label>)}
      {hatali && <span role="alert">Başlangıç ve bitiş tarihlerini doğru sırada seçin.</span>}
    </div>}
    <div className="bm-satir">Aktif filtreler {!(aktif.length || arama) && ' · Yok'}
      {arama && <button onClick={() => ara('')}>{arama} ×</button>}
      {aktif.map(([k,,liste]) => <button key={k} onClick={() => sec(k,'')}>{liste.find(([v]) => v === q[k])?.[1]} ×</button>)}
      <button className="bm-sag" data-testid="bakim-filtre-temizle" onClick={temizle}>⚿ Filtreleri Temizle</button>
    </div>
  </section>
}
