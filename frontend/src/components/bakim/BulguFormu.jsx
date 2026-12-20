export const seviyeler = { DUSUK:'Düşük', NORMAL:'Orta', YUKSEK:'Yüksek', KRITIK:'Kritik' }

export function KritikUyari() {
  return <p role="alert">Kritik bulgu öncelikli inceleme gerektirir. Bu kayıt asansörün kullanım uygunluğunu otomatik değiştirmez.</p>
}

export function BulguOzeti({ model, Sayilar }) {
  if (model.hata) return <p role="alert">{model.hata} <button onClick={model.tekrar}>Yeniden dene</button></p>
  const liste = model.veri?.[0]
  if (!liste) return <p role="status">Bulgular yükleniyor…</p>
  const kritik = liste.filter(b => b.oncelik === 'KRITIK').length
  const alanlar = {
    'Toplam Bulgu':liste.length, 'Açık Bulgu':liste.filter(b => b.durum === 'ACIK').length,
    'Kritik Bulgu':kritik, 'Çözümlenen Bulgu':liste.filter(b => b.durum === 'COZULDU').length,
  }
  if (Sayilar) return <Sayilar alanlar={alanlar} />
  return <>
    {Object.entries(alanlar).map(([ad, n]) => <p className="bg-surec" key={ad}>{ad}<strong>{n}</strong></p>)}
    {kritik > 0 && <KritikUyari />}
    {liste.map(b => <p key={b.numara}>{b.numara} · {b.baslik} · {seviyeler[b.oncelik]}</p>)}
  </>
}

export function BulguFormu({ madde, form, degistir, kaydet, hazir, bekle }) {
  function alan(ad) {
    return { value:form?.[ad] ?? '', onChange:e => degistir({ ...form, [ad]:e.target.value }) }
  }
  return <form onSubmit={e => { e.preventDefault(); kaydet() }}>
    <fieldset className="bg-form bg-bulgu" disabled={bekle}>
      <legend>Teknik bulgu oluştur</legend>
      <p>İlişkili kontrol maddesi · {madde.kategori} / {madde.madde}</p>
      <label>Bulgu başlığı<input required maxLength={160} {...alan('baslik')} /></label>
      <label>Teknik açıklama<textarea required rows={3} {...alan('aciklama')} /></label>
      <label>Önem seviyesi<select required {...alan('oncelik')}>
        <option value="">Seçin</option>
        {Object.entries(seviyeler).map(([kod, ad]) => <option key={kod} value={kod}>{ad}</option>)}
      </select></label>
      {form?.oncelik === 'KRITIK' && <KritikUyari />}
      <label>Önerilen düzeltici işlem<textarea rows={2} {...alan('oneri')} /></label>
      {!hazir && <p>Önce yukarıdaki Kaydet düğmesiyle kontrol sonucunu kaydedin.</p>}
      <div className="bg-sonuc">
        <button className="panel-ana-dugme" disabled={!hazir || !form?.baslik?.trim() ||
          !form.aciklama?.trim() || !form.oncelik}>Bulguyu Kaydet</button>
        {form && <button type="button" className="asansor-ikincil-dugme" onClick={() => degistir(null)}>Temizle</button>}
      </div>
    </fieldset>
  </form>
}
